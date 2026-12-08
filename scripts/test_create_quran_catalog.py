import base64
import json
import tempfile
import unittest
import zipfile
from pathlib import Path

from cryptography.hazmat.primitives.asymmetric.ed25519 import Ed25519PrivateKey

from scripts.create_quran_catalog import (
    build_catalog_bytes,
    public_key_x509_base64,
    read_package_manifest,
    sign_catalog_bytes,
    read_pinned_public_key,
)


class QuranCatalogPublisherTest(unittest.TestCase):
    def setUp(self):
        self.temp = tempfile.TemporaryDirectory()
        self.package_path = Path(self.temp.name) / "tanzil-hafs-uthmani-v1_1.zip"
        self.manifest = {
            "packageId": "tanzil-hafs-uthmani-v1_1",
            "displayName": "النص القرآني العثماني — حفص عن عاصم",
            "riwaya": "HAFS_AN_ASIM",
            "script": "UTHMANI",
            "sourceName": "Tanzil Project",
            "sourceUrl": "https://tanzil.net",
            "licenseName": "Creative Commons Attribution 3.0",
            "licenseUrl": "https://creativecommons.org/licenses/by/3.0/",
            "sourceVersion": "1.1",
        }
        with zipfile.ZipFile(self.package_path, "w", compression=zipfile.ZIP_DEFLATED) as archive:
            archive.writestr("manifest.json", json.dumps(self.manifest, ensure_ascii=False))
            archive.writestr("ayahs.json", "[]")
            archive.writestr("surahs.json", "[]")

    def tearDown(self):
        self.temp.cleanup()

    def test_catalog_binds_exact_package_bytes_and_provenance(self):
        manifest = read_package_manifest(self.package_path)
        catalog_bytes = build_catalog_bytes(
            self.package_path,
            manifest,
            generated_at="2026-12-08T00:00:00Z",
        )
        catalog = json.loads(catalog_bytes.decode("utf-8"))
        item = catalog["packages"][0]
        self.assertEqual(item["packageId"], self.manifest["packageId"])
        self.assertEqual(item["sourceName"], "Tanzil Project")
        self.assertEqual(item["licenseName"], "Creative Commons Attribution 3.0")
        self.assertEqual(item["riwaya"], "HAFS_AN_ASIM")
        self.assertEqual(item["sizeBytes"], self.package_path.stat().st_size)
        self.assertEqual(
            item["url"],
            "https://raw.githubusercontent.com/Mohammedazizhedia/Azkar/quran-content/tanzil-hafs-uthmani-v1_1.zip",
        )

    def test_reads_the_public_key_pinned_in_android_build_config(self):
        public_key = read_pinned_public_key(Path("androidApp/build.gradle.kts"))
        self.assertEqual(
            public_key,
            "MCowBQYDK2VwAyEAREXC+2Kwqq4uQw4OVHHDscf0g2Ov17P2tGYUWdHWTqI=",
        )

    def test_ed25519_signature_verifies_and_matches_pinned_public_key(self):
        key = Ed25519PrivateKey.generate()
        public_key = public_key_x509_base64(key)
        payload = b'{"schemaVersion":1}'
        signature = sign_catalog_bytes(payload, key, public_key)
        key.public_key().verify(base64.b64decode(signature), payload)

    def test_signer_refuses_a_key_that_does_not_match_the_pinned_public_key(self):
        key = Ed25519PrivateKey.generate()
        with self.assertRaises(ValueError):
            sign_catalog_bytes(b"{}", key, "not-the-matching-public-key")

    def test_manifest_rejects_wrong_source_or_license(self):
        bad = dict(self.manifest)
        bad["licenseName"] = "Unverified License"
        with zipfile.ZipFile(self.package_path, "w", compression=zipfile.ZIP_DEFLATED) as archive:
            archive.writestr("manifest.json", json.dumps(bad))
        with self.assertRaises(ValueError):
            read_package_manifest(self.package_path)


if __name__ == "__main__":
    unittest.main()
