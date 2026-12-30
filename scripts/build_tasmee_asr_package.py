#!/usr/bin/env python3
"""Assemble a reproducible, optional Tasmee ASR package from verified assets and ARM64 ORT AAR."""
from __future__ import annotations

import argparse
import hashlib
import json
import shutil
import tempfile
import zipfile
from pathlib import Path

ASSET_FILES = (
    "fastconformer_full_mixed.onnx",
    "vocab.json",
    "quran_ctc_tokens.json",
    "quran.json",
    "TANZIL-NOTICE.txt",
)
MODEL_REVISION = "e9448a0e84f3adb64c28b7a8db501dd8e0e59a84"
ORT_VERSION = "1.28.0"
PACKAGE_VERSION = "1.0.0"


def sha256(path: Path) -> str:
    digest = hashlib.sha256()
    with path.open("rb") as stream:
        for chunk in iter(lambda: stream.read(1024 * 1024), b""):
            digest.update(chunk)
    return digest.hexdigest()


def main() -> None:
    parser = argparse.ArgumentParser()
    parser.add_argument("--assets-dir", required=True, type=Path)
    parser.add_argument("--runtime-aar", required=True, type=Path)
    parser.add_argument("--ort-license", required=True, type=Path)
    parser.add_argument("--output", required=True, type=Path)
    args = parser.parse_args()

    assets_dir = args.assets_dir.resolve()
    aar = args.runtime_aar.resolve()
    ort_license = args.ort_license.resolve()
    output = args.output.resolve()
    audit_path = assets_dir / "model-audit.json"
    if not audit_path.is_file() or not aar.is_file() or not ort_license.is_file():
        raise RuntimeError("Verified model audit, custom Android runtime AAR or ONNX Runtime license is missing.")
    audit = json.loads(audit_path.read_text(encoding="utf-8"))
    if audit.get("model_revision") != MODEL_REVISION:
        raise RuntimeError("Model revision does not match the package pin.")
    if audit.get("text_asset_validation", {}).get("quran_ayahs") != 6236:
        raise RuntimeError("The verified audit does not cover all 6,236 ayahs.")
    if audit.get("text_asset_validation", {}).get("ctc_single_ayah_references") != 6236:
        raise RuntimeError("The CTC reference table is incomplete.")
    for filename in ASSET_FILES:
        source = assets_dir / filename
        expected = audit.get("verified_assets", {}).get(filename, {}).get("sha256")
        if not source.is_file() or not expected or sha256(source) != expected:
            raise RuntimeError(f"Asset is missing or failed its verified checksum: {filename}")

    with tempfile.TemporaryDirectory(prefix="tasmee-asr-package-") as temporary:
        root = Path(temporary) / "package"
        (root / "model").mkdir(parents=True)
        (root / "data").mkdir(parents=True)
        runtime_root = root / "runtime"
        (runtime_root / "jni" / "arm64-v8a").mkdir(parents=True)
        license_root = root / "licenses"
        license_root.mkdir(parents=True)

        shutil.copy2(assets_dir / ASSET_FILES[0], root / "model" / ASSET_FILES[0])
        for filename in ASSET_FILES[1:]:
            shutil.copy2(assets_dir / filename, root / "data" / filename)

        with zipfile.ZipFile(aar) as archive:
            # Ignore ZIP directory records such as the harmless "jni/" entry.
            names = {info.filename for info in archive.infolist() if not info.is_dir()}
            required = {
                "classes.jar",
                "jni/arm64-v8a/libonnxruntime.so",
                "jni/arm64-v8a/libonnxruntime4j_jni.so",
            }
            if not required.issubset(names):
                raise RuntimeError(f"Custom AAR is missing required entries: {sorted(required - names)}")
            unexpected_abis = [
                name for name in names
                if name.startswith("jni/") and not name.startswith("jni/arm64-v8a/")
            ]
            if unexpected_abis:
                raise RuntimeError(f"Unexpected native ABIs in runtime AAR: {unexpected_abis}")
            for name in required:
                target = runtime_root / name
                target.parent.mkdir(parents=True, exist_ok=True)
                target.write_bytes(archive.read(name))

        shutil.copy2(ort_license, license_root / "ONNXRUNTIME-LICENSE.txt")
        licenses = """# Tasmee ASR optional package — notices

- Acoustic model: Tilawi FastConformer Quran, pinned Hugging Face revision
  e9448a0e84f3adb64c28b7a8db501dd8e0e59a84, licensed CC BY 4.0
  (https://creativecommons.org/licenses/by/4.0/).
- Quran text and CTC text-side data: Tanzil Project, CC BY 3.0
  (https://creativecommons.org/licenses/by/3.0/). The original
  TANZIL-NOTICE.txt is included unchanged in data/.
- ONNX Runtime: Microsoft ONNX Runtime v1.28.0, MIT license. The complete
  license text is included in licenses/ONNXRUNTIME-LICENSE.txt.
- This package is an optional offline component. It is not part of the base APK
  and is installed only after an explicit user action.
"""
        (root / "LICENSES.md").write_text(licenses, encoding="utf-8")

        files = {}
        for path in sorted(p for p in root.rglob("*") if p.is_file()):
            relative = path.relative_to(root).as_posix()
            files[relative] = {"size_bytes": path.stat().st_size, "sha256": sha256(path)}

        manifest = {
            "package_id": "tilawi-fastconformer-quran-asr-arm64",
            "package_version": PACKAGE_VERSION,
            "model_repository": audit["model_repository"],
            "model_revision": MODEL_REVISION,
            "onnx_runtime_version": ORT_VERSION,
            "abi": "arm64-v8a",
            "sample_rate_hz": 16000,
            "vocabulary_size": 1025,
            "blank_id": 1024,
            "quran_ayah_count": 6236,
            "quran_surah_count": 114,
            "licenses": {
                "model": "CC BY 4.0",
                "quran_text": "CC BY 3.0",
                "matching_code": "MIT",
                "onnx_runtime": "MIT",
            },
            "files": files,
        }
        (root / "manifest.json").write_text(
            json.dumps(manifest, ensure_ascii=False, indent=2) + "\n",
            encoding="utf-8",
        )

        output.parent.mkdir(parents=True, exist_ok=True)
        with zipfile.ZipFile(output, "w", allowZip64=True) as package:
            for path in sorted(p for p in root.rglob("*") if p.is_file()):
                relative = path.relative_to(root).as_posix()
                compression = (
                    zipfile.ZIP_STORED
                    if relative.endswith((".onnx", ".so", ".jar"))
                    else zipfile.ZIP_DEFLATED
                )
                package.write(path, relative, compress_type=compression, compresslevel=6)

    print(json.dumps({
        "package": str(output),
        "size_bytes": output.stat().st_size,
        "sha256": sha256(output),
        "model_revision": MODEL_REVISION,
        "ort_version": ORT_VERSION,
    }, indent=2))


if __name__ == "__main__":
    main()
