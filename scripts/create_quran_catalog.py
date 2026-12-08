#!/usr/bin/env python3
"""Build and Ed25519-sign the standalone Tanzil Quran-text catalog.

The private key is supplied only through AZKAR_QURAN_CATALOG_PRIVATE_KEY_BASE64
(base64-encoded PKCS#8 DER). It is never written to disk or printed.
"""
from __future__ import annotations

import argparse
import base64
import hashlib
import json
import os
import re
import zipfile
from datetime import datetime, timezone
from pathlib import Path
from typing import Any

from cryptography.hazmat.primitives import serialization
from cryptography.hazmat.primitives.asymmetric.ed25519 import Ed25519PrivateKey


EXPECTED_SOURCE_NAME = "Tanzil Project"
EXPECTED_SOURCE_URL = "https://tanzil.net"
EXPECTED_LICENSE_NAME = "Creative Commons Attribution 3.0"
EXPECTED_LICENSE_URL = "https://creativecommons.org/licenses/by/3.0/"
EXPECTED_RIWAYA = "HAFS_AN_ASIM"
EXPECTED_PACKAGE_ID = "tanzil-hafs-uthmani-v1_1"
DEFAULT_BASE_URL = "https://raw.githubusercontent.com/Mohammedazizhedia/Azkar/quran-content"


def read_package_manifest(package_path: Path) -> dict[str, Any]:
    with zipfile.ZipFile(package_path, "r") as archive:
        bad_member = archive.testzip()
        if bad_member:
            raise ValueError(f"Corrupt package member: {bad_member}")
        manifest = json.loads(archive.read("manifest.json").decode("utf-8"))

    required = {
        "packageId": EXPECTED_PACKAGE_ID,
        "sourceName": EXPECTED_SOURCE_NAME,
        "sourceUrl": EXPECTED_SOURCE_URL,
        "licenseName": EXPECTED_LICENSE_NAME,
        "licenseUrl": EXPECTED_LICENSE_URL,
        "riwaya": EXPECTED_RIWAYA,
        "sourceVersion": "1.1",
        "script": "UTHMANI",
    }
    for key, expected in required.items():
        if manifest.get(key) != expected:
            raise ValueError(
                f"Package manifest {key!r} does not match the approved Tanzil package."
            )
    if not str(manifest.get("displayName", "")).strip():
        raise ValueError("Package manifest displayName is required.")
    return manifest


def build_catalog_bytes(
    package_path: Path,
    manifest: dict[str, Any],
    base_url: str = DEFAULT_BASE_URL,
    generated_at: str | None = None,
) -> bytes:
    base_url = base_url.rstrip("/")
    if not base_url.startswith("https://raw.githubusercontent.com/"):
        raise ValueError("Catalog and package hosting must use the HTTPS raw GitHub host.")

    timestamp = generated_at or datetime.now(timezone.utc).isoformat(timespec="seconds")
    package_bytes = package_path.read_bytes()
    package_sha256 = hashlib.sha256(package_bytes).hexdigest()
    package_url = f"{base_url}/{package_path.name}"

    catalog = {
        "schemaVersion": 1,
        "catalogVersion": "1.1",
        "publisher": "Azkar",
        "generatedAt": timestamp,
        "packages": [
            {
                "packageId": manifest["packageId"],
                "category": "quran_text",
                "title": manifest["displayName"],
                "description": (
                    "نص القرآن بالرسم العثماني من مشروع Tanzil، برواية حفص عن عاصم. "
                    "يُحفظ النص كما ورد في المصدر دون تعديل."
                ),
                "version": manifest["sourceVersion"],
                "sourceName": manifest["sourceName"],
                "sourceUrl": manifest["sourceUrl"],
                "licenseName": manifest["licenseName"],
                "licenseUrl": manifest["licenseUrl"],
                "url": package_url,
                "sha256": package_sha256,
                "sizeBytes": len(package_bytes),
                "language": "ar",
                "riwaya": manifest["riwaya"],
                "edition": manifest["script"],
                "updatedAt": timestamp,
            }
        ],
    }
    return json.dumps(catalog, ensure_ascii=False, separators=(",", ":")).encode("utf-8")


def public_key_x509_base64(private_key: Ed25519PrivateKey) -> str:
    public_der = private_key.public_key().public_bytes(
        encoding=serialization.Encoding.DER,
        format=serialization.PublicFormat.SubjectPublicKeyInfo,
    )
    return base64.b64encode(public_der).decode("ascii")


def sign_catalog_bytes(
    catalog_bytes: bytes,
    private_key: Ed25519PrivateKey,
    expected_public_key_base64: str,
) -> bytes:
    actual_public_key = public_key_x509_base64(private_key)
    if actual_public_key != expected_public_key_base64:
        raise ValueError(
            "Catalog signing key does not match QURAN_CATALOG_PUBLIC_KEY_X509. "
            "Do not substitute the Android application-signing keystore."
        )
    signature = private_key.sign(catalog_bytes)
    private_key.public_key().verify(signature, catalog_bytes)
    return base64.b64encode(signature) + b"\n"


def read_pinned_public_key(build_gradle_path: Path) -> str:
    text = build_gradle_path.read_text(encoding="utf-8")
    match = re.search(
        r'QURAN_CATALOG_PUBLIC_KEY_X509",\s*"\\"([^"]+)\\""',
        text,
    )
    if not match:
        raise ValueError("Could not read the pinned Quran catalog public key from build.gradle.kts.")
    return match.group(1)


def load_private_key_from_environment() -> Ed25519PrivateKey:
    encoded = os.environ.get("AZKAR_QURAN_CATALOG_PRIVATE_KEY_BASE64", "").strip()
    if not encoded:
        raise ValueError(
            "Missing GitHub Actions secret AZKAR_QURAN_CATALOG_PRIVATE_KEY_BASE64. "
            "It must contain base64-encoded PKCS#8 DER for the Ed25519 catalog key."
        )
    private_der = base64.b64decode(encoded, validate=True)
    key = serialization.load_der_private_key(private_der, password=None)
    if not isinstance(key, Ed25519PrivateKey):
        raise ValueError("The configured catalog key is not an Ed25519 private key.")
    return key


def main() -> None:
    parser = argparse.ArgumentParser()
    parser.add_argument("--package", required=True, type=Path)
    parser.add_argument("--output-dir", required=True, type=Path)
    parser.add_argument("--base-url", default=DEFAULT_BASE_URL)
    parser.add_argument("--build-gradle", type=Path, default=Path("androidApp/build.gradle.kts"))
    args = parser.parse_args()

    manifest = read_package_manifest(args.package)
    catalog_bytes = build_catalog_bytes(args.package, manifest, args.base_url)
    expected_public_key = read_pinned_public_key(args.build_gradle)
    private_key = load_private_key_from_environment()
    signature_bytes = sign_catalog_bytes(catalog_bytes, private_key, expected_public_key)

    args.output_dir.mkdir(parents=True, exist_ok=True)
    catalog_path = args.output_dir / "catalog.json"
    signature_path = args.output_dir / "catalog.json.sig"
    catalog_path.write_bytes(catalog_bytes)
    signature_path.write_bytes(signature_bytes)
    (args.output_dir / "catalog.json.sha256").write_text(
        hashlib.sha256(catalog_bytes).hexdigest() + "  catalog.json\n",
        encoding="ascii",
    )
    print(f"catalog={catalog_path}")
    print(f"signature={signature_path}")
    print(f"package_sha256={hashlib.sha256(args.package.read_bytes()).hexdigest()}")
    print(f"package_size_bytes={args.package.stat().st_size}")
    print(f"catalog_sha256={hashlib.sha256(catalog_bytes).hexdigest()}")


if __name__ == "__main__":
    main()
