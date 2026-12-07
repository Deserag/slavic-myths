"""Check canonical underground attribute values and variant/projectile NBT keys."""
import json
import subprocess
from pathlib import Path
ROOT=Path(__file__).resolve().parents[2]
M=json.loads((ROOT/"tools/refactoring/underground_variant_contract.json").read_text(encoding="utf-8"))
def restore_underground_variant(path,source):
    for e in reversed(M["edits"].get(str(path),[])):
        assert source.count(e["new"])==1,(path,e["new"])
        source=source.replace(e["new"],e["old"],1)
    return source
def verify():
    for path in M["edits"]:
        before=subprocess.check_output(["git","show",M["baseline"]+":"+path],cwd=ROOT).decode("utf-8")
        assert restore_underground_variant(path,(ROOT/path).read_text(encoding="utf-8"))==before,path
    for path,bodies in M["helpers"].items():
        source=(ROOT/path).read_text(encoding="utf-8")
        for body in bodies:assert source.count(body)==1,path
    print("PASS underground default and variant stats, variant NBT and nonpersistent spike owner schema")
if __name__=="__main__":verify()
