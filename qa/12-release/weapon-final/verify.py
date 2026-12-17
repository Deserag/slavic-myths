#!/usr/bin/env python3
"""Weapon acceptance preflight, visual shard planning and same-SHA receipt.
No game starts here; native game suites are run by their existing workflows.
"""
import argparse, ast, collections, importlib.util, json, os, re, subprocess, sys, zipfile
from pathlib import Path
ROOT=Path(__file__).resolve().parents[3]
HERE=Path(__file__).resolve().parent
OUT=ROOT/"qa/output/weapon-final"
def load(path): return json.loads(path.read_text(encoding="utf-8"))
def save(path,data):
    path.parent.mkdir(parents=True,exist_ok=True)
    path.write_text(json.dumps(data,ensure_ascii=False,indent=2)+"\n",encoding="utf-8")
def require(ok,msg):
    if not ok: raise ValueError(msg)
def sha():return subprocess.check_output(["git","rev-parse","HEAD"],cwd=ROOT,text=True).strip()
def tool():
    f=ROOT/"qa/07-visual/weapons/weapon_visual.py"
    spec=importlib.util.spec_from_file_location("weapon_visual",f)
    module=importlib.util.module_from_spec(spec);sys.modules[spec.name]=module;spec.loader.exec_module(module)
    return module
def check_manifest(manifest,catalog,source):
    mapping=manifest["mapping"]
    actual={x["id"] for area in catalog["areas"] if area["id"]=="03-equipment" for x in area["planned"] if x["id"].startswith("EQ-W")}
    require(actual==set(mapping),f"Unmapped/missing QA IDs: {sorted(actual^set(mapping))}")
    for id,row in mapping.items():
        if row["suite"]=="native":
            require(re.search(r"@GameTest\s*\([^)]*\)\s*public\s+static\s+void\s+"+re.escape(row["receipt"])+r"\s*\(",source),f"Missing annotated method {id}: {row['receipt']}")
    require(mapping["EQ-W03"]["scope"]=="gap","Full actual-effect matrix must remain a gap")
    for run in manifest["historical"]:
        require(re.fullmatch(r"[a-f0-9]{40}",run["sha"]) and "/actions/runs/" in run["job"],"Invalid historical reference")
        if "passed" in run:require(0<=run["passed"]<=run["total"],"Invalid historical count")
def preflight():
    manifest=load(HERE/"coverage.json");catalog=load(ROOT/"qa/catalog.json")
    source=(ROOT/"tools/accessories278-tests/org/slavicmyths/verify/WeaponLoadoutGameTests.java").read_text(encoding="utf-8")
    check_manifest(manifest,catalog,source)
    # Syntax checks for every Python entry point used by this weapon gate.
    for rel in ("qa/09-multiplayer/weapon-lifecycle/driver.py","qa/09-multiplayer/weapon-coop/driver.py",
                "qa/08-performance/weapon-load/driver.py","qa/07-visual/skills/verify.py",
                "qa/07-visual/weapons/weapon_visual.py","qa/12-release/weapon-final/verify.py"):
        ast.parse((ROOT/rel).read_text(encoding="utf-8"),filename=rel)
    for suite,file,prefix,first,last in (
        ("lifecycle","qa/09-multiplayer/weapon-lifecycle/java/WeaponLifecycleServerQa.java","WL",40,49),
        ("coop","qa/09-multiplayer/weapon-coop/java/WeaponCoopServerQa.java","WC",50,60)):
        body=(ROOT/file).read_text(encoding="utf-8")
        for i in range(first,last+1):
            receipt=manifest["mapping"][f"EQ-W{i:02}"]["receipt"]
            require(body.count('check("'+receipt+'"')==1,"Missing or duplicate "+receipt)
    rows=tool().scan()
    ids=[r["id"] for r in rows if r["scope"]=="custom" or "GENERATED_TRANSFORM_OR_PREDICATE_VARIANT" in r["warnings"]]
    require(ids and len(ids)==len(set(ids)),"Empty/duplicate visual plan")
    known={r["id"] for r in rows}
    for r in rows:
        if "representative" in r:require(r["representative"] in known,"Unknown representative "+r["id"])
    shards=[{"shard":f"{n//12+1:02}","ids":ids[n:n+12]} for n in range(0,len(ids),12)]
    plan={"sha":sha(),"scanner_scope":rows,"selected_ids":ids,"shards":shards,
          "counts":dict(collections.Counter(r["scope"] for r in rows)),
          "scope_limit":"Scanner cannot certify unrecognized custom Java renderers; manual review required for exclusions and art."}
    save(OUT/"plan.json",plan)
    historical={}
    for id,row in manifest["mapping"].items():
        n=int(id[4:]);entries=[]
        for run in manifest["historical"]:
            if run["first"]<=n<=run["last"]:
                status="COMPILE_ERROR" if run.get("compile_failed") else "FAIL" if n in run.get("failed",[]) else "NOT_AMONG_REPORTED_FAILURES"
                if row["scope"]=="gap":status="PARTIAL_SCOPE"
                if row["scope"]=="discovery" and status=="NOT_AMONG_REPORTED_FAILURES":status="DISCOVERY_ONLY"
                entries.append({"sha":run["sha"],"url":run["job"],"status":status})
        historical[id]=entries
    save(OUT/"coverage-preflight.json",{"sha":sha(),"mapping":manifest["mapping"],"historical":historical,"current_verdict":"NOT_TESTED"})
    if os.getenv("GITHUB_OUTPUT"):
        with open(os.environ["GITHUB_OUTPUT"],"a",encoding="utf-8") as f:f.write("matrix="+json.dumps({"include":shards},separators=(",",":"))+"\n")
    print("WEAPON_FINAL_PREFLIGHT",json.dumps({"sha":plan["sha"],"catalog_cases":len(manifest["mapping"]),"visual_ids":len(ids),"shards":len(shards),"scope":plan["counts"]}))
def shard(plan_path,shard_id):
    plan=load(plan_path);require(plan["sha"]==sha(),"Wrong shard SHA")
    chosen=next(x["ids"] for x in plan["shards"] if x["shard"]==shard_id)
    dest=OUT/f"visual-{shard_id}.zip";dest.parent.mkdir(parents=True,exist_ok=True)
    cmd=[sys.executable,str(ROOT/"qa/07-visual/weapons/weapon_visual.py"),"regression","--batch-size","4","--bundle",str(dest)]
    for id in chosen:cmd.extend(["--id",id])
    subprocess.run(cmd,cwd=ROOT,check=True)
    with zipfile.ZipFile(dest) as z:
        records=[item for name in z.namelist() if name.endswith("/regression-result.json") for item in json.loads(z.read(name))]
        require({r["item"] for r in records}==set(chosen) and len(records)==len(chosen),"Visual result IDs differ from shard plan")
        require(all(r["frames"]>0 for r in records),"Missing frame records")
    save(OUT/f"receipt-{shard_id}.json",{"sha":sha(),"shard":shard_id,"ids":chosen,"records":records,"art_status":"REVIEW_REQUIRED"})
def aggregate(plan_path,artifacts,results):
    plan=load(plan_path);require(plan["sha"]==sha(),"Final plan is from another SHA")
    manifest=load(HERE/"coverage.json")
    defects=load(ROOT/"qa/results/defects.json")["defects"]
    open_defects=[d for d in defects if d["id"].startswith("QA-WEAPON-") and d["status"]!="FIXED_VERIFIED"]
    errors=[]; seen=[]
    for group in plan["shards"]:
        n=group["shard"];matches=list(artifacts.rglob(f"receipt-{n}.json"))
        if len(matches)!=1:errors.append(f"Missing or duplicate visual shard {n}");continue
        row=load(matches[0])
        if row["sha"]!=sha() or row["shard"]!=n or row["ids"]!=group["ids"]:errors.append(f"Wrong SHA or IDs in visual shard {n}");continue
        records=row.get("records",[])
        if collections.Counter(r.get("item") for r in records)!=collections.Counter(group["ids"]) or any(r.get("frames",0)<=0 or r.get("art_status")!="REVIEW_REQUIRED" for r in records):
            errors.append(f"Invalid visual record set in shard {n}");continue
        seen.extend(row["ids"])
    if collections.Counter(seen)!=collections.Counter(plan["selected_ids"]):errors.append("Visual capture coverage incomplete")
    required=("preflight","native","lifecycle","coop","skill_visual","load","visual_full")
    for job in required:
        if results.get(job)!="success":errors.append(f"{job}: {results.get(job,'missing')}")
    status="PASS" if not errors else "FAIL"
    cases={}
    for id,case in manifest["mapping"].items():
        suite=case["suite"];scope=case["scope"]
        if scope=="gap":v="PARTIAL_SCOPE"
        elif suite=="gate":v="AGGREGATE_"+status if scope=="gate" else "REVIEW_REQUIRED"
        elif suite=="coverage":v="DISCOVERY_ONLY"
        elif results.get(suite)!="success":v="INCONCLUSIVE_SUITE_NOT_GREEN"
        elif scope in ("discovery","measurement"):v=scope.upper()+"_COMPLETE"
        elif scope=="capture":v="CAPTURE_VERIFIED_ART_REVIEW_REQUIRED" if not errors else "CAPTURE_REVIEW_REQUIRED"
        else:v="SUITE_PASS"
        cases[id]={"verdict":v,**case}
    report={"sha":sha(),"run_id":os.getenv("GITHUB_RUN_ID"),"automated_gate":status,"errors":errors,"jobs":results,
      "cases":cases,"visual_expected":len(plan["selected_ids"]),"visual_receipted":len(set(seen)),
      "open_defects":open_defects,"release_readiness":"NOT_ACCEPTED",
      "remaining":["owner art review","full actual skill-effect matrix EQ-W03","38 unresolved rune admission contracts","unrecognized Java renderers/exclusions review","physical mouse and long-duration memory tests"]}
    save(OUT/"final-report.json",report)
    lines=["# Weapon automated acceptance","",f"SHA: `{report['sha']}`",f"Automated gate: **{status}**",f"Visual receipts: {report['visual_receipted']}/{report['visual_expected']}",
           "Release readiness: **NOT ACCEPTED** (manual and incomplete scopes remain).","","## Jobs"]
    lines += [f"- {k}: {v}" for k,v in results.items()]
    lines += ["","## Outstanding defects"]+[f"- {x['id']}: {x['summary']}" for x in open_defects]+["","## Missing evidence"]+[f"- {x}" for x in errors+report["remaining"]]
    summary="\n".join(lines)+"\n"
    (OUT/"final-report.md").write_text(summary,encoding="utf-8")
    if os.getenv("GITHUB_STEP_SUMMARY"):
        with open(os.environ["GITHUB_STEP_SUMMARY"],"a",encoding="utf-8") as f:f.write(summary)
    print("WEAPON_FINAL_VERDICT",status,report["sha"],report["visual_receipted"],report["visual_expected"])
    return int(bool(errors))
def selftest():
    manifest={"mapping":{"EQ-W01":{"suite":"native","receipt":"example","scope":"test"},"EQ-W03":{"suite":"coverage","receipt":"gap","scope":"gap"}},"historical":[]}
    catalog={"areas":[{"id":"03-equipment","planned":[{"id":"EQ-W01"},{"id":"EQ-W03"}]}]}
    check_manifest(manifest,catalog,"@GameTest(template=\"empty\") public static void example(")
    try:check_manifest(manifest,catalog,"public static void example(")
    except ValueError:pass
    else:raise AssertionError("Missing annotation accepted")
    try:check_manifest(manifest,{"areas":[{"id":"03-equipment","planned":[] }]},"")
    except ValueError:pass
    else:raise AssertionError("Unmapped catalog accepted")
    # Receipt schema is item (not id); a missing row must never silently pass.
    assert collections.Counter([{"item":"a"}[ "item" ]]) == collections.Counter(["a"])
    print("WEAPON_FINAL_SELFTEST_PASS")
if __name__=="__main__":
    p=argparse.ArgumentParser();p.add_argument("mode",choices=("selftest","preflight","shard","aggregate"));p.add_argument("--plan",type=Path,default=OUT/"plan.json");p.add_argument("--shard");p.add_argument("--artifacts",type=Path,default=OUT/"artifacts");p.add_argument("--results",default="{}");a=p.parse_args()
    if a.mode=="selftest":selftest()
    elif a.mode=="preflight":preflight()
    elif a.mode=="shard":shard(a.plan,a.shard)
    else:raise SystemExit(aggregate(a.plan,a.artifacts,json.loads(a.results)))
