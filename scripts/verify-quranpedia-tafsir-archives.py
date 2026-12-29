#!/usr/bin/env python3
"""Validate the exact Quranpedia tafsir archives already published on quran-content.

This is a read-only release gate: it never rebuilds or rewrites source packages.
"""
from __future__ import annotations

import base64
import hashlib
import json
import re
import sys
import zipfile
from pathlib import Path

from cryptography.hazmat.primitives import serialization
from cryptography.hazmat.primitives.asymmetric.ed25519 import Ed25519PublicKey

AYAH_COUNTS = [
    7, 286, 200, 176, 120, 165, 206, 75, 129, 109, 123, 111, 43, 52, 99, 128, 111, 110, 98, 135,
    112, 78, 118, 64, 77, 227, 93, 88, 69, 60, 34, 30, 73, 54, 45, 83, 182, 88, 75, 85, 54, 53, 89,
    59, 37, 35, 38, 29, 18, 45, 60, 49, 62, 55, 78, 96, 29, 22, 24, 13, 14, 11, 11, 18, 12, 12, 30,
    52, 52, 44, 28, 28, 20, 56, 40, 31, 50, 40, 46, 42, 29, 19, 36, 25, 22, 17, 19, 26, 30, 20, 15,
    21, 11, 8, 8, 19, 5, 8, 8, 11, 11, 8, 3, 9, 5, 4, 7, 3, 6, 3, 5, 4, 5, 6,
]
EXPECTED_BOOK_IDS = {
    "quranpedia-tafsir-al-baghawi": 2,
    "quranpedia-tafsir-al-saadi": 3,
    "quranpedia-tafsir-at-tabari": 4,
    "quranpedia-tafsir-ibn-kathir-dar-al-kutub": 331,
}
IBN_KATHIR_FALLBACK = {
    "16:73", "82:13", "82:14", "82:15", "82:16", "82:17", "82:18", "82:19"
}
SOURCE_NAME = "Quranpedia.net"
SOURCE_URL = "https://quranpedia.net"
LICENSE_NAME = "Quranpedia Official Dump Usage Policy"
LICENSE_URL = "https://quranpedia.net/api-docs#usage-policy"
BASE_DUMP_VERSION = "2026-08-10"
MAX_ARCHIVE_BYTES = 24 * 1024 * 1024
MAX_SURAH_BYTES = 8 * 1024 * 1024
MAX_TOTAL_UNCOMPRESSED = 256 * 1024 * 1024
MAX_METADATA_BYTES = 256 * 1024


def fail(message: str) -> None:
    raise ValueError(message)


def read_entry(archive: zipfile.ZipFile, name: str, limit: int) -> bytes:
    info = archive.getinfo(name)
    if info.file_size < 0 or info.file_size > limit:
        fail(f"{name}: uncompressed size outside limit ({info.file_size})")
    data = archive.read(name)
    if len(data) != info.file_size:
        fail(f"{name}: ZIP entry length mismatch")
    return data


def verify_signed_quran_catalog(root: Path) -> dict:
    catalog_bytes = (root / "catalog.json").read_bytes()
    checksum_line = (root / "catalog.json.sha256").read_text(encoding="ascii").strip()
    expected_checksum = checksum_line.split()[0]
    actual_checksum = hashlib.sha256(catalog_bytes).hexdigest()
    if actual_checksum != expected_checksum:
        fail("signed Quran catalog SHA-256 sidecar mismatch")
    signature = base64.b64decode((root / "catalog.json.sig").read_text(encoding="ascii").strip(), validate=True)
    trust_source = Path("androidApp/src/main/java/ai/bfb/azkar/data/quran/QuranCatalogTrust.kt").read_text(encoding="utf-8")
    match = re.search(r'PUBLIC_KEY_X509_BASE64\s*=\s*"([^"]+)"', trust_source)
    if not match:
        fail("pinned Quran catalog public key is missing from QuranCatalogTrust.kt")
    public_key = serialization.load_der_public_key(base64.b64decode(match.group(1), validate=True))
    if not isinstance(public_key, Ed25519PublicKey):
        fail("pinned Quran catalog public key is not Ed25519")
    try:
        public_key.verify(signature, catalog_bytes)
    except Exception as error:
        fail(f"signed Quran catalog Ed25519 signature verification failed: {error}")
    catalog = json.loads(catalog_bytes)
    return {"catalogSha256": actual_checksum, "signature": "VERIFIED", "packageCount": len(catalog.get("packages", []))}


def validate_package(root: Path, catalog_item: dict) -> dict:
    package_id = catalog_item["packageId"]
    filename = catalog_item["file"]
    path = root / filename
    if not path.is_file():
        fail(f"{package_id}: source archive missing: {path}")
    archive_size = path.stat().st_size
    if archive_size != catalog_item["archiveSizeBytes"] or archive_size > MAX_ARCHIVE_BYTES:
        fail(f"{package_id}: archive size mismatch ({archive_size})")

    outer_hash = hashlib.sha256(path.read_bytes()).hexdigest()
    if outer_hash != catalog_item["archiveSha256"]:
        fail(f"{package_id}: outer SHA-256 mismatch")

    with zipfile.ZipFile(path, "r") as archive:
        infos = archive.infolist()
        names = [entry.filename for entry in infos]
        if len(names) != 116 or len(set(names)) != 116:
            fail(f"{package_id}: expected 116 unique ZIP entries")
        expected_names = {"manifest.json", "LICENSE.txt"} | {
            f"surah-{number:03d}.json" for number in range(1, 115)
        }
        if set(names) != expected_names:
            fail(f"{package_id}: unexpected/missing ZIP entries")
        if any(entry.is_dir() for entry in infos):
            fail(f"{package_id}: directory entries are not permitted")
        total_uncompressed = sum(entry.file_size for entry in infos)
        if total_uncompressed > MAX_TOTAL_UNCOMPRESSED:
            fail(f"{package_id}: total uncompressed size exceeds limit")

        manifest = json.loads(read_entry(archive, "manifest.json", MAX_METADATA_BYTES))
        if manifest.get("formatVersion") != 2 or manifest.get("storageFormat") != "surah-json-v1":
            fail(f"{package_id}: unsupported inner manifest format")
        if manifest.get("packageId") != package_id:
            fail(f"{package_id}: inner package ID mismatch")
        if manifest.get("edition") != catalog_item["edition"]:
            fail(f"{package_id}: inner edition mismatch")
        if manifest.get("sourceBookId") != EXPECTED_BOOK_IDS[package_id]:
            fail(f"{package_id}: source book ID mismatch")
        if manifest.get("sourceName") != SOURCE_NAME or manifest.get("sourceUrl") != SOURCE_URL:
            fail(f"{package_id}: source identity mismatch")
        if manifest.get("licenseName") != LICENSE_NAME or manifest.get("licenseUrl") != LICENSE_URL:
            fail(f"{package_id}: license declaration mismatch")
        if BASE_DUMP_VERSION not in manifest.get("version", ""):
            fail(f"{package_id}: base dump version mismatch")
        if manifest.get("languageTag", "ar") != "ar":
            fail(f"{package_id}: language tag is not Arabic")

        license_text = read_entry(archive, "LICENSE.txt", MAX_METADATA_BYTES).decode("utf-8")
        for required in (SOURCE_NAME, SOURCE_URL, LICENSE_NAME, LICENSE_URL, manifest["version"],
                         "Source dump built at:", "Official manifest generated at:"):
            if required not in license_text:
                fail(f"{package_id}: license is missing required attribution text: {required}")
        if "Attribution" not in license_text and "attribution" not in license_text:
            fail(f"{package_id}: license is missing its attribution statement")

        fallback_ayahs = set(manifest.get("fallbackAyahs", []))
        fallback_source = manifest.get("fallbackSource")
        if package_id == "quranpedia-tafsir-ibn-kathir-dar-al-kutub":
            if fallback_ayahs != IBN_KATHIR_FALLBACK or not isinstance(fallback_source, dict):
                fail(f"{package_id}: supplemental coverage/provenance mismatch")
            if (fallback_source.get("sourceName") != SOURCE_NAME
                    or fallback_source.get("sourceUrl") != SOURCE_URL
                    or fallback_source.get("sourceBookId") != 136):
                fail(f"{package_id}: supplemental source identity mismatch")
            for field in ("bookName", "publisher", "edition", "editor", "dumpVersion"):
                if not str(fallback_source.get(field, "")).strip():
                    fail(f"{package_id}: missing fallback source {field}")
            if "Fallback source: Quranpedia book 136" not in license_text:
                fail(f"{package_id}: license omits fallback book 136 attribution")
            if any(reference not in license_text for reference in IBN_KATHIR_FALLBACK):
                fail(f"{package_id}: license omits a supplemental ayah reference")
        elif fallback_ayahs or fallback_source is not None:
            fail(f"{package_id}: unexpected supplemental fallback metadata")

        surah_files = manifest.get("surahFiles")
        if not isinstance(surah_files, dict) or len(surah_files) != 114:
            fail(f"{package_id}: inner manifest must list 114 surah files")

        aggregate = []
        seen_keys = set()
        total_ayahs = 0
        for surah_number, expected_count in enumerate(AYAH_COUNTS, start=1):
            name = f"surah-{surah_number:03d}.json"
            metadata = surah_files.get(name)
            if not isinstance(metadata, dict):
                fail(f"{package_id}: no metadata for {name}")
            payload_bytes = read_entry(archive, name, MAX_SURAH_BYTES)
            digest = hashlib.sha256(payload_bytes).hexdigest()
            if len(payload_bytes) != metadata.get("sizeBytes") or digest != metadata.get("sha256"):
                fail(f"{package_id}: inner size/hash mismatch for {name}")
            payload = json.loads(payload_bytes)
            if payload.get("surahNumber") != surah_number:
                fail(f"{package_id}: wrong surah number in {name}")
            commentary = payload.get("commentaryByAyah")
            if not isinstance(commentary, dict) or len(commentary) != metadata.get("ayahCount"):
                fail(f"{package_id}: ayah count mismatch for {name}")
            if len(commentary) != expected_count:
                fail(f"{package_id}: incomplete ayah coverage in {name}")
            for key, text in commentary.items():
                try:
                    ayah_number = int(key)
                except (TypeError, ValueError):
                    fail(f"{package_id}: invalid ayah key {surah_number}:{key}")
                if not 1 <= ayah_number <= expected_count or not isinstance(text, str) or not text.strip():
                    fail(f"{package_id}: invalid commentary at {surah_number}:{key}")
                seen_keys.add(f"{surah_number}:{ayah_number}")
            total_ayahs += len(commentary)
            aggregate.append(f"{name}\n{digest}\n")

        if total_ayahs != manifest.get("availableAyahCount"):
            fail(f"{package_id}: total available ayah count mismatch")
        if manifest.get("totalAyahCount") != 6236 or total_ayahs != 6236:
            fail(f"{package_id}: full Quran coverage is not 6,236 ayahs")
        if not fallback_ayahs.issubset(seen_keys):
            fail(f"{package_id}: a declared supplemental ayah is absent")
        aggregate_hash = hashlib.sha256("".join(aggregate).encode("utf-8")).hexdigest()
        if aggregate_hash != manifest.get("sha256"):
            fail(f"{package_id}: aggregate content SHA-256 mismatch")
        if aggregate_hash != catalog_item.get("contentSha256"):
            fail(f"{package_id}: catalog/inner content SHA-256 mismatch")

    return {
        "package": package_id,
        "bytes": archive_size,
        "outerSha256": outer_hash,
        "contentSha256": aggregate_hash,
        "ayahs": total_ayahs,
        "surahFiles": 114,
        "result": "PASS",
    }


def main() -> int:
    root = Path(sys.argv[1] if len(sys.argv) > 1 else "quran-content-source")
    catalog_path = root / "tafsir-catalog.json"
    signed_catalog_result = verify_signed_quran_catalog(root)
    print(json.dumps(signed_catalog_result, ensure_ascii=False, sort_keys=True))
    catalog = json.loads(catalog_path.read_text(encoding="utf-8"))
    packages = catalog.get("packages", [])
    if {item.get("packageId") for item in packages} != set(EXPECTED_BOOK_IDS):
        fail("tafsir catalog package set does not match the four expected editions")
    for item in packages:
        print(json.dumps(validate_package(root, item), ensure_ascii=False, sort_keys=True))
    print("All four existing Quranpedia tafsir archives passed outer and inner integrity checks.")
    return 0


if __name__ == "__main__":
    try:
        raise SystemExit(main())
    except Exception as error:  # fail closed in CI
        print(f"ERROR: {error}", file=sys.stderr)
        raise SystemExit(1)
