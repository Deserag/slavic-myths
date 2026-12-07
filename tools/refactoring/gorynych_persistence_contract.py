"""Check Gorynych entity and world ledger tag schema extraction."""
import json
import subprocess
from pathlib import Path
ROOT=Path(__file__).resolve().parents[2]
M=json.loads((ROOT/"tools/refactoring/gorynych_persistence_contract.json").read_text(encoding="utf-8"))
def restore_gorynych_persistence(path,source):
    if path!=M["path"]:return source
    for e in reversed(M["edits"]):
        assert source.count(e["new"])==1,e["new"]
        source=source.replace(e["new"],e["old"],1)
    return source
def verify():
    before=subprocess.check_output(["git","show",M["baseline"]+":"+M["path"]],cwd=ROOT,text=True,encoding="utf-8")
    assert restore_gorynych_persistence(M["path"],(ROOT/M["path"]).read_text(encoding="utf-8"))==before
    for path,bodies in M["helpers"].items():
        source=(ROOT/path).read_text(encoding="utf-8")
        for body in bodies:assert source.count(body)==1,path
    print("PASS Gorynych persistence schema, original native sync order and ledger precedence")
if __name__=="__main__":verify()
