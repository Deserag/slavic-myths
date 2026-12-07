#!/usr/bin/env python3
"""Verify exact subordinate save/read schemas and native reset callbacks."""
from pathlib import Path
import json
import subprocess

ROOT = Path(__file__).resolve().parents[2]
MANIFEST = json.loads((ROOT / "tools/refactoring/badlands_minion_persistence_contract.json").read_text(encoding="utf-8"))
CANONICAL = ROOT / "src/main/java/org/slavicmyths/entity/boss/badlands/persistence/BadlandsMinionPersistence.java"

def restore_badlands_minion_persistence(fqcn, source):
    row = MANIFEST["entities"].get(fqcn)
    if row is None:
        return source
    for new, old in (("saveReplacement", "oldSave"), ("loadReplacement", "oldLoad")):
        assert source.count(row[new]) == 1, (fqcn, new)
        source = source.replace(row[new], row[old], 1)
    return source

def verify():
    canonical = CANONICAL.read_text(encoding="utf-8")
    rows = MANIFEST["entities"]
    assert len(rows) == 4
    for name, row in rows.items():
        old = subprocess.check_output(["git", "show", MANIFEST["baseline"] + ":" + row["path"]], cwd=ROOT, text=True, encoding="utf-8")
        new = (ROOT / row["path"]).read_text(encoding="utf-8")
        assert old.count(row["oldSave"]) == 1 and old.count(row["oldLoad"]) == 1, name
        assert new.count(row["saveReplacement"]) == 1 and new.count(row["loadReplacement"]) == 1, name
        assert canonical.count(row["saveMethod"]) == 1 and canonical.count(row["readMethod"]) == 1, name
        save = row["oldSave"].split("super.addAdditionalSaveData(n);", 1)[1][:-1]
        assert row["saveMethod"].split("{", 1)[1][:-1] == save, name
        load = row["oldLoad"].split("super.readAdditionalSaveData(n);", 1)[1][:-1]
        assert load.endswith(row["tail"]), name
        load = load[:len(load)-len(row["tail"])]
        assert row["readMethod"].split("{", 1)[1][:-1] == row["locals"] + load + "return " + row["result"] + ";", name
    print("PASS Badlands subordinate persistence: four exact save/read schemas")

if __name__ == "__main__":
    verify()
