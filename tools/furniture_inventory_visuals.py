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

def apply(root=A):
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
            scale = {"chair": .61, "stool": .65, "bench": .62, "table": .54, "bedside_cabinet": .58, "shelf": .68, "weapon_rack": .56}[kind]
            y = {"stool": 2, "bench": 2, "shelf": 1}.get(kind, 0)
            gui = {"rotation": [30,225,0], "translation": [0,y,0], "scale": [scale]*3}
            write(root, f"models/item/{wood}_{kind}.json", {"parent": f"slavicmyths:block/{wood}_{kind}", "gui_light": "side", "display": {"gui": gui}})
    path = root / "creative_catalog.tsv"
    if path.exists():
        lines = path.read_text(encoding="utf-8").splitlines()
        rows = {line.split("\t")[0]: line for line in lines if line.split("\t")[1:2] == ["furniture"]}
        order = [f"{wood}_{kind}" for kind in KINDS for wood in WOODS]
        order.insert(len(WOODS), "posad_throne")
        order += [f"{stone}_{kind}" for kind in ("chair","stool","bench","table","shelf") for stone in ("stone_brick","polished_deepslate","sandstone")]
        ordered = iter([rows.pop(key) for key in order if key in rows] + list(rows.values()))
        path.write_text("\n".join(next(ordered) if line.split("\t")[1:2] == ["furniture"] else line for line in lines) + "\n", encoding="utf-8")

if __name__ == "__main__":
    apply()
