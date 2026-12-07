"""Prove extracted server bodies retain the committed pre-extraction implementation."""
from pathlib import Path
import hashlib
import json
import re

ROOT = Path(__file__).resolve().parents[2]
FIXTURE = json.loads((ROOT / "tools/refactoring/fixtures/desert-execution-baseline.json").read_text(encoding="utf-8"))
SOURCE = ROOT / "src/main/java/org/slavicmyths/desert"
ANT_FIXTURE = json.loads((ROOT / "tools/refactoring/fixtures/desert-ant-extraction.json").read_text(encoding="utf-8"))
s = (SOURCE.parent / "content/weapons/desert/DesertWeaponSkills.java").read_text(encoding="utf-8")
s = s.replace("package org.slavicmyths.content.weapons.desert;", "package org.slavicmyths.desert;", 1)
s = s.replace("public final class DesertWeaponSkills", "final class DesertWeaponSkills", 1)
for method in ("tick", "logout", "execute", "mirageVolley"):
    s = s.replace(f"    public static void {method}(", f"    static void {method}(", 1)
# Ignore package-only imports when comparing committed execution offsets.
for moved in ("DesertWeaponSpec", "DesertWeaponState", "DesertAbilityTuning", "DesertWeaponTargeting"):
    s = s.replace(f"\nimport org.slavicmyths.content.weapons.desert.{moved};\n", "\n", 1)
for regional in ("AntContent", "AntMinionEntity", "RegionalDesertAccessories", "DesertAntSummons"):
    s = s.replace(f"\nimport org.slavicmyths.desert.{regional};\n", "\n", 1)
s = s.replace("\nimport org.slavicmyths.content.accessories.desert.RegionalDesertAccessories;\n", "\n", 1)
s = re.sub(r"\Apackage org\.slavicmyths\.desert;\n+", "package org.slavicmyths.desert;\n\n", s, count=1)
assert ANT_FIXTURE["current_colony_case"] in s
s = s.replace(ANT_FIXTURE["current_colony_case"], ANT_FIXTURE["original_colony_case"], 1)
s = s.replace("    private static boolean dash(", ANT_FIXTURE["original_methods"] + "    private static boolean dash(", 1)
tuning = (SOURCE.parent / "content/weapons/desert/DesertAbilityTuning.java").read_text(encoding="utf-8")
for name, literal in FIXTURE["constants"].items():
    assert re.search(r"static final (?:int|float) " + name + r" = " + re.escape(literal) + ";", tuning), name
assert "return slot == 1 ? 5 : 4;" in tuning
assert "this==SCORPION_DOUBLE?4:this==GLASS_BLADE?6:this==QUICKSAND_WHIP?9:24" in (SOURCE.parent / "content/weapons/desert/DesertWeaponSpec.java").read_text(encoding="utf-8")
for position, new, old in reversed(FIXTURE["reverse_edits"]):
    assert s[position:position + len(new)] == new, position
    s = s[:position] + old + s[position + len(new):]
parts = {
    "helper": s[s.index("    private static long now("):s.index("    static void tick(")],
    "pending": s[s.index("        var pending="):s.index("    }\n    static void logout")],
    "execution": s[s.index("        if(p.isShiftKeyDown()!=(s>=2))"):s.index("\n    }\n    static void mirageVolley")],
    "mirage": s[s.index("  String key=DesertWeaponSpec.cooldownKey(DesertWeaponSpec.MIRAGE_BOW.id,slot)"):s.rindex("\n    }")],
}
for name, body in parts.items():
    assert hashlib.sha256(body.encode()).hexdigest() == FIXTURE[name + "_sha256"], name
assert "DesertWeaponItem" not in s and "MirageBowItem" not in s
adapter = (SOURCE.parent / "content/weapons/desert/DesertWeaponItem.java").read_text(encoding="utf-8")
assert adapter.index("DesertWeaponSkills.tick(p)") < adapter.index("DesertWeaponState.mirror")
assert "DesertWeaponSkills.logout(e.getEntity().getUUID())" in adapter
print(f"Desert execution PASS: {len(parts)} exact original server bodies, {len(FIXTURE['constants'])} tuning values")
