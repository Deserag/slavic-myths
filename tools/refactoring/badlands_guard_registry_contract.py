#!/usr/bin/env python3
"""Preserve MalachiteGuard's independent bootstrap point and attribute builder."""
from pathlib import Path
import json
import subprocess
from badlands_kingdom_ai_contract import restore_kingdom_ai

ROOT = Path(__file__).resolve().parents[2]
M = json.loads((ROOT / "tools/refactoring/badlands_guard_registry_contract.json").read_text(encoding="utf-8"))

def restore_badlands_guard(fqcn, source):
    if fqcn != "org.slavicmyths.entity.boss.badlands.kingdom.MalachiteGuard":
        return source
    for new, old in (("newField", "oldField"), ("newCallback", "oldCallback")):
        assert source.count(M[new]) == 1, new
        source = source.replace(M[new], M[old], 1)
    return source

def verify():
    before = subprocess.check_output(["git", "show", M["baseline"] + ":" + M["path"]], cwd=ROOT, text=True, encoding="utf-8")
    after = (ROOT / M["path"]).read_text(encoding="utf-8")
    after = restore_kingdom_ai("org.slavicmyths.entity.boss.badlands.kingdom.MalachiteGuard", after)
    after = after.replace("\nimport org.slavicmyths.entity.boss.badlands.ai.MalachiteMineGoal;", "", 1)
    assert restore_badlands_guard("org.slavicmyths.entity.boss.badlands.kingdom.MalachiteGuard", after).replace("\nimport org.slavicmyths.entity.registry.BadlandsEntityRegistry;", "", 1) == before
    registry = (ROOT / M["registry"]).read_text(encoding="utf-8")
    attributes = (ROOT / M["attributes"]).read_text(encoding="utf-8")
    assert registry.count(M["factory"]) == 1 and registry.count(M["attr"]) == 1
    assert attributes.count(M["guardAttr"]) == 1
    body = M["factory"].split("{return ", 1)[1][:-2]
    body = body.replace("entities.register(", "ModEntities.ENTITIES.register(", 1).replace("org.slavicmyths.entity.boss.badlands.kingdom.MalachiteGuard.", "").replace("org.slavicmyths.entity.boss.badlands.kingdom.MalachiteGuard::new", "MalachiteGuard::new")
    assert body == M["oldField"]
    print("PASS MalachiteGuard: original independent registry and attribute bootstrap")

if __name__ == "__main__":
    verify()
