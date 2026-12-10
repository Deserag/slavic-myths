"""Canonical furniture visuals and catalog order; no registry or gameplay changes."""
import json
from pathlib import Path
from copy import deepcopy

A = Path(__file__).resolve().parents[1] / "src/main/resources/assets/slavicmyths"
WOODS = ["pine","linden","apple","rowan","willow","darkened","mor_oak","navya","blackwood","crimson","warped","grove","deadbog_rotten","deadbog_vined"]
KINDS = ["chair","stool","bench","table","bedside_cabinet","shelf","wardrobe","weapon_rack"]
GEOMETRY = {
  "bedside_cabinet": [
    [
      [
        2,
        0,
        3
      ],
      [
        4,
        2,
        5
      ],
      "beam"
    ],
    [
      [
        12,
        0,
        3
      ],
      [
        14,
        2,
        5
      ],
      "beam"
    ],
    [
      [
        2,
        0,
        12
      ],
      [
        4,
        2,
        14
      ],
      "beam"
    ],
    [
      [
        12,
        0,
        12
      ],
      [
        14,
        2,
        14
      ],
      "beam"
    ],
    [
      [
        1,
        2,
        2
      ],
      [
        15,
        4,
        15
      ],
      "beam"
    ],
    [
      [
        1,
        4,
        2
      ],
      [
        3,
        14,
        15
      ],
      "beam"
    ],
    [
      [
        13,
        4,
        2
      ],
      [
        15,
        14,
        15
      ],
      "beam"
    ],
    [
      [
        3,
        4,
        13
      ],
      [
        13,
        14,
        15
      ],
      "wood"
    ],
    [
      [
        3,
        4,
        3
      ],
      [
        13,
        9,
        13
      ],
      "wood"
    ],
    [
      [
        3,
        9.5,
        3
      ],
      [
        13,
        14,
        13
      ],
      "wood"
    ],
    [
      [
        3,
        4,
        1.5
      ],
      [
        13,
        8.5,
        3
      ],
      "wood"
    ],
    [
      [
        3,
        9.5,
        1.5
      ],
      [
        13,
        13.5,
        3
      ],
      "wood"
    ],
    [
      [
        6,
        6,
        0.5
      ],
      [
        10,
        7,
        1.5
      ],
      "iron"
    ],
    [
      [
        6,
        11.5,
        0.5
      ],
      [
        10,
        12.5,
        1.5
      ],
      "iron"
    ],
    [
      [
        1,
        14,
        1
      ],
      [
        15,
        16,
        15
      ],
      "wood"
    ]
  ],
  "wardrobe_lower": [
    [
      [
        2,
        0,
        3
      ],
      [
        4,
        2,
        5
      ],
      "beam"
    ],
    [
      [
        12,
        0,
        3
      ],
      [
        14,
        2,
        5
      ],
      "beam"
    ],
    [
      [
        2,
        0,
        12
      ],
      [
        4,
        2,
        14
      ],
      "beam"
    ],
    [
      [
        12,
        0,
        12
      ],
      [
        14,
        2,
        14
      ],
      "beam"
    ],
    [
      [
        1,
        2,
        2
      ],
      [
        15,
        4,
        15
      ],
      "beam"
    ],
    [
      [
        1,
        4,
        2
      ],
      [
        3,
        16,
        15
      ],
      "beam"
    ],
    [
      [
        13,
        4,
        2
      ],
      [
        15,
        16,
        15
      ],
      "beam"
    ],
    [
      [
        3,
        4,
        13
      ],
      [
        13,
        16,
        15
      ],
      "wood"
    ],
    [
      [
        3,
        4,
        1.5
      ],
      [
        7.75,
        16,
        3
      ],
      "wood"
    ],
    [
      [
        8.25,
        4,
        1.5
      ],
      [
        13,
        16,
        3
      ],
      "wood"
    ],
    [
      [
        6.25,
        11,
        0.5
      ],
      [
        7.25,
        14,
        1.5
      ],
      "iron"
    ],
    [
      [
        8.75,
        11,
        0.5
      ],
      [
        9.75,
        14,
        1.5
      ],
      "iron"
    ]
  ],
  "wardrobe_upper": [
    [
      [
        1,
        0,
        2
      ],
      [
        3,
        14,
        15
      ],
      "beam"
    ],
    [
      [
        13,
        0,
        2
      ],
      [
        15,
        14,
        15
      ],
      "beam"
    ],
    [
      [
        3,
        0,
        13
      ],
      [
        13,
        14,
        15
      ],
      "wood"
    ],
    [
      [
        3,
        0,
        1.5
      ],
      [
        7.75,
        13.5,
        3
      ],
      "wood"
    ],
    [
      [
        8.25,
        0,
        1.5
      ],
      [
        13,
        13.5,
        3
      ],
      "wood"
    ],
    [
      [
        1,
        14,
        1
      ],
      [
        15,
        16,
        15
      ],
      "wood"
    ]
  ]
}
BIG_DISPLAY = {
  "gui": {
    "rotation": [
      30,
      225,
      0
    ],
    "translation": [
      0,
      -2.4,
      0
    ],
    "scale": [
      0.34,
      0.34,
      0.34
    ]
  },
  "ground": {
    "rotation": [
      0,
      0,
      0
    ],
    "translation": [
      0,
      2,
      0
    ],
    "scale": [
      0.25,
      0.25,
      0.25
    ]
  },
  "fixed": {
    "rotation": [
      0,
      180,
      0
    ],
    "translation": [
      0,
      -3,
      0
    ],
    "scale": [
      0.4,
      0.4,
      0.4
    ]
  },
  "thirdperson_righthand": {
    "rotation": [
      75,
      45,
      0
    ],
    "translation": [
      0,
      1.5,
      0
    ],
    "scale": [
      0.25,
      0.25,
      0.25
    ]
  },
  "firstperson_righthand": {
    "rotation": [
      0,
      45,
      0
    ],
    "translation": [
      0,
      0,
      0
    ],
    "scale": [
      0.3,
      0.3,
      0.3
    ]
  }
}

def read(root, rel):
    return json.loads((root / rel).read_text(encoding="utf-8"))

def write(root, rel, model):
    path = root / rel
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(model, indent=2) + "\n", encoding="utf-8")

def element(spec):
    a, b, texture = spec
    x, y, z = a
    X, Y, Z = b
    uv = {"down": [x,16-Z,X,16-z], "up": [x,z,X,Z],
          "north": [16-X,16-Y,16-x,16-y], "south": [x,16-Y,X,16-y],
          "west": [z,16-Y,Z,16-y], "east": [16-Z,16-Y,16-z,16-y]}
    return {"from": a, "to": b, "faces": {f: {"texture": "#"+texture, "uv": u} for f,u in uv.items()}}


def table_specs(connection):
    c = connection
    result = []
    def box(a, b, t="beam"):
        result.append([a,b,t])
    box([0,14,0],[16,16,16],"wood")
    box([0 if c=="west" else 1,13,0 if c=="north" else 1],[16 if c=="east" else 15,14,16 if c=="south" else 15],"wood")
    for x in (1,12):
        for z in (1,12):
            if (c=="west" and x==1 or c=="east" and x==12 or c=="north" and z==1 or c=="south" and z==12):
                continue
            box([x,0,z],[x+3,2,z+3])
            box([x+.5,2,z+.5],[x+2.5,10,z+2.5])
            box([x,10,z],[x+3,13,z+3])
    if c!="north": box([0 if c=="west" else 4,11,1],[16 if c=="east" else 12,13,3])
    if c!="south": box([0 if c=="west" else 4,11,13],[16 if c=="east" else 12,13,15])
    if c!="west": box([1,11,0 if c=="north" else 4],[3,13,16 if c=="south" else 12])
    if c!="east": box([13,11,0 if c=="north" else 4],[15,13,16 if c=="south" else 12])
    return result

def apply_tables(root):
    for connection in ("none","north","south","east","west"):
        kind = "table" if connection == "none" else "table_pair_" + connection
        for wood in ("pine","linden"):
            rel = f"models/block/{wood}_{kind}.json"
            textures = {"wood":f"slavicmyths:block/{wood}_planks","beam":f"slavicmyths:block/{wood}_stripped_log","particle":f"slavicmyths:block/{wood}_planks"}
            model = {"textures":textures,"elements":[element(spec) for spec in table_specs(connection)]} if wood=="pine" else {"parent":f"slavicmyths:block/pine_{kind}","textures":textures}
            write(root,rel,model)

def apply(root=A):
    apply_tables(root)
    geometry = {k: [element(spec) for spec in specs] for k, specs in GEOMETRY.items()}
    for wood in ("pine", "linden"):
        for kind, elements in geometry.items():
            rel = f"models/block/{wood}_{kind}.json"
            model = read(root, rel)
            model["elements"] = elements
            write(root, rel, model)
    upper = deepcopy(geometry["wardrobe_upper"])
    for e in upper:
        e["from"][1] += 16
        e["to"][1] += 16
    full = geometry["wardrobe_lower"] + upper
    for wood in WOODS:
        rel = f"models/block/{wood}_wardrobe_lower.json"
        if not (root / rel).exists():
            continue
        tex = read(root, rel)["textures"]
        materials = {k: tex[k] for k in ("wood", "beam", "particle")}
        model = ({"gui_light": "side", "textures": dict(materials, iron="slavicmyths:block/furniture_metal"), "elements": full, "display": BIG_DISPLAY}
                 if wood == "pine" else {"parent": "slavicmyths:item/pine_wardrobe", "textures": materials})
        write(root, f"models/item/{wood}_wardrobe.json", model)
        for kind in (k for k in KINDS if k != "wardrobe"):
            gui = {"chair":{"rotation":[30,225,0],"translation":[0,-0.3235,0],"scale":[0.61,0.61,0.61]},"stool":{"rotation":[30,225,0],"translation":[0,1.344,0],"scale":[0.65,0.65,0.65]},"bench":{"rotation":[30,225,0],"translation":[0,1.282,0],"scale":[0.62,0.62,0.62]},"table":{"rotation":[30,225,0],"translation":[0,-0.1909,0],"scale":[0.54,0.54,0.54]},"bedside_cabinet":{"rotation":[30,225,0],"translation":[0,-0.3076,0],"scale":[0.58,0.58,0.58]},"shelf":{"rotation":[30,225,0],"translation":[2.4042,-0.3309,0],"scale":[0.68,0.68,0.68]},"weapon_rack":{"rotation":[30,225,0],"translation":[-0.198,0.693,0],"scale":[0.56,0.56,0.56]}}[kind]
            write(root, f"models/item/{wood}_{kind}.json", {"parent": f"slavicmyths:block/{wood}_{kind}", "gui_light": "side", "display": {"gui": gui}})
    for stone in ("stone_brick","polished_deepslate","sandstone"):
        for kind in ("chair","stool","bench","table","shelf"):
            if (root / f"models/block/{stone}_{kind}.json").exists():
                gui = {"chair":{"rotation":[30,225,0],"translation":[0,-0.3235,0],"scale":[0.61,0.61,0.61]},"stool":{"rotation":[30,225,0],"translation":[0,1.344,0],"scale":[0.65,0.65,0.65]},"bench":{"rotation":[30,225,0],"translation":[0,1.282,0],"scale":[0.62,0.62,0.62]},"table":{"rotation":[30,225,0],"translation":[0,-0.1909,0],"scale":[0.54,0.54,0.54]},"bedside_cabinet":{"rotation":[30,225,0],"translation":[0,-0.3076,0],"scale":[0.58,0.58,0.58]},"shelf":{"rotation":[30,225,0],"translation":[2.4042,-0.3309,0],"scale":[0.68,0.68,0.68]},"weapon_rack":{"rotation":[30,225,0],"translation":[-0.198,0.693,0],"scale":[0.56,0.56,0.56]}}[kind]
                write(root, f"models/item/{stone}_{kind}.json", {"parent": f"slavicmyths:block/{stone}_{kind}", "gui_light":"side", "display":{"gui":gui}})
    # Smooth sandstone is a block ID, not a sprite. Vanilla uses sandstone_top.
    for kind in ("chair","stool","bench","table","shelf","table_pair_north","table_pair_south","table_pair_east","table_pair_west"):
        rel = f"models/block/sandstone_{kind}.json"
        if (root / rel).exists():
            model = read(root, rel)
            model["textures"].update(wood="minecraft:block/sandstone_top", particle="minecraft:block/sandstone_top")
            write(root, rel, model)
    path = root / "creative_catalog.tsv"
    if path.exists():
        lines = path.read_text(encoding="utf-8").splitlines()
        rows = {line.split("\t")[0]: line for line in lines if line.split("\t")[1:2] == ["furniture"]}
        order = []
        for kind in KINDS:
            order.extend(f"{wood}_{kind}" for wood in WOODS)
            if kind in ("chair","stool","bench","table","shelf"):
                order.extend(f"{stone}_{kind}" for stone in ("stone_brick","polished_deepslate","sandstone"))
            if kind == "chair":
                order.append("posad_throne")
        grouped = []
        for key in order:
            if key not in rows:
                continue
            row = rows.pop(key)
            kind = "chair" if key == "posad_throne" else next(k for k in KINDS if key.endswith("_" + k))
            grouped.append(f"{key}\tfurniture\tfurniture_{kind}")
        ordered = iter(grouped + list(rows.values()))
        path.write_text("\n".join(next(ordered) if line.split("\t")[1:2] == ["furniture"] else line for line in lines) + "\n", encoding="utf-8")

if __name__ == "__main__":
    apply()
