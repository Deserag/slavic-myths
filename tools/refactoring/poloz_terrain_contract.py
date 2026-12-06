"""Verify terrain queue relocation and unchanged authored implementation."""
import json
import subprocess
from pathlib import Path
ROOT=Path(__file__).resolve().parents[2]
M=json.loads((ROOT/"tools/refactoring/poloz_terrain_contract.json").read_text(encoding="utf-8"))
OWNER="org.slavicmyths.entity.boss.serpent.poloz.GreatPoloz"
def restore_poloz_terrain(fqcn,source):
    if fqcn!=OWNER:return source
    assert source.count(M["newImport"])==1
    return source.replace(M["newImport"],M["oldImport"],1)
def verify():
    before=subprocess.check_output(["git","show",M["baseline"]+":"+M["path"]],cwd=ROOT).decode("utf-8")
    from poloz_scalar_persistence_contract import restore_poloz_scalar
    assert restore_poloz_terrain(OWNER,restore_poloz_scalar(OWNER,(ROOT/M["path"]).read_text(encoding="utf-8")))==before
    assert not (ROOT/M["oldPath"]).exists()
    old=subprocess.check_output(["git","show",M["baseline"]+":"+M["oldPath"]],cwd=ROOT).decode("utf-8")
    new=(ROOT/M["newPath"]).read_text(encoding="utf-8")
    assert new.replace("package org.slavicmyths.entity.boss.serpent.poloz.encounter;","package org.slavicmyths.poloz;",1)==old
    print("PASS Poloz terrain impact queue relocated without behavioral changes")
if __name__=="__main__":verify()
