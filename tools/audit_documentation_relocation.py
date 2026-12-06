"""Validate relocation, local Markdown targets, syntax and packaged authoring bytes."""
import ast
import hashlib
import json
import os
from pathlib import Path
import re
import subprocess
from urllib.parse import unquote

root = Path(__file__).resolve().parents[1]
os.chdir(root)
m = json.loads(Path('maintenance/documentation-relocation.json').read_text(encoding='utf-8'))
mapping = m['mapping']
packaged = [p for p in mapping if p.endswith(('posadnik_terem_A_proposal.json', 'posadnik_terem_Aplus_delta.json'))]
for old in packaged:
    raw = subprocess.check_output(['git', 'show', 'HEAD:' + old])
    if hashlib.sha256(raw).hexdigest() != m['original_sha256'][old]:
        raw = raw.replace(b'\r\n', b'\n').replace(b'\n', b'\r\n')
    assert hashlib.sha256(raw).hexdigest() == m['original_sha256'][old]
    Path(mapping[old]).write_bytes(raw)
for name in ('granary_2_2_8.json', 'menovye_ryady_2_2_6.json', 'zeleynaya_2_2_7.json'):
    p = 'src/main/resources/data/slavicmyths/posad/' + name
    # Provenance embedded in existing production assets is historical, not an input path.
    Path(p).write_bytes(subprocess.check_output(['git', 'show', 'HEAD:' + p]))

p = Path('tools/farming_finish_docs.py')
s = p.read_text(encoding='utf-8').replace("[f'docs/{n}' for n in sections]", "[str(documentation_path(root, n).relative_to(root)) for n in sections]")
p.write_text(s, encoding='utf-8')
for name in ('tools/maintenance_125.py', 'tools/port_inventory_1211.py'):
    p = Path(name)
    s = p.read_text(encoding='utf-8').replace("'docs',", "'specifications','design','guides','maintenance','history','tests',")
    p.write_text(s, encoding='utf-8')

missing = []
anchors = []
checked = 0
for old, new in mapping.items():
    p = Path(new)
    if old in m['original_sha256']: assert p.is_file(), new
    if not p.is_file() or p.suffix.lower() != '.md': continue
    text = p.read_text(encoding='utf-8-sig')
    for match in re.finditer(r'\]\(([^\s)]+)\)', text):
        url = unquote(match[1])
        if re.match(r'[A-Za-z]+:|/', url): continue
        file, _, anchor = url.partition('#')
        target = p.parent / file if file else p
        checked += 1
        if not target.exists(): missing.append({'file': new, 'target': url}); continue
        if anchor and target.suffix.lower() == '.md':
            headings = re.findall(r'^#{1,6}\s+(.+)$', target.read_text(encoding='utf-8-sig'), re.M)
            slugs = [re.sub(r'[^\w\- ]', '', h.lower()).replace(' ', '-') for h in headings]
            if anchor not in slugs and ('id="'+anchor+'"') not in target.read_text(encoding='utf-8-sig'):
                anchors.append({'file': new, 'target': url})
syntax = []
for p in Path('tools').rglob('*.py'):
    if '__pycache__' in p.parts: continue
    try: ast.parse(p.read_text(encoding='utf-8-sig'))
    except (SyntaxError, UnicodeDecodeError) as e: syntax.append({'file': str(p), 'error': str(e)})
report = {'files_preserved': len(m['original_sha256']), 'root_docs_absent': not Path('docs').exists(), 'packaged_sources_identical': True, 'markdown_targets_checked': checked, 'unresolved_targets': missing, 'unresolved_anchors': anchors, 'python_syntax_findings': syntax}
Path('maintenance/documentation-relocation-checks.json').write_text(json.dumps(report, ensure_ascii=False, indent=2)+'\n', encoding='utf-8')
print(json.dumps({k:len(v) if isinstance(v,list) else v for k,v in report.items()}, ensure_ascii=False))
