#!/usr/bin/env python3
"""Candidate-SHA release evidence. No historical or partial run can satisfy the gate."""
import argparse
import json
import os
import pathlib
import re
import subprocess
import urllib.parse
import urllib.request
from collections import Counter

ROOT=pathlib.Path(__file__).resolve().parents[2]

def validate_manifest(manifest, root):
    required=manifest["required"]
    gaps=manifest["unclosed_coverage"]
    if manifest.get("schema")!=1 or not isinstance(required,list) or not required:
        raise ValueError("Invalid or empty release workflow manifest")
    if len(set(required))!=len(required):
        raise ValueError("Duplicate required workflows")
    for name in required:
        if not isinstance(name,str) or not re.fullmatch(r"[a-zA-Z0-9_.-]+\.ya?ml",name):
            raise ValueError("Invalid workflow name: "+str(name))
        if not (root/".github/workflows"/name).is_file():
            raise ValueError("Required workflow missing: "+name)
    if not isinstance(gaps,list) or any(not isinstance(g,str) or not g.strip() for g in gaps):
        raise ValueError("Invalid coverage gap list")

def api(path, repo, token):
    request=urllib.request.Request(
        f"https://api.github.com/repos/{repo}/{path}",
        headers={"Authorization":"Bearer "+token,"Accept":"application/vnd.github+json",
                 "X-GitHub-Api-Version":"2022-11-28"})
    with urllib.request.urlopen(request,timeout=30) as response:
        return json.load(response)

def pages(fetch, path, key):
    rows=[]
    for page in range(1,21):
        sep="&" if "?" in path else "?"
        result=fetch(path+sep+f"per_page=100&page={page}")
        batch=result[key]
        rows.extend(batch)
        if len(batch)<100:
            if result.get("total_count",len(rows))>len(rows):
                raise ValueError("Incomplete paginated result: "+path)
            return rows
    raise ValueError("Pagination limit: "+path)

def evaluate_workflow(fetch, name, sha):
    row={"workflow":name,"status":"ERROR","url":None}
    try:
        query=urllib.parse.urlencode({"head_sha":sha})
        runs=pages(fetch,"actions/workflows/"+name+"/runs?"+query,"workflow_runs")
        exact=[r for r in runs if r["head_sha"]==sha]
        if not exact:
            row["status"]="MISSING"
            return row
        r=max(exact,key=lambda x:(x["run_number"],x["run_attempt"]))
        row.update(url=r["html_url"],run_id=r["id"],attempt=r["run_attempt"])
        if r["status"]!="completed":
            row["status"]="RUNNING"
            return row
        if r.get("conclusion")!="success":
            row["status"]=str(r.get("conclusion") or "UNKNOWN").upper()
            return row
        jobs=pages(fetch,f"actions/runs/{r['id']}/jobs?filter=latest","jobs")
        row["jobs"]=[{"name":j["name"],"id":j["id"],"status":j["status"],
                      "conclusion":j.get("conclusion")} for j in jobs]
        # A green workflow alone can conceal skipped or neutral jobs. All
        # required workflow jobs must execute successfully; no implicit skip waiver.
        row["status"]="PASS" if jobs and all(j["status"]=="completed" and j.get("conclusion")=="success"
                                           for j in jobs) else "INCOMPLETE_JOBS"
        return row
    except Exception as error:
        row.update(status="ERROR",error=str(error))
        return row

def evaluate(fetch, manifest, defects, sha):
    rows=[evaluate_workflow(fetch,name,sha) for name in manifest["required"]]
    open_ids=[d["id"] for d in defects if d["status"]!="FIXED_VERIFIED"]
    passed=bool(rows) and all(r["status"]=="PASS" for r in rows) and not open_ids and not manifest["unclosed_coverage"]
    return {"sha":sha,"status":"PASS" if passed else "INCOMPLETE",
            "counts":dict(Counter(r["status"] for r in rows)),"workflows":rows,
            "open_defects":open_ids,"unclosed_coverage":manifest["unclosed_coverage"]}

def main():
    p=argparse.ArgumentParser()
    p.add_argument("--sha",required=True)
    p.add_argument("--strict",action="store_true")
    args=p.parse_args()
    if not re.fullmatch(r"[a-f0-9]{40}",args.sha):
        raise SystemExit("Full candidate SHA required")
    checked_out=subprocess.check_output(["git","rev-parse","HEAD"],cwd=ROOT,text=True).strip()
    if checked_out!=args.sha:
        raise SystemExit("Manifest/defects must come from the exact candidate checkout")
    manifest=json.loads((ROOT/"qa/12-release/required.json").read_text())
    validate_manifest(manifest,ROOT)
    defects=json.loads((ROOT/"qa/results/defects.json").read_text())["defects"]
    repo=os.environ["GITHUB_REPOSITORY"]
    token=os.environ["GITHUB_TOKEN"]
    report=evaluate(lambda path:api(path,repo,token),manifest,defects,args.sha)
    out=ROOT/"qa/output/release-gate"
    out.mkdir(parents=True,exist_ok=True)
    (out/"result.json").write_text(json.dumps(report,indent=2)+"\n")
    print(json.dumps(report,indent=2))
    print("RELEASE_GATE",report["status"],"workflow_counts",report["counts"])
    if args.strict and report["status"]!="PASS":
        raise SystemExit(1)

if __name__=="__main__":
    main()
