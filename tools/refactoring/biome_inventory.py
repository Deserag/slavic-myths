#!/usr/bin/env python3
"""Read-only inventory of native biome data, regional rules and Java consumers.

The datapack files remain authoritative. Equal current membership is a report,
not authorization to merge independently overridable tag identities.
"""
import argparse
import collections
import json
from pathlib import Path
import re
import subprocess

ROOT = Path(__file__).resolve().parents[2]
DATA = "src/main/resources/data/"
JAVA = ROOT / "src/main/java"
CATEGORIES = ("tags/worldgen/biome/", "worldgen/biome/",
              "neoforge/biome_modifier/", "worldgen/structure/",
              "worldgen/configured_feature/", "worldgen/placed_feature/",
              "worldgen/structure_set/", "worldgen/world_preset/",
              "worldgen/flat_level_generator_preset/", "worldgen/noise_settings/",
              "dimension/", "dimension_type/")
JAVA_PATTERN = re.compile(
    r"Registries\.BIOME\b|TagKey\s*<\s*(?:[\w.]+\.)?Biome\s*>|"
    r"\b(?:Biomes|BiomeTags)\.\w+|\bgetBiome\s*\(|\bgetNoiseBiome\s*\("
)
KEY_PATTERN = re.compile(
    r"Registries\.BIOME\b|TagKey\s*<\s*(?:[\w.]+\.)?Biome\s*>"
)


def classify(path):
    if not path.startswith(DATA) or not path.endswith(".json"):
        return None
    namespace, relative = path[len(DATA):].split("/", 1)
    for category in CATEGORIES:
        if relative.startswith(category):
            return category, namespace + ":" + relative[len(category):-5]
    return None


def references(value):
    """Report only biome/tag references, not feature or entity resource IDs."""
    if isinstance(value, str):
        yield value, True
    elif isinstance(value, list):
        for entry in value:
            yield from references(entry)
    elif isinstance(value, dict) and isinstance(value.get("id"), str):
        yield value["id"], value.get("required", True)


def compare_baseline(base, current):
    paths = subprocess.check_output(
        ["git", "ls-tree", "-r", "--name-only", base], cwd=ROOT, text=True
    ).splitlines()
    old_paths = {path for path in paths if classify(path)}
    current_paths = set(current)
    differences = sorted(old_paths ^ current_paths)
    for path in sorted(old_paths & current_paths):
        old = json.loads(subprocess.check_output(
            ["git", "show", base + ":" + path], cwd=ROOT, text=True
        ))
        if old != current[path]:
            differences.append(path)
    return sorted(differences)


def inventory():
    data = {}
    groups = {category: {} for category in CATEGORIES}
    for path in sorted((ROOT / DATA).rglob("*.json")):
        relative = path.relative_to(ROOT).as_posix()
        result = classify(relative)
        if not result:
            continue
        category, identifier = result
        data[relative] = value = json.loads(path.read_text(encoding="utf-8"))
        groups[category][identifier] = value

    tags = groups["tags/worldgen/biome/"]
    biomes = groups["worldgen/biome/"]
    consumers = collections.defaultdict(list)
    missing = []
    for category, entries in groups.items():
        for identifier, value in entries.items():
            field = "values" if category == "tags/worldgen/biome/" else "biomes"
            for target, required in references(value.get(field)):
                consumers[target].append({"type": category, "source": identifier,
                                          "required": required})
                if target.startswith("#slavicmyths:") and target[1:] not in tags:
                    missing.append((identifier, target, required))
                if target.startswith("slavicmyths:") and target not in biomes:
                    missing.append((identifier, target, required))
    equal = collections.defaultdict(list)
    for identifier, value in tags.items():
        # Full payload equality (including replace/remove/required and order).
        equal[json.dumps(value, sort_keys=True, ensure_ascii=False)].append(identifier)

    java = []
    for path in sorted(JAVA.rglob("*.java")):
        for index, line in enumerate(path.read_text(encoding="utf-8").splitlines(), 1):
            if JAVA_PATTERN.search(line):
                java.append({"file": path.relative_to(ROOT).as_posix(), "line": index,
                             "source": line.strip(), "key_declaration": bool(KEY_PATTERN.search(line))})
    report = {
        "counts": {category: len(entries) for category, entries in groups.items()},
        "custom_biomes": sorted(key for key in biomes if key.startswith("slavicmyths:")),
        "tags": tags,
        "biome_consumers": dict(sorted(consumers.items())),
        "equal_tag_payloads": sorted(sorted(v) for v in equal.values() if len(v) > 1),
        "unresolved_local_references": sorted(missing),
        "java_candidates": java,
    }
    return data, report


def self_test():
    assert classify(DATA + "slavicmyths/tags/worldgen/biome/worldgen/core_forest.json") == (
        "tags/worldgen/biome/", "slavicmyths:worldgen/core_forest"
    )
    assert classify(DATA + "slavicmyths/worldgen/structure_set/test.json") == (
        "worldgen/structure_set/", "slavicmyths:test"
    )
    assert classify(DATA + "slavicmyths/recipe/test.json") is None
    assert list(references(["#slavicmyths:a", {"id": "slavicmyths:b", "required": False}])) == [
        ("#slavicmyths:a", True), ("slavicmyths:b", False)]
    assert KEY_PATTERN.search("TagKey<net.minecraft.world.level.biome.Biome> FOREST")
    assert JAVA_PATTERN.search("world.getBiome(pos).is(Biomes.SWAMP)")
    print("PASS biome inventory self-test")


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--baseline")
    parser.add_argument("--output", default="build/reports/refactoring/worldgen-biomes.json")
    parser.add_argument("--self-test", action="store_true")
    args = parser.parse_args()
    if args.self_test:
        self_test()
        return
    data, report = inventory()
    differences = compare_baseline(args.baseline, data) if args.baseline else []
    report["baseline"] = args.baseline
    report["native_data_differences"] = differences
    output = ROOT / args.output
    output.parent.mkdir(parents=True, exist_ok=True)
    output.write_text(json.dumps(report, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    print("BIOME_COUNTS", json.dumps(report["counts"], sort_keys=True))
    print("CUSTOM_BIOMES", ", ".join(report["custom_biomes"]))
    for group in report["equal_tag_payloads"]:
        print("EQUAL_TAG_PAYLOAD", ", ".join(group))
    for missing in report["unresolved_local_references"]:
        print("UNRESOLVED_LOCAL_REFERENCE", *missing)
    for entry in report["java_candidates"]:
        if entry["key_declaration"]:
            print("JAVA_BIOME_KEY", entry["file"], entry["line"], entry["source"][:240])
    print("JAVA_CANDIDATES", len(report["java_candidates"]))
    if differences:
        for path in differences:
            print("NATIVE_DATA_CHANGE", path)
        raise SystemExit("Native biome/tag/modifier/structure JSON parity failed")
    if args.baseline:
        print("PASS native worldgen resource JSON parity against", args.baseline)


if __name__ == "__main__":
    main()
