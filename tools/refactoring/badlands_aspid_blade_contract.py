#!/usr/bin/env python3
"""Check Aspid blade trajectory and native callback extraction."""
import json
from pathlib import Path
import subprocess
from badlands_area_combat_contract import restore_badlands_area

ROOT = Path(__file__).resolve().parents[2]
M = json.loads((ROOT / "tools/refactoring/badlands_aspid_blade_contract.json").read_text(encoding="utf-8"))
OWNER = "org.slavicmyths.entity.boss.badlands.Aspid"
IMPORT = "\nimport org.slavicmyths.entity.boss.badlands.effect.AspidBladeHazard;"

def restore_aspid_blades(fqcn, source):
    if fqcn != OWNER:
        return source
    for rewrite in M["rewrites"]:
        assert source.count(rewrite["replacement"]) == 1
        source = source.replace(rewrite["replacement"], rewrite["old"], 1)
    assert source.count(IMPORT) == 1
    return source.replace(IMPORT, "", 1)

def verify():
    before = subprocess.check_output(["git","show",M["baseline"]+":"+M["path"]],cwd=ROOT,text=True,encoding="utf-8")
    after = restore_badlands_area(OWNER, (ROOT / M["path"]).read_text(encoding="utf-8"))
    assert restore_aspid_blades(OWNER,after) == before
    canonical = (ROOT / M["canonical"]).read_text(encoding="utf-8")
    assert canonical.count(M["body"]) == 1
    assert canonical.count(M["rewrites"][0]["old"]) == 1
    assert canonical.count("public void clear(){blades.clear();}") == 1
    print("PASS Aspid blade spawn, reverse traversal, collision and cap callbacks")

if __name__ == "__main__":
    verify()
