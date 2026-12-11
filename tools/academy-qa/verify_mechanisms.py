"""Audit checked-in academy mechanism block states, models, loot and translations."""
from pathlib import Path
import json
import re
root = Path(__file__).resolve().parents[2]
src = root / "src/main/java/org/slavicmyths/world/dimensions/end/academy/AcademyBlocks.java"
res = root / "src/main/resources"
assets = res / "assets/slavicmyths"
ids = re.findall(r'mechanism\("(academy_[a-z_]+)"', src.read_text(encoding="utf-8"))
assert len(ids) == len(set(ids)) == 13, ids
load = lambda p: json.loads(p.read_text(encoding="utf-8"))
langs = [load(assets / f"lang/{lang}.json") for lang in ("ru_ru", "en_us")]
catalog = (assets / "creative_catalog.tsv").read_text(encoding="utf-8").splitlines()
pickaxe = set(load(res / "data/minecraft/tags/block/mineable/pickaxe.json")["values"])
for name in ids:
    state = load(assets / f"blockstates/{name}.json")["variants"]
    assert set(state) == {f"charge={n},fault={f}" for n in range(5) for f in ("true", "false")}
    assert len({v["model"] for v in state.values()}) == 3, name
    for v in state.values():
        model = load(assets / "models" / (v["model"].split(":", 1)[1] + ".json"))
        if model.get("parent", "").startswith("slavicmyths:"):
            model = load(assets / "models" / (model["parent"].split(":", 1)[1] + ".json"))
        assert len(model["elements"]) >= 4, name
        for e in model["elements"]:
            assert all(0 <= a < b <= 16 for a, b in zip(e["from"], e["to"])), (name, e)
    assert load(assets / f"models/item/{name}.json")["parent"] == f"slavicmyths:block/{name}"
    assert load(res / f"data/slavicmyths/loot_table/blocks/{name}.json")["pools"][0]["entries"][0]["name"] == f"slavicmyths:{name}"
    assert all(f"block.slavicmyths.{name}" in l for l in langs), name
    assert sum(line.startswith(name + "\t") for line in catalog) == 1, name
    assert f"slavicmyths:{name}" in pickaxe
print(f"Verified {len(ids)} unique devices, 130 block states, 3 visual states per device, models, item models and loot.")
