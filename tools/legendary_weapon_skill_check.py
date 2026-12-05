"""Verify the additional legendary skill manifest, localization and PNG resources.
No drawing or generation is performed here.
"""
import json
import re
from hashlib import sha256
from pathlib import Path
from PIL import Image

root = Path(__file__).resolve().parents[1]
java = root / "src/main/java/org/slavicmyths"
assets = root / "src/main/resources/assets/slavicmyths"
src = (java / "combat/abilities/LegendaryAbilityCatalog.java").read_text(encoding="utf-8")
hud = (java / "client/WeaponSkillHud.java").read_text(encoding="utf-8")
skills = re.findall(r'(?m)^\s+([A-Z_]+)\("([^"]+)","([^"]+)",WeaponActionSpec\.([A-Z_]+),(\d+),(\d+),', src)
assert skills, "No legendary skills found in the canonical catalog"
assert len({(w, a) for _, w, _, a, _, _ in skills}) == len(skills), "Duplicate action"
assert len({i for _, _, i, _, _, _ in skills}) == len(skills), "Duplicate icon/key"
assert all(a != "LEFT_CLICK" and int(cd) > 0 and int(wear) >= 0 for _, _, _, a, cd, wear in skills)
required = {("lomeya_hammer", "SHIFT_LEFT_CLICK"), ("neveya_scythe", "SHIFT_LEFT_CLICK"),
    ("nine_mor_spear", "SHIFT_LEFT_CLICK"), ("nine_mor_axe", "SHIFT_LEFT_CLICK"),
    ("poloz_whip", "SHIFT_LEFT_CLICK"), ("karachun_scythe", "RIGHT_CLICK"),
    ("pharaohka_trident", "SHIFT_LEFT_CLICK"), ("storm_anchor", "SHIFT_LEFT_CLICK"),
    ("storm_harpoon", "SHIFT_LEFT_CLICK"), ("ashen_greatsword", "RIGHT_CLICK"),
    ("ashen_greatsword", "SHIFT_LEFT_CLICK"), ("tugarin_sword", "RIGHT_CLICK"),
    ("tugarin_sword", "SHIFT_LEFT_CLICK"),
    ("navya_ostroga", "SHIFT_LEFT_CLICK"),
    ("navya_ostroga", "SHIFT_RIGHT_CLICK"),
    ("shadow_throwing_knife", "SHIFT_LEFT_CLICK"),
    ("volcanic_heart_flail", "SHIFT_LEFT_CLICK"),
    ("infernal_bow", "SHIFT_LEFT_CLICK"),
    ("empowered_infernal_bow", "SHIFT_LEFT_CLICK")}
assert required <= {(w,a) for _,w,_,a,_,_ in skills}, "Missing baseline legendary input"
icon_names = {i for _,_,i,_,_,_ in skills} | {"kalin_summoned_blades", "kalin_thrust",
    "pharaohka_trident_throw", "storm_anchor_cast", "storm_harpoon_throw",
    "polkan_axe_command", "skarapeya_needle_venom_thread",
    "skarapeya_gusli_wave", "skarapeya_gusli_melody", "skarapeya_gusli_venom_zone", "skarapeya_gusli_poison_mode"}
assert "PENDING_INDIVIDUAL_ART" not in hud, "Temporary HUD item previews must not replace individual skill artwork"
hashes = set()
for icon in sorted(icon_names):
    assert f'Map.entry("{icon}", skillTexture("{icon}"))' in hud, f"No HUD texture mapping: {icon}"
    p = assets / "textures/gui/weapon_skills" / (icon + ".png")
    with Image.open(p) as im:
        im.verify()
    with Image.open(p) as im:
        assert im.size == (32,32) and im.format == "PNG", f"Bad sprite size: {icon}"
        assert im.convert("RGBA").getchannel("A").getextrema() == (0,255), f"No usable transparency: {icon}"
    digest = sha256(p.read_bytes()).digest()
    assert digest not in hashes, f"Duplicate sprite: {icon}"
    hashes.add(digest)
for lang in ("ru_ru", "en_us"):
    data = json.loads((assets / "lang" / (lang + ".json")).read_text(encoding="utf-8"))
    for _, _, icon, _, _, _ in skills:
        assert data["tooltip.slavicmyths.legendary." + icon], f"Missing {lang} {icon}"
for p, contract in {
    "client/WeaponInputRouter.java": "LegendaryAbilityLookup.supports(",
    "combat/WeaponInputNetwork.java": "LegendaryExtraSkills.supports(",
    "combat/WeaponVanillaActionGuards.java": "LegendaryAbilityLookup.supports(",
}.items():
    assert contract in (java / p).read_text(encoding="utf-8"), f"Missing routing: {p}"
# Architectural guard for migrated consumers: only the server dispatcher calls the executor.
for p in ("client/WeaponSkillHud.java", "client/WeaponTooltips.java", "client/WeaponInputRouter.java",
          "combat/WeaponVanillaActionGuards.java"):
    body = re.sub(r"(?m)//[^\n]*", "", (java / p).read_text(encoding="utf-8"))
    assert "LegendaryExtraSkills" not in body, f"Executor dependency reintroduced: {p}"
for p in ("combat/abilities/WeaponActionSpec.java", "combat/abilities/LegendaryAbilityCatalog.java",
          "combat/abilities/LegendaryAbilityTuning.java"):
    body = (java / p).read_text(encoding="utf-8")
    assert not re.search(r"(?m)^import (?:net\.minecraft|net\.neoforged|org\.slavicmyths\.(?:client|registry))\.", body), \
        f"World/client/registry dependency in pure contract: {p}"
print(f"Verified {len(skills)} new action slots, {len(icon_names)} unique transparent PNGs and RU/EN localization")
