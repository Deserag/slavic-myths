"""V4 grip geometry and preservation of the original 26 animation tracks."""
from pathlib import Path
from collections import Counter
import math,json
root=Path(__file__).resolve().parents[2]
assets=root/"src/main/resources/assets/slavicmyths"
rig=json.loads((assets/"academy/mentor_rig.json").read_text())
g=rig["groups"]; boxes=rig["boxes"]; faces=rig["gripFaces"]
assert len(g)==87 and rig["gripVersion"]==4
replaced={"foreR","foreL","handR","handL","mace","spear"}
assert not any(b["group"] in replaced for b in boxes)
assert len(boxes)==641 and len(faces)==678
assert [sum(b["min"]<=p<=b["max"] for b in boxes) for p in (1,2,3,4)]==[425,451,490,548]
# Fingerprint of the 641 preserved non-grip cuboids, including the approved chain displacement.
h=2166136261
for b in boxes:
    row="|".join([b["name"],b["group"],b["color"],str(b["min"]),str(b["max"]),str(int(b["glow"])),*[str(math.floor(n*1000+.5)) for k in ("c","s","r") for n in b[k]]])+"\n"
    for v in row.encode():h=((h^v)*16777619)&0xffffffff
assert h==0x28e13288,hex(h)
assert {f["group"] for f in faces}==replaced
for f in faces:
    assert len(f["vertices"])==12 and len(f["color"])==3
    assert all(math.isfinite(x) for x in f["vertices"]+f["color"])
    assert all(0<=x<=1 for x in f["color"])
    p=[f["vertices"][i:i+3] for i in range(0,12,3)]
    u=[p[1][i]-p[0][i] for i in range(3)];v=[p[2][i]-p[0][i] for i in range(3)]
    assert math.hypot(u[1]*v[2]-u[2]*v[1],u[2]*v[0]-u[0]*v[2],u[0]*v[1]-u[1]*v[0])>1e-8
for hand,weapon,fore in [("handR","mace","foreR"),("handL","spear","foreL")]:
    assert g[weapon]["parent"]==hand and g[hand]["parent"]==fore
    assert g[weapon]["pivot"]==g[hand]["pivot"]
    # Hollow shell: no face intersects the shaft centreline inside the grip.
    px,py,pz=g[hand]["pivot"]
    for f in faces:
        if f["group"]!=hand: continue
        p=[f["vertices"][i:i+3] for i in range(0,12,3)]
        if min(v[0] for v in p)<px<max(v[0] for v in p) and min(v[2] for v in p)<pz<max(v[2] for v in p):
            raise AssertionError("closed cap across grip hole")
anim=json.loads((assets/"academy/mentor_animations.json").read_text())
assert len(anim["S"])==26 and anim["base"]["handR"]["r"]==[0,0,-70]
for n,s in anim["S"].items():
    if s["k"] is None:continue
    assert s["k"][0][0]==0 and s["k"][-1][0]==1
    assert all(a[0]<b[0] for a,b in zip(s["k"],s["k"][1:])),n
    for _,pose in s["k"]:
        assert all(k in g and len(t["r"])==len(t["tr"])==3 for k,t in pose.items()),n
assert (assets/"models/item/academy_mentor_spawn_egg.json").is_file()
print("MENTOR_V4_PASS",len(boxes),"preserved body cuboids,",len(faces),"grip quads, 87 nodes and 26 original animation tracks")
