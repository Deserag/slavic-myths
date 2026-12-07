#!/usr/bin/env python3
"""Preserve original targeting acquisition call sites and distinct queen policy."""
import json
from pathlib import Path
import subprocess

ROOT = Path(__file__).resolve().parents[2]
MANIFEST = json.loads((ROOT / "tools/refactoring/desert_targeting_contract.json").read_text(encoding="utf-8"))
DIR = "src/main/java/org/slavicmyths/entity/boss/desert/"

def restore_targeting(fqcn, source):
    name = fqcn.removeprefix("org.slavicmyths.entity.boss.desert.")
    row = MANIFEST["entities"].get(name)
    if row is None:
        return source
    assert source.count(row["replacement"]) == 1, name
    return source.replace(row["replacement"], row["old"], 1)

def verify():
    rows = MANIFEST["entities"]
    assert len(rows) == 5
    for name, row in rows.items():
        path = DIR + name + ".java"
        old = subprocess.check_output(["git", "show", MANIFEST["baseline"] + ":" + path], cwd=ROOT, text=True, encoding="utf-8")
        new = (ROOT / path).read_text(encoding="utf-8")
        assert old.count(row["old"]) == 1 and new.count(row["replacement"]) == 1, name
        assert ("inflate(" + str(row["radius"]) + ")") in row["old"], name
        assert ("DesertTargeting.acquireQueen(" in row["replacement"]) == (name == "AntQueenEntity")
    print("PASS desert target acquisition call sites: four native target refreshes, queen local-candidate policy")

if __name__ == "__main__":
    verify()
