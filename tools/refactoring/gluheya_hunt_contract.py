"""Check Gluheya dagger flight, lodged history, pull transition and attack table."""
import json
import subprocess
from pathlib import Path
ROOT=Path(__file__).resolve().parents[2]
M=json.loads((ROOT/"tools/refactoring/gluheya_hunt_contract.json").read_text(encoding="utf-8"))
def restore_gluheya_hunt(path,source):
    if str(path)!=M["path"]:return source
    for e in reversed(M["edits"]):
        assert source.count(e["new"])==1,e["new"]
        source=source.replace(e["new"],e["old"],1)
    return source
def verify():
    before=subprocess.check_output(["git","show",M["baseline"]+":"+M["path"]],cwd=ROOT).decode("utf-8")
    from gluheya_bell_contract import restore_gluheya_bell
    assert restore_gluheya_hunt(M["path"],restore_gluheya_bell(M["path"],(ROOT/M["path"]).read_text(encoding="utf-8")))==before
    for path,bodies in M["helpers"].items():
        source=(ROOT/path).read_text(encoding="utf-8")
        for body in bodies:assert source.count(body)==1,path
    print("PASS Gluheya blade flight, lodged history, pull transition and attack table")
if __name__=="__main__":verify()
