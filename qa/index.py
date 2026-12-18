#!/usr/bin/env python3
"""Read-only central QA inventory and evidence index. Never treats an older PASS as a current one."""
import argparse
import datetime as dt
import json
import os
import pathlib
import urllib.parse
import urllib.request
from collections import Counter
from fnmatch import fnmatchcase
import run

ROOT = pathlib.Path(__file__).resolve().parents[1]
TRACKED = (
    "production-java21.yml", "gameplay-performance-qa.yml",
    "performance-marine-regression.yml", "performance-world-regression.yml",
    "inventory-icon-qa.yml", "qa-scale-census.yml", "qa-journey.yml", "qa-dimensions.yml", "qa-recover-census.yml", "qa-native-witnesses.yml", "qa-release-stability.yml", "qa-layout.yml", "qa-worldgen-survey.yml", "qa-end-natural-routes.yml", "qa-multiplayer-foundation.yml", "qa-multiplayer-skills.yml", "qa-multiplayer-bosses.yml", "qa-multiplayer-containers.yml", "qa-multiplayer-lifecycle.yml", "qa-maritime-multiplayer.yml", "qa-maritime-dedicated.yml", "qa-compatibility.yml", "qa-release-gate.yml", "qa-world-upgrade.yml", "qa-combat-logout.yml", "qa-portal-death.yml", "qa-end-progression.yml", "qa-end-natural-homes.yml", "qa-economy.yml", "qa-civil-systems.yml", "qa-creature-contracts.yml", "qa-resource-gameplay.yml", "qa-homestead.yml", "qa-settlement-economy.yml", "qa-class-progress.yml", "qa-furniture.yml", "qa-survival-chain.yml", "qa-civil-load.yml", "qa-disk-recovery.yml", "qa-release-artifact.yml", "qa-weapon-geometry-fixes.yml", "weapon-visual-regression.yml", "qa-weapon-final.yml",
)
def now():
    return dt.datetime.now(dt.timezone.utc).isoformat()

def api(path, token, repo):
    url = "https://api.github.com/repos/" + repo + "/" + path
    req = urllib.request.Request(url, headers={
        "Authorization": "Bearer " + token,
        "Accept": "application/vnd.github+json",
        "X-GitHub-Api-Version": "2022-11-28",
    })
    with urllib.request.urlopen(req, timeout=60) as response:
        return json.load(response)

def pages(path, key, token, repo, limit=20):
    for page in range(1, limit + 1):
        sep = "&" if "?" in path else "?"
        data = api(path + sep + "per_page=100&page=" + str(page), token, repo)
        rows = data[key]
        yield from rows
        if len(rows) < 100:
            return
    raise RuntimeError("Pagination limit reached: " + path)

def state(status, conclusion):
    if status != "completed":
        return {"queued":"QUEUED", "pending":"QUEUED", "in_progress":"RUNNING",
                "waiting":"QUEUED", "requested":"QUEUED"}.get(status, "UNFINISHED")
    return {"success":"PASS","failure":"FAIL","cancelled":"CANCELLED",
            "timed_out":"ERROR","skipped":"SKIP","neutral":"NEUTRAL",
            "action_required":"ERROR","stale":"STALE"}.get(conclusion,"UNKNOWN")

def row_job(j):
    return {"name":j["name"], "id":j["id"], "status":state(j["status"],j.get("conclusion")),
            "url":j.get("html_url"), "started_at":j.get("started_at"),
            "completed_at":j.get("completed_at"),
            "failed_steps":[s["name"] for s in j.get("steps",[]) if s.get("conclusion")=="failure"]}

def ci_index(repo, token, branch):
    workflows=list(pages("actions/workflows","workflows",token,repo))
    # Bounded global scan gives all workflows a latest observed state without
    # one API call per historical workflow. Missing evidence is NOT_OBSERVED.
    recent={}
    for page in range(1,4):
        rows=api("actions/runs?branch="+urllib.parse.quote(branch,safe="")+"&per_page=100&page="+str(page),token,repo)["workflow_runs"]
        for r in rows:
            recent.setdefault(r["workflow_id"],{"run_id":r["id"],"commit":r["head_sha"],
                              "status":state(r["status"],r.get("conclusion")),"url":r["html_url"],
                              "updated_at":r["updated_at"]})
        if len(rows)<100:
            break
    history=[]
    for w in workflows:
        if pathlib.PurePosixPath(w["path"]).name not in TRACKED:
            continue
        p="actions/workflows/"+str(w["id"])+"/runs?branch="+urllib.parse.quote(branch,safe="")+"&per_page=3"
        for r in api(p,token,repo)["workflow_runs"]:
            jobs=[row_job(j) for j in pages("actions/runs/"+str(r["id"])+"/jobs?filter=latest","jobs",token,repo)]
            history.append({"workflow":w["name"],"path":w["path"],"run_id":r["id"],
                            "attempt":r["run_attempt"],"commit":r["head_sha"],
                            "status":state(r["status"],r.get("conclusion")),
                            "url":r["html_url"],"updated_at":r["updated_at"],"jobs":jobs})
    return {"repository":repo,"branch":branch,
            "inventory_scope":"Latest observed run among up to 300 recent branch runs; absence is not evidence of failure or PASS.",
            "workflow_inventory":[dict({k:w.get(k) for k in ("id","name","path","state","html_url")}, latest_observed=recent.get(w["id"],{"status":"NOT_OBSERVED"})) for w in workflows],
            "tracked_runs":sorted(history,key=lambda r:r["updated_at"],reverse=True)}

def local_index(directory):
    rows=[]
    for p in sorted(directory.glob("*/summary.json")):
        try:
            d=json.loads(p.read_text(encoding="utf-8"))
            results=d.get("results",[])
            rows.append({"file":str(p.relative_to(ROOT)) if p.is_relative_to(ROOT) else str(p),
                         "commit":d.get("commit"),"dirty":bool(d.get("git_status")),
                         "finished_utc":d.get("finished_utc"),"selected":d.get("selected",[]),
                         "results":[{k:r.get(k) for k in ("name","status","reason","seconds","metrics")} for r in results]})
        except (OSError,ValueError,TypeError) as e:
            rows.append({"file":str(p),"error":str(e)})
    return rows

def markdown(d):
    lines=["# Slavic Myths QA index", "", "Generated UTC: "+d["generated_utc"],
           "", "PASS means the named check passed on its recorded SHA, not full release approval.",
           "", "## Runnable scenarios", ""]
    for area in d["areas"]:
        names=[n for n,s in d["scenarios"].items() if s["area"]==area["id"]]
        lines.append("- **"+area["id"]+" "+area["title"]+"**: "+str(len(names))+" runnable; "+str(len(area["planned"]))+" planned.")
    lines+=["","## Execution groups",""]
    for g,ids in d["groups"].items():
        lines.append("- **"+g+"**: "+", ".join(ids))
    lines += ["","## Verified historical receipts",""]
    for h in d["verified_history"]:
        lines.append("- "+h["name"]+" — "+h["status"]+" — "+h["commit"]+" — "+h.get("url","local report")+" — "+h.get("scope",""))
    lines += ["","## Defect registry",""]
    for issue in d["defects"]:
        lines.append("- "+issue["id"]+" — "+issue["status"]+" — "+issue["classification"]+" — "+issue["summary"]+" — [evidence]("+issue["evidence"]+")")
    if "ci" in d:
        lines += ["","## Recent tracked CI runs","","| Workflow | SHA | State | Jobs |","|---|---|---|---|"]
        for r in d["ci"]["tracked_runs"]:
            counts=Counter(j["status"] for j in r["jobs"])
            lines.append("| ["+r["workflow"]+"]("+r["url"]+") | "+r["commit"][:12]+" | "+r["status"]+" | "+", ".join(str(v)+" "+k for k,v in sorted(counts.items()))+" |")
        lines += ["","## Registered CI workflows",""]
        for w in d["ci"]["workflow_inventory"]:
            latest=w["latest_observed"]
            lines.append("- ["+w["name"]+"]("+w["html_url"]+") — "+w["state"]+" — "+latest["status"]+" — "+latest.get("commit","")[:12]+" — "+w["path"])
    lines += ["","## Local runs",""]
    for r in d["local_runs"]:
        if "error" in r:
            lines.append("- "+r["file"]+" — ERROR: "+r["error"])
        else:
            c=Counter(x["status"] for x in r["results"])
            lines.append("- "+r["file"]+" — "+str(r["commit"])+" — "+str(dict(c))+
                         (" — dirty" if r["dirty"] else "")+(" — incomplete" if not r["finished_utc"] else ""))
    return "\n".join(lines)+"\n"

def load_areas(specs):
    manifest=json.loads((ROOT/"qa/catalog.json").read_text(encoding="utf-8"))
    owners={}
    planned=set()
    for area in manifest["areas"]:
        if not (ROOT/"qa"/area["folder"]).is_dir():
            raise ValueError("Missing QA area "+area["folder"])
        for pattern in area["runner_patterns"]:
            matches=[n for n in specs if fnmatchcase(n,pattern)]
            if not matches:
                raise ValueError("Unmatched test pattern "+pattern)
            for name in matches:
                if name in owners:
                    raise ValueError("Duplicate owner for "+name)
                owners[name]=area["id"]
        for item in area["planned"]:
            if item["id"] in planned or item["id"] in specs:
                raise ValueError("Duplicate planned ID "+item["id"])
            planned.add(item["id"])
            if item["status"] not in {"PLANNED", "NOT_TESTED"} or not item["pass_criteria"]:
                raise ValueError("Invalid planned test "+item["id"])
    if set(owners)!=set(specs):
        raise ValueError("Unclassified tests: "+str(sorted(set(specs)-set(owners))))
    return manifest,owners

def self_test():
    assert state("in_progress",None)=="RUNNING"
    assert state("completed","success")=="PASS"
    assert state("completed","failure")=="FAIL"
    assert state("completed","cancelled")=="CANCELLED"
    assert state("queued",None)!="PASS"
    assert state("completed",None)=="UNKNOWN"
    specs=run.catalog(run.OUT/"index")
    assert all(n in specs for names in run.GROUPS.values() for n in names)
    assert all(dep in specs for deps in run.DEPS.values() for dep in deps)
    assert len(specs)==len(set(specs))
    load_areas(specs)
    print("QA index self-test PASS")

def main():
    p=argparse.ArgumentParser()
    p.add_argument("--ci",action="store_true")
    p.add_argument("--repo",default=os.environ.get("GITHUB_REPOSITORY","Deserag/slavic-myths"))
    p.add_argument("--branch",default="main")
    p.add_argument("--out",type=pathlib.Path,default=ROOT/"qa/output"/"index")
    p.add_argument("--self-test",action="store_true")
    a=p.parse_args()
    if a.self_test:
        self_test()
        return
    specs=run.catalog(run.OUT/"index")
    manifest,owners=load_areas(specs)
    d={"schema":2,"generated_utc":now(),"areas":manifest["areas"],"groups":run.GROUPS,"dependencies":run.DEPS,
       "scenarios":{n:{"area":owners[n],"command":s[0],"kind":s[1],"directory":s[2],"timeout_s":s[3]} for n,s in specs.items()},
       "verified_history":json.loads((ROOT/"qa/results/verified.json").read_text(encoding="utf-8"))["receipts"],
       "defects":json.loads((ROOT/"qa/results/defects.json").read_text(encoding="utf-8"))["defects"],
       "local_runs":local_index(run.OUT)}
    if a.ci:
        token=os.environ.get("GH_TOKEN")
        if not token:
            p.error("GH_TOKEN required for read-only CI indexing")
        d["ci"]=ci_index(a.repo,token,a.branch)
    a.out.mkdir(parents=True,exist_ok=True)
    (a.out/"index.json").write_text(json.dumps(d,ensure_ascii=False,indent=2)+"\n",encoding="utf-8")
    (a.out/"index.md").write_text(markdown(d),encoding="utf-8")
    print("QA_INDEX",a.out/"index.json",len(specs),"runnable scenarios")

if __name__=="__main__":
    main()
