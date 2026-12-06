"""Compatibility source view for legacy regex audits after verified equipment extraction."""
from pathlib import Path
from .equipment_architecture_contract import ROOT, canonical_source, load

def read_text(path, *args, **kwargs):
    path = Path(path)
    if path.suffix == '.java':
        absolute = path.resolve()
        base = ROOT / 'src/main/java'
        if absolute.is_relative_to(base):
            if not absolute.exists():
                old = absolute.relative_to(base).as_posix()[:-5].replace('/', '.')
                classes = load('equipment-additional-relocation.json').get('classes', {})
                historical = ROOT / 'docs/refactoring/EQUIPMENT_RELOCATION_MANIFEST.json'
                import json
                classes = {**json.loads(historical.read_text(encoding='utf8'))['classes'], **classes}
                if old in classes:
                    absolute = base / (classes[old].replace('.', '/') + '.java')
            return canonical_source(absolute)
    return path.read_text(*args, **kwargs)
