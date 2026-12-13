"""Verify the Deep Shardling asset (static resource checks, not Minecraft runtime)."""
import collections,json,math,struct,zlib
from pathlib import Path
root=Path(__file__).resolve().parents[1]
assets=root/'src/main/resources/assets/slavicmyths'
rig=json.loads((assets/'lost_halls_rigs/oskolnik_deep.json').read_text(encoding='utf-8'))
counts={'torso':1,'hips':1,'head':1,'shoulder':2,'upper':2,'forearm':2,'hand':2,'thigh':2,'shin':2,'foot':2,'crystal':11}
assert rig['instances']==counts and set(rig['meshes'])==set(counts)
tris=0
for name,faces in rig['meshes'].items():
    edges=collections.Counter(); seen=set()
    for f in faces:
        assert len(f)==24 and all(math.isfinite(x) for x in f)
        assert abs(sum(x*x for x in f[:3])-1)<1e-5
        assert f[3] in rig['materials'].values()
        p=[tuple(f[i:i+3]) for i in range(4,24,5)]
        assert all(0<u<1 and 0<v<1 for u,v in (f[i+3:i+5] for i in range(4,24,5)))
        sig=tuple(sorted(p)); assert sig not in seen; seen.add(sig)
        for i,j,k in ((0,1,2),(0,2,3)):
            a=[p[j][s]-p[i][s] for s in range(3)]
            b=[p[k][s]-p[i][s] for s in range(3)]
            cross=[a[1]*b[2]-a[2]*b[1],a[2]*b[0]-a[0]*b[2],a[0]*b[1]-a[1]*b[0]]
            assert sum(x*x for x in cross)>1e-10
            for u,v in ((i,j),(j,k),(k,i)): edges[tuple(sorted((p[u],p[v])))]+=1
    assert set(edges.values())=={2},name
    tris+=len(faces)*2*counts[name]
assert tris==rig['triangles']==592 and sum(counts.values())==28
png=(assets/'textures/entity/lost_halls/oskolnik_deep.png').read_bytes()
assert png[:8]==b'\x89PNG\r\n\x1a\n'
pos=8; chunks=[]
while pos<len(png):
    size=struct.unpack('>I',png[pos:pos+4])[0]; typ=png[pos+4:pos+8]; data=png[pos+8:pos+8+size]
    assert zlib.crc32(typ+data)==struct.unpack('>I',png[pos+8+size:pos+12+size])[0]
    if typ==b'IHDR': assert struct.unpack('>IIBBBBB',data)==(256,256,8,2,0,0,0)
    if typ==b'IDAT': chunks.append(data)
    pos+=12+size
rows=zlib.decompress(b''.join(chunks))
assert len(rows)==256*769 and all(rows[i]==0 for i in range(0,len(rows),769))
client=(root/'src/main/java/org/slavicmyths/losthalls/client/HallsClient.java').read_text()
assert 'case OSKOLNIK->new OskolnikRenderer(c)' in client and 'case SHEPTUN->new SheptunRenderer(c)' in client
model=(root/'src/main/java/org/slavicmyths/losthalls/client/OskolnikDeepModel.java').read_text()
assert 'MobMotion.envelope(cast,16,30)' in model
print('OSKOLNIK_DEEP_STATIC_PASS: 11 closed meshes, 28 instances, 296 quads / 592 triangles')
