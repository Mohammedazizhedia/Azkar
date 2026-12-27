#!/usr/bin/env python3
"""Validate the canonical Azkar V13 draft dataset before it is committed or published."""

from __future__ import annotations

import json
import sys
from collections import defaultdict
from pathlib import Path

from jsonschema import Draft202012Validator, FormatChecker

ROOT = Path(__file__).resolve().parents[1]
DATA_PATH = ROOT / "androidApp/src/main/assets/content/azkar-encyclopedia-v13.source.json"
SCHEMA_PATH = ROOT / "docs/schemas/azkar-encyclopedia-v13.schema.json"


def fail(message: str) -> None:
    raise SystemExit(f"VALIDATION FAILED: {message}")


def main() -> None:
    try:
        data = json.loads(DATA_PATH.read_text(encoding="utf-8"))
        schema = json.loads(SCHEMA_PATH.read_text(encoding="utf-8"))
    except Exception as exc:
        fail(f"JSON read/parse error: {exc}")

    errors = sorted(
        Draft202012Validator(schema, format_checker=FormatChecker()).iter_errors(data),
        key=lambda error: list(error.absolute_path),
    )
    if errors:
        for error in errors[:30]:
            location = "$" + "".join(
                f"[{part}]" if isinstance(part, int) else f".{part}"
                for part in error.absolute_path
            )
            print(f"{location}: {error.message}", file=sys.stderr)
        fail(f"JSON Schema reported {len(errors)} error(s).")

    items = data["master_items"]
    by_id: dict[int, dict] = {}
    for item in items:
        record_id = item.get("id")
        if not isinstance(record_id, int) or record_id <= 0:
            fail(f"Invalid master item ID: {record_id!r}")
        if record_id in by_id:
            fail(f"Duplicate master item ID: {record_id}")
        if not isinstance(item.get("text"), str) or not item["text"].strip():
            fail(f"Master item {record_id} has an empty text.")
        if not isinstance(item.get("source"), str) or not item["source"].strip():
            fail(f"Master item {record_id} has an empty source.")
        by_id[record_id] = item

    if data["total_master_records"] != len(items):
        fail("total_master_records does not match master_items length.")

    resolved: dict[int, int] = {}

    def resolve(record_id: int, trail: set[int] | None = None) -> int:
        if record_id in resolved:
            return resolved[record_id]
        trail = set() if trail is None else trail
        if record_id in trail:
            fail(f"duplicateOf cycle detected at record {record_id}.")
        trail.add(record_id)
        item = by_id.get(record_id)
        if item is None:
            fail(f"duplicateOf points to missing record {record_id}.")
        target = item.get("duplicateOf")
        canonical_id = resolve(target, trail) if target is not None else record_id
        resolved[record_id] = canonical_id
        return canonical_id

    for record_id in by_id:
        resolve(record_id)

    unique_count = len(set(resolved.values()))
    if data["total_unique_items"] != unique_count:
        fail(
            f"total_unique_items={data['total_unique_items']} but duplicateOf resolves to {unique_count}."
        )
    if data["total_source_records"] > len(items):
        fail("total_source_records cannot exceed total_master_records.")

    # Build the authoritative many-to-many matrix from canonical records.
    groups_by_canonical: dict[int, set[str]] = defaultdict(set)
    for record_id, item in by_id.items():
        canonical_id = resolved[record_id]
        for group_name in item.get("groups", []):
            if group_name and group_name != "مقترح - خصائص التطبيق":
                groups_by_canonical[canonical_id].add(group_name)

    group_catalog = data["group_catalog"]
    group_ids: set[str] = set()
    group_names: set[str] = set()
    group_items_by_id: dict[str, set[int]] = {}
    for group in group_catalog:
        group_id, name = group["id"], group["name"]
        if group_id in group_ids or name in group_names:
            fail(f"Duplicate group ID/name: {group_id} / {name}")
        group_ids.add(group_id)
        group_names.add(name)
        if not group.get("icon", "").strip():
            fail(f"Group {group_id} has no icon.")
        ids = group["item_ids"]
        if len(ids) != len(set(ids)):
            fail(f"Group {group_id} contains duplicate item_ids.")
        expected = {
            canonical_id
            for canonical_id, names in groups_by_canonical.items()
            if name in names
        }
        actual = set(ids)
        if actual != expected:
            missing, extra = sorted(expected - actual), sorted(actual - expected)
            fail(f"Group {group_id} matrix mismatch; missing={missing[:12]}, extra={extra[:12]}")
        group_items_by_id[group_id] = actual

    # Subgroups are references, not copied content. Every parent-group item must be
    # covered exactly at least once by a subgroup or explicitly marked unassigned.
    subgroup_ids: set[str] = set()
    subgroup_count = 0
    subgroup_memberships = 0
    for parent in data["subgroup_catalog"]:
        group_id = parent["group_id"]
        if group_id not in group_items_by_id:
            fail(f"Unknown subgroup parent group: {group_id}")
        parent_ids = group_items_by_id[group_id]
        covered: set[int] = set()
        for subgroup in parent["subgroups"]:
            subgroup_count += 1
            subgroup_id = subgroup["id"]
            if subgroup_id in subgroup_ids:
                fail(f"Duplicate subgroup ID: {subgroup_id}")
            subgroup_ids.add(subgroup_id)
            if not subgroup.get("icon", "").strip():
                fail(f"Subgroup {subgroup_id} has no icon.")
            ids = subgroup["item_ids"]
            if len(ids) != len(set(ids)):
                fail(f"Subgroup {subgroup_id} contains duplicate item_ids.")
            outside = set(ids) - parent_ids
            if outside:
                fail(f"Subgroup {subgroup_id} contains items outside {group_id}: {sorted(outside)[:12]}")
            covered.update(ids)
            subgroup_memberships += len(ids)
        unassigned = set(parent.get("unassigned_item_ids", []))
        if not unassigned.issubset(parent_ids):
            fail(f"Unassigned items do not belong to parent {group_id}.")
        covered.update(unassigned)
        if covered != parent_ids:
            fail(
                f"Subgroup coverage mismatch for {group_id}; "
                f"uncovered={sorted(parent_ids - covered)[:12]}, "
                f"unexpected={sorted(covered - parent_ids)[:12]}"
            )

    group_summary = data["group_catalog_summary"]
    actual_group_refs = sum(len(group["item_ids"]) for group in group_catalog)
    actual_group_unique = len(set().union(*group_items_by_id.values())) if group_items_by_id else 0
    if group_summary.get("group_count") != len(group_catalog):
        fail("group_catalog_summary.group_count is stale.")
    if group_summary.get("unique_item_count") != actual_group_unique:
        fail("group_catalog_summary.unique_item_count is stale.")
    if group_summary.get("runtime_membership_reference_count") != actual_group_refs:
        fail("group_catalog_summary.runtime_membership_reference_count is stale.")
    if data["quality_resolution_audit"].get("runtime_group_placement_count") != actual_group_refs:
        fail("quality_resolution_audit.runtime_group_placement_count is stale.")

    subgroup_summary = data["subgroup_catalog_summary"]
    if subgroup_summary.get("subgroup_count") != subgroup_count:
        fail("subgroup_catalog_summary.subgroup_count is stale.")
    if subgroup_summary.get("explicit_subgroup_memberships") != subgroup_memberships:
        fail("subgroup_catalog_summary.explicit_subgroup_memberships is stale.")

    if subgroup_summary.get("parent_group_count") != len(group_catalog):
        fail("subgroup_catalog_summary.parent_group_count is stale.")
    subgroup_parent_ids = [parent["group_id"] for parent in data["subgroup_catalog"]]
    if len(subgroup_parent_ids) != len(set(subgroup_parent_ids)):
        fail("subgroup_catalog contains duplicate parent group entries.")
    if set(subgroup_parent_ids) != group_ids:
        fail("subgroup_catalog must contain exactly one parent entry for every main group.")

    actual_source_subgroups = sum(
        1
        for parent in data["subgroup_catalog"]
        for subgroup in parent["subgroups"]
        if subgroup.get("origin") != "curated_runtime"
    )
    actual_curated_subgroups = subgroup_count - actual_source_subgroups
    actual_curated_subgroup_memberships = sum(
        len(subgroup["item_ids"])
        for parent in data["subgroup_catalog"]
        for subgroup in parent["subgroups"]
        if subgroup.get("origin") == "curated_runtime"
    )
    if subgroup_summary.get("source_derived_subgroup_count") != actual_source_subgroups:
        fail("subgroup_catalog_summary.source_derived_subgroup_count is stale.")
    if subgroup_summary.get("curated_runtime_subgroup_count") != actual_curated_subgroups:
        fail("subgroup_catalog_summary.curated_runtime_subgroup_count is stale.")
    if subgroup_summary.get("curated_runtime_subgroup_memberships") != actual_curated_subgroup_memberships:
        fail("subgroup_catalog_summary.curated_runtime_subgroup_memberships is stale.")
    actual_unassigned = sum(len(parent.get("unassigned_item_ids", [])) for parent in data["subgroup_catalog"])
    if subgroup_summary.get("group_items_without_source_subgroup") != actual_unassigned:
        fail("subgroup_catalog_summary.group_items_without_source_subgroup is stale.")

    source_audit = data.get("source_membership_audit", {})
    raw_source_refs = source_audit.get("matrix_projection_placements")
    canonical_source_refs = source_audit.get("canonicalized_matrix_projection_placements")
    if group_summary.get("raw_source_matrix_membership_count") != raw_source_refs:
        fail("group_catalog_summary.raw_source_matrix_membership_count is stale.")
    if group_summary.get("canonicalized_source_matrix_membership_count") != canonical_source_refs:
        fail("group_catalog_summary.canonicalized_source_matrix_membership_count is stale.")
    if group_summary.get("membership_reference_count") != canonical_source_refs:
        fail("group_catalog_summary.membership_reference_count is stale.")
    if group_summary.get("curated_runtime_membership_reference_count") != actual_group_refs - canonical_source_refs:
        fail("group_catalog_summary.curated_runtime_membership_reference_count is stale.")
    if source_audit.get("source_alias_placements_collapsed") != raw_source_refs - canonical_source_refs:
        fail("source_membership_audit.source_alias_placements_collapsed is stale.")

    quality_audit = data["quality_resolution_audit"]
    if quality_audit.get("source_matrix_membership_count") != raw_source_refs:
        fail("quality_resolution_audit.source_matrix_membership_count is stale.")
    explicit_aliases = quality_audit.get("explicit_duplicate_aliases", [])
    if quality_audit.get("canonical_dhikr_count") != quality_audit.get("source_record_count") - len(explicit_aliases):
        fail("quality_resolution_audit.canonical_dhikr_count is stale.")
    if data.get("duplicate_source_record_count") != len(explicit_aliases):
        fail("duplicate_source_record_count is stale.")
    pending_quality = quality_audit.get("quality_followup_record_ids", [])
    resolved_quality = quality_audit.get("resolved_quality_followup_record_ids", [])
    if len(pending_quality) != len(set(pending_quality)) or len(resolved_quality) != len(set(resolved_quality)):
        fail("quality_resolution_audit contains duplicate follow-up IDs.")
    if set(pending_quality) & set(resolved_quality):
        fail("A quality follow-up is both pending and resolved.")
    if quality_audit.get("completed") != (len(pending_quality) == 0):
        fail("quality_resolution_audit.completed does not match pending follow-ups.")
    for pending_id in pending_quality:
        pending_item = by_id.get(pending_id)
        if pending_item is None or pending_item.get("duplicateOf") is not None:
            fail(f"Pending quality follow-up {pending_id} must remain a canonical source row.")
        if pending_item.get("quality_review", {}).get("status") != "pending":
            fail(f"Pending quality follow-up {pending_id} must carry quality_review.status=pending.")
    for candidate in data.get("deduplication", {}).get("pending_exact_text_duplicate_candidates", []):
        candidate_ids = candidate.get("record_ids", [])
        if len(candidate_ids) != 2 or any(candidate_id not in by_id for candidate_id in candidate_ids):
            fail("Pending duplicate candidate must reference exactly two existing master IDs.")
        if resolve(candidate_ids[0]) == resolve(candidate_ids[1]):
            fail(f"Pending duplicate candidate {candidate_ids} is already aliased; keep both canonical until reviewed.")

    prophet_audit = data.get("prophet_dua_coverage_audit", {})
    prophet_subgroup = next(
        (
            subgroup
            for parent in data["subgroup_catalog"]
            for subgroup in parent["subgroups"]
            if subgroup["id"] == prophet_audit.get("subgroup_id")
        ),
        None,
    )
    if prophet_subgroup is None:
        fail("Prophet dua index subgroup is missing.")
    if prophet_audit.get("current_indexed_positions") != len(prophet_subgroup["item_ids"]):
        fail("Prophet dua coverage audit count is stale.")

    metadata = data["update_metadata"]
    if metadata.get("schema_version") != data["schema_version"]:
        fail("update_metadata.schema_version differs from root schema_version.")
    if metadata.get("revision", 0) < 1:
        fail("update_metadata.revision must be positive.")

    print(
        "VALIDATION PASSED: "
        f"master={len(items)}, unique={unique_count}, groups={len(group_catalog)}, "
        f"group_refs={actual_group_refs}, subgroups={subgroup_count}, "
        f"subgroup_refs={subgroup_memberships}, prophet_index={len(prophet_subgroup['item_ids'])}, "
        f"release={metadata['release_version']} revision={metadata['revision']}."
    )


if __name__ == "__main__":
    main()
