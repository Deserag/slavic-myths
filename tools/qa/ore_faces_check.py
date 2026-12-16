"""Verify the ore atlas model contract and all six connected mineral faces."""
from pathlib import Path
import json
from PIL import Image

ROOT = Path(__file__).resolve().parents[2] / "src/main/resources/assets/slavicmyths"
IDS = ["bog_iron_ore","silver_ore","perunite_ore","malachite_ore","jasper_ore","agate_ore","livingstone_ore","alatyrite_ore","runnik_ore","infernal_ore","sulfur_deposit","sulfur_ore","deepslate_sulfur_ore","fire_coal_ore"]
FACES = ("north", "south", "west", "east", "up", "down")
PALETTES = [
    "49382d 77513a a16d40 c18b53 e1ad75",
    "414b50 7f8e93 b7c8cb e0e9e9 f7f8f0",
    "253c58 315d91 378cc8 71c7ed c4f1ff",
    "163d30 235d45 338d63 6bc699 a5e5bb",
    "562725 86382d b74c36 d97652 ef9d71",
    "46374e 755581 9e79b1 cdb1d9 eee1ed",
    "50441d 7e7c24 b2b83c d9d860 f3ed98",
    "64533d a28a62 d6bd8b f0e2b7 fff2d5",
    "442653 6f3a90 9b56c0 c38be4 eed0ff",
    "52211b 952f1b d34e1c ff8a28 ffca66",
    "66501b 978024 c4a62f e8d052 fff18c",
    "665319 9c8120 d0b735 ebd451 fff1a0",
    "5d4a19 91751e c7a82b ecd047 fff08a",
    "292326 3d2927 6e3428 bc4b20 fca43a",
]

def read(path):
    return json.loads((ROOT / path).read_text(encoding="utf-8"))

def point(face, x, y):
    n = 31
    return ((n-x,n-y,0),(x,n-y,n),(0,n-y,x),(n,n-y,n-x),(x,n,y),(x,0,n-y))[face]

atlases = [Image.open(ROOT / f"textures/block/ore_faces_{i}.png").convert("RGB") for i in (1, 2)]
assert all(im.size == (256,256) for im in atlases)
for i, ore in enumerate(IDS):
    model = read(f"models/block/{ore}.json")
    assert model["textures"]["ore"] == f"slavicmyths:block/ore_faces_{i//7+1}"
    assert model["textures"]["particle"] == f"slavicmyths:block/{ore}"
    assert len(model["elements"]) == 1
    element = model["elements"][0]
    assert element["from"] == [0,0,0] and element["to"] == [16,16,16]
    assert set(element["faces"]) == set(FACES)
    assert read(f"models/item/{ore}.json")["parent"] == f"slavicmyths:block/{ore}"
    state = read(f"blockstates/{ore}.json")
    assert state["variants"][""]["model"] == f"slavicmyths:block/{ore}"
    faces = []
    edges = {}
    palette = {tuple(bytes.fromhex(c)) for c in PALETTES[i].split()}
    for f, name in enumerate(FACES):
        tile = i%7*6+f
        x, y = tile%8*2, tile//8*2
        face = element["faces"][name]
        assert face == {"texture":"#ore","uv":[x,y,x+2,y+2],"cullface":name}
        im = atlases[i//7].crop((x*16,y*16,(x+2)*16,(y+2)*16))
        faces.append(im)
        for py in range(32):
            for px in range(32):
                if px not in (0,31) and py not in (0,31):
                    continue
                q = point(f,px,py)
                color = im.getpixel((px,py))
                mark = color if color in palette else None
                if q in edges:
                    assert edges[q] == mark, (ore,name,q)
                edges[q] = mark
    assert len({im.tobytes() for im in faces}) == 6, ore
    particle = Image.open(ROOT / f"textures/block/{ore}.png").convert("RGB")
    assert particle.size == (32,32) and particle.tobytes() == faces[0].tobytes(), ore
print("PASS: 14 ores, 84 unique per-block faces, matched mineral edges, full cubes and particle textures")
