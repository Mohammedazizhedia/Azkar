import hashlib
import importlib.util
import unittest
import tempfile
from pathlib import Path


BUILDER_PATH = Path(__file__).with_name("build-quran-offline-package.py")
SPEC = importlib.util.spec_from_file_location("build_quran_offline_package", BUILDER_PATH)
BUILDER = importlib.util.module_from_spec(SPEC)
assert SPEC.loader is not None
SPEC.loader.exec_module(BUILDER)


class QuranOfflinePackageSourcePinTest(unittest.TestCase):

    def test_rejects_invalid_prebuilt_package(self):
        with tempfile.TemporaryDirectory() as directory:
            source = Path(directory) / "invalid.zip"
            source.write_bytes(b"not a zip")
            with self.assertRaisesRegex(ValueError, "exactly 308299 bytes"):
                BUILDER.validate_prebuilt_package(source)

    def test_metadata_pin_matches_reviewed_tanzil_v1_snapshot(self):
        self.assertEqual(
            BUILDER.METADATA_SHA256,
            "8867c1d88191472adec9db694b3cd9f135b1a2ef580574d32cf888dcb22c5c7a",
        )

    def test_accepts_bytes_with_the_expected_sha256(self):
        payload = b"reviewed Tanzil metadata fixture"
        expected = hashlib.sha256(payload).hexdigest()
        self.assertEqual(
            BUILDER.verify_sha256(payload, expected, "test metadata"),
            expected,
        )

    def test_rejects_changed_source_bytes(self):
        expected = hashlib.sha256(b"reviewed source").hexdigest()
        with self.assertRaisesRegex(ValueError, "SHA-256 mismatch"):
            BUILDER.verify_sha256(b"changed source", expected, "test metadata")


if __name__ == "__main__":
    unittest.main()
