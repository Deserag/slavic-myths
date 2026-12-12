import json, math
from pathlib import Path
models=json.loads(Path("src/main/resources/assets/slavicmyths/academy/dream_eater_rig.json").read_text())
assert len(models)==1
m=models[0]; g=m["groups"]; boxes=m["parts"]
assert len(g)==152 and len(boxes)==4986
assert len({v["n"] for v in g})==len(g)
assert g[0]["p"]==-1 and all(0<=v["p"]<i for i,v in enumerate(g) if i)
assert all(len(p)==14 and 0<=p[0]<len(g) and all(math.isfinite(x) for x in p) and min(p[4:7])>0 and all(0<=x<=1 for x in p[10:14]) for p in boxes)
assert all(f"eye{i}" in {v["n"] for v in g} for i in range(6))
assert all(f"sigil{i}" in {v["n"] for v in g} for i in range(7))
print("Dream Eater exact approved rig: 4986 boxes, 152 groups, fixed form")
