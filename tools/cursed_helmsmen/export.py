"""Export the approved V2 rig, with corrected grip, to runtime resources."""
import json, pathlib, sys, struct, zlib
from build import build

root=pathlib.Path(sys.argv[1])/'assets/slavicmyths'
out=root/'cursed_helmsmen';out.mkdir(parents=True,exist_ok=True)
def chunk(name,data):return struct.pack('>I',len(data))+name+data+struct.pack('>I',zlib.crc32(name+data)&0xffffffff)
for female,name in [(False,'captain'),(True,'navigator')]:
    rig=build(female)
    assert all(c['bone'] in rig['bones'] and min(c['size'])>0 for c in rig['cubes'])
    assert not any('finger' in n or 'thumb' in n for n in rig['bones'])
    if not female:assert all(rig['bones'][n]['rotation']==[90,0,0] for n in ('sabre','dirk'))
    (out/(name+'.json')).write_text(json.dumps(rig,separators=(',',':')))
    colors=list(rig['colors'].values());assert len(colors)<=64
    pixels=bytearray()
    for y in range(128):
        pixels.append(0)
        for x in range(128):
            i=y//16*8+x//16
            rgb=bytes.fromhex(colors[i][1:]) if i<len(colors) else b'\x00\x00\x00'
            shade=1+(((x%16)*17+(y%16)*31+i*7)%7-3)*.018
            pixels.extend(max(0,min(255,round(c*shade))) for c in rgb)
    png=b'\x89PNG\r\n\x1a\n'+chunk(b'IHDR',struct.pack('>IIBBBBB',128,128,8,2,0,0,0))+chunk(b'IDAT',zlib.compress(pixels))+chunk(b'IEND',b'')
    (out/(name+'.png')).write_bytes(png)
    print(name,len(rig['cubes']),len(rig['bones']))
