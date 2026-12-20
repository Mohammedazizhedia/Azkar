#!/usr/bin/env python3
"""Verify the exact Quran.ws Tajweed QTD1 payload and its Hafs edition binding."""
from __future__ import annotations

import hashlib
import json
import struct
import time
import urllib.error
import urllib.request

VERSION = "v0.3.0"
SCHEME_ID = "dar-al-maarifa"
SCHEME_FILE = "dar-al-maarifa.qtd"
EDITION_ID = "hafs-quran-text"
EDITION_SHA256 = "9e8f389fd43a2b5d159d080c2153cc1b67373663a560bc4fc294267b852d4d88"
BASE_URL = f"https://cdn.quran.ws/tajweed/{VERSION}"
MANIFEST_URL = f"{BASE_URL}/manifest.json"
SCHEME_URL = f"{BASE_URL}/{SCHEME_FILE}"
MAX_MANIFEST_BYTES = 512 * 1024
MAX_SCHEME_BYTES = 16 * 1024 * 1024


def download(url: str, maximum: int) -> bytes:
    request = urllib.request.Request(
        url,
        headers={
            "Accept": "application/json, application/octet-stream",
            "User-Agent": "Azkar-CI/1.0",
        },
    )
    last_error: Exception | None = None
    for attempt in range(3):
        try:
            with urllib.request.urlopen(request, timeout=45) as response:
                declared = response.headers.get("Content-Length")
                if declared is not None and int(declared) > maximum:
                    raise ValueError(f"{url}: declared size exceeds limit")
                data = response.read(maximum + 1)
                if not data or len(data) > maximum:
                    raise ValueError(f"{url}: empty or oversized response")
                return data
        except (urllib.error.URLError, TimeoutError, OSError) as error:
            last_error = error
            if attempt < 2:
                time.sleep(3 * (attempt + 1))
    raise RuntimeError(f"Unable to download {url}: {last_error}")


def main() -> None:
    manifest_bytes = download(MANIFEST_URL, MAX_MANIFEST_BYTES)
    manifest = json.loads(manifest_bytes.decode("utf-8"))
    if manifest.get("version") != VERSION:
        raise ValueError(f"Unexpected Tajweed release: {manifest.get('version')!r}")
    entries = manifest.get("files")
    if not isinstance(entries, list):
        raise ValueError("Tajweed manifest has no files array")
    entry = next(
        (
            item
            for item in entries
            if item.get("name") == SCHEME_FILE and item.get("scheme") == SCHEME_ID
        ),
        None,
    )
    if entry is None:
        raise ValueError("Dar al-Ma'arifa QTD1 entry is absent from the manifest")
    expected_size = int(entry["bytes"])
    expected_file_sha = str(entry["sha256"]).lower()
    if not 1 <= expected_size <= MAX_SCHEME_BYTES or len(expected_file_sha) != 64:
        raise ValueError("Invalid QTD1 size or SHA-256 in the official manifest")

    payload = download(SCHEME_URL, MAX_SCHEME_BYTES)
    actual_file_sha = hashlib.sha256(payload).hexdigest()
    if len(payload) != expected_size or actual_file_sha != expected_file_sha:
        raise ValueError("Downloaded QTD1 payload does not match the official manifest")
    if payload[:4] != b"QTD1" or len(payload) < 16:
        raise ValueError("Downloaded payload is not a QTD1 file")
    header_length = struct.unpack_from("<I", payload, 12)[0]
    if not 1 <= header_length <= 1024 * 1024 or 16 + header_length > len(payload):
        raise ValueError("QTD1 header length is invalid")
    header = json.loads(payload[16 : 16 + header_length].decode("utf-8"))
    edition = header.get("edition") or {}
    edition_id = str(edition.get("id") or "").strip()
    edition_sha256 = str(edition.get("sha256") or "").strip().lower()
    if header.get("format") != "quran-tajweed-draws":
        raise ValueError("Unexpected QTD1 format")
    if header.get("scheme") != SCHEME_ID or header.get("riwayah") != "hafs-an-asim":
        raise ValueError("QTD1 scheme or riwayah does not match the app")
    # SHA-256 hex is case-insensitive. Normalize representation, not the digest
    # contents; a different byte fingerprint still fails closed.
    if edition_id != EDITION_ID or edition_sha256 != EDITION_SHA256:
        raise ValueError(
            "QTD1 text fingerprint does not match the verified KFGQPC Hafs edition: "
            f"{edition_id!r} / {edition_sha256!r}; expected {EDITION_ID} / {EDITION_SHA256}"
        )

    print(
        "Verified Quran.ws Tajweed "
        f"{VERSION}: {len(payload)} bytes, SHA-256 {actual_file_sha}, "
        f"edition {EDITION_ID} / {EDITION_SHA256}"
    )


if __name__ == "__main__":
    main()
