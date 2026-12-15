"""Conservative I/O evidence for literal documentation path candidates.

Never executes inspected scripts. Python aliases are flow-insensitive hints;
non-Python operation matches are lexical. No signal proves safe deletion.
"""
import ast
import re
from collections import defaultdict

DOC_TOKEN = re.compile(r"(?<![\w./-])docs/(?:[\w.@+-]+/)*[\w.@+-]+")
READ = {"read_text", "read_bytes", "read", "readlines", "readline"}
WRITE = {"write_text", "write_bytes", "write", "writelines", "mkdir", "touch", "unlink"}
PROBE = {"exists", "is_file", "is_dir", "stat", "glob", "rglob", "iterdir"}
JAVA_SIGNALS = {
    "read": re.compile(r"\b(?:Files\.(?:readString|readAllBytes|readAllLines|newInputStream|newBufferedReader)|Get-Content)\b"),
    "write": re.compile(r"\b(?:Files\.(?:writeString|write|newOutputStream|newBufferedWriter|createDirectories|createFile)|Set-Content|Out-File|New-Item)\b"),
    "probe": re.compile(r"\b(?:Files\.(?:exists|isRegularFile|isDirectory)|Test-Path)\b"),
}


def tokens(value):
    return set(DOC_TOKEN.findall(value.replace("\\", "/"))) if isinstance(value, str) else set()


def expression_paths(node, aliases):
    if isinstance(node, ast.Constant):
        return tokens(node.value)
    if isinstance(node, ast.Name):
        return aliases.get(node.id, set())
    if isinstance(node, ast.BinOp) and isinstance(node.op, (ast.Div, ast.Add)):
        return expression_paths(node.left, aliases) | expression_paths(node.right, aliases)
    if isinstance(node, ast.JoinedStr):
        return set().union(*(expression_paths(v, aliases) for v in node.values))
    if isinstance(node, ast.Call):
        if isinstance(node.func, ast.Name) and node.func.id == "Path":
            return set().union(*(expression_paths(v, aliases) for v in node.args))
        if isinstance(node.func, ast.Attribute) and node.func.attr in {"resolve", "absolute", "joinpath"}:
            return expression_paths(node.func.value, aliases) | set().union(*(expression_paths(v, aliases) for v in node.args))
    return set()


def open_kind(call, mode_index):
    mode = next((kw.value for kw in call.keywords if kw.arg == "mode"), None)
    if mode is None and len(call.args) > mode_index:
        mode = call.args[mode_index]
    if mode is None:
        return ["read"]
    if not isinstance(mode, ast.Constant) or not isinstance(mode.value, str):
        return []
    value = mode.value
    if "+" in value:
        return ["read", "write"]
    if value.startswith(("w", "a", "x")):
        return ["write"]
    return ["read"] if value.startswith("r") else []


def python_signals(content):
    try:
        tree = ast.parse(content)
    except (SyntaxError, ValueError):
        return []
    nodes = list(ast.walk(tree))
    aliases = defaultdict(set)
    assignments = []
    for node in nodes:
        if isinstance(node, ast.Assign):
            assignments.extend((t.id, node.value) for t in node.targets if isinstance(t, ast.Name))
        elif isinstance(node, ast.AnnAssign) and isinstance(node.target, ast.Name) and node.value is not None:
            assignments.append((node.target.id, node.value))
    # Monotone, bounded alias propagation. Reassigned names deliberately retain
    # all candidate targets; evidence through such names is not a proof.
    for _ in range(8):
        changed = False
        for name, value in assignments:
            previous = len(aliases[name])
            aliases[name].update(expression_paths(value, aliases))
            changed |= previous != len(aliases[name])
        if not changed:
            break
    found = []
    for call in (n for n in nodes if isinstance(n, ast.Call)):
        func = call.func
        operations = []
        if isinstance(func, ast.Attribute):
            name = func.attr
            if name in READ | WRITE | PROBE:
                kind = "read" if name in READ else "write" if name in WRITE else "probe"
                operations.append((kind, func.value))
            elif name == "open":
                module = func.value.id if isinstance(func.value, ast.Name) else ""
                if module in {"io", "gzip", "bz2", "lzma", "Image"} and call.args:
                    kinds = ["read"] if module == "Image" else open_kind(call, 1)
                    operations.extend((kind, call.args[0]) for kind in kinds)
                else:
                    operations.extend((kind, func.value) for kind in open_kind(call, 0))
            elif name == "ZipFile" and call.args:
                operations.extend((kind, call.args[0]) for kind in open_kind(call, 1))
            elif name in {"copy", "copy2", "copyfile", "copytree", "move"} and len(call.args) >= 2:
                operations.extend([("read", call.args[0]), ("write", call.args[1])])
        elif isinstance(func, ast.Name):
            if func.id == "open" and call.args:
                operations.extend((kind, call.args[0]) for kind in open_kind(call, 1))
            elif func.id == "read_frozen" and len(call.args) >= 2:
                operations.append(("archive-read", call.args[1]))
        for kind, expression in operations:
            for path in expression_paths(expression, aliases):
                found.append((path, kind, call.lineno))
    return found


def evidence(source, content, candidates):
    lines = content.splitlines()
    result = {key: {"signals": set(), "occurrences": set()} for key in candidates}
    for line_no, line in enumerate(lines, 1):
        for key in tokens(line) & candidates:
            result[key]["occurrences"].add((line_no, "literal"))
            if not source.endswith(".py"):
                signals = [kind for kind, pattern in JAVA_SIGNALS.items() if pattern.search(line)]
                for kind in signals:
                    result[key]["signals"].add("lexical-" + kind)
                    result[key]["occurrences"].add((line_no, "lexical-" + kind))
    if source.endswith(".py"):
        for key, kind, line_no in python_signals(content):
            if key in candidates:
                result[key]["signals"].add(kind)
                result[key]["occurrences"].add((line_no, kind))
    return {key: {"source": source, "signals": sorted(row["signals"]),
                  "occurrences": [{"line": n, "kind": kind, "text": lines[n-1].strip()[:300]}
                                  for n, kind in sorted(row["occurrences"])]}
            for key, row in result.items()}


def category(rows):
    signals = {signal for row in rows for signal in row["signals"]}
    if signals & {"read", "lexical-read"}:
        return "read-evidence"
    if "archive-read" in signals:
        return "archive-read-evidence"
    if signals & {"write", "lexical-write"}:
        return "write-evidence-no-read-signal"
    if signals & {"probe", "lexical-probe"}:
        return "probe-evidence-no-read-signal"
    return "unclassified-literal"


def self_test():
    content = '''from pathlib import Path
R = Path('.')
source = R / 'docs/input.json'
linked = source
value = linked.read_text()
out = R / 'docs/output.json'
out.parent.mkdir()
out.write_text(value)
with open(R / 'docs/both.json', 'r+') as f: pass
read_frozen(R, 'docs/archive.json.gz')
Path('docs/probe.json').exists()
print('docs/unknown.json')
'''
    candidates = tokens(content)
    rows = evidence('tools/test.py', content, candidates)
    expected = {'input.json':'read-evidence', 'output.json':'write-evidence-no-read-signal',
                'both.json':'read-evidence', 'archive.json.gz':'archive-read-evidence',
                'probe.json':'probe-evidence-no-read-signal', 'unknown.json':'unclassified-literal'}
    assert {key.removeprefix('docs/'): category([row]) for key, row in rows.items()} == expected
    assert set(rows['docs/both.json']['signals']) == {'read','write'}
    java = 'Files.readString(Path.of("docs/input.json")); Files.writeString(Path.of("docs/output.json"), x);'
    rows = evidence('tools/Test.java',java,tokens(java))
    # A mixed lexical line is intentionally not an input/output distinction.
    assert all(category([row]) == 'read-evidence' for row in rows.values())
    bad = "broken( 'docs/unknown.json'"
    assert category(list(evidence('tools/bad.py',bad,tokens(bad)).values())) == 'unclassified-literal'
    print('Path reference evidence self-test PASS')


if __name__ == '__main__':
    self_test()
