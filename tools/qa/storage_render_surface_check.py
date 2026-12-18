"""Reject coincident rendered faces in storage/furniture and related interactive block models.

Checks local axis-aligned elements, including parts sharing an element rotation. Face
contact on a line or an opposite-facing joint is legal. This is a geometry gate, not
a GPU screenshot or a general test of arbitrary independently rotated meshes.
"""
import argparse
from collections import Counter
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
    for (i, a), (j, b) in itertools.combinations(enumerate(elements), 2):
        # A shared pivot/rotation preserves coplanarity in world space.
        if a.get('rotation') != b.get('rotation'):
            continue
        for axis, directions in enumerate(FACES):
            for bound, face in zip(('from', 'to'), directions):
                if face not in a.get('faces', {}) or face not in b.get('faces', {}):
                    continue
                if abs(a[bound][axis] - b[bound][axis]) > EPS:
                    continue
                if all(min(a['to'][k], b['to'][k]) - max(a['from'][k], b['from'][k]) > EPS
                       for k in range(3) if k != axis):
                    yield i, j, face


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


if __name__ == '__main__':
    main()
