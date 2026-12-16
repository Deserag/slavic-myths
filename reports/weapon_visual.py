#!/usr/bin/env python3
"""Source geometry audit and isolated Minecraft held-item screenshot batches."""
import argparse
import collections
import datetime
import hashlib
import html
import json
import math
import os
from pathlib import Path
import re
import subprocess
import sys
import time
import uuid
import zipfile

ROOT = Path(__file__).resolve().parents[1]
ASSETS = [ROOT / "src/main/resources/assets", ROOT / "src/generated/resources/assets"]
CATALOG = ASSETS[0] / "slavicmyths/creative_catalog.tsv"
# tools/badlands_assets.gradle generates these recolors at build time.
GENERATED_VARIANTS = {"badlands_sword":"desert_sword","badlands_axe":"desert_axe","badlands_mace":"desert_mace","badlands_scythe":"desert_scythe","badlands_berdysh":"desert_halberd","badlands_spear":"steppe_spear","badlands_bow":"winter_hunt_bow","badlands_crossbow":"ice_crossbow"}
OUT = ROOT / "reports/weapon-visual-runs"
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


def element_metrics(elements):
    planes = collections.defaultdict(list)
    coords, boxy, face_count, invalid, rotated = [], 0, 0, 0, 0
    exact = coplanar = 0
    for e in elements:
        a, b = e["from"], e["to"]
        if len(a) != 3 or len(b) != 3 or not all(math.isfinite(x) for x in a+b) or any(x>y for x,y in zip(a,b)):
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
            key = (axis, round((a,b)[side][axis],6))
            for old, olddir in planes[key]:
                if min(old[1],rect[1])-max(old[0],rect[0])>1e-6 and min(old[3],rect[3])-max(old[2],rect[2])>1e-6:
                    coplanar += 1
                    exact += int(old==rect and olddir==direction)
            planes[key].append((rect,direction))
    bounds = [round(max(c[i] for c in coords)-min(c[i] for c in coords),4) for i in range(3)] if coords else []
    return dict(elements=len(elements), faces=face_count, bounds_unrotated=bounds, compact_box_fraction=round(boxy/max(1,len(elements)),3),
                coplanar_candidates=coplanar, duplicate_faces=exact, invalid_elements=invalid, rotated_elements=rotated)


def obj_metrics(location):
    p=resource(location,kind="",suffix="")
    if not p:
        raise ValueError("Missing OBJ "+location)
    vertices, faces, seen, duplicates, invalid = [], 0, set(), 0, 0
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
                poly=tuple(sorted(vertices[i-1 if i>0 else i] for i in indices))
                duplicates+=int(poly in seen)
                seen.add(poly)
            except (ValueError,IndexError):
                invalid+=1
    if not vertices or not faces: raise ValueError("Empty OBJ "+location)
    return dict(vertices=len(vertices),faces=faces,duplicate_faces=duplicates,invalid_elements=invalid,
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
            for suffix in ("_cuff","_held"):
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
        imgs=sorted(run.glob("batch-*/weapon-frames/"+r["id"]+"/*.png"))
        pics="".join('<a href="'+esc(p.relative_to(run).as_posix())+'"><img loading="lazy" src="'+esc(p.relative_to(run).as_posix())+'" alt="'+esc(p.stem)+'"><br>'+esc(p.stem)+'</a>' for p in imgs)
        cards.append('<details '+('open' if r["scope"]=="custom" else '')+'><summary>'+esc(r["id"])+' — '+esc(r["scope"])+' — '+esc(", ".join(r["warnings"]))+'</summary><pre>'+esc(json.dumps(r,ensure_ascii=False,indent=2))+'</pre><div class="shots">'+pics+'</div></details>')
    counts=collections.Counter(r["scope"] for r in rows)
    (run/"index.html").write_text('<!doctype html><meta charset="utf-8"><title>Weapon visual QA</title><style>body{font:15px system-ui;margin:24px;background:#eee;color:#222}details{background:white;margin:8px 0;padding:12px}summary{cursor:pointer}.shots{display:grid;grid-template-columns:repeat(auto-fit,minmax(280px,1fr));gap:10px}img{width:100%;height:auto}pre{white-space:pre-wrap}</style><h1>Weapon visual QA — '+esc(criterion)+'</h1><p>'+esc(dict(counts))+'</p><p>Warnings are candidates for review, not artistic acceptance. Missing screenshots are not a pass. Default stack only.</p>'+''.join(cards),encoding="utf-8")


def launch(run, ids, mode, batch_size):
    import psutil
    for start in range(0,len(ids),batch_size):
        batch=run/("batch-%03d"%(start//batch_size+1));batch.mkdir()
        (batch/"weapon-ids.txt").write_text("\n".join(ids[start:start+batch_size])+"\n",encoding="utf-8")
        (batch/"weapon-mode.txt").write_text(mode,encoding="utf-8")
        while psutil.virtual_memory().percent>=90 or psutil.virtual_memory().available<2*1024**3:
            print("RAM pressure: waiting before next isolated batch",flush=True);time.sleep(10)
        args=["gradlew.bat" if os.name=="nt" else "./gradlew","--no-daemon","--console=plain","--max-workers=1",
              "-Dorg.gradle.jvmargs=-Xmx1280m","-PwithoutJei","-I","reports/weapon-visual.gradle",
              "-PweaponVisualDir="+batch.relative_to(ROOT).as_posix(),"runClient"]
        if os.name=="nt":
            # cmd.exe must receive one raw command line; Python argv quoting is not cmd quoting.
            args="cmd.exe /d /s /c "+subprocess.list2cmdline(args)
        print("START",batch.name,ids[start:start+batch_size],flush=True)
        with (batch/"console.log").open("wb") as stream:
            p=subprocess.Popen(args,cwd=ROOT,stdout=stream,stderr=subprocess.STDOUT)
            deadline=time.monotonic()+3600
            try:
                while p.poll() is None:
                    vm=psutil.virtual_memory()
                    if vm.percent>=95 or vm.available<512*1024**2 or time.monotonic()>deadline:
                        raise RuntimeError("Memory guard or batch timeout")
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
        if p.returncode or not receipt.is_file() or not receipt.read_text().startswith("checked=%d total=%d "%(len(expected),len(expected))) or any(len(list((batch/"weapon-frames"/id).glob("*.png")))!=required for id in expected):
            raise RuntimeError("Incomplete batch: "+str(batch))
        print("CAPTURED",batch.name,flush=True)


def main():
    parser=argparse.ArgumentParser()
    parser.add_argument("criterion",choices=["scope","geometry","shape","grip","flicker","motion","all"])
    parser.add_argument("--group",action="append")
    parser.add_argument("--id",action="append")
    parser.add_argument("--batch-size",type=int,default=10)
    parser.add_argument("--include-shared",action="store_true",help="Include shared geometry only if explicitly requested")
    args=parser.parse_args()
    if args.batch_size<1:parser.error("batch size must be positive")
    rows=scan()
    rows=[r for r in rows if (not args.group or r["group"] in args.group) and (not args.id or r["id"] in args.id)]
    if not rows:parser.error("No matching weapon IDs")
    run=OUT/(datetime.datetime.now(datetime.timezone.utc).strftime("%Y%m%dT%H%M%SZ")+"-"+uuid.uuid4().hex[:8])
    run.mkdir(parents=True)
    (run/"scope.json").write_text(json.dumps(rows,ensure_ascii=False,indent=2),encoding="utf-8")
    ids=[r["id"] for r in rows if r["scope"]=="custom" or args.include_shared and r["scope"] in ("excluded_shared_geometry","excluded_generated_variant")]
    print("SCOPE",dict(collections.Counter(r["scope"] for r in rows)),flush=True)
    try:
        if args.criterion in ("grip","flicker","motion","all"):
            if not ids:raise RuntimeError("No custom geometry selected")
            launch(run,ids,args.criterion,args.batch_size)
    finally:
        report(run,rows,args.criterion)
        bundle=run.with_suffix(".zip")
        with zipfile.ZipFile(bundle,"w",compression=zipfile.ZIP_DEFLATED,compresslevel=1) as archive:
            for path in run.rglob("*"):
                if path.is_file() and (path.parent==run or "weapon-frames" in path.parts or path.name in ("console.log","weapon-ids.txt","weapon-mode.txt","weapon-complete.txt")):
                    archive.write(path,path.relative_to(run).as_posix())
        print("REPORT:",run/"index.html", "\\nZIP:",bundle,flush=True)
    if any(r["scope"]=="review_scope" or "INVALID_GEOMETRY" in r["warnings"] for r in rows):
        return 2
    return 0


if __name__=="__main__":
    sys.exit(main())
