#!/usr/bin/env python3
"""Verify the interleaved registration order and unchanged factory expressions."""
import json
from pathlib import Path
import subprocess

ROOT = Path(__file__).resolve().parents[2]
MANIFEST = json.loads((ROOT / "tools/refactoring/badlands_registry_contract.json").read_text(encoding="utf-8"))

def restore_badlands_registry(path, source):
    if path != MANIFEST["path"]:
        return source
    for row in MANIFEST["rows"]:
        assert source.count(row["replacement"]) == 1, row["name"]
        source = source.replace(row["replacement"], row["old"], 1)
    return source

def verify():
    path = MANIFEST["path"]
    old = subprocess.check_output(["git", "show", MANIFEST["baseline"] + ":" + path], cwd=ROOT, text=True, encoding="utf-8")
    new = (ROOT / path).read_text(encoding="utf-8")
    canonical = (ROOT / MANIFEST["canonical"]).read_text(encoding="utf-8")
    rows = MANIFEST["rows"]
    assert restore_badlands_registry(path, new).replace("\nimport org.slavicmyths.entity.registry.BadlandsEntityRegistry;", "", 1) == old
    assert sum(row["kind"] == "factory" for row in rows) == 11
    assert sum(row["kind"] == "attributes" for row in rows) == 10
    for row in rows:
        assert old.count(row["old"]) == 1
        assert canonical.count(row["canonical"]) == 1, row["name"]
        if row["kind"] == "factory":
            expected = row["old"].split("=", 1)[1].strip()
            actual = row["canonical"].split("{return ", 1)[1][:-1].replace("entities.register(", "ENTITIES.register(", 1)
            assert expected == actual, row["name"]
        else:
            expected = row["old"].strip().replace(row["name"] + ".get()", "holder.get()", 1)
            assert expected == row["canonical"].split("{", 1)[1][:-1], row["name"]
    assert canonical.count("entities.register(") == 11 and "ModItems" not in canonical
    print("PASS Badlands entity registry: eleven exact factories, ten attribute callbacks, original interleaved order")

if __name__ == "__main__":
    verify()
