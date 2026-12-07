"""Verify Poloz ritual search and transient chunk ticket extraction."""
import json
import subprocess
from pathlib import Path
ROOT=Path(__file__).resolve().parents[2]
M=json.loads((ROOT/"tools/refactoring/poloz_encounter_contract.json").read_text(encoding="utf-8"))
def verify():
    before=subprocess.check_output(["git","show",M["baseline"]+":"+M["path"]],cwd=ROOT).decode("utf-8")
    from poloz_scalar_persistence_contract import restore_poloz_event
    source=restore_poloz_event((ROOT/M["path"]).read_text(encoding="utf-8"))
    for e in reversed(M["edits"]):
        assert source.count(e["new"])==1,e["new"]
        source=source.replace(e["new"],e["old"],1)
    assert source==before
    for path,bodies in M["helpers"].items():
        source=(ROOT/path).read_text(encoding="utf-8")
        for body in bodies: assert source.count(body)==1,path
    print("PASS Poloz spawn search and chunk tickets; original SavedData and ritual unchanged")
if __name__=="__main__": verify()
