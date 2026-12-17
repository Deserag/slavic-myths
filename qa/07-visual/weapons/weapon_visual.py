#!/usr/bin/env python3
"""Source geometry audit and isolated Minecraft held-item screenshot batches."""
import argparse
import csv
import collections
import datetime
import hashlib
import html
import json
import math
import shutil
import os
from pathlib import Path
import re
import subprocess
import sys
import time
import uuid
import zipfile

ROOT = Path(__file__).resolve().parents[3]
ASSETS = [ROOT / "src/main/resources/assets", ROOT / "src/generated/resources/assets"]
CATALOG = ASSETS[0] / "slavicmyths/creative_catalog.tsv"
# tools/badlands_assets.gradle generates these recolors at build time.
GENERATED_VARIANTS = {"badlands_sword":"desert_sword","badlands_axe":"desert_axe","badlands_mace":"desert_mace","badlands_scythe":"desert_scythe","badlands_berdysh":"desert_halberd","badlands_spear":"steppe_spear","badlands_bow":"winter_hunt_bow","badlands_crossbow":"ice_crossbow"}
OUT = ROOT / "qa/output/weapon-visual-runs"
DIRECTIONS = {"west": (0, 0), "east": (0, 1), "down": (1, 0), "up": (1, 1), "north": (2, 0), "south": (2, 1)}


def resource(location, kind="models", suffix=".json"):
    ns, _, name = location.partition(":")
    if not name:
        ns, name = "minecraft", ns
    rel = Path(ns) / (kind + "/" if kind else "") / (name + suffix)
    return next((base / rel for base in ASSETS if (base / rel).is_file()), None)


def digest(value):
    return hashlib.sha256(json.dumps(value, sort_keys=True, separators=(",", ":")).encode()).hexdigest()


def json_model(location):
    path = resource(location)
    return json.loads(path.read_text(encoding="utf-8")) if path else None


def geometry(node, seen=(), context="held"):
    """Resolve held branches, local parents, overrides, and explicit renderer markers."""
    if not isinstance(node, dict):
        return []
    parts = []
    loader = node.get("loader", "")
    if node.get("elements"):
        parts.append(("elements", node["elements"], node.get("display", {})))
    if loader.endswith(":obj"):
        parts.append(("obj", node.get("model", ""), node.get("display", {})))
    parent = node.get("parent", "")
    if parent in ("builtin/entity", "minecraft:builtin/entity"):
        parts.append(("renderer", "builtin/entity", {}))
    if parent.startswith("slavicmyths:") and parent not in seen:
        other = json_model(parent)
        if other is None:
            raise ValueError("Missing local parent " + parent)
        parts += geometry(other, seen + (parent,), context)
    if "base" in node:
        parts += geometry(node["base"], seen, context)
    for name, other in node.get("perspectives", {}).items():
        if "hand" in name:
            parts += geometry(other, seen, name)
    for override in node.get("overrides", []):
        loc = override["model"]
        if loc.startswith("slavicmyths:") and loc not in seen:
            other = json_model(loc)
            if other is None:
                raise ValueError("Missing override " + loc)
            parts += geometry(other, seen + (loc,), "override")
    if node.get("display"):
        parts.append(("transform", node["display"], {}))
    return parts


def subtract(a, b):
    return tuple(x-y for x,y in zip(a,b))


def dot(a,b):
    return sum(x*y for x,y in zip(a,b))


def cross(a,b):
    return (a[1]*b[2]-a[2]*b[1],a[2]*b[0]-a[0]*b[2],a[0]*b[1]-a[1]*b[0])


def unit(a):
    length=math.sqrt(dot(a,a))
    return tuple(x/length for x in a) if length>1e-10 else None


def rotated_point(p, rotation):
    if not rotation or not rotation.get("angle"):
        return tuple(p)
    axis="xyz".index(rotation["axis"])
    i,j=(axis+1)%3,(axis+2)%3
    c,s=math.cos(math.radians(rotation["angle"])),math.sin(math.radians(rotation["angle"]))
    origin=rotation["origin"]
    q=list(subtract(p,origin))
    a,b=q[i],q[j]
    q[i],q[j]=a*c-b*s,a*s+b*c
    if rotation.get("rescale"):
        q[i]/=c
        q[j]/=c
    return tuple(x+y for x,y in zip(q,origin))


def polygon_area(p):
    return sum(a[0]*b[1]-a[1]*b[0] for a,b in zip(p,p[1:]+p[:1]))/2


def intersection_area(a,b):
    # Convex polygon clipping in the common face plane.
    if polygon_area(b)<0:
        b=b[::-1]
    eps=1e-7
    p=a[:]
    for u,v in zip(b,b[1:]+b[:1]):
        def side(x):
            return (v[0]-u[0])*(x[1]-u[1])-(v[1]-u[1])*(x[0]-u[0])
        out=[]
        for q,r in zip(p,p[1:]+p[:1]):
            d,e=side(q),side(r)
            if d>=-eps:
                out.append(q)
            if (d>eps and e < -eps) or (d < -eps and e>eps):
                out.append(tuple(x+(y-x)*d/(d-e) for x,y in zip(q,r)))
        p=out
        if len(p)<3:
            return 0
    return abs(polygon_area(p))


def rotated_overlaps(elements):
    """Count same-facing coplanar face pairs involving a rotated cuboid."""
    planes=collections.defaultdict(list)
    for i,e in enumerate(elements):
        a,b=e["from"],e["to"]
        if len(a)!=3 or len(b)!=3 or not all(math.isfinite(x) for x in a+b) or any(x>=y for x,y in zip(a,b)):
            continue
        r=e.get("rotation")
        for d in e.get("faces",{}):
            if d not in DIRECTIONS:
                continue
            axis,side=DIRECTIONS[d]
            j,k=(axis+1)%3,(axis+2)%3
            points=[]
            for u,v in ((0,0),(1,0),(1,1),(0,1)):
                p=list(a)
                p[axis]=(a,b)[side][axis]
                p[j]=(a,b)[u][j]
                p[k]=(a,b)[v][k]
                points.append(rotated_point(p,r))
            if not side:
                points.reverse()
            n=unit(cross(subtract(points[1],points[0]),subtract(points[2],points[0])))
            if n is None:
                continue
            key=tuple(round(x,6) for x in n)+(round(dot(n,points[0]),6),)
            planes[key].append((i,bool(r and r.get("angle")),points,n))
    count=0
    for group in planes.values():
        rotated=[a for a in group if a[1]]
        for i,_,a,n in rotated:
            u=unit(subtract(a[1],a[0]))
            v=cross(n,u)
            project=lambda points:[(dot(p,u),dot(p,v)) for p in points]
            pa=project(a)
            for j,is_rotated,b,_ in group:
                if i==j or is_rotated and j<i:
                    continue
                count+=int(intersection_area(pa,project(b))>1e-5)
    return count


def element_metrics(elements):
    planes = collections.defaultdict(list)
    coords, boxy, face_count, invalid, rotated = [], 0, 0, 0, 0
    exact = coplanar = 0
    for e in elements:
        a, b = e["from"], e["to"]
        if len(a) != 3 or len(b) != 3 or not all(math.isfinite(x) for x in a+b) or any(x>y or x < -16 or y > 32 for x,y in zip(a,b)):
            invalid += 1
            continue
        coords.extend((a,b))
        sizes = sorted(y-x for x,y in zip(a,b))
        if sizes[0] >= .22 and sizes[-1] <= 3*sizes[0]:
            boxy += 1
        faces = e.get("faces", {})
        face_count += len(faces)
        if e.get("rotation", {}).get("angle", 0):
            rotated += 1
            continue
        for direction in faces:
            if direction not in DIRECTIONS:
                invalid += 1
                continue
            axis, side = DIRECTIONS[direction]
            i,j = [k for k in range(3) if k != axis]
            rect = (a[i],b[i],a[j],b[j])
            key = (direction, round((a,b)[side][axis],6))
            for old, olddir in planes[key]:
                if min(old[1],rect[1])-max(old[0],rect[0])>1e-6 and min(old[3],rect[3])-max(old[2],rect[2])>1e-6:
                    coplanar += 1
                    exact += int(old==rect and olddir==direction)
            planes[key].append((rect,direction))
    rotated_conflicts=rotated_overlaps(elements) if rotated else 0
    coplanar+=rotated_conflicts
    bounds = [round(max(c[i] for c in coords)-min(c[i] for c in coords),4) for i in range(3)] if coords else []
    return dict(elements=len(elements), faces=face_count, bounds_unrotated=bounds, compact_box_fraction=round(boxy/max(1,len(elements)),3),
                coplanar_candidates=coplanar, duplicate_faces=exact, invalid_elements=invalid, rotated_elements=rotated, rotated_conflicts=rotated_conflicts)


def obj_metrics(location):
    p=resource(location,kind="",suffix="")
    if not p:
        raise ValueError("Missing OBJ "+location)
    vertices, faces, seen, duplicates, invalid, opposing = [], 0, {}, 0, 0, 0
    for line in p.read_text(encoding="utf-8").splitlines():
        bits=line.split()
        if not bits: continue
        if bits[0]=="v":
            v=tuple(float(x) for x in bits[1:4])
            if len(v)!=3 or not all(math.isfinite(x) for x in v): raise ValueError("Invalid OBJ vertex")
            vertices.append(v)
        elif bits[0]=="f":
            faces+=1
            indices=[int(x.split("/")[0]) for x in bits[1:]]
            try:
                if len(indices)<3 or any(i==0 or i>len(vertices) or i < -len(vertices) for i in indices): raise ValueError("Invalid face")
                points=[vertices[i-1 if i>0 else i] for i in indices]
                poly=tuple(sorted(points))
                normal=unit(cross(subtract(points[1],points[0]),subtract(points[2],points[0])))
                if normal is None:
                    invalid+=1
                    continue
                if poly in seen:
                    duplicates+=int(any(dot(normal,n)>0.999999 for n in seen[poly]))
                    opposing+=int(any(dot(normal,n)<-0.999999 for n in seen[poly]))
                seen.setdefault(poly,[]).append(normal)
            except (ValueError,IndexError):
                invalid+=1
    if not vertices or not faces: raise ValueError("Empty OBJ "+location)
    return dict(vertices=len(vertices),faces=faces,duplicate_faces=duplicates,opposing_exact_faces=opposing,invalid_elements=invalid,
                bounds=[round(max(v[i] for v in vertices)-min(v[i] for v in vertices),5) for i in range(3)]), sorted(seen)


def scan():
    rows=[]
    for line in CATALOG.read_text(encoding="utf-8").splitlines():
        fields=line.split("\t")
        if len(fields)!=3 or fields[1]!="weapons" or line.startswith("#"): continue
        id,_,group=fields
        row=dict(id=id,group=group,metrics=[],warnings=[],scope="excluded_flat")
        if id in GENERATED_VARIANTS:
            row.update(scope="excluded_generated_variant",representative=GENERATED_VARIANTS[id])
            if id in ("badlands_bow","badlands_crossbow"):
                row["warnings"].append("GENERATED_TRANSFORM_OR_PREDICATE_VARIANT")
            rows.append(row)
            continue
        try:
            model=json_model("slavicmyths:item/"+id)
            if model is None: raise ValueError("Missing root item model")
            parts=geometry(model)
            # Dedicated renderers may bypass the held JSON; include known fitted cuffs and custom attachments.
            for suffix in ("_cuff","_held","_handle87","_ball87"):
                extra=json_model("slavicmyths:item/"+id+suffix)
                if extra is not None: parts+=geometry(extra)
            unique={digest(p):p for p in parts}
            shapes=[]
            for kind,data,transform in unique.values():
                if kind=="elements":
                    m=element_metrics(data);row["metrics"].append(m)
                    shape=[(e["from"],e["to"],e.get("rotation"),sorted(e.get("faces",{}))) for e in data]
                    shapes.append((kind,sorted(digest(e) for e in shape),transform))
                    if m["coplanar_candidates"]: row["warnings"].append("COPLANAR_REVIEW")
                    if m["elements"]>=40 and m["compact_box_fraction"]>=.35: row["warnings"].append("BLOCKY_SHAPE_REVIEW")
                elif kind=="obj":
                    m,shape=obj_metrics(data);row["metrics"].append(m)
                    if m["opposing_exact_faces"]: row["warnings"].append("OBJ_OPPOSING_FACE_REVIEW")
                    shapes.append((kind,shape,transform))
                elif kind=="renderer":
                    row["warnings"].append("CUSTOM_RENDERER_REVIEW")
                    shapes.append((kind,id))
                elif kind=="transform":
                    shapes.append((kind,data))
            has_geometry=any(k in ("elements","obj","renderer") for k,_,_ in unique.values())
            if has_geometry:
                row["scope"]="custom"
                row["shape_hash"]=digest(sorted(digest(s) for s in shapes))
            elif model.get("loader") and model.get("loader")!="neoforge:separate_transforms":
                row["scope"]="review_scope";row["warnings"].append("UNRESOLVED_LOADER")
            if any(m.get("duplicate_faces") for m in row["metrics"]):row["warnings"].append("DUPLICATE_FACE_REVIEW")
            if any(m.get("invalid_elements") for m in row["metrics"]):row["warnings"].append("INVALID_GEOMETRY")
        except (OSError,ValueError,KeyError,TypeError) as e:
            row["scope"]="review_scope";row["warnings"].append(str(e))
        rows.append(row)
    if not rows or len({r["id"] for r in rows})!=len(rows): raise RuntimeError("Empty or duplicate weapons catalog")
    # Only skip geometrically identical models with identical transforms within a category.
    # Distinct geometry, different transforms and builtin renderers retain their own case.
    seen={}
    for row in rows:
        if row["scope"]=="custom":
            key=row["shape_hash"]
            if key in seen:
                row["scope"]="excluded_shared_geometry";row["representative"]=seen[key]
            else: seen[key]=row["id"]
        row["warnings"]=sorted(set(row["warnings"]))
    return rows


def report(run,rows,criterion):
    esc=lambda x:html.escape(str(x),quote=True)
    cards=[]
    for r in rows:
        try:
            model=json_model("slavicmyths:item/"+r["id"]) or {}
        except (OSError,ValueError,TypeError):
            model={}
        gui=model.get("perspectives",{}).get("gui",model)
        icon=gui.get("textures",{}).get("layer0")
        source=resource(icon,kind="textures",suffix=".png") if isinstance(icon,str) and not icon.startswith("#") else None
        reference=""
        if source:
            dest=run/"inventory-reference"/(r["id"]+".png")
            dest.parent.mkdir(exist_ok=True)
            shutil.copy2(source,dest)
            reference='<p>Inventory source texture (not a GUI capture): <img style="width:96px;image-rendering:pixelated;vertical-align:middle" src="'+esc(dest.relative_to(run).as_posix())+'" alt="Inventory source"></p>'
        imgs=sorted(run.glob("batch-*/weapon-frames/"+r["id"]+"/*.png"))
        pics="".join('<a href="'+esc(p.relative_to(run).as_posix())+'"><img loading="lazy" src="'+esc(p.relative_to(run).as_posix())+'" alt="'+esc(p.stem)+'"><br>'+esc(p.stem)+'</a>' for p in imgs)
        cards.append('<details '+('open' if r["scope"]=="custom" else '')+'><summary>'+esc(r["id"])+' — '+esc(r["scope"])+' — '+esc(", ".join(r["warnings"]))+'</summary>'+reference+'<pre>'+esc(json.dumps(r,ensure_ascii=False,indent=2))+'</pre><div class="shots">'+pics+'</div></details>')
    counts=collections.Counter(r["scope"] for r in rows)
    (run/"index.html").write_text('<!doctype html><meta charset="utf-8"><title>Weapon visual QA</title><style>body{font:15px system-ui;margin:24px;background:#eee;color:#222}details{background:white;margin:8px 0;padding:12px}summary{cursor:pointer}.shots{display:grid;grid-template-columns:repeat(auto-fit,minmax(280px,1fr));gap:10px}img{width:100%;height:auto}pre{white-space:pre-wrap}</style><h1>Weapon visual QA — '+esc(criterion)+'</h1><p>'+esc(dict(counts))+'</p><p>Warnings are candidates for review, not artistic acceptance. Missing screenshots are not a pass. Regression mode also captures ranged draw and loaded crossbow states. Appearance and grip still require review of actual frames.</p>'+''.join(cards),encoding="utf-8")


def required_regression_frames():
    names = set()
    for hand in ("main_hand", "off_hand"):
        for camera in ("first_person", "third_person_back", "third_person_front"):
            tag = hand + "-" + camera
            names.add("grip-" + tag + ".png")
            names.update("swing-" + tag + "-%02d.png" % i for i in range(8))
    names.update("flicker-%d.png" % i for i in range(9))
    names.update("idle-fixed-%02d.png" % i for i in range(8))
    return names


def check_regression_item(directory, item_id):
    from PIL import Image, ImageChops
    expected = (directory / "expected-frames.txt").read_text(encoding="utf-8").splitlines()
    names = set(expected)
    base = required_regression_frames()
    draw = {"draw-%d-%s-%s.png" % (i, hand, view)
            for i in range(3) for hand in ("main_hand", "off_hand")
            for view in ("first_person", "third_person_front")}
    load = {"loaded-%s-%s-%s.png" % (ammo, hand, view)
            for ammo in ("arrow", "firework") for hand in ("main_hand", "off_hand")
            for view in ("first_person", "third_person_front")}
    if len(expected) != len(names) or names not in (base, base | draw, base | draw | load):
        raise ValueError("Invalid or incomplete shot plan: " + item_id)
    model = json_model("slavicmyths:item/" + item_id) or {}
    predicates = [o.get("predicate", {}) for o in model.get("overrides", [])]
    draw_predicates = [p for p in predicates if p.get("pulling", 0) >= 1]
    if draw_predicates and not draw <= names:
        raise ValueError("Ranged model without draw captures: " + item_id)
    if any(p.get("charged", 0) >= 1 for p in predicates) and not load <= names:
        raise ValueError("Crossbow model without loaded captures: " + item_id)
    if {p.name for p in directory.glob("*.png")} != names:
        raise ValueError("Missing or unexpected screenshots: " + item_id)
    with (directory / "states.tsv").open(encoding="utf-8", newline="") as stream:
        states = list(csv.DictReader(stream, delimiter="\t"))
    if [row["frame"] for row in states] != expected:
        raise ValueError("Missing, duplicate or reordered state receipts: " + item_id)
    by_name = {}
    for row in states:
        name = row["frame"]
        if row["item"] != item_id:
            raise ValueError("Wrong equipped item: " + item_id)
        use = int(row["use_ticks"])
        swing = float(row["swing"])
        pull, pulling = float(row["pull"]), float(row["pulling"])
        if not math.isfinite(pull) or not math.isfinite(pulling):
            raise ValueError("Nonfinite item predicate: " + item_id)
        if name.startswith("draw-"):
            stage = int(name.split("-")[1])
            if pulling < 1 or pull < (.15, .73, .96)[stage] - 1e-6:
                raise ValueError("Draw predicate not reached: " + item_id + " " + name)
        elif pull != 0 or pulling != 0:
            raise ValueError("Unexpected pulling predicate: " + item_id)
        if use < 0 or not math.isfinite(swing) or not 0 <= swing <= 1:
            raise ValueError("Invalid recorded motion state: " + item_id + " " + name)
        if name.startswith("draw-") != (use > 0):
            raise ValueError("Draw state mismatch: " + item_id + " " + name)
        if row["charged"] != ("true" if name.startswith("loaded-") else "false"):
            raise ValueError("Crossbow charge mismatch: " + item_id + " " + name)
        if name.startswith(("grip-", "swing-", "draw-", "loaded-")):
            if row["hand"].lower() + "-" + row["view"].lower() not in name:
                raise ValueError("Wrong hand or camera receipt: " + item_id + " " + name)
        elif row["hand"] != "MAIN_HAND" or row["view"] != "FIRST_PERSON":
            raise ValueError("Wrong fixed-view receipt: " + item_id + " " + name)
        by_name[name] = row
    if draw <= names:
        for hand in ("main_hand", "off_hand"):
            for view in ("first_person", "third_person_front"):
                t = [int(by_name["draw-%d-%s-%s.png" % (i, hand, view)]["use_ticks"]) for i in range(3)]
                if not t[0] < t[1] < t[2]:
                    raise ValueError("Draw stages not increasing: " + item_id)
                if draw_predicates:
                    selected = []
                    for i in range(3):
                        row = by_name["draw-%d-%s-%s.png" % (i, hand, view)]
                        p = float(row["pull"])
                        matches = [j for j, pred in enumerate(draw_predicates) if p >= pred.get("pull", 0)]
                        selected.append(matches[-1] if matches else -1)
                    if selected[0] != 0 or selected[-1] != len(draw_predicates)-1 or len(set(selected)) != min(3,len(draw_predicates)):
                        raise ValueError("Incomplete coverage of model draw overrides: " + item_id + " " + str(selected))
    for hand in ("main_hand", "off_hand"):
        for view in ("first_person", "third_person_back", "third_person_front"):
            seq = [by_name["swing-%s-%s-%02d.png" % (hand, view, i)] for i in range(8)]
            ticks = [int(x["client_tick"]) for x in seq]
            if any(b <= a for a, b in zip(ticks, ticks[1:])) or max(float(x["swing"]) for x in seq) < .25:
                raise ValueError("Swing sequence not sampled across ticks: " + item_id)
    size = None
    hashes = {}
    for name in expected:
        p = directory / name
        with Image.open(p) as im:
            if im.format != "PNG" or im.width < 320 or im.height < 180 or (size and im.size != size):
                raise ValueError("Invalid screenshot size or format: " + str(p))
            size = im.size
            im.verify()
        with Image.open(p) as im:
            rgb = im.convert("RGB")
            if all(lo == hi for lo, hi in rgb.getextrema()):
                raise ValueError("Blank screenshot: " + str(p))
            hashes[name] = hashlib.sha256(rgb.tobytes()).hexdigest()
    changes = []
    previous = None
    for i in range(8):
        with Image.open(directory / ("idle-fixed-%02d.png" % i)) as im:
            current = im.convert("RGB")
        if previous is not None:
            diff = ImageChops.difference(current, previous)
            histogram = diff.histogram()
            changes.append(round(sum(n * (i % 256) for i,n in enumerate(histogram)) / (current.width * current.height * 3 * 255), 6))
        previous = current
    return dict(item=item_id, frames=len(names), size=list(size), draw_states=len(draw & names),
                charged_states=len(load & names), idle_difference=changes,
                unique_frame_hashes=len(set(hashes.values())), art_status="REVIEW_REQUIRED")


def launch(run, ids, mode, batch_size, client_heap=1536):
    import psutil
    for start in range(0,len(ids),batch_size):
        batch=run/("batch-%03d"%(start//batch_size+1));batch.mkdir()
        (batch/"weapon-ids.txt").write_text("\n".join(ids[start:start+batch_size])+"\n",encoding="utf-8")
        (batch/"weapon-mode.txt").write_text(mode,encoding="utf-8")
        # Gradle, Minecraft and native graphics memory coexist during startup.
        # Fail before launching rather than waiting indefinitely or disabling protection.
        required_free=max(4*1024**3,(client_heap+2560)*1024**2)
        vm=psutil.virtual_memory()
        if vm.percent>=80 or vm.available<required_free:
            raise RuntimeError("QA_MEMORY_GUARD: before %s RAM %.1f%%, available %.0f MiB, required %.0f MiB"%(batch.name,vm.percent,vm.available/2**20,required_free/2**20))
        args=["gradlew.bat" if os.name=="nt" else "./gradlew","--no-daemon","--console=plain","--max-workers=1",
              "-Dorg.gradle.jvmargs=-Xmx1024m -XX:ActiveProcessorCount=2 -Dfile.encoding=UTF-8","-PwithoutJei","-PweaponVisualHeapMiB="+str(client_heap),"-I","qa/07-visual/weapons/weapon-visual.gradle",
              "-PweaponVisualDir="+batch.relative_to(ROOT).as_posix(),"runClient"]
        if os.name=="nt":
            # cmd.exe must receive one raw command line; Python argv quoting is not cmd quoting.
            args='cmd.exe /d /s /c "'+subprocess.list2cmdline(args)+'"'
        print("START",batch.name,ids[start:start+batch_size],flush=True)
        with (batch/"console.log").open("wb") as stream:
            p=subprocess.Popen(args,cwd=ROOT,stdout=stream,stderr=subprocess.STDOUT)
            deadline=time.monotonic()+3600
            try:
                while p.poll() is None:
                    vm=psutil.virtual_memory()
                    if vm.percent>=95 or vm.available<512*1024**2:
                        raise RuntimeError("QA_MEMORY_GUARD: during %s RAM %.1f%%, available %.0f MiB"%(batch.name,vm.percent,vm.available/2**20))
                    if time.monotonic()>deadline:
                        raise RuntimeError("QA_BATCH_TIMEOUT: "+batch.name)
                    time.sleep(2)
            finally:
                if p.poll() is None:
                    children=psutil.Process(p.pid).children(recursive=True)
                    for child in reversed(children):
                        try:child.kill()
                        except psutil.Error:pass
                    p.kill();p.wait()
        expected=ids[start:start+batch_size]
        receipt=batch/"weapon-complete.txt"
        required=6 if mode=="grip" else 9 if mode=="flicker" else 16 if mode=="motion" else 31
        if p.returncode or not receipt.is_file() or not receipt.read_text().startswith("checked=%d total=%d "%(len(expected),len(expected))):
            raise RuntimeError("Incomplete batch: "+str(batch))
        if mode=="regression":
            results=[check_regression_item(batch/"weapon-frames"/id,id) for id in expected]
            total=sum(x["frames"] for x in results)
            if receipt.read_text().strip() != "checked=%d total=%d shots=%d"%(len(expected),len(expected),total):
                raise RuntimeError("Frame receipt mismatch: "+str(batch))
            (batch/"regression-result.json").write_text(json.dumps(results,indent=2),encoding="utf-8")
        elif any(len(list((batch/"weapon-frames"/id).glob("*.png")))!=required for id in expected):
            raise RuntimeError("Incomplete screenshot count: "+str(batch))
        print("CAPTURED",batch.name,flush=True)


def main():
    parser=argparse.ArgumentParser()
    parser.add_argument("criterion",choices=["scope","geometry","shape","grip","flicker","motion","all","regression"])
    parser.add_argument("--group",action="append")
    parser.add_argument("--id",action="append")
    parser.add_argument("--batch-size",type=int,default=10)
    parser.add_argument("--client-heap-mib",type=int,default=1536,choices=range(1536,4097,256),metavar="MiB",help="Isolated client heap; default 1536 MiB")
    parser.add_argument("--bundle",type=Path,help="Copy the evidence ZIP to a requested path")
    parser.add_argument("--strict-geometry",action="store_true",help="Fail on same-facing cuboid coplanar candidates (including rotations) and exact OBJ duplicates; partial OBJ intersections require review")
    parser.add_argument("--include-shared",action="store_true",help="Include shared geometry only if explicitly requested")
    args=parser.parse_args()
    if args.batch_size<1:parser.error("batch size must be positive")
    rows=scan()
    rows=[r for r in rows if (not args.group or r["group"] in args.group) and (not args.id or r["id"] in args.id)]
    if not rows:parser.error("No matching weapon IDs")
    if args.id and set(args.id)!={r["id"] for r in rows}:parser.error("Unknown or filtered weapon ID")
    run=OUT/(datetime.datetime.now(datetime.timezone.utc).strftime("%Y%m%dT%H%M%SZ")+"-"+uuid.uuid4().hex[:8])
    run.mkdir(parents=True)
    (run/"scope.json").write_text(json.dumps(rows,ensure_ascii=False,indent=2),encoding="utf-8")
    ids=[r["id"] for r in rows if r["scope"]=="custom" or (args.include_shared or args.id) and r["scope"] in ("excluded_shared_geometry","excluded_generated_variant")]
    if args.id and args.criterion in ("grip","flicker","motion","all","regression") and set(args.id)!=set(ids):
        parser.error("Selected weapon has no resolved custom geometry; inspect scope first")
    print("SCOPE",dict(collections.Counter(r["scope"] for r in rows)),flush=True)
    try:
        if args.criterion in ("grip","flicker","motion","all","regression"):
            if not ids:raise RuntimeError("No custom geometry selected")
            launch(run,ids,args.criterion,args.batch_size,args.client_heap_mib)
    finally:
        report(run,rows,args.criterion)
        bundle=run.with_suffix(".zip")
        with zipfile.ZipFile(bundle,"w",compression=zipfile.ZIP_DEFLATED,compresslevel=1) as archive:
            for path in run.rglob("*"):
                if path.is_file() and (path.parent==run or "weapon-frames" in path.parts or "inventory-reference" in path.parts or path.name in ("console.log","weapon-ids.txt","weapon-mode.txt","weapon-complete.txt","regression-result.json")):
                    archive.write(path,path.relative_to(run).as_posix())
        if args.bundle:
            args.bundle.parent.mkdir(parents=True,exist_ok=True)
            shutil.copy2(bundle,args.bundle)
        print("REPORT:",run/"index.html", "\\nZIP:",bundle,flush=True)
    if any(r["scope"]=="review_scope" or "INVALID_GEOMETRY" in r["warnings"] for r in rows):
        return 2
    if args.strict_geometry:
        failures=[]
        for r in rows:
            for index,m in enumerate(r["metrics"]):
                if m.get("coplanar_candidates") or m.get("duplicate_faces"):
                    failure={"id":r["id"],"part":index,"coplanar_candidates":m.get("coplanar_candidates",0),"duplicate_faces":m.get("duplicate_faces",0)}
                    failures.append(failure)
                    print("QA_GEOMETRY_FAILURE",json.dumps(failure,ensure_ascii=False),flush=True)
        if failures:
            print("QA_GEOMETRY_FAILURE_COUNT",len(failures),flush=True)
            return 3
    if args.criterion=="regression":
        print("WEAPON_REGRESSION_CAPTURE_COMPLETE checked=%d art_review=required"%len(ids),flush=True)
    return 0


if __name__=="__main__":
    sys.exit(main())
