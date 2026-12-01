"""Validate packaged Badlands reward models, recipes and every individual skill sprite."""
import io
import json
from pathlib import Path
from zipfile import ZipFile
from PIL import Image

weapons = {
    **{f"badlands_{k}": 1 for k in ("sword", "axe", "spear", "berdysh", "mace", "scythe", "bow", "crossbow")},
    "badlands_wind_horn": 2, "badlands_gold_tongs": 2,
    **{f"badlands_{k}": 4 for k in ("clay_heart", "great_bow", "aspid_furnace", "malachite_gauntlets", "copper_crown")},
}
materials = ("malachite_bronze_ingot", "jasper_steel_ingot", "agate_gold_ingot",
             "griffon_trophy_feather", "gold_lizard_scale", "living_clay_core",
             "basilisk_eye", "aspid_heart", "malachite_seal", "basilisk_spear_arrow")
assert len(weapons) == 15 and sum(weapons.values()) == 32
jars = [p for p in Path("build/libs").glob("slavicmyths-*.jar")
        if not p.name.endswith(("-sources.jar", "-javadoc.jar"))]
assert jars, "No production JAR"

for jar in jars:
    with ZipFile(jar) as z:
        def read(path):
            return json.loads(z.read(path))

        def local(loc, prefix="", suffix=""):
            if not isinstance(loc, str) or not loc.startswith("slavicmyths:"):
                return None
            path = "assets/slavicmyths/" + prefix + loc.split(":", 1)[1] + suffix
            z.getinfo(path)
            return path

        seen = set()

        def walk_model(loc):
            path = local(loc, "models/", ".json")
            if path is None or path in seen:
                return
            seen.add(path)
            walk(read(path))

        def walk(node):
            if isinstance(node, dict):
                walk_model(node.get("parent"))
                for tex in node.get("textures", {}).values():
                    texture = local(tex, "textures/", ".png")
                    if texture:
                        with Image.open(io.BytesIO(z.read(texture))) as im:
                            im.load()
                if node.get("loader") == "neoforge:obj":
                    obj = local(node["model"])
                    assert obj and obj.endswith(".obj"), node
                    mesh = z.read(obj).decode("utf-8")
                    assert any(line.startswith("v ") for line in mesh.splitlines()), obj
                    assert any(line.startswith("f ") for line in mesh.splitlines()), obj
                    local(node.get("mtl_override"))
                for override in node.get("overrides", []):
                    walk_model(override.get("model"))
                for value in node.values():
                    if isinstance(value, (dict, list)):
                        walk(value)
            elif isinstance(node, list):
                for value in node:
                    walk(value)

        for item in (*weapons, *materials):
            walk_model("slavicmyths:item/" + item)
        for item in (*weapons, *materials[:3], "basilisk_spear_arrow"):
            recipe = read("data/slavicmyths/recipe/" + item + ".json")
            assert recipe["result"]["id"] == "slavicmyths:" + item, item
        # All four draw stages share the same explicit orientation; +X must map to -Z.
        for bow in ("badlands_bow", "badlands_great_bow"):
            for stage in ("", "_pull_0", "_pull_1", "_pull_2"):
                model = read("assets/slavicmyths/models/item/" + bow + stage + ".json")
                display = model.get("base", model)["display"]
                for view in ("firstperson", "thirdperson"):
                    assert display[view + "_righthand"]["rotation"] == [0, 90, 0], bow + stage
                    assert display[view + "_lefthand"]["rotation"] == [0, -90, 0], bow + stage
        for locale in ("ru_ru", "en_us"):
            translations = read("assets/slavicmyths_badlands_rewards/lang/" + locale + ".json")
            for item, count in weapons.items():
                for i in range(count):
                    assert f"tooltip.slavicmyths.badlands.{item}.{i}" in translations, (locale, item, i)
        # Reused instrument events must resolve to real packaged Ogg streams.
        sounds = read("assets/slavicmyths/sounds.json")
        for event in ("nightingale_horn", "mor_horn_call"):
            assert sounds[event]["sounds"], event
            for entry in sounds[event]["sounds"]:
                name = entry if isinstance(entry, str) else entry["name"]
                path = local(name, "sounds/", ".ogg")
                assert path and z.read(path).startswith(b"OggS"), (event, name)
        fingerprints = set()
        for item, count in weapons.items():
            for i in range(count):
                path = f"assets/slavicmyths/textures/gui/weapon_skills/{item}_{i}.png"
                with Image.open(io.BytesIO(z.read(path))) as im:
                    pixels = im.convert("RGBA")
                    assert pixels.size == (32, 32), path
                    assert len(set(pixels.getdata())) > 3, path
                    fingerprints.add(pixels.tobytes())
        # Similar symbols across weapons are allowed; require a meaningful set of distinct glyphs.
        assert len(fingerprints) >= 24, "Skill sprites appear to be repeated placeholders"
        print(f"{jar}: 15 weapons, 10 materials/ammunition, {len(seen)} referenced models, 32 skill icons verified")
