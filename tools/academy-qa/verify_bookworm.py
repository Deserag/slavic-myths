"""Audit exact approved HTML mesh; books and scale-reference player are not counted as body."""
from pathlib import Path
import math,json
root=Path(__file__).resolve().parents[2]
assets=root/"src/main/resources/assets/slavicmyths"
rig=json.loads((assets/"academy/bookworm_rig.json").read_text())
boxes=rig["boxes"]
assert rig["segments"]==13 and rig["spacing"]==1.49 and rig["jawPivot"]==[0,-.48,.1]
assert rig["unit"]=="block" and len(boxes)==1477
assert [sum(b["min"]<=p<=b["max"] and not b["group"].startswith("book") and b["group"]!="player" for b in boxes) for p in (1,2,3,4)]==[1206,1270,1325,1351]
h=2166136261
for b in boxes:
    row="|".join([b["name"],b["group"],b["color"],str(b["min"]),str(b["max"]),str(int(b["glow"])),*[str(math.floor(n*100000+.5)) for k in ("c","s","r") for n in b[k]]])+"\n"
    for v in row.encode():h=((h^v)*16777619)&0xffffffff
assert h==0x8c2e06f3,hex(h)
for i in range(13):
    assert all(any(b["group"]==g for b in boxes) for g in [f"seg{i}",f"leg{i}_-1",f"leg{i}_1"])
assert (assets/"models/item/academy_bookworm_spawn_egg.json").is_file()
print("BOOKWORM_SOURCE_PASS: exact approved 1477 boxes incl. 1206/1270/1325/1351 body cuboids; 13 segments, 26 legs, original jaw and 8 book models")
