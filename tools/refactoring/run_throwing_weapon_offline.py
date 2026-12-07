#!/usr/bin/env python3
"""Verify native item parity and pure throw arithmetic with Java 21; never starts a game."""
from pathlib import Path
import hashlib
import json
import os
import shutil
import subprocess

ROOT = Path(__file__).resolve().parents[2]


def java_tool(name):
    if os.environ.get("JAVA_HOME"):
        return str(Path(os.environ["JAVA_HOME"]) / "bin" / (name + (".exe" if os.name == "nt" else "")))
    return shutil.which(name) or name


def main():
    fixture = json.loads((ROOT / "tools/refactoring/fixtures/throwing-weapon-extraction.json").read_text(encoding="utf-8"))
    restored = (ROOT / fixture["source"]).read_text(encoding="utf-8")
    for change in reversed(fixture["replacements"]):
        if restored.count(change["replacement"]) != 1:
            raise AssertionError("Missing or duplicated item delegation: " + change["replacement"])
        restored = restored.replace(change["replacement"], change["original"])
    if hashlib.sha256(restored.encode()).hexdigest() != fixture["normalized_sha256"]:
        raise AssertionError("Item changed outside the proven calculation extraction")
    target = ROOT / "build/refactoring/throwing-weapon"
    target.mkdir(parents=True, exist_ok=True)
    files = ["src/main/java/org/slavicmyths/combat/throwing/ThrowingWeaponRules.java",
             "tools/refactoring/ThrowingWeaponRulesOffline.java"]
    subprocess.run([java_tool("javac"), "--release", "21", "-encoding", "UTF-8", "-d", str(target), *files], cwd=ROOT, check=True)
    subprocess.run([java_tool("java"), "-cp", str(target), "org.slavicmyths.refactoring.ThrowingWeaponRulesOffline"], cwd=ROOT, check=True)
    print("PASS: complete item source matches baseline after reversing seven declared substitutions")


if __name__ == "__main__":
    main()
