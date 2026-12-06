#!/usr/bin/env python3
"""Check Vulture AI extraction against the frozen native implementation."""
import json
from pathlib import Path
import subprocess
from badlands_vulture_flock_contract import restore_vulture_flock
from badlands_vulture_patrol_contract import restore_vulture_patrol
from badlands_vulture_encounter_contract import restore_vulture_encounter

ROOT = Path(__file__).resolve().parents[2]
M = json.loads((ROOT / "tools/refactoring/badlands_vulture_ai_contract.json").read_text(encoding="utf-8"))
OWNER = "org.slavicmyths.entity.boss.badlands.GriffonVulture"
IMPORT = "\nimport org.slavicmyths.entity.boss.badlands.ai.GriffonVultureFlightAI;"

def restore_vulture_ai(fqcn, source):
    if fqcn != OWNER:
        return source
    assert source.count(M["replacement"]) == 1
    assert source.count(IMPORT) == 1
    return source.replace(M["replacement"], M["old"], 1).replace(IMPORT, "", 1)

def verify():
    before = subprocess.check_output(["git", "show", M["baseline"] + ":" + M["path"]], cwd=ROOT, text=True, encoding="utf-8")
    after = restore_vulture_patrol(OWNER, restore_vulture_flock(OWNER, (ROOT / M["path"]).read_text(encoding="utf-8")))
    assert restore_vulture_ai(OWNER, restore_vulture_encounter(OWNER, after)) == before
    canonical = (ROOT / M["canonical"]).read_text(encoding="utf-8")
    old = M["old"]
    target = old[old.index("        var p="):old.index("\n    }")]
    target = target.replace("distanceToSqr(p)", "bird.distanceToSqr(p)")
    assert canonical.count(target) == 1
    clear = "private static boolean clear(GriffonVulture bird,Vec3 v){return bird.level().noCollision(bird,bird.getBoundingBox().move(v));}"
    assert canonical.count(clear) == 1
    move = old[old.index("        Vec3 direction="):old.index("        if(v.horizontalDistanceSqr()")]
    move = move.replace("subtract(position())", "subtract(bird.position())")
    move = move.replace("setDeltaMovement(", "bird.setDeltaMovement(").replace("getDeltaMovement()", "bird.getDeltaMovement()")
    move = move.replace("return;", "return null;").replace("clear(v)", "clear(bird,v)").replace("clear(up)", "clear(bird,up)")
    assert canonical.count(move + "        return v;") == 1
    print("PASS Griffon vulture native target validation and flight steering parity")

if __name__ == "__main__":
    verify()
