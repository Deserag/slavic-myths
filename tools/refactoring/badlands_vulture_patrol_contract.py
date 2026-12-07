#!/usr/bin/env python3
"""Preserve vulture native attack and patrol lifecycle and original state ownership."""
import json
from pathlib import Path
import subprocess
from badlands_vulture_flock_contract import restore_vulture_flock

ROOT = Path(__file__).resolve().parents[2]
M = json.loads((ROOT / "tools/refactoring/badlands_vulture_patrol_contract.json").read_text(encoding="utf-8"))
OWNER = "org.slavicmyths.entity.boss.badlands.GriffonVulture"

def restore_vulture_patrol(fqcn, source):
    if fqcn != OWNER:
        return source
    assert source.count(M["replacement"]) == 1
    return source.replace(M["replacement"], M["old"], 1)

def verify():
    before = subprocess.check_output(["git", "show", M["baseline"] + ":" + M["path"]], cwd=ROOT, text=True, encoding="utf-8")
    after = restore_vulture_flock(OWNER, (ROOT / M["path"]).read_text(encoding="utf-8"))
    assert restore_vulture_patrol(OWNER, after) == before
    canonical = (ROOT / M["canonical"]).read_text(encoding="utf-8")
    assert canonical.count(M["body"]) == 1
    print("PASS vulture strike, pursuit, patrol and landing extraction")

if __name__ == "__main__":
    verify()
