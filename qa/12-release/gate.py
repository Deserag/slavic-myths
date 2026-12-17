#!/usr/bin/env python3
"""Collect candidate-SHA evidence; never substitute historical success."""
import argparse,json,os,pathlib,urllib.parse,urllib.request,re
from collections import Counter
ROOT=pathlib.Path(__file__).resolve().parents[2]
def main():
    p=argparse.ArgumentParser()
    p.add_argument("--sha",required=True);p.add_argument("--strict",action="store_true")
    args=p.parse_args()
    if not re.fullmatch(r"[a-f0-9]{40}",args.sha):raise SystemExit("Full candidate SHA required")
    repo=os.environ["GITHUB_REPOSITORY"];token=os.environ["GITHUB_TOKEN"]
    manifest=json.loads((ROOT/"qa/12-release/required.json").read_text())
    rows=[]
    for name in manifest["required"]:
        query=urllib.parse.urlencode({"head_sha":args.sha,"per_page":100})
        req=urllib.request.Request(f"https://api.github.com/repos/{repo}/actions/workflows/{name}/runs?{query}",headers={"Authorization":"Bearer "+token,"Accept":"application/vnd.github+json","X-GitHub-Api-Version":"2022-11-28"})
        try:
            with urllib.request.urlopen(req,timeout=30) as response:data=json.load(response)
            runs=[r for r in data["workflow_runs"] if r["head_sha"]==args.sha]
            r=max(runs,key=lambda x:(x["run_number"],x["run_attempt"])) if runs else None
            status=("MISSING" if r is None else "RUNNING" if r["status"]!="completed" else "PASS" if r["conclusion"]=="success" else str(r["conclusion"]).upper())
            rows.append({"workflow":name,"status":status,"url":r["html_url"] if r else None})
        except Exception as error:rows.append({"workflow":name,"status":"ERROR","error":str(error)})
    defects=json.loads((ROOT/"qa/results/defects.json").read_text())["defects"]
    open_ids=[d["id"] for d in defects if d["status"]!="FIXED_VERIFIED"]
    passed=all(r["status"]=="PASS" for r in rows) and not open_ids and not manifest["unclosed_coverage"]
    report={"sha":args.sha,"status":"PASS" if passed else "INCOMPLETE","counts":dict(Counter(r["status"] for r in rows)),"workflows":rows,"open_defects":open_ids,"unclosed_coverage":manifest["unclosed_coverage"]}
    out=ROOT/"qa/output/release-gate";out.mkdir(parents=True,exist_ok=True)
    (out/"result.json").write_text(json.dumps(report,indent=2)+"\n")
    print(json.dumps(report,indent=2))
    if args.strict and not passed:raise SystemExit(1)
if __name__=="__main__":main()
