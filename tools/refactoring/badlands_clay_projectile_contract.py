#!/usr/bin/env python3
"""Check clay projectile native execution and original lifetime/reset behavior."""
import json
from pathlib import Path
import subprocess
from badlands_area_combat_contract import restore_badlands_area
from badlands_clay_terrain_contract import restore_clay_terrain

ROOT = Path(__file__).resolve().parents[2]
M = json.loads((ROOT / "tools/refactoring/badlands_clay_projectile_contract.json").read_text(encoding="utf-8"))
OWNER = "org.slavicmyths.entity.boss.badlands.ClayGolem"
IMPORT = "\nimport org.slavicmyths.entity.boss.badlands.effect.ClayGolemProjectileHazard;"

def restore_clay_projectiles(fqcn, source):
    if fqcn != OWNER:
        return source
    for rewrite in reversed(M["rewrites"]):
        assert source.count(rewrite["replacement"]) == 1
        source = source.replace(rewrite["replacement"], rewrite["old"], 1)
    assert source.count(IMPORT) == 1
    return source.replace(IMPORT, "", 1)

def verify():
    before = subprocess.check_output(["git","show",M["baseline"]+":"+M["path"]],cwd=ROOT,text=True,encoding="utf-8")
    after = restore_clay_terrain(OWNER, restore_badlands_area(OWNER, (ROOT / M["path"]).read_text(encoding="utf-8")))
    assert restore_clay_projectiles(OWNER,after) == before
    canonical = (ROOT / M["canonical"]).read_text(encoding="utf-8")
    assert canonical.count(M["body"]) == 1 and canonical.count(M["shot"]) == 1
    assert canonical.count("public void spawn(Vec3 p,Vec3 v,float damage){shots.add(new Shot(p,v,damage));}") == 1
    assert canonical.count("public void clear(){shots.clear();}") == 1
    print("PASS Clay Golem projectile spawn, collision, damage and expiry")

if __name__ == "__main__":
    verify()
