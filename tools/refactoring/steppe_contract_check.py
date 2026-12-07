#!/usr/bin/env python3
"""Check migrated steppe boundary, saved key ownership, existing icon routes and tooltips."""
import json
import re
from pathlib import Path
from PIL import Image

root = Path(__file__).resolve().parents[2]
java = root / "src/main/java/org/slavicmyths"
assets = root / "src/main/resources/assets/slavicmyths"
def source(name):
    return (java / name).read_text(encoding="utf-8")

spec = source("content/weapons/steppe/SteppeWeaponSpec.java")
state = source("content/weapons/steppe/SteppeWeaponState.java")
hud = source("client/WeaponSkillHud.java")
registry = source("content/weapons/steppe/SteppeWeapons.java")
executor = source("content/weapons/steppe/SteppeWeaponSkills.java")
projectile = source("combat/WeaponProjectile.java")
fixture = root / "tools/refactoring/fixtures/steppe-weapon-baseline.tsv"
rows = [line.split("\t") for line in fixture.read_text(encoding="utf-8").splitlines()]
assert len(rows) == 20
assert len({r[1] for r in rows}) == 20
assert set(re.findall(r'(?m)^    ([A-Z_]+)\("([^"]+)"', spec)) == {(r[0], r[1]) for r in rows}
assert "SteppeCD_" in spec and "SteppeCD_" not in hud and "SteppeCD_" not in executor
assert "SteppeWeaponSpec.byId(" in hud and "SteppeWeaponSkills" not in hud
assert "SteppeWeaponSkills.poisonName(" not in registry
assert "SteppeActionQueue<ServerPlayer" in executor
for key in ("SteppeSplit", "SteppePoison", "SteppeProjectile", "SteppeProjectilePoison",
            "SteppeProjectileCurse", "SteppeNeedle"):
    assert f'"{key}"' in state, key
    assert all(f'"{key}"' not in body for body in (registry, executor, projectile)), key
for name in ("SteppeWeaponSpec", "SteppeWeaponState", "SteppeAbilityTuning", "SteppeActionQueue"):
    body = source(f"content/weapons/steppe/{name}.java" if name in ("SteppeWeaponSpec", "SteppeWeaponState", "SteppeAbilityTuning", "SteppeActionQueue") else f"savanna/{name}.java")
    assert not re.search(r"(?m)^import (?:net\.minecraft|net\.neoforged|org\.slavicmyths\.(?:client|registry))\.", body), name

icons = {icon for row in rows for slot in row[14].split(";") for icon in slot.split("|")[:2]}
def atlas_names(label):
    match = re.search(r"\b" + label + r"\s*=\s*java\.util\.List\.of\((.*?)\);", hud, re.S)
    assert match, label
    return set(re.findall(r'"([^"]+)"', match.group(1)))
winter = atlas_names("WINTER_ICONS")
desert = atlas_names("DESERT_ICONS")
individual = set(re.findall(r'"([^"]+)"\s*,\s*skillTexture\("\1"\)', hud))
fallback = set(re.findall(r'case "([^"]+)" -> new String\[\]', hud))
textures = assets / "textures/gui/weapon_skills"
for icon in sorted(icons):
    if icon in winter:
        path = textures / "winter_atlas.png"
    elif icon in desert:
        path = textures / "desert_atlas.png"
    elif icon in individual:
        path = textures / (icon + ".png")
    else:
        assert icon in fallback, f"No existing icon route: {icon}"
        continue
    with Image.open(path) as im:
        im.verify()
for lang in ("ru_ru", "en_us"):
    data = json.loads((assets / "lang" / (lang + ".json")).read_text(encoding="utf-8"))
    for name in ("polkan_axe_command", "skarapeya_needle_venom_thread"):
        assert data["tooltip.slavicmyths.legendary." + name], f"{lang}: {name}"
print(f"Steppe contract PASS: {len(rows)} weapon IDs, {len(icons)} existing icon routes, six legacy state keys")
