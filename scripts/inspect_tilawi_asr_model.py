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
EXPECTED_VOCAB_SIZE = 1025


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
    if not isinstance(revision, str) or not re.fullmatch(r"[0-9a-f]{40}", revision):
        raise RuntimeError("Hugging Face did not return an immutable 40-character model revision")

    base_url = f"https://huggingface.co/{HF_REPOSITORY}/resolve/{revision}"
    checksums = fetch_bytes(f"{base_url}/{CHECKSUMS_FILE}").decode("utf-8")
    expected = expected_checksum(checksums, MODEL_FILE)

    model_path = output_dir / MODEL_FILE
    download_file(f"{base_url}/{MODEL_FILE}?download=true", model_path)
    actual = sha256(model_path)
    if actual != expected:
        model_path.unlink(missing_ok=True)
        raise RuntimeError(f"Model SHA-256 mismatch: expected {expected}, received {actual}")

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

    report = {
        "model_repository": HF_REPOSITORY,
        "model_revision": revision,
        "model_file": MODEL_FILE,
        "model_size_bytes": model_path.stat().st_size,
        "model_sha256": actual,
        "onnx_ir_version": int(model.ir_version),
        "opsets": opset_by_domain,
        "operator_count": sum(len(values) for values in operators.values()),
        "operators": {domain: sorted(values) for domain, values in sorted(operators.items())},
        "inputs": inputs,
        "outputs": outputs,
        "runtime_build_next_step": (
            "Build a pinned Android ONNX Runtime custom package using this exact "
            "required_operators.config; measure ABI-specific AAR and APK deltas."
        ),
    }
    (output_dir / "model-audit.json").write_text(
        json.dumps(report, ensure_ascii=False, indent=2) + "\n",
        encoding="utf-8",
    )
    print(json.dumps(report, ensure_ascii=False, indent=2))


if __name__ == "__main__":
    main()
