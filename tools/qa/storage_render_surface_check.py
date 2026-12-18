"""Reject coincident rendered faces in storage/furniture and related interactive block models.

Checks local axis-aligned elements, including parts sharing an element rotation. Face
contact on a line or an opposite-facing joint is legal. This is a geometry gate, not
a GPU screenshot or a general test of arbitrary independently rotated meshes.
"""
import argparse
from collections import Counter, defaultdict
import itertools
import json
from pathlib import Path
import re

ROOT = Path(__file__).resolve().parents[2]
MODELS = ROOT / 'src/main/resources/assets/slavicmyths/models/block'
FAMILY = re.compile(r'chest|coffin|crate|sack|bedside_cabinet|wardrobe|barrel|basket|shelf|drying|rack|pot|cauldron|seal|hatch')
TIERS = ('iron_bound', 'perunite', 'alatyr', 'peklo', 'celestial')
FACES = (('west', 'east'), ('down', 'up'), ('north', 'south'))
EPS = 1e-6


def pairs(elements):
    groups = defaultdict(list)
    for index, element in enumerate(elements):
        rotation = json.dumps(element.get('rotation'), sort_keys=True)
        for axis, directions in enumerate(FACES):
            for bound, face in zip(('from', 'to'), directions):
                if face in element.get('faces', {}):
                    groups[rotation, axis, face, round(element[bound][axis], 6)].append((index, element))
    for (_, axis, face, _), group in groups.items():
        for (i, a), (j, b) in itertools.combinations(group, 2):
            if all(min(a['to'][k], b['to'][k]) - max(a['from'][k], b['from'][k]) > EPS
                   for k in range(3) if k != axis):
                yield i, j, face


def full_audit(models):
    manifest = json.loads(Path(__file__).with_name('model_surface_overlap_baseline.json').read_text(encoding='utf-8'))
    repaired = set(manifest['repaired_models'])
    known = manifest['known_unverified_equipment_or_vehicle_models']
    overlays = manifest['intentional_overlays']
    seen, errors = set(), []
    count = existing_count = 0
    for folder in ('block', 'item'):
        for path in sorted((models / folder).rglob('*.json')):
            name = path.relative_to(models).as_posix()
            seen.add(name)
            count += 1
            if name in overlays:
                continue
            data = json.loads(path.read_text(encoding='utf-8'))
            elements = data.get('elements', [])
            conflicts = list(pairs(elements))
            if name in repaired:
                errors.extend(f'{name}: regression {i}:{j}:{face}' for i, j, face in conflicts)
            for i, j, face in conflicts:
                a, b = elements[i], elements[j]
                if a['faces'][face] == b['faces'][face] and a.get('shade', True) == b.get('shade', True):
                    continue
                key = f'{i}:{j}:{face}'
                if key not in known.get(name, []):
                    errors.append(f'{name}: new contrasting overlap {key}')
                else:
                    existing_count += 1
    assert repaired <= seen, 'Missing repaired models: ' + str(repaired - seen)
    assert count >= 6500, 'Incomplete model inventory'
    if errors:
        raise SystemExit('Model overlap regressions:\n' + '\n'.join(errors))
    print(f'PASS: {count} JSON block/item models scanned, {len(repaired)} additional repaired models guarded.')
    print(f'OPEN VISUAL QA: {existing_count} pre-existing contrasting face pairs in protected equipment/vehicle assets; not declared fixed.')
    for name in sorted(known):
        print('  REVIEW', name)


def load(directory, name):
    return json.loads((directory / (name + '.json')).read_text(encoding='utf-8'))


def signature(elements):
    return Counter(json.dumps(e, sort_keys=True) for e in elements)


def self_test():
    def element(lo, hi, texture='#a'):
        return {'from': lo, 'to': hi, 'faces': {f: {'texture': texture} for p in FACES for f in p}}
    base = element([0, 0, 0], [4, 4, 4])
    overlay = element([1, 1, 0], [3, 3, 2], '#b')
    assert list(pairs([base, overlay])) == [(0, 1, 'north')]
    assert not list(pairs([base, element([4, 0, 0], [8, 4, 4])]))
    assert not list(pairs([base, element([1, 1, -.125], [3, 3, 2])]))
    rotation = {'origin': [2, 0, 4], 'axis': 'x', 'angle': 45, 'rescale': False}
    assert list(pairs([dict(base, rotation=rotation), dict(overlay, rotation=rotation)]))
    assert not list(pairs([base, dict(overlay, rotation=rotation)]))


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument('--models', type=Path, default=MODELS)
    args = parser.parse_args()
    self_test()
    files = sorted(p for p in args.models.glob('*.json')
                   if FAMILY.search(p.stem) and not re.search('trapdoor|fence_gate', p.stem))
    assert len(files) >= 180, 'Missing model families'
    errors = []
    for path in files:
        model = load(args.models, path.stem)
        for i, j, face in pairs(model.get('elements', [])):
            errors.append(f'{path.name}: elements {i} and {j}, {face}')
    for tier in TIERS:
        name = tier + '_chest'
        whole, body, lid = [load(args.models, name + suffix) for suffix in ('', '_body', '_lid')]
        assert whole['textures'] == body['textures'] == lid['textures'], name
        assert signature(whole['elements']) == signature(body['elements'] + lid['elements']), name
        # Both sets retain exactly the same material mapping through the animation.
        assert all('tintindex' not in face for part in (body, lid)
                   for element in part['elements'] for face in element['faces'].values()), name
        # The lid never extends behind the outer hinge in its local rest geometry.
        assert max(e['to'][2] for e in lid['elements']) <= 15.5, name
    if errors:
        raise SystemExit('Overlapping rendered surfaces:\n' + '\n'.join(errors))
    print(f'PASS: {len(files)} storage/furniture/interactive block models; five chest tiers share materials and have no coincident faces.')
    if (args.models.parent / 'item').is_dir():
        full_audit(args.models.parent)


if __name__ == '__main__':
    main()
