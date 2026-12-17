"""Prepare the historical 34-item artifact registry/recipe test input, not a balance baseline."""
import json
from pathlib import Path
ROOT = Path(__file__).resolve().parents[2]
RES = ROOT / "src/main/resources"
IDS = ["thunder_stone","gusli","skatert","flying_broom","flying_mortar","pestle","mor_flask","oko_likha","wolf_call","tracker_sense","sivka_whistle","ilya_call_token","dobrynya_call_emblem","alyosha_call_whistle","finist_call_feather","kartaus_black_seal","kalin_battle_seal","gorynych_mor_breath_bottle","gorynych_flame_breath_bottle","gorynych_storm_breath_bottle","warding_charm","volkhv_amulet","fading_flame_charm","mor_ward","cleansing_powder","purified_water_bottle","spring_tear","flame_vial","purification_stone","beast_challenge_horn","mor_horn","obereg_ohotnika","hunter_charm","amulet_two_winters"]
def main():
    known = {line.split("\t")[0] for line in (RES / "assets/slavicmyths/creative_catalog.tsv").read_text(encoding="utf-8").splitlines() if line and not line.startswith("#")}
    assert len(IDS) == len(set(IDS)) == 34 and set(IDS) <= known, "Missing historical artifact ID"
    recipes = {id: [] for id in IDS}
    for path in sorted((RES / "data/slavicmyths/recipe").rglob("*.json")):
        result = json.loads(path.read_text(encoding="utf-8")).get("result")
        item = result.get("id", result.get("item")) if isinstance(result, dict) else result
        if isinstance(item, str) and item.startswith("slavicmyths:") and item[len("slavicmyths:"):] in recipes:
            recipes[item[len("slavicmyths:"):]].append(path.relative_to(ROOT).as_posix())
    assert sum(map(len, recipes.values())) > 10, "Insufficient historical recipe coverage"
    out = ROOT / "docs/implementation/artifacts284-20261025/catalog.json"
    out.parent.mkdir(parents=True, exist_ok=True)
    out.write_text(json.dumps({"items": [{"id": id, "recipes": recipes[id]} for id in IDS]}, indent=2) + "\n", encoding="utf-8")
    print("ARTIFACT FIXTURE: 34 IDs,", sum(map(len, recipes.values())), "source recipes")
if __name__ == "__main__":
    main()
