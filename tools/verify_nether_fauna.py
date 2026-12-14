"""Offline structural QA for the shared-renderer Nether fauna rigs."""
import collections,json,math,struct,zlib
from pathlib import Path
root=Path(__file__).resolve().parents[1]
assets=root/'src/main/resources/assets/slavicmyths'
expected={'ekhovik':(548,9,27),'griboshmyg':(308,7,19),'navka':(488,12,20),'bone_crawler':(592,10,36),'gulokryl':(236,7,11),'heat_salamander':(336,8,18),'pekelnik':(528,12,26),'nether_retainer':(336,11,18)}
for id,(budget,unique,instances) in expected.items():
    rig=json.loads((assets/f'nether_fauna_rigs/{id}.json').read_text(encoding='utf-8'))
    assert rig['id']==id and len(rig['meshes'])==unique
    assert len({n['id'] for n in rig['nodes']})==len(rig['nodes'])
    assert sum(n['parent']==-1 for n in rig['nodes'])==1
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
                c=[a[1]*b[2]-a[2]*b[1],a[2]*b[0]-a[0]*b[2],a[0]*b[1]-a[1]*b[0]]
                assert sum(x*x for x in c)>1e-10
                for u,v in ((i,j),(j,k),(k,i)): edges[tuple(sorted((p[u],p[v])))]+=1
        assert set(edges.values())=={2},(id,name)
    tris=0; count=0
    for i,n in enumerate(rig['nodes']):
        assert -1<=n['parent']<i
        assert all(len(n[k])==3 and all(math.isfinite(v) for v in n[k]) for k in ('p','r','s'))
        assert min(n['s'])>0
        if n['mesh'] is not None:
            tris+=len(rig['meshes'][n['mesh']])*2; count+=1
    assert count==instances and tris==rig['triangles']==budget<=600
    png=(assets/f'textures/entity/nether_fauna/{id}.png').read_bytes()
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
    print(id, 'STATIC_PASS',tris,'triangles',unique,'shared meshes',count,'nodes')
h=(root/'src/main/java/org/slavicmyths/losthalls/client/HallsClient.java').read_text()
n=(root/'src/main/java/org/slavicmyths/navya/NavyaClient.java').read_text()
assert all(x in h for x in ('Species.EKHOVIK','Species.GRIBOSHMYG','case SHEPTUN->','case OSKOLNIK->'))
assert all(x in n for x in ('Species.NAVKA','Species.CRAWLER','default->new org.slavicmyths.navya.client.NavyaRenderer'))
assert 'Species.GULOKRYL' in h
assert 'Species.SALAMANDER' in (root/'src/main/java/org/slavicmyths/burningislands/client/IslandsClient.java').read_text()
assert 'Species.PEKELNIK' in (root/'src/main/java/org/slavicmyths/blackcinder/client/CinderClient.java').read_text()
assert 'Species.RETAINER' in (root/'src/main/java/org/slavicmyths/client/NetherRetainerRenderer.java').read_text()
assert (assets/'textures/entity/nether_fauna/nether_retainer_shadow.png').read_bytes()[:8]==b'\x89PNG\r\n\x1a\n'
print('NETHER_FAUNA_STATIC_PASS')
