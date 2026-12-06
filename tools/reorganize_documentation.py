"""One-shot, content-preserving relocation of the former documentation tree."""
import hashlib
import json
import os
from pathlib import Path
import re
import subprocess

ROOT = Path(__file__).resolve().parents[1]
os.chdir(ROOT)
tracked = subprocess.check_output(['git', 'ls-files', '-z']).decode().split('\0')
old_files = [p for p in tracked if p.startswith('docs/')]
groups = {
    'requirements': 'specifications/requirements', 'balance': 'specifications/balance',
    'specs': 'specifications/versions', 'design': 'design/systems',
    'concepts': 'design/concepts', 'design-review': 'art/review/design',
    'art': 'art/documentation', 'media': 'art/media', 'audio-review': 'art/audio/review',
    'qa': 'tests/manual/audits', 'quality': 'tests/manual/quality',
    'verification': 'tests/verification', 'evidence': 'tests/evidence',
    'technical-audit': 'history/technical-audit', 'implementation': 'history/implementation',
    'integration': 'history/integration', 'release': 'history/releases',
    'plans': 'history/plans', 'tasks': 'history/tasks', 'port': 'maintenance/porting',
}
def destination(p):
    parts = p.split('/')
    name = parts[1]
    if len(parts) > 2:
        base = groups.get(name)
        if base is None:
            base = 'specifications/versions/' + name if name.startswith('spec-') else 'design/' + name
        return base + '/' + '/'.join(parts[2:])
    upper = name.upper()
    if upper.startswith(('SHIP', 'FROZEN-SHIP')): base = 'design/ships'
    elif upper.startswith(('MANUAL_', 'TESTING')): base = 'tests/manual/guides'
    elif 'AUDIT' in upper or upper.startswith(('IMPLEMENTATION_MAP', 'CHANGELOG', 'NEXT_', 'PROJECT_STATUS')): base = 'history/reports'
    elif any(x in upper for x in ('WORKFLOW', 'PLAYBOOK', 'POLICY', 'CONTRACT', 'GITHUB', 'MAINTENANCE', 'MIGRATION', 'VERSIONING', 'SECOND_PC')): base = 'maintenance'
    elif upper.startswith(('PIXEL_', 'AUDIO_', 'SOUND_')): base = 'art/guides'
    elif upper.startswith(('COMMAND', 'CONTROLS', 'GENERATION_COMMAND', 'SANCTUARY_COMMAND', 'RECOMMENDED', 'README_LEGACY')): base = 'guides'
    else: base = 'specifications/systems'
    return base + '/' + name

mapping = {p: destination(p) for p in old_files}
for p in Path('docs').rglob('*'):
    if p.is_file(): mapping.setdefault(p.as_posix(), destination(p.as_posix()))
assert len(set(mapping.values())) == len(mapping)
prefixes = {'docs/' + k + '/': v + '/' for k, v in groups.items()}
for p in mapping:
    if len(p.split('/')) > 2:
        k = p.split('/')[1]
        prefixes.setdefault('docs/' + k + '/', destination('docs/' + k + '/SENTINEL').removesuffix('SENTINEL'))
replacements = sorted({**prefixes, **mapping}.items(), key=lambda x: -len(x[0]))
hashes = {}
for old, new in mapping.items():
    source = Path(old)
    if not source.exists(): continue  # preserve pre-existing staged deletions
    target = Path(new)
    assert not target.exists(), new
    hashes[old] = hashlib.sha256(source.read_bytes()).hexdigest()
    target.parent.mkdir(parents=True, exist_ok=True)
    source.rename(target)

def remap(text):
    for old, new in replacements:
        text = text.replace(old, new).replace(old.replace('/', '\\'), new.replace('/', '\\'))
    # directory literals such as ROOT / "docs" / "specs" are handled separately.
    return text

changed = []
for old in set(tracked + list(mapping)):
    path = Path(mapping.get(old, old))
    if not path.is_file(): continue
    raw = path.read_bytes()
    if b'\0' in raw: continue
    try: text = raw.decode('utf-8')
    except UnicodeDecodeError: continue
    if path.suffix.lower() in ('.md', '.markdown'):
        def link(match):
            url = match.group(1)
            if re.match(r'[a-zA-Z]+:|#|/', url): return match.group(0)
            clean, sep, anchor = url.partition('#')
            resolved = os.path.normpath(os.path.join(os.path.dirname(old), clean)).replace('\\', '/')
            if resolved in mapping or Path(resolved).exists():
                target = mapping.get(resolved, resolved)
                return '](' + os.path.relpath(target, path.parent).replace('\\', '/') + (sep + anchor if sep else '') + ')'
            return match.group(0)
        text = re.sub(r'\]\(([^\s)]+)\)', link, text)
    updated = remap(text)
    if updated != raw.decode('utf-8'):
        path.write_bytes(updated.encode('utf-8'))
        changed.append(path.as_posix())
for directory in sorted(Path('docs').rglob('*'), key=lambda p: len(p.parts), reverse=True):
    if directory.is_dir() and not any(directory.iterdir()): directory.rmdir()
if not any(Path('docs').iterdir()): Path('docs').rmdir()
Path('maintenance').mkdir(exist_ok=True)
Path('maintenance/documentation-relocation.json').write_text(json.dumps({'mapping': mapping, 'original_sha256': hashes, 'updated_files': sorted(changed)}, ensure_ascii=False, indent=2) + '\n', encoding='utf-8')
print(f'Moved {len(hashes)} files; updated {len(changed)} text files')
