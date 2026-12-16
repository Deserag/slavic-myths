import json
from pathlib import Path
from PIL import Image
A=Path('src/main/resources/assets/slavicmyths');M=A/'models/item'
ids=['desert_sword','desert_axe','desert_mace','desert_halberd','desert_scythe','scorpion_double_sting','stinger_dagger','sand_sling','desert_glass_blade','dune_mace','buried_hammer','hala_solar_staff','colony_scepter','four_winds_fists','lamya_weapon','quicksand_whip']
def read(id):return json.loads((M/f'{id}.json').read_text(encoding='utf-8'))
def held(v):
 b=v['base']
 return read(b['parent'].split('item/',1)[1]) if 'parent' in b else b
def check(b):
 assert b['elements']
 for e in b['elements']:
  assert all(-16<=a<z<=32 for a,z in zip(e['from'],e['to']))
  if 'rotation' in e:assert e['rotation']['angle'] in [-45,-22.5,0,22.5,45]
  for f in e['faces'].values():
   assert all(0<=v<=16 for v in f['uv'])
   assert f['texture'][1:] in b['textures']
 for side in ['righthand','lefthand']:
  for view in ['firstperson_','thirdperson_']:
   assert view+side in b['display']
 assert (A/('textures/'+b['textures']['m'].split(':')[1]+'.png')).is_file()
for id in ids:
 v=read(id);b=held(v);check(b)
 assert b==read(id+'_held'),id
 assert v['perspectives']['gui']['parent']=='minecraft:item/generated',id
 for lang in ['ru_ru','en_us']:assert 'item.slavicmyths.'+id in json.loads((A/f'lang/{lang}.json').read_text(encoding='utf-8'))
 icon=Image.open(A/f'textures/item/desert_weapons/{id}.png');assert icon.size==(32,32) and icon.getbbox(),id
bow=[]
for s in ['', '_pulling_0','_pulling_1','_pulling_2']:
 v=read('mirage_bow'+s);b=held(v);check(b);bow.append(b['elements'])
 assert b['display']['firstperson_righthand']['rotation']==[0,-90,0],s
 assert b['display']['firstperson_lefthand']['rotation']==[0,90,0],s
assert len({json.dumps(x,sort_keys=True) for x in bow})==4
assert len(read('mirage_bow')['overrides'])==3
whip=read('quicksand_whip');assert len(whip['overrides'])==7
poses=[]
for i,o in enumerate(whip['overrides']):
 assert abs(o['predicate']['slavicmyths:quicksand_whip_pose']-i/6)<1e-6
 v=read(o['model'].split('item/',1)[1]);b=held(v);check(b);poses.append(b['elements'])
 assert v['perspectives']['gui']==whip['perspectives']['gui']
assert len({json.dumps(x,sort_keys=True) for x in poses})==7
atlas=Image.open(A/'textures/gui/weapon_skills/desert_atlas.png');assert atlas.size==(128,64)
tiles=[atlas.crop((i%8*16,i//8*16,i%8*16+16,i//8*16+16)).tobytes() for i in range(29)];assert len(set(tiles))==29
print('PASS: 16 native held models, 4 bow states, 7 whip poses, 29 unique skill tiles and translations')
