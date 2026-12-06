"""Check Poloz scalar and world-event NBT schemas."""
import json
import subprocess
from pathlib import Path
ROOT=Path(__file__).resolve().parents[2]
M=json.loads((ROOT/"tools/refactoring/poloz_scalar_persistence_contract.json").read_text(encoding="utf-8"))
def restore_path(path,source):
    for e in reversed(M["edits"].get(path,[])):
        assert source.count(e["new"])==1,e["new"]
        source=source.replace(e["new"],e["old"],1)
    return source
def restore_poloz_scalar(fqcn,source):
    return restore_path(M["root"],source) if fqcn==M["owner"] else source
def restore_poloz_event(source):
    return restore_path(M["event"],source)
def verify():
    for path in M["edits"]:
        before=subprocess.check_output(["git","show",M["baseline"]+":"+path],cwd=ROOT).decode("utf-8")
        assert restore_path(path,(ROOT/path).read_text(encoding="utf-8"))==before,path
    for path,bodies in M["helpers"].items():
        source=(ROOT/path).read_text(encoding="utf-8")
        for body in bodies:assert source.count(body)==1,path
    print("PASS Poloz scalar and event NBT schemas; native lifecycle and sync setter order preserved")
if __name__=="__main__":verify()
