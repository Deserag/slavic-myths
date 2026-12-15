"""Source-only check for #602 G04; no game launch."""
from pathlib import Path
import hashlib,json
from PIL import Image
R=Path(__file__).resolve().parents[1]
rows=json.loads((R/'tools/rune-art-g04/manifest.json').read_text(encoding='utf-8'))
assert len(rows)==7 and {r['logical'] for r in rows}=={'floating_weapon','flight','rare_protection','death','berserker','sacrifice','ominous_aura'}
pixels=set();masks=set()
for r in rows:
 p=R/r['production'];b=p.read_bytes()
 assert hashlib.sha1(b'blob '+str(len(b)).encode()+b'\0'+b).hexdigest()==r['blob_sha']
 assert b==(R/r['source']).read_bytes()
 with Image.open(p) as im:
  im=im.convert('RGBA');a=im.getchannel('A')
  assert im.size==(32,32) and set(a.getdata())=={0,255}
  pixels.add(im.tobytes());masks.add(a.tobytes())
 m=json.loads((R/f"src/main/resources/assets/slavicmyths/models/item/{r['id']}.json").read_text(encoding='utf-8'))
 assert m['parent']=='minecraft:item/generated' and m['textures']['layer0']==f"slavicmyths:item/{r['id']}"
assert len(pixels)==len(masks)==7
print('G04 source checks PASS: 7 distinct icons and silhouettes, dimensions, alpha, masters and model links')
