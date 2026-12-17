#!/usr/bin/env python3
"""Read-only resource QA. Reports uncertainty separately from demonstrable defects."""
import argparse
from collections import Counter, defaultdict
from fractions import Fraction
import json
from pathlib import Path
import re
import subprocess

ROOT = Path(__file__).resolve().parents[3]
DATA = ROOT / "src/main/resources/data"
OUT = ROOT / "qa/output/economy"
ID = re.compile(r"^[a-z0-9_.-]+:[a-z0-9_./-]+$")
def rid(value):
    if not isinstance(value, str):
        return None
    value = value if ":" in value else "minecraft:" + value
    return value if ID.fullmatch(value) else None

def integer(value, low=1, high=None):
    return type(value) is int and value >= low and (high is None or value <= high)

def walk(value):
    if isinstance(value, dict):
        yield value
        for child in value.values():
            yield from walk(child)
    elif isinstance(value, list):
        for child in value:
            yield from walk(child)

def load(kind):
    rows, errors = {}, []
    for p in sorted(DATA.glob("*/" + kind + "/**/*.json")):
        ns = p.relative_to(DATA).parts[0]
        key = ns + ":" + p.relative_to(DATA / ns / kind).with_suffix("").as_posix()
        try:
            def unique(pairs):
                result = {}
                for k, v in pairs:
                    if k in result:
                        raise ValueError("duplicate JSON key " + k)
                    result[k] = v
                return result
            obj = json.loads(p.read_text(encoding="utf-8"), object_pairs_hook=unique)
            if not isinstance(obj, dict):
                raise ValueError("expected object")
            rows[key] = obj
        except (ValueError, OSError) as exc:
            errors.append({"id": key, "reason": str(exc)})
    return rows, errors

def ingredient(value):
    """Return concrete alternatives and tags; None denotes unmodeled custom syntax."""
    if isinstance(value, list):
        if not value:
            return None
        parts = [ingredient(x) for x in value]
        return set().union(*parts) if all(x is not None for x in parts) else None
    if isinstance(value, dict) and "ingredient" in value:
        return ingredient(value["ingredient"])
    if isinstance(value, dict) and "type" not in value:
        if set(value) == {"item"} and rid(value["item"]):
            return {rid(value["item"])}
        if set(value) == {"tag"} and rid(value["tag"]):
            return {"#" + rid(value["tag"])}
    return None

def result_stack(value):
    if isinstance(value, str):
        return (rid(value), 1) if rid(value) else None
    if isinstance(value, dict):
        ident = rid(value.get("id", value.get("item")))
        count = value.get("count", 1)
        if ident and integer(count, 1, 99):
            return ident, count
    return None

def recipe_slots(obj):
    """Counted alternative sets for known formats, never guess custom serializers."""
    typ = obj.get("type", "")
    if typ in ("minecraft:crafting_shaped", "slavicmyths:armorer_shaped"):
        pattern, key = obj.get("pattern"), obj.get("key")
        if not isinstance(pattern, list) or not isinstance(key, dict):
            return None
        return [(ingredient(key.get(ch)), 1) for row in pattern for ch in row if ch != " "]
    if typ in ("minecraft:crafting_shapeless", "slavicmyths:armorer_shapeless"):
        return [(ingredient(x), 1) for x in obj.get("ingredients", [])]
    if typ in ("minecraft:smelting", "minecraft:blasting", "minecraft:smoking", "minecraft:campfire_cooking", "minecraft:stonecutting"):
        return [(ingredient(obj.get("ingredient")), 1)]
    if typ in ("slavicmyths:kitchen", "slavicmyths:rune_crafting"):
        field = "ingredients" if typ.endswith("kitchen") else "inputs"
        return [(ingredient(x), x.get("count", 0)) for x in obj.get(field, []) if isinstance(x, dict)]
    if typ in ("minecraft:smithing_transform", "minecraft:smithing_trim"):
        return [(ingredient(obj.get(x)), 1) for x in ("template", "base", "addition")]
    return None

def recipe_audit(recipes, errors):
    warnings, references, tags, expected = [], set(), set(), []
    counts = Counter()
    for ident, obj in recipes.items():
        typ = obj.get("type")
        counts[str(typ)] += 1
        def fail(reason):
            errors.append({"id": ident, "reason": reason})
        if not rid(typ):
            fail("invalid recipe serializer ID")
            continue
        if not obj.get("neoforge:conditions") and not obj.get("conditions"):
            expected.append(ident)
        shaped = typ in ("minecraft:crafting_shaped", "slavicmyths:armorer_shaped")
        if shaped:
            pat, key = obj.get("pattern"), obj.get("key")
            limit = 4 if typ.startswith("slavicmyths:") else 3
            if (not isinstance(pat, list) or not 1 <= len(pat) <= limit or
                not all(isinstance(s, str) and 1 <= len(s) <= limit for s in pat) or
                len({len(s) for s in pat}) != 1 or not isinstance(key, dict)):
                fail("invalid shaped dimensions or key")
                continue
            used = set("".join(pat)) - {" "}
            if not used or used != set(key) or any(len(k) != 1 for k in key):
                fail("undefined/unused pattern key or empty pattern")
        try:
            slots = recipe_slots(obj)
        except (TypeError, AttributeError) as exc:
            fail("malformed ingredients: " + str(exc))
            continue
        if slots is None:
            warnings.append({"id": ident, "reason": "serializer requires native/special coverage", "type": typ})
        else:
            if not slots:
                fail("no modeled input slots")
            for alternatives, count in slots:
                if not integer(count, 1, 64):
                    fail("invalid ingredient count")
                if alternatives is None:
                    warnings.append({"id": ident, "reason": "ingredient syntax requires native validation"})
                else:
                    for alt in alternatives:
                        (tags if alt.startswith("#") else references).add(alt.lstrip("#"))
        if "result" in obj:
            stack = result_stack(obj["result"])
            if stack is None:
                fail("invalid result stack ID/count")
            else:
                references.add(stack[0])
        for node in walk(obj):
            if isinstance(node.get("item"), str) and rid(node["item"]):
                references.add(rid(node["item"]))
            if isinstance(node.get("tag"), str) and rid(node["tag"]):
                tags.add(rid(node["tag"]))
    return {"serializer_counts": dict(counts), "unmodeled": warnings,
            "item_references": sorted(references), "ingredient_tags": sorted(tags),
            "unconditional_recipe_ids": sorted(expected)}

def loot_audit(tables, errors):
    items, refs, functions, conditions = set(), set(), Counter(), Counter()
    for ident, obj in tables.items():
        pools = obj.get("pools", [])
        if not isinstance(pools, list):
            errors.append({"id": ident, "reason": "pools must be an array"})
        for node in walk(obj):
            typ = node.get("type")
            if typ in ("minecraft:item", "minecraft:loot_table"):
                raw = node.get("name", node.get("value"))
                if typ == "minecraft:loot_table" and isinstance(raw, dict):
                    continue # inline table, its entries are visited
                ref = rid(raw)
                if not ref:
                    errors.append({"id": ident, "reason": "invalid loot entry reference", "value": raw})
                elif typ == "minecraft:item":
                    items.add(ref)
                else:
                    refs.add(ref)
                    if ref.startswith("slavicmyths:") and ref not in tables:
                        errors.append({"id": ident, "reason": "missing local loot table", "value": ref})
            if isinstance(node.get("function"), str):
                functions[node["function"]] += 1
            if isinstance(node.get("condition"), str):
                conditions[node["condition"]] += 1
            if node.get("condition") == "minecraft:random_chance":
                value = node.get("chance")
                if type(value) in (float, int) and not 0 <= value <= 1:
                    errors.append({"id": ident, "reason": "random_chance outside 0..1"})
    return {"item_references": sorted(items), "table_references": sorted(refs),
            "function_counts": dict(functions), "condition_counts": dict(conditions),
            "scope_limit": "Static references only; no simulated Fortune/Silk Touch or drop probabilities."}

def progression_audit(adv, recipes, loot, errors):
    parents, manual, grants = {}, [], set()
    for ident, obj in adv.items():
        p = obj.get("parent")
        if p is not None:
            p = rid(p)
            if p is None or p.startswith("slavicmyths:") and p not in adv:
                errors.append({"id": ident, "reason": "missing or invalid parent", "parent": p})
            elif p in adv:
                parents[ident] = p
        crit = obj.get("criteria")
        if not isinstance(crit, dict) or not crit:
            errors.append({"id": ident, "reason": "missing criteria"})
            continue
        req = obj.get("requirements", [[x] for x in crit])
        if (not isinstance(req, list) or not req or
            any(not isinstance(group, list) or not group or any(x not in crit for x in group) for group in req)):
            errors.append({"id": ident, "reason": "invalid criterion requirements"})
        elif {x for group in req for x in group} != set(crit):
            errors.append({"id": ident, "reason": "criteria absent from requirements"})
        if any(isinstance(c, dict) and c.get("trigger") == "minecraft:impossible" for c in crit.values()):
            manual.append(ident)
        rewards = obj.get("rewards", {})
        if isinstance(rewards, dict):
            for name in rewards.get("recipes", []):
                ref = rid(name)
                if ref and ref.startswith("slavicmyths:") and ref not in recipes:
                    errors.append({"id": ident, "reason": "missing reward recipe", "recipe": ref})
            for name in rewards.get("loot", []):
                ref = rid(name)
                if ref and ref.startswith("slavicmyths:") and ref not in loot:
                    errors.append({"id": ident, "reason": "missing reward loot", "loot": ref})
    for start in sorted(parents):
        visited, cur = set(), start
        while cur in parents:
            if cur in visited:
                errors.append({"id": start, "reason": "advancement parent cycle", "at": cur})
                break
            visited.add(cur)
            cur = parents[cur]
    # Source evidence for manual grants is only a review aid, never proof of reachability.
    java = "\n".join(p.read_text(encoding="utf-8", errors="replace") for p in (ROOT / "src/main/java").rglob("*.java"))
    for name in manual:
        if '"' + name.split(":", 1)[1] + '"' in java:
            grants.add(name)
    return {"manual_criteria": sorted(manual), "manual_id_literal_found": sorted(grants),
            "manual_without_literal": sorted(set(manual) - grants),
            "scope_limit": "Advancement graph only; Java literals do not establish that a survival route works."}

def economy_audit(recipes, loot_items, errors):
    outputs, consumers, simple = set(), set(), defaultdict(list)
    for ident, obj in recipes.items():
        out = result_stack(obj.get("result"))
        if not out:
            continue
        outputs.add(out[0])
        try:
            slots = recipe_slots(obj)
        except (TypeError, AttributeError):
            continue
        if not slots or any(a is None or not integer(n) for a, n in slots):
            continue
        consumers.update(x for a, n in slots for x in a if not x.startswith("#"))
        # Exact vanilla crafting, no component copying, tags, alternative inputs, fuel or station recipes.
        if obj.get("type") not in ("minecraft:crafting_shaped", "minecraft:crafting_shapeless"):
            continue
        if obj.get("conditions") or obj.get("neoforge:conditions"):
            continue
        if any(len(a) != 1 or next(iter(a)).startswith("#") for a, n in slots):
            continue
        if isinstance(obj.get("result"), dict) and obj["result"].get("components"):
            continue
        inputs = Counter()
        for a, n in slots:
            inputs[next(iter(a))] += n
        if len(inputs) == 1:
            source, amount = next(iter(inputs.items()))
            simple[source].append((out[0], Fraction(out[1], amount), ident, amount, out[1]))
    candidates = []
    for source, edges in sorted(simple.items()):
        for target, ratio, name, used, made in edges:
            for back, ratio2, name2, used2, made2 in simple.get(target, []):
                if back == source and ratio * ratio2 > 1 and name <= name2:
                    candidates.append({"item": source, "recipe": name, "reverse": name2,
                                       "multiplier": str(ratio * ratio2),
                                       "ratio": [used, made, used2, made2]})
    catalog = ROOT / "src/main/resources/assets/slavicmyths/creative_catalog.tsv"
    catalog_ids = {"slavicmyths:" + line.split("\t")[0] for line in catalog.read_text(encoding="utf-8").splitlines()
                   if line and not line.startswith("#")}
    return {"catalog_items": len(catalog_ids), "recipe_outputs": sorted(outputs),
            "loot_outputs": sorted(loot_items), "ingredient_items": sorted(consumers),
            "no_static_recipe_or_loot_source": sorted(catalog_ids - outputs - loot_items),
            "profitable_direct_conversion_candidates": candidates,
            "scope_limit": "Candidates only: Java rewards, trades, crops, worldgen, crafting remainders and conditional unlocks require native review."}

def self_test():
    assert ingredient([{"item": "minecraft:stick"}, {"tag": "minecraft:planks"}]) == {"minecraft:stick", "#minecraft:planks"}
    assert ingredient({"type": "custom:test"}) is None
    a = {"slavicmyths:a": {"type": "minecraft:crafting_shaped", "pattern": ["XX"], "key": {"Y": {"item": "minecraft:stick"}}, "result": {"id": "minecraft:stick"}}}
    errs = []
    recipe_audit(a, errs)
    assert any("pattern key" in x["reason"] for x in errs)
    assert result_stack({"id": "minecraft:stick", "count": 0}) is None
    errs = []
    loot_audit({"slavicmyths:a": {"pools": [{"entries": [{"type": "minecraft:loot_table", "value": "slavicmyths:missing"}]}]}}, errs)
    assert errs
    print("ECONOMY_AUDIT_SELFTEST_PASS")

def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--section", choices=("recipes", "loot", "progression", "economy", "native-manifest"))
    parser.add_argument("--self-test", action="store_true")
    args = parser.parse_args()
    if args.self_test:
        self_test()
        return
    if not args.section:
        parser.error("--section required")
    recipes, re_err = load("recipe")
    loot, lo_err = load("loot_table")
    adv, ad_err = load("advancement")
    section = args.section
    if section == "recipes":
        errors, count = re_err, len(recipes)
        result = recipe_audit(recipes, errors)
    elif section == "loot":
        errors, count = lo_err, len(loot)
        result = loot_audit(loot, errors)
    elif section == "progression":
        errors, count = re_err + lo_err + ad_err, len(adv)
        result = progression_audit(adv, recipes, loot, errors)
    elif section == "economy":
        errors, count = re_err + lo_err, len(recipes)
        result = economy_audit(recipes, set(loot_audit(loot, [])["item_references"]), errors)
    else:
        errors, count = re_err + lo_err, len(recipes)
        rr = recipe_audit(recipes, errors)
        lr = loot_audit(loot, errors)
        result = {"recipe_ids": rr["unconditional_recipe_ids"],
                  "item_ids": sorted(set(rr["item_references"] + lr["item_references"])),
                  "tag_ids": rr["ingredient_tags"]}
    if count == 0:
        errors.append({"reason": "no resources discovered"})
    OUT.mkdir(parents=True, exist_ok=True)
    receipt = {"section": section, "commit": subprocess.check_output(["git", "rev-parse", "HEAD"], cwd=ROOT, text=True).strip(),
               "status": "FAIL" if errors else "PASS_STATIC_SCOPE", "scanned": count, "errors": errors, **result}
    (OUT / (section + ".json")).write_text(json.dumps(receipt, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    print("ECONOMY_QA", section, receipt["status"], "scanned", count, "errors", len(errors), flush=True)
    for error in errors[:50]:
        print(json.dumps(error, ensure_ascii=False), flush=True)
    if errors:
        raise SystemExit(1)

if __name__ == "__main__":
    main()
