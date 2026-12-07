"""Exact source reconstruction for the winter boss architecture."""
import json
import subprocess
from pathlib import Path
ROOT=Path(__file__).resolve().parents[2]
M=json.loads((ROOT/"tools/refactoring/winter_boss_contract.json").read_text(encoding="utf-8"))
def restore_winter_boss(path,source):
    for e in reversed(M["edits"].get(str(path),[])):
        assert source.count(e["new"])==1,path
        source=source.replace(e["new"],e["old"],1)
    return source
def verify():
    for path in M["edits"]:
        before=subprocess.check_output(["git","show",M["baseline"]+":"+path],cwd=ROOT).decode("utf-8")
        assert restore_winter_boss(path,(ROOT/path).read_text(encoding="utf-8"))==before,path
    for path,bodies in M["helpers"].items():
        source=(ROOT/path).read_text(encoding="utf-8")
        for body in bodies:assert source.count(body)==1,path
    print("PASS winter boss native factory and source contracts")
if __name__=="__main__":verify()
