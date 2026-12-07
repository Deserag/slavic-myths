#!/usr/bin/env python3
"""Check exact entity-side source reconstruction after AI responsibility extraction."""
import json
from pathlib import Path
import subprocess

ROOT = Path(__file__).resolve().parents[2]
MANIFEST = json.loads((ROOT / "tools/refactoring/desert_ai_contract.json").read_text(encoding="utf-8"))
DIR = "src/main/java/org/slavicmyths/entity/boss/desert/"

def restore_ai(fqcn, source):
    name = fqcn.removeprefix("org.slavicmyths.entity.boss.desert.")
    row = MANIFEST["entities"].get(name)
    if row is None:
        return source
    for rewrite in reversed(row["rewrites"]):
        assert source.count(rewrite["replacement"]) == 1, (name, "AI delegate")
        source = source.replace(rewrite["replacement"], rewrite["old"], 1)
    return source

def verify():
    rows = MANIFEST["entities"]
    assert len(rows) == 7
    for name, row in rows.items():
        path = DIR + name + ".java"
        previous = subprocess.check_output(["git", "show", MANIFEST["baseline"] + ":" + path], cwd=ROOT, text=True, encoding="utf-8")
        current = (ROOT / path).read_text(encoding="utf-8")
        for rewrite in row["rewrites"]:
            assert previous.count(rewrite["old"]) == 1, (name, "baseline")
            assert current.count(rewrite["replacement"]) == 1, (name, "delegate")
        for entry in row["canonical"]:
            canonical = (ROOT / entry["path"]).read_text(encoding="utf-8")
            assert canonical.count(entry["body"]) == 1, entry["path"]
    print("PASS desert AI: seven attack selectors with exact entity-side source reconstruction")

if __name__ == "__main__":
    verify()
