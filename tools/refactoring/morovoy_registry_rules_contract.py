"""Freeze Morovoy native factories, attributes and pure attack rules."""
import json
import re
import subprocess
from pathlib import Path
ROOT=Path(__file__).resolve().parents[2]
M=json.loads((ROOT/"tools/refactoring/morovoy_registry_rules_contract.json").read_text(encoding="utf-8"))
def restore_morovoy_rules(path,source):
    for e in reversed(M["edits"].get(str(path),[])):
        assert source.count(e["new"])==1,(path,e["new"])
        source=source.replace(e["new"],e["old"],1)
    return source
def verify():
    for path in M["edits"]:
        before=subprocess.check_output(["git","show",M["baseline"]+":"+path],cwd=ROOT).decode("utf-8")
        assert restore_morovoy_rules(path,(ROOT/path).read_text(encoding="utf-8"))==before,path
    for path,bodies in M["helpers"].items():
        source=(ROOT/path).read_text(encoding="utf-8")
        for body in bodies:assert source.count(body)==1,path
    package=ROOT/"src/main/java/org/slavicmyths/entity/boss/mor/morovoy/"
    expected={
        "MorovoyFireZmey.java":["INT","INT","INT","INT","BOOLEAN","FLOAT","FLOAT"],
        "MorovoyRaven.java":["INT","INT","FLOAT"],
        "MorovoyZmeyBolt.java":["INT"],
        "MorovoyZmeyField.java":["INT"],
        "RavenMiasma.java":["FLOAT"],
    }
    observed={}
    for path in package.rglob("*.java"):
        source=path.read_text(encoding="utf-8")
        slots=re.findall(r"SynchedEntityData\.defineId\((\w+)\.class,\s*EntityDataSerializers\.(\w+)\)",source)
        if slots:
            assert all(owner==path.stem for owner,_ in slots),path
            observed[str(path.relative_to(package))]=[serializer for _,serializer in slots]
        assert source.count("SynchedEntityData.defineId(")==len(slots),path
    assert observed==expected,observed
    print("PASS 13 Morovoy original native synchronization allocations and serializer order")
    print("PASS Morovoy seven native factories, three attribute variants, state and attack rules; original registration order")
if __name__=="__main__":verify()
