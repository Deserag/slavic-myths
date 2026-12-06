"""Check underground attack execution and typed native callbacks."""
import json
import subprocess
from underground_combat_rules_contract import restore_underground_rules
from underground_native_ai_contract import restore_underground_native_ai
from underground_variant_contract import restore_underground_variant
from pathlib import Path
ROOT=Path(__file__).resolve().parents[2]
M=json.loads((ROOT/"tools/refactoring/underground_attack_execution_contract.json").read_text(encoding="utf-8"))
def restore_underground_execution(path,source):
    for e in reversed(M["edits"].get(str(path),[])):
        assert source.count(e["new"])==1,(path,e["new"])
        source=source.replace(e["new"],e["old"],1)
    return source
def verify():
    for path in M["edits"]:
        before=subprocess.check_output(["git","show",M["baseline"]+":"+path],cwd=ROOT).decode("utf-8")
        assert restore_underground_execution(path,restore_underground_variant(path,restore_underground_native_ai(path,(ROOT/path).read_text(encoding="utf-8"))))==before,path
    for path,bodies in M["helpers"].items():
        source=restore_underground_rules(path,(ROOT/path).read_text(encoding="utf-8"))
        for body in bodies:assert source.count(body)==1,path
    print("PASS underground native heavy, tremor, charge, miner execution and live clocks")
if __name__=="__main__":verify()
