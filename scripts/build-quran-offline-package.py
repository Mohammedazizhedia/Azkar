#!/usr/bin/env python3
"""Build the app's offline Hafs/Uthmani ZIP directly from official Tanzil exports.

The Quran text strings are copied verbatim from Tanzil XML. No normalization,
punctuation changes, or basmala insertion/removal is performed.
"""
from __future__ import annotations

import argparse
import hashlib
import hmac
import json
import shutil
import urllib.parse
import urllib.request
import xml.etree.ElementTree as ET
import zipfile
from pathlib import Path

TEXT_URL = "https://tanzil.net/pub/download/index.php"
METADATA_URL = "https://tanzil.net/res/text/metadata/quran-data.xml"
# Pinned from the 77,234-byte Tanzil metadata v1.0 snapshot; update only after source review.
METADATA_SHA256 = "8867c1d88191472adec9db694b3cd9f135b1a2ef580574d32cf888dcb22c5c7a"
LICENSE_URL = "https://creativecommons.org/licenses/by/3.0/"
OUT = Path("dist/quran/tanzil-hafs-uthmani-v1_1.zip")
EXPECTED_AYAH_COUNTS = [
    7,286,200,176,120,165,206,75,129,109,123,111,43,52,99,128,111,110,98,135,
    112,78,118,64,77,227,93,88,69,60,34,30,73,54,45,83,182,88,75,85,54,53,89,
    59,37,35,38,29,18,45,60,49,62,55,78,96,29,22,24,13,14,11,11,18,12,12,30,
    52,52,44,28,28,20,56,40,31,50,40,46,42,29,19,36,25,22,17,19,26,30,20,15,
    21,11,8,8,19,5,8,8,11,11,8,3,9,5,4,7,3,6,3,5,4,5,6
]
NOTICE = """Tanzil Quran Text (Uthmani, Version 1.1)
Copyright (C) 2007-2024 Tanzil Project
License: Creative Commons Attribution 3.0

This copy of the Quran text is carefully produced, highly verified and continuously monitored by a group of specialists at Tanzil Project.

TERMS OF USE:
- Permission is granted to copy and distribute verbatim copies of the Quran text, but CHANGING THE TEXT IS NOT ALLOWED.
- This Quran text can be used in any website or application, provided that its source (Tanzil Project) is clearly indicated, and a link is made to https://tanzil.net to enable users to keep track of changes.
- This copyright notice shall be included in all verbatim copies of the text, and shall be reproduced appropriately in all files derived from or containing substantial portion of the text.
Please check updates at https://tanzil.net/updates/.

Structural metadata:
Quran metadata (Version 1.0), Tanzil.info, https://tanzil.net/res/text/metadata/quran-data.xml
Metadata is used only for surah names and standard page/juz/hizb-quarter boundaries.
"""

def fetch(url: str, data: bytes | None = None) -> bytes:
    request = urllib.request.Request(
        url, data=data,
        headers={"User-Agent": "Azkar-Quran-Package-Builder/1.0", "Accept": "application/xml"}
    )
    with urllib.request.urlopen(request, timeout=60) as response:
        if response.status != 200:
            raise RuntimeError(f"Source returned HTTP {response.status}: {url}")
        return response.read()

def verify_sha256(data: bytes, expected_sha256: str, source_label: str) -> str:
    """Fail closed when a downloaded source differs from its reviewed snapshot."""
    actual_sha256 = hashlib.sha256(data).hexdigest()
    if not hmac.compare_digest(actual_sha256, expected_sha256):
        raise ValueError(
            f"{source_label} SHA-256 mismatch: expected {expected_sha256}, "
            f"got {actual_sha256}. Review the upstream change before updating the pin."
        )
    return actual_sha256


def boundary_map(root: ET.Element, group: str, child_tag: str, expected: int) -> list[tuple[int,int,int]]:
    node = root.find(group)
    if node is None:
        raise ValueError(f"Missing metadata group: {group}")
    result = []
    for child in node.findall(child_tag):
        result.append((int(child.attrib["sura"]), int(child.attrib["aya"]), int(child.attrib["index"])))
    if len(result) != expected:
        raise ValueError(f"{group}: expected {expected} boundaries, got {len(result)}")
    return sorted(result)

def resolve_boundary(key: tuple[int,int], boundaries: list[tuple[int,int,int]]) -> int:
    current = None
    for sura, aya, index in boundaries:
        if (sura, aya) <= key:
            current = index
        else:
            break
    if current is None:
        raise ValueError(f"No structural boundary for ayah {key}")
    return current


EXPECTED_AYAH_SHA256 = "731d04b2e46c66a2d920da531a41640f8bf47f184903836ed630b8e2f6246295"
EXPECTED_SURAHS_SHA256 = "b3ac0d9ad6f89dd6f5e6eaaa1752bfd2cc29b13edb51f8e49172220c23d30c38"
EXPECTED_PREBUILT_SIZE = 308299
EXPECTED_PACKAGE_MEMBERS = {"manifest.json", "ayahs.json", "surahs.json", "LICENSE.txt"}


def validate_prebuilt_package(source: Path) -> dict:
    """Validate the reviewed, commit-pinned Tanzil ZIP without contacting Tanzil."""
    if not source.is_file() or source.stat().st_size != EXPECTED_PREBUILT_SIZE:
        raise ValueError(f"Pinned Tanzil package must be exactly {EXPECTED_PREBUILT_SIZE} bytes")
    with zipfile.ZipFile(source, "r") as archive:
        if set(archive.namelist()) != EXPECTED_PACKAGE_MEMBERS:
            raise ValueError("Unexpected Tanzil package members")
        manifest_bytes = archive.read("manifest.json")
        ayah_bytes = archive.read("ayahs.json")
        surah_bytes = archive.read("surahs.json")
        license_bytes = archive.read("LICENSE.txt")
    manifest = json.loads(manifest_bytes)
    expected_manifest = {
        "packageId": "tanzil-hafs-uthmani-v1_1", "riwaya": "HAFS_AN_ASIM",
        "script": "UTHMANI", "sourceName": "Tanzil Project", "sourceVersion": "1.1",
        "licenseName": "Creative Commons Attribution 3.0", "ayahCount": 6236, "surahCount": 114,
    }
    for key, expected in expected_manifest.items():
        if manifest.get(key) != expected:
            raise ValueError(f"Tanzil package manifest mismatch for {key}")
    verify_sha256(ayah_bytes, EXPECTED_AYAH_SHA256, "Tanzil ayah text v1.1")
    verify_sha256(surah_bytes, EXPECTED_SURAHS_SHA256, "Tanzil surah metadata v1.1")
    if manifest.get("sha256") != EXPECTED_AYAH_SHA256 or manifest.get("surahsSha256") != EXPECTED_SURAHS_SHA256:
        raise ValueError("Tanzil manifest payload hashes do not match the reviewed pins")
    ayahs, surahs = json.loads(ayah_bytes), json.loads(surah_bytes)
    if len(ayahs) != 6236 or len(surahs) != 114:
        raise ValueError("Tanzil package must contain 6,236 ayahs and 114 surahs")
    if len({(item["surahNumber"], item["ayahNumber"]) for item in ayahs}) != 6236:
        raise ValueError("Tanzil package contains duplicate ayah keys")
    if {item["pageNumber"] for item in ayahs} != set(range(1, 605)):
        raise ValueError("Tanzil package page coverage is not exactly 1..604")
    if {item["juzNumber"] for item in ayahs} != set(range(1, 31)):
        raise ValueError("Tanzil package juz coverage is not exactly 1..30")
    if {item["hizbQuarter"] for item in ayahs} != set(range(1, 241)):
        raise ValueError("Tanzil package hizb-quarter coverage is not exactly 1..240")
    notice = license_bytes.decode("utf-8").strip()
    if not notice:
        raise ValueError("Tanzil license notice is empty")
    if manifest.get("sourceName") != "Tanzil Project" or manifest.get("licenseName") != "Creative Commons Attribution 3.0":
        raise ValueError("Tanzil source attribution or license metadata is missing")
    return manifest


def copy_verified_prebuilt_package(source: Path) -> None:
    manifest = validate_prebuilt_package(source)
    OUT.parent.mkdir(parents=True, exist_ok=True)
    temporary = OUT.with_suffix(OUT.suffix + ".tmp")
    shutil.copyfile(source, temporary)
    temporary.replace(OUT)
    print(f"package={OUT}")
    print(f"size_bytes={OUT.stat().st_size}")
    print(f"ayahs_sha256={manifest['sha256']}")
    print(f"surahs_sha256={manifest['surahsSha256']}")
    print(f"package_sha256={hashlib.sha256(OUT.read_bytes()).hexdigest()}")


def main() -> None:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--source-zip', type=Path, help='Use and validate the reviewed pinned Tanzil ZIP')
    args = parser.parse_args()
    if args.source_zip is not None:
        copy_verified_prebuilt_package(args.source_zip)
        return
    form = urllib.parse.urlencode({
        "quranType": "uthmani",
        "outType": "xml",
        "marks": "true",
        "sajdah": "true",
        "tatweel": "true",
        "agree": "true",
    }).encode()
    text_root = ET.fromstring(fetch(TEXT_URL, form))
    metadata_bytes = fetch(METADATA_URL)
    verify_sha256(metadata_bytes, METADATA_SHA256, "Tanzil Quran metadata v1.0")
    metadata_root = ET.fromstring(metadata_bytes)

    sura_nodes = metadata_root.findall("./suras/sura")
    if len(sura_nodes) != 114:
        raise ValueError(f"Expected 114 surahs, got {len(sura_nodes)}")
    surahs = []
    for node in sura_nodes:
        surahs.append({
            "surahNumber": int(node.attrib["index"]),
            "arabicName": node.attrib["name"],
        })

    pages = boundary_map(metadata_root, "pages", "page", 604)
    juzs = boundary_map(metadata_root, "juzs", "juz", 30)
    quarters = boundary_map(metadata_root, "hizbs", "quarter", 240)

    text_surahs = text_root.findall("./sura")
    if len(text_surahs) != 114:
        raise ValueError(f"Text export has {len(text_surahs)} surahs, expected 114")
    ayahs = []
    for sura_node in text_surahs:
        sura = int(sura_node.attrib["index"])
        verses = sura_node.findall("./aya")
        if len(verses) != EXPECTED_AYAH_COUNTS[sura - 1]:
            raise ValueError(f"Unexpected ayah count in surah {sura}")
        for verse in verses:
            aya = int(verse.attrib["index"])
            key = (sura, aya)
            # Preserve Tanzil's exact verse text attribute. Bismillah, when present
            # as a separate attribute, is not merged into or altered within the ayah.
            ayahs.append({
                "surahNumber": sura,
                "ayahNumber": aya,
                "text": verse.attrib["text"],
                "pageNumber": resolve_boundary(key, pages),
                "juzNumber": resolve_boundary(key, juzs),
                "hizbQuarter": resolve_boundary(key, quarters),
            })

    if len(ayahs) != 6236:
        raise ValueError(f"Expected 6236 ayahs, got {len(ayahs)}")
    if len({(a["surahNumber"], a["ayahNumber"]) for a in ayahs}) != 6236:
        raise ValueError("Duplicate ayah key")
    if {a["pageNumber"] for a in ayahs} != set(range(1, 605)):
        raise ValueError("Madinah page coverage is not exactly 1..604")
    if {a["juzNumber"] for a in ayahs} != set(range(1, 31)):
        raise ValueError("Juz coverage is not exactly 1..30")
    if {a["hizbQuarter"] for a in ayahs} != set(range(1, 241)):
        raise ValueError("Hizb-quarter coverage is not exactly 1..240")

    ayah_bytes = json.dumps(ayahs, ensure_ascii=False, separators=(",", ":")).encode("utf-8")
    surah_bytes = json.dumps(surahs, ensure_ascii=False, separators=(",", ":")).encode("utf-8")
    manifest = {
        "packageId": "tanzil-hafs-uthmani-v1_1",
        "displayName": "النص القرآني العثماني — حفص عن عاصم",
        "riwaya": "HAFS_AN_ASIM",
        "script": "UTHMANI",
        "sourceName": "Tanzil Project",
        "sourceUrl": "https://tanzil.net",
        "licenseName": "Creative Commons Attribution 3.0",
        "licenseUrl": LICENSE_URL,
        "sourceVersion": "1.1",
        "sha256": hashlib.sha256(ayah_bytes).hexdigest(),
        "surahsSha256": hashlib.sha256(surah_bytes).hexdigest(),
        "surahCount": 114,
        "ayahCount": 6236,
        "includesTajweedMetadata": False,
        "includesWordMeanings": False,
        "includesTranslation": False,
    }
    manifest_bytes = json.dumps(manifest, ensure_ascii=False, separators=(",", ":")).encode("utf-8")

    OUT.parent.mkdir(parents=True, exist_ok=True)
    with zipfile.ZipFile(OUT, "w", compression=zipfile.ZIP_DEFLATED, compresslevel=9) as archive:
        archive.writestr("manifest.json", manifest_bytes)
        archive.writestr("ayahs.json", ayah_bytes)
        archive.writestr("surahs.json", surah_bytes)
        archive.writestr("LICENSE.txt", NOTICE.encode("utf-8"))

    print(f"package={OUT}")
    print(f"size_bytes={OUT.stat().st_size}")
    print(f"ayahs_sha256={manifest['sha256']}")
    print(f"surahs_sha256={manifest['surahsSha256']}")
    print(f"package_sha256={hashlib.sha256(OUT.read_bytes()).hexdigest()}")

if __name__ == "__main__":
    main()
