#!/usr/bin/env python3
"""Aggregate independent world census ZIP receipts. Fail closed on missing/duplicate chunks."""
import argparse
import json
from pathlib import Path
import tempfile
import zipfile

TILES={(x,z) for z in range(0,64,16) for x in range(0,64,16)}
EXPECTED={(x,z) for x in range(64) for z in range(64)}
SEED=30001

LEGACY_SHA="9b025fb32f6b0e7fc82dd06e8f605fd6f1cea042"
def collect(root, commit, legacy_gradlew_mode=False):
    errors=[]
    tiles={}
    covered=set()
    starts={}
    references=set()
    provenance=[]
    for path in sorted(root.rglob("*.zip")):
        try:
            with zipfile.ZipFile(path) as z:
                s=json.loads(z.read("summary.json"))
                dirty=s.get("git_status")
                legacy=(legacy_gradlew_mode and commit==LEGACY_SHA and dirty in ("M gradlew"," M gradlew"))
                if s.get("commit")!=commit or (dirty and not legacy) or dirty is None:
                    raise ValueError("Wrong or dirty checkout: "+str(s.get("commit"))+" status="+repr(dirty))
                provenance.append({"archive":str(path),"git_status":dirty,"legacy_gradlew_mode_exception":legacy})
                for row in s["results"]:
                    name=row["name"]
                    if not name.startswith("perf-scale-"):
                        continue
                    if row["status"]!="PASS":
                        errors.append(name+": "+row["status"])
                        continue
                    _,_,x,zz=name.split("-")
                    x,zz=int(x),int(zz)
                    if (x,zz) not in TILES or (x,zz) in tiles:
                        errors.append(name+": unexpected or duplicate tile")
                        continue
                    d=json.loads(z.read(name+"/region.json"))
                    t=json.loads(z.read(name+"/tick-summary.json"))
                    points=[(c["x"],c["z"]) for c in d["chunks"]]
                    expected={(i,j) for i in range(x,x+16) for j in range(zz,zz+16)}
                    if (not d["complete"] or d.get("error") or d["seed"]!=SEED
                            or d["dimension"]!="minecraft:overworld"
                            or d["chunk_bounds"]!=[x,zz,x+15,zz+15]
                            or d["block_bounds"]!=[16*x,16*zz,16*(x+16)-1,16*(zz+16)-1]
                            or d["expected_chunks"]!=256 or d["completed_chunks"]!=256
                            or len(points)!=256 or set(points)!=expected
                            or covered.intersection(points) or t["ticks"]<=0):
                        errors.append(name+": invalid region receipt")
                        continue
                    local_starts={}
                    for r in d["native_starts"]:
                        owner=tuple(r["owner_chunk"])
                        key=r["id"]+"@"+",".join(map(str,owner))
                        if owner not in expected or key in local_starts or key in starts:
                            raise ValueError(name+": duplicate/outside native start "+key)
                        local_starts[key]=r
                    tiles[(x,zz)]={"name":name,"chunks":256,"native_starts":len(local_starts),
                        "pressure_wait_ticks":d["pressure_wait_ticks"],"tick_summary":t,
                        "max_chunk_wait_ms":max(c["full_wait_ms"] for c in d["chunks"]),
                        "manual_records_overlapping":d["manual_records_overlapping"]}
                    covered.update(points);starts.update(local_starts);references.update(d["native_references"])
        except (OSError,ValueError,TypeError,KeyError,zipfile.BadZipFile) as ex:
            errors.append(str(path)+": "+str(ex))
    if set(tiles)!=TILES:
        errors.append("Missing tiles: "+str(sorted(TILES-set(tiles))))
    if covered!=EXPECTED:
        errors.append("Expected 4096 unique chunks, got "+str(len(covered)))
    return {"schema":1,"status":"PASS" if not errors else "FAIL","commit":commit,"seed":SEED,
        "dimension":"minecraft:overworld","expected_chunks":4096,"checked_chunks":len(covered),
        "expected_tiles":16,"checked_tiles":len(tiles),"errors":errors,
        "provenance":provenance,"tiles":[tiles[k] for k in sorted(tiles)],"native_starts":list(starts.values()),
        "native_references":sorted(references),"references_without_confirmed_start":sorted(references-set(starts)),
        "scope":"Independent fresh worlds at identical seed and commit; one FULL target per chunk; references may be external; no physical walkthrough or proof of manual structure completion. PASS is coverage, not performance acceptance."}

def self_test():
    with tempfile.TemporaryDirectory() as d:
        root=Path(d)
        p=root/"good.zip"
        with zipfile.ZipFile(p,"w") as z:
            names=[]
            for x,zz in sorted(TILES):
                n=f"perf-scale-{x}-{zz}";names.append(n)
                points=[dict(x=i,z=j,full_wait_ms=1) for i in range(x,x+16) for j in range(zz,zz+16)]
                r=dict(complete=True,error=None,seed=SEED,dimension="minecraft:overworld",
                    chunk_bounds=[x,zz,x+15,zz+15],block_bounds=[16*x,16*zz,16*(x+16)-1,16*(zz+16)-1],
                    expected_chunks=256,completed_chunks=256,chunks=points,native_starts=[],
                    native_references=[],manual_records_overlapping=[],pressure_wait_ticks=0)
                z.writestr(n+"/region.json",json.dumps(r))
                z.writestr(n+"/tick-summary.json",json.dumps({"ticks":1}))
            z.writestr("summary.json",json.dumps({"commit":"fixture","git_status":"","results":[{"name":n,"status":"PASS"} for n in names]}))
        assert collect(root,"fixture")["status"]=="PASS"
        assert collect(root,"wrong")["status"]=="FAIL"
        (root/"duplicate.zip").write_bytes(p.read_bytes())
        assert collect(root,"fixture")["status"]=="FAIL"
    print("Census aggregation self-test PASS")

def main():
    parser=argparse.ArgumentParser()
    parser.add_argument("--self-test",action="store_true")
    parser.add_argument("--input",type=Path)
    parser.add_argument("--commit")
    parser.add_argument("--legacy-gradlew-mode",action="store_true",help="Only for the known historical workflow that chmodded gradlew; never allow other dirty paths")
    parser.add_argument("--out",type=Path,default=Path("qa-reports/scale-summary"))
    args=parser.parse_args()
    if args.self_test:
        self_test();return 0
    if not args.input or not args.commit:
        parser.error("--input and --commit required")
    if args.legacy_gradlew_mode and args.commit!=LEGACY_SHA:
        parser.error("Legacy exception is restricted to the original census SHA")
    r=collect(args.input,args.commit,args.legacy_gradlew_mode)
    args.out.mkdir(parents=True,exist_ok=True)
    (args.out/"census.json").write_text(json.dumps(r,indent=2)+"\n",encoding="utf-8")
    lines=["# 4096-chunk census", "",r["status"]+" — "+str(r["checked_chunks"])+"/4096 unique FULL chunks, "+str(r["checked_tiles"])+"/16 tiles.","","SHA: "+r["commit"],"", "| Tile | Mean MSPT | P95 | P99 | Max MSPT | Max chunk wait ms | Starts |","|---|---:|---:|---:|---:|---:|---:|"]
    for row in r["tiles"]:
        t=row["tick_summary"]
        lines.append("| {} | {:.2f} | {:.2f} | {:.2f} | {:.2f} | {:.2f} | {} |".format(row["name"],t["mean_mspt"],t["p95_mspt"],t["p99_mspt"],t["max_mspt"],row["max_chunk_wait_ms"],row["native_starts"]))
    lines+=["","## Confirmed structure starts",""]+["- "+s["id"]+" at "+str(s["owner_chunk"])+" bounds "+str(s["bounds"]) for s in r["native_starts"]]
    lines+=["","## Errors",""]+["- "+e for e in r["errors"]]
    lines+=["","## Checkout provenance",""]+["- "+p["archive"]+" status="+repr(p["git_status"])+(" (historical gradlew executable-mode exception; original archive has no file hash)" if p["legacy_gradlew_mode_exception"] else "") for p in r["provenance"]]
    lines+=["",r["scope"]]
    (args.out/"census.md").write_text("\n".join(lines)+"\n",encoding="utf-8")
    print("QA_SCALE_CENSUS",r["status"],r["checked_chunks"],"chunks",r["checked_tiles"],"tiles")
    return 0 if r["status"]=="PASS" else 1

if __name__=="__main__":
    raise SystemExit(main())
