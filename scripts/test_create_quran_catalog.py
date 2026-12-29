import base64
import json
import tempfile
import unittest
from unittest.mock import patch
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

    def test_catalog_includes_only_the_pinned_verified_madinah_archive(self):
        from scripts import create_quran_catalog as publisher

        archive_path = Path(self.temp.name) / "madinah-pages.tar.gz"
        archive_bytes = b"verified-madinah-fixture"
        archive_path.write_bytes(archive_bytes)
        import hashlib
        with patch.object(publisher, "MADINAH_ARCHIVE_SIZE_BYTES", len(archive_bytes)), \
             patch.object(publisher, "MADINAH_ARCHIVE_SHA256", hashlib.sha256(archive_bytes).hexdigest()):
            catalog = json.loads(build_catalog_bytes(
                self.package_path,
                self.manifest,
                generated_at="2026-12-10T00:00:00Z",
                madinah_pages_archive=archive_path,
            ).decode("utf-8"))
        self.assertEqual(catalog["catalogVersion"], "1.2")
        self.assertEqual(len(catalog["packages"]), 2)
        page_item = catalog["packages"][1]
        self.assertEqual(page_item["packageId"], "quran.ws.madinah.hafs.kfgqpc")
        self.assertEqual(page_item["category"], "madinah_pages")
        self.assertEqual(page_item["version"], "data-v0.7.0")
        self.assertEqual(page_item["riwaya"], "HAFS_AN_ASIM")
        self.assertEqual(page_item["url"], publisher.MADINAH_ARCHIVE_URL)
        self.assertEqual(page_item["sizeBytes"], len(archive_bytes))
        self.assertEqual(page_item["sha256"], hashlib.sha256(archive_bytes).hexdigest())

    def test_madinah_catalog_entry_rejects_archive_hash_mismatch(self):
        from scripts import create_quran_catalog as publisher

        archive_path = Path(self.temp.name) / "bad-madinah-pages.tar.gz"
        archive_path.write_bytes(b"unverified")
        with patch.object(publisher, "MADINAH_ARCHIVE_SIZE_BYTES", len(b"unverified")), \
             patch.object(publisher, "MADINAH_ARCHIVE_SHA256", "0" * 64):
            with self.assertRaisesRegex(ValueError, "SHA-256"):
                build_catalog_bytes(
                    self.package_path,
                    self.manifest,
                    madinah_pages_archive=archive_path,
                )

    def test_reads_the_public_key_pinned_in_azkar_trust_provider(self):
        public_key = read_pinned_public_key(Path("quran-data/src/main/java/ai/bfb/azkar/data/quran/QuranCatalogTrust.kt"))
        self.assertEqual(
            public_key,
            "MCowBQYDK2VwAyEAQwz5zTEhGNYF17xskvsN+bKYJtlBOa+d5nTOfhq197Q=",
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
