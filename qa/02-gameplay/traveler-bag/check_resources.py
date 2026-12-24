from pathlib import Path
import json
from PIL import Image

root = Path("src/main/resources")
assets = root / "assets/slavicmyths"
data = root / "data/slavicmyths"
def read(path):
    return json.loads(path.read_text(encoding="utf-8"))
recipe = read(data / "recipe/kotomka.json")
assert recipe["pattern"] == ["SWS", "LWL", "LWL"]
assert recipe["key"] == {"S": {"item":"minecraft:string"}, "W": {"item":"minecraft:white_wool"}, "L": {"item":"minecraft:leather"}}
assert recipe["result"] == {"id": "slavicmyths:kotomka", "count": 1}
assert read(data / "recipe/kotomka_dye.json")["type"] == "slavicmyths:kotomka_dye"
assert read(data / "curios/slots/back.json")["size"] == 1
assert "back" in read(data / "curios/entities/kotomka.json")["slots"]
assert "slavicmyths:kotomka" in read(root / "data/curios/tags/item/back.json")["values"]
assert (assets / "creative_catalog.tsv").read_text(encoding="utf-8").splitlines().count("kotomka\tslavicmyths\tnavigation") == 1
assert not any(line.startswith("traveler_bag\t") for line in (assets / "creative_catalog.tsv").read_text(encoding="utf-8").splitlines())
for locale in ("en_us", "ru_ru"):
    lang = read(assets / "lang" / (locale + ".json"))
    for key in ("item.slavicmyths.kotomka", "container.slavicmyths.kotomka", "tales.entry.kotomka.title", "tales.entry.kotomka.rumor"):
        assert lang[key].strip(), (locale, key)
model = read(assets / "models/item/kotomka.json")
assert model["textures"] == {"layer0": "slavicmyths:item/kotomka", "layer1": "slavicmyths:item/kotomka_ties"}
for name, size in (("item/kotomka",None), ("item/kotomka_ties",None), ("models/kotomka",64)):
    with Image.open(assets / "textures" / (name + ".png")) as image:
        assert image.width == image.height and (size is None or image.size == (size,size)) and image.mode == "RGBA"
        image.load()
        assert image.getchannel("A").getextrema()[1] == 255
        if name.startswith("item/"):
            assert image.getchannel("A").getextrema()[0] == 0
assert "recipe/slavicmyths:kotomka" in read(data / "tales/kotomka.json")["subjects"]
print("Traveler bag resource checks PASS")
