"""Verify Viy gaze ledger, curse and hold extraction."""
import json
import subprocess
from pathlib import Path
ROOT=Path(__file__).resolve().parents[2]
M=json.loads((ROOT/"tools/refactoring/viy_gaze_hold_contract.json").read_text(encoding="utf-8"))
def restore_viy_gaze_hold(path,source):
    if str(path)!=M["path"]:return source
    for e in reversed(M["edits"]):
        assert source.count(e["new"])==1,e["new"]
        source=source.replace(e["new"],e["old"],1)
    return source
def verify():
    before=subprocess.check_output(["git","show",M["baseline"]+":"+M["path"]],cwd=ROOT).decode("utf-8")
    from viy_attack_contract import restore_viy_attack
    from sisters_attack_selection_contract import restore_sisters_selection
    assert restore_viy_gaze_hold(M["path"],restore_viy_attack(M["path"],restore_sisters_selection(M["path"],(ROOT/M["path"]).read_text(encoding="utf-8"))))==before
    for path,bodies in M["helpers"].items():
        from viy_gaze_history_contract import restore_viy_gaze_history
        source=restore_viy_gaze_history(path,(ROOT/path).read_text(encoding="utf-8"))
        for body in bodies:assert source.count(body)==1,path
    print("PASS Viy gaze memory, curse and hold lifecycle")
if __name__=="__main__":verify()
