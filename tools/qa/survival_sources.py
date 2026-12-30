"""List acquisition evidence, not proof of survival reachability. Run from any directory."""
from collections import Counter, defaultdict
from pathlib import Path
import csv
import json
import re

ROOT = Path(__file__).resolve().parents[2]
RES = ROOT / "src/main/resources"
DATA = RES / "data/slavicmyths"
JAVA = ROOT / "src/main/java/org/slavicmyths"
NS = "slavicmyths:"


def read(path):
    return json.loads(path.read_text(encoding="utf-8"))


def entries(nodes):
    # Only loot entries create items. Conditions, predicates and table names do not.
    for node in nodes:
        if node["type"] == "minecraft:item":
            yield node["name"]
        yield from entries(node.get("children", []))


def survey():
    catalog = {}
    for line in (RES / "assets/slavicmyths/creative_catalog.tsv").read_text(encoding="utf-8").splitlines():
        if line.startswith("#") or not line.strip():
            continue
        key, tab, group = line.split("\t")
        if key in catalog:
            raise ValueError(f"duplicate catalog ID: {key}")
        catalog[key] = (tab, group)
    evidence = defaultdict(lambda: defaultdict(set))

    def add(key, kind, value):
        if key.startswith(NS):
            evidence[key[len(NS):]][kind].add(value)

    catalog_keys = set(catalog)
    for path in (DATA / "recipe").rglob("*.json"):
        recipe = read(path)
        result = recipe.pop("result", {})
        name = path.relative_to(DATA).as_posix()
        add(result.get("id", ""), "recipe", name)
        for key in re.findall(r'"item": "(slavicmyths:[^"]+)"', json.dumps(recipe)):
            add(key, "ingredient", name)
    for path in (DATA / "loot_table").rglob("*.json"):
        table = read(path)
        for pool in table.get("pools", []):
            for key in entries(pool["entries"]):
                kind = "loot"
                if table.get("type") == "minecraft:block":
                    kind = "self_drop" if key == NS + path.stem else "harvest"
                add(key, kind, path.relative_to(DATA).as_posix())
    for row in read(DATA / "posad/trades.json")["offers"]:
        if not row.get("deferred"):
            add(row["out"]["id"], "trade", "posad/" + row["id"])
        else:
            add(row["out"]["id"], "conditional_trade", "posad/" + row["id"])
    for path in (DATA / "village_trades").glob("*.json"):
        for tier, rows in read(path).items():
            for row in rows:
                add(row["output"], "trade", f"village/{path.stem}/{tier}")
    for path in (DATA / "worldgen/configured_feature").rglob("*.json"):
        for key in re.findall(r'"Name": "(slavicmyths:[^"]+)"', json.dumps(read(path))):
            add(key, "feature", path.stem)
    rune_keys = {k.removeprefix("rune_") for k in catalog if k.startswith("rune_")}
    src_tokens = defaultdict(set)
    for path in JAVA.rglob("*.java"):
        if {"client", "registry", "compat", "tales"} & set(path.relative_to(JAVA).parts):
            continue
        words = set(re.findall(r"\b[a-z_0-9]+\b", path.read_text(encoding="utf-8").lower()))
        for token in words & rune_keys:
            src_tokens[token].add(path.relative_to(JAVA).as_posix())
        for key in words & catalog_keys:
            evidence[key]["java_hint"].add(path.relative_to(JAVA).as_posix())
    # The bench builds IDs from material and pattern. Preserve the required input:
    # recognizing a bench output does not imply the player can find the wood.
    carving = (JAVA / "woodcarving/Woodcarving.java").read_text(encoding="utf-8")
    patterns = re.search(r"PATTERNS\s*=\s*List\.of\(([^)]*)\)", carving)
    woods = re.findall(r'\{\s*"([a-z_]+)",\s*"([^"]*)",\s*"([^"]*)"\s*\}', carving)
    if not patterns or not woods:
        raise ValueError("Check Woodcarving.java material and pattern declarations")
    for wood, log, planks in woods:
        for kind, source in [("log", log), ("planks", planks)]:
            if source:
                for pattern in re.findall(r'"([a-z_]+)"', patterns[1]):
                    add(NS + f"carved_{wood}_{kind}_{pattern}", "carving_input", source)
    for key in catalog:
        if key.startswith("rune_"):
            rune = key.removeprefix("rune_")
            if rune in src_tokens:
                evidence[key]["java_hint"].update(src_tokens[rune])
    return catalog, evidence


def category(tab, flags):
    if tab in {"hidden", "mobs"}:
        return "separate_review"
    if "carving_input" in flags:
        return "check_carving_input"
    if {"recipe", "trade", "loot"} & flags.keys():
        return "declared_output"
    if {"harvest", "feature", "conditional_trade"} & flags.keys():
        return "check_starting_source"
    if "java_hint" in flags:
        return "inspect_code"
    return "no_direct_route"


def main():
    catalog, evidence = survey()
    output = ROOT / "build/reports/survival-sources.tsv"
    output.parent.mkdir(parents=True, exist_ok=True)
    fields = ("recipe", "trade", "conditional_trade", "loot", "harvest", "self_drop",
              "feature", "java_hint", "ingredient", "carving_input")
    counts = Counter()
    with output.open("w", encoding="utf-8", newline="") as stream:
        writer = csv.writer(stream, delimiter="\t", lineterminator="\n")
        writer.writerow(["id", "tab", "group", "review", *fields])
        for key, (tab, group) in sorted(catalog.items()):
            row = evidence[key]
            status = category(tab, row)
            counts[status] += 1
            writer.writerow([key, tab, group, status, *[" | ".join(sorted(row[f])) for f in fields]])
    print(output, len(catalog), dict(counts))


if __name__ == "__main__":
    main()
