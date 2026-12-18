#!/usr/bin/env python3
"""Validate native survey receipts and keep measured bounds distinct from acceptance."""
from collections import Counter
from itertools import combinations
from math import hypot
from pathlib import Path
import json

ROOT = Path(__file__).resolve().parents[2]

class LegacyRandom:
    """Independent java.util.Random 48-bit LCG; Minecraft random_spread uses this source."""
    def __init__(self, seed):
        self.state = (seed ^ 0x5DEECE66D) & ((1 << 48) - 1)
    def bits(self, n):
        self.state = (self.state * 0x5DEECE66D + 11) & ((1 << 48) - 1)
        return self.state >> (48 - n)
    def next_int(self, bound):
        if bound <= 0:
            raise ValueError("Nonpositive spread bound")
        if bound & (bound - 1) == 0:
            return (bound * self.bits(31)) >> 31
        while True:
            bits = self.bits(31)
            value = bits % bound
            if bits - value + bound - 1 < 1 << 31:
                return value

def source_contract(key):
    namespace, name = key.split(":", 1)
    file = ROOT / "src/main/resources/data" / namespace / "worldgen/structure_set" / (name + ".json")
    if not file.is_file():
        raise ValueError("Missing independent structure-set source " + key)
    data = json.loads(file.read_text(encoding="utf-8"))
    return data

def placement_contract(data):
    p = data["placement"]
    spacing, separation = p["spacing"], p["separation"]
    spread = p.get("spread_type", "linear")
    weights = {x["structure"]: x["weight"] for x in data["structures"]}
    if (p["type"] != "minecraft:random_spread" or not 1 <= spacing or not 0 <= separation < spacing
            or spread not in ("linear", "triangular") or not weights
            or len(weights) != len(data["structures"]) or any(type(w) is not int or w <= 0 for w in weights.values())
            or not 0 <= p.get("frequency", 1.0) <= 1):
        raise ValueError("Invalid source placement contract")
    return p, weights

def expected_owner(seed, gx, gz, p):
    # Java long overflow is irrelevant: LegacyRandom truncates to low 48 bits.
    rng = LegacyRandom(seed + gx * 341873128712 + gz * 132897987541 + p["salt"])
    bound = p["spacing"] - p["separation"]
    def offset():
        a = rng.next_int(bound)
        return a if p.get("spread_type", "linear") == "linear" else (a + rng.next_int(bound)) // 2
    return gx * p["spacing"] + offset(), gz * p["spacing"] + offset()


def validate(data, dimension, seed, contracts=None):
    if (data["schema"] != 1 or not data["complete"] or data.get("error")
            or data["dimension"] != dimension or data["seed"] != seed or data["grid_radius"] != 2):
        raise ValueError("Wrong or incomplete native survey receipt")
    sets = {s["id"]: s for s in data["sets"]}
    if not sets or len(sets) != len(data["sets"]):
        raise ValueError("Missing or duplicate structure sets")
    contracts = contracts if contracts is not None else {key: source_contract(key) for key in sets}
    declared = {key: placement_contract(contracts[key]) for key in sets}
    for key,row in sets.items():
        p,weights = declared[key]
        if row["spacing"] != p["spacing"] or not set(row["members"]) <= set(weights):
            raise ValueError("Native registry disagrees with source placement " + key)
    grid = {(x,z) for x in range(-2,3) for z in range(-2,3)}
    seen, owners, starts = set(), set(), {}
    counts = {key: Counter() for key in sets}
    types = {member: 0 for s in sets.values() for member in s["members"]}
    for row in data["cells"]:
        key, cell, owner = row["set"], tuple(row["grid"]), tuple(row["owner"])
        if key not in sets or cell not in grid or (key,cell) in seen or (key,owner) in owners:
            raise ValueError("Duplicate or unexpected survey cell")
        if len(owner)!=2 or not all(isinstance(v,int) for v in owner):
            raise ValueError("Invalid owner coordinates")
        placement,_ = declared[key]
        expected = expected_owner(seed, *cell, placement)
        if owner != expected:
            raise ValueError(f"Native owner differs from independent placement {key}/{cell}: {owner} != {expected}")
        seen.add((key,cell));owners.add((key,owner))
        members = sets[key]["members"]
        if not members or not set(row["center_biome_matches"]) <= set(members):
            raise ValueError("Invalid biome diagnostic")
        if row["native_checked"] != row["placement_eligible"] or (not row["native_checked"] and row["native_starts"]):
            raise ValueError("Missing native check or impossible native start")
        count=counts[key];count["cells"]+=1
        count["eligible"]+=int(row["placement_eligible"])
        count["placement_rejected"]+=int(not row["placement_eligible"])
        count["center_biome_match"]+=int(bool(row["center_biome_matches"]))
        count["native_owner_positive"]+=int(bool(row["native_starts"]))
        count["native_owner_negative"]+=int(row["native_checked"] and not row["native_starts"])
        local=set()
        for start in row["native_starts"]:
            id_, box = start["id"], start["bounds"]
            if id_ not in members or id_ in local or start["pieces"]<1 or len(box)!=6 or any(box[i]>box[i+3] for i in range(3)):
                raise ValueError("Invalid native start")
            local.add(id_)
            identifier=(id_,owner)
            if identifier in starts and starts[identifier]!=box:
                raise ValueError("Inconsistent duplicated native start")
            starts[identifier]=box
    if seen != {(key,cell) for key in sets for cell in grid}:
        raise ValueError("Incomplete fixed-cell sample")
    placement_summary = {}
    for key,(placement,weights) in declared.items():
        positions = [owner for observed_key,owner in owners if observed_key == key]
        minimum = min(max(abs(a[0]-b[0]),abs(a[1]-b[1])) for a,b in combinations(positions,2))
        if minimum <= placement["separation"]:
            raise ValueError(f"Minimum separation violated {key}: {minimum}")
        placement_summary[key] = {"spacing_chunks":placement["spacing"],"separation_chunks":placement["separation"],
                                  "observed_min_chebyshev_chunks":minimum,"frequency":placement.get("frequency",1.0),
                                  "declared_weights":weights,"exact_native_owner_matches":len(positions)}
    for id_,_ in starts:
        types[id_]+=1
    nearest, overlaps = [], []
    for (id_,owner),box in starts.items():
        neighbors=[(hypot((owner[0]-other[0])*16,(owner[1]-other[1])*16),oid,other)
                   for oid,other in starts if (oid,other)!=(id_,owner)]
        if neighbors:
            d,oid,other=min(neighbors)
            nearest.append({"id":id_,"owner":owner,"nearest_id":oid,"nearest_owner":other,"owner_distance_blocks":d})
    for (a,ab),(b,bb) in combinations(starts.items(),2):
        if all(ab[i]<=bb[i+3] and bb[i]<=ab[i+3] for i in range(3)):
            overlaps.append({"a":a,"b":b,"a_bounds":ab,"b_bounds":bb})
    return {"sets":{k:dict(v) for k,v in counts.items()},
            "types":{k:{"native_starts":v,"evidence":"OBSERVED" if v else "INCONCLUSIVE"} for k,v in sorted(types.items())},
            "native_start_count":len(starts),"placement_contracts":placement_summary,"nearest_sampled_owners":nearest,"observed_bbox_intersections":overlaps,
            "scope":"Exact native random-spread owner and same-set separation checks against source JSON; weights/frequency are configured, observed counts are sample-limited. Cross-set overlaps require rule-specific review. No global rarity or complete structure acceptance."}

def self_test():
    sample={"schema":1,"complete":True,"error":None,"dimension":"minecraft:the_end","seed":1,"grid_radius":2,
            "sets":[{"id":"s","spacing":10,"members":["a","b"]}],"cells":[]}
    rng=LegacyRandom(0)
    assert [rng.next_int(10) for _ in range(5)] == [0,8,9,7,5]
    contracts={"s":{"structures":[{"structure":"a","weight":1},{"structure":"b","weight":2}],
                    "placement":{"type":"minecraft:random_spread","spacing":10,"separation":3,"salt":15}}}
    for x in range(-2,3):
        for z in range(-2,3):
            sample["cells"].append({"set":"s","grid":[x,z],"owner":list(expected_owner(1,x,z,contracts["s"]["placement"])),"placement_eligible":True,"native_checked":True,
                                   "center_biome_matches":[],"native_starts":[]})
    sample["cells"][0]["native_starts"]=[{"id":"a","bounds":[0,0,0,1,1,1],"pieces":1}]
    result=validate(sample,"minecraft:the_end",1,contracts)
    assert result["types"]["a"]["evidence"]=="OBSERVED" and result["types"]["b"]["evidence"]=="INCONCLUSIVE"
    assert result["placement_contracts"]["s"]["exact_native_owner_matches"]==25
    original=sample["cells"][0]["owner"][:]
    sample["cells"][0]["owner"][0]+=1
    try:
        validate(sample,"minecraft:the_end",1,contracts)
    except ValueError as exc:
        assert "independent placement" in str(exc)
    else:
        raise AssertionError("Wrong native owner accepted")
    sample["cells"][0]["owner"]=original
    sample["cells"].pop()
    try:
        validate(sample,"minecraft:the_end",1,contracts)
    except ValueError:
        pass
    else:
        raise AssertionError("Incomplete sample accepted")
    print("Native survey validator self-test PASS")

if __name__=="__main__":
    self_test()
