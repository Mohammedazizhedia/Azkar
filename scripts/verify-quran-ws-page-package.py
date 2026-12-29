#!/usr/bin/env python3
"""Verify the pinned Quran.ws QVP page-data release without extracting it."""
from __future__ import annotations

import hashlib
import json
import os
import re
import shutil
import tarfile
import tempfile
import urllib.request
from pathlib import PurePosixPath
from pathlib import Path

URL = (
    "https://github.com/quran-ws/quran-engine/releases/download/data-v0.7.0/"
    "quran-engine-pages-hafs-kfgqpc.tar.gz"
)
EXPECTED_SIZE = 51_834_293
EXPECTED_SHA256 = "ea87660242ebdbffa9aad5014d3b055536df60f4472f9630dd196bc5cd9e0a04"
EXPECTED_PAGES = 604
EXPECTED_SURAH_NAMES = 114
QVP_HEADER_SIZE = 64
QVP_FORMAT_VERSION = 1


def fail(message: str) -> None:
    raise SystemExit(f"Quran.ws page-data verification failed: {message}")


def main() -> None:
    with tempfile.TemporaryDirectory(prefix="azkar-quran-ws-") as temp_dir:
        archive_path = Path(temp_dir) / "quran-engine-pages-hafs-kfgqpc.tar.gz"
        request = urllib.request.Request(
            URL,
            headers={"User-Agent": "Azkar-Quran-Page-Data-Verification"},
        )
        digest = hashlib.sha256()
        size = 0
        try:
            with urllib.request.urlopen(request, timeout=120) as response:
                with archive_path.open("wb") as output:
                    while True:
                        chunk = response.read(1024 * 1024)
                        if not chunk:
                            break
                        size += len(chunk)
                        digest.update(chunk)
                        output.write(chunk)
        except Exception as exc:  # network and HTTP errors must fail the gate
            fail(f"could not download pinned release asset: {exc}")

        actual_sha = digest.hexdigest()
        if size != EXPECTED_SIZE:
            fail(f"outer archive size mismatch: expected {EXPECTED_SIZE}, got {size}")
        if actual_sha != EXPECTED_SHA256:
            fail(f"outer archive SHA-256 mismatch: expected {EXPECTED_SHA256}, got {actual_sha}")

        try:
            archive = tarfile.open(archive_path, mode="r:gz")
        except Exception as exc:
            fail(f"verified download is not a readable gzip tar archive: {exc}")

        with archive:
            members = archive.getmembers()
            roots: set[str] = set()
            files: dict[str, tarfile.TarInfo] = {}
            for member in members:
                path = PurePosixPath(member.name)
                if path.is_absolute() or ".." in path.parts:
                    fail(f"unsafe archive path: {member.name}")
                if not path.parts:
                    fail("empty archive path")
                roots.add(path.parts[0])
                if member.isdir():
                    continue
                if not member.isfile():
                    fail(f"non-regular archive member is not allowed: {member.name}")
                relative = PurePosixPath(*path.parts[1:]).as_posix()
                if not relative or relative in files:
                    fail(f"duplicate or invalid archive member: {member.name}")
                files[relative] = member

            if len(roots) != 1 or next(iter(roots)) != "quran-engine-pages-hafs-kfgqpc":
                fail(f"unexpected archive root(s): {sorted(roots)}")

            version_member = files.get("VERSION.json")
            notice_member = files.get("NOTICE.txt")
            if version_member is None or notice_member is None:
                fail("archive must contain VERSION.json and NOTICE.txt")

            try:
                version_bytes = archive.extractfile(version_member).read()
                manifest = json.loads(version_bytes.decode("utf-8"))
            except Exception as exc:
                fail(f"could not parse VERSION.json: {exc}")
            if manifest.get("name") != "quran-engine-pages-hafs-kfgqpc":
                fail("VERSION.json package name is not the expected Hafs/KFGQPC page set")
            if manifest.get("format_version") != QVP_FORMAT_VERSION:
                fail(f"unexpected QVP format version: {manifest.get('format_version')}")
            if manifest.get("pages") != EXPECTED_PAGES:
                fail(f"VERSION.json page count is {manifest.get('pages')}, expected 604")
            if manifest.get("surah_names") != EXPECTED_SURAH_NAMES:
                fail(f"VERSION.json surah-name count is {manifest.get('surah_names')}, expected 114")

            expected_files = manifest.get("files")
            if not isinstance(expected_files, dict) or not expected_files:
                fail("VERSION.json has no per-file SHA-256 map")
            payload_files = set(files) - {"VERSION.json", "NOTICE.txt"}
            if payload_files != set(expected_files):
                missing = sorted(set(expected_files) - payload_files)
                unlisted = sorted(payload_files - set(expected_files))
                fail(f"internal file inventory mismatch; missing={missing[:8]}, unlisted={unlisted[:8]}")

            page_numbers: set[int] = set()
            word_sidecars = 0
            surah_qvp = 0
            surah_svg = 0
            letter_layers = 0
            letter_page_numbers: set[int] = set()
            for relative, expected_file_sha in expected_files.items():
                if not isinstance(expected_file_sha, str) or not re.fullmatch(r"[0-9a-f]{64}", expected_file_sha):
                    fail(f"invalid digest in VERSION.json for {relative}")
                member = files[relative]
                stream = archive.extractfile(member)
                if stream is None:
                    fail(f"cannot read archive member {relative}")
                content = stream.read()
                actual_file_sha = hashlib.sha256(content).hexdigest()
                if actual_file_sha != expected_file_sha:
                    fail(f"internal SHA-256 mismatch for {relative}")

                path = PurePosixPath(relative)
                if re.fullmatch(r"[0-9]{3}\.qvp", path.name) and len(path.parts) == 1:
                    page_number = int(path.stem)
                    if page_number in page_numbers:
                        fail(f"duplicate page number {page_number}")
                    if len(content) < QVP_HEADER_SIZE or content[:4] != b"QVP1":
                        fail(f"page {page_number} has an invalid or truncated QVP1 header")
                    format_version = int.from_bytes(content[4:6], "little")
                    embedded_page = int.from_bytes(content[8:10], "little")
                    if format_version != QVP_FORMAT_VERSION or embedded_page != page_number:
                        fail(f"page {page_number} header version/number mismatch")
                    page_numbers.add(page_number)
                elif re.fullmatch(r"[0-9]{3}\.words\.json", path.name) and len(path.parts) == 1:
                    word_sidecars += 1
                elif len(path.parts) == 3 and path.parts[0:2] == ("surah-names", "qvp") and re.fullmatch(r"[0-9]{3}\.qvp", path.name):
                    surah_qvp += 1
                elif len(path.parts) == 3 and path.parts[0:2] == ("surah-names", "svg") and re.fullmatch(r"[0-9]{3}\.svg", path.name):
                    surah_svg += 1
                elif re.fullmatch(r"[0-9]{3}\.qvl", path.name) and len(path.parts) == 1:
                    letter_layers += 1
                    letter_page_number = int(path.stem)
                    if letter_page_number in letter_page_numbers:
                        fail(f"duplicate letter-layer page number {letter_page_number}")
                    if len(content) < 72 or content[:4] != b"QVL1":
                        fail(f"letter layer {relative} has an invalid or truncated QVL1 header")
                    letter_format_version = int.from_bytes(content[4:6], "little")
                    embedded_letter_page = int.from_bytes(content[8:10], "little")
                    if letter_format_version != 1 or embedded_letter_page != letter_page_number:
                        fail(f"letter layer {relative} header version/page number mismatch")
                    letter_page_numbers.add(letter_page_number)

            if page_numbers != set(range(1, EXPECTED_PAGES + 1)):
                fail(f"page coverage is incomplete: found {len(page_numbers)} of 604")
            if word_sidecars != EXPECTED_PAGES:
                fail(f"expected 604 word sidecars, found {word_sidecars}")
            if surah_qvp != EXPECTED_SURAH_NAMES or surah_svg != EXPECTED_SURAH_NAMES:
                fail(f"surah-name coverage mismatch: QVP={surah_qvp}, SVG={surah_svg}")
            required = {
                "atlas.qva",
                "atlas.json",
                "surah-names/qvp/all.qvp",
                "surah-names/svg/all.svg",
                "surah-names/surah-names.woff2",
                "surah-names/surah-names.css",
                "surah-names/map.json",
            }
            if not required.issubset(payload_files):
                fail(f"required package assets missing: {sorted(required - payload_files)}")

            letters_meta = manifest.get("letters")
            if letters_meta and letters_meta.get("count") != letter_layers:
                fail("letter-layer count disagrees with VERSION.json")
            if letter_layers not in (0, EXPECTED_PAGES):
                fail(f"letter layers must be absent or complete; found {letter_layers}")
            if letter_layers and letter_page_numbers != set(range(1, EXPECTED_PAGES + 1)):
                fail("QVL letter layers do not cover the complete 1..604 page range")
            ornaments_meta = manifest.get("ornaments")
            if ornaments_meta and ornaments_meta.get("redistributable_only") is not True:
                fail("ornament set is not marked redistributable-only")

        print(
            "Quran.ws data-v0.7.0 verified: "
            f"{size} bytes, SHA-256 {actual_sha}, 604 QVP1 pages, "
            f"{word_sidecars} word sidecars, 114 surah-name assets per format, "
            f"{letter_layers} letter layers."
        )
        # Keep the exact verified archive for the Kotlin integration test that reconciles
        # every real upstream word sidecar against quran-text's 604 page allocations.
        persisted_archive = Path(os.environ.get("RUNNER_TEMP", tempfile.gettempdir())) / "azkar-quran-ws-data-v0.7.0.tar.gz"
        shutil.copyfile(archive_path, persisted_archive)
        github_env = os.environ.get("GITHUB_ENV")
        if github_env:
            with open(github_env, "a", encoding="utf-8") as env_file:
                env_file.write(f"AZKAR_QURAN_WS_ARCHIVE={persisted_archive}\n")


if __name__ == "__main__":
    main()
