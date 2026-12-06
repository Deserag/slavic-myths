#!/usr/bin/env python3
"""Preserve venom hazard trajectory, collision, status and persistent puddle semantics."""
import json
from pathlib import Path
import subprocess
from badlands_area_combat_contract import restore_badlands_area
import re

ROOT = Path(__file__).resolve().parents[2]
M = json.loads((ROOT / "tools/refactoring/badlands_basilisk_hazards_contract.json").read_text(encoding="utf-8"))
OWNER = "org.slavicmyths.entity.boss.badlands.Basilisk"
IMPORT = "\nimport org.slavicmyths.entity.boss.badlands.effect.BasiliskVenomHazards;\nimport org.slavicmyths.entity.boss.badlands.effect.BasiliskVenomHazards.Puddle;"

def restore_basilisk_hazards(fqcn, source):
    if fqcn != OWNER:
        return source
    for rewrite in reversed(M["rewrites"]):
        assert source.count(rewrite["replacement"]) == 1
        source = source.replace(rewrite["replacement"], rewrite["old"], 1)
    assert source.count(IMPORT) == 1
    return source.replace(IMPORT, "", 1)

def compact(source):
    return re.sub(r"\s+", "", source)

def verify():
    before = subprocess.check_output(["git", "show", M["baseline"] + ":" + M["path"]], cwd=ROOT, text=True, encoding="utf-8")
    after = restore_badlands_area(OWNER, (ROOT / M["path"]).read_text(encoding="utf-8"))
    assert restore_basilisk_hazards(OWNER, after) == before
    canonical = compact((ROOT / M["canonical"]).read_text(encoding="utf-8"))
    old = M["rewrites"][2]["old"]
    shoot = old[old.index("Vec3 d=target"):old.index("\n private void splash")]
    assert canonical.count(compact(shoot)) == 1
    splash = old[old.index("if(puddles.size()"):old.index("\n private void poison")]
    assert canonical.count(compact(splash.replace("ring(w,pos,3)", "ring.apply(w,pos,3)"))) == 1
    tick = old[old.index("  var iterator=shots.iterator()"):]
    tick = tick.replace("Fluid.NONE,this)", "Fluid.NONE,boss)").replace("players(w)", "players.apply(w)").replace("hurtPlayer(hit,", "hurt.apply(hit,").replace("poison(hit,", "poison.accept(hit,").replace("expose(hit,", "expose.accept(hit,").replace("splash(w,hit.position())", "splash(w,hit.position(),ring)").replace("splash(w,block.getLocation())", "splash(w,block.getLocation(),ring)").replace("tickCount", "boss.tickCount").replace("ring(w,q.position,3)", "ring.apply(w,q.position,3)").replace("los(w,q.position", "los.test(w,q.position").replace("poison(p,60)", "poison.accept(p,60)")
    assert canonical.count(compact(tick)) == 1
    assert canonical.count(compact("private static final class Shot{Vec3 pos,vel;int life=32;Shot(Vec3 p,Vec3 v){pos=p;vel=v;}}")) == 1
    assert canonical.count(compact("public record Puddle(Vec3 position,long until){}")) == 1
    assert canonical.count(compact("public void clear(){puddles.clear();shots.clear();}")) == 1
    assert canonical.count(compact("public List<Puddle> persistencePuddles(){return puddles;}")) == 1
    print("PASS Basilisk venom hazard: exact projectile/puddle lifecycle, callback order and persistence handoff")

if __name__ == "__main__":
    verify()
