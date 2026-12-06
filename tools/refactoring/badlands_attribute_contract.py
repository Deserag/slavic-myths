#!/usr/bin/env python3
"""Verify canonical default attribute builders against their original source."""
import json
from pathlib import Path
import re
import subprocess

ROOT = Path(__file__).resolve().parents[2]
MANIFEST = json.loads((ROOT / "tools/refactoring/badlands_attribute_contract.json").read_text(encoding="utf-8"))
CANONICAL = ROOT / "src/main/java/org/slavicmyths/entity/boss/badlands/rules/BadlandsEntityAttributes.java"

def restore_badlands_attributes(fqcn, source):
    row = MANIFEST["entities"].get(fqcn)
    if row is None:
        return source
    assert source.count(row["replacement"]) == 1, fqcn
    return source.replace(row["replacement"], row["old"], 1)

def verify():
    canonical = CANONICAL.read_text(encoding="utf-8")
    rows = MANIFEST["entities"]
    assert len(rows) == 10
    for name, row in rows.items():
        old = subprocess.check_output(["git", "show", row.get("baseline", MANIFEST["baseline"]) + ":" + row["path"]], cwd=ROOT, text=True, encoding="utf-8")
        current = (ROOT / row["path"]).read_text(encoding="utf-8")
        assert old.count(row["old"]) == 1 and current.count(row["replacement"]) == 1, name
        assert canonical.count(row["canonical"]) == 1, name
        body = row["canonical"].split("{", 1)[1]
        if row["owner"]:
            body = re.sub(r"(?<=,)" + re.escape(row["owner"]) + r"\.", "", body)
        assert body == row["old"].split("{", 1)[1], name
    print("PASS Badlands attribute contract: ten exact native builders")

if __name__ == "__main__":
    verify()
