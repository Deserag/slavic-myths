#!/usr/bin/env python3
"""Check clay temporary terrain, trap lifecycle and original save-list handoff."""
import json
from pathlib import Path
import subprocess
from badlands_area_combat_contract import restore_badlands_area

ROOT = Path(__file__).resolve().parents[2]
M = json.loads((ROOT / "tools/refactoring/badlands_clay_terrain_contract.json").read_text(encoding="utf-8"))
OWNER = "org.slavicmyths.entity.boss.badlands.ClayGolem"
IMPORT = "\nimport org.slavicmyths.entity.boss.badlands.effect.ClayGolemTerrainHazards;\nimport org.slavicmyths.entity.boss.badlands.effect.ClayGolemTerrainHazards.Temporary;\nimport org.slavicmyths.entity.boss.badlands.effect.ClayGolemTerrainHazards.Trap;"

def restore_clay_terrain(fqcn, source):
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
    assert restore_clay_terrain(OWNER,after) == before
    canonical = (ROOT / M["canonical"]).read_text(encoding="utf-8")
    for key in ("body","fields","types","wall"):
        assert canonical.count(M[key]) == 1, key
    assert canonical.count("public List<Temporary> persistenceBlocks(){return placed;}") == 1
    assert canonical.count("public List<Trap> persistenceTraps(){return traps;}") == 1
    print("PASS Clay Golem temporary terrain, burial transaction, traps and NBT handoff")

if __name__ == "__main__":
    verify()
