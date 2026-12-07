#!/usr/bin/env python3
"""Preserve natural flock formation and the shared all-or-discard transaction."""
import json
from pathlib import Path
import subprocess
from badlands_vulture_flock_contract import restore_vulture_flock
from badlands_vulture_patrol_contract import restore_vulture_patrol

ROOT = Path(__file__).resolve().parents[2]
M = json.loads((ROOT / "tools/refactoring/badlands_vulture_encounter_contract.json").read_text(encoding="utf-8"))
OWNER = "org.slavicmyths.entity.boss.badlands.GriffonVulture"
IMPORT = "\nimport org.slavicmyths.entity.boss.badlands.encounter.GriffonFlockEncounter;"

def restore_vulture_encounter(fqcn, source):
    if fqcn != OWNER:
        return source
    assert source.count(M["replacement"]) == 1 and source.count(IMPORT) == 1
    return source.replace(M["replacement"], M["old"], 1).replace(IMPORT, "", 1)

def restore_boss_flock_transaction(source):
    assert source.count(M["newBoss"]) == 1 and source.count(M["transaction"]) == 1
    return source.replace(M["newBoss"], M["oldBoss"], 1)

def verify():
    before = subprocess.check_output(["git", "show", M["baseline"] + ":" + M["path"]], cwd=ROOT, text=True, encoding="utf-8")
    after = restore_vulture_patrol(OWNER, restore_vulture_flock(OWNER, (ROOT / M["path"]).read_text(encoding="utf-8")))
    assert restore_vulture_encounter(OWNER, after) == before
    canonical = (ROOT / M["canonical"]).read_text(encoding="utf-8")
    old = M["old"]
    loop = old[old.index("        List<GriffonVulture> created="):old.index("        List<GriffonVulture> added=")]
    init = "            bird.finalizeSpawn(w,w.getCurrentDifficultyAt(bird.blockPosition()),MobSpawnType.NATURAL,new FlockData(flock,home));\n            bird.motion(FLAP);bird.rest=0;"
    assert loop.count(init) == 1
    assert M["replacement"].count(init) == 1
    loop = loop.replace(init, "            initialize.accept(bird);")
    loop = loop.replace("pendingFlock-1", "pendingFlock.getAsInt()-1").replace("at=position()", "at=leader.position()").replace("at.z,getYRot()", "at.z,leader.getYRot()")
    assert canonical.count(loop + "        return addAllOrDiscard(w,created);") == 1
    rollback = old[old.index("        List<GriffonVulture> added="):old.index("        pendingFlock=0;")]
    rollback = rollback.replace("var bird:created", "var v:birds").replace("addFreshEntity(bird)", "addFreshEntity(v)").replace("added.add(bird)", "added.add(v)")
    assert M["transaction"].count(rollback + "        return true;") == 1
    assert M["transaction"].count(M["oldBoss"].replace("var v:made", "var v:birds")) == 1
    restore_boss_flock_transaction(canonical)
    print("PASS natural flock candidate, initialization and rollback parity; shared boss transaction")

if __name__ == "__main__":
    verify()
