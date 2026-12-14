"""Static QA for the approved slag crab B/low asset (not an in-game render test)."""
import json, math, struct
from pathlib import Path
root=Path(__file__).resolve().parents[1]
assets=root/'src/main/resources/assets/slavicmyths'
rig=json.loads((assets/'burning_islands_rigs/slag_crab_low.json').read_text())
counts={'body':1,'upper':8,'middle':8,'foot':8,'clawArm':4,'palm':2,'jawUpper':2,'jawLower':2}
assert rig['instances']==counts and set(rig['meshes'])==set(counts)
triangles=0
for name,faces in rig['meshes'].items():
    unique=set()
    for f in faces:
        assert len(f)==24 and all(math.isfinite(x) for x in f)
        assert abs(sum(x*x for x in f[:3])-1)<1e-5 and f[3] in (0,1)
        p=[tuple(f[i:i+3]) for i in range(4,24,5)]
        assert all(0<u<1 and 0<v<1 for u,v in (f[i+3:i+5] for i in range(4,24,5)))
        sig=tuple(sorted(p))
        assert sig not in unique
        unique.add(sig)
        for i,j,k in ((0,1,2),(0,2,3)):
            a=[p[j][s]-p[i][s] for s in range(3)]
            b=[p[k][s]-p[i][s] for s in range(3)]
            c=[a[1]*b[2]-a[2]*b[1],a[2]*b[0]-a[0]*b[2],a[0]*b[1]-a[1]*b[0]]
            assert sum(x*x for x in c)>1e-10
    triangles+=len(faces)*2*counts[name]
assert triangles==rig['triangles']==592
png=(assets/'textures/entity/burning_islands/slag_crab_low.png').read_bytes()
assert png[:8]==b'\x89PNG\r\n\x1a\n' and struct.unpack('>II',png[16:24])==(256,256)
client=(root/'src/main/java/org/slavicmyths/burningislands/client/IslandsClient.java').read_text()
assert 'k==IslandsContent.Kind.SLAG_CRAB?new SlagCrabRenderer(c):new Renderer(c,k)' in client
print('SLAG_CRAB_LOW_STATIC_PASS: 8 shared meshes, 296 rendered quads, 592 triangles, 256x256 atlas')
