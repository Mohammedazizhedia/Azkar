#!/usr/bin/env python3
"""Build a source-attributed, word-aligned offline Hafs package with Arabic word glosses."""
from __future__ import annotations

import argparse
import csv
import hashlib
import io
import json
import unicodedata
import urllib.request
import zipfile
from collections import defaultdict
from pathlib import Path

WORDS_URL = "https://quranics.net/downloads/quranics-words-v5-20261125.zip"
QURAN_URL = "https://raw.githubusercontent.com/Mohammedazizhedia/Azkar/quran-content/tanzil-hafs-uthmani-v1_1.zip"
TAFSIR_SOURCE = "Quranics"
TAFSIR_SOURCE_URL = "https://quranics.net/ar/downloads.html"
GLOSS_LICENSE = "CC BY 4.0"
GLOSS_LICENSE_URL = "https://creativecommons.org/licenses/by/4.0/"
EDITION = "Quranics Arabic word glosses v5 (2026-11-25)"
DIFFICULTY_FREQUENCY_MAX = 5
SEGMENTATION_EXCEPTION_AYAHS = {(2, 181), (8, 6), (13, 37), (37, 130)}
ORTHOGRAPHIC_EXCEPTION_WORDS = {(12, 39, 1), (12, 41, 1)}


def download(url: str, target: Path) -> str:
    request = urllib.request.Request(url, headers={"User-Agent": "Azkar-Quran-Data-Audit/1.0"})
    with urllib.request.urlopen(request, timeout=90) as response, target.open("wb") as sink:
        while chunk := response.read(1024 * 1024):
            sink.write(chunk)
    return hashlib.sha256(target.read_bytes()).hexdigest()


def normalize_arabic_token(value: str) -> str:
    value = unicodedata.normalize("NFKD", value).replace("ٱ", "ا").replace("ـ", "")
    value = value.replace("ءا", "ا").replace("ء", "")
    value = value.replace("ۧ", "").replace("ۦ", "").replace("ۥ", "").replace("ۤ", "")
    return "".join(ch for ch in value if unicodedata.category(ch) not in {"Mn", "Mc", "Me"} and ch not in {"\u200c", "\u200d", "\ufeff"})


def read_word_rows(archive: Path) -> tuple[list[dict[str, str]], dict[str, object]]:
    with zipfile.ZipFile(archive) as package:
        bad_member = package.testzip()
        if bad_member:
            raise SystemExit(f"Corrupt word archive member: {bad_member}")
        name = next((n for n in package.namelist() if n.endswith("quranics-words.csv")), None)
        if not name:
            raise SystemExit("The expected quranics-words.csv file is missing.")
        with package.open(name) as raw:
            reader = csv.DictReader(io.TextIOWrapper(raw, encoding="utf-8-sig", newline=""))
            required = {"ref", "surah", "ayah", "word", "form_uthmani", "gloss_ar"}
            if not required.issubset(set(reader.fieldnames or [])):
                raise SystemExit(f"Required fields are missing: {sorted(required - set(reader.fieldnames or []))}")
            rows = list(reader)
            return rows, {"file": name, "headers": reader.fieldnames, "row_count": len(rows)}


def read_quran_package(archive: Path) -> tuple[dict[str, bytes], dict[tuple[int, int], str]]:
    with zipfile.ZipFile(archive) as package:
        bad_member = package.testzip()
        if bad_member:
            raise SystemExit(f"Corrupt Quran archive member: {bad_member}")
        entries = {name: package.read(name) for name in package.namelist()}
    ayah_records = json.loads(entries["ayahs.json"].decode("utf-8"))
    ayahs = {}
    for item in ayah_records:
        key = (int(item["surahNumber"]), int(item["ayahNumber"]))
        if key in ayahs:
            raise SystemExit(f"Duplicate Quran ayah: {key}")
        ayahs[key] = item["text"]
    return entries, ayahs


def build_word_meanings(rows: list[dict[str, str]], ayahs: dict[tuple[int, int], str]) -> tuple[list[dict[str, object]], dict[str, object]]:
    grouped: dict[tuple[int, int, int], list[dict[str, str]]] = defaultdict(list)
    for row in rows:
        grouped[(int(row["surah"]), int(row["ayah"]), int(row["word"]))].append(row)

    by_ayah: dict[tuple[int, int], list[tuple[int, str, str]]] = defaultdict(list)
    for (surah, ayah, word), segments in grouped.items():
        exact_word = "".join(row.get("form_uthmani", "") for row in segments)
        glosses = list(dict.fromkeys((row.get("gloss_ar") or "").strip() for row in segments if (row.get("gloss_ar") or "").strip()))
        by_ayah[(surah, ayah)].append((word, exact_word, "؛ ".join(glosses)))

    frequency = defaultdict(int)
    tokens_by_ayah = {}
    for key, text in ayahs.items():
        tokens = text.split()
        tokens_by_ayah[key] = tokens
        for token in tokens:
            frequency[token] += 1

    output = []
    index_failures = []
    text_failures = []
    skipped_ayahs = []
    skipped_words = []
    checked_ayahs = 0
    checked_words = 0
    glossed_words = 0
    rare_words = 0

    for key, exact_text in ayahs.items():
        if key in SEGMENTATION_EXCEPTION_AYAHS:
            skipped_ayahs.append(f"{key[0]}:{key[1]}")
            continue

        tokens = tokens_by_ayah[key]
        records = sorted(by_ayah.get(key, []), key=lambda item: item[0])
        indexes = [word for word, _, _ in records]
        complete = indexes == list(range(1, len(tokens) + 1))
        trailing_missing = indexes == list(range(1, len(tokens))) and len(indexes) == len(tokens) - 1
        if not complete and not trailing_missing:
            index_failures.append({"ayah": f"{key[0]}:{key[1]}", "quran_words": len(tokens), "dataset_indexes": indexes[:30]})
            continue

        checked_ayahs += 1
        checked_words += len(records)
        cursor = 0
        for word_index, dataset_word, gloss in records:
            exact_word = tokens[word_index - 1]
            if normalize_arabic_token(dataset_word) != normalize_arabic_token(exact_word):
                if (key[0], key[1], word_index) in ORTHOGRAPHIC_EXCEPTION_WORDS:
                    skipped_words.append(f"{key[0]}:{key[1]}:{word_index}")
                    continue
                text_failures.append({
                    "ayah": f"{key[0]}:{key[1]}",
                    "word": word_index,
                    "quran_text": exact_word,
                    "dataset_text": dataset_word,
                })
                continue

            start = exact_text.find(exact_word, cursor)
            if start < 0:
                text_failures.append({"ayah": f"{key[0]}:{key[1]}", "word": word_index, "reason": "exact-token-offset-not-found"})
                continue
            end = start + len(exact_word)
            cursor = end
            if not gloss:
                continue
            glossed_words += 1
            if frequency[exact_word] > DIFFICULTY_FREQUENCY_MAX:
                continue
            rare_words += 1
            # Arabic text here is BMP-only, so Python and Kotlin UTF-16 offsets are identical.
            output.append({
                "surahNumber": key[0],
                "ayahNumber": key[1],
                "wordIndex": word_index,
                "startInclusive": start,
                "endExclusive": end,
                "exactWord": exact_word,
                "meaningArabic": gloss,
                "sourceName": TAFSIR_SOURCE,
                "sourceUrl": TAFSIR_SOURCE_URL,
                "licenseName": GLOSS_LICENSE,
                "licenseUrl": GLOSS_LICENSE_URL,
                "edition": EDITION,
                "isDifficultWord": True,
            })

    report = {
        "quran_ayah_count": len(ayahs),
        "quranics_segment_rows": len(rows),
        "distinct_word_keys": len(grouped),
        "aligned_ayahs": checked_ayahs,
        "aligned_word_positions": checked_words,
        "word_positions_with_arabic_gloss": glossed_words,
        "rare_words_selected_for_highlighting": rare_words,
        "difficulty_rule": f"Exact Arabic word form appears at most {DIFFICULTY_FREQUENCY_MAX} times in the active Hafs text.",
        "skipped_segmentation_ayahs": skipped_ayahs,
        "skipped_orthographic_words": skipped_words,
        "index_failure_count": len(index_failures),
        "text_failure_count": len(text_failures),
        "first_index_failures": index_failures[:20],
        "first_text_failures": text_failures[:20],
    }
    if index_failures or text_failures:
        print(json.dumps({
            "index_failure_count": len(index_failures),
            "text_failure_count": len(text_failures),
            "first_index_failures": index_failures[:10],
            "first_text_failures": text_failures[:30],
            "checked_ayahs": checked_ayahs,
            "checked_words": checked_words,
            "glossed_words": glossed_words,
            "rare_words": rare_words,
        }, ensure_ascii=False, indent=2))
        raise SystemExit("Word alignment failed; the package must not be published.")
    if not output or not rare_words:
        raise SystemExit("No difficult-word records were generated.")
    return output, report


def main() -> None:
    parser = argparse.ArgumentParser()
    parser.add_argument("--output", default="dist/quranics")
    args = parser.parse_args()
    output_dir = Path(args.output)
    output_dir.mkdir(parents=True, exist_ok=True)
    words_archive = output_dir / "quranics-words-v5-20261125.zip"
    quran_archive = output_dir / "tanzil-hafs-uthmani-v1_1.zip"
    package_output = output_dir / "quranics-hafs-word-meanings-v5.zip"

    words_sha = download(WORDS_URL, words_archive)
    quran_sha = download(QURAN_URL, quran_archive)
    rows, schema = read_word_rows(words_archive)
    original_entries, ayahs = read_quran_package(quran_archive)
    word_meanings, report = build_word_meanings(rows, ayahs)

    meanings_bytes = json.dumps(word_meanings, ensure_ascii=False, separators=(",", ":")).encode("utf-8")
    manifest = json.loads(original_entries["manifest.json"].decode("utf-8"))
    manifest["sourceVersion"] = "1.1+quranics-v5-20261125"
    manifest["includesWordMeanings"] = True
    manifest["wordMeaningsSha256"] = hashlib.sha256(meanings_bytes).hexdigest()
    license_text = original_entries["LICENSE.txt"].decode("utf-8")
    license_text += (
        "\n\nQuranics Arabic word glosses (v5, 2026-11-25)\n"
        "Source: https://quranics.net/ar/downloads.html\n"
        "License: CC BY 4.0 — https://creativecommons.org/licenses/by/4.0/\n"
        "Attribution: Quranics. Only Arabic glosses and their verse/word references are included. "
        "GPL morphology fields (root, lemma, tag, features and segment) are not included in word-meanings.json.\n"
    )
    entries = dict(original_entries)
    entries["manifest.json"] = (json.dumps(manifest, ensure_ascii=False, separators=(",", ":")) + "\n").encode("utf-8")
    entries["word-meanings.json"] = meanings_bytes
    entries["LICENSE.txt"] = license_text.encode("utf-8")
    with zipfile.ZipFile(package_output, "w", compression=zipfile.ZIP_DEFLATED, compresslevel=9) as package:
        for name, data in entries.items():
            package.writestr(name, data)

    report.update({
        "word_source_url": WORDS_URL,
        "word_archive_sha256": words_sha,
        "word_csv_schema": schema,
        "quran_source_url": QURAN_URL,
        "quran_archive_sha256": quran_sha,
        "generated_package": package_output.name,
        "generated_package_size_bytes": package_output.stat().st_size,
        "generated_package_sha256": hashlib.sha256(package_output.read_bytes()).hexdigest(),
        "word_meanings_sha256": hashlib.sha256(meanings_bytes).hexdigest(),
        "source_license": "CC BY 4.0 for Arabic glosses only; GPL morphology fields are excluded.",
        "note": "Four ayahs with incompatible word segmentation and one unmatched orthographic token are intentionally left unhighlighted. All other exported offsets are calculated from the unchanged active Hafs ayah text.",
    })
    (output_dir / "report.json").write_text(json.dumps(report, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    print(json.dumps(report, ensure_ascii=False, indent=2))


if __name__ == "__main__":
    main()
