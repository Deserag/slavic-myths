"""Read-only lexical rune ownership inventory; not a compiler or resolved call graph."""
from pathlib import Path
import argparse
import json
import re

ROOT = Path(__file__).resolve().parents[2]
JAVA = ROOT / "src/main/java"
RUNES = JAVA / "org/slavicmyths/content/runes"


def inventory():
    sources = {p: p.read_text(encoding="utf8") for p in JAVA.rglob("*.java")}
    result = []
    for path in sorted(RUNES.rglob("*.java")):
        source = sources[path]
        fqn = path.relative_to(JAVA).as_posix()[:-5].replace("/", ".")
        simple = path.stem
        consumers = []
        for other, text in sources.items():
            if other == path:
                continue
            if fqn in text or (re.search(r"\b" + re.escape(simple) + r"\b", text)
                    and (f"import {fqn.rsplit('.', 1)[0]}.*;" in text
                         or f"package {fqn.rsplit('.', 1)[0]};" in text)):
                consumers.append(other.relative_to(ROOT).as_posix())
        result.append({
            "file": path.relative_to(ROOT).as_posix(),
            "fqn": fqn,
            "imports": re.findall(r"^import\s+(?:static\s+)?([^;]+);", source, re.M),
            "consumers": sorted(consumers),
            "subscribed": "@EventBusSubscriber" in source,
            "registry_operations": len(re.findall(r"\.register\(", source)),
            "persistent_accesses": source.count("getPersistentData()"),
            "public_mutable_candidates": re.findall(r"public static (?:final )?(?:Map|List|Set|HashMap|LinkedHashMap)<[^;]+;", source),
            "client_reference_candidate": bool(re.search(r"(?:net\.minecraft|org\.slavicmyths)\.client\.", source)),
        })
    return {"scope": "content/runes", "kind": "lexical candidates; manual classification required",
            "source_count": len(result), "files": result}


if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("--output", type=Path)
    args = parser.parse_args()
    data = json.dumps(inventory(), ensure_ascii=False, indent=2) + "\n"
    if args.output:
        args.output.parent.mkdir(parents=True, exist_ok=True)
        args.output.write_text(data, encoding="utf8")
    else:
        print(data, end="")
