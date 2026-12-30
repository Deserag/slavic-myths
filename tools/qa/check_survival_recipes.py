"""Check the alternative Mor finishes, Badnyak and both fire cider routes in source or JAR."""
from collections import Counter
import json
from pathlib import Path
import sys
import zipfile

ROOT = Path(__file__).resolve().parents[2]
NS = "slavicmyths:"


def check(read):
    def recipe(name):
        return json.loads(read(f"data/slavicmyths/recipe/{name}.json"))

    catalog = {row.split("\t")[0] for row in read("assets/slavicmyths/creative_catalog.tsv").splitlines()}
    furniture = {"table", "chair", "stool", "bench", "shelf", "wardrobe", "bedside_cabinet", "weapon_rack"}
    carvings = {key for key in catalog if key.startswith(("carved_oak_log_", "carved_oak_planks_"))}
    assert len(carvings) == 32
    assert {key.replace("carved_oak_", "carved_mor_oak_") for key in carvings} == {
        key for key in catalog if key.startswith("carved_mor_oak_")}
    assert "mor_dust" in catalog

    def craft(output, *inputs):
        row = recipe("survival/" + output)
        assert output in catalog and row["type"] == "minecraft:crafting_shapeless", output
        assert Counter(x["item"] for x in row["ingredients"]) == Counter(inputs), output
        assert row["result"] == {"id": NS + output, "count": 1}, output

    for name in furniture:
        source = "pine_" + name
        assert recipe(source)["result"]["id"] == NS + source
        craft("mor_oak_" + name, NS + source, NS + "mor_dust")
    for source in carvings:
        craft(source.replace("carved_oak_", "carved_mor_oak_"), NS + source, NS + "mor_dust")
    assert "carved_oak_log_sun" in carvings
    craft("badnyak", NS + "carved_oak_log_sun", "minecraft:golden_apple",
          "minecraft:ghast_tear", "minecraft:blaze_powder")

    whole = recipe("vat/expansion_fire_cider")
    mash = recipe("vat/fire_cider_from_mash")
    for row, fruits in [(whole, {"coal_plum": 4, "heat_berries": 4}),
                        (mash, {"coal_plum_mash": 2, "heat_berry_mash": 2})]:
        assert fruits.keys() <= catalog
        parts = row.pop("ingredients")
        assert len(parts) == 4
        expected = {NS + key: count for key, count in fruits.items()}
        expected.update({"minecraft:sugar": 2, "minecraft:water_bucket": 1})
        assert {p["ingredient"]["item"]: p["count"] for p in parts} == expected
    assert whole == mash
    assert mash["result"]["components"]["minecraft:custom_data"]["BrewVariant"] == "fire_cider"
    assert mash["remainders"] == [{"id": "minecraft:bucket", "count": 1}]
    print("PASS: 8 furniture finishes, 32 carving finishes, Badnyak, two equivalent fire cider routes")


if __name__ == "__main__":
    if not __debug__:
        raise SystemExit("Run without -O to enable checks")
    if len(sys.argv) == 2:
        with zipfile.ZipFile(sys.argv[1]) as jar:
            check(lambda path: jar.read(path).decode("utf-8"))
    elif len(sys.argv) == 1:
        check(lambda path: (ROOT / "src/main/resources" / path).read_text(encoding="utf-8"))
    else:
        raise SystemExit("Usage: check_survival_recipes.py [jar]")
