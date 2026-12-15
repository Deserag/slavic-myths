"""Source-only check for #602 G02. No game launch."""
from pathlib import Path
import hashlib,json
from PIL import Image
R=Path(__file__).resolve().parents[1]
rows=json.loads((R/'tools/rune-art-g02/manifest.json').read_text(encoding='utf-8'))
assert {r['id'] for r in rows}=={'rune_'+x for x in ('thunder','forest','midday','shadow','protection','life')}
assert len(rows)==6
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
assert len(pixels)==len(masks)==6
print('G02 source checks PASS: 6 unique rune icons, silhouettes, dimensions, alpha, masters and model links')
