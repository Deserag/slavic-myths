#!/usr/bin/env python3
"""Verify summon and flock extraction call sites without resetting migration baselines."""
from pathlib import Path
import json
import subprocess
from badlands_vulture_encounter_contract import restore_boss_flock_transaction

ROOT = Path(__file__).resolve().parents[2]
MANIFEST = json.loads((ROOT / "tools/refactoring/badlands_encounter_contract.json").read_text(encoding="utf-8"))

def restore_badlands_encounter(fqcn, source):
    row = MANIFEST["entities"].get(fqcn)
    if row is None:
        return source
    for rewrite in reversed(row["rewrites"]):
        assert source.count(rewrite["replacement"]) == 1, fqcn
        source = source.replace(rewrite["replacement"], rewrite["old"], 1)
    return source

def verify():
    rows = MANIFEST["entities"]
    assert len(rows) == 4 and sum(len(r["rewrites"]) for r in rows.values()) == 7
    for name, row in rows.items():
        old = subprocess.check_output(["git", "show", MANIFEST["baseline"] + ":" + row["path"]], cwd=ROOT, text=True, encoding="utf-8")
        new = (ROOT / row["path"]).read_text(encoding="utf-8")
        canonical = (ROOT / row["canonicalPath"]).read_text(encoding="utf-8")
        if name == "org.slavicmyths.entity.boss.badlands.GriffonBoss":
            canonical = restore_boss_flock_transaction(canonical)
        for rewrite in row["rewrites"]:
            assert old.count(rewrite["old"]) == 1, name
            assert new.count(rewrite["replacement"]) == 1, name
            assert canonical.count(rewrite["canonical"]) == 1, name
    print("PASS Badlands encounter: seven summon/flock methods across four bosses")

if __name__ == "__main__":
    verify()
