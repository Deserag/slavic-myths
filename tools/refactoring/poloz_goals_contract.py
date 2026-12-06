"""Check native encounter goals and original event-installation order."""
import json
import subprocess
from pathlib import Path
ROOT=Path(__file__).resolve().parents[2]
M=json.loads((ROOT/"tools/refactoring/poloz_goals_contract.json").read_text(encoding="utf-8"))
def verify():
    before=subprocess.check_output(["git","show",M["baseline"]+":"+M["path"]],cwd=ROOT).decode("utf-8")
    source=(ROOT/M["path"]).read_text(encoding="utf-8")
    for e in reversed(M["edits"]):
        assert source.count(e["new"])==1,e["new"]
        source=source.replace(e["new"],e["old"],1)
    assert source==before
    canonical=(ROOT/M["canonical"]).read_text(encoding="utf-8")
    assert canonical.count(M["install"])==1
    assert canonical.count(M["nested"])==1
    print("PASS Poloz encounter goal installation and three native goal bodies")
if __name__=="__main__": verify()
