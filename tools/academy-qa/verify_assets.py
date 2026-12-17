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
assert len(icons)==52 and len(set(icons))==46 and icons.count("armor_switch")==2 and icons.count("ring_switch")==6
hud=(src/"client/WeaponSkillHud.java").read_text(encoding="utf-8")
order=re.findall(r'"([^"]+)"',re.search(r'ACADEMY_ICONS=java.util.List.of\((.*?)\);',hud).group(1))
retired_ring_icons=["ring_dagger_dagger_combo","ring_sword_sword_sweep","ring_hammer_hammer_lift","ring_axe_axe_spin","ring_spear_spear_rush","ring_staff_staff_beam"]
assert order==sorted((set(icons)-{"ring_switch"})|set(retired_ring_icons)|{"armor_creator_swarm","armor_devourer_infection"})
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
# Worn geometry is a single fitted mesh with a hollow arm opening, not an icon laid over a cuff.
for item in ["academy_mentor_bracers","academy_alchemist_gauntlet","end_void_gauntlet","mor_abyss_hand","badlands_malachite_gauntlets","four_winds_fists"]:
 cuff=json.loads((assets/"models/item"/(item+"_cuff.json")).read_text())
 assert 24<=len(cuff["elements"])<=650
 assert set(cuff["textures"].values()) in ({"slavicmyths:item/academy_materials"},{"slavicmyths:item/academy/forged_materials"},{"slavicmyths:item/badlands_redesign/crafted_materials"},{"slavicmyths:item/desert_weapons/forged_desert_materials"}),item
 for el in cuff["elements"]:
  assert not (el["to"][1]>4.15 and el["from"][0]<10 and el["to"][0]>6 and el["from"][2]<10 and el["to"][2]>6),item
 assert max(el["to"][2] for el in cuff["elements"])<=11.4,item
worn_source=(src/"client/AcademyWornWeapons.java").read_text(encoding="utf-8")
compact=re.sub(r'\s+','',worn_source)
assert 'mesh(stack,id,"_held"' not in compact
assert 'mesh(stack,id,divClaws(stack)?"_held":"_cuff",pose,out,light)' in compact,"worn mesh must use cuffs except Div claws"
assert 'e.register(model(id,id.equals("div_claws")?"_held":"_cuff"))' in compact,"registered mesh suffix must match renderer"
assert 'IDS[divClaws(stack)?6:fourWinds(stack)?5:malachite(stack)?4:abyssHand(stack)?3:voidGauntlet(stack)?2:mentor?0:1]' in compact,"worn ID selection mismatch"
worn_ids=re.findall(r'"([^"]+)"',re.search(r'IDS=\{([^}]+)\}',compact).group(1))
assert worn_ids==["academy_mentor_bracers","academy_alchemist_gauntlet","end_void_gauntlet","mor_abyss_hand","badlands_malachite_gauntlets","four_winds_fists","div_claws"]
assert json.loads((assets/"models/item/div_claws_held.json").read_text())["elements"],"missing Div claws mesh"
anchor=json.loads((assets/"models/item/storm_anchor_held.json").read_text())
with Image.open(assets/"textures/item/marine_redesign/storm_anchor.png") as im:
 assert im.convert("RGBA").getchannel("A").getextrema()==(0,255)
assert len(anchor["elements"])>=12
assert any(all(e["from"][i]<=8<=e["to"][i] for i in range(3)) for e in anchor["elements"])
assert max(e["to"][0] for e in anchor["elements"])-min(e["from"][0] for e in anchor["elements"])>12
assert all(-16<=a<b<=32 for e in anchor["elements"] for a,b in zip(e["from"],e["to"]))
# A face may share its edge with a neighbour, but may never overlap another face in the same plane.
def check_coplanar(elements):
 dirs={"west":(0,0),"east":(0,1),"down":(1,0),"up":(1,1),"north":(2,0),"south":(2,1)}
 for i,a in enumerate(elements):
  for b in elements[i+1:]:
   for face,(axis,side) in dirs.items():
    if face not in a["faces"] or face not in b["faces"]: continue
    bound="to" if side else "from"
    if abs(a[bound][axis]-b[bound][axis])>1e-6: continue
    assert not all(min(a["to"][k],b["to"][k])-max(a["from"][k],b["from"][k])>1e-6 for k in range(3) if k!=axis), (face,a,b)
for item in ["academy_mentor_bracers","academy_alchemist_gauntlet","end_void_gauntlet","mor_abyss_hand","badlands_malachite_gauntlets","four_winds_fists"]:
 check_coplanar(json.loads((assets/"models/item"/(item+"_cuff.json")).read_text())["elements"])
check_coplanar(anchor["elements"])
check_coplanar(json.loads((assets/"models/item/morovoy_staff.json").read_text())["base"]["elements"])
for form in ["dagger","sword","hammer","axe","spear","staff"]:
 check_coplanar(json.loads((assets/"models/item"/("academy_arsenal_"+form+"_held.json")).read_text())["elements"])
print("Academy assets PASS: 16 item models, 2 armor rigs, 4 armor textures, 53 exact approved icons, 2 locales")
