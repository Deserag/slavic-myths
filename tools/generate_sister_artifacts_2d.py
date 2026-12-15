#!/usr/bin/env python3
"""Authored 32px G07 pixel masters. Five bases; every unique 0..3 sister set.
No AI artwork, external images, dynamic textures, Java or third-party assets.
"""
import argparse
import itertools
import json
import math
from pathlib import Path
from PIL import Image, ImageDraw, ImageFont

SIZE=32
NAMES=("sisters_ring","sisters_necklace","sisters_belt","sisters_crown","sisters_brooch")
SISTERS=("tryaseya","gneteya","ledeya","agneya","neveya","lomeya")
SOURCE=json.loads((Path(__file__).resolve().parent/"accessory-art-g07"/"sister-pixel-masters.json").read_text(encoding="utf-8"))
assert SOURCE["size"] == SIZE
assert tuple(SOURCE["bases"]) == NAMES
assert tuple(gem["key"] for gem in SOURCE["gems"]) == SISTERS

def rgba(value):
    return tuple(int(value[i:i+2],16) for i in (0,2,4))+(255,)

def draw_base(name):
    rows=SOURCE["bases"][name]
    assert len(rows)==SIZE and all(len(row)==SIZE for row in rows),name
    palette={k:rgba(v) for k,v in SOURCE["palette"].items()}
    palette["."]=(0,0,0,0)
    im=Image.new("RGBA",(SIZE,SIZE))
    im.putdata([palette[c] for row in rows for c in row])
    return im

def awaken(base,name,ids):
    im=base.copy()
    gems={gem["key"]:gem for gem in SOURCE["gems"]}
    for index,key in enumerate(ids):
        x,y=SOURCE["mounts"][name][index]
        gem=gems[key]
        for j,row in enumerate(gem["pattern"]):
            for i,c in enumerate(row):
                if c!=".":
                    im.putpixel((x+i-2,y+j-2),rgba(gem["colors"][int(c)]))
    return im

def masks():return [i for i in range(1<<len(SISTERS)) if i.bit_count()<=3]

def produce(root,check=False):
    asset=root/"src/main/resources/assets/slavicmyths"
    tex=asset/"textures/item/sisters_artifacts";models=asset/"models/item"
    tex.mkdir(parents=True,exist_ok=True);models.mkdir(parents=True,exist_ok=True)
    entries=[];changed=[]
    for name in NAMES:
        base=draw_base(name)
        model={"parent":"minecraft:item/generated","textures":{"layer0":f"slavicmyths:item/sisters_artifacts/{name}_00"},"overrides":[]}
        for mask in masks():
            ids=tuple(s for i,s in enumerate(SISTERS) if mask & (1<<i))
            suffix=f"{mask:02x}"
            im=awaken(base,name,ids)
            image_path=tex/f"{name}_{suffix}.png"
            if check:
                if not image_path.is_file() or Image.open(image_path).convert("RGBA").tobytes()!=im.tobytes():changed.append(str(image_path))
            else:
                im.save(image_path,optimize=True)
            if mask:
                model["overrides"].append({"predicate":{"slavicmyths:sisters_visual":float(mask)},"model":f"slavicmyths:item/sisters_artifacts/{name}_{suffix}"})
                variant_path=models/"sisters_artifacts"/f"{name}_{suffix}.json"
                variant={"parent":"minecraft:item/generated","textures":{"layer0":f"slavicmyths:item/sisters_artifacts/{name}_{suffix}"}}
                entries.append((variant_path,variant))
        entries.append((models/f"{name}.json",model))
    for p,data in entries:
        s=json.dumps(data,ensure_ascii=False,indent=2)+"\n"
        if check:
            if not p.is_file() or p.read_text(encoding="utf8")!=s:changed.append(str(p))
        else:
            p.parent.mkdir(parents=True,exist_ok=True);p.write_text(s,encoding="utf8")
    assert len(masks())==42
    if changed:raise SystemExit("Outdated/missing sister artifact resources:\n"+"\n".join(changed[:15])+f"\n({len(changed)} differences)")
    print(f"Sister relics 2D: {len(NAMES)} unique sprites, {len(masks())} variants/item, {len(entries)} JSON models, {'PASS' if check else 'generated'}")

def preview(root):
    names_ru=("Кольцо", "Ожерелье", "Пояс", "Венец", "Брошь")
    widths=[300,300,300,300,300]
    w=1480;h=1100;out=Image.new("RGB",(w,h),"#161924");d=ImageDraw.Draw(out)
    fontpath="/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf"
    fbpath="/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf"
    try:
        f=lambda sz,b=False:ImageFont.truetype(fbpath if b else fontpath,sz)
    except OSError:
        f=lambda sz,b=False:ImageFont.load_default()
    d.text((34,18),"АРТЕФАКТЫ ШЕСТИ СЕСТЁР  |  ПЛОСКИЕ ИГРОВЫЕ СПРАЙТЫ",font=f(28,True),fill="#e9d3aa")
    d.text((34,60),"Реальные игровые PNG 32×32 — не AI-арт и не скриншот клиента",font=f(17),fill="#a9abb7")
    for j,n in enumerate(NAMES):
        y=108+j*192
        d.rounded_rectangle((25,y,1455,y+182),radius=10,fill="#262734",outline="#4e4951",width=2)
        d.text((44,y+25),names_ru[j],font=f(27,True),fill="#f1dfb5")
        masks_to_show=(0,1,8,4,1+8+16)
        for i,mask in enumerate(masks_to_show):
            path=root/"src/main/resources/assets/slavicmyths/textures/item/sisters_artifacts"/f"{n}_{mask:02x}.png"
            sprite=Image.open(path).convert("RGBA")
            x=292+i*224
            d.rectangle((x,y+8,x+164,y+168),fill="#4d4e57",outline="#8f8b88",width=3)
            size=128
            zoom=sprite.resize((size,size),Image.Resampling.NEAREST)
            out.paste(zoom,(x+18,y+22),zoom)
            label=("Без сил","Трясея","Агнея","Ледея","3 силы")[i]
            d.text((x+30,y+148),label,font=f(16),fill="#dad5d1")
    outpath=root/"build/sisters-artifact-25-previews/inventory-sprites-32.png"
    outpath.parent.mkdir(parents=True,exist_ok=True);out.save(outpath)
    # Actual 16px Minecraft inventory-scale sampling; 32px upscale adjacent for comparison.
    inv=Image.new("RGB",(1040,380),"#22232b");di=ImageDraw.Draw(inv)
    di.text((16,12),"ПРОВЕРКА МАСШТАБА ИНВЕНТАРЯ · 16×16 игровых пикселей",font=f(21,True),fill="#ead8b6")
    for j,n in enumerate(NAMES):
        for k,mask in enumerate((0,1+8+16)):
            tex=root/"src/main/resources/assets/slavicmyths/textures/item/sisters_artifacts"/f"{n}_{mask:02x}.png"
            icon=Image.open(tex).convert("RGBA").resize((16,16),Image.Resampling.NEAREST)
            px=34+j*197+k*84;py=95
            di.rectangle((px,py,px+58,py+58),fill="#84858c",outline="#393a41",width=3)
            up=icon.resize((48,48),Image.Resampling.NEAREST);inv.paste(up,(px+5,py+5),up)
            di.text((px,py+75),"0" if k==0 else "3",font=f(17),fill="#e1d8c8")
        di.text((25+j*197,210),names_ru[j],font=f(17),fill="#e3cca0")
    inv.save(root/"build/sisters-artifact-25-previews/inventory-scale-16.png")
    print(outpath)

if __name__=="__main__":
    p=argparse.ArgumentParser();p.add_argument("--root",type=Path,default=Path(__file__).resolve().parents[1]);p.add_argument("--check",action="store_true");p.add_argument("--preview",action="store_true")
    args=p.parse_args();produce(args.root,args.check)
    if args.preview:preview(args.root)