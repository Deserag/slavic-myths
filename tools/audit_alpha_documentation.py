"""Check relative file/directory links in current alpha documentation.

Excludes historical reports, external URLs, anchors, HTML and reference-style
links. Does not validate game mechanics.
"""
import argparse
import posixpath
import re
import subprocess
import unittest
from pathlib import Path
from urllib.parse import unquote, urlsplit

ROOT = Path(__file__).resolve().parents[1]
ENTRY_POINTS = (
    "README.md", "docs/README.md", "docs/DOCUMENTATION_MAP.md",
    "docs/PLAYER_GUIDE.md", "docs/PROJECT_STATUS.md", "docs/TALE_BOOK_AUDIT.md",
    "docs/BRANCH_POLICY.md", "docs/release/ALPHA_ACCEPTANCE.md",
    "docs/CONTROLS.md",
)
LINK = re.compile(r"\]\(\s*(?:<([^>\n]+)>|([^\s()]+))(?:\s+[^)\n]*)?\)")
FENCE = re.compile(r"^\s*(\x60{3,}|~{3,})")


def targets(document, text):
    fence = None
    for number, line in enumerate(text.splitlines(), 1):
        marker = FENCE.match(line)
        if marker:
            token = marker.group(1)
            if fence is None:
                fence = token
            elif token[0] == fence[0] and len(token) >= len(fence):
                fence = None
            continue
        if fence:
            continue
        for match in LINK.finditer(line):
            raw = match.group(1) or match.group(2)
            url = urlsplit(raw)
            if url.scheme or url.netloc or not url.path or url.path.startswith("/"):
                continue
            path = posixpath.normpath(posixpath.join(
                posixpath.dirname(document), unquote(url.path)))
            yield number, path


def tracked_paths(root):
    data = subprocess.check_output(["git", "ls-files", "-z"], cwd=root)
    files = set(data.decode("utf-8").split("\0")) - {""}
    directories = set()
    for path in files:
        directory = posixpath.dirname(path)
        while directory:
            directories.add(directory)
            directory = posixpath.dirname(directory)
    return files, directories | {"."}


def audit(root):
    files, directories = tracked_paths(root)
    documents = sorted(set(ENTRY_POINTS) | {
        path for path in files
        if path.startswith("docs/player/") and path.endswith(".md")
    })
    missing = []
    count = 0
    for document in documents:
        if document not in files or not (root / document).is_file():
            missing.append(f"{document}: required document missing")
            continue
        for line, target in targets(document, (root / document).read_text(encoding="utf-8")):
            count += 1
            if target not in files and target not in directories:
                missing.append(f"{document}:{line}: missing {target}")
    print(f"Documents: {len(documents)}; relative links: {count}; missing: {len(missing)}")
    for problem in missing:
        print(problem)
    return bool(missing)


class LinkTests(unittest.TestCase):
    def test_relative_and_fragments(self):
        text = "[a](../README.md#title) [b](./sub/) [c](#heading)"
        self.assertEqual(list(targets("docs/page.md", text)),
                         [(1, "README.md"), (1, "docs/sub")])

    def test_external_and_fenced(self):
        text = "[x](https://example.org)\n~~~md\n[x](missing)\n~~~\n[x](ok.md)"
        self.assertEqual(list(targets("docs/page.md", text)), [(5, "docs/ok.md")])

    def test_encoded_paths_and_outside(self):
        text = "[a](<a b.md>) [b](a%20b.md) [c](../../outside)"
        self.assertEqual(list(targets("docs/page.md", text)),
                         [(1, "docs/a b.md"), (1, "docs/a b.md"), (1, "../outside")])


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--self-test", action="store_true")
    args = parser.parse_args()
    if args.self_test:
        suite = unittest.defaultTestLoader.loadTestsFromTestCase(LinkTests)
        return not unittest.TextTestRunner(verbosity=2).run(suite).wasSuccessful()
    return audit(ROOT)


if __name__ == "__main__":
    raise SystemExit(main())
