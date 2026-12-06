"""Resolve historical report-tool filenames through the relocation manifest."""
import json
from pathlib import Path

def documentation_path(root, name):
    root = Path(root)
    manifest = json.loads((root / 'maintenance/documentation-relocation.json').read_text(encoding='utf-8'))
    old = 'docs/' + str(name).replace('\\', '/')
    if old not in manifest['mapping']:
        raise ValueError(f'Unregistered documentation destination: {name}')
    return root / manifest['mapping'][old]
