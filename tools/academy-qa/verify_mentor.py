"""Source-preservation and animation/weapon-grip contracts for approved Mentor V1."""
from pathlib import Path
import math,json
root=Path(__file__).resolve().parents[2]
assets=root/"src/main/resources/assets/slavicmyths"
rig=json.loads((assets/"academy/mentor_rig.json").read_text())
g=rig["groups"]; boxes=rig["boxes"]
assert len(g)==87 and len(boxes)==855
assert [sum(b["min"]<=p<=b["max"] for b in boxes) for p in (1,2,3,4)]==[557,601,664,762]
assert not any(b["name"] in ("grip finger","finger cap","mor knuckle","mor knuckle glow") for b in boxes)
# Fixed geometry baseline from the approved original prototype, excluding only the two hands and their weapons.
h=2166136261
for b in boxes:
    if b["group"] in ("handR","handL","mace","spear"):continue
    row="|".join([b["name"],b["group"],b["color"],str(b["min"]),str(b["max"]),str(int(b["glow"])),*[str(math.floor(n*1000+.5)) for k in ("c","s","r") for n in b[k]]])+"\n"
    for v in row.encode():h=((h^v)*16777619)&0xffffffff
assert h==0xe2d2aa1e,hex(h)
for hand,weapon,fore in [("handR","mace","foreR"),("handL","spear","foreL")]:
    palm=next(b for b in boxes if b["name"]=="palm" and b["group"]==hand)
    shaft=next(b for b in boxes if b["name"]==weapon+" shaft")
    assert g[weapon]["parent"]==hand and g[hand]["parent"]==fore
    assert g[weapon]["pivot"]==g[hand]["pivot"]==palm["c"]
    assert all(abs(palm["c"][i]-shaft["c"][i])<palm["s"][i]/2+shaft["s"][i]/2 for i in range(3))
    assert shaft["c"][1]-shaft["s"][1]/2<palm["c"][1]-palm["s"][1]/2
    assert shaft["c"][1]+shaft["s"][1]/2>palm["c"][1]+palm["s"][1]/2
anim=json.loads((assets/"academy/mentor_animations.json").read_text())
assert len(anim["S"])==26 and anim["base"]["handR"]["r"]==[0,0,-70]
for n,s in anim["S"].items():
    if s["k"] is None:continue
    assert s["k"][0][0]==0 and s["k"][-1][0]==1
    assert all(a[0]<b[0] for a,b in zip(s["k"],s["k"][1:])),n
    for _,pose in s["k"]:
        assert all(k in g and len(t["r"])==len(t["tr"])==3 for k,t in pose.items()),n
assert (assets/"models/item/academy_mentor_spawn_egg.json").is_file()
print("MENTOR_SOURCE_PASS",len(boxes),"cuboids, 87 nodes, original non-grip geometry fingerprint, 23 combat tracks and 3 lifecycle tracks")
