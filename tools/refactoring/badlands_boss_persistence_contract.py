#!/usr/bin/env python3
"""Check exact boss save schema extraction and explicit native read call sites."""
from pathlib import Path
import json
import subprocess
from badlands_basilisk_hazards_contract import restore_basilisk_hazards
from badlands_clay_terrain_contract import restore_clay_terrain
from badlands_clay_projectile_contract import restore_clay_projectiles

ROOT = Path(__file__).resolve().parents[2]
MANIFEST = json.loads((ROOT / "tools/refactoring/badlands_boss_persistence_contract.json").read_text(encoding="utf-8"))
CANONICAL = ROOT / "src/main/java/org/slavicmyths/entity/boss/badlands/persistence/BadlandsBossPersistence.java"

def restore_badlands_boss_persistence(fqcn, source):
    row = MANIFEST["entities"].get(fqcn)
    if row is None:
        return source
    for rewrite in reversed(row["rewrites"]):
        assert source.count(rewrite["replacement"]) == 1, fqcn
        source = source.replace(rewrite["replacement"], rewrite["old"], 1)
    return source

def verify():
    canonical = CANONICAL.read_text(encoding="utf-8")
    rows = MANIFEST["entities"]
    assert len(rows) == 6
    for name, row in rows.items():
        old = subprocess.check_output(["git", "show", MANIFEST["baseline"] + ":" + row["path"]], cwd=ROOT, text=True, encoding="utf-8")
        new = restore_basilisk_hazards(name, (ROOT / row["path"]).read_text(encoding="utf-8"))
        new = restore_clay_projectiles(name, restore_clay_terrain(name, new))
        for rewrite in row["rewrites"]:
            assert old.count(rewrite["old"]) == 1, name
            assert new.count(rewrite["replacement"]) == 1, name
            assert canonical.count(rewrite["canonical"]) == 1, name
        save = row["rewrites"][0]
        body = save["old"].split("super.addAdditionalSaveData(n);", 1)[1][:-1]
        for before, after in row["saveMap"]:
            assert before in body, (name, before)
            body = body.replace(before, after)
        assert save["canonical"].split("{", 1)[1][:-1] == body, name
    print("PASS Badlands boss persistence: six exact save schemas and explicit native read boundaries")

if __name__ == "__main__":
    verify()
