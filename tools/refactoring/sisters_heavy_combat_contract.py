"""Check Lomeya and Neveya combat, native damage and per-action limits."""
import json
import subprocess
from pathlib import Path
ROOT=Path(__file__).resolve().parents[2]
M=json.loads((ROOT/"tools/refactoring/sisters_heavy_combat_contract.json").read_text(encoding="utf-8"))
def restore_sisters_heavy_combat(path,source):
    for e in reversed(M["edits"].get(str(path),[])):
        assert source.count(e["new"])==1,(path,e["new"])
        source=source.replace(e["new"],e["old"],1)
    return source
def verify():
    for path in M["edits"]:
        before=subprocess.check_output(["git","show",M["baseline"]+":"+path],cwd=ROOT).decode("utf-8")
        from sisters_attack_selection_contract import restore_sisters_selection
        assert restore_sisters_heavy_combat(path,restore_sisters_selection(path,(ROOT/path).read_text(encoding="utf-8")))==before,path
    for path,bodies in M["helpers"].items():
        source=(ROOT/path).read_text(encoding="utf-8")
        for body in bodies:assert source.count(body)==1,path
    print("PASS Lomeya and Neveya native combat and per-action victim ledgers")
if __name__=="__main__":verify()
