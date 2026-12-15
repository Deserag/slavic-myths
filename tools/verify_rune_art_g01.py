"""Source-only check for #602 G01. No build or runtime."""
from pathlib import Path
import hashlib,json
from PIL import Image
R=Path(__file__).resolve().parents[1]
rows=json.loads((R/'tools/rune-art-g01/manifest.json').read_text(encoding='utf-8'))
assert len(rows)==len({r['id'] for r in rows})==28
spec={x['id']:x['size'] for x in json.loads((R/'tools/runes102_spec.json').read_text(encoding='utf-8'))}
assert set(spec)=={r['id'] for r in rows}
sprites=set()
for r in rows:
 id=r['id'];p=R/r['production'];b=p.read_bytes()
 assert hashlib.sha1(b'blob '+str(len(b)).encode()+b'\0'+b).hexdigest()==r['blob_sha'],id
 assert b==(R/r['source']).read_bytes(),id
 with Image.open(p) as im:
  im=im.convert('RGBA')
  assert im.size==(spec[id],)*2 and set(im.getchannel('A').getdata())=={0,255},id
  assert im.tobytes() not in sprites,id
  sprites.add(im.tobytes())
 model=json.loads((R/f'src/main/resources/assets/slavicmyths/models/item/{id}.json').read_text(encoding='utf-8'))
 assert model['textures']['layer0']==f'slavicmyths:item/{id}' and model['parent']=='minecraft:item/generated',id
 if id.startswith(('rune_miner_','rune_excavator_','rune_farmer_','rune_lumberjack_')):
  assert b==(R/f'tools/tool-runes-art/{id}.png').read_bytes(),id
 if id in {'blank_rune_4','rune_unbreakable_iv','rune_perun_rage_iv','rune_forest_spirit_iv','rune_mastery_iv'}:
  assert b==(R/f'tools/runes-craft-art/{id}.png').read_bytes(),id
print('G01 source checks PASS: 28 unique rune icons, dimensions, alpha, model links, masters')
