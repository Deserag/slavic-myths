"""Guard equipment relocation against body, registry-resource and mixin wiring changes."""
import hashlib,json,re
from equipment_architecture_contract import canonical_source, normalize_names
from pathlib import Path
def digest(data):
 try:
  data.decode('utf8')
  if b'\0' not in data: data=data.replace(b'\r\n',b'\n')
 except UnicodeDecodeError: pass
 return hashlib.sha256(data).hexdigest()
root=Path(__file__).resolve().parents[2]
m=json.loads((root/'docs/refactoring/EQUIPMENT_RELOCATION_MANIFEST.json').read_text(encoding='utf8'))
java=root/'src/main/java'
inverse=sorted(((b,a) for a,b in m['classes'].items()),key=lambda x:-len(x[0]))
for old,new in m['classes'].items():
 p=java/(new.replace('.','/')+'.java')
 assert p.is_file(),new
 assert not (java/(old.replace('.','/')+'.java')).exists(),old
 s=canonical_source(p);s=normalize_names(s);body=s[s.index('public '):]
 for a,b in inverse:body=body.replace(a,b).replace(a.removeprefix('org.slavicmyths.'),b.removeprefix('org.slavicmyths.'))
 if old == 'org.slavicmyths.content.accessories.Accessories':
  body=body.replace('BaseAccessoryCatalog.SLOTS','Map.of("pool_ring","ring","bath_ward","charm","harvest_ring","ring",\n            "podvey_belt","belt","leshy_necklace","necklace","spark_ring","ring","gneteya_amulet","necklace")').replace('BaseAccessoryCatalog.IDS','List.of("pool_ring","bath_ward","harvest_ring","podvey_belt","leshy_necklace","spark_ring","gneteya_amulet")')
 if old == 'org.slavicmyths.content.armor.regional.RegionalArmor':
  for current, original in sorted(json.loads((root/'tools/refactoring/fixtures/regional-armor-extraction.json').read_text(encoding='utf8')),key=lambda pair:-len(pair[0])):
   body=body.replace(current,original)
 if old == 'org.slavicmyths.content.armor.marine.MarineArmor':
  for current, original in sorted(json.loads((root/'tools/refactoring/fixtures/marine-armor-extraction.json').read_text(encoding='utf8')),key=lambda pair:-len(pair[0])):
   body=body.replace(current,original)
 if old == 'org.slavicmyths.content.accessories.marine.MarineAccessoryEffects':
  for current, original in sorted(json.loads((root/'tools/refactoring/fixtures/marine-accessory-extraction.json').read_text(encoding='utf8')),key=lambda pair:-len(pair[0])):
   body=body.replace(current,original)
 if old.endswith('ZnakharJewelry'):body=body.replace('public static void register(', 'static void register(')
 assert body==m['bodies'][old].replace('\r\n','\n'),old+' body changed'
for p in (root/'src/main/resources').glob('*mixins.json'):
 cfg=json.loads(p.read_text(encoding='utf8'))
 for name in cfg.get('mixins',[])+cfg.get('client',[])+cfg.get('server',[]):
  target=cfg.get('package','')+'.'+name
  assert (java/(target.replace('.','/')+'.java')).is_file(),str(p)+': '+target
for rel,expected in m.get('resource_sha256',{}).items():
 assert digest((root/rel).read_bytes())==expected,rel
print(f"Equipment relocation PASS: {len(m['classes'])} class bodies, mixin targets and {len(m.get('resource_sha256',{}))} resource snapshots")
