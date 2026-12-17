#!/usr/bin/env python3
"""Validate native survey receipts and keep measured bounds distinct from acceptance."""
from collections import Counter
from itertools import combinations
from math import hypot

def validate(data, dimension, seed):
    if (data["schema"] != 1 or not data["complete"] or data.get("error")
            or data["dimension"] != dimension or data["seed"] != seed or data["grid_radius"] != 2):
        raise ValueError("Wrong or incomplete native survey receipt")
    sets = {s["id"]: s for s in data["sets"]}
    if not sets or len(sets) != len(data["sets"]):
        raise ValueError("Missing or duplicate structure sets")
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
            "native_start_count":len(starts),"nearest_sampled_owners":nearest,"observed_bbox_intersections":overlaps,
            "scope":"Receipt coverage only; nearest owners are sample-limited, overlaps require rule-specific review. No global rarity or complete structure acceptance."}

def self_test():
    sample={"schema":1,"complete":True,"error":None,"dimension":"minecraft:the_end","seed":1,"grid_radius":2,
            "sets":[{"id":"s","spacing":10,"members":["a","b"]}],"cells":[]}
    for x in range(-2,3):
        for z in range(-2,3):
            sample["cells"].append({"set":"s","grid":[x,z],"owner":[x*10,z*10],"placement_eligible":True,"native_checked":True,
                                   "center_biome_matches":[],"native_starts":[]})
    sample["cells"][0]["native_starts"]=[{"id":"a","bounds":[0,0,0,1,1,1],"pieces":1}]
    result=validate(sample,"minecraft:the_end",1)
    assert result["types"]["a"]["evidence"]=="OBSERVED" and result["types"]["b"]["evidence"]=="INCONCLUSIVE"
    sample["cells"].pop()
    try:
        validate(sample,"minecraft:the_end",1)
    except ValueError:
        pass
    else:
        raise AssertionError("Incomplete sample accepted")
    print("Native survey validator self-test PASS")

if __name__=="__main__":
    self_test()
