"""Report authored Tale Book coverage across every language namespace."""
import argparse
import json
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
ASSETS = ROOT / "src/main/resources/assets"
DATA = ROOT / "src/main/resources/data/slavicmyths/tales"
STAGES = ("rumor", "discovered", "studied", "verified")

def load(path):
    def unique(pairs):
        result = {}
        for key, value in pairs:
            if key in result:
                raise ValueError(f"{path}: duplicate JSON key {key}")
            result[key] = value
        return result
    return json.loads(path.read_text(encoding="utf-8"), object_pairs_hook=unique)

def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--strict", action="store_true")
    args = parser.parse_args()
    entries = {p.relative_to(DATA).as_posix()[:-5]: load(p)
               for p in sorted(DATA.rglob("*.json"))}
    print(f"Authored entries: {len(entries)}")
    # Curated production pages use authored recipe files, not generated IDs.
    # Scope is explicit: legacy pages may refer to loader-generated recipes.
    production = (
        "industry", "manual_textile_chain", "manual_kitchen_chain",
        "manual_farm_tools", "manual_craft_stations", "manual_brewing_chain",
    )
    recipe_count, broken = 0, []
    for name in production:
        if name not in entries:
            broken.append(f"missing production article {name}")
            continue
        entry = entries[name]
        for subject in entry.get("subjects", []):
            if subject.startswith("recipe/slavicmyths:"):
                recipe_count += 1
                recipe_id = subject.removeprefix("recipe/slavicmyths:")
                path = DATA.parent / "recipe" / f"{recipe_id}.json"
                if not path.is_file():
                    broken.append(f"{name}: missing recipe {recipe_id}")
        for link in entry.get("links", []):
            if link.startswith("slavicmyths:") and link.removeprefix("slavicmyths:") not in entries:
                broken.append(f"{name}: missing authored article {link}")
    print(f"Production recipe subjects: {recipe_count}; broken recipe/article links: {len(broken)}")
    for problem in broken:
        print(f"  {problem}")
    failed = bool(broken)
    for locale in ("ru_ru", "en_us"):
        values, owners, conflicts = {}, {}, []
        files = sorted(ASSETS.glob(f"*/lang/{locale}.json"))
        if not files:
            raise ValueError(f"No locale files for {locale}")
        for path in files:
            for key, value in load(path).items():
                if key.startswith("tales.") and key in values and values[key] != value:
                    conflicts.append((key, owners[key], path))
                values[key], owners[key] = value, path
        missing, navigation = [], set()
        for path, entry in entries.items():
            required = [entry["title"], *(f"tales.entry.{path}.{stage}" for stage in STAGES)]
            for key in required:
                if not isinstance(values.get(key), str) or not values[key].strip():
                    missing.append((path, key))
            for field in ("part", "chapter", "section"):
                key = f"tales.{field}.{entry[field]}"
                if not values.get(key):
                    navigation.add(key)
        print(f"{locale}: {len(files)} dictionaries; {len({path for path, _ in missing})} incomplete entries, {len(missing)} missing keys")
        for path, key in missing:
            print(f"  {path}: {key}")
        for key in sorted(navigation):
            print(f"  Navigation: {key}")
        for key, first, second in conflicts:
            print(f"  Conflict: {key}: {first.relative_to(ROOT)} / {second.relative_to(ROOT)}")
        failed |= bool(missing or navigation or conflicts)
    return int(args.strict and failed)

if __name__ == "__main__":
    raise SystemExit(main())
