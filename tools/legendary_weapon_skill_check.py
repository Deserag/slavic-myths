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
src = (java / "combat/LegendaryExtraSkills.java").read_text(encoding="utf-8")
hud = (java / "client/WeaponSkillHud.java").read_text(encoding="utf-8")
skills = re.findall(r'(?m)^\s+([A-Z_]+)\("([^"]+)","([^"]+)",Action\.([A-Z_]+),(\d+),(\d+),', src)
assert len(skills) >= 20, "Missing legendary skills"
assert len({(w, a) for _, w, _, a, _, _ in skills}) == len(skills), "Duplicate action"
assert len({i for _, _, i, _, _, _ in skills}) == len(skills), "Duplicate icon/key"
assert all(a != "LEFT_CLICK" and int(cd) > 0 and int(wear) >= 0 for _, _, _, a, cd, wear in skills)
required = {("lomeya_hammer", "SHIFT_LEFT_CLICK"), ("neveya_scythe", "SHIFT_LEFT_CLICK"),
    ("nine_mor_spear", "SHIFT_LEFT_CLICK"), ("nine_mor_axe", "SHIFT_LEFT_CLICK"),
    ("poloz_whip", "SHIFT_LEFT_CLICK"), ("karachun_scythe", "RIGHT_CLICK"),
    ("pharaohka_trident", "SHIFT_LEFT_CLICK"), ("storm_anchor", "SHIFT_LEFT_CLICK"),
    ("storm_harpoon", "SHIFT_LEFT_CLICK"), ("ashen_greatsword", "RIGHT_CLICK"),
    ("ashen_greatsword", "SHIFT_LEFT_CLICK"), ("tugarin_sword", "RIGHT_CLICK"),
    ("tugarin_sword", "SHIFT_LEFT_CLICK"), ("tugarin_sword", "SHIFT_RIGHT_CLICK"),
    ("navya_ostroga", "SHIFT_LEFT_CLICK"),
    ("navya_ostroga", "SHIFT_RIGHT_CLICK"),
    ("shadow_throwing_knife", "SHIFT_LEFT_CLICK"),
    ("volcanic_heart_flail", "SHIFT_LEFT_CLICK"),
    ("infernal_bow", "SHIFT_LEFT_CLICK"),
    ("empowered_infernal_bow", "SHIFT_LEFT_CLICK")}
assert required <= {(w,a) for _,w,_,a,_,_ in skills}
icon_names = {i for _,_,i,_,_,_ in skills} | {"kalin_summoned_blades", "kalin_thrust",
    "pharaohka_trident_throw", "storm_anchor_cast", "storm_harpoon_throw",
    "polkan_axe_command", "skarapeya_needle_venom_thread",
    "skarapeya_gusli_wave", "skarapeya_gusli_melody", "skarapeya_gusli_venom_zone", "skarapeya_gusli_poison_mode"}
# These are explicitly tracked temporary item previews, not completed individual icons.
# Never weaken the existing PNG checks for any previously integrated art.
allowed_pending = {"navya_ostroga_spectral_sweep", "navya_ostroga_grave_seal", "shadow_knife_veil", "volcanic_heart_lash", "infernal_bow_ember_shot", "empowered_infernal_bow_ash_shot"}
match = re.search(r'PENDING_INDIVIDUAL_ART\s*=\s*Set\.of\((.*?)\);', hud, re.S)
pending = set(re.findall(r'"([^"]+)"', match.group(1))) if match else set()
assert pending <= allowed_pending and pending <= icon_names, "Unexpected pending artwork"
for icon in pending:
    assert not (assets / "textures/gui/weapon_skills" / (icon + ".png")).exists(), f"Remove pending flag for {icon}"
assert "PENDING_INDIVIDUAL_ART.contains(skill.icon)" in hud, "Missing item-preview fallback"
hashes = set()
for icon in sorted(icon_names - pending):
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
for p in ("client/WeaponInputRouter.java", "combat/WeaponInputNetwork.java", "combat/WeaponVanillaActionGuards.java"):
    assert "LegendaryExtraSkills.supports(" in (java / p).read_text(encoding="utf-8"), f"Missing routing: {p}"
print(f"Verified {len(skills)} new action slots, {len(icon_names - pending)} unique transparent PNGs and RU/EN localization")
if pending:
    print("VISUAL ACCEPTANCE INCOMPLETE: individual textures still pending: " + ", ".join(sorted(pending)))
