#!/usr/bin/env python3
"""Download and inspect the Quranics word-segment archive without modifying Quran text."""
from __future__ import annotations

import argparse
import csv
import hashlib
import json
import urllib.request
import zipfile
from pathlib import Path

URL = "https://quranics.net/downloads/quranics-words-v5-20261125.zip"


def main() -> None:
    parser = argparse.ArgumentParser()
    parser.add_argument("--output", default="dist/quranics")
    args = parser.parse_args()
    output = Path(args.output)
    output.mkdir(parents=True, exist_ok=True)
    archive = output / "quranics-words-v5-20261125.zip"

    request = urllib.request.Request(URL, headers={"User-Agent": "Azkar-Quran-Data-Audit/1.0"})
    with urllib.request.urlopen(request, timeout=90) as response, archive.open("wb") as sink:
        while chunk := response.read(1024 * 1024):
            sink.write(chunk)

    digest = hashlib.sha256(archive.read_bytes()).hexdigest()
    csv_reports = []
    with zipfile.ZipFile(archive) as package:
        bad_member = package.testzip()
        if bad_member:
            raise SystemExit(f"Corrupt ZIP member: {bad_member}")
        for name in package.namelist():
            if not name.lower().endswith(".csv"):
                continue
            with package.open(name) as raw:
                import io
                reader = csv.DictReader(io.TextIOWrapper(raw, encoding="utf-8-sig", newline=""))
                headers = reader.fieldnames or []
                sample = next(reader, None)
                count = 1 if sample is not None else 0
                for _ in reader:
                    count += 1
            csv_reports.append({
                "file": name,
                "row_count": count,
                "headers": headers,
                "sample": sample,
            })

    report = {
        "source_url": URL,
        "archive": archive.name,
        "size_bytes": archive.stat().st_size,
        "sha256": digest,
        "csv_files": csv_reports,
        "note": "Inspection only. No dataset content has been imported into Azkar or used to color Quran text.",
    }
    (output / "report.json").write_text(json.dumps(report, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    print(json.dumps(report, ensure_ascii=False, indent=2))


if __name__ == "__main__":
    main()
