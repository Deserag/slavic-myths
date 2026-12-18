from pathlib import Path
import json
from PIL import Image

root = Path("src/main/resources")
assets = root / "assets/slavicmyths"
data = root / "data/slavicmyths"
def read(path):
    return json.loads(path.read_text(encoding="utf-8"))
recipe = read(data / "recipe/traveler_bag.json")
assert recipe["pattern"] == ["SWS", "LWL", "LWL"]
assert recipe["key"] == {"S": {"item":"minecraft:string"}, "W": {"item":"minecraft:white_wool"}, "L": {"item":"minecraft:leather"}}
assert recipe["result"] == {"id": "slavicmyths:traveler_bag", "count": 1}
assert read(data / "recipe/traveler_bag_dye.json")["type"] == "slavicmyths:traveler_bag_dye"
assert read(data / "curios/slots/back.json")["size"] == 1
assert "back" in read(data / "curios/entities/traveler_bag.json")["slots"]
assert "slavicmyths:traveler_bag" in read(root / "data/curios/tags/item/back.json")["values"]
assert (assets / "creative_catalog.tsv").read_text(encoding="utf-8").splitlines().count("traveler_bag\ttools\tmanual") == 1
for locale in ("en_us", "ru_ru"):
    lang = read(assets / "lang" / (locale + ".json"))
    for key in ("item.slavicmyths.traveler_bag", "container.slavicmyths.traveler_bag", "tales.entry.traveler_bag.title", "tales.entry.traveler_bag.rumor"):
        assert lang[key].strip(), (locale, key)
model = read(assets / "models/item/traveler_bag.json")
assert model["textures"] == {"layer0": "slavicmyths:item/traveler_bag_cloth", "layer1": "slavicmyths:item/traveler_bag_trim"}
for name, size in (("item/traveler_bag_cloth",32), ("item/traveler_bag_trim",32), ("models/traveler_bag",64)):
    with Image.open(assets / "textures" / (name + ".png")) as image:
        assert image.size == (size,size) and image.mode == "RGBA"
        image.load()
        assert image.getchannel("A").getextrema()[1] == 255
        if name.startswith("item/"):
            assert image.getchannel("A").getextrema()[0] == 0
assert "recipe/slavicmyths:traveler_bag" in read(data / "tales/traveler_bag.json")["subjects"]
print("Traveler bag resource checks PASS")
