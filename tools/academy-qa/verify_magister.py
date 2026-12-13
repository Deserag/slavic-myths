"""Audit native Magister rig, fixed grip and three phase geometry."""
from pathlib import Path
import json,re,struct
root=Path(__file__).resolve().parents[2]
assets=root/"src/main/resources/assets/slavicmyths"
rig=json.loads((assets/"academy/magister_rig.json").read_text())
g=rig["groups"];b=rig["boxes"]
assert g["staff"]["parent"]=="handR" and g["handR"]["parent"]=="armR"
assert g["staff_shards"]["parent"]=="body"
seen=set()
for k,v in g.items():
    assert v["parent"] is None or v["parent"] in seen,(k,v)
    seen.add(k)
for v in b:
    assert v["group"] in g and all(n>0 for n in v["s"]) and 1<=v["min"]<=v["max"]<=3
counts=[sum(v["min"]<=p<=v["max"] for v in b) for p in (1,2,3)]
assert counts==[213,310,353],counts
grip=next(v for v in b if v["group"]=="handR" and v["s"]==[4.4,4.1,4.8])
shaft=next(v for v in b if v["group"]=="staff" and v["s"]==[1.6,44,1.6])
assert g["staff"]["pivot"] == grip["c"]
assert all(abs(grip["c"][i]-shaft["c"][i])+shaft["s"][i]/2 <= grip["s"][i]/2 for i in (0,2))
for file,size in [("textures/mob_effect/void_blight.png",(18,18)),("textures/entity/academy/magister_materials.png",(32,32))]:
    raw=(assets/file).read_bytes();assert raw[:8]==b"\x89PNG\r\n\x1a\n" and struct.unpack(">II",raw[16:24])==size
print("MAGISTER_GEOMETRY_PASS",counts,"cuboids;",len(g),"articulated nodes; exact staff grip")
