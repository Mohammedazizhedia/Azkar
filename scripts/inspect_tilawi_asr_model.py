#!/usr/bin/env python3
"""Inspect the official Tilawi Quran ASR ONNX graph and emit an ORT reduced-op config.

The model is downloaded only into the caller-provided output directory. It is never
copied into the repository or an APK. The Hugging Face repository revision is
resolved once and every file is fetched from that immutable revision.
"""
from __future__ import annotations

import argparse
import hashlib
import json
import re
import urllib.request
from collections import defaultdict
from pathlib import Path
from typing import Iterable

HF_REPOSITORY = "muhdur/tilawi-fastconformer-quran"
MODEL_FILE = "fastconformer_full_mixed.onnx"
CHECKSUMS_FILE = "SHA256SUMS"
PINNED_REVISION = "e9448a0e84f3adb64c28b7a8db501dd8e0e59a84"
PINNED_TANZIL_NOTICE_SHA256 = "d6969b1f032628ed72e8d06fd5cc976ae3b88f3348f08ff08458676f072a797d"
TEXT_ASSETS = ("vocab.json", "quran_ctc_tokens.json", "quran.json", "TANZIL-NOTICE.txt")
EXPECTED_VOCAB_SIZE = 1025
EXPECTED_AYAH_COUNT = 6236


def fetch_bytes(url: str, timeout: int = 180) -> bytes:
    request = urllib.request.Request(
        url,
        headers={"User-Agent": "Azkar-Tasmee-ASR-audit/1.0"},
    )
    with urllib.request.urlopen(request, timeout=timeout) as response:
        return response.read()


def download_file(url: str, destination: Path, timeout: int = 600) -> None:
    request = urllib.request.Request(
        url,
        headers={"User-Agent": "Azkar-Tasmee-ASR-audit/1.0"},
    )
    destination.parent.mkdir(parents=True, exist_ok=True)
    with urllib.request.urlopen(request, timeout=timeout) as response:
        with destination.open("wb") as output:
            while True:
                chunk = response.read(1024 * 1024)
                if not chunk:
                    break
                output.write(chunk)


def sha256(path: Path) -> str:
    digest = hashlib.sha256()
    with path.open("rb") as source:
        for chunk in iter(lambda: source.read(1024 * 1024), b""):
            digest.update(chunk)
    return digest.hexdigest()


def expected_checksum(checksums: str, filename: str) -> str:
    for line in checksums.splitlines():
        fields = line.strip().split()
        if len(fields) >= 2 and fields[-1].lstrip("*") == filename:
            value = fields[0].lower()
            if re.fullmatch(r"[0-9a-f]{64}", value):
                return value
    raise RuntimeError(f"{filename} is missing from the publisher SHA256SUMS file")


def nested_nodes(graph: object) -> Iterable[object]:
    for node in graph.node:
        yield node
        for attribute in node.attribute:
            if attribute.type == 5:  # AttributeProto.GRAPH
                yield from nested_nodes(attribute.g)
            elif attribute.type == 10:  # AttributeProto.GRAPHS
                for child_graph in attribute.graphs:
                    yield from nested_nodes(child_graph)


def tensor_shape(value_info: object) -> list[int | str | None]:
    tensor_type = value_info.type.tensor_type
    result: list[int | str | None] = []
    for dim in tensor_type.shape.dim:
        if dim.HasField("dim_value"):
            result.append(int(dim.dim_value))
        elif dim.HasField("dim_param"):
            result.append(dim.dim_param)
        else:
            result.append(None)
    return result


def main() -> None:
    parser = argparse.ArgumentParser()
    parser.add_argument("--output-dir", required=True, type=Path)
    args = parser.parse_args()
    output_dir = args.output_dir.resolve()
    output_dir.mkdir(parents=True, exist_ok=True)

    import onnx

    model_info = json.loads(fetch_bytes(
        f"https://huggingface.co/api/models/{HF_REPOSITORY}"
    ))
    revision = model_info.get("sha")
    if revision != PINNED_REVISION:
        raise RuntimeError(
            f"Model revision changed: expected pinned {PINNED_REVISION}, received {revision}"
        )

    base_url = f"https://huggingface.co/{HF_REPOSITORY}/resolve/{PINNED_REVISION}"
    checksums = fetch_bytes(f"{base_url}/{CHECKSUMS_FILE}").decode("utf-8")

    verified_assets: dict[str, dict[str, object]] = {}
    model_path = output_dir / MODEL_FILE
    for filename in (MODEL_FILE, *TEXT_ASSETS):
        destination = output_dir / filename
        download_file(f"{base_url}/{filename}?download=true", destination)
        actual = sha256(destination)
        publisher_checksum = True
        try:
            expected = expected_checksum(checksums, filename)
        except RuntimeError:
            if filename != "TANZIL-NOTICE.txt":
                raise
            # The pinned publisher revision contains this attribution notice,
            # but its SHA256SUMS intentionally omits the notice file itself.
            # The immutable revision and the notice-content checks below are
            # retained, and the computed digest is recorded in our package manifest.
            expected = PINNED_TANZIL_NOTICE_SHA256
            publisher_checksum = False
        if actual != expected:
            destination.unlink(missing_ok=True)
            raise RuntimeError(
                f"{filename} SHA-256 mismatch: expected {expected}, received {actual}"
            )
        verified_assets[filename] = {
            "size_bytes": destination.stat().st_size,
            "sha256": actual,
            "publisher_checksum": publisher_checksum,
        }

    vocab = json.loads((output_dir / "vocab.json").read_text(encoding="utf-8"))
    if not isinstance(vocab, dict) or len(vocab) not in (1024, EXPECTED_VOCAB_SIZE):
        raise RuntimeError(f"Unexpected SentencePiece vocabulary size: {len(vocab) if isinstance(vocab, dict) else 'invalid'}")
    token_ids = {int(key) for key in vocab}
    if min(token_ids) < 0 or max(token_ids) >= EXPECTED_VOCAB_SIZE:
        raise RuntimeError("Vocabulary contains token IDs outside the model output range")

    quran = json.loads((output_dir / "quran.json").read_text(encoding="utf-8"))
    if not isinstance(quran, list) or len(quran) != EXPECTED_AYAH_COUNT:
        raise RuntimeError("quran.json must contain exactly 6,236 ayahs")
    expected_refs: set[str] = set()
    previous_surah = 0
    previous_ayah = 0
    for verse in quran:
        surah = int(verse["surah"])
        ayah = int(verse["ayah"])
        if surah not in range(1, 115) or ayah < 1:
            raise RuntimeError(f"Invalid Quran reference: {surah}:{ayah}")
        if (surah == previous_surah and ayah != previous_ayah + 1) or (
            surah != previous_surah and (surah != previous_surah + 1 or ayah != 1)
        ):
            raise RuntimeError("quran.json is not a complete, ordered 114-surah corpus")
        previous_surah, previous_ayah = surah, ayah
        expected_refs.add(f"{surah}:{ayah}:{ayah}")

    ctc = json.loads((output_dir / "quran_ctc_tokens.json").read_text(encoding="utf-8"))
    if not isinstance(ctc, dict):
        raise RuntimeError("quran_ctc_tokens.json must be an object")
    single_refs = {
        key: ids for key, ids in ctc.items()
        if len(key.split(":")) == 3 and key.split(":")[1] == key.split(":")[2]
    }
    if set(single_refs) != expected_refs:
        missing = len(expected_refs - set(single_refs))
        extra = len(set(single_refs) - expected_refs)
        raise RuntimeError(f"CTC verse table coverage mismatch: missing={missing}, extra={extra}")
    for reference, ids in single_refs.items():
        if not isinstance(ids, list) or not ids or any(
            not isinstance(token, int) or token < 0 or token >= EXPECTED_VOCAB_SIZE
            for token in ids
        ):
            raise RuntimeError(f"Invalid CTC token sequence for {reference}")

    notice = (output_dir / "TANZIL-NOTICE.txt").read_text(encoding="utf-8")
    if "Tanzil" not in notice:
        raise RuntimeError("Tanzil attribution notice is missing from the ASR text assets")
    if "Creative Commons" not in notice and "CC BY" not in notice:
        raise RuntimeError("Tanzil license notice is missing from the ASR text assets")

    model = onnx.load(str(model_path), load_external_data=False)
    onnx.checker.check_model(model)

    opset_by_domain: dict[str, int] = {}
    for opset in model.opset_import:
        domain = opset.domain or "ai.onnx"
        opset_by_domain[domain] = int(opset.version)

    operators: dict[str, set[str]] = defaultdict(set)
    for node in nested_nodes(model.graph):
        domain = node.domain or "ai.onnx"
        if domain not in opset_by_domain:
            raise RuntimeError(f"ONNX node uses domain without opset import: {domain}")
        operators[domain].add(node.op_type)

    if not operators:
        raise RuntimeError("No ONNX operators were found")
    config_lines = ["# Generated from the verified official Tilawi FastConformer Quran model."]
    for domain in sorted(operators):
        config_lines.append(
            f"{domain};{opset_by_domain[domain]};{','.join(sorted(operators[domain]))}"
        )
    config_path = output_dir / "required_operators.config"
    config_path.write_text("\n".join(config_lines) + "\n", encoding="utf-8")

    inputs = [
        {
            "name": value.name,
            "element_type": onnx.TensorProto.DataType.Name(value.type.tensor_type.elem_type),
            "shape": tensor_shape(value),
        }
        for value in model.graph.input
    ]
    outputs = [
        {
            "name": value.name,
            "element_type": onnx.TensorProto.DataType.Name(value.type.tensor_type.elem_type),
            "shape": tensor_shape(value),
        }
        for value in model.graph.output
    ]
    input_names = {item["name"] for item in inputs}
    if not {"audio_signal", "length"}.issubset(input_names):
        raise RuntimeError(f"Unexpected model inputs: {sorted(input_names)}")
    if not any(
        len(item["shape"]) == 3 and item["shape"][-1] == EXPECTED_VOCAB_SIZE
        for item in outputs
    ):
        raise RuntimeError(f"Expected rank-3 CTC output with {EXPECTED_VOCAB_SIZE} classes: {outputs}")

    model_sha256 = verified_assets[MODEL_FILE]["sha256"]
    report = {
        "model_repository": HF_REPOSITORY,
        "model_revision": revision,
        "model_file": MODEL_FILE,
        "model_size_bytes": model_path.stat().st_size,
        "model_sha256": model_sha256,
        "onnx_ir_version": int(model.ir_version),
        "opsets": opset_by_domain,
        "operator_count": sum(len(values) for values in operators.values()),
        "operators": {domain: sorted(values) for domain, values in sorted(operators.items())},
        "inputs": inputs,
        "outputs": outputs,
        "verified_assets": verified_assets,
        "text_asset_validation": {
            "vocabulary_entries": len(vocab),
            "quran_ayahs": len(quran),
            "quran_surahs": len({int(verse["surah"]) for verse in quran}),
            "ctc_single_ayah_references": len(single_refs),
        },
        "runtime_build_next_step": (
            "Build a pinned Android ONNX Runtime custom package using this exact "
            "required_operators.config; keep model and native runtime in a manually "
            "installed optional package, never in the base APK."
        ),
    }
    (output_dir / "model-audit.json").write_text(
        json.dumps(report, ensure_ascii=False, indent=2) + "\n",
        encoding="utf-8",
    )
    print(json.dumps(report, ensure_ascii=False, indent=2))


if __name__ == "__main__":
    main()
