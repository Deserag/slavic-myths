#!/usr/bin/env python3
"""Whole-branch Poloz component reverse consumers, including tools and client adapters."""
from pathlib import Path
from collections import defaultdict
import re
import subprocess

ROOT=Path(__file__).resolve().parents[2]
NAMES=("GreatPoloz","PolozGlob","PolozPart","PolozStoneSpike","PolozRules","PolozEvent","PolozEvents","PolozMinions","PolozRegistration","PolozContent","PolozWorldImpact","PolozAim","PolozVisualConfig","PolozRewards","PolozTrophy","MorHorn")
def main():
    pattern=re.compile(r"\b(?:"+"|".join(NAMES)+r")\b")
    rows=defaultdict(list)
    paths=subprocess.check_output(["git","ls-files","-z"],cwd=ROOT).decode().split("\0")
    for path in paths:
        if not path.startswith(("src/main/java/","src/main/resources/","tools/","gradle/",".github/workflows/","build.gradle")) or not path.endswith((".java",".py",".gradle",".yml",".yaml",".sh",".ps1",".json",".toml")):
            continue
        if path== "tools/refactoring/poloz_component_inventory.py":
            continue
        for name in sorted(set(pattern.findall((ROOT/path).read_text(encoding="utf-8",errors="replace")))):
            rows[name].append(path)
    out=ROOT/"build/reports/refactoring/poloz-component-consumers.txt"
    out.parent.mkdir(parents=True,exist_ok=True)
    lines=[name+" : "+" | ".join(rows[name]) for name in NAMES]
    out.write_text("\n".join(lines)+"\n",encoding="utf-8")
    for line in lines: print("POLOZ_COMPONENT",line)
    print("Poloz lexical consumer inventory:",len(NAMES),"symbols,",sum(map(len,rows.values())),"references")
if __name__=="__main__":main()
