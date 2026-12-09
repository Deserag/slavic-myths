"""Deterministic guard atlas and recolors of existing silver sword/spear and marine trident geometry."""
import sys, json, random
from pathlib import Path
from PIL import Image, ImageDraw
ROOT=Path(__file__).resolve().parents[2]
SRC=ROOT/'src/main/resources/assets/slavicmyths'
OUT=Path(sys.argv[1])/'assets/slavicmyths'
def save_img(img,path):
    path.parent.mkdir(parents=True,exist_ok=True)
    img.save(path)
def save_json(data,path):
    path.parent.mkdir(parents=True,exist_ok=True)
    path.write_text(json.dumps(data,ensure_ascii=False,indent=2)+'\n',encoding='utf-8')
def shade(rgb,n):
    return tuple(max(0,min(255,c+n)) for c in rgb)+(255,)
rng=random.Random(572)
skin=(225,185,173)
ivory=(229,221,238)
gold=(219,167,77)
purple=(116,75,169)
hair=(194,173,210)
dark=(65,41,106)
im=Image.new('RGBA',(256,256),(0,0,0,0))
d=ImageDraw.Draw(im)
# Standard humanoid base UVs (head, including face).
for y in range(16):
    for x in range(32):
        im.putpixel((x,y),shade(skin,rng.randint(-6,6)))
d.rectangle((8,8,15,9),fill=hair)
d.point((8,10),fill=hair);d.point((15,10),fill=hair)
for x in (9,10,13,14): d.point((x,11),fill=(59,37,77,255))
for x in (9,13): d.point((x,12),fill=(255,242,171,255))
for x in (10,14): d.point((x,12),fill=(236,173,64,255))
d.line((11,14,12,14),fill=(161,107,116,255))
# Extra geometry uses authored material atlas cells. Subtle cloth grain, feather barbs, gold edge highlights.
for i,base in enumerate((ivory,gold,purple,hair,skin,dark)):
    u=64+i*32
    for v in range(0,128,32):
        for y in range(v,v+32):
            for x in range(u,u+32):
                n=rng.randint(-6,6)
                if i==1:n+=9 if (x+y)%7==0 else -4 if x%5==0 else 0
                elif v>=64:n+=8 if x%4==0 else -6 if x%4==3 else 0
                elif i in (0,2,3):n+=4 if (x+y)%4==0 else -2
                im.putpixel((x,y),shade(base,n))
save_img(im,OUT/'textures/entity/sirin_guard.png')
def recolor(source,dest):
    model=json.loads((SRC/f'models/item/{source}.json').read_text(encoding='utf-8'))
    model['textures']={k:f'slavicmyths:item/{dest}' for k in model['textures']}
    save_json(model,OUT/f'models/item/{dest}.json')
    original=Image.open(SRC/f'textures/item/{source}.png').convert('RGBA')
    out=Image.new('RGBA',original.size)
    # The original models use 4x4 material swatches within a 16x16 UV layout.
    # Preserve the source shading and alpha, replace base material hue only.
    for y in range(original.height):
        for x in range(original.width):
            rr,gg,bb,aa=original.getpixel((x,y))
            u=x*16//original.width;v=y*16//original.height
            cell=(u//4,v//4)
            if cell in ((0,3),(3,0),(3,1)): target=gold
            elif cell in ((1,0),(1,1),(0,0)):target=purple
            elif cell in ((2,2),(2,3)):target=dark
            else:target=ivory
            n=round(((rr+gg+bb)/3-128)*.22)
            out.putpixel((x,y),shade(target,n)[:3]+(aa,))
    save_img(out,OUT/f'textures/item/{dest}.png')
recolor('silver_sword','sirin_guard_sword')
recolor('silver_spear','sirin_guard_spear')
# Pharaohka's existing MarineWeaponModels.trident() geometry: preserve each cuboid,
# translate the authored centered voxel axes into item JSON, apply one uniform scale.
elements=[]
def box(col,x,y,z,w,h,d):
    scale=.65
    a=[8+x*scale,8-(y+h)*scale,8+z*scale]
    b=[8+(x+w)*scale,8-y*scale,8+(z+d)*scale]
    uv=[col*4,0,col*4+4,4]
    elements.append({'from':[round(t,4) for t in a],'to':[round(t,4) for t in b],
        'faces':{f:{'texture':'#body','uv':uv} for f in ('north','south','east','west','up','down')}})
# Navy -> purple; bronze -> gold; teal -> ivory; light -> lavender.
box(0,-1,-14,-1,2,30,2)
for y in range(-12,15,7):box(1,-1.4,y,-1.4,2.8,1,2.8)
box(1,-4,-15,-2,8,3,4)
for s in (-1,1):
    box(2,-8 if s<0 else 5,-22,-1.2,3,8,2.4)
    box(3,-7 if s<0 else 6,-26,-.8,1.5,4,1.6)
    box(2,-6 if s<0 else 2,-17,-1.2,4,3,2.4)
box(2,-1.7,-29,-1.2,3.4,15,2.4)
box(3,-.7,-32,-.7,1.4,4,1.4)
box(3,-2,-15,-2.4,4,3,1)
trident=json.loads((SRC/'models/item/pharaohka_trident.json').read_text(encoding='utf-8'))
trident.pop('parent',None);trident['textures']={'body':'slavicmyths:item/sirin_guard_trident','particle':'slavicmyths:item/sirin_guard_trident'}
# Ordinary item baked model, matching the silver spear's held orientation.
trident['display']=json.loads((SRC/'models/item/silver_spear.json').read_text(encoding='utf-8'))['display']
trident['elements']=elements
save_json(trident,OUT/'models/item/sirin_guard_trident.json')
t=Image.new('RGBA',(16,16));colors=(purple,gold,ivory,hair)
for y in range(16):
    for x in range(16):t.putpixel((x,y),shade(colors[x//4],rng.randint(-8,8)))
save_img(t,OUT/'textures/item/sirin_guard_trident.png')
save_json({'parent':'minecraft:item/template_spawn_egg'},OUT/'models/item/sirin_guard_spawn_egg.json')
print('SIRIN_GUARD_ASSETS_PASS: one egg, three reused weapon meshes, one 256px guard atlas')
