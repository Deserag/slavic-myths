#!/usr/bin/env python3
"""Read-only, approximate Java architecture inventory; standard library only."""
import argparse
from collections import Counter, defaultdict
import json
from pathlib import Path
import re
import tempfile

PREFIX = "org.slavicmyths"
# Mask comments and literals before scanning. This is not a Java parser:
# Unicode escapes, reflection, generated code and dynamic wiring need separate review.
MASK = re.compile(r'"""[\s\S]*?"""|"(?:\\.|[^"\\])*"|\'(?:\\.|[^\'\\])*\'|//[^\n]*|/\*[\s\S]*?\*/')
PACKAGE = re.compile(r'\bpackage\s+([\w.]+)\s*;')
IMPORT = re.compile(r'\bimport\s+(?:static\s+)?([\w.]+(?:\.\*)?)\s*;')
QUALIFIED = re.compile(r'\borg\.slavicmyths(?:\.[A-Za-z_$][\w$]*)+')
CLIENT_QUALIFIED = re.compile(r'\b(?:net\.minecraft\.client|net\.neoforged\.neoforge\.client)(?:\.[A-Za-z_$][\w$]*)*')
EVENT = re.compile(r'@(?:[\w.]+\.)?(?:SubscribeEvent|EventBusSubscriber)\b|\.addListener\s*\(')
PUBLIC_MUTABLE = re.compile(r'\bpublic\s+(?:(?:static|volatile|transient)\s+)*(?!final\b)[\w.<>\[\],?]+\s+\w+\s*(?:=|;)')

def mask(source):
    return MASK.sub(lambda match: re.sub(r'[^\n]', ' ', match.group()), source)

def module(package):
    suffix = package.removeprefix(PREFIX).lstrip('.')
    return suffix.split('.')[0] if suffix else '(root)'

def cycles(nodes, edges):
    """Tarjan SCC over module edges, excluding self edges."""
    graph = defaultdict(set)
    for a, b in edges:
        graph[a].add(b)
    index, low, stack, active, groups = {}, {}, [], set(), []
    def visit(node):
        index[node] = low[node] = len(index)
        stack.append(node)
        active.add(node)
        for target in sorted(graph[node]):
            if target not in index:
                visit(target)
                low[node] = min(low[node], low[target])
            elif target in active:
                low[node] = min(low[node], index[target])
        if low[node] == index[node]:
            group = []
            while True:
                member = stack.pop()
                active.remove(member)
                group.append(member)
                if member == node:
                    break
            if len(group) > 1:
                groups.append(sorted(group))
    for node in sorted(nodes):
        if node not in index:
            visit(node)
    return sorted(groups, key=lambda group: (-len(group), group))

def analyze(root):
    root = Path(root)
    records, packages, counts = [], set(), Counter()
    for path in sorted(root.rglob('*.java')):
        raw = path.read_text(encoding='utf-8-sig')
        clean = mask(raw)
        match = PACKAGE.search(clean)
        if not match:
            continue
        package = match.group(1)
        if package != PREFIX and not package.startswith(PREFIX + '.'):
            continue
        packages.add(package)
        counts[module(package)] += 1
        records.append((path.relative_to(root).as_posix(), raw, clean, package))
    if not records:
        raise ValueError(f'No {PREFIX} Java sources under {root}')
    edges, examples, wildcard, client, files = Counter(), defaultdict(list), [], [], []
    def resolve(name):
        parts = name.removesuffix('.*').split('.')
        while len(parts) >= 2:
            candidate = '.'.join(parts)
            if candidate in packages:
                return candidate
            parts.pop()
        return None
    for path, raw, clean, package in records:
        own = module(package)
        imports = IMPORT.findall(clean)
        body = IMPORT.sub('', PACKAGE.sub('', clean))
        references = set(imports) | set(QUALIFIED.findall(body)) | set(CLIENT_QUALIFIED.findall(body))
        for name in sorted(references):
            if not name.startswith(PREFIX + '.'):
                continue
            target = resolve(name)
            if target is None:
                continue
            other = module(target)
            if other == own:
                continue
            edge = (own, other)
            if path not in examples[edge]:
                edges[edge] += 1
                examples[edge].append(path)
        # A reference to any client package, including feature-local .client, is a candidate.
        if 'client' not in package.split('.'):
            targets = sorted(name for name in references if 'client' in name.split('.') and
                             (name.startswith(PREFIX + '.') or name.startswith('net.minecraft.') or
                              name.startswith('net.neoforged.neoforge.client')))
            if targets:
                client.append({'file': path, 'references': targets})
        wild = [name for name in imports if name.endswith('.*')]
        if wild:
            wildcard.append({'file': path, 'imports': wild})
        lines = raw.splitlines()
        files.append({'file': path, 'module': own, 'lines': len(lines),
                      'max_line': max(map(len, lines), default=0),
                      'long_lines': sum(len(line) > 120 for line in lines),
                      'event_wiring_candidates': len(EVENT.findall(clean)),
                      'public_mutable_field_candidates': len(PUBLIC_MUTABLE.findall(clean))})
    ranked = lambda key: sorted(files, key=lambda row: (-row[key], row['file']))[:50]
    return {
        'scope': 'Java source, heuristic imports/FQ references; not a compiler or runtime graph',
        'files': len(records), 'packages': len(packages),
        'modules': dict(sorted(counts.items())),
        'edges': [{'from': a, 'to': b, 'files': count, 'examples': examples[a, b][:5]}
                  for (a, b), count in sorted(edges.items())],
        'module_cycles': cycles(counts, edges),
        'common_to_client_candidates': client,
        'wildcard_imports': wildcard,
        'largest_files_by_lines': ranked('lines'),
        'longest_lines': ranked('max_line'),
        'event_wiring_candidates': ranked('event_wiring_candidates'),
        'public_mutable_field_candidates': ranked('public_mutable_field_candidates'),
    }

def self_test():
    with tempfile.TemporaryDirectory() as temp:
        root = Path(temp)
        fixtures = {
            'A.java': 'package org.slavicmyths.a; import org.slavicmyths.b.B; class A { String s = "org.slavicmyths.client.C"; /* org.slavicmyths.client.C */ }',
            'B.java': 'package org.slavicmyths.b; import static org.slavicmyths.a.A.x; class B { org.slavicmyths.client.C c; }',
            'C.java': 'package org.slavicmyths.client; class C {}',
            'D.java': 'package org.slavicmyths.d; import org.slavicmyths.b.*; class D {}',
        }
        for name, source in fixtures.items():
            (root / name).write_text(source, encoding='utf-8')
        report = analyze(root)
        assert report['files'] == 4
        assert report['module_cycles'] == [['a', 'b']]
        assert [(row['from'], row['to']) for row in report['edges']] == [
            ('a', 'b'), ('b', 'a'), ('b', 'client'), ('d', 'b')]
        assert [row['file'] for row in report['common_to_client_candidates']] == ['B.java']
        assert report['wildcard_imports'] == [{'file': 'D.java', 'imports': ['org.slavicmyths.b.*']}]
    print('architecture inventory self-test PASS')

def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--root', type=Path, default=Path('src/main/java'))
    parser.add_argument('--output', type=Path)
    parser.add_argument('--self-test', action='store_true')
    args = parser.parse_args()
    if args.self_test:
        self_test()
        return
    report = analyze(args.root)
    data = json.dumps(report, ensure_ascii=False, indent=2) + '\n'
    if args.output:
        args.output.parent.mkdir(parents=True, exist_ok=True)
        args.output.write_text(data, encoding='utf-8')
        print(f"{report['files']} Java files; {len(report['edges'])} module edges; "
              f"{len(report['module_cycles'])} cyclic groups; report: {args.output}")
    else:
        print(data, end='')

if __name__ == '__main__':
    main()
