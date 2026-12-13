import json, math
from pathlib import Path
p=Path("src/main/resources/assets/slavicmyths/academy/archalchemist_rig.json")
models=json.loads(p.read_text(encoding="utf-8"))
assert len(models)==3
assert [len(x["parts"]) for x in models]==[1578, 2072, 2910]
for phase,m in enumerate(models,1):
    groups=m["groups"]; names=[g["n"] for g in groups]
    assert len(set(names))==len(groups)
    assert groups[0]["p"]==-1
    assert all(0<=g["p"]<i for i,g in enumerate(groups) if i)
    assert all(len(g["o"])==3 and all(math.isfinite(x) for x in g["o"]) for g in groups)
    for box in m["parts"]:
        assert len(box)==14 and 0<=box[0]<len(groups)
        assert all(math.isfinite(v) for v in box) and min(box[4:7])>0
        assert all(0<=v<=1 for v in box[10:14])
    assert {"body","head","root"}<=set(names)
    if phase<3: assert {"leftFore","rightFore","leftLeg","rightLeg"}<=set(names)
    else: assert {"jaw","frontLUpper","frontRUpper","rearLUpper","rearRUpper"}<=set(names)
    if phase>=2: assert all(f"tail{i}" in names for i in range(10))
    print("Archalchemist phase",phase,"boxes",len(m["parts"]),"groups",len(groups))
