"""Check sister pair selection, combat execution and summon extraction."""
import json
import subprocess
from pathlib import Path
ROOT=Path(__file__).resolve().parents[2]
M=json.loads((ROOT/"tools/refactoring/sister_pair_combat_contract.json").read_text(encoding="utf-8"))
def restore_sister_pair_combat(path,source):
    if str(path)!=M["path"]:return source
    for e in reversed(M["edits"]):
        assert source.count(e["new"])==1,e["new"]
        source=source.replace(e["new"],e["old"],1)
    return source
def verify():
    before=subprocess.check_output(["git","show",M["baseline"]+":"+M["path"]],cwd=ROOT).decode("utf-8")
    from sisters_persistence_contract import restore_sisters_persistence
    from sister_pair_ai_contract import restore_sister_pair_ai
    assert restore_sister_pair_combat(M["path"],restore_sisters_persistence(M["path"],restore_sister_pair_ai(M["path"],(ROOT/M["path"]).read_text(encoding="utf-8"))))==before
    for path,bodies in M["helpers"].items():
        source=(ROOT/path).read_text(encoding="utf-8")
        for body in bodies:assert source.count(body)==1,path
    print("PASS sister pair attack selection, ten attack branches, lantern and summons")
if __name__=="__main__":verify()
