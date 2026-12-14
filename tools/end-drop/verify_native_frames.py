from pathlib import Path
import json
from PIL import Image,ImageDraw
R=Path(__file__).resolve().parents[2]
O=R/"build/end-drop-native"
data=json.loads((O/"finished.json").read_text())
assert data["result"]=="CAPTURE_COMPLETE_NOT_VISUAL_ACCEPTANCE",data.get("failure")
frames=data["frames"]
assert len(frames)==data["expected"]==82,len(frames)
assert len({r["file"] for r in frames})==82
for row in frames:
    with Image.open(O/row["file"]) as image:
        assert image.width>=800 and image.height>=600
        image.verify()
rows=[r for r in frames if r["form"]<0 and r["item"]!="academy_arsenal_ring"]
ids=list(dict.fromkeys(r["item"] for r in rows));assert len(ids)==17
for batch in range(0,len(ids),6):
    part=ids[batch:batch+6];sheet=Image.new("RGB",(4*320, len(part)*220),(28,29,33));d=ImageDraw.Draw(sheet)
    for i,id in enumerate(part):
        group=[r for r in rows if r["item"]==id];assert len(group)==4
        for j,r in enumerate(group):
            with Image.open(O/r["file"]) as im:
                im.thumbnail((320,200));sheet.paste(im,(j*320,i*220+18))
            d.text((j*320+4,i*220+2),id+" "+("L" if r["offhand"] else "R")+" "+("1st" if "FIRST" in r["camera"] else "3rd"),fill="white")
    sheet.save(O/f"contact-{batch//6+1}.png")
ring=[r for r in frames if r["item"]=="academy_arsenal_ring"]
sheet=Image.new("RGB",(2*480,7*320),(28,29,33));d=ImageDraw.Draw(sheet)
for i,r in enumerate(ring):
    with Image.open(O/r["file"]) as im:
        im.thumbnail((480,300));sheet.paste(im,(i%2*480,i//2*320+20))
    d.text((i%2*480+4,i//2*320+3),r["file"],fill="white")
sheet.save(O/"contact-ring.png")
print("82 real client frames captured; visual human inspection remains required")
