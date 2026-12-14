"""Check all non-idle Mor animation tracks against the live enum and approved V4 rig."""
import json,re,math
from pathlib import Path
root=Path(__file__).resolve().parents[2]
assets=root/"src/main/resources/assets/slavicmyths/academy"
rig=json.loads((assets/"primordial_mor_rig.json").read_text())[0]
tracks=json.loads((assets/"primordial_mor_animations.json").read_text())["tracks"]
names={g["n"] for g in rig["groups"]}
src=(root/"src/main/java/org/slavicmyths/entity/boss/end/academy/PrimordialMorSkill.java").read_text()
durations={k:int(d) for k,d in re.findall(r"([A-Z_]+)\((\d+),\d+,\d+,\d+\)",src) if k!="IDLE"}
assert set(durations)==set(tracks)
assert len({json.dumps(t["keys"],sort_keys=True) for t in tracks.values()})==14
samples=0
for name,t in tracks.items():
    keys=t["keys"]
    assert t["duration"]==durations[name]==keys[-1][0] and keys[0]==[0,{}]
    assert all(a[0]<b[0] for a,b in zip(keys,keys[1:]))
    if name!="DEATH": assert keys[-1][1]=={}
    for tick,p in keys:
        assert set(p)<=names
        assert all(len(v)==6 and all(math.isfinite(x) for x in v) for v in p.values())
    for impact in t["impacts"]:
        assert 0<impact<t["duration"]
        assert any(abs(k-impact)<=5 and p for k,p in keys)
    for (a,p),(b,q) in zip(keys,keys[1:]):
        for i in range((b-a)*4+1):
            u=i/((b-a)*4);u=u*u*(3-2*u)
            for n in names:
                v=p.get(n,[0]*6);w=q.get(n,[0]*6)
                assert all(math.isfinite(x+(y-x)*u) for x,y in zip(v,w))
            samples+=1
print("MOR_ANIMATION_PASS",len(tracks),"unique tracks,",sum(len(t["keys"]) for t in tracks.values()),"keys,",samples,"finite pose samples")
