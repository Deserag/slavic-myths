#!/usr/bin/env python3
"""Read-only inventory of entity class ownership and migration references."""
import json
from pathlib import Path
import re
import subprocess
from collections import Counter

ROOT = Path(__file__).resolve().parents[2]
JAVA = ROOT / "src/main/java/org/slavicmyths"
PREFIX = "org.slavicmyths."
MOVED = {
    "AttackTimeline": PREFIX + "entity.ai.AttackTimeline",
    "WildlifeFamilyPlan": PREFIX + "entity.spawn.WildlifeFamilyPlan",
}
DECLARATION = re.compile(r"\b(?:class|record|interface|enum)\s+(\w+)\s*(?:<[^>{}]+>)?\s*(?:extends\s+([\w.]+))?")
IMPORT = re.compile(r"^\s*import\s+(?:static\s+)?([\w.]+(?:\.\*)?)\s*;", re.M)
PACKAGE = re.compile(r"^\s*package\s+([\w.]+)\s*;", re.M)
ENTITY_SUFFIX = re.compile(r"(Entity|Boss|Creature|Mob|Monster|Animal|Spirit|Projectile|Arrow|Goal|Brain|Renderer|Model|Mesh|Spawns|SpawnRules|BossBar|Threat|Targeting|Timeline)$")
ACTIVE = ("src/main/java/", "src/main/resources/", "tools/", "build.gradle", ".github/workflows/")


def main():
    tracked = subprocess.check_output(["git", "ls-files", "-z"], cwd=ROOT).decode().split("\0")
    sources = {}
    errors = []
    references = {name: [] for name in MOVED}
    for path in tracked:
        if not path or not path.startswith(ACTIVE):
            continue
        file = ROOT / path
        if file.suffix not in (".java", ".json", ".gradle", ".py", ".yml", ".yaml", ".toml"):
            continue
        content = file.read_text(encoding="utf-8", errors="replace")
        if path != "tools/refactoring/entity_architecture_inventory.py":
            for name, new in MOVED.items():
                legacy = PREFIX + "entity." + name
                if legacy in content or "org/slavicmyths/entity/" + name + ".java" in content:
                    errors.append("stale migrated reference: " + path + " -> " + legacy)
                if re.search(r"\b" + name + r"\b", content):
                    references[name].append(path)
        if file.suffix == ".java" and file.is_relative_to(JAVA):
            sources[path] = content
            package = PACKAGE.search(content)
            expected = PREFIX + file.relative_to(JAVA).parent.as_posix().replace("/", ".")
            if expected.endswith("."):
                expected = expected[:-1]
            if not package or package[1] != expected:
                errors.append("package/path mismatch: " + path)
    rows = []
    for path, content in sources.items():
        name = Path(path).stem
        declaration = next((m for m in DECLARATION.finditer(content) if m[1] == name), None)
        parent = declaration[2] if declaration else None
        if not ENTITY_SUFFIX.search(name) and not (parent and ENTITY_SUFFIX.search(parent)):
            continue
        package = PACKAGE.search(content)[1]
        local_imports = sorted(set(i for i in IMPORT.findall(content) if i.startswith(PREFIX)))
        inbound = [other for other, code in sources.items() if other != path and re.search(r"\b" + re.escape(name) + r"\b", code)]
        rows.append({"class": package + "." + name, "path": path, "extends": parent,
                     "imports": local_imports, "reference_candidates": inbound})
    counts = Counter(row["class"].split(".")[2] for row in rows)
    out = ROOT / "build/reports/refactoring/entity-architecture.json"
    out.parent.mkdir(parents=True, exist_ok=True)
    out.write_text(json.dumps({"candidate_classes": rows, "groups": dict(sorted(counts.items())),
                              "moved_references": references, "errors": errors,
                              "scope": "Lexical candidates only, not a resolved inheritance graph or a performance measurement."}, indent=2) + "\n")
    print(f"Entity architecture: {len(rows)} candidates, {len(counts)} packages, {len(errors)} migration errors")
    if errors:
        raise SystemExit("\n".join(errors))


if __name__ == "__main__":
    main()
