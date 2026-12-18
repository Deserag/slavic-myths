#!/usr/bin/env python3
"""Check bounded map census receipts. Missing rare content is explicitly inconclusive."""
import argparse
import json
from itertools import combinations
from pathlib import Path
from math import hypot

SIZES = (1000, 3000, 5000, 10000, 20000, 50000)
HEIGHTS = ("32", "64", "96")
EXPECTED = {
    "overworld": {"dead_bog"},
    "the_nether": {"navya_grove", "black_cinder", "lost_halls", "burning_islands"},
    "the_end": {"silent_islands", "obsidian_ridges", "forgotten_lands", "star_wasteland",
                "celestial_grove", "celestial_lakes", "crimson_archipelago", "deep_islands"},
}

def require(condition, message):
    if not condition:
        raise ValueError(message)

def validate(data, dimension, seed):
    require(data["schema"] == 1 and data["complete"] is True and not data.get("error")
            and data["dimension"] == "minecraft:" + dimension and data["seed"] == seed,
            "Incomplete or wrong native receipt")
    expected = {"slavicmyths:" + name for name in EXPECTED[dimension]}
    possible = set(data["possible_biomes"])
    require({b for b in possible if b.startswith("slavicmyths:")} == expected,
            "Wrong dimension biome membership")
    windows = data["windows"]
    require(tuple(w["side_blocks"] for w in windows) == SIZES, "Missing map sizes")
    observed, probe_sets, known_sets = set(), set(), None
    samples = []
    members = {}
    for window in windows:
        hist = window["biomes_at_y"]
        require(set(hist) == set(HEIGHTS), "Wrong biome heights")
        for counts in hist.values():
            require(set(counts) <= possible and all(type(v) is int and v > 0 for v in counts.values())
                    and sum(counts.values()) == 32**2, "Incomplete biome samples")
            observed.update(counts)
        rows = window["structure_sets"]
        ids = {row["id"] for row in rows}
        require(len(ids) == len(rows) and ids, "No or duplicate compatible structure sets")
        require(known_sets is None or known_sets == ids, "Structure sets changed by map size")
        known_sets = ids
        for row in rows:
            spacing = row["spacing_chunks"]
            require(type(spacing) is int and spacing > 0, "Invalid spacing")
            half = window["side_blocks"] // 2
            width = (half - 1) // 16 // spacing - (-half // 16 // spacing) + 1
            require(row["grid_cells"] == width**2 and row["sampled_cells"] == min(width, 32)**2,
                    "Unexpected stratified placement coverage")
            values = [row[k] for k in ("center_biome_matches", "eligible", "inside", "sampled_cells")]
            require(all(type(v) is int and v >= 0 for v in values) and values == sorted(values),
                    "Invalid candidate statistics")
            require(row["members"] and len(set(row["members"])) == len(row["members"]), "Missing members")
            member_set = set(row["members"])
            require(row["id"] not in members or members[row["id"]] == member_set, "Changed members")
            members[row["id"]] = member_set
            if row["center_biome_matches"]:
                probe_sets.add(row["id"])
        samples.append({"side_blocks": window["side_blocks"], "biomes_at_y": hist,
                        "structure_sets": rows})
    native = data["native_rows"]
    require(len(native) == data["native_probe_count"] == len(probe_sets)
            and {r["set"] for r in native} == probe_sets, "Missing or duplicate native probes")
    starts = {}
    observed_types = set()
    for row in native:
        owner = tuple(row["owner"])
        require(len(owner) == 2 and all(type(x) is int and -25000 <= x*16+8 < 25000 for x in owner),
                "Owner outside largest map")
        require(row["wait_ms"] >= 0, "Invalid native wait")
        seen = set()
        for start in row["native_starts"]:
            id_, box = start["id"], start["bounds"]
            require(id_ in members[row["set"]] and id_ not in seen and start["pieces"] > 0
                    and len(box) == 6 and all(type(x) is int for x in box)
                    and all(box[i] <= box[i+3] for i in range(3)), "Invalid native start")
            seen.add(id_)
            observed_types.add(id_)
            key = (id_, owner)
            require(key not in starts or starts[key] == box, "Conflicting native bounds")
            starts[key] = box
    overlaps, distances = [], []
    for (a, ab), (b, bb) in combinations(starts.items(), 2):
        distances.append(hypot((a[1][0]-b[1][0])*16, (a[1][1]-b[1][1])*16))
        if all(ab[i] <= bb[i+3] and bb[i] <= ab[i+3] for i in range(3)):
            overlaps.append([a, b])
    return {"dimension":dimension, "seed":seed, "windows":samples,
            "biomes":{b: "OBSERVED" if b in observed else "INCONCLUSIVE" for b in sorted(expected)},
            "structures":{s: "OBSERVED" if s in observed_types else "INCONCLUSIVE"
                          for s in sorted(set().union(*members.values()))},
            "native_probe_count":len(native), "actual_starts":len(starts),
            "minimum_sampled_owner_distance_blocks":min(distances, default=None),
            "observed_bbox_intersections":overlaps, "elapsed_ms":data["elapsed_ms"],
            "scope":"Noise-biome samples and primary random-spread candidates, one native witness per matched set. Not full chunk generation, global rarity, boss spawn, full footprint or overlap acceptance."}

def self_test():
    data = {"schema":1,"complete":True,"seed":0,"dimension":"minecraft:overworld",
            "possible_biomes":["slavicmyths:dead_bog","minecraft:plains"], "windows":[],
            "native_probe_count":0,"native_rows":[],"elapsed_ms":1}
    for size in SIZES:
        half = size//2
        width = (half-1)//16//10 - (-half//16//10) + 1
        data["windows"].append({"side_blocks":size,
            "biomes_at_y":{y:{"minecraft:plains":1024} for y in HEIGHTS},
            "structure_sets":[{"id":"slavicmyths:test","spacing_chunks":10,
                "grid_cells":width**2,"sampled_cells":min(width,32)**2,"inside":0,"eligible":0,
                "center_biome_matches":0,"members":["slavicmyths:test"]}]})
    assert validate(data,"overworld",0)["biomes"]["slavicmyths:dead_bog"] == "INCONCLUSIVE"
    data["windows"][0]["biomes_at_y"]["32"]["minecraft:plains"] -= 1
    try:
        validate(data,"overworld",0)
    except ValueError:
        pass
    else:
        raise AssertionError("Incomplete samples accepted")
    print("Map survey validator SELFTEST PASS")

if __name__ == "__main__":
    p = argparse.ArgumentParser()
    p.add_argument("--self-test", action="store_true")
    p.add_argument("--input", type=Path)
    p.add_argument("--dimension", choices=EXPECTED)
    p.add_argument("--seed", type=int)
    p.add_argument("--output", type=Path)
    a = p.parse_args()
    if a.self_test:
        self_test()
    else:
        if None in (a.input, a.dimension, a.seed, a.output):
            p.error("receipt, dimension, seed and output required")
        result = validate(json.loads(a.input.read_text()), a.dimension, a.seed)
        a.output.write_text(json.dumps(result, indent=2))
        print("QA_MAP_RECEIPT_VALID", a.dimension, a.seed)
        print("BIOMES", result["biomes"])
        print("STRUCTURES", result["structures"])
