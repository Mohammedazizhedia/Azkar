#!/usr/bin/env python3
"""Build independently verifiable offline tafsir ZIPs from official Quranpedia dumps.

The source dumps are not republished unchanged: only the selected, licensed tafsir
content is transformed into the app's manifest.json + entries.json + LICENSE.txt
contract. The source version and delta-sync watermark are recorded in every package.
"""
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
LICENSE_NAME = "Quranpedia App Use + Dataset Attribution"
LICENSE_URL = "https://quranpedia.net/api-docs#usage-policy"

BOOKS = {
    2: {
        "package_id": "quranpedia-tafsir-al-baghawi",
        "edition": "AL_BAGHAWI",
        "label": "Tafsir al-Baghawi",
        "minimum": TOTAL_AYAHS,
    },
    3: {
        "package_id": "quranpedia-tafsir-al-saadi",
        "edition": "AS_SA_DI",
        "label": "Tafsir al-Saadi",
        "minimum": TOTAL_AYAHS,
    },
    4: {
        "package_id": "quranpedia-tafsir-at-tabari",
        "edition": "AT_TABARI",
        "label": "Tafsir al-Tabari",
        "minimum": TOTAL_AYAHS,
    },
    331: {
        "package_id": "quranpedia-tafsir-ibn-kathir-dar-al-kutub",
        "edition": "IBN_KATHIR",
        "label": "Tafsir Ibn Kathir — Dar al-Kutub al-Ilmiyya edition",
        "minimum": 6200,
    },
}


class PlainTextHTML(HTMLParser):
    BLOCK_TAGS = {
        "p", "div", "br", "h1", "h2", "h3", "h4", "li",
        "blockquote", "section", "article", "tr",
    }

    def __init__(self) -> None:
        super().__init__(convert_charrefs=True)
        self.parts: list[str] = []

    def handle_starttag(self, tag: str, attrs) -> None:
        if tag in self.BLOCK_TAGS:
            self.parts.append("\n")
        if tag == "li":
            self.parts.append("• ")

    def handle_endtag(self, tag: str) -> None:
        if tag in self.BLOCK_TAGS:
            self.parts.append("\n")

    def handle_data(self, data: str) -> None:
        self.parts.append(data)


def clean_commentary(content_rows: list[dict]) -> str:
    rendered: list[str] = []
    for part in content_rows:
        raw = str(part.get("text", "")).strip()
        if not raw:
            continue
        parser = PlainTextHTML()
        parser.feed(raw)
        parser.close()
        text = html.unescape("".join(parser.parts))
        text = text.replace("\r", "\n").replace("\x00", "")
        text = re.sub(r"[ \t]+\n", "\n", text)
        text = re.sub(r"\n[ \t]+", "\n", text)
        text = re.sub(r"\n{3,}", "\n\n", text).strip()
        if text:
            rendered.append(text)
    return "\n\n".join(rendered).strip()


def sha256(data: bytes) -> str:
    return hashlib.sha256(data).hexdigest()


def load_source(source_dir: Path, book_id: int) -> dict:
    path = source_dir / "Tafsir" / f"tafsir-book-{book_id}.json.gz"
    if not path.is_file():
        raise RuntimeError(f"Missing official source dump: {path}")
    return json.loads(gzip.decompress(path.read_bytes()))


def validate_source_freshness(source_dir: Path, manifest: dict, changes: dict) -> tuple[str, str]:
    current_manifest_version = str(manifest.get("version", "")).strip()
    if not current_manifest_version:
        raise RuntimeError("Quranpedia manifest has no current version.")
    delta = changes.get("changes", {}).get("ayah_book_contents", {})
    if delta.get("truncated"):
        raise RuntimeError("Quranpedia tafsir delta feed is truncated; refusing to publish stale packages.")
    changed_rows = delta.get("rows", [])
    target_ids = set(BOOKS)
    relevant = [
        row for row in changed_rows
        if int(row.get("book", row.get("book_id", -1))) in target_ids
    ]
    if relevant:
        sample = relevant[:5]
        raise RuntimeError(
            "Tafsir content changed since the base dump; refetch deltas before packaging: "
            + json.dumps(sample, ensure_ascii=False)
        )
    removed_ids = {
        int(book_id)
        for item in changes.get("removed", [])
        for book_id in item.get("books", [])
    }
    blocked = sorted(target_ids & removed_ids)
    if blocked:
        raise RuntimeError(f"Quranpedia removed selected books for copyright reasons: {blocked}")
    book_changes = changes.get("changes", {}).get("books", {})
    if book_changes.get("truncated"):
        raise RuntimeError("Quranpedia book metadata delta feed is truncated.")
    changed_book_ids = {
        int(row.get("book", -1)) for row in book_changes.get("rows", [])
    }
    changed_selected = sorted(target_ids & changed_book_ids)
    if changed_selected:
        raise RuntimeError(f"Selected Quranpedia book metadata changed; refresh source metadata: {changed_selected}")
    until = str(changes.get("until", "")).strip()
    if not until:
        raise RuntimeError("Quranpedia changes feed has no sync watermark.")
    return current_manifest_version, until


def build_package(source_dir: Path, output_dir: Path, book_id: int, manifest_version: str, verified_through: str) -> dict:
    spec = BOOKS[book_id]
    source = load_source(source_dir, book_id)
    book = source.get("book") or {}
    license_data = source.get("license") or {}
    if int(book.get("id", -1)) != book_id:
        raise RuntimeError(f"Book id mismatch in dump {book_id}.")
    if (book.get("language") or {}).get("code") != "ar":
        raise RuntimeError(f"Book {book_id} is not Arabic.")
    if license_data.get("source") != SOURCE_URL:
        raise RuntimeError(f"Book {book_id} does not carry the official Quranpedia source marker.")
    source_version = str(license_data.get("version", "")).strip()
    if not source_version:
        raise RuntimeError(f"Book {book_id} has no source dump version.")

    rows = source.get("ayahs")
    if not isinstance(rows, list):
        raise RuntimeError(f"Book {book_id} has no ayah records.")
    seen: set[tuple[int, int]] = set()
    entries: list[dict] = []
    empty: list[str] = []
    for row in rows:
        surah = int(row["surah"])
        ayah = int(row["ayah"])
        key = (surah, ayah)
        if key in seen:
            raise RuntimeError(f"Book {book_id} repeats ayah {surah}:{ayah}.")
        seen.add(key)
        if not 1 <= surah <= 114 or not 1 <= ayah <= AYAH_COUNTS[surah - 1]:
            raise RuntimeError(f"Book {book_id} has an invalid ayah key {surah}:{ayah}.")
        commentary = clean_commentary(row.get("content") or [])
        if not commentary:
            empty.append(f"{surah}:{ayah}")
            continue
        entries.append({
            "surahNumber": surah,
            "ayahNumber": ayah,
            "commentary": commentary,
        })

    if len(entries) < spec["minimum"] or empty:
        raise RuntimeError(
            f"{spec['label']} coverage failed: {len(entries)} entries, "
            f"{len(empty)} empty records; minimum={spec['minimum']}."
        )
    entries.sort(key=lambda item: (item["surahNumber"], item["ayahNumber"]))
    all_ayahs = {(surah, ayah) for surah, count in enumerate(AYAH_COUNTS, start=1) for ayah in range(1, count + 1)}
    missing_ayahs = sorted(all_ayahs - seen)
    entries_bytes = json.dumps(
        {"entries": entries},
        ensure_ascii=False,
        separators=(",", ":"),
    ).encode("utf-8")

    author = (book.get("author") or {}).get("full_name") or (book.get("author") or {}).get("ar_name") or "غير محدد"
    publisher = book.get("nasher") or "غير محدد"
    editor = book.get("mohaqeq") or "غير محدد"
    edition = book.get("edition") or "غير محدد"
    author_or_publisher = f"{author} — {publisher}؛ الطبعة: {edition}؛ التحقيق: {editor}"
    package_version = f"{source_version}+verified-{verified_through[:10]}"

    manifest_json = {
        "packageId": spec["package_id"],
        "edition": spec["edition"],
        "authorOrPublisher": author_or_publisher,
        "sourceName": SOURCE_NAME,
        "sourceUrl": SOURCE_URL,
        "licenseName": LICENSE_NAME,
        "licenseUrl": LICENSE_URL,
        "version": package_version,
        "sha256": sha256(entries_bytes),
        "languageTag": "ar",
        "isOptionalDownload": True,
        "sourceBookId": book_id,
        "sourceBookName": book.get("name"),
        "sourceDumpVersion": source_version,
        "sourceManifestVersion": manifest_version,
        "syncVerifiedThrough": verified_through,
        "availableAyahCount": len(entries),
        "totalAyahCount": TOTAL_AYAHS,
        "coveragePercent": round(len(entries) * 100.0 / TOTAL_AYAHS, 4),
        "sourcePublisher": publisher,
        "sourceEditor": editor,
        "sourceEdition": edition,
    }
    manifest_bytes = json.dumps(manifest_json, ensure_ascii=False, separators=(",", ":")).encode("utf-8")
    license_text = "\n".join([
        "Quranpedia.net — Official Tafsir Offline Package",
        f"Source: {SOURCE_NAME} ({SOURCE_URL})",
        f"Official Quranpedia book id: {book_id}",
        f"Book: {book.get('name')}",
        f"Author: {author}",
        f"Publisher: {publisher}",
        f"Edition: {edition}",
        f"Editor: {editor}",
        f"Package version: {package_version}",
        f"License: {LICENSE_NAME}",
        f"License URL: {LICENSE_URL}",
        f"Source dump version: {source_version}",
        f"Quranpedia manifest version: {manifest_version}",
        f"Delta feed checked through: {verified_through}",
        "",
        "Arabic license notice:",
        str(license_data.get("ar", "")),
        "",
        "English license notice:",
        str(license_data.get("en", "")),
        "",
        f"Usage policy: {LICENSE_URL}",
        f"Attribution for this downloadable package: Quranpedia.net — {SOURCE_URL}",
    ])
    license_bytes = license_text.encode("utf-8")

    output_dir.mkdir(parents=True, exist_ok=True)
    output_path = output_dir / f"{spec['package_id']}.zip"
    with zipfile.ZipFile(output_path, "w", compression=zipfile.ZIP_DEFLATED, compresslevel=9) as archive:
        for name, data in (
            ("manifest.json", manifest_bytes),
            ("entries.json", entries_bytes),
            ("LICENSE.txt", license_bytes),
        ):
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
        "syncVerifiedThrough": verified_through,
        "availableAyahCount": len(entries),
        "totalAyahCount": TOTAL_AYAHS,
        "coveragePercent": round(len(entries) * 100.0 / TOTAL_AYAHS, 4),
        "missingAyahs": [f"{surah}:{ayah}" for surah, ayah in missing_ayahs],
        "archiveSizeBytes": len(package_bytes),
        "archiveSha256": sha256(package_bytes),
        "entriesSha256": sha256(entries_bytes),
        "file": output_path.name,
    }


def main() -> None:
    parser = argparse.ArgumentParser()
    parser.add_argument("--source-dir", required=True, type=Path)
    parser.add_argument("--output-dir", required=True, type=Path)
    args = parser.parse_args()

    manifest_path = args.source_dir / "Licenses" / "manifest.json"
    changes_path = args.source_dir / "Licenses" / "changes-since-2026-08-10.json"
    if not manifest_path.is_file() or not changes_path.is_file():
        raise SystemExit("Official Quranpedia manifest and changes feed are required.")
    manifest = json.loads(manifest_path.read_text(encoding="utf-8"))
    changes = json.loads(changes_path.read_text(encoding="utf-8"))
    manifest_version, verified_through = validate_source_freshness(args.source_dir, manifest, changes)

    index = {
        "source": SOURCE_URL,
        "manifestVersion": manifest_version,
        "baseDumpVersion": "2026-08-10",
        "verifiedThrough": verified_through,
        "deltaBooksChecked": sorted(BOOKS),
        "packages": [],
    }
    for book_id in sorted(BOOKS):
        index["packages"].append(
            build_package(args.source_dir, args.output_dir, book_id, manifest_version, verified_through)
        )
    index_path = args.output_dir / "package-index.json"
    index_path.write_text(json.dumps(index, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    for item in index["packages"]:
        print(
            f"PACKAGE_OK | {item['packageId']} | {item['availableAyahCount']}/{TOTAL_AYAHS} "
            f"({item['coveragePercent']}%) | {item['archiveSizeBytes']} bytes | {item['archiveSha256']}"
        )
    print(f"PACKAGE_INDEX | {index_path}")


if __name__ == "__main__":
    main()
