#!/usr/bin/env python3
"""Download and validate Quranics Arabic word glosses against Azkar's exact Hafs text."""
from __future__ import annotations

import argparse
import csv
import hashlib
import io
import json
import urllib.request
import zipfile
from collections import defaultdict
from pathlib import Path

WORDS_URL = "https://quranics.net/downloads/quranics-words-v5-20261125.zip"
QURAN_URL = "https://raw.githubusercontent.com/Mohammedazizhedia/Azkar/quran-content/tanzil-hafs-uthmani-v1_1.zip"


def download(url: str, target: Path) -> str:
    request = urllib.request.Request(url, headers={"User-Agent": "Azkar-Quran-Data-Audit/1.0"})
    with urllib.request.urlopen(request, timeout=90) as response, target.open("wb") as sink:
        while chunk := response.read(1024 * 1024):
            sink.write(chunk)
    return hashlib.sha256(target.read_bytes()).hexdigest()


def read_csv_rows(archive: Path) -> tuple[list[dict[str, str]], dict[str, object]]:
    with zipfile.ZipFile(archive) as package:
        bad_member = package.testzip()
        if bad_member:
            raise SystemExit(f"Corrupt word archive member: {bad_member}")
        name = next((n for n in package.namelist() if n.endswith("quranics-words.csv")), None)
        if not name:
            raise SystemExit("The expected quranics-words.csv file is missing.")
        with package.open(name) as raw:
            reader = csv.DictReader(io.TextIOWrapper(raw, encoding="utf-8-sig", newline=""))
            required = {"ref", "surah", "ayah", "word", "segment", "form_uthmani", "gloss_ar"}
            if not required.issubset(set(reader.fieldnames or [])):
                raise SystemExit(f"Required Arabic gloss fields are missing: {sorted(required - set(reader.fieldnames or []))}")
            rows = list(reader)
            return rows, {"file": name, "headers": reader.fieldnames, "row_count": len(rows)}


def read_ayahs(archive: Path) -> dict[tuple[int, int], str]:
    with zipfile.ZipFile(archive) as package:
        bad_member = package.testzip()
        if bad_member:
            raise SystemExit(f"Corrupt Quran archive member: {bad_member}")
        data = json.loads(package.read("ayahs.json").decode("utf-8"))
    result = {}
    for item in data:
        key = (int(item["surahNumber"]), int(item["ayahNumber"]))
        if key in result:
            raise SystemExit(f"Duplicate Quran ayah: {key}")
        result[key] = item["text"]
    return result


def main() -> None:
    parser = argparse.ArgumentParser()
    parser.add_argument("--output", default="dist/quranics")
    args = parser.parse_args()
    output = Path(args.output)
    output.mkdir(parents=True, exist_ok=True)
    words_archive = output / "quranics-words-v5-20261125.zip"
    quran_archive = output / "tanzil-hafs-uthmani-v1_1.zip"
    words_sha = download(WORDS_URL, words_archive)
    quran_sha = download(QURAN_URL, quran_archive)
    rows, schema = read_csv_rows(words_archive)
    ayahs = read_ayahs(quran_archive)

    # Keep only the Arabic gloss and its verse/word reference in the proposed package.
    # Morphology-only columns (root/lemma/tag/features/segment) are excluded from export.
    grouped: dict[tuple[int, int, int], list[dict[str, str]]] = defaultdict(list)
    for row in rows:
        grouped[(int(row["surah"]), int(row["ayah"]), int(row["word"]))].append(row)

    by_ayah: dict[tuple[int, int], list[tuple[int, str, str]]] = defaultdict(list)
    for (surah, ayah, word), segments in grouped.items():
        ordered = sorted(segments, key=lambda row: int(row["segment"]))
        exact_word = "".join(row.get("form_uthmani", "") for row in ordered)
        glosses = list(dict.fromkeys((row.get("gloss_ar") or "").strip() for row in ordered if (row.get("gloss_ar") or "").strip()))
        by_ayah[(surah, ayah)].append((word, exact_word, "؛ ".join(glosses)))

    index_mismatches = []
    text_mismatches = []
    compared_words = 0
    compared_ayahs = 0
    glossed_words = 0
    for key, exact_text in ayahs.items():
        expected = exact_text.split()
        records = sorted(by_ayah.get(key, []), key=lambda item: item[0])
        dataset_indexes = [word for word, _, _ in records]
        if dataset_indexes != list(range(1, len(expected) + 1)):
            index_mismatches.append({"ayah": f"{key[0]}:{key[1]}", "quran_words": len(expected), "dataset_words": len(records), "indexes": dataset_indexes[:20]})
            continue
        compared_ayahs += 1
        compared_words += len(expected)
        for expected_word, (word_index, dataset_word, gloss) in zip(expected, records):
            if dataset_word != expected_word:
                text_mismatches.append({
                    "ayah": f"{key[0]}:{key[1]}",
                    "word": word_index,
                    "quran_text": expected_word,
                    "dataset_text": dataset_word,
                })
            if gloss:
                glossed_words += 1

    report = {
        "word_source_url": WORDS_URL,
        "word_archive": words_archive.name,
        "word_archive_size_bytes": words_archive.stat().st_size,
        "word_archive_sha256": words_sha,
        "word_csv": schema,
        "quran_source_url": QURAN_URL,
        "quran_archive": quran_archive.name,
        "quran_archive_size_bytes": quran_archive.stat().st_size,
        "quran_archive_sha256": quran_sha,
        "quran_ayah_count": len(ayahs),
        "arabic_gloss_rows": len(rows),
        "distinct_word_keys": len(grouped),
        "ayahs_with_contiguous_word_indexes": compared_ayahs,
        "word_positions_checked": compared_words,
        "word_positions_with_arabic_gloss": glossed_words,
        "index_mismatch_count": len(index_mismatches),
        "text_mismatch_count": len(text_mismatches),
        "first_index_mismatches": index_mismatches[:20],
        "first_text_mismatches": text_mismatches[:20],
        "license_handling": "The proposed export retains only gloss_ar and its surah/ayah/word reference. GPL morphology columns (root, lemma, tag, features, segment) are excluded from the app package.",
        "note": "No highlights may be enabled until both index and exact-text mismatch counts are zero and a reviewer confirms the source terms.",
    }
    (output / "report.json").write_text(json.dumps(report, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    print(json.dumps(report, ensure_ascii=False, indent=2))
    if index_mismatches or text_mismatches:
        raise SystemExit("Word-index or exact-text alignment failed; do not enable highlighting.")


if __name__ == "__main__":
    main()
