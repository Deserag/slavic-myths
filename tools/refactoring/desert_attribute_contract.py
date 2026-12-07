#!/usr/bin/env python3
"""Verify the exact family attribute extraction, retaining old migration baselines."""
import json
from pathlib import Path
import re
import subprocess

ROOT = Path(__file__).resolve().parents[2]
MANIFEST = json.loads((ROOT / "tools/refactoring/desert_attribute_contract.json").read_text(encoding="utf-8"))
DIR = "src/main/java/org/slavicmyths/entity/boss/desert/"
IMPORT = "\nimport org.slavicmyths.entity.boss.desert.rules.DesertEntityAttributes;"

def restore_attributes(fqcn, source):
    name = fqcn.removeprefix("org.slavicmyths.entity.boss.desert.")
    row = MANIFEST["entities"].get(name)
    if row is None:
        return source
    assert source.count(row["replacement"]) == 1, (name, "attribute facade")
    return source.replace(row["replacement"], row["old"], 1)

def verify():
    canonical = (ROOT / (DIR + "rules/DesertEntityAttributes.java")).read_text(encoding="utf-8")
    rows = MANIFEST["entities"]
    assert len(rows) == 7
    assert canonical.count("Monster.createMonsterAttributes()") == len(rows)
    for name, row in rows.items():
        path = DIR + name + ".java"
        old = subprocess.check_output(["git", "show", MANIFEST["baseline"] + ":" + path], cwd=ROOT, text=True, encoding="utf-8")
        assert old.count(row["old"]) == 1, name
        current = (ROOT / path).read_text(encoding="utf-8")
        assert current.count(row["replacement"]) == 1 and IMPORT in current, name
        assert canonical.count(row["canonical"]) == 1, name
        # Independently compare the original builder expression, allowing only
        # qualification of the original rule constants in the new package.
        actual = row["canonical"].split("{", 1)[1]
        previous = row["old"].split("{", 1)[1]
        assert re.sub(r"\b(?:Ant|Hala|Indrik|Lamya|StormIdol)Rules\.", "", actual) == previous, name
        assert "Monster.createMonsterAttributes()" not in current, name
    print("PASS desert default attributes: seven builders, eight registered entities")

if __name__ == "__main__":
    verify()
