"""Validate the accepted V4 square grafted mesh, not the obsolete cuboid budget."""
import json, math
from collections import Counter
from pathlib import Path
m=json.loads(Path("src/main/resources/assets/slavicmyths/academy/primordial_mor_rig.json").read_text())[0]
g=m["groups"];p=m["parts"]
assert m["version"]==4 and len(p)==329 and len(g)==64
assert g[0]["p"]==-1 and all(0<=v["p"]<i for i,v in enumerate(g) if i)
names={v["n"] for v in g}
assert {"head0","head1","head2","maw","graftArm","leg0","leg1","tail0"}<=names
assert all(f"shin{i}" in names and f"paw{i}" in names for i in range(6))
assert all(f"tail{i}" in names for i in range(12))
triangles=0
for part in p:
    assert 0<=part["group"]<len(g) and part["kind"] in ("box","beam")
    assert len(part["faces"])==6
    edges=Counter()
    for f in part["faces"]:
        assert len(f)==16 and all(math.isfinite(x) for x in f)
        points=[tuple(f[i:i+3]) for i in range(4,16,3)]
        assert len(set(points))==4
        a,b,c=points[:3]
        u=[b[i]-a[i] for i in range(3)];v=[c[i]-a[i] for i in range(3)]
        assert math.hypot(u[1]*v[2]-u[2]*v[1],u[2]*v[0]-u[0]*v[2],u[0]*v[1]-u[1]*v[0])>1e-8
        for a,b in zip(points,points[1:]+points[:1]):
            edges[a,b]+=1
        triangles+=2
    assert all(n==edges[b,a] for (a,b),n in list(edges.items()))
assert triangles==3948
print("Primordial Mor V4:",len(p),"closed primitives,",len(g),"nodes,",triangles,"triangles")

# Run the animation contract as part of the existing geometry QA entry point.
import runpy
runpy.run_path(str(Path(__file__).with_name("verify_primordial_mor_animations.py")),run_name="__main__")
