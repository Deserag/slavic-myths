"""Prove extracted server bodies retain the committed pre-extraction implementation."""
from pathlib import Path
import hashlib
import json
import re

ROOT = Path(__file__).resolve().parents[2]
FIXTURE = json.loads((ROOT / "tools/refactoring/fixtures/desert-execution-baseline.json").read_text(encoding="utf-8"))
SOURCE = ROOT / "src/main/java/org/slavicmyths/desert"
s = (SOURCE / "DesertWeaponSkills.java").read_text(encoding="utf-8")
tuning = (SOURCE / "DesertAbilityTuning.java").read_text(encoding="utf-8")
for name, literal in FIXTURE["constants"].items():
    assert re.search(r"static final (?:int|float) " + name + r" = " + re.escape(literal) + ";", tuning), name
assert "return slot == 1 ? 5 : 4;" in tuning
assert "this==SCORPION_DOUBLE?4:this==GLASS_BLADE?6:this==QUICKSAND_WHIP?9:24" in (SOURCE / "DesertWeaponSpec.java").read_text(encoding="utf-8")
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
adapter = (SOURCE / "DesertWeaponItem.java").read_text(encoding="utf-8")
assert adapter.index("DesertWeaponSkills.tick(p)") < adapter.index("DesertWeaponState.mirror")
assert "DesertWeaponSkills.logout(e.getEntity().getUUID())" in adapter
print(f"Desert execution PASS: {len(parts)} exact original server bodies, {len(FIXTURE['constants'])} tuning values")
