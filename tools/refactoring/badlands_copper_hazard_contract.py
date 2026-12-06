#!/usr/bin/env python3
"""Check copper trial delayed strike and ore projectile lifecycle extraction."""
import json
from pathlib import Path
import subprocess
from badlands_area_combat_contract import restore_badlands_area

ROOT = Path(__file__).resolve().parents[2]
M = json.loads((ROOT / "tools/refactoring/badlands_copper_hazard_contract.json").read_text(encoding="utf-8"))
OWNER = "org.slavicmyths.entity.boss.badlands.kingdom.CopperMistress"
IMPORT = "\nimport org.slavicmyths.entity.boss.badlands.effect.CopperTrialHazards;"

def restore_copper_hazards(fqcn, source):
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
    assert restore_copper_hazards(OWNER,after) == before
    canonical = (ROOT / M["canonical"]).read_text(encoding="utf-8")
    for key in ("body","types","fields","oldRemove","oldClean"):
        assert canonical.count(M[key]) == 1, key
    assert canonical.count("public int shotCount(){return shots.size();}") == 1
    assert canonical.count("shots.add(new Shot(from,velocity,visual,ore));") == 1
    print("PASS Copper trial delayed strikes, ore projectiles, visual cleanup")

if __name__ == "__main__":
    verify()
