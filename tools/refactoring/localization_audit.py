#!/usr/bin/env python3
"""Inventory all bundled language resources and flag untranslated registry/resource names.
Static coverage is a lower bound: generated registrations and external UI are not executed.
"""
import argparse
import collections
import json
import re
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
ASSETS = ROOT / "src/main/resources/assets"
JAVA = ROOT / "src/main/java"
NAMESPACE = "slavicmyths"

def load_languages():
    languages = {}
    duplicates = []
    for locale in ("ru_ru", "en_us"):
        merged = {}
        for file in sorted(ASSETS.glob(f"*/lang/{locale}.json")):
            def hook(items):
                data = {}
                for key, value in items:
                    if key in data:
                        duplicates.append([locale, str(file.relative_to(ROOT)), key, "within file"])
                    data[key] = value
                return data
            values = json.loads(file.read_text(encoding="utf-8-sig"), object_pairs_hook=hook)
            for key, value in values.items():
                if key in merged:
                    duplicates.append([locale, str(file.relative_to(ROOT)), key, "across namespaces"])
                if not isinstance(value, str):
                    raise ValueError(f"{file}: invalid translation {key}")
                merged[key] = value
        languages[locale] = merged
    return languages, duplicates

def scan():
    langs, duplicates = load_languages()
    ru, en = langs["ru_ru"], langs["en_us"]
    both = set(ru) & set(en)
    creative = {line.split("\t")[0] for line in
                (ASSETS / NAMESPACE / "creative_catalog.tsv").read_text(encoding="utf-8").splitlines()
                if line.strip() and not line.startswith("#")}
    def keys(kind, id):
        if kind == "item":
            return [f"item.{NAMESPACE}.{id}", f"block.{NAMESPACE}.{id}"]
        return [f"{kind}.{NAMESPACE}.{id}"]
    def missing(kind, id):
        return not any(k in both for k in keys(kind, id))
    registry = collections.defaultdict(set)
    refs = collections.defaultdict(list)
    fallbacks = collections.defaultdict(list)
    literal_names = []
    russian_boss_literals = []
    sources = sorted(JAVA.rglob("*.java"))
    source_texts = {str(f.relative_to(ROOT)): f.read_text(encoding="utf-8") for f in sources}
    empty_usage = {key: [] for lang in langs.values() for key, value in lang.items() if not value.strip()}
    registration = re.compile(r'\b(ENTITIES|ITEMS|BLOCKS|EFFECTS)\s*\.\s*register(?:Block|Item|SimpleBlock|SimpleItem)?\s*\(\s*"([a-z0-9_./-]+)"\s*(?=,)')
    kinds = {"ENTITIES": "entity", "ITEMS": "item", "BLOCKS": "block", "EFFECTS": "effect"}
    calls = re.compile(r'\b(?:Component|I18n)\s*\.\s*(translatableWithFallback|translatable|exists|get)\s*\(\s*"([^"\\]+)"\s*(?=[,)])')
    for file in sources:
        text = file.read_text(encoding="utf-8")
        rel = str(file.relative_to(ROOT))
        for key in empty_usage:
            # Search the full key and its suffix used in dynamically constructed descriptions.
            tail = key.rsplit(".", 1)[-1]
            for i, line in enumerate(text.splitlines(), 1):
                if tail in line:
                    empty_usage[key].append([rel, i, line.strip()[:500]])
        for m in registration.finditer(text):
            registry[(kinds[m[1]], m[2])].add(rel)
        for m in calls.finditer(text):
            key = m[2]
            if "." not in key or key.startswith(("item.minecraft.", "block.minecraft.", "entity.minecraft.",
                                                    "effect.minecraft.", "key.keyboard.", "key.mouse.")):
                continue
            if key.startswith("gui.") and "slavicmyths" not in key:
                continue
            if key not in both:
                target = fallbacks if m[1] == "translatableWithFallback" else refs
                target[key].append([rel, text.count("\n", 0, m.start()) + 1])
        for m in re.finditer(r'\bComponent\s*\.\s*literal\s*\(\s*"([^"\\]+)"', text):
            value = m[1]
            if re.search(r'[A-Za-z]{3,}', value) and not re.search(r'[А-Яа-яЁё]', value):
                literal_names.append([rel, text.count("\n", 0, m.start()) + 1, value])
        for m in re.finditer(r'new\s+(?:\w+\.)*(?:CreatureBossBar|ServerBossEvent)\s*\([^;\n]{0,200}?Component\.literal\("([^"\\]+)"', text):
            russian_boss_literals.append([rel, text.count("\n", 0, m.start()) + 1, m[1]])
    models = sorted((ASSETS / NAMESPACE / "models/item").glob("*.json"))
    blocks = sorted((ASSETS / NAMESPACE / "blockstates").glob("*.json"))
    missing_models = {f.stem for f in models if missing("item", f.stem)}
    # Model override/parent references are evidence that an asset is a rendering variant.
    referenced_models = set()
    for model in models:
        try:
            body = json.loads(model.read_text(encoding="utf-8"))
        except (ValueError, OSError):
            continue
        if not isinstance(body, dict):
            continue
        refs_to_models = [body.get("parent", "")] + [o.get("model", "") for o in body.get("overrides", [])
                                                   if isinstance(o, dict)]
        for ref in refs_to_models:
            if isinstance(ref, str) and ref.startswith("slavicmyths:item/"):
                referenced_models.add(ref.split("/", 1)[1])
    # Search exact Java string literals only; substring matches inside model paths do not prove registration.
    candidate_sources = collections.defaultdict(list)
    candidate_pattern = re.compile(r'"(' + "|".join(re.escape(x) for x in sorted(missing_models)) + r')"') if missing_models else None
    if candidate_pattern:
        for path, text in source_texts.items():
            for match in candidate_pattern.finditer(text):
                name = match[1]
                candidate_sources[name].append([path, text.count("\n", 0, match.start()) + 1,
                                                text[max(0, match.start()-80):match.end()+100]])
    # Actual references to slavicmyths item IDs in datapack JSON may expose dynamic registrations.
    # Do not assume every string in a data file is an item: collect only recognized item fields.
    item_refs = collections.defaultdict(set)
    data_root = ROOT / "src/main/resources/data"
    def walk_data(value, path):
        if isinstance(value, dict):
            for k, v in value.items():
                if k in ("item", "id", "name") and isinstance(v, str) and v.startswith("slavicmyths:"):
                    id = v.split(":", 1)[1]
                    if id in missing_models:
                        item_refs[id].add(path)
                walk_data(v, path)
        elif isinstance(value, list):
            for v in value:
                walk_data(v, path)
    for file in data_root.rglob("*.json"):
        if not any(part in ("recipe", "recipes", "loot_table", "loot_tables", "advancement", "advancements")
                   for part in file.parts):
            continue
        try:
            walk_data(json.loads(file.read_text(encoding="utf-8")), str(file.relative_to(ROOT)))
        except (OSError, ValueError):
            continue
    def placeholders(value):
        # Minecraft's translatable components support %s, %N$s and %%.
        implicit = 0
        result = []
        for match in re.finditer(r'%%|%(?:(\d+)\$)?s', value):
            if match[0] == "%%":
                continue
            if match[1]:
                result.append(int(match[1]))
            else:
                implicit += 1
                result.append(implicit)
        return sorted(result)
    report = {
        "language_counts": {k: len(v) for k, v in langs.items()},
        "duplicates": duplicates,
        "empty_values": [[locale, key] for locale, lang in langs.items()
                         for key, value in lang.items() if not value.strip()],
        "missing_ru": sorted(set(en) - set(ru)),
        "missing_en": sorted(set(ru) - set(en)),
        "creative_count": len(creative),
        "creative_missing": sorted(id for id in creative if missing("item", id)),
        "java_files": len(sources),
        "literal_registry_count": len(registry),
        "registry_missing": [{"kind": k, "id": id, "sources": sorted(paths)}
                             for (k, id), paths in sorted(registry.items()) if missing(k, id)],
        "model_count": len(models),
        "blockstate_count": len(blocks),
        "model_name_candidates": sorted(missing_models),
        "model_variant_references": sorted(missing_models & referenced_models),
        "untranslated_model_source_references": dict(sorted(candidate_sources.items())),
        "untranslated_model_datapack_references": {k: sorted(v) for k, v in sorted(item_refs.items())},
        "empty_value_usage": empty_usage,
        "blockstate_name_candidates": [f.stem for f in blocks if missing("block", f.stem)],
        "unresolved_literal_translation_calls": dict(sorted(refs.items())),
        "unresolved_fallback_translation_calls": dict(sorted(fallbacks.items())),
        "english_literal_candidates": literal_names,
        "boss_literal_name_candidates": russian_boss_literals,
        "placeholder_mismatches": [[k, ru[k], en[k]] for k in sorted(both)
                                   if placeholders(ru[k]) != placeholders(en[k])],
        "russian_latin_only": [[k, v] for k, v in sorted(ru.items())
                               if re.search(r"[A-Za-z]{3,}", v) and not re.search(r"[А-Яа-яЁё]", v)],
    }
    return report

def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--output", type=Path, default=ROOT / "build/reports/refactoring/localization.json")
    args = parser.parse_args()
    report = scan()
    args.output.parent.mkdir(parents=True, exist_ok=True)
    args.output.write_text(json.dumps(report, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    print("Localization inventory:", report["language_counts"], "creative:", report["creative_count"],
          "literal registries:", report["literal_registry_count"], "Java files:", report["java_files"])
    for key in ("duplicates", "empty_values", "missing_ru", "missing_en", "creative_missing", "registry_missing",
                "model_name_candidates", "blockstate_name_candidates", "unresolved_literal_translation_calls",
                "unresolved_fallback_translation_calls", "english_literal_candidates",
                "boss_literal_name_candidates", "placeholder_mismatches"):
        print(f"{key}: {len(report[key])}")
    langs, _ = load_languages()
    for key in ("entity.slavicmyths.ship_captain", "entity.slavicmyths.ship_captain_axe"):
        assert all(key in lang for lang in langs.values()), key
    assert not report["duplicates"], "Duplicate language keys"
    assert not report["missing_ru"] and not report["missing_en"], "Language parity regression"
    assert not report["creative_missing"], "Untranslated creative catalog item"
    assert not report["registry_missing"], "Untranslated literal registry path"
    assert not report["unresolved_literal_translation_calls"], "Missing literal translation"
    assert not report["unresolved_fallback_translation_calls"], "Missing fallback translation"
    assert not report["placeholder_mismatches"], "Locale placeholder mismatch"
    assert not report["blockstate_name_candidates"], "Missing blockstate name"
    print("Language parity, creative catalog, literal registries, blockstates and fallback calls PASS; model and literal candidates remain report-only.")

if __name__ == "__main__":
    main()
