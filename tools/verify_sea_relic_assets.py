"""Static verification for the eight sea relic item families and 26 HUD skills."""
import json, struct, pathlib
root=pathlib.Path(__file__).resolve().parents[1]
a=root/'src/main/resources/assets/slavicmyths'
j=root/'src/main/java/org/slavicmyths/content/weapons/marine'
ids=['captain_sabre','dead_crew_hook','lost_soul_harpoon','lost_soul_lantern','fallen_oath','mor_abyss_hand','sunken_scepter','depth_devourer']
def jsonfile(p):return json.loads(p.read_text(encoding='utf-8'))
def size(p):
 data=p.read_bytes()
 assert data[:8]==b'\x89PNG\r\n\x1a\n',p
 return struct.unpack('>II',data[16:24])
ru=jsonfile(a/'lang/ru_ru.json');en=jsonfile(a/'lang/en_us.json')
for i in ids:
 m=jsonfile(a/'models/item'/f'{i}.json');held=jsonfile(a/'models/item'/f'{i}_held.json')
 assert m['loader']=='neoforge:separate_transforms' and m['base']['parent']==f'slavicmyths:item/{i}_held',i
 assert m['perspectives']['gui']['textures']['layer0']==f'slavicmyths:item/{i}',i
 assert size(a/'textures/item'/f'{i}.png')==(32,32),i
 assert set(held['display'])=={'firstperson_righthand','firstperson_lefthand','thirdperson_righthand','thirdperson_lefthand','ground','fixed'},i
 for e in held['elements']:
  assert all(-16<=x<y<=32 for x,y in zip(e['from'],e['to'])),i
  assert len(e['faces'])==6,i
 for l in [ru,en]:assert l.get('item.slavicmyths.'+i),i
assert size(a/'textures/item/sea_relic_materials.png')==(32,32)
assert size(a/'textures/gui/weapon_skills/sea_relic_atlas.png')==(128,64)
import re
abilities=re.findall(r'\b[A-Z_]+\(SeaRelicSpec\.([A-Z_]+),WeaponActionSpec\.([A-Z_]+),"([a-z_]+)",(\d+)\)',(j/'SeaRelicAbility.java').read_text())
assert len(abilities)==26
assert len({(w,act) for w,act,_,_ in abilities})==26
assert len({i for _,_,i,_ in abilities})==26
for _,_,id,_ in abilities:
 for l in [ru,en]:
  assert l.get('sea_relic.skill.'+id) and l.get('sea_relic.skill.'+id+'.desc')
print('Static sea relic asset/metadata checks passed: 8 item IDs, 16 models, 26 skill slots. Not a game test.')
