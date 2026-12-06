"""Check eight sister/Viy native save schemas and original lifecycle ordering."""
import json
import subprocess
from pathlib import Path
ROOT=Path(__file__).resolve().parents[2]
M=json.loads((ROOT/"tools/refactoring/sisters_persistence_contract.json").read_text(encoding="utf-8"))
def restore_sisters_persistence(path,source):
    for e in reversed(M["edits"].get(str(path),[])):
        assert source.count(e["new"])==1,(path,e["new"])
        source=source.replace(e["new"],e["old"],1)
    return source
def verify():
    for path in M["edits"]:
        before=subprocess.check_output(["git","show",M["baseline"]+":"+path],cwd=ROOT).decode("utf-8")
        from gluheya_hunt_contract import restore_gluheya_hunt
        from gluheya_bell_contract import restore_gluheya_bell
        from sister_pair_ai_contract import restore_sister_pair_ai
        from sisters_hazards_contract import restore_sisters_hazards
        assert restore_sisters_persistence(path,restore_gluheya_hunt(path,restore_gluheya_bell(path,restore_sister_pair_ai(path,restore_sisters_hazards(path,(ROOT/path).read_text(encoding="utf-8"))))))==before,path
    for path,bodies in M["helpers"].items():
        source=(ROOT/path).read_text(encoding="utf-8")
        for body in bodies:assert source.count(body)==1,path
    print("PASS eight sister/Viy save schemas and native sync order")
if __name__=="__main__":verify()
