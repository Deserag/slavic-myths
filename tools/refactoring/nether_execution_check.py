"""Frozen inverse diff guards native infernal callbacks and stable wire keys."""
from pathlib import Path
import hashlib
import json
import re
ROOT = Path(__file__).resolve().parents[2]
SOURCE = ROOT / "src/main/java/org/slavicmyths/nethersmithing"
fixture = json.loads((ROOT / "tools/refactoring/fixtures/nether-execution-baseline.json").read_text(encoding="utf-8"))
for name, entry in fixture["files"].items():
    s = (SOURCE.parent / "content/weapons/nether" / name).read_text(encoding="utf-8")
    # Reconstruct the original package header before applying frozen offset edits.
    old_header = "package org.slavicmyths.nethersmithing;\n"
    if name == "InfernalBow.java":
        old_header += "\n"
    old_header += "import org.slavicmyths.content.weapons.nether.NetherWeaponSpec.Effects;\n"
    s = re.sub(r"\Apackage org\.slavicmyths\.content\.weapons\.nether;[\s\S]*?"
               r"import org\.slavicmyths\.content\.weapons\.nether\.NetherWeaponSpec\.Effects;\n",
               lambda _: old_header, s, count=1)
    for pos, new, old in reversed(entry["reverse_edits"]):
        assert s[pos:pos+len(new)] == new, (name, pos)
        s = s[:pos] + old + s[pos+len(new):]
    assert hashlib.sha256(s.encode()).hexdigest() == entry["sha256"], name
state = (SOURCE.parent / "content/weapons/nether/NetherWeaponState.java").read_text(encoding="utf-8")
for key in ["NetherSkills", "NetherKnifeSkill", "NetherFlailSkill", "NetherKnifeProc", "NetherKnifeArmorUntil", "OstrogaProc", "InfernalRaw", "InfernalSkill", "InfernalEmpowered", "InfernalHitCount"]:
    assert state.count('"' + key + '"') >= 1, key
assert "Math.max(ledger(player).getLong(id), snapshot.getLong(NetherWeaponSpec.stackDeadlineKey(id)))" in state
assert "if (snapshot.getLong(HUD_READY) != deadline)" in state
for p in [SOURCE.parent / "content/weapons/nether/NetherWeaponState.java", SOURCE.parent / "content/weapons/nether/NetherWeaponSpec.java"]:
    assert "net.minecraft.client" not in p.read_text(encoding="utf-8"), p
print("Nether execution PASS: four original source bodies, saved protocol and common-side boundaries")
