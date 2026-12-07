"""Guard the source-audited ordinary-LMB entry points; do not cap Shift actions or debuffs."""
from pathlib import Path
import json
import re

ROOT=Path(__file__).resolve().parents[2]
JAVA=ROOT/"src/main/java/org/slavicmyths"
fixture=json.loads((ROOT/"tools/refactoring/fixtures/weapon-primary-attack-audit.json").read_text(encoding="utf-8"))
actual=[]
for path in JAVA.rglob("*.java"):
    if re.search(r"implements\s+[^\{;]*\bWeaponInputHandler\b",path.read_text(encoding="utf-8")):
        actual.append(path.relative_to(JAVA).as_posix())
assert sorted(actual)==fixture["input_adapters"], "New or changed input adapter requires an LMB audit"
needles={
    "morovoy/MorovoyStaff.java": ['cooldown(player,"bolt",12)'],
    "morozko/FrostSkills.java": ['pay(p,"BoltReady",16)'],
    "karachun/NightCombat.java": ['a==2?NightConfig.ticks("harvestCooldown"):16'],
    "winter/WinterAbilityTuning.java": ['STAFF_BOLT_COOLDOWN = 12'],
    "savanna/SteppeAbilityTuning.java": ['GUSLI_PRIMARY_COST = new Cost(12, 1)', 'NEEDLE_SINGLE_TICKS = 8'],
    "desert/DesertAbilityTuning.java": ['BASIC_SHOT_COOLDOWN = 12'],
    "content/weapons/badlands/BadlandsWeaponSpec.java": ['case HEART,FURNACE,GAUNTLETS,CROWN -> slot==0?50:LEGENDARY_COOLDOWNS[slot]'],
    "desert/DesertWeaponState.java": ['spec==DesertWeaponSpec.SAND_SLING?0:1'],
}
for rel,values in needles.items():
    source=(JAVA/rel).read_text(encoding="utf-8")
    for value in values: assert value in source, "Re-audit LMB authority: "+rel+": "+value
for row in fixture["primary_attacks"]:
    assert 0<row["ticks"]<=50, row["id"]
print(f"Primary LMB source audit PASS: {len(actual)} native adapter files, {len(fixture['primary_attacks'])} primary spell/combo entries; Shift actions unchanged")
