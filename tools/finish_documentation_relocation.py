"""Complete dynamic path migration and audit relocated material."""
import ast
import hashlib
import json
import re
from pathlib import Path

root = Path(__file__).resolve().parents[1]
manifest = json.loads((root / 'maintenance/documentation-relocation.json').read_text(encoding='utf-8'))
mapping = manifest['mapping']
prefixes = {}
for old, new in mapping.items():
    if len(old.split('/')) > 2:
        prefix = '/'.join(old.split('/')[:2])
        # Determine the destination of the subtree from the common suffix.
        suffix = '/'.join(old.split('/')[2:])
        prefixes[prefix] = new[:-len(suffix)].rstrip('/')
prefixes.update({'docs/audit': 'history/audit', 'docs/maintenance': 'maintenance/archive', 'docs/qa-handoff': 'tests/manual/handoff', 'docs/tools': 'tools'})
import subprocess
files = subprocess.check_output(['git', 'ls-files', '-z'], cwd=root).decode().split('\0')
for old in files:
    path = root / mapping.get(old, old)
    if not path.is_file(): continue
    raw = path.read_bytes()
    if b'docs' not in raw or b'\0' in raw: continue
    try: text = raw.decode('utf-8')
    except UnicodeDecodeError: continue
    updated = text
    for source, target in sorted(prefixes.items(), key=lambda x: -len(x[0])):
        updated = re.sub(re.escape(source) + r'(?=[/\s\x27\"`),;]|$)', lambda m: target, updated)
    if updated != text: path.write_bytes(updated.encode('utf-8'))
for path in (root / 'tools').glob('*.py'):
    if path.name in ('reorganize_documentation.py', 'finish_documentation_relocation.py', 'documentation_path.py'): continue
    text = path.read_text(encoding='utf-8-sig')
    updated = re.sub(r"\b([A-Za-z_]+)\s*/\s*['\"]docs['\"]\s*/\s*(name|file)\b", r'documentation_path(\1, \2)', text)
    updated = updated.replace("Path('docs')/name", "documentation_path(Path('.'), name)")
    if updated != text:
        tree = ast.parse(updated)
        line = 0
        for node in tree.body:
            if isinstance(node, ast.Expr) and isinstance(node.value, ast.Constant) and isinstance(node.value.value, str): line = node.end_lineno
            elif isinstance(node, ast.ImportFrom) and node.module == '__future__': line = node.end_lineno
            else: break
        lines = updated.splitlines(keepends=True)
        lines.insert(line, 'from documentation_path import documentation_path\n')
        updated = ''.join(lines)
        ast.parse(updated)
        path.write_text(updated, encoding='utf-8')

missing = [new for old, new in mapping.items() if old in manifest['original_sha256'] and not (root/new).is_file()]
assert not missing, missing
binary_mismatch = []
for old, expected in manifest['original_sha256'].items():
    path = root / mapping[old]
    data = path.read_bytes()
    try: data.decode('utf-8')
    except UnicodeDecodeError:
        if hashlib.sha256(data).hexdigest() != expected: binary_mismatch.append(str(path))
assert not binary_mismatch, binary_mismatch
print('Relocated files present:', len(manifest['original_sha256']))
print('Binary content preserved; root docs absent:', not (root/'docs').exists())
