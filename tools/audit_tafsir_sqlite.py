#!/usr/bin/env python3
"""Read-only audit of the pinned Tafsir Center SQLite corpus.

The report intentionally describes schema and coverage without modifying the DB
or extracting/repackaging copyrighted or license-sensitive text.
"""
from __future__ import annotations

import argparse
import hashlib
import json
import re
import sqlite3
from pathlib import Path


def sha256_file(path: Path) -> tuple[str, int]:
    digest = hashlib.sha256()
    size = 0
    with path.open("rb") as stream:
        for chunk in iter(lambda: stream.read(1024 * 1024), b""):
            size += len(chunk)
            digest.update(chunk)
    return digest.hexdigest(), size


def quote_ident(value: str) -> str:
    return '"' + value.replace('"', '""') + '"'


def main() -> None:
    parser = argparse.ArgumentParser()
    parser.add_argument("--db", required=True, type=Path)
    parser.add_argument("--output", required=True, type=Path)
    args = parser.parse_args()

    db_path = args.db.resolve()
    digest, size = sha256_file(db_path)
    connection = sqlite3.connect(f"file:{db_path.as_posix()}?mode=ro", uri=True)
    connection.row_factory = sqlite3.Row
    try:
        quick_check = [row[0] for row in connection.execute("PRAGMA quick_check")]
        tables = []
        for row in connection.execute(
            "SELECT name, sql FROM sqlite_master "
            "WHERE type='table' AND name NOT LIKE 'sqlite_%' ORDER BY name"
        ):
            table_name = row["name"]
            pragma = list(connection.execute(f"PRAGMA table_info({quote_ident(table_name)})"))
            columns = [
                {
                    "name": col["name"],
                    "type": col["type"],
                    "not_null": bool(col["notnull"]),
                    "primary_key_position": col["pk"],
                }
                for col in pragma
            ]
            count = connection.execute(
                f"SELECT COUNT(*) FROM {quote_ident(table_name)}"
            ).fetchone()[0]
            blank_counts = {}
            for col in columns:
                name = col["name"]
                if re.search(r"text|content|tafsir|meaning|translation|body|description", name, re.I):
                    qcol = quote_ident(name)
                    blank_counts[name] = connection.execute(
                        f"SELECT COUNT(*) FROM {quote_ident(table_name)} "
                        f"WHERE {qcol} IS NULL OR TRIM(CAST({qcol} AS TEXT)) = ''"
                    ).fetchone()[0]
            lower_names = {c["name"].lower(): c["name"] for c in columns}
            surah_col = next((v for k, v in lower_names.items() if k in {"surah", "surah_id", "sura", "sura_id", "chapter", "chapter_id"}), None)
            ayah_col = next((v for k, v in lower_names.items() if k in {"ayah", "ayah_id", "verse", "verse_id", "aya", "aya_id"}), None)
            coverage = None
            if surah_col and ayah_col:
                qs, qa = quote_ident(surah_col), quote_ident(ayah_col)
                coverage = {
                    "distinct_surahs": connection.execute(
                        f"SELECT COUNT(DISTINCT {qs}) FROM {quote_ident(table_name)} WHERE {qs} IS NOT NULL"
                    ).fetchone()[0],
                    "distinct_surah_ayah_pairs": connection.execute(
                        f"SELECT COUNT(DISTINCT CAST({qs} AS TEXT) || ':' || CAST({qa} AS TEXT)) "
                        f"FROM {quote_ident(table_name)} WHERE {qs} IS NOT NULL AND {qa} IS NOT NULL"
                    ).fetchone()[0],
                    "invalid_surah_values": connection.execute(
                        f"SELECT COUNT(*) FROM {quote_ident(table_name)} "
                        f"WHERE CAST({qs} AS INTEGER) < 1 OR CAST({qs} AS INTEGER) > 114"
                    ).fetchone()[0],
                    "invalid_ayah_values": connection.execute(
                        f"SELECT COUNT(*) FROM {quote_ident(table_name)} "
                        f"WHERE CAST({qa} AS INTEGER) < 1 OR CAST({qa} AS INTEGER) > 286"
                    ).fetchone()[0],
                    "surah_column": surah_col,
                    "ayah_column": ayah_col,
                }
            tables.append({
                "name": table_name,
                "row_count": count,
                "columns": columns,
                "blank_or_null_text_counts": blank_counts,
                "ayah_coverage": coverage,
                "create_sql": row["sql"],
            })

        report = {
            "audit_version": 1,
            "source": {
                "dataset": "tafsircenter/tafsir-mcp-data",
                "revision": "dbbfa77518a724a10e72d8d7fd48d2d36a50fa9e",
                "filename": "quran.db",
                "sha256": digest,
                "size_bytes": size,
            },
            "database": {
                "quick_check": quick_check,
                "table_count": len(tables),
                "tables": tables,
            },
            "limitations": [
                "This is a structural audit only; it does not establish edition-level redistribution rights.",
                "Coverage is inferred only for tables with recognizable surah/ayah column names.",
                "The maximum ayah value check is a broad sanity bound, not a canonical verse-count validation.",
                "No source text is exported or modified.",
            ],
        }
        args.output.parent.mkdir(parents=True, exist_ok=True)
        args.output.write_text(json.dumps(report, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
        print(json.dumps({
            "sha256": digest,
            "size_bytes": size,
            "quick_check": quick_check,
            "table_count": len(tables),
            "report": str(args.output),
        }, ensure_ascii=False))
        if quick_check != ["ok"]:
            raise SystemExit("SQLite quick_check failed")
    finally:
        connection.close()


if __name__ == "__main__":
    main()
