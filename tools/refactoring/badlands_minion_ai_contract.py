#!/usr/bin/env python3
"""Preserve native minion targeting, cooldown ordering and strike callbacks."""
import json
from pathlib import Path
import subprocess
import re

ROOT = Path(__file__).resolve().parents[2]
M = json.loads((ROOT / "tools/refactoring/badlands_minion_ai_contract.json").read_text(encoding="utf-8"))
IMPORT = "\nimport org.slavicmyths.entity.boss.badlands.ai.BadlandsMinionAI;"
COOLDOWN = "()->{if(attack>0)attack--;return attack;}"

def restore_minion_ai(fqcn, source):
    row = M["entities"].get(fqcn)
    if row is None:
        return source
    for rewrite in row["rewrites"]:
        assert source.count(rewrite["replacement"]) == 1, fqcn
        source = source.replace(rewrite["replacement"], rewrite["old"], 1)
    assert source.count(IMPORT) == 1
    source = source.replace(IMPORT, "", 1)
    if row["removedImport"]:
        anchor = "import net.minecraft.world.level.Level;\n"
        assert source.count(anchor) == 1
        source = source.replace(anchor, anchor + row["removedImport"], 1)
    return source

def compact(source):
    return re.sub(r"\s+", "", source)

def verify():
    canonical = compact((ROOT / M["canonical"]).read_text(encoding="utf-8"))
    rows = M["entities"]
    assert len(rows) == 3 and sum(len(r["rewrites"]) for r in rows.values()) == 5
    for owner, row in rows.items():
        before = subprocess.check_output(["git", "show", M["baseline"] + ":" + row["path"]], cwd=ROOT, text=True, encoding="utf-8")
        after = (ROOT / row["path"]).read_text(encoding="utf-8")
        assert restore_minion_ai(owner, after) == before, owner
        for rewrite in row["rewrites"]:
            old, new = rewrite["old"], rewrite["replacement"]
            assert old.count("if(attack>0)attack--;") == 1 and new.count(COOLDOWN) == 1
            if "followPlayer(" in new or "followCopperTrial(" in new:
                strike = old[old.rindex("{")+1:old.rindex("}")]
                assert new.count(strike) == 1, owner
    boss = rows["org.slavicmyths.entity.boss.badlands.BasiliskGuard"]["rewrites"][0]["old"]
    boss = boss[boss.index("if(t==null"):]
    boss = boss.replace("t==null", "target==null").replace("this,t,", "minion,target,").replace("getNavigation()", "minion.getNavigation()").replace("moveTo(t,", "moveTo(target,").replace("if(attack>0)attack--;if(attack==0", "if(tickCooldown.getAsInt()==0").replace("distanceToSqr(t)", "minion.distanceToSqr(target)").replace("hasLineOfSight(t)", "minion.hasLineOfSight(target)").replace("t.hurt(damageSources().mobAttack(this),8);attack=25;", "target.hurt(minion.damageSources().mobAttack(minion),damage);setCooldown.accept(25);")
    assert canonical.count(compact(boss)) == 1
    player = rows["org.slavicmyths.entity.boss.badlands.ClayGolemMinion"]["rewrites"][0]["old"]
    player = player[:player.rindex("{")]
    player = player.replace("var t=org.slavicmyths.badlands.rewards.BadlandsCombat.summonTarget(p,this);setTarget(t);", "var target=BadlandsCombat.summonTarget(player,minion);minion.setTarget(target);").replace("tickCount", "minion.tickCount").replace("getNavigation().moveTo(t==null?p:t,1)", "minion.getNavigation().moveTo(target==null?player:target,speed)").replace("if(attack>0)attack--;", "int attack=tickCooldown.getAsInt();").replace("t!=null", "target!=null").replace("distanceToSqr(t)", "minion.distanceToSqr(target)").replace("hasLineOfSight(t)", "minion.hasLineOfSight(target)")
    assert canonical.count(compact(player) + "strike.accept(target);") == 1
    copper = rows["org.slavicmyths.entity.boss.badlands.kingdom.CopperTrialGolem"]["rewrites"][1]["old"]
    copper = copper[:copper.rindex("{")]
    copper = copper.replace("var p=", "var target=").replace("java.util.Comparator.comparingDouble(this::distanceToSqr)", "Comparator.comparingDouble(minion::distanceToSqr)").replace("p==null", "target==null").replace("getNavigation()", "minion.getNavigation()").replace("tickCount", "minion.tickCount").replace("moveTo(p,", "moveTo(target,").replace("getLookControl().setLookAt(p)", "minion.getLookControl().setLookAt(target)").replace("if(attack>0)attack--;","").replace("attack==0", "tickCooldown.getAsInt()==0").replace("distanceToSqr(p)", "minion.distanceToSqr(target)").replace("hasLineOfSight(p)", "minion.hasLineOfSight(target)")
    assert canonical.count(compact(copper) + "strike.accept(target);") == 1
    print("PASS Badlands minion AI: three entity owners, five call sites and shared native combat policies")

if __name__ == "__main__":
    verify()
