"""Source-only check for #602 G03; no game launch."""
from pathlib import Path
import hashlib,json
from PIL import Image
R=Path(__file__).resolve().parents[1]
rows=json.loads((R/'tools/rune-art-g03/manifest.json').read_text(encoding='utf-8'))
assert len(rows)==3 and {r['id'] for r in rows}=={'mining_rune_1','mining_rune_2','fortune_rune_1'}
pixels=set()
for r in rows:
 p=R/r['production'];b=p.read_bytes()
 assert hashlib.sha1(b'blob '+str(len(b)).encode()+b'\0'+b).hexdigest()==r['blob_sha']
 assert b==(R/r['source']).read_bytes()
 with Image.open(p) as im:
  im=im.convert('RGBA')
  assert im.size==(32,32) and set(im.getchannel('A').getdata())=={0,255}
  pixels.add(im.tobytes())
 m=json.loads((R/f"src/main/resources/assets/slavicmyths/models/item/{r['id']}.json").read_text(encoding='utf-8'))
 assert m['parent']=='minecraft:item/generated' and m['textures']['layer0']==f"slavicmyths:item/{r['id']}"
assert len(pixels)==3
print('G03 source checks PASS: 3 distinct icons, dimensions, alpha, masters and model links')
