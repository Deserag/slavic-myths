#!/usr/bin/env python3
"""Verify the desert save/read extraction without changing historical entity baselines."""
import json
from pathlib import Path
import subprocess

ROOT = Path(__file__).resolve().parents[2]
MANIFEST = json.loads((ROOT / "tools/refactoring/desert_persistence_contract.json").read_text(encoding="utf-8"))
DIR = "src/main/java/org/slavicmyths/entity/boss/desert/"

def restore_persistence(fqcn, source):
    name = fqcn.removeprefix("org.slavicmyths.entity.boss.desert.")
    row = MANIFEST["entities"].get(name)
    if row is None:
        return source
    for new, old in (("saveReplacement", "oldSave"), ("loadReplacement", "oldLoad")):
        assert source.count(row[new]) == 1, (name, new)
        source = source.replace(row[new], row[old], 1)
    return source

def verify():
    canonical = (ROOT / (DIR + "persistence/DesertPersistence.java")).read_text(encoding="utf-8")
    rows = MANIFEST["entities"]
    assert len(rows) == 7
    for name, row in rows.items():
        path = DIR + name + ".java"
        old = subprocess.check_output(["git", "show", MANIFEST["baseline"] + ":" + path], cwd=ROOT, text=True, encoding="utf-8")
        current = (ROOT / path).read_text(encoding="utf-8")
        for key in ("oldSave", "oldLoad"):
            assert old.count(row[key]) == 1, (name, key)
        for key in ("saveReplacement", "loadReplacement"):
            assert current.count(row[key]) == 1, (name, key)
        for key in ("saveMethod", "readMethod"):
            assert canonical.count(row[key]) == 1, (name, key)
        save_body = row["oldSave"].split("super.addAdditionalSaveData(n);", 1)[1][:-1]
        assert row["saveMethod"].split("{", 1)[1][:-1] == save_body, name
        read_body = row["oldLoad"].split("super.readAdditionalSaveData(n);", 1)[1][:-1]
        assert read_body.endswith(row["tail"]), name
        read_body = read_body[:-len(row["tail"])]
        if row["armor"]:
            prefix = "var armor=getAttribute(Attributes.ARMOR);"
            assert read_body.startswith(prefix), name
            read_body = read_body[len(prefix):]
        assert row["readMethod"].split("{", 1)[1][:-1] == row["locals"] + read_body + "return " + row["result"] + ";", name
        assert row["loadReplacement"].endswith(row["tail"] + "}"), name
    print("PASS desert persistence: seven exact save/read schemas and original action resets")

if __name__ == "__main__":
    verify()
