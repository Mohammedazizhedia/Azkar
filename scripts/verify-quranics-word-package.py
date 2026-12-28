#!/usr/bin/env python3
"""Independently validate the pinned Quranics V5 Arabic word-gloss package."""
from __future__ import annotations

import hashlib
import json
import sys
import zipfile
from pathlib import Path

EXPECTED_PACKAGE = "quranics-hafs-word-meanings-v5.zip"
EXPECTED_REPORT = "quranics-hafs-word-meanings-v5.report.json"
EXPECTED_SIZE = 889_638
EXPECTED_SHA256 = "4eeb3f8fd8457e83bd669c981d4c52d67db098f924a473b17d7038e83c63d748"
EXPECTED_MEANINGS_SHA256 = "81d6a89db2566d7d7e02edb1caeef015184ae93ccabb4eca8129b2aaad13acdd"
EXPECTED_RECORDS = 17_769
EXPECTED_AYAHS = 6_236
EXPECTED_ALIGNED_AYAHS = 6_232
EXPECTED_GLOSSED_WORDS = 76_524
EXPECTED_VERSION = "1.1+quranics-v5-20261125"
EXPECTED_LICENSE = "CC BY 4.0"
FORBIDDEN_MORPHOLOGY_FIELDS = {"root", "lemma", "tag", "features", "segment"}


def fail(message: str) -> None:
    raise SystemExit(f"Quranics V5 package verification failed: {message}")


def sha256(data: bytes) -> str:
    return hashlib.sha256(data).hexdigest()


def main() -> None:
    root = Path(sys.argv[1]) if len(sys.argv) > 1 else Path("quran-content-source")
    package_path = root / EXPECTED_PACKAGE
    report_path = root / EXPECTED_REPORT
    if not package_path.is_file() or not report_path.is_file():
        fail("pinned package or its source report is missing")

    package_bytes = package_path.read_bytes()
    if len(package_bytes) != EXPECTED_SIZE:
        fail(f"archive size mismatch: expected {EXPECTED_SIZE}, got {len(package_bytes)}")
    archive_sha = sha256(package_bytes)
    if archive_sha != EXPECTED_SHA256:
        fail(f"archive SHA-256 mismatch: {archive_sha}")

    report = json.loads(report_path.read_text(encoding="utf-8"))
    expected_report_values = {
        "quran_ayah_count": EXPECTED_AYAHS,
        "aligned_ayahs": EXPECTED_ALIGNED_AYAHS,
        "word_positions_with_arabic_gloss": EXPECTED_GLOSSED_WORDS,
        "rare_words_selected_for_highlighting": EXPECTED_RECORDS,
        "generated_package_size_bytes": EXPECTED_SIZE,
        "generated_package_sha256": EXPECTED_SHA256,
        "word_meanings_sha256": EXPECTED_MEANINGS_SHA256,
        "source_license": "CC BY 4.0 for Arabic glosses only; GPL morphology fields are excluded.",
    }
    for key, expected in expected_report_values.items():
        if report.get(key) != expected:
            fail(f"source report field {key!r} differs from its reviewed pin")

    with zipfile.ZipFile(package_path) as archive:
        bad_member = archive.testzip()
        if bad_member:
            fail(f"corrupt ZIP member: {bad_member}")
        names = set(archive.namelist())
        required = {"manifest.json", "ayahs.json", "surahs.json", "LICENSE.txt", "word-meanings.json"}
        if names != required:
            fail(f"unexpected package inventory: {sorted(names)}")

        manifest = json.loads(archive.read("manifest.json").decode("utf-8"))
        ayah_bytes = archive.read("ayahs.json")
        surah_bytes = archive.read("surahs.json")
        meanings_bytes = archive.read("word-meanings.json")
        license_text = archive.read("LICENSE.txt").decode("utf-8")

    if manifest.get("packageId") != "tanzil-hafs-uthmani-v1_1":
        fail("unexpected Quran text package ID")
    if manifest.get("sourceVersion") != EXPECTED_VERSION:
        fail("unexpected package source version")
    if manifest.get("riwaya") != "HAFS_AN_ASIM":
        fail("package is not pinned to Hafs an Asim")
    if manifest.get("includesWordMeanings") is not True:
        fail("manifest does not declare word meanings")
    if sha256(ayah_bytes) != manifest.get("sha256"):
        fail("embedded Quran ayah payload hash mismatch")
    if sha256(surah_bytes) != manifest.get("surahsSha256"):
        fail("embedded surah metadata hash mismatch")
    if sha256(meanings_bytes) != EXPECTED_MEANINGS_SHA256:
        fail("word-meanings payload hash mismatch")
    if not all(value in license_text for value in ("Quranics", EXPECTED_LICENSE, "https://creativecommons.org/licenses/by/4.0/")):
        fail("Quranics CC BY 4.0 attribution/license notice is incomplete")

    ayahs = json.loads(ayah_bytes.decode("utf-8"))
    meanings = json.loads(meanings_bytes.decode("utf-8"))
    if len(ayahs) != EXPECTED_AYAHS:
        fail(f"expected {EXPECTED_AYAHS} ayahs, got {len(ayahs)}")
    ayah_by_key = {}
    for ayah in ayahs:
        key = (int(ayah["surahNumber"]), int(ayah["ayahNumber"]))
        if key in ayah_by_key:
            fail(f"duplicate ayah key {key}")
        ayah_by_key[key] = ayah["text"]

    if len(meanings) != EXPECTED_RECORDS:
        fail(f"expected {EXPECTED_RECORDS} word meanings, got {len(meanings)}")
    seen = set()
    for record in meanings:
        if FORBIDDEN_MORPHOLOGY_FIELDS.intersection(record):
            fail("GPL morphology fields leaked into the CC BY gloss package")
        key = (int(record["surahNumber"]), int(record["ayahNumber"]))
        if key not in ayah_by_key:
            fail(f"word meaning references unknown ayah {key}")
        word_index = int(record["wordIndex"])
        identity = (*key, word_index)
        if identity in seen:
            fail(f"duplicate word meaning identity {identity}")
        seen.add(identity)

        text = ayah_by_key[key]
        start = int(record["startInclusive"])
        end = int(record["endExclusive"])
        exact_word = record["exactWord"]
        if start < 0 or end <= start or end > len(text) or text[start:end] != exact_word:
            fail(f"word span does not match canonical Hafs text at {identity}")
        tokens = text.split()
        if word_index < 1 or word_index > len(tokens) or tokens[word_index - 1] != exact_word:
            fail(f"word index does not match canonical Hafs token at {identity}")
        if not record.get("meaningArabic", "").strip():
            fail(f"empty Arabic gloss at {identity}")
        if record.get("sourceName") != "Quranics":
            fail(f"unexpected gloss source at {identity}")
        if record.get("licenseName") != EXPECTED_LICENSE:
            fail(f"unexpected gloss license at {identity}")
        if record.get("licenseUrl") != "https://creativecommons.org/licenses/by/4.0/":
            fail(f"unexpected gloss license URL at {identity}")
        if record.get("isDifficultWord") is not True:
            fail(f"unexpected difficulty flag at {identity}")

    print(
        "Quranics V5 verified: "
        f"{len(package_bytes)} bytes, SHA-256 {archive_sha}, "
        f"{len(ayahs)} canonical Hafs ayahs, {len(meanings)} exact word spans, "
        f"payload SHA-256 {EXPECTED_MEANINGS_SHA256}; "
        "GPL morphology fields excluded."
    )


if __name__ == "__main__":
    main()
