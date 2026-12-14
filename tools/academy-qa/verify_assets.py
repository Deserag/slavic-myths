from pathlib import Path
import re, json, hashlib
from PIL import Image
root=Path(__file__).resolve().parents[2]
src=root/"src/main/java/org/slavicmyths"
assets=root/"src/main/resources/assets/slavicmyths"
mode=(src/"content/weapons/academy/AcademyRewardMode.java").read_text(encoding="utf-8")
rows=re.findall(r'(?m)^\s*[A-Z]+\("([^"]+)", new String\[\]\{([^}]+)\}',mode)
assert len(rows)==13
icons=[i for _,row in rows for i in re.findall(r'"([^"]+)"',row)]
assert len(icons)==52 and len(set(icons))==51 and icons.count("armor_switch")==2
hud=(src/"client/WeaponSkillHud.java").read_text(encoding="utf-8")
order=re.findall(r'"([^"]+)"',re.search(r'ACADEMY_ICONS=java.util.List.of\((.*?)\);',hud).group(1))
assert order==sorted(set(icons)|{"armor_creator_swarm","armor_devourer_infection"})
atlas=assets/"textures/gui/weapon_skills/academy_atlas.png"
raw=atlas.read_bytes()
assert hashlib.sha1(b"blob "+str(len(raw)).encode()+b"\0"+raw).hexdigest()=="d5cefedfd65f2e74983eba9f50b58fb726c085e6","approved atlas changed"
with Image.open(atlas) as image:
 image=image.convert("RGBA")
 assert image.size==(256,224)
 tiles=[]
 for i,icon in enumerate(order):
  x,y=i%8*32,i//8*32
  tile=image.crop((x,y,x+32,y+32))
  assert tile.getchannel("A").getbbox(),icon
  tiles.append(tile.tobytes())
 assert len(set(tiles))==53
ids=set(i for i,_ in rows)-{"academy_primordial_set"}
ids.update("academy_primordial_"+x for x in ["helmet","chestplate","leggings","boots"])
assert len(ids)==10
models=[assets/"models/item"/(i+".json") for i in ids]+list((assets/"models/item/academy").glob("ring_*.json"))
assert len(models)==16
for model in models:
 data=json.loads(model.read_text(encoding="utf-8"))
 if model.stem.startswith("academy_primordial_"):
  assert data.get("parent")=="minecraft:item/generated",model
  assert data["textures"]["layer0"]=="slavicmyths:item/"+model.stem,model
  with Image.open(assets/"textures/item"/(model.stem+".png")) as im:
   assert im.size==(32,32) and im.convert("RGBA").getchannel("A").getbbox(),model
 else:
  assert data["loader"]=="neoforge:separate_transforms",model
  held=assets/"models"/(data["base"]["parent"].split(":",1)[1]+".json")
  assert json.loads(held.read_text(encoding="utf-8")).get("elements"),held
  gui=data["perspectives"]["gui"]
  assert gui["parent"]=="minecraft:item/generated",model
  with Image.open(assets/"textures"/(gui["textures"]["layer0"].split(":",1)[1]+".png")) as im:
   assert im.size==(32,32) and im.convert("RGBA").getchannel("A").getbbox(),model
for form in ["creator","devourer"]:
 json.loads((assets/"academy"/("armor_"+form+"_rig.json")).read_text(encoding="utf-8"))
 for layer in [1,2]:
  with Image.open(assets/"textures/armor/academy"/(form+"_layer_"+str(layer)+".png")) as im: im.verify()
for lang in ["ru_ru","en_us"]:
 data=json.loads((assets/"lang"/(lang+".json")).read_text(encoding="utf-8"))
 data.update(json.loads((assets.parent/"slavicmyths_end_drop/lang"/(lang+".json")).read_text(encoding="utf-8")))
 for icon in icons:
  key="skill.slavicmyths.academy."+icon
  assert data.get(key) and data.get(key+".desc"),(lang,key)
 for item in ids: assert data.get("item.slavicmyths."+item),(lang,item)
print("Academy assets PASS: 16 item models, 2 armor rigs, 4 armor textures, 53 exact approved icons, 2 locales")
