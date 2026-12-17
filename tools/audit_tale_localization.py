"""Report missing authored Tale Book text and navigation keys. No Minecraft launch."""
import argparse
import json
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
DATA = ROOT / "src/main/resources/data/slavicmyths/tales"
LANG = ROOT / "src/main/resources/assets/slavicmyths/lang"
STAGES = ("rumor", "discovered", "studied", "verified")

def load(path):
    return json.loads(path.read_text(encoding="utf-8"))

def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--strict", action="store_true")
    args = parser.parse_args()
    entries = {p.relative_to(DATA).as_posix()[:-5]: load(p)
               for p in sorted(DATA.rglob("*.json"))}
    print(f"Authored entries: {len(entries)}")
    failed = False
    for locale in ("ru_ru", "en_us"):
        dictionary = load(LANG / f"{locale}.json")
        missing, navigation = [], set()
        for path, entry in entries.items():
            required = [entry["title"], *(f"tales.entry.{path}.{stage}" for stage in STAGES)]
            for key in required:
                if not isinstance(dictionary.get(key), str) or not dictionary[key].strip():
                    missing.append((path, key))
            for field in ("part", "chapter", "section"):
                key = f"tales.{field}.{entry[field]}"
                if not dictionary.get(key):
                    navigation.add(key)
        print(f"{locale}: {len({path for path, _ in missing})} incomplete entries, {len(missing)} missing keys")
        for path, key in missing:
            print(f"  {path}: {key}")
        for key in sorted(navigation):
            print(f"  Navigation: {key}")
        failed |= bool(missing or navigation)
    return int(args.strict and failed)

if __name__ == "__main__":
    raise SystemExit(main())
