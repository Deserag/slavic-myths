#!/usr/bin/env python3
"""Verify canonical QA layout, catalog and known executable path references."""
from pathlib import Path
import subprocess
import json
import run
import index

ROOT=run.ROOT

def main():
    tracked=subprocess.check_output(["git","ls-files","-z"],cwd=ROOT).decode().split("\0")
    manifest=json.loads((ROOT/"qa/migration.json").read_text(encoding="utf-8"))
    for m in manifest["moved"]:
        assert (ROOT/m["to"]).is_file(),m
        assert m["from"] not in tracked,m
    assert not any(p.startswith(("temporary-testing/","reports/","qa-reports/")) for p in tracked)
    assert not any(p.startswith("qa/output/") for p in tracked)
    subprocess.run(["git","check-ignore","qa/output/probe.log"],cwd=ROOT,check=True)
    specs=run.catalog(run.OUT/"layout")
    index.load_areas(specs)
    for n,(cmd,kind,directory,timeout) in specs.items():
        for arg in cmd:
            if arg.startswith("qa/") and arg.endswith((".py",".gradle")):
                assert (ROOT/arg).is_file(),(n,arg)
    for p in [ROOT/"build.gradle",ROOT/"tools/end-gallery/gallery.init.gradle",*sorted((ROOT/".github/workflows").glob("*.yml"))]:
        s=p.read_text(encoding="utf-8")
        for old in ("temporary-testing/","reports/weapon-","reports/weapon_","qa-reports/","tools/performance-qa.gradle"):
            assert old not in s,(p,old)
    print("QA_LAYOUT_PASS",len(specs),"runnable scenarios",len(manifest["moved"]),"moved sources")
if __name__=="__main__":
    main()
