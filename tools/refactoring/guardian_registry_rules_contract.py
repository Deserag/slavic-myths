"""Check guardian canonical rules, original factories and attribute definitions."""
import json
import re
import subprocess
from pathlib import Path
ROOT=Path(__file__).resolve().parents[2]
M=json.loads((ROOT/"tools/refactoring/guardian_registry_rules_contract.json").read_text(encoding="utf-8"))
def restore_guardian_registry_rules(path,source):
    for e in reversed(M["edits"].get(str(path),[])):
        assert source.count(e["new"])==1,(path,e["new"])
        source=source.replace(e["new"],e["old"],1)
    return source
def verify():
    for path in M["edits"]:
        before=subprocess.check_output(["git","show",M["baseline"]+":"+path],cwd=ROOT).decode("utf-8")
        assert restore_guardian_registry_rules(path,(ROOT/path).read_text(encoding="utf-8"))==before,path
    for path,bodies in M["helpers"].items():
        source=(ROOT/path).read_text(encoding="utf-8")
        for body in bodies:assert source.count(body)==1,path
    package=ROOT/"src/main/java/org/slavicmyths/entity/boss/guardians"
    expected={
        "GuardianEntity.java":["INT","INT","INT","BOOLEAN","BLOCK_POS","BLOCK_POS","BLOCK_POS","INT","INT"],
        "SpringKeeper.java":["INT","VECTOR3"],
        "WaterPrison.java":["INT"],
    }
    observed={}
    for path in package.rglob("*.java"):
        source=path.read_text(encoding="utf-8")
        slots=re.findall(r"SynchedEntityData\.defineId\((\w+)\.class,EntityDataSerializers\.(\w+)\)",source)
        if slots:
            assert all(owner==path.stem for owner,_ in slots),path
            observed[str(path.relative_to(package))]=[serializer for _,serializer in slots]
        assert source.count("SynchedEntityData.defineId(")==len(slots),path
    assert observed==expected,observed
    print("PASS 12 guardian native synchronization allocations, owner and serializer order")
    print("PASS guardian canonical state/attack rules, four entity factories, three attribute builders and retained world-record migration")
if __name__=="__main__":verify()
