"""Check every declared weapon model and every emitted HUD icon against processed/JAR resources.
Run exportWeaponPresentationOffline and build first. No game or renderer is started.
"""
from pathlib import Path
import argparse
import hashlib
import io
import json
import re
import zipfile
from PIL import Image

ROOT = Path(__file__).resolve().parents[1]
PREFIX = "assets/slavicmyths/"
MONOCHROME_ICON_HASHES = {
    # This atlas tile is a transparent silhouette with a single foreground color.
    "end_primordial_bone_skill_3": "cd91c17a52878aaab4f76b7d127f6b384d1c9cd0c18b707975289f26207ca785",
}


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--jar", type=Path)
    parser.add_argument("--built-jar", action="store_true")
    args = parser.parse_args()
    if args.built_jar:
        props=(ROOT/"gradle.properties").read_text(encoding="utf-8")
        version=re.search(r"(?m)^mod_version\s*=\s*(.+)$",props)
        if not version: raise AssertionError("Missing mod_version")
        args.jar=ROOT/"build/libs"/("slavicmyths-"+version[1].strip()+".jar")
    archive = zipfile.ZipFile(args.jar) if args.jar else None
    def read(path):
        if archive:
            try: return archive.read(path)
            except KeyError: raise AssertionError("Missing packaged resource: " + path)
        target = ROOT / "build/resources/main" / path
        if not target.is_file(): raise AssertionError("Missing processed resource: " + path)
        return target.read_bytes()
    rows = json.loads((ROOT / "build/reports/refactoring/weapon-presentation.json").read_text(encoding="utf-8"))
    declared = [row["id"] for row in rows]
    if len(set(declared)) != len(declared):
        raise AssertionError("Duplicate exported weapon ID")
    tab = []
    for line in (ROOT / "src/main/resources/assets/slavicmyths/creative_catalog.tsv").read_text(encoding="utf-8").splitlines():
        if line.strip() and not line.startswith("#"):
            fields = line.split("\t")
            if len(fields) == 3 and fields[1] == "weapons":
                tab.append(fields[0])
    if len(set(tab)) != len(tab):
        raise AssertionError("Duplicate creative weapons-tab ID")
    if not tab or not set(tab) <= set(declared):
        raise AssertionError("Missing creative weapons in presentation export: " + str(sorted(set(tab) - set(declared))))
    hud = (ROOT / "src/main/java/org/slavicmyths/client/WeaponSkillHud.java").read_text(encoding="utf-8")
    individual = dict(re.findall(r'"([^"\n]+)"\s*,\s*skillTexture\("([^"\n]+)"\)', hud))
    shared_match = re.search(r'BADLANDS_SHARED_ICONS\s*=\s*Map.of\((.*?)\);', hud, re.S)
    shared = dict(re.findall(r'"([^"]+)"\s*,\s*"([^"]+)"', shared_match[1])) if shared_match else {}
    atlas = {}
    for name, file in [("WINTER_ICONS", "winter_atlas"), ("DESERT_ICONS", "desert_atlas"), ("END_ICONS", "end_relic_atlas"), ("SEA_RELIC_ICONS", "sea_relic_atlas"), ("ACADEMY_ICONS", "academy_atlas")]:
        match = re.search(name + r"\s*=\s*java.util.List.of\((.*?)\);", hud, re.S)
        if not match: raise AssertionError("Atlas route not found: " + name)
        for index, icon in enumerate(re.findall(r'"([^"]+)"', match[1])):
            atlas[("academy/" if name == "ACADEMY_ICONS" else "") + icon] = (file, index)
    checked_models, checked_textures, checked_icons = set(), set(), set()
    def png(path):
        raw = read(path)
        with Image.open(io.BytesIO(raw)) as im:
            im.load()
            if im.format != "PNG": raise AssertionError("Not PNG: " + path)
            return im.convert("RGBA")
    def model(location):
        if ":" not in location: return
        namespace, path = location.split(":", 1)
        if namespace != "slavicmyths" or path in checked_models: return
        checked_models.add(path)
        data = json.loads(read(PREFIX + "models/" + path + ".json"))
        if "parent" in data: model(data["parent"])
        for override in data.get("overrides", []): model(override["model"])
        for texture in data.get("textures", {}).values():
            if not texture.startswith("slavicmyths:"): continue
            resource = PREFIX + "textures/" + texture.split(":", 1)[1] + ".png"
            if resource not in checked_textures:
                png(resource); checked_textures.add(resource)
    for row in rows:
        model("slavicmyths:item/" + row["id"])
        for slot in row["slots"]:
            icon, label = slot.split("|", 1)
            if icon == "native_bow_draw": continue
            route = icon
            icon = shared.get(icon, icon)
            if icon in atlas and icon not in individual:
                file, index = atlas[icon]
                im = png(PREFIX + "textures/gui/weapon_skills/" + file + ".png")
                size = {"academy_atlas": (256,224), "sea_relic_atlas": (256,128), "end_relic_atlas": (128,128)}.get(file,(128,64))
                if im.size != size: raise AssertionError("Atlas dimensions: " + file)
                side = size[0] // 8
                x,y = index % 8 * side, index // 8 * side
                tile = im.crop((x,y,x+side,y+side))
            elif icon in individual or icon.startswith("badlands_"):
                tile = png(PREFIX + "textures/gui/weapon_skills/" + individual.get(icon, icon) + ".png")
                if tile.size != (32,32): raise AssertionError("Skill dimensions: " + icon)
            else: raise AssertionError("Generic/unbound HUD icon: " + row["id"] + ":" + icon)
            if not tile.getchannel("A").getbbox(): raise AssertionError("Empty icon: " + icon)
            if len(set(tile.getdata())) < 3:
                if hashlib.sha256(tile.tobytes()).hexdigest() != MONOCHROME_ICON_HASHES.get(icon):
                    raise AssertionError("Placeholder icon: " + icon)
            checked_icons.add(route)
    # Reviewed artwork is checked in as PNG and must remain distinct and legible.
    from weapon_skill_art import NAMES, APPROVED_LOW_PALETTE, approved_low_palette
    if not set(APPROVED_LOW_PALETTE) <= set(NAMES):
        raise AssertionError("Approved palette exceptions must be in reviewed manifest")
    hashes={}
    quality_issues=[]
    accepted_palette=[]
    for name in NAMES:
        raw = read(PREFIX + "textures/gui/weapon_skills/" + name + ".png")
        digest=hashlib.sha256(raw).hexdigest()
        im=png(PREFIX + "textures/gui/weapon_skills/" + name + ".png")
        alpha=im.getchannel("A")
        extrema=alpha.getextrema()
        occupied=sum(value > 0 for value in alpha.getdata())
        colors=len(set(im.getdata()))
        issues=[]
        if digest in hashes: issues.append("Duplicate new sprite: " + hashes[digest])
        else: hashes[digest]=name
        if extrema!=(0,255): issues.append("Transparency")
        if occupied < 150: issues.append("Sparse skill silhouette")
        if im.size != (32,32): issues.append("Skill dimensions")
        if colors < 16:
            if approved_low_palette(name, digest, colors):
                accepted_palette.append({"id":name,"sha256":digest,"rgba_values":colors,
                                         "approval":"df8d4e8deeb7acc5a73a76f18fba5f7935148181"})
            else: issues.append("Flat skill palette")
        if issues:
            quality_issues.append({"id":name,"sha256":digest,"rgba_values":colors,
                                   "occupied_pixels":occupied,"alpha_extrema":extrema,
                                   "issues":issues})
    result={"status":"FAIL" if quality_issues else "PASS",
            "weapons":len(rows),"creative_weapons":len(tab),"typed":sum(row["typed"] for row in rows),
            "models":len(checked_models),"item_textures":len(checked_textures),"hud_icons":len(checked_icons),
            "reviewed_manifest_sprites":len(NAMES),"quality_issues":quality_issues,
            "approved_low_palette":accepted_palette,
            "artifact":str(args.jar) if args.jar else "processed resources", "game_starts":0}
    target=ROOT/"build/reports/refactoring/weapon-presentation-result.json"
    target.write_text(json.dumps(result,indent=2)+"\n",encoding="utf-8")
    print("Weapon presentation " + result["status"] + ": " + json.dumps(result))
    if archive: archive.close()
    if quality_issues:
        raise AssertionError("Reviewed sprite quality violations: " + ", ".join(row["id"] for row in quality_issues))


if __name__ == "__main__": main()
