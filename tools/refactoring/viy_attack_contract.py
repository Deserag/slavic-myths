"""Check Viy attack execution and servant encounter extraction."""
import json
import subprocess
from pathlib import Path
ROOT=Path(__file__).resolve().parents[2]
M=json.loads((ROOT/"tools/refactoring/viy_attack_contract.json").read_text(encoding="utf-8"))
def restore_viy_attack(path,source):
    if str(path)!=M["path"]:return source
    for e in reversed(M["edits"]):
        assert source.count(e["new"])==1,e["new"]
        source=source.replace(e["new"],e["old"],1)
    return source
def verify():
    before=subprocess.check_output(["git","show",M["baseline"]+":"+M["path"]],cwd=ROOT).decode("utf-8")
    from sisters_attack_selection_contract import restore_sisters_selection
    assert restore_viy_attack(M["path"],restore_sisters_selection(M["path"],(ROOT/M["path"]).read_text(encoding="utf-8")))==before
    for path,bodies in M["helpers"].items():
        source=(ROOT/path).read_text(encoding="utf-8")
        for body in bodies:assert source.count(body)==1,path
    print("PASS Viy nine attacks, native damage and servant encounter")
if __name__=="__main__":verify()
