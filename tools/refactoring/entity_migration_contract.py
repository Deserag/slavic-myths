#!/usr/bin/env python3
"""Verify pure package moves preserve class bodies, IDs and registry bootstrap order.

Baseline is per class, immediately before its move. Later intentional semantic
refactors must be reviewed separately, rather than resetting these baselines.
"""
import json
from pathlib import Path
import re
import subprocess

ROOT = Path(__file__).resolve().parents[2]
MANIFEST = ROOT / "tools/refactoring/entity_migrations.json"
JAVA = "src/main/java/"
HEADER = re.compile(r"^\s*(?:package|import)\s+(?:static\s+)?[\w.*]+\s*;[^\S\n]*\n?", re.M)


def source_path(fqcn):
    return JAVA + fqcn.replace(".", "/") + ".java"


def original(ref, path):
    return subprocess.check_output(
        ["git", "show", f"{ref}:{path}"], cwd=ROOT, text=True, encoding="utf-8"
    )


def normalized(source, renames):
    # Package/import changes are the only unqualified changes allowed.
    # Match exact class names, not prefixes of other Java symbols.
    for old, new in renames.items():
        source = re.sub(r"(?<![\w$])" + re.escape(old) + r"(?![\w$])", new, source)
    return HEADER.sub("", source).strip()


def expected_body(source, row, renames):
    # Explicit, individually recorded package-boundary access widening only.
    for change in row.get("visibility_changes", []):
        before, after = change["before"], change["after"]
        assert after == "public " + before, "Non-visibility change"
        assert not re.match(r"(?:public|protected|private)\b", before)
        assert source.count(before) == 1, "Ambiguous visibility change: " + before
        source = source.replace(before, after, 1)
    return normalized(source, renames)


def main():
    manifest = json.loads(MANIFEST.read_text(encoding="utf-8"))
    rows = manifest["migrations"]
    renames = {row["old"]: row["new"] for row in rows}
    assert len(renames) == len(rows) == len(set(renames.values())), "Duplicate migration"
    for row in rows:
        old, new = source_path(row["old"]), source_path(row["new"])
        assert not (ROOT / old).exists(), f"Old class remains: {old}"
        path = ROOT / new
        assert path.is_file(), f"Missing destination: {new}"
        current = path.read_text(encoding="utf-8")
        package = row["new"].rsplit(".", 1)[0]
        assert re.search(r"^package\s+" + re.escape(package) + r"\s*;", current, re.M), new
        before = original(row["baseline"], old)
        assert expected_body(before, row, renames) == normalized(current, renames), f"Moved class body changed: {new}"
    for row in manifest["registration_baselines"]:
        path = row["path"]
        before = original(row["baseline"], path)
        after = (ROOT / path).read_text(encoding="utf-8")
        assert normalized(before, renames) == normalized(after, renames), f"Registration body/order changed: {path}"
    visibility = sum(len(row.get("visibility_changes", [])) for row in rows)
    print(f"PASS entity migration contract: {len(rows)} class bodies, {visibility} explicit visibility widenings, and {len(manifest['registration_baselines'])} registration bodies")


if __name__ == "__main__":
    main()
