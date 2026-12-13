import json, math
from pathlib import Path
m=json.loads(Path("src/main/resources/assets/slavicmyths/academy/primordial_mor_rig.json").read_text())[0]
g=m["groups"];p=m["parts"]
assert len(p)==2600 and len(g)==52
assert g[0]["p"]==-1 and all(0<=v["p"]<i for i,v in enumerate(g) if i)
assert all(len(b)==14 and 0<=b[0]<len(g) and all(math.isfinite(x) for x in b) and min(b[4:7])>0 for b in p)
assert {"head0","head1","head2","maw","leg0","leg1","tail0"}<={v["n"] for v in g}
assert sum(1 for b in p if g[b[0]]["n"]=="body")==1429
assert sum(1 for b in p if g[b[0]]["n"].startswith("leg"))==432
print("Primordial Mor rig: 2600 parts, 52 groups")
