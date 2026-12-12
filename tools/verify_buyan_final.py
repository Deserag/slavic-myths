from pathlib import Path
import json, struct, zlib
root=Path(__file__).resolve().parents[1]
a=root/'src/main/resources/assets/slavicmyths'
d=root/'src/main/resources/data'
def png(p,size):
    raw=p.read_bytes()
    assert raw[:8]==b'\x89PNG\r\n\x1a\n',p
    i=8; chunks=[]; dims=None
    while i<len(raw):
        n=struct.unpack('>I',raw[i:i+4])[0]
        typ=raw[i+4:i+8]; data=raw[i+8:i+8+n]
        assert zlib.crc32(typ+data)&0xffffffff==struct.unpack('>I',raw[i+8+n:i+12+n])[0],p
        if typ==b'IHDR': dims=struct.unpack('>IIBBBBB',data); assert dims[:2]==(size,size) and dims[2:4]==(8,6),p
        if typ==b'IDAT': chunks.append(data)
        i+=12+n
        if typ==b'IEND': break
    assert dims and len(zlib.decompress(b''.join(chunks)))==size*(1+4*size),p
png(a/'textures/item/sea_lord_crown.png',32)
png(a/'textures/item/seven_seas_staff_palette.png',16)
for k in ('heal','prison','tide','aura'): png(a/f'textures/gui/weapon_skills/seven_seas_{k}.png',32)
for k in ('prison','slow'): png(a/f'textures/mob_effect/seven_seas_{k}.png',18)
model=json.loads((a/'models/item/seven_seas_staff.json').read_text(encoding='utf-8'))
assert len(model['elements'])>=60
for e in model['elements']:
    assert all(-16<=x<y<=32 for x,y in zip(e['from'],e['to']))
    assert len(e['faces'])==6
assert 'slavicmyths:sea_lord_crown' in json.loads((d/'curios/tags/item/head.json').read_text(encoding='utf-8'))['values']
rows=(a/'creative_catalog.tsv').read_text(encoding='utf-8').splitlines()
assert rows.count('sea_lord_crown\taccessories\tmarine_accessories')==1
assert rows.count('seven_seas_staff\tweapons\tlegendary_ocean')==1
for lang in ('ru_ru','en_us'):
    v=json.loads((a/f'lang/{lang}.json').read_text(encoding='utf-8'))
    for k in ('item.slavicmyths.sea_lord_crown','item.slavicmyths.seven_seas_staff','buyan.final.progress','advancements.slavicmyths.buyan_marine_master.title'): assert k in v
assert json.loads((d/'slavicmyths/advancement/buyan_marine_master.json').read_text(encoding='utf-8'))['criteria']['complete']['trigger']=='minecraft:impossible'
print('Buyan final static resource checks passed')
