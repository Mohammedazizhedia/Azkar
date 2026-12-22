#!/usr/bin/env python3
"""Build low-memory, per-surah Quranpedia tafsir packages for Azkar V2."""
from __future__ import annotations

import argparse
import gzip
import hashlib
import html
from html.parser import HTMLParser
import json
from pathlib import Path
import re
import zipfile

TOTAL_AYAHS = 6236
AYAH_COUNTS = (
    7, 286, 200, 176, 120, 165, 206, 75, 129, 109, 123, 111, 43, 52, 99, 128, 111, 110, 98, 135,
    112, 78, 118, 64, 77, 227, 93, 88, 69, 60, 34, 30, 73, 54, 45, 83, 182, 88, 75, 85, 54, 53, 89,
    59, 37, 35, 38, 29, 18, 45, 60, 49, 62, 55, 78, 96, 29, 22, 24, 13, 14, 11, 11, 18, 12, 12, 30,
    52, 52, 44, 28, 28, 20, 56, 40, 31, 50, 40, 46, 42, 29, 19, 36, 25, 22, 17, 19, 26, 30, 20, 15,
    21, 11, 8, 8, 19, 5, 8, 8, 11, 11, 8, 3, 9, 5, 4, 7, 3, 6, 3, 5, 4, 5, 6,
)
SOURCE_NAME = "Quranpedia.net"
SOURCE_URL = "https://quranpedia.net"
LICENSE_NAME = "Quranpedia Official Dump Usage Policy"
LICENSE_URL = "https://quranpedia.net/api-docs#usage-policy"
BASE_DUMP_VERSION = "2026-08-10"

BOOKS = {
    2: {"package_id": "quranpedia-tafsir-al-baghawi", "edition": "AL_BAGHAWI", "minimum": 6236},
    3: {"package_id": "quranpedia-tafsir-al-saadi", "edition": "AS_SA_DI", "minimum": 6236},
    4: {"package_id": "quranpedia-tafsir-at-tabari", "edition": "AT_TABARI", "minimum": 6236},
    331: {"package_id": "quranpedia-tafsir-ibn-kathir-dar-al-kutub", "edition": "IBN_KATHIR", "minimum": 6236},
}


class PlainTextHTML(HTMLParser):
    BLOCKS = {"p", "div", "br", "h1", "h2", "h3", "h4", "li", "blockquote", "section", "article", "tr"}

    def __init__(self):
        super().__init__(convert_charrefs=True)
        self.parts = []

    def handle_starttag(self, tag, attrs):
        if tag in self.BLOCKS:
            self.parts.append("\n")
        if tag == "li":
            self.parts.append("• ")

    def handle_endtag(self, tag):
        if tag in self.BLOCKS:
            self.parts.append("\n")

    def handle_data(self, data):
        self.parts.append(data)


def clean_commentary(content_rows):
    parts = []
    for row in content_rows:
        raw = str(row.get("text", "")).strip()
        if not raw:
            continue
        parser = PlainTextHTML()
        parser.feed(raw)
        parser.close()
        text = html.unescape("".join(parser.parts)).replace("\r", "\n").replace("\x00", "")
        text = re.sub(r"[ \t]+\n", "\n", text)
        text = re.sub(r"\n[ \t]+", "\n", text)
        text = re.sub(r"\n{3,}", "\n\n", text).strip()
        if text:
            parts.append(text)
    return "\n\n".join(parts).strip()


def sha256(data):
    return hashlib.sha256(data).hexdigest()


def load_source(source_dir, book_id):
    path = source_dir / "Tafsir" / f"tafsir-book-{book_id}.json.gz"
    if not path.is_file():
        raise RuntimeError(f"Missing Quranpedia dump: {path}")
    return json.loads(gzip.decompress(path.read_bytes()))


def validate_freshness(source_dir, manifest):
    """Verify every selected dump against Quranpedia's current per-file manifest.

    The changes endpoint is capped at 1,000 rows per content type. A truncated
    global delta must not invalidate official dump files that independently
    match the current manifest's byte count and SHA-256. Per-file built_at is
    retained in package provenance so older-but-current official files remain
    explicitly distinguishable from newer ones.
    """
    manifest_version = str(manifest.get("version", "")).strip()
    manifest_generated_at = str(manifest.get("generated_at", "")).strip()
    if not manifest_version or not manifest_generated_at:
        raise RuntimeError("Quranpedia manifest version/generated_at is missing.")

    target_ids = set(BOOKS) | {136}
    removed = {
        int(book_id)
        for item in manifest.get("removed_books", [])
        for book_id in item.get("books", [])
    }
    if target_ids & removed:
        raise RuntimeError(f"Quranpedia removed selected tafsir books: {sorted(target_ids & removed)}")

    files = {
        str(item.get("name", "")): item
        for item in manifest.get("files", [])
        if isinstance(item, dict)
    }
    source_file_built_at = {}
    for book_id in sorted(target_ids):
        filename = f"tafsir-book-{book_id}.json.gz"
        metadata = files.get(filename)
        if not metadata:
            raise RuntimeError(f"Official Quranpedia manifest does not list {filename}.")
        path = source_dir / "Tafsir" / filename
        if not path.is_file():
            raise RuntimeError(f"Missing official Quranpedia dump: {filename}.")
        raw = path.read_bytes()
        expected_size = int(metadata.get("bytes", -1))
        expected_sha = str(metadata.get("sha256", "")).strip().lower()
        if len(raw) != expected_size:
            raise RuntimeError(
                f"{filename} size mismatch: downloaded={len(raw)} manifest={expected_size}."
            )
        actual_sha = sha256(raw)
        if not expected_sha or actual_sha != expected_sha:
            raise RuntimeError(f"{filename} SHA-256 does not match the official Quranpedia manifest.")

        built_at = str(metadata.get("built_at", "")).strip()
        if len(built_at) < 10:
            raise RuntimeError(f"{filename} has no valid per-file built_at timestamp.")
        try:
            source = json.loads(gzip.decompress(raw))
        except Exception as exc:
            raise RuntimeError(f"{filename} is not a valid gzip JSON dump: {exc}") from exc
        book = source.get("book") or {}
        license_data = source.get("license") or {}
        if int(book.get("id", -1)) != book_id:
            raise RuntimeError(f"{filename} contains the wrong Quranpedia book ID.")
        if (book.get("language") or {}).get("code") != "ar":
            raise RuntimeError(f"{filename} is not an Arabic tafsir dump.")
        if license_data.get("source") != SOURCE_URL:
            raise RuntimeError(f"{filename} does not identify the official Quranpedia source.")
        source_version = str(license_data.get("version", "")).strip()
        if source_version != built_at[:10]:
            raise RuntimeError(
                f"{filename} license.version={source_version or 'missing'} does not match "
                f"official built_at date {built_at[:10]}."
            )
        source_file_built_at[book_id] = built_at

    return manifest_version, manifest_generated_at, source_file_built_at


def build_one(source_dir, output_dir, book_id, manifest_version, manifest_generated_at, source_file_built_at):
    spec = BOOKS[book_id]
    source = load_source(source_dir, book_id)
    book = source.get("book") or {}
    license_data = source.get("license") or {}
    if int(book.get("id", -1)) != book_id:
        raise RuntimeError(f"Book id mismatch: {book_id}")
    if (book.get("language") or {}).get("code") != "ar":
        raise RuntimeError(f"Book {book_id} is not Arabic.")
    if license_data.get("source") != SOURCE_URL:
        raise RuntimeError(f"Book {book_id} does not carry the Quranpedia source marker.")
    source_version = str(license_data.get("version", "")).strip()
    if not source_version:
        raise RuntimeError(f"Book {book_id} has no source version.")
    rows = source.get("ayahs")
    if not isinstance(rows, list):
        raise RuntimeError(f"Book {book_id} has no ayah rows.")

    by_surah = {surah: {} for surah in range(1, 115)}
    seen = set()
    empty = []
    for row in rows:
        surah, ayah = int(row["surah"]), int(row["ayah"])
        key = (surah, ayah)
        if key in seen:
            raise RuntimeError(f"Duplicate ayah {surah}:{ayah} in book {book_id}.")
        if not 1 <= surah <= 114 or not 1 <= ayah <= AYAH_COUNTS[surah - 1]:
            raise RuntimeError(f"Invalid ayah key {surah}:{ayah} in book {book_id}.")
        seen.add(key)
        commentary = clean_commentary(row.get("content") or [])
        if not commentary:
            empty.append(f"{surah}:{ayah}")
            continue
        by_surah[surah][str(ayah)] = commentary

    fallback_used = []
    fallback_source = None
    if book_id == 331:
        # The Dar al-Kutub edition lacks eight ayah records. Fill only those
        # exact keys from the separately catalogued Dar Taybah edition (book 136).
        # Keep the mixed-edition provenance explicit; never silently relabel it.
        fallback_source = load_source(source_dir, 136)
        fallback_book = fallback_source.get("book") or {}
        fallback_license = fallback_source.get("license") or {}
        if int(fallback_book.get("id", -1)) != 136 or (fallback_book.get("language") or {}).get("code") != "ar":
            raise RuntimeError("Ibn Kathir fallback book metadata is invalid.")
        if fallback_license.get("source") != SOURCE_URL or not fallback_license.get("version"):
            raise RuntimeError("Ibn Kathir fallback source marker/version is invalid.")
        fallback_rows = {}
        for row in fallback_source.get("ayahs", []):
            key = (int(row["surah"]), int(row["ayah"]))
            if key in fallback_rows:
                raise RuntimeError(f"Duplicate supplemental Ibn Kathir ayah {key[0]}:{key[1]} in book 136.")
            fallback_rows[key] = row
        all_keys = {(surah, ayah) for surah, count in enumerate(AYAH_COUNTS, start=1) for ayah in range(1, count + 1)}
        expected_fallback = {
            (16, 73), (82, 13), (82, 14), (82, 15),
            (82, 16), (82, 17), (82, 18), (82, 19),
        }
        missing_primary = all_keys - seen
        if missing_primary != expected_fallback:
            actual = sorted(f"{surah}:{ayah}" for surah, ayah in missing_primary)
            expected = sorted(f"{surah}:{ayah}" for surah, ayah in expected_fallback)
            raise RuntimeError(
                "Ibn Kathir Dar al-Kutub source has an unexpected missing-ayah set; "
                f"expected={expected}; actual={actual}."
            )
        for surah, ayah in sorted(expected_fallback):
            row = fallback_rows.get((surah, ayah))
            commentary = clean_commentary((row or {}).get("content") or [])
            if not commentary:
                raise RuntimeError(f"Ibn Kathir supplemental book 136 has no text for {surah}:{ayah}.")
            by_surah[surah][str(ayah)] = commentary
            seen.add((surah, ayah))
            fallback_used.append(f"{surah}:{ayah}")

    total = sum(len(values) for values in by_surah.values())
    all_ayahs = {(surah, ayah) for surah, count in enumerate(AYAH_COUNTS, start=1) for ayah in range(1, count + 1)}
    missing = sorted(all_ayahs - seen)
    if total < spec["minimum"] or missing or empty:
        raise RuntimeError(
            f"{spec['package_id']} coverage failed: {total} entries; "
            f"missing={len(missing)}; empty={len(empty)}; minimum={spec['minimum']}."
        )

    surah_payloads = {}
    surah_files = {}
    for surah in range(1, 115):
        payload = {
            "surahNumber": surah,
            "commentaryByAyah": by_surah[surah],
        }
        data = json.dumps(payload, ensure_ascii=False, separators=(",", ":")).encode("utf-8")
        filename = f"surah-{surah:03d}.json"
        surah_payloads[filename] = data
        surah_files[filename] = {
            "sha256": sha256(data),
            "sizeBytes": len(data),
            "ayahCount": len(by_surah[surah]),
        }

    aggregate_material = "".join(
        f"{name}\n{surah_files[name]['sha256']}\n" for name in sorted(surah_files)
    ).encode("utf-8")
    content_sha = sha256(aggregate_material)
    author = (book.get("author") or {}).get("full_name") or (book.get("author") or {}).get("ar_name") or "غير محدد"
    publisher = book.get("nasher") or "غير محدد"
    editor = book.get("mohaqeq") or "غير محدد"
    edition = book.get("edition") or "غير محدد"
    author_or_publisher = f"{author} — {publisher}؛ الطبعة: {edition}؛ التحقيق: {editor}"
    package_version = f"{BASE_DUMP_VERSION}+source-{source_version}+manifest-{manifest_version}"

    manifest = {
        "formatVersion": 2,
        "storageFormat": "surah-json-v1",
        "packageId": spec["package_id"],
        "edition": spec["edition"],
        "authorOrPublisher": author_or_publisher,
        "sourceName": SOURCE_NAME,
        "sourceUrl": SOURCE_URL,
        "licenseName": LICENSE_NAME,
        "licenseUrl": LICENSE_URL,
        "version": package_version,
        "sha256": content_sha,
        "languageTag": "ar",
        "isOptionalDownload": True,
        "sourceBookId": book_id,
        "sourceBookName": book.get("name"),
        "sourceDumpVersion": source_version,
        "sourceManifestVersion": manifest_version,
        "sourceManifestGeneratedAt": manifest_generated_at,
        "sourceFileBuiltAt": source_file_built_at[book_id],
        "availableAyahCount": total,
        "totalAyahCount": TOTAL_AYAHS,
        "coveragePercent": round(total * 100.0 / TOTAL_AYAHS, 4),
        "missingAyahs": [f"{s}:{a}" for s, a in missing],
        "fallbackAyahs": fallback_used,
        "fallbackSource": ({
            "sourceName": SOURCE_NAME,
            "sourceUrl": SOURCE_URL,
            "sourceBookId": 136,
            "bookName": (fallback_source.get("book") or {}).get("name"),
            "publisher": (fallback_source.get("book") or {}).get("nasher"),
            "edition": (fallback_source.get("book") or {}).get("edition"),
            "editor": (fallback_source.get("book") or {}).get("mohaqeq"),
            "dumpVersion": str((fallback_source.get("license") or {}).get("version", "")),
            "builtAt": source_file_built_at[136],
        } if fallback_source else None),
        "sourcePublisher": publisher,
        "sourceEditor": editor,
        "sourceEdition": edition,
        "surahFiles": surah_files,
    }
    manifest_bytes = json.dumps(manifest, ensure_ascii=False, separators=(",", ":")).encode("utf-8")
    license_text = "\n".join([
        "Quranpedia.net — Official Tafsir Offline Package",
        f"Source: {SOURCE_NAME} ({SOURCE_URL})",
        f"License: {LICENSE_NAME}",
        f"License URL: {LICENSE_URL}",
        f"Package version: {package_version}",
        f"Official Quranpedia book id: {book_id}",
        f"Book: {book.get('name')}",
        f"Author: {author}",
        f"Publisher: {publisher}",
        f"Edition: {edition}",
        f"Editor: {editor}",
        f"Source dump version: {source_version}",
        f"Quranpedia manifest version: {manifest_version}",
        f"Source dump built at: {source_file_built_at[book_id]}",
        f"Official manifest generated at: {manifest_generated_at}",
        *([f"Fallback source: Quranpedia book 136 — {(fallback_source.get('book') or {}).get('nasher')}; "
           f"edition: {(fallback_source.get('book') or {}).get('edition')}; "
           f"editor: {(fallback_source.get('book') or {}).get('mohaqeq')}.",
           f"Fallback source dump built at: {source_file_built_at[136]}",
           "Fallback ayah keys: " + ", ".join(fallback_used)] if fallback_used else []),
        "",
        "Arabic license notice:",
        str(license_data.get("ar", "")),
        "",
        "English license notice:",
        str(license_data.get("en", "")),
        "",
        "Attribution for this downloadable package: Quranpedia.net — https://quranpedia.net",
    ]).encode("utf-8")

    output_dir.mkdir(parents=True, exist_ok=True)
    output_path = output_dir / f"{spec['package_id']}.zip"
    with zipfile.ZipFile(output_path, "w", compression=zipfile.ZIP_DEFLATED, compresslevel=9) as archive:
        members = [("manifest.json", manifest_bytes), ("LICENSE.txt", license_text)]
        members.extend(sorted(surah_payloads.items()))
        for name, data in members:
            info = zipfile.ZipInfo(name, date_time=(2026, 12, 16, 0, 0, 0))
            info.compress_type = zipfile.ZIP_DEFLATED
            info.external_attr = 0o644 << 16
            archive.writestr(info, data, compress_type=zipfile.ZIP_DEFLATED, compresslevel=9)

    package_bytes = output_path.read_bytes()
    return {
        "bookId": book_id,
        "packageId": spec["package_id"],
        "edition": spec["edition"],
        "bookName": book.get("name"),
        "author": author,
        "publisher": publisher,
        "sourceEdition": edition,
        "sourceDumpVersion": source_version,
        "sourceManifestGeneratedAt": manifest_generated_at,
        "sourceFileBuiltAt": source_file_built_at[book_id],
        "availableAyahCount": total,
        "totalAyahCount": TOTAL_AYAHS,
        "coveragePercent": round(total * 100.0 / TOTAL_AYAHS, 4),
        "missingAyahs": [f"{s}:{a}" for s, a in missing],
        "archiveSizeBytes": len(package_bytes),
        "archiveSha256": sha256(package_bytes),
        "contentSha256": content_sha,
        "file": output_path.name,
    }


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--source-dir", required=True, type=Path)
    parser.add_argument("--output-dir", required=True, type=Path)
    args = parser.parse_args()
    manifest_path = args.source_dir / "Licenses" / "manifest.json"
    if not manifest_path.is_file():
        raise SystemExit("Official Quranpedia manifest is required.")
    manifest = json.loads(manifest_path.read_text(encoding="utf-8"))
    manifest_version, manifest_generated_at, source_file_built_at = validate_freshness(
        args.source_dir, manifest
    )
    index = {
        "source": SOURCE_URL,
        "manifestVersion": manifest_version,
        "manifestGeneratedAt": manifest_generated_at,
        "baseDumpVersion": BASE_DUMP_VERSION,
        "freshnessVerification": "official-manifest-file-size-and-sha256",
        "verifiedSourceBooks": {
            str(book_id): source_file_built_at[book_id]
            for book_id in sorted(set(BOOKS) | {136})
        },
        "storageFormat": "surah-json-v1",
        "packages": [],
    }
    for book_id in sorted(BOOKS):
        item = build_one(
            args.source_dir, args.output_dir, book_id, manifest_version,
            manifest_generated_at, source_file_built_at
        )
        index["packages"].append(item)
        print(
            f"PACKAGE_OK | {item['packageId']} | {item['availableAyahCount']}/{TOTAL_AYAHS} "
            f"({item['coveragePercent']}%) | {item['archiveSizeBytes']} bytes | {item['archiveSha256']}"
        )
    index_path = args.output_dir / "package-index.json"
    index_path.write_text(json.dumps(index, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    print(f"PACKAGE_INDEX | {index_path}")


if __name__ == "__main__":
    main()
