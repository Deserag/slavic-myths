#!/usr/bin/env python3
"""Check all six Badlands boss area/impact execution policies."""
import json
from pathlib import Path
import subprocess

ROOT = Path(__file__).resolve().parents[2]
M = json.loads((ROOT / "tools/refactoring/badlands_area_combat_contract.json").read_text(encoding="utf-8"))
IMPORT = "\nimport org.slavicmyths.entity.boss.badlands.combat.BadlandsAreaCombat;"

def restore_badlands_area(fqcn, source):
    row = M["entities"].get(fqcn)
    if row is None:
        return source
    assert source.count(row["replacement"]) == 1, fqcn
    assert source.count(IMPORT) == 1, fqcn
    return source.replace(row["replacement"], row["old"], 1).replace(IMPORT, "", 1)

def verify():
    canonical = (ROOT / M["canonical"]).read_text(encoding="utf-8")
    assert len(M["entities"]) == 6
    for owner,row in M["entities"].items():
        before = subprocess.check_output(["git","show",M["baseline"]+":"+row["path"]],cwd=ROOT,text=True,encoding="utf-8")
        after = (ROOT / row["path"]).read_text(encoding="utf-8")
        assert restore_badlands_area(owner,after) == before, owner
        assert canonical.count(row["body"]) == 1, owner
    print("PASS six native Badlands boss impact policies and exact call-site restoration")

if __name__ == "__main__":
    verify()
