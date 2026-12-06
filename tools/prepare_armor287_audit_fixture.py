"""Restore historical #287's fixed 34-item test fixture without including new gear."""
from pathlib import Path
import json
ids = ["linen_headscarf","linen_shirt","linen_ports","bast_shoes","sarafan","linen_apron","folk_vest","gambeson","plate_cuirass","perunite_helmet","perunite_chestplate","perunite_leggings","perunite_boots","dragon_helmet","dragon_chestplate","dragon_leggings","dragon_boots","poloz_helmet","poloz_chestplate","poloz_leggings","poloz_boots","clear_sight_helmet","bogatyr_chestplate","indomitability_leggings","wind_boots","seven_league_boots","trophy_idol_chest","trophy_marinka_cloak","trophy_kartaus_mantle","woven_belt","perunite_shield","retainer_shield","ward_shield","gift_ilya_shield"]
root=Path(__file__).resolve().parents[1]
known={line.split("\t")[0] for line in (root/"src/main/resources/assets/slavicmyths/creative_catalog.tsv").read_text(encoding="utf-8").splitlines() if line and not line.startswith("#")}
assert len(set(ids))==34 and set(ids)<=known
out=root/"history/implementation/armor287-20261026"
out.mkdir(parents=True,exist_ok=True)
(out/"catalog.json").write_text(json.dumps({"items":[{"id":i} for i in ids]},indent=2),encoding="utf-8")
