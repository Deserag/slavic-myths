"""Original higher Mor rules and attack-priority source contract."""
import json
import subprocess
from pathlib import Path
ROOT=Path(__file__).resolve().parents[2]
M=json.loads((ROOT/"tools/refactoring/higher_mor_rules_contract.json").read_text(encoding="utf-8"))
def restore_higher_mor_rules(path,source):
    for e in reversed(M["edits"].get(str(path),[])):
        assert source.count(e["new"])==1,(path,e["new"])
        source=source.replace(e["new"],e["old"],1)
    return source
def verify():
    for path in M["edits"]:
        before=subprocess.check_output(["git","show",M["baseline"]+":"+path],cwd=ROOT).decode("utf-8")
        assert restore_higher_mor_rules(path,(ROOT/path).read_text(encoding="utf-8"))==before,path
    for path,bodies in M["helpers"].items():
        source=(ROOT/path).read_text(encoding="utf-8")
        for body in bodies:assert source.count(body)==1,path
    print("PASS higher Mor rules, legacy facades and lazy attack-priority source contracts")
if __name__=="__main__":verify()
