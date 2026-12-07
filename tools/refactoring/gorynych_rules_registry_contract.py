"""Verify Gorynych canonical rules, pose, attributes and registry without changing equipment."""
import json
import subprocess
from pathlib import Path
ROOT=Path(__file__).resolve().parents[2]
M=json.loads((ROOT/"tools/refactoring/gorynych_rules_registry_contract.json").read_text(encoding="utf-8"))
def old(path):return subprocess.check_output(["git","show",M["baseline"]+":"+path],cwd=ROOT,text=True,encoding="utf-8")
def read(path):return (ROOT/path).read_text(encoding="utf-8")
def restore_gorynych(path,source):
    for e in reversed(M["edits"].get(path,[])):
        assert source.count(e["new"])==1,(path,e["new"])
        source=source.replace(e["new"],e["old"],1)
    return source
def verify():
    from gorynych_grab_breath_contract import restore_gorynych_grab_breath
    from gorynych_head_contract import restore_gorynych_head
    from gorynych_body_contract import restore_gorynych_body
    from gorynych_movement_contract import restore_gorynych_movement
    from gorynych_persistence_contract import restore_gorynych_persistence
    for path in M["edits"]:assert restore_gorynych(path,restore_gorynych_grab_breath(path,restore_gorynych_head(path,restore_gorynych_body(path,restore_gorynych_movement(path,restore_gorynych_persistence(path,read(path)))))))==old(path),path
    for row in M["canonical"]:
        assert read(row["new"]).replace("package "+row["package"]+";","package org.slavicmyths.gorynych;",1)==old(row["old"])
        assert read(row["old"])==row["facade"]
    for path,bodies in M["helpers"].items():
        for body in bodies:assert read(path).count(body)==1,path
    print("PASS Gorynych canonical rules and pose, one attribute builder, three factories and original callback order")
if __name__=="__main__":verify()
