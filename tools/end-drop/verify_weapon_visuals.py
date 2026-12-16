"""Source QA for actual committed resources; does not claim native visual acceptance."""
from pathlib import Path
import math,json
from PIL import Image
R=Path(__file__).resolve().parents[2]
A=R/"src/main/resources/assets/slavicmyths"
P=R/"tools/end-drop"
manifest=json.loads((P/"weapon_visual_manifest.json").read_text())
contexts=("firstperson_righthand","firstperson_lefthand","thirdperson_righthand","thirdperson_lefthand")
def model(id):return json.loads((A/"models/item"/(id+".json")).read_text())
def corners(e):
    for x in (e["from"][0],e["to"][0]):
        for y in (e["from"][1],e["to"][1]):
            for z in (e["from"][2],e["to"][2]):
                if "rotation" in e:
                    r=e["rotation"]; assert r["axis"]=="z" and r["origin"]==[8,8,8]
                    c=math.cos(math.radians(r["angle"]));s=math.sin(math.radians(r["angle"]))
                    x1=8+(x-8)*c-(y-8)*s;y1=8+(x-8)*s+(y-8)*c
                    yield (x1,y1,z)
                else:yield(x,y,z)
def grips(m):
    assert all(c in m["display"] for c in contexts)
    for a,b in (contexts[:2],contexts[2:]):
        x,y=m["display"][a],m["display"][b]
        assert x["scale"]==y["scale"] and x["translation"]==y["translation"],(a,b)
        assert x["rotation"]==[y["rotation"][0],-y["rotation"][1],-y["rotation"][2]],(a,b)
        assert 0<min(x["scale"])<=4
    assert any(all(e["from"][i]<=8<=e["to"][i] for i in range(3)) for e in m["elements"]),"grip not in geometry"
assert len(manifest)==18 and len({r["id"] for r in manifest})==18
manual={"end_kladenets","end_watcher_lantern","end_primordial_bone","end_whale_resonator","academy_archive_quill","end_world_eye","end_oblivion_chain","end_living_star_chalice","end_sphere_choir","end_rift_rings","end_void_gauntlet","end_heaven_wing","academy_dream_grimoire","academy_reality_tome","end_dream_grimoire"}
def validate_manual(m):
    assert all(c in m["display"] for c in contexts)
    assert m["elements"]
    for e in m["elements"]:
        assert all(-16<=lo<hi<=32 for lo,hi in zip(e["from"],e["to"]))
        for f in e["faces"].values():
            assert all(0<=v<=16 for v in f["uv"])
            assert f["texture"][1:] in m["textures"]
    for c in contexts:
        assert all(0<v<=4 for v in m["display"][c]["scale"])
sprites=set()
for r in manifest:
    id=r["id"];wrapper=model(id);held=model(id+"_held")
    assert wrapper["loader"]=="neoforge:separate_transforms"
    assert wrapper["base"]["parent"]=="slavicmyths:item/"+id+"_held"
    assert wrapper["perspectives"]["gui"]["textures"]["layer0"]=="slavicmyths:item/"+id
    if id in manual:
        validate_manual(held)
        with Image.open(A/"textures/item"/(id+".png")) as im:
            assert im.size==(32,32) and im.convert("RGBA").getchannel("A").getextrema()==(0,255)
        print(id,"manual held geometry",len(held["elements"]))
        continue
    assert held["textures"]["surface"]=="slavicmyths:item/"+id
    with Image.open(A/"textures/item"/(id+".png")) as im:
        im=im.convert("RGBA");assert im.size==(32,32) and im.getchannel("A").getextrema()==(0,255)
        assert im.tobytes() not in sprites;sprites.add(im.tobytes())
        gx,gy=r["gripPixel"];assert im.getpixel((int(gx),int(gy)))[3]==255
        coverage=set()
        for e in held["elements"]:
            u0,v0,u1,v1=e["faces"]["south"]["uv"]
            for y in range(round(v0*2),round(v1*2)):
                for x in range(round(u0*2),round(u1*2)):
                    assert im.getpixel((x,y))[3]==255,(id,x,y)
                    assert (x,y) not in coverage,(id,"overlapping front face",x,y)
                    coverage.add((x,y))
        expected={(x,y) for y in range(32) for x in range(32) if im.getpixel((x,y))[3]==255 and (not r["pairedIcon"] or x<16)}
        assert coverage==expected,(id,"silhouette discrepancy")
    assert len(held["elements"])==r["elements"]
    for e in held["elements"]:
        assert all(-16<=lo<hi<=32 for lo,hi in zip(e["from"],e["to"])),id
        for f in e["faces"].values():assert all(0<=v<=16 for v in f["uv"]) and f["texture"]=="#surface",id
    grips(held)
    pts=[p for e in held["elements"] for p in corners(e)]
    dim=[max(p[i] for p in pts)-min(p[i] for p in pts) for i in range(3)]
    assert abs(max(dim[:2])-r["sizeModel"])<.002,(id,dim,r["sizeModel"])
    assert dim[2]>.5 and len({round(e["to"][2]-e["from"][2],3) for e in held["elements"]})>=2,id
    print(id, r["type"], "model units", [round(v,2) for v in dim], "grips 4/4")
ring=model("academy_arsenal_ring")
forms=json.loads((P/"ring_grip_manifest.json").read_text())
assert len(ring["overrides"])==len(forms)==6
for i,r in enumerate(forms):
    v=ring["overrides"][i]
    assert v["model"]=="slavicmyths:item/academy/ring_"+r["form"] and abs(v["predicate"]["slavicmyths:academy_ring_form"]-(i+1)/6)<1e-8
    wrapper=model("academy/ring_"+r["form"]);assert wrapper["base"]["parent"]=="slavicmyths:item/"+r["model"]
    m=model(r["model"]);validate_manual(m)
    y0=min(e["from"][1] for e in m["elements"]);y1=max(e["to"][1] for e in m["elements"])
    assert 4 < (y1-y0)*m["display"]["thirdperson_righthand"]["scale"][1] < 40
chain=model("end_oblivion_chain")
assert len(chain["overrides"])==9
for i,v in enumerate(chain["overrides"]):
    assert v["predicate"]["slavicmyths:oblivion_chain_pose"]==i/8
    w=model("end/oblivion_chain_pose_"+str(i));validate_manual(model(w["base"]["parent"].split("item/")[1]))
    assert w["perspectives"]["gui"]==chain["perspectives"]["gui"]
assert model("end/oblivion_chain_pose_0_held")["elements"]!=model("end/oblivion_chain_pose_8_held")["elements"]
print("PASS: inventory art, legacy silhouettes, manual held geometry, chain poses and arsenal form mappings; native views separate")
