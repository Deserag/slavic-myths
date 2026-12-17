"""Check shared placed/GUI trophy geometry, resource references and cardinal rotations."""
import json
from pathlib import Path
from PIL import Image

ROOT = Path(__file__).resolve().parents[3]
ASSETS = ROOT / "src/main/resources/assets/slavicmyths"
GEOMETRY = ROOT / "docs/design/boss_head_display_geometry.json"
JAVA = ROOT / "src/main/java/org/slavicmyths/trophy/DisplayTrophies.java"
def load(path):
    return json.loads(path.read_text(encoding="utf-8"))
def main():
    heads = load(GEOMETRY)["heads"]
    assert len(heads) == 8
    for head in heads:
        item, dims, boxes = head["id"], head["dimensions"], head["boxes"]
        w, h, d = dims
        assert w <= 3 and h <= 2 and d <= 2
        for box in boxes:
            assert all(0 <= box[i] < box[i + 3] <= dims[i] * 16 for i in range(3)), item
        java = JAVA.read_text(encoding="utf-8")
        assert "new int[][]{" + ",".join("{" + ",".join(map(str, box[:6])) + "}" for box in boxes) + "}" in java, item
        variants = load(ASSETS / "blockstates" / (item + ".json"))["variants"]
        assert len(variants) == 72, item
        face_count = 0
        for y in range(h):
            for z in range(d):
                for x in range(w):
                    cell = x + 3*z + 9*y
                    for direction, angle in (("north",0),("east",90),("south",180),("west",270)):
                        state = variants[f"cell={cell},facing={direction}"]
                        assert state.get("y",0) == angle, (item, direction)
                        assert state["model"] == f"slavicmyths:block/boss_heads/{item}_{cell}"
                    elements = load(ASSETS / "models/block/boss_heads" / f"{item}_{cell}.json")["elements"]
                    for element in elements:
                        assert all(0 <= a < b <= 16 for a,b in zip(element["from"],element["to"])), item
                        face_count += len(element["faces"])
        icon_model = load(ASSETS / "models/item" / (item + ".json"))
        assert icon_model["parent"] == "minecraft:item/generated"
        assert icon_model["textures"]["layer0"] == "slavicmyths:item/" + item
        with Image.open(ASSETS / "textures/item" / (item + ".png")) as icon:
            assert icon.mode == "RGBA" and icon.size == (32,32), item
            alpha = icon.getchannel("A")
            x0,y0,x1,y1 = alpha.getbbox()
            assert x0 >= 1 and y0 >= 1 and x1 <= 31 and y1 <= 31, item
            assert max(x1-x0,y1-y0) >= 27, item
        gui = load(Path(__file__).parent / "geometry" / (item + ".json"))
        assert sum(len(e["faces"]) for e in gui["elements"]) == face_count, item
        assert all(0 <= a < b <= 16 for e in gui["elements"] for a,b in zip(e["from"],e["to"])), item
        assert (ASSETS / "textures/block/boss_heads/display_atlas.png").is_file()
    print("PASS: 8 trophy models, 4 rotations, shared geometry, bounds and 32px inventory sprites")
if __name__ == "__main__":
    main()
