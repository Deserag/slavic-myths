#!/usr/bin/env python3
"""Read-only inventory of entity class ownership and migration references."""
import json
from pathlib import Path
import re
import subprocess
from collections import Counter, defaultdict

ROOT = Path(__file__).resolve().parents[2]
JAVA = ROOT / "src/main/java/org/slavicmyths"
PREFIX = "org.slavicmyths."
MANIFEST = json.loads((ROOT / "tools/refactoring/entity_migrations.json").read_text(encoding="utf-8"))
MOVED = {row["old"]: row["new"] for row in MANIFEST["migrations"]}
DECLARATION = re.compile(r"\b(?:class|record|interface|enum)\s+(\w+)\s*(?:<[^>{}]+>)?\s*(?:extends\s+([\w.]+))?")
IMPORT = re.compile(r"^\s*import\s+(?:static\s+)?([\w.]+(?:\.\*)?)\s*;", re.M)
PACKAGE = re.compile(r"^\s*package\s+([\w.]+)\s*;", re.M)
ENTITY_SUFFIX = re.compile(r"(Entity|Boss|Creature|Mob|Monster|Animal|Spirit|Projectile|Arrow|Goal|Brain|Renderer|Model|Mesh|Spawns|SpawnRules|BossBar|Threat|Targeting|Timeline)$")
ACTIVE = ("src/main/java/", "src/main/resources/", "tools/", "build.gradle", ".github/workflows/")


def has_legacy_reference(content, legacy):
    # A moved class may share its prefix with a registration or helper class
    # (WinterOwl vs WinterOwlContent). Only match complete Java identifiers.
    return (re.search(r"(?<![\w$])" + re.escape(legacy) + r"(?![\w$])", content) is not None
            or legacy.replace(".", "/") + ".java" in content)


def verify_reference_matcher():
    name = "org.slavicmyths.example.OldEntity"
    assert has_legacy_reference("import " + name + ";", name)
    assert has_legacy_reference(name + ".Nested.class", name)
    assert has_legacy_reference(name.replace(".", "/") + ".java", name)
    assert not has_legacy_reference(name + "Content.init();", name)
    assert not has_legacy_reference(name + "Renderer", name)


def main():
    verify_reference_matcher()
    tracked = subprocess.check_output(["git", "ls-files", "-z"], cwd=ROOT).decode().split("\0")
    sources = {}
    errors = []
    layout_candidates = []
    symbol_references = defaultdict(list)
    references = {legacy: [] for legacy in MOVED}
    for path in tracked:
        if not path or not path.startswith(ACTIVE):
            continue
        file = ROOT / path
        if file.suffix not in (".java", ".json", ".gradle", ".py", ".yml", ".yaml", ".toml"):
            continue
        content = file.read_text(encoding="utf-8", errors="replace")
        if path not in ("tools/refactoring/entity_architecture_inventory.py", "tools/refactoring/entity_migrations.json", "tools/refactoring/entity_migration_contract.py"):
            for legacy, new in MOVED.items():
                name = legacy.rsplit(".", 1)[-1]
                if has_legacy_reference(content, legacy):
                    if path.startswith(("src/main/", ".github/workflows/")) or file.suffix in (".java", ".gradle"):
                        errors.append("stale migrated reference: " + path + " -> " + legacy)
                    else:
                        layout_candidates.append("historical tool reference: " + path + " -> " + legacy)
                if re.search(r"\b" + name + r"\b", content):
                    references[legacy].append(path)
        if file.suffix == ".java" and file.is_relative_to(JAVA):
            sources[path] = content
            for symbol in set(re.findall(r"\b[A-Za-z_$][\w$]*\b", content)):
                symbol_references[symbol].append(path)
            package = PACKAGE.search(content)
            expected = PREFIX + file.relative_to(JAVA).parent.as_posix().replace("/", ".")
            if expected.endswith("."):
                expected = expected[:-1]
            if not package or package[1] != expected:
                layout_candidates.append("package/path mismatch: " + path)
                if any(file.stem == new.rsplit('.', 1)[-1] for new in MOVED.values()):
                    errors.append("migrated " + layout_candidates[-1])
    rows = []
    for path, content in sources.items():
        if "import org.slavicmyths.entity.*;" in content:
            layout_candidates.append("legacy wildcard: " + path)
        name = Path(path).stem
        declaration = next((m for m in DECLARATION.finditer(content) if m[1] == name), None)
        parent = declaration[2] if declaration else None
        if not ENTITY_SUFFIX.search(name) and not (parent and ENTITY_SUFFIX.search(parent)):
            continue
        package_match = PACKAGE.search(content)
        if not package_match:
            continue
        package = package_match[1]
        local_imports = sorted(set(i for i in IMPORT.findall(content) if i.startswith(PREFIX)))
        inbound = [other for other in symbol_references[name] if other != path]
        rows.append({"class": package + "." + name, "path": path, "extends": parent,
                     "imports": local_imports, "reference_candidates": inbound})
    counts = Counter(row["class"].split(".")[2] for row in rows)
    out = ROOT / "build/reports/refactoring/entity-architecture.json"
    out.parent.mkdir(parents=True, exist_ok=True)
    out.write_text(json.dumps({"candidate_classes": rows, "groups": dict(sorted(counts.items())),
                              "moved_references": references, "layout_candidates": layout_candidates, "errors": errors,
                              "scope": "Lexical candidates only, not a resolved inheritance graph or a performance measurement."}, indent=2) + "\n")
    print(f"Entity architecture: {len(rows)} candidates, {len(counts)} packages, {len(errors)} migration errors")
    if errors:
        raise SystemExit("\n".join(errors))


if __name__ == "__main__":
    main()
