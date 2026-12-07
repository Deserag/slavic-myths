#!/usr/bin/env python3
"""Check Griffon grab, escape threshold, collision and native release call sites."""
import json
from pathlib import Path
import subprocess
from badlands_area_combat_contract import restore_badlands_area

ROOT = Path(__file__).resolve().parents[2]
M = json.loads((ROOT / "tools/refactoring/badlands_griffon_grab_contract.json").read_text(encoding="utf-8"))
OWNER = "org.slavicmyths.entity.boss.badlands.GriffonBoss"
IMPORT = "\nimport org.slavicmyths.entity.boss.badlands.combat.GriffonGrabAttack;"

def restore_griffon_grab(fqcn, source):
    if fqcn != OWNER:
        return source
    for rewrite in reversed(M["rewrites"]):
        assert source.count(rewrite["replacement"]) == 1, rewrite["replacement"]
        source = source.replace(rewrite["replacement"], rewrite["old"], 1)
    assert source.count(IMPORT) == 1
    return source.replace(IMPORT, "", 1)

def verify():
    before = subprocess.check_output(["git","show",M["baseline"]+":"+M["path"]],cwd=ROOT,text=True,encoding="utf-8")
    after = restore_badlands_area(OWNER, (ROOT / M["path"]).read_text(encoding="utf-8"))
    assert restore_griffon_grab(OWNER,after) == before
    canonical = (ROOT / M["canonical"]).read_text(encoding="utf-8")
    assert canonical.count(M["body"]) == 1
    assert canonical.count("public void reset(){escape=0;grabbed=null;}") == 1
    assert canonical.count("public void clear(){grabbed=null;}") == 1
    assert canonical.count("public void recordDamage(float damage){escape+=damage;}") == 1
    print("PASS Griffon grab capture, collision, escape and release")

if __name__ == "__main__":
    verify()
