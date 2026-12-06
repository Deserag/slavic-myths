"""Repair unresolved relative links using their original document location."""
import json
import os
from pathlib import Path
import re

root = Path(__file__).resolve().parents[1]
os.chdir(root)
m = json.loads(Path('maintenance/documentation-relocation.json').read_text(encoding='utf-8'))
mapping = m['mapping']
prefix = {}
for old, new in mapping.items():
    parts = old.split('/')
    if len(parts) > 2:
        suffix = '/'.join(parts[2:])
        prefix['/'.join(parts[:2])+'/'] = new[:-len(suffix)]
prefix.update({'docs/audit/':'history/audit/', 'docs/maintenance/':'maintenance/archive/', 'docs/qa-handoff/':'tests/manual/handoff/'})
def relocate(path):
    if path in mapping: return mapping[path]
    for old, new in prefix.items():
        if path.startswith(old): return new + path[len(old):]
    return path
count = 0
for old, new in mapping.items():
    p = Path(new)
    if p.suffix.lower() != '.md' or not p.exists(): continue
    text = p.read_text(encoding='utf-8-sig')
    def fix(match):
        global count
        url = match[1]
        if re.match(r'[A-Za-z]+:|[/#]', url): return match[0]
        file, sep, anchor = url.partition('#')
        if (p.parent/file).exists(): return match[0]
        resolved = os.path.normpath(os.path.join(os.path.dirname(old), file)).replace('\\','/')
        relocated = relocate(resolved)
        if relocated == resolved and not Path(relocated).exists(): return match[0]
        target = os.path.relpath(relocated, p.parent).replace('\\','/')
        count += 1
        return '](' + target + (sep+anchor if sep else '') + ')'
    result = re.sub(r'\]\(([^\s)]+)\)', fix, text)
    if result != text: p.write_text(result, encoding='utf-8')
print('Relative links repaired:', count)
