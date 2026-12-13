"""Verify the approved vent golem v0.3 source geometry, atlas and registration.
This is asset-level QA, not a Minecraft runtime test.
"""
import collections, hashlib, json, math, struct, zlib
from pathlib import Path
root=Path(__file__).resolve().parents[1]
assets=root/'src/main/resources/assets/slavicmyths'
rig=json.loads((assets/'burning_islands_rigs/vent_golem_titan.json').read_text(encoding='utf-8'))
counts={'torso':1,'head':1,'shoulder':2,'upper':2,'forearm':2,'fist':2,'thigh':2,'shin':2,'foot':2,'cloth':1,'belt':1,'link':6,'spike':2}
assert rig['instances']==counts and set(rig['meshes'])==set(counts)
h=2166136261
triangles=0
for name,count in counts.items():
    seen=set()
    edges=collections.Counter()
    for f in rig['meshes'][name]:
        assert len(f)==24 and all(math.isfinite(x) for x in f)
        assert abs(sum(x*x for x in f[:3])-1)<1e-5 and int(f[3])==f[3] and 0<=f[3]<16
        for b in struct.pack('<24f',*f): h=((h^b)*16777619)&0xffffffff
        p=[tuple(f[i:i+3]) for i in range(4,24,5)]
        assert all(0<u<1 and 0<v<1 for u,v in (f[i+3:i+5] for i in range(4,24,5)))
        sig=tuple(sorted(p)); assert sig not in seen; seen.add(sig)
        for i,j,k in ((0,1,2),(0,2,3)):
            a=[p[j][s]-p[i][s] for s in range(3)]
            b=[p[k][s]-p[i][s] for s in range(3)]
            c=[a[1]*b[2]-a[2]*b[1],a[2]*b[0]-a[0]*b[2],a[0]*b[1]-a[1]*b[0]]
            assert sum(x*x for x in c)>1e-10
            for u,v in ((i,j),(j,k),(k,i)): edges[tuple(sorted((p[u],p[v])))]+=1
    assert set(edges.values())=={2},name
    triangles+=len(rig['meshes'][name])*2*count
assert triangles==rig['triangles']==584 and h==1140434917
png=(assets/'textures/entity/burning_islands/vent_golem_titan.png').read_bytes()
assert png[:8]==b'\x89PNG\r\n\x1a\n'
pos=8; chunks=[]
while pos<len(png):
    size=struct.unpack('>I',png[pos:pos+4])[0]; typ=png[pos+4:pos+8]; data=png[pos+8:pos+8+size]
    assert zlib.crc32(typ+data)==struct.unpack('>I',png[pos+8+size:pos+12+size])[0]
    if typ==b'IHDR': assert struct.unpack('>IIBBBBB',data)==(256,256,8,6,0,0,0)
    if typ==b'IDAT': chunks.append(data)
    pos+=12+size
rows=zlib.decompress(b''.join(chunks))
assert len(rows)==256*1025 and all(rows[i]==0 for i in range(0,len(rows),1025))
rgba=b''.join(rows[i+1:i+1025] for i in range(0,len(rows),1025))
assert hashlib.sha256(rgba).hexdigest()=='9300b11ff37942361f40357825bf44ef51a39a67aee52908dddd20294403020d'
client=(root/'src/main/java/org/slavicmyths/burningislands/client/IslandsClient.java').read_text()
assert 'case VENT_GOLEM->new VentGolemRenderer(c)' in client
assert 'case SLAG_CRAB->new SlagCrabRenderer(c)' in client
model=(root/'src/main/java/org/slavicmyths/burningislands/client/VentGolemTitanModel.java').read_text()
assert 'Action.CLAWS.release' in model and 'MobMotion.envelope' in model
print('VENT_GOLEM_TITAN_STATIC_PASS: 13 closed meshes, 26 instances, 292 quads / 584 triangles, exact approved RGBA atlas')
