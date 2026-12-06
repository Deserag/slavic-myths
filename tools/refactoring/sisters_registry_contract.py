"""Verify original sister/Viy attribute builders, factory order and pair spawn transaction."""
import json
import subprocess
from pathlib import Path
ROOT=Path(__file__).resolve().parents[2]
M=json.loads((ROOT/"tools/refactoring/sisters_registry_contract.json").read_text(encoding="utf-8"))
def restore_sisters_registry(path,source):
    for e in reversed(M["edits"].get(str(path).replace("\\","/"),[])):
        assert source.count(e["new"])==1,(path,e["new"])
        source=source.replace(e["new"],e["old"],1)
    return source
def verify():
    for path in M["edits"]:
        before=subprocess.check_output(["git","show",M["baseline"]+":"+path],cwd=ROOT).decode("utf-8")
        from viy_gaze_hold_contract import restore_viy_gaze_hold
        from viy_attack_contract import restore_viy_attack
        from sister_pair_combat_contract import restore_sister_pair_combat
        from sisters_persistence_contract import restore_sisters_persistence
        from gluheya_hunt_contract import restore_gluheya_hunt
        from ledeya_archery_contract import restore_ledeya_archery
        from sisters_heavy_combat_contract import restore_sisters_heavy_combat
        from gluheya_bell_contract import restore_gluheya_bell
        from agneya_combat_contract import restore_agneya_combat
        from sisters_attack_selection_contract import restore_sisters_selection
        from sister_pair_ai_contract import restore_sister_pair_ai
        assert restore_sisters_registry(path,restore_viy_gaze_hold(path,restore_viy_attack(path,restore_sister_pair_combat(path,restore_sisters_persistence(path,restore_gluheya_hunt(path,restore_ledeya_archery(path,restore_sisters_heavy_combat(path,restore_gluheya_bell(path,restore_agneya_combat(path,restore_sisters_selection(path,restore_sister_pair_ai(path,(ROOT/path).read_text(encoding="utf-8")))))))))))))==before,path
    for path,bodies in M["helpers"].items():
        source=(ROOT/path).read_text(encoding="utf-8")
        for body in bodies:assert source.count(body)==1,path
    print("PASS sisters and Viy: nine attribute builders, seventeen factories, original attribute callbacks and pair spawn transaction")
if __name__=="__main__":verify()
