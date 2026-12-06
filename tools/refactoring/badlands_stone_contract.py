#!/usr/bin/env python3
"""Verify one authoritative petrification implementation and forwarding API."""
from pathlib import Path
import re
import subprocess

ROOT = Path(__file__).resolve().parents[2]
BASELINE = "490cba06e72d43cd2ff7c75676573cd4a7543562"
JAVA = "src/main/java/org/slavicmyths/"
OLD = JAVA + "badlands/BasiliskStone.java"
NEW = JAVA + "entity/boss/badlands/effect/BasiliskStone.java"
FQ = "org.slavicmyths.entity.boss.badlands.effect.BasiliskStone"

def main():
    before = subprocess.check_output(["git", "show", BASELINE + ":" + OLD], cwd=ROOT, text=True, encoding="utf-8")
    canonical = (ROOT / NEW).read_text(encoding="utf-8")
    facade = (ROOT / OLD).read_text(encoding="utf-8")
    assert canonical == before.replace("package org.slavicmyths.badlands;", "package org.slavicmyths.entity.boss.badlands.effect;\nimport org.slavicmyths.badlands.BasiliskAntidote;", 1)
    methods = re.findall(r"^\s*public static (\w+) (\w+)\(([^)]*)\)\s*\{", before, re.M)
    assert len(methods) == 13
    for result, name, params in methods:
        parts = [p.strip() for p in params.split(",")]
        args = ", ".join(p.split()[-1] for p in parts)
        statement = ("" if result == "void" else "return ") + FQ + "." + name + "(" + args + ");"
        signature = "public static " + result + " " + name + "(" + ", ".join(parts) + ") { " + statement + " }"
        assert facade.count(signature) == 1, name
    assert facade.count("public static ") == len(methods)
    assert "getPersistentData()" not in facade
    print("PASS Basilisk petrification: exact canonical source and thirteen forwarding APIs")

if __name__ == "__main__":
    main()
