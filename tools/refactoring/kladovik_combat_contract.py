"""Check Kladovik attack preparation, effects, and recovery boundary."""
import json
import subprocess
from underground_native_ai_contract import restore_underground_native_ai
from underground_attack_execution_contract import restore_underground_execution
from pathlib import Path
ROOT=Path(__file__).resolve().parents[2]
M=json.loads((ROOT/"tools/refactoring/kladovik_combat_contract.json").read_text(encoding="utf-8"))
def restore_kladovik_combat(path,source):
    if str(path)!=M["path"]:return source
    for e in reversed(M["edits"]):
        assert source.count(e["new"])==1,e["new"]
        source=source.replace(e["new"],e["old"],1)
    return source
def verify():
    before=subprocess.check_output(["git","show",M["baseline"]+":"+M["path"]],cwd=ROOT).decode("utf-8")
    assert restore_kladovik_combat(M["path"],restore_underground_execution(M["path"],restore_underground_native_ai(M["path"],(ROOT/M["path"]).read_text(encoding="utf-8"))))==before
    for path,bodies in M["helpers"].items():
        source=restore_underground_execution(path,(ROOT/path).read_text(encoding="utf-8"))
        for body in bodies:assert source.count(body)==1,path
    print("PASS Kladovik preparation, burrow, stones, spike deduplication and coin wave")
if __name__=="__main__":verify()
