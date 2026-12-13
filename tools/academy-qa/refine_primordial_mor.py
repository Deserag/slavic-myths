"""Refine the original Primordial Mor rig, preserving all articulated legs."""
import json
import math
import sys
from pathlib import Path


def consolidate_core(original, refined, body_id):
    """Replace interior non-glowing lattice runs with dark solid core strips.
    This is an intentional visual simplification, not a proof of total occlusion.
    Outer shell, emissive voxels, joints and all other bones are retained.
    """
    before = [p for p in original if p[0] == body_id]
    body = [p for p in refined if p[0] == body_id]
    assert len(before) == len(body) and all(a[4:] == b[4:] for a,b in zip(before,body))
    runs = []
    for step, origin in ((544,(0,256,128)), (608,(432,512,64))):
        cells = {}
        for i,p in enumerate(before):
            c = tuple(round(v*100) for v in p[1:4])
            if all(4.5 < v < 6.2 for v in p[4:7]) and p[7:10] == [0,0,0] and tuple(v % step for v in c) == origin:
                cells[c] = i
        rows = {}
        for c,i in cells.items():
            if before[i][13] != 0:
                continue
            if all(tuple(v + (sign*step if k==axis else 0) for k,v in enumerate(c)) in cells for axis in range(3) for sign in (-1,1)):
                rows.setdefault(c[1:],[]).append((c[0],i))
        for row in rows.values():
            run = []
            for x,i in sorted(row):
                if run and x-run[-1][0] != step:
                    if len(run)>1:
                        runs.append(run)
                    run=[]
                run.append((x,i))
            if len(run)>1:
                runs.append(run)
    removed=set()
    merged=[]
    for run in runs:
        parts=[body[i] for _,i in run]
        removed.update(id(p) for p in parts)
        lo=[min(p[k]-p[k+3]/2 for p in parts) for k in (1,2,3)]
        hi=[max(p[k]+p[k+3]/2 for p in parts) for k in (1,2,3)]
        darkest=min(parts,key=lambda p: sum(p[10:13]))
        merged.append([body_id,*[(a+b)/2 for a,b in zip(lo,hi)],*[b-a for a,b in zip(lo,hi)],0,0,0,*darkest[10:14]])
    result=[]
    for p in [p for p in refined if id(p) not in removed]+merged:
        if p[0]==body_id and p[7:10]==[0,0,0] and p[5]<=9 and p[6]<=9:
            p=list(p)
            a=max(0,1-abs(p[3]-19)/16)
            b=max(0,1-abs(p[3]+23.5)/15)
            belly=max(0,min(1,(43-p[2])/24))
            k=1-.16*max(a,b)*belly
            p[1]*=k
            p[4]*=k
        result.append(p)
    print(f"Mor core: {len(removed)} lattice cells replaced with {len(merged)} strips")
    return result


def refine(model):
    names = [g["n"] for g in model["groups"]]
    result = []
    removed = 0
    bounds = {}
    seen = set()
    for part in model["parts"]:
        group = part[0]
        if part[7:10] == [0, 0, 0]:
            bounds.setdefault(group, []).append(part)
    for part in model["parts"]:
        group, x, y, z, width, height, depth = part[:7]
        name = names[group]
        if name.startswith("leg"):
            result.append(part)
            continue
        key = tuple(part)
        if key in seen or (
            part[7:10] == [0, 0, 0] and any(
                other is not part and all(
                    abs(part[i]-other[i])+part[i+3]/2 < other[i+3]/2-.025 for i in (1, 2, 3)
                ) for other in bounds[group]
            )
        ):
            removed += 1
            continue
        seen.add(key)
        if name.startswith("tail"):
            continue
        if name == "body" and width < 9 and height < 9 and -55 < z < 44:
            # Taper the lower abdomen and rear flanks while retaining the shoulder and hip anchors.
            rear = max(0, min(1, (-z-8)/42))
            belly = max(0, min(1, (36-y)/23))
            flank = max(0, min(1, (abs(x)-12)/17))
            part = list(part)
            part[1] *= 1-.17*rear-.14*belly*flank
            part[2] += rear*belly*3.4
        result.append(part)
    for group, name in enumerate(names):
        if not name.startswith("tail"):
            continue
        i = int(name[4:])
        x, y, z = model["groups"][group]["o"]
        taper = 1-i/13
        def piece(dx, dy, dz, w, h, d, rgb, glow=0, angle=0):
            result.append([group,x+dx,y+dy,z+dz,w,h,d,angle,0,0,*rgb,glow])
        piece(0,0,-.8,5+18*taper,4+12*taper,10.2,(.23,.12,.23))
        piece(0,2.1*taper,-1.7,3+14*taper,4+9*taper,7.6,(.36,.19,.33))
        piece(0,2+8*taper,-1,1.3+2*taper,2.2+3.1*taper,3.8,(.70,.64,.56),angle=-20)
        sign = (-1)**i
        piece(sign*(2.5+8.8*taper),.9*taper,-2.1,.7,1.1+2.2*taper,4.7,(.56,.23,.62),1)
        if i%2==0:
            piece(-sign*(2+8*taper),2*taper,1.5,2.2+2*taper,2.4,4.4,(.62,.55,.49),angle=16)
    result = consolidate_core(model["parts"], result, names.index("body"))
    model["parts"] = result
    print(f"Primordial Mor: {removed} proven internal or exact duplicate cuboids; {len(result)} rebuilt cuboids")


if __name__ == "__main__":
    source, target = map(Path, sys.argv[1:])
    models = json.loads(source.read_text(encoding="utf-8"))
    refine(models[0])
    target.write_text(json.dumps(models,separators=(",",":"))+"\n",encoding="utf-8")
