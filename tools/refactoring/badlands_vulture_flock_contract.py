#!/usr/bin/env python3
"""Check flock membership, retaliation/propagation and reused flight adapter."""
import json
from pathlib import Path
import subprocess

ROOT = Path(__file__).resolve().parents[2]
M = json.loads((ROOT / "tools/refactoring/badlands_vulture_flock_contract.json").read_text(encoding="utf-8"))
OWNER = "org.slavicmyths.entity.boss.badlands.GriffonVulture"

def restore_vulture_flock(fqcn, source):
    if fqcn != OWNER:
        return source
    for rewrite in reversed(M["rewrites"]):
        assert source.count(rewrite["replacement"]) == 1
        source = source.replace(rewrite["replacement"], rewrite["old"], 1)
    return source

def verify():
    before = subprocess.check_output(["git","show",M["baseline"]+":"+M["path"]],cwd=ROOT,text=True,encoding="utf-8")
    after = (ROOT / M["path"]).read_text(encoding="utf-8")
    assert restore_vulture_flock(OWNER,after) == before
    canonical = (ROOT / M["canonical"]).read_text(encoding="utf-8")
    assert canonical.count(M["helper"]) == 1
    assert after.count("new GriffonVultureFlightAI.State(){") == 1
    print("PASS natural flock membership, retaliation, propagation and flight adapter reuse")

if __name__ == "__main__":
    verify()
