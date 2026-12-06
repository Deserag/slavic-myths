"""Verify Poloz geometry, synchronized track and lazy attack selection extraction."""
import json
import subprocess
from pathlib import Path
ROOT=Path(__file__).resolve().parents[2]
M=json.loads((ROOT/"tools/refactoring/poloz_geometry_ai_contract.json").read_text(encoding="utf-8"))
def restore_poloz_geometry_ai(fqcn,source):
    if fqcn!=M["owner"]: return source
    for e in reversed(M["edits"]):
        assert source.count(e["new"])==1,e["new"]
        source=source.replace(e["new"],e["old"],1)
    return source
def verify():
    before=subprocess.check_output(["git","show",M["baseline"]+":"+M["path"]],cwd=ROOT).decode("utf-8")
    from poloz_state_contract import restore_poloz_state
    from poloz_execution_contract import restore_poloz_execution
    from poloz_movement_contract import restore_poloz_movement
    from poloz_terrain_contract import restore_poloz_terrain
    from poloz_scalar_persistence_contract import restore_poloz_scalar
    assert restore_poloz_geometry_ai(M["owner"],restore_poloz_state(M["owner"],restore_poloz_execution(M["owner"],restore_poloz_movement(M["owner"],restore_poloz_terrain(M["owner"],restore_poloz_scalar(M["owner"],(ROOT/M["path"]).read_text(encoding="utf-8")))))))==before
    for path,bodies in M["helpers"].items():
        source=(ROOT/path).read_text(encoding="utf-8")
        for body in bodies: assert source.count(body)==1,path
    print("PASS Poloz geometry, synchronized track and lazy attack selection")
if __name__=="__main__": verify()
