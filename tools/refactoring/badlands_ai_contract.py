#!/usr/bin/env python3
"""Verify the original attack-loop call sites and extracted selector bodies."""
import json
from pathlib import Path
import subprocess

ROOT = Path(__file__).resolve().parents[2]
MANIFEST = json.loads((ROOT / "tools/refactoring/badlands_ai_contract.json").read_text(encoding="utf-8"))

def restore_badlands_ai(fqcn, source):
    row = MANIFEST["entities"].get(fqcn)
    if row is None:
        return source
    assert source.count(row["replacement"]) == 1, fqcn
    return source.replace(row["replacement"], row["old"], 1)

def verify():
    rows = MANIFEST["entities"]
    assert len(rows) == 5
    for name, row in rows.items():
        old = subprocess.check_output(["git", "show", MANIFEST["baseline"] + ":" + row["path"]], cwd=ROOT, text=True, encoding="utf-8")
        new = (ROOT / row["path"]).read_text(encoding="utf-8")
        canonical = (ROOT / row["canonical"]).read_text(encoding="utf-8")
        assert old.count(row["old"]) == 1 and new.count(row["replacement"]) == 1, name
        assert canonical.count(row["body"]) == 1, name
    print("PASS Badlands AI: five attack-selection loops and exact native call sites")

if __name__ == "__main__":
    verify()
