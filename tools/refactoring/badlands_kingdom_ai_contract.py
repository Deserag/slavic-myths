#!/usr/bin/env python3
"""Preserve original kingdom AI call sites and native goal registration."""
import json
from pathlib import Path
import subprocess
from badlands_area_combat_contract import restore_badlands_area
from badlands_copper_hazard_contract import restore_copper_hazards

ROOT = Path(__file__).resolve().parents[2]
MANIFEST = json.loads((ROOT / "tools/refactoring/badlands_kingdom_ai_contract.json").read_text(encoding="utf-8"))

def restore_kingdom_ai(fqcn, source):
    row = MANIFEST["entities"].get(fqcn)
    if row is None:
        return source
    for rewrite in row["rewrites"]:
        assert source.count(rewrite["replacement"]) == 1, fqcn
        source = source.replace(rewrite["replacement"], rewrite["old"], 1)
    if "removed" in row:
        assert source.count(row["anchor"]) == 1 and row["removed"] not in source, fqcn
        source = source.replace(row["anchor"], row["anchor"] + row["removed"], 1)
    return source

def main():
    for fqcn, row in MANIFEST["entities"].items():
        old = subprocess.check_output(["git", "show", MANIFEST["baseline"] + ":" + row["path"]], cwd=ROOT, text=True, encoding="utf-8")
        new = (ROOT / row["path"]).read_text(encoding="utf-8")
        restored = restore_kingdom_ai(fqcn, restore_copper_hazards(fqcn, restore_badlands_area(fqcn,new)))
        restored = restored.replace("\nimport org.slavicmyths.entity.boss.badlands.ai.CopperMistressAttackAI;", "").replace("\nimport org.slavicmyths.entity.boss.badlands.ai.MalachiteMineGoal;", "")
        assert restored == old, fqcn
    print("PASS kingdom AI call-site and mining goal registration parity")

if __name__ == "__main__":
    main()
