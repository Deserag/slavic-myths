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
from path_reference_evidence import evidence as collect_path_evidence, category, self_test as evidence_self_test

ROOT = Path(__file__).resolve().parents[2]
SELF = "tools/audit/repository_tool_inventory.py"
PROTECTED = "tools/fixtures/protected-inputs.json"
TEXT = {".py", ".java", ".gradle", ".kts", ".yml", ".yaml", ".json", ".toml",
        ".md", ".txt", ".ps1", ".bat", ".sh", ".properties", ".xml", ".csv",
        ".tsv", ".js", ".cjs", ".mcmeta", ".cfg", ".html", ".svg"}
TOKEN = re.compile(r"(?<![\w./-])tools/(?:[\w.@+-]+/)*[\w.@+-]+")
DOC_TOKEN = re.compile(r"(?<![\w./-])docs/(?:[\w.@+-]+/)*[\w.@+-]+")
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
    doc_keys = {p for p in paths if p.startswith("docs/")}
    for path in tuple(doc_keys):
        doc_keys.update(str(a) for a in PurePosixPath(path).parents
                        if str(a).startswith("docs/"))
    doc_present, doc_missing = defaultdict(set), defaultdict(set)
    doc_usage = defaultdict(list)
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
        if path in {SELF, "tools/audit/path_reference_evidence.py"} or (PurePosixPath(path).suffix.lower() not in TEXT
                            and path not in {"gradlew", ".gitignore", ".gitattributes"}):
            continue
        try:
            content = read(path)
        except (UnicodeError, OSError):
            skipped.append(path)
            continue
        normalized = content.replace("\\", "/")
        if scope(path) in {"ci", "gradle", "tools", "source-test"} and PurePosixPath(path).suffix.lower() not in {".md", ".txt", ".csv", ".tsv", ".svg", ".html"}:
            doc_matches = set(DOC_TOKEN.findall(normalized))
            for match in doc_matches:
                (doc_present if match in doc_keys else doc_missing)[match].add(path)
            missing = doc_matches - doc_keys
            if missing:
                for key, row in collect_path_evidence(path, content, missing).items():
                    doc_usage[key].append(row)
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
    doc_categories = {key: category(rows) for key, rows in doc_usage.items()}
    return {
        "summary": {"tools_files": len(tools),
                    "workflow_files": sum(p.startswith(".github/workflows/") for p in paths),
                    "documentation_literal_present": len(doc_present),
                    "documentation_literal_missing_candidates": len(doc_missing),
                    "documentation_missing_evidence_counts": dict(sorted(Counter(doc_categories.values()).items())),
                    "evidence_counts": dict(sorted(Counter(r["evidence"] for r in records).items())),
                    "groups": dict(sorted(Counter(r["group"] for r in records).items())),
                    "extensions": dict(sorted(Counter(PurePosixPath(p).suffix.lower() for p in tools).items())),
                    "gradle_tools_literal_keys": sum(any(scope(p) == "gradle" for p in refs)
                                                     for refs in literal.values()),
                    "ci_tools_literal_keys": sum(any(scope(p) == "ci" for p in refs)
                                                 for refs in literal.values())},
        "files": records, "literal_references": edges(literal),
        "name_hints": edges(hints), "unresolved_literal_candidates": edges(unresolved),
        "documentation_literal_references": edges(doc_present),
        "documentation_missing_candidates": edges(doc_missing),
        "documentation_missing_usage": {key: {"category": doc_categories[key], "sources": rows}
                                         for key, rows in sorted(doc_usage.items())},
        "skipped_non_utf8_or_unreadable": skipped,
        "limitations": "Directory references do not prove every descendant is used. Name hints can be ambiguous. "
                       "Unresolved tokens can be glob or dynamically generated prefixes. Documentation candidates may be "
                       "outputs or historical paths rather than required inputs; they do not fail this inventory. "
                       "I/O evidence is flow-insensitive Python AST or non-Python lexical evidence, not reachability. "
                       "Write evidence without read signals is not proof of safe deletion. "
                       "Absence of evidence is not "
                       "evidence of obsolescence. Check dynamic and manual invocations, ownership, and CI before moving."
    }


def protected_inputs(manifest, blobs, exists):
    frozen = manifest["frozen_git_blobs"]
    required = set(manifest["required_paths"]) | set(frozen)
    issues = []
    for path in sorted(required):
        if path not in blobs or not exists(path):
            issues.append({"path": path, "error": "missing tracked input"})
        elif path in frozen and blobs[path] != frozen[path]:
            issues.append({"path": path, "error": "frozen Git blob changed",
                           "expected": frozen[path], "actual": blobs[path]})
    return {"status": "FAIL" if issues else "PASS", "required": len(required),
            "frozen": len(frozen), "issues": issues}


def self_test():
    fixture = {
        "tools/tests/ships/Proof.java": "class Proof {}",
        "tools/tests/ships/Other.java": "class Other {}",
        "tools/deploy/install.py": "input = 'docs/fixture.json'\noutput = 'docs/missing.json'",
        "docs/fixture.json": "{}",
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
    assert result["documentation_literal_references"] == {"docs/fixture.json": ["tools/deploy/install.py"]}
    assert result["documentation_missing_candidates"] == {"docs/missing.json": ["tools/deploy/install.py"]}
    assert result["summary"]["documentation_literal_present"] == 1
    assert result["summary"]["documentation_literal_missing_candidates"] == 1
    assert result["documentation_missing_usage"]["docs/missing.json"]["category"] == "unclassified-literal"
    evidence_self_test()
    protected = {"frozen_git_blobs": {"docs/fixture.json": "original"},
                 "required_paths": ["tools/deploy/install.py"]}
    assert protected_inputs(protected, {"docs/fixture.json": "original",
                            "tools/deploy/install.py": "current"}, lambda p: True)["status"] == "PASS"
    failure = protected_inputs(protected, {"docs/fixture.json": "changed"}, lambda p: True)
    assert failure["status"] == "FAIL" and len(failure["issues"]) == 2
    assert protected_inputs(protected, {"docs/fixture.json": "original",
                            "tools/deploy/install.py": "current"}, lambda p: p != "docs/fixture.json")["status"] == "FAIL"
    print("Repository tool inventory self-test PASS")


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--self-test", action="store_true")
    parser.add_argument("--output", default="build/reports/refactoring/repository-tools.json")
    args = parser.parse_args()
    if args.self_test:
        self_test()
        return
    blobs = {}
    for entry in subprocess.check_output(
            ["git", "-C", str(ROOT), "ls-files", "--stage", "-z"]).split(b"\0"):
        if not entry:
            continue
        meta, raw_path = entry.split(b"\t", 1)
        mode, digest, stage = meta.decode("ascii").split()
        if stage != "0":
            raise ValueError("unmerged path: " + raw_path.decode("utf-8"))
        blobs[raw_path.decode("utf-8")] = digest
    report = inventory(list(blobs), lambda p: (ROOT / p).read_text(encoding="utf-8-sig"))
    manifest = json.loads((ROOT / PROTECTED).read_text(encoding="utf-8"))
    report["protected_inputs"] = protected_inputs(manifest, blobs, lambda p: (ROOT / p).is_file())
    report["head"] = subprocess.check_output(
        ["git", "-C", str(ROOT), "rev-parse", "HEAD"], text=True).strip()
    out = ROOT / args.output
    out.parent.mkdir(parents=True, exist_ok=True)
    out.write_text(json.dumps(report, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")
    print(json.dumps(report["summary"], ensure_ascii=False, sort_keys=True))
    print("REPORT:", out.relative_to(ROOT))
    print("PROTECTED_INPUTS:", json.dumps(report["protected_inputs"], ensure_ascii=False))
    if report["protected_inputs"]["status"] != "PASS":
        raise SystemExit("Protected regression inputs failed validation")


if __name__ == "__main__":
    main()
