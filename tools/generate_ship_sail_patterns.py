"""Original monochrome pixel masks for ship sails; no external artwork."""
from pathlib import Path
from PIL import Image, ImageDraw
import json, math
ROOT=Path(__file__).resolve().parents[1]/"src/main/resources"
PATTERNS=[("sun","Солнце","Sun"),("moon","Луна","Moon"),("star","Звезда","Star"),("perun","Молния Перуна","Perun thunderbolt"),("bear_paw","Медвежья лапа","Bear paw"),("wolf","Волк","Wolf"),("raven","Ворон","Raven"),("falcon","Сокол","Falcon"),("dragon","Дракон","Dragon"),("serpent","Змей","Serpent"),("horse","Конь","Horse"),("sword","Меч","Sword"),("axe","Топор","Axe"),("shield","Щит","Shield"),("anchor","Якорь","Anchor"),("waves","Морские волны","Sea waves"),("mountains","Горы","Mountains"),("life_tree","Древо жизни","Tree of life"),("border","Геометрическая кайма","Geometric border"),("ornament","Славянский геометрический орнамент","Slavic geometric ornament")]
def mask(name):
 im=Image.new("RGBA",(20,40));d=ImageDraw.Draw(im);w=(255,255,255,255)
 def poly(points):d.polygon(points,fill=w)
 def line(points,width=2):d.line(points,fill=w,width=width)
 if name=="sun":
  d.ellipse((5,15,14,24),fill=w)
  for i in range(8):
   a=i*math.pi/4;line([(round(9.5+7*math.cos(a)),round(19.5+7*math.sin(a))),(round(9.5+10*math.cos(a)),round(19.5+10*math.sin(a)))])
 elif name=="moon":
  d.ellipse((3,9,17,30),fill=w);d.ellipse((8,7,20,27),fill=(0,0,0,0))
 elif name=="star":
  poly([(round(9.5+(9 if i%2==0 else 4)*math.sin(i*math.pi/5)),round(20-(12 if i%2==0 else 5)*math.cos(i*math.pi/5))) for i in range(10)])
 elif name=="perun":poly([(11,5),(3,21),(9,21),(6,35),(17,16),(11,16),(15,5)])
 elif name=="bear_paw":
  poly([(5,22),(8,18),(12,18),(16,24),(15,29),(11,30),(5,28),(4,25)])
  for box in [(1,14,5,20),(5,9,9,16),(10,9,14,16),(15,14,19,20)]:d.ellipse(box,fill=w)
 elif name=="wolf":poly([(2,8),(8,13),(12,13),(18,8),(17,24),(13,29),(10,33),(7,29),(3,24)]);d.polygon([(5,19),(8,20),(6,22)],fill=(0,0,0,0));d.polygon([(15,19),(12,20),(14,22)],fill=(0,0,0,0))
 elif name=="raven":
  poly([(1,14),(7,17),(10,12),(13,13),(18,17),(13,18),(12,25),(16,30),(10,28),(5,32),(7,24),(3,20)]);line([(3,12),(7,20)],3)
 elif name=="falcon":
  poly([(0,10),(7,17),(9,14),(11,14),(13,17),(19,10),(17,22),(12,24),(14,32),(10,29),(6,32),(8,24),(3,22)])
 elif name=="dragon":
  poly([(2,10),(8,15),(9,8),(13,11),(18,10),(16,17),(12,18),(14,24),(11,29),(5,32),(1,29),(7,28),(9,24),(7,20),(2,23),(4,17)]);line([(12,20),(18,24),(16,27)])
 elif name=="serpent":
  line([(16,9),(10,7),(4,13),(5,18),(14,22),(15,28),(8,33),(3,31)],4);poly([(13,7),(18,7),(17,13),(12,12)])
 elif name=="horse":
  poly([(7,7),(10,12),(14,10),(18,17),(15,21),(11,18),(10,24),(15,32),(3,32),(5,24),(5,16),(7,12)]);line([(4,15),(2,25)])
 elif name=="sword":
  poly([(10,5),(13,10),(11,25),(8,25),(7,10)]);line([(3,25),(16,25)],3);line([(10,26),(10,33)],3);d.rectangle((7,33,12,35),fill=w)
 elif name=="axe":
  line([(11,8),(7,34)],3);poly([(10,11),(17,8),(19,14),(17,21),(9,17),(3,20),(1,14),(4,10)])
 elif name=="shield":
  poly([(2,10),(10,7),(18,10),(17,25),(10,33),(3,25)]);d.polygon([(5,13),(10,11),(15,13),(14,23),(10,28),(6,23)],fill=(0,0,0,0));line([(10,12),(10,26)])
 elif name=="anchor":
  d.ellipse((7,6,12,11),outline=w,width=2);line([(10,10),(10,31)],3);line([(4,17),(16,17)]);line([(1,24),(4,29),(10,33),(16,29),(19,24)],3);poly([(0,22),(5,24),(1,27)]);poly([(19,22),(14,24),(18,27)])
 elif name=="waves":
  for y in [12,20,28]:line([(0,y+3),(4,y),(9,y+3),(14,y),(19,y+3)],3)
 elif name=="mountains":poly([(0,29),(6,13),(10,22),(14,10),(19,29)]);d.polygon([(4,20),(6,15),(8,20)],fill=(0,0,0,0));d.polygon([(12,18),(14,12),(16,18)],fill=(0,0,0,0))
 elif name=="life_tree":
  line([(10,12),(10,31)],3)
  for y in [12,18,24]:line([(2,y-3),(5,y+2),(10,y+5),(15,y+2),(18,y-3)])
  line([(3,35),(10,29),(17,35)])
 elif name=="border":
  for y in range(2,38,6):
   for x in [2,17]:poly([(x,y),(x+2,y+2),(x,y+4),(x-2,y+2)])
  line([(4,2),(15,2)]);line([(4,37),(15,37)])
 elif name=="ornament":
  for y in [7,20,33]:
   poly([(10,y-6),(17,y),(10,y+6),(3,y)]);d.polygon([(10,y-3),(13,y),(10,y+3),(7,y)],fill=(0,0,0,0))
 return im
for key,ru,en in PATTERNS:
 name="sail_"+key
 data=ROOT/"data/slavicmyths/banner_pattern"/(name+".json");data.parent.mkdir(parents=True,exist_ok=True);data.write_text(json.dumps({"asset_id":"slavicmyths:"+name,"translation_key":"block.slavicmyths.banner."+name}),encoding="utf-8")
 texture=Image.new("RGBA",(64,64));texture.paste(mask(key),(1,1))
 for folder in ["banner","shield"]:
  path=ROOT/("assets/slavicmyths/textures/entity/"+folder)/(name+".png");path.parent.mkdir(parents=True,exist_ok=True);texture.save(path)
for lang,index in [("ru_ru",1),("en_us",2)]:
 path=ROOT/"assets/slavicmyths/lang"/(lang+".json");data=json.loads(path.read_text(encoding="utf-8"));
 for row in PATTERNS:
  prefix="block.slavicmyths.banner.sail_"+row[0];data[prefix]=row[index]
  for color in ["white","orange","magenta","light_blue","yellow","lime","pink","gray","light_gray","cyan","purple","blue","brown","green","red","black"]:data[prefix+"."+color]=row[index]
 path.write_text(json.dumps(data,ensure_ascii=False,indent=2)+"\n",encoding="utf-8")
print("Generated 20 original sail patterns")
