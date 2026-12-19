#!/usr/bin/env python3
"""Build a source-preserving offline Al-Tafsir Al-Muyassar package from QuranEnc."""
from __future__ import annotations

import argparse
import gzip
import hashlib
import json
import urllib.request
import zipfile
from pathlib import Path

CATALOG_URL = "https://raw.githubusercontent.com/m-alhamry/Quran-text-assets/main/api/v1/catalog.json"
EDITION_ID = "ar_qe_arabic_moyassar"
EXPECTED_SOURCE_SHA256 = "0be5879f4792c674d1a58a202cec0e3420fab11b67559887f17fc1797d892ff8"
EXPECTED_SOURCE_SIZE = 576205
EXPECTED_SOURCE_VERSION = "1.0.1"
SOURCE_NAME = "QuranEnc.com"
SOURCE_URL = "https://quranenc.com/en/browse/arabic_moyassar"
TERMS_URL = "https://quranenc.com/en/home/api/terms"
LICENSE_NAME = "QuranEnc Reuse Conditions"
AUTHOR = "Arabic Language - At-Tafsir Al-Muyassar"


def fetch(url: str, target: Path | None = None) -> bytes:
    request = urllib.request.Request(url, headers={"User-Agent": "Azkar-Tafsir-Offline-Publisher/1.0"})
    with urllib.request.urlopen(request, timeout=90) as response:
        data = response.read()
    if target is not None:
        target.parent.mkdir(parents=True, exist_ok=True)
        target.write_bytes(data)
    return data


def sha256(data: bytes) -> str:
    return hashlib.sha256(data).hexdigest()


def main() -> None:
    parser = argparse.ArgumentParser()
    parser.add_argument("--output", default="dist/tafsir")
    args = parser.parse_args()
    out = Path(args.output)
    out.mkdir(parents=True, exist_ok=True)

    catalog_bytes = fetch(CATALOG_URL)
    catalog = json.loads(catalog_bytes.decode("utf-8"))
    editions = catalog.get("editions", [])
    edition = next((item for item in editions if item.get("id") == EDITION_ID), None)
    if edition is None or not edition.get("enabled"):
        raise SystemExit("The approved QuranEnc Al-Muyassar edition is not enabled in the source catalogue.")
    if edition.get("version") != EXPECTED_SOURCE_VERSION:
        raise SystemExit(f"Unexpected QuranEnc edition version: {edition.get('version')}")
    if edition.get("sha256") != EXPECTED_SOURCE_SHA256 or edition.get("sizeBytes") != EXPECTED_SOURCE_SIZE:
        raise SystemExit("QuranEnc catalogue hash/size changed; stop for source review.")
    if edition.get("sourceUrl") != SOURCE_URL:
        raise SystemExit("QuranEnc source URL changed; stop for source review.")
    urls = edition.get("urls") or []
    if not urls:
        raise SystemExit("No QuranEnc source package URLs were published.")

    source_bytes = fetch(urls[0], out / "quranenc-arabic-muyassar-v1.0.1.json.gz")
    if len(source_bytes) != EXPECTED_SOURCE_SIZE or sha256(source_bytes) != EXPECTED_SOURCE_SHA256:
        raise SystemExit("The compressed QuranEnc source package failed its pinned size/hash check.")
    source_json = json.loads(gzip.decompress(source_bytes).decode("utf-8"))
    if source_json.get("schemaVersion") != 1:
        raise SystemExit("Unsupported QuranEnc package schema.")
    source_edition = source_json.get("edition", {})
    if source_edition.get("id") != EDITION_ID or source_edition.get("version") != EXPECTED_SOURCE_VERSION:
        raise SystemExit("QuranEnc package edition metadata does not match the pinned catalogue.")

    verses = source_json.get("verses")
    if not isinstance(verses, dict) or len(verses) != 114:
        raise SystemExit("QuranEnc package does not contain all 114 surahs.")
    entries = []
    seen = set()
    for surah_key in sorted(verses, key=lambda value: int(value)):
        ayahs = verses[surah_key]
        if not isinstance(ayahs, dict):
            raise SystemExit(f"Invalid ayah map for surah {surah_key}.")
        for ayah_key in sorted(ayahs, key=lambda value: int(value)):
            item = ayahs[ayah_key]
            text = item.get("text")
            if not isinstance(text, str) or not text.strip():
                raise SystemExit(f"Empty tafsir text at {surah_key}:{ayah_key}.")
            commentary = text
            footnotes = item.get("footnotes")
            if isinstance(footnotes, str) and footnotes:
                commentary += "\n\n" + footnotes
            elif isinstance(footnotes, list) and footnotes:
                commentary += "\n\n" + "\n".join(str(note) for note in footnotes)
            surah_number = int(surah_key)
            ayah_number = int(ayah_key)
            key = (surah_number, ayah_number)
            if key in seen:
                raise SystemExit(f"Duplicate QuranEnc ayah {key}.")
            seen.add(key)
            entries.append({
                "surahNumber": surah_number,
                "ayahNumber": ayah_number,
                "commentary": commentary,
            })
    if len(entries) != 6236:
        raise SystemExit(f"Expected 6236 tafsir entries, found {len(entries)}.")

    entries_bytes = json.dumps({"entries": entries}, ensure_ascii=False, separators=(",", ":")).encode("utf-8")
    manifest = {
        "packageId": EDITION_ID,
        "edition": "AL_MUYASSAR",
        "authorOrPublisher": AUTHOR,
        "sourceName": SOURCE_NAME,
        "sourceUrl": SOURCE_URL,
        "licenseName": LICENSE_NAME,
        "licenseUrl": TERMS_URL,
        "version": EXPECTED_SOURCE_VERSION,
        "sha256": sha256(entries_bytes),
        "languageTag": "ar",
        "isOptionalDownload": True,
    }
    manifest_bytes = (json.dumps(manifest, ensure_ascii=False, separators=(",", ":")) + "\n").encode("utf-8")
    license_text = (
        "QuranEnc.com — التفسير الميسر\n"
        f"Author/edition: {AUTHOR}\n"
        f"Version: {EXPECTED_SOURCE_VERSION}\n"
        f"Source: {SOURCE_URL}\n"
        f"Reuse terms: {TERMS_URL}\n\n"
        "Preserve the original commentary and footnotes unchanged. Clearly attribute QuranEnc.com and "
        "the edition/version. Do not add, delete or modify source content. Report scholarly or linguistic "
        "corrections to QuranEnc.com; update the local copy when a newer official version is released.\n"
    ).encode("utf-8")

    package_path = out / "tafsir-al-muyassar-v1.0.1.zip"
    with zipfile.ZipFile(package_path, "w", compression=zipfile.ZIP_DEFLATED, compresslevel=9) as package:
        package.writestr("manifest.json", manifest_bytes)
        package.writestr("entries.json", entries_bytes)
        package.writestr("LICENSE.txt", license_text)

    report = {
        "source_catalog_url": CATALOG_URL,
        "source_package_url": urls[0],
        "source_package_sha256": sha256(source_bytes),
        "source_package_size_bytes": len(source_bytes),
        "source_name": SOURCE_NAME,
        "source_version": EXPECTED_SOURCE_VERSION,
        "edition": EDITION_ID,
        "surah_count": len(verses),
        "ayah_entry_count": len(entries),
        "entries_sha256": sha256(entries_bytes),
        "offline_package": package_path.name,
        "offline_package_sha256": sha256(package_path.read_bytes()),
        "offline_package_size_bytes": package_path.stat().st_size,
        "reuse_terms": TERMS_URL,
        "note": "Original QuranEnc text and footnotes are preserved verbatim; only the transport format is converted to Azkar's existing offline tafsir manifest/entries schema.",
    }
    (out / "report.json").write_text(json.dumps(report, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    print(json.dumps(report, ensure_ascii=False, indent=2))


if __name__ == "__main__":
    main()
