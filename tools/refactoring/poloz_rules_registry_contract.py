#!/usr/bin/env python3
"""Verify canonical Poloz rules, exact native attributes and original registry order."""
import json
from pathlib import Path
import subprocess

ROOT = Path(__file__).resolve().parents[2]
M = json.loads((ROOT / "tools/refactoring/poloz_rules_registry_contract.json").read_text(encoding="utf-8"))
OWNER = "org.slavicmyths.entity.boss.serpent.poloz.GreatPoloz"

def old(path):
    return subprocess.check_output(["git","show",M["baseline"]+":"+path],cwd=ROOT,text=True,encoding="utf-8")

def current(path):
    return (ROOT / path).read_text(encoding="utf-8")

def replace_once(source, after, before):
    assert source.count(after) == 1, after
    return source.replace(after,before,1)

def restore_poloz_attributes(fqcn, source):
    if fqcn != OWNER:
        return source
    row=M["boss"]
    return replace_once(source,row["newAttr"],row["oldAttr"])

def restore_poloz_registry(path,source):
    if path != M["content"]["path"]:
        return source
    for row in M["content"]["rows"]:
        source=replace_once(source,row["newExpression"],row["expression"])
    return source

def verify():
    rules=M["rules"]
    assert current(rules["canonical"]).replace("package org.slavicmyths.entity.boss.serpent.poloz.rules;","package org.slavicmyths.poloz;",1)==old(rules["old"])
    assert current(rules["old"])==rules["facade"]
    boss=M["boss"]
    from poloz_geometry_ai_contract import restore_poloz_geometry_ai
    from poloz_state_contract import restore_poloz_state
    from poloz_execution_contract import restore_poloz_execution
    from poloz_movement_contract import restore_poloz_movement
    from poloz_terrain_contract import restore_poloz_terrain
    from poloz_scalar_persistence_contract import restore_poloz_scalar
    restored=restore_poloz_attributes(OWNER,restore_poloz_geometry_ai(OWNER,restore_poloz_state(OWNER,restore_poloz_execution(OWNER,restore_poloz_movement(OWNER,restore_poloz_terrain(OWNER,restore_poloz_scalar(OWNER,current(boss["path"]))))))))
    restored=restored.replace("import org.slavicmyths.entity.boss.serpent.poloz.rules.PolozRules;\nimport org.slavicmyths.entity.boss.serpent.poloz.rules.PolozEntityAttributes;","import org.slavicmyths.poloz.PolozRules;",1)
    assert restored==old(boss["path"])
    assert current(boss["attributes"]).count(boss["attrBody"])==1
    registry=current(M["registry"])
    for row in M["content"]["rows"]:
        assert registry.count(row["method"])==1
        assert row["method"].split("{return ",1)[1][:-2].replace("entities.register(","ModEntities.ENTITIES.register(",1)==row["expression"]
    restored=restore_poloz_registry(M["content"]["path"],current(M["content"]["path"]))
    restored=restored.replace("\nimport org.slavicmyths.entity.registry.PolozEntityRegistry;","",1)
    assert restored==old(M["content"]["path"])
    row=M["registration"]
    assert replace_once(current(row["path"]),row["newCallback"],row["oldCallback"]).replace("\nimport org.slavicmyths.entity.registry.PolozEntityRegistry;","",1)==old(row["path"])
    assert registry.count(M["callback"])==1
    print("PASS Poloz rules, exact default attributes, three entity factories and one native attribute callback")

if __name__=="__main__":
    verify()
