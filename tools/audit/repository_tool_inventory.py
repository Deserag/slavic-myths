"""Read-only inventory of tracked tools, CI workflows and Gradle path references.

Reports literal and filename/class-name hints, not reachability or permission
to delete. Dynamic paths, shell expansion, external calls and manual usage
require human review. Run on a clean checkout before any tool migration.
"""
from collections import Counter, defaultdict
from pathlib import Path, PurePosixPath
import argparse
import json
import re
import subprocess

ROOT = Path(__file__).resolve().parents[2]
SELF = "tools/audit/repository_tool_inventory.py"
TEXT = {".py", ".java", ".gradle", ".kts", ".yml", ".yaml", ".json", ".toml",
        ".md", ".txt", ".ps1", ".bat", ".sh", ".properties", ".xml", ".csv",
        ".tsv", ".js", ".cjs", ".mcmeta", ".cfg", ".html", ".svg"}
TOKEN = re.compile(r"(?<![\w./-])tools/(?:[\w.@+-]+/)*[\w.@+-]+")
WORD = re.compile(r"[\w.@+-]+")
SPECIAL = {"README.md", "__init__.py", "README", "LICENSE", "build.gradle"}


def scope(path):
    if path.startswith(".github/workflows/"):
        return "ci"
    if path == "build.gradle" or path.startswith("gradle/") or path.endswith(".gradle"):
        return "gradle"
    if path.startswith("src/main/"):
        return "production"
    if path.startswith("src/"):
        return "source-test"
    if path.startswith("docs/"):
        return "docs"
    if path.startswith("tools/"):
        return "tools"
    return "other"


def inventory(paths, read):
    tools = sorted(p for p in paths if p.startswith("tools/"))
    keys = set(tools)
    for path in tools:
        keys.update(str(a) for a in PurePosixPath(path).parents
                    if str(a).startswith("tools/"))
    by_name = defaultdict(set)
    for key in keys:
        name = PurePosixPath(key).name
        if name not in SPECIAL and len(name) >= 5:
            by_name[name].add(key)
        if key in tools and name.endswith(".java"):
            stem = PurePosixPath(name).stem
            if len(stem) >= 6:
                by_name[stem].add(key)
    literal, hints, unresolved = defaultdict(set), defaultdict(set), defaultdict(set)
    skipped = []
    for path in sorted(paths):
        if path == SELF or (PurePosixPath(path).suffix.lower() not in TEXT
                            and path not in {"gradlew", ".gitignore", ".gitattributes"}):
            continue
        try:
            content = read(path)
        except (UnicodeError, OSError):
            skipped.append(path)
            continue
        normalized = content.replace("\\", "/")
        for match in set(TOKEN.findall(normalized)):
            if match in keys:
                if match != path:
                    literal[match].add(path)
            else:
                unresolved[match].add(path)
        # Unique and ambiguous basename/class matches are only weak hints.
        # This also recognizes Path(...)/"tools"/"directory" constructions.
        for word in set(WORD.findall(content)):
            for key in by_name.get(word, ()):
                if key != path:
                    hints[key].add(path)
    records = []
    for path in tools:
        ancestors = [str(a) for a in PurePosixPath(path).parents if str(a).startswith("tools/")]
        direct = literal[path]
        inherited = set().union(*(literal[a] for a in ancestors))
        weak = set().union(hints[path], *(hints[a] for a in ancestors))
        weak -= direct | inherited
        direct -= {path}
        inherited -= {path}
        weak -= {path}
        strong = direct | inherited
        categories = sorted({scope(p) for p in strong})
        if strong:
            evidence = "literal-or-directory-reference"
        elif weak:
            evidence = "name-hint-only"
        else:
            evidence = "manual-review-no-static-evidence"
        records.append({"path": path, "group": path.split("/")[1],
                        "evidence": evidence, "reference_scopes": categories,
                        "literal_keys": [k for k in [path, *ancestors] if literal[k]],
                        "name_hint_keys": [k for k in [path, *ancestors] if hints[k]]})
    def edges(mapping):
        return {key: sorted(sources) for key, sources in sorted(mapping.items()) if sources}
    return {
        "summary": {"tools_files": len(tools),
                    "workflow_files": sum(p.startswith(".github/workflows/") for p in paths),
                    "evidence_counts": dict(sorted(Counter(r["evidence"] for r in records).items())),
                    "groups": dict(sorted(Counter(r["group"] for r in records).items())),
                    "extensions": dict(sorted(Counter(PurePosixPath(p).suffix.lower() for p in tools).items())),
                    "gradle_tools_literal_keys": sum(any(scope(p) == "gradle" for p in refs)
                                                     for refs in literal.values()),
                    "ci_tools_literal_keys": sum(any(scope(p) == "ci" for p in refs)
                                                 for refs in literal.values())},
        "files": records, "literal_references": edges(literal),
        "name_hints": edges(hints), "unresolved_literal_candidates": edges(unresolved),
        "skipped_non_utf8_or_unreadable": skipped,
        "limitations": "Directory references do not prove every descendant is used. Name hints can be ambiguous. "
                       "Unresolved tokens can be glob or dynamically generated prefixes. Absence of evidence is not "
                       "evidence of obsolescence. Check dynamic and manual invocations, ownership, and CI before moving."
    }


def self_test():
    fixture = {
        "tools/tests/ships/Proof.java": "class Proof {}",
        "tools/tests/ships/Other.java": "class Other {}",
        "tools/deploy/install.py": "pass",
        "tools/unused/old.py": "pass",
        "tools/fixture/Oracle.java": "class Oracle {}",
        "build.gradle": "java.srcDir 'tools/tests/ships'",
        ".github/workflows/ships.yml": "run: javac tools/tests/ships/Proof.java",
        "docs/ship.md": "python tools/missing.py; Oracle",
        "README.md": "Path('tools') / 'deploy' / 'install.py'",
        "src/main/java/Example.java": "class Example {}",
    }
    result = inventory(list(fixture), fixture.__getitem__)
    by_path = {r["path"]: r for r in result["files"]}
    assert result["summary"]["tools_files"] == 5
    assert by_path["tools/tests/ships/Proof.java"]["reference_scopes"] == ["ci", "gradle"]
    assert by_path["tools/tests/ships/Other.java"]["reference_scopes"] == ["gradle"]
    assert by_path["tools/deploy/install.py"]["evidence"] == "name-hint-only"
    assert by_path["tools/fixture/Oracle.java"]["evidence"] == "name-hint-only"
    assert by_path["tools/unused/old.py"]["evidence"] == "manual-review-no-static-evidence"
    assert result["unresolved_literal_candidates"]["tools/missing.py"] == ["docs/ship.md"]
    print("Repository tool inventory self-test PASS")


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--self-test", action="store_true")
    parser.add_argument("--output", default="build/reports/refactoring/repository-tools.json")
    args = parser.parse_args()
    if args.self_test:
        self_test()
        return
    paths = [p.decode("utf-8") for p in subprocess.check_output(
        ["git", "-C", str(ROOT), "ls-files", "-z"]).split(b"\0") if p]
    report = inventory(paths, lambda p: (ROOT / p).read_text(encoding="utf-8-sig"))
    report["head"] = subprocess.check_output(
        ["git", "-C", str(ROOT), "rev-parse", "HEAD"], text=True).strip()
    out = ROOT / args.output
    out.parent.mkdir(parents=True, exist_ok=True)
    out.write_text(json.dumps(report, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")
    print(json.dumps(report["summary"], ensure_ascii=False, sort_keys=True))
    print("REPORT:", out.relative_to(ROOT))


if __name__ == "__main__":
    main()
