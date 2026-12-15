"""Read-only inventory of art dependencies and runtime datapack layout.

Run from any directory. Candidates are evidence for review, not permission to
delete: dynamically assembled paths and binary project files may escape scanning.
"""
import argparse
import collections
import json
from pathlib import Path
import re
import subprocess
import tempfile

ART_TOKEN = re.compile(r"""(?i)(?<![\w-])art(?=[/\\'"\x60]|\b)""")
TEXT_SUFFIXES = {".java", ".py", ".gradle", ".kts", ".json", ".mcmeta", ".yaml",
                 ".yml", ".md", ".txt", ".toml", ".xml", ".properties", ".ps1",
                 ".bat", ".sh", ".html", ".svg", ".js", ".ts", ".csv", ".cfg"}
DATA_PREFIX = "src/main/resources/data/"


def git(root, *args):
    return subprocess.check_output(["git", "-C", str(root), *args])


def tracked(root):
    entries = {}
    for entry in git(root, "ls-files", "--stage", "-z").split(b"\0"):
        if not entry:
            continue
        meta, raw_path = entry.split(b"\t", 1)
        mode, digest, stage = meta.decode("ascii").split()
        if stage != "0":
            raise ValueError("unmerged path: " + raw_path.decode("utf-8"))
        if mode not in {"100644", "100755"}:
            continue
        entries[raw_path.decode("utf-8")] = digest
    return entries


def duplicate_keys(pairs):
    seen = set()
    for key, _ in pairs:
        if key in seen:
            raise ValueError("duplicate key: " + key)
        seen.add(key)
    return dict(pairs)


def inventory(root):
    entries = tracked(root)
    art = collections.defaultdict(lambda: {"files": 0, "bytes": 0})
    blobs = collections.defaultdict(list)
    refs = []
    skipped = []
    data = collections.Counter()
    json_issues = []
    runtime_json_files = 0
    for path, digest in sorted(entries.items()):
        blobs[digest].append(path)
        file = root / path
        if not file.is_file():
            raise ValueError("tracked file missing: " + path)
        if path.startswith("art/"):
            folder = path.split("/")[1] if path.count("/") > 1 else "(root)"
            art[folder]["files"] += 1
            art[folder]["bytes"] += file.stat().st_size
            continue
        if path.startswith(DATA_PREFIX):
            rest = path[len(DATA_PREFIX):].split("/")
            key = "/".join(rest[:2])
            data[key] += 1
            if file.suffix == ".json":
                runtime_json_files += 1
                try:
                    json.loads(file.read_text(encoding="utf-8"),
                               object_pairs_hook=duplicate_keys)
                except (ValueError, UnicodeError) as error:
                    json_issues.append({"path": path, "error": str(error)})
        if file.suffix.lower() not in TEXT_SUFFIXES and file.name not in {
                "Makefile", "Dockerfile", "gradlew", ".gitignore", ".gitattributes"}:
            continue
        # The scanner itself mentions art deliberately.
        if path == "tools/refactoring/repository_data_inventory.py":
            continue
        try:
            content = file.read_text(encoding="utf-8-sig")
        except UnicodeError:
            skipped.append(path)
            continue
        for line_no, line in enumerate(content.splitlines(), 1):
            if ART_TOKEN.search(line):
                refs.append({"path": path, "line": line_no, "text": line.strip()[:500],
                             "scope": "docs" if path.startswith("docs/") else
                             "runtime" if path.startswith("src/main/") else "repository"})
    duplicates = [paths for paths in blobs.values()
                  if len(paths) > 1 and any(p.startswith("art/") for p in paths)]
    return {"art_groups": dict(sorted(art.items())), "art_reference_candidates": refs,
            "art_exact_blob_duplicates": duplicates, "skipped_non_utf8_text": skipped,
            "runtime_data_groups": dict(sorted(data.items())),
            "runtime_json_files": runtime_json_files, "runtime_json_issues": json_issues,
            "limitations": "Literal and token scan only; no dynamic dependency proof. "
                           "Duplicates are tracked blob equality, not semantic equivalence."}


def self_test():
    with tempfile.TemporaryDirectory() as folder:
        root = Path(folder)
        git(root, "init", "-q")
        fixture = {
            "art/audio/demo.ogg": b"same blob",
            "art/review/copy.ogg": b"same blob",
            "tools/build.py": b"source = root / 'art' / 'audio'\n",
            "docs/example.md": b"![example](../art/review/copy.ogg)\n",
            "src/main/resources/data/slavicmyths/recipe/example.json": b'{"a":1,"a":2}',
            "src/main/resources/data/c/tags/item/example.json": b'{"values":[]}',
        }
        for path, content in fixture.items():
            dest = root / path
            dest.parent.mkdir(parents=True, exist_ok=True)
            dest.write_bytes(content)
        git(root, "add", ".")
        report = inventory(root)
        assert report["art_groups"]["audio"]["files"] == 1
        assert report["art_groups"]["audio"]["bytes"] == len(b"same blob")
        assert len(report["art_exact_blob_duplicates"]) == 1
        assert {r["scope"] for r in report["art_reference_candidates"]} == {"docs", "repository"}
        assert report["runtime_data_groups"] == {"c/tags": 1, "slavicmyths/recipe": 1}
        assert report["runtime_json_files"] == 2
        assert len(report["runtime_json_issues"]) == 1
        assert "duplicate key" in report["runtime_json_issues"][0]["error"]
    print("Repository data inventory self-test PASS")


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--self-test", action="store_true")
    args = parser.parse_args()
    if args.self_test:
        self_test()
        return
    root = Path(__file__).resolve().parents[2]
    report = inventory(root)
    report["head"] = git(root, "rev-parse", "HEAD").decode("ascii").strip()
    out = root / "build/reports/refactoring/repository-data.json"
    out.parent.mkdir(parents=True, exist_ok=True)
    out.write_text(json.dumps(report, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")
    print(f"Inventory: {sum(g['files'] for g in report['art_groups'].values())} art files; "
          f"{len(report['art_reference_candidates'])} candidate references; "
          f"{len(report['art_exact_blob_duplicates'])} duplicate groups; "
          f"{sum(report['runtime_data_groups'].values())} datapack files; "
          f"{len(report['runtime_json_issues'])} JSON issues (review only).")


if __name__ == "__main__":
    main()
