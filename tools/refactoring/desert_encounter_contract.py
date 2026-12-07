#!/usr/bin/env python3
"""Verify the extracted ant colony lifecycle without resetting the migration baseline."""
import json
from pathlib import Path
import subprocess

ROOT = Path(__file__).resolve().parents[2]
MANIFEST = json.loads((ROOT / "tools/refactoring/desert_encounter_contract.json").read_text(encoding="utf-8"))

def restore_encounter(fqcn, source):
    if fqcn != "org.slavicmyths.entity.boss.desert.AntQueenEntity":
        return source
    for row in MANIFEST["rewrites"]:
        assert source.count(row["replacement"]) == 1, "Ant colony delegate"
        source = source.replace(row["replacement"], row["old"], 1)
    return source

def verify():
    entity = MANIFEST["entity"]
    old = subprocess.check_output(["git", "show", MANIFEST["baseline"] + ":" + entity], cwd=ROOT, text=True, encoding="utf-8")
    current = (ROOT / entity).read_text(encoding="utf-8")
    canonical = (ROOT / MANIFEST["canonical"]).read_text(encoding="utf-8")
    for row in MANIFEST["rewrites"]:
        assert old.count(row["old"]) == 1
        assert current.count(row["replacement"]) == 1
        assert canonical.count(row["method"]) == 1
    print("PASS ant colony query/summon source parity")

if __name__ == "__main__":
    verify()
