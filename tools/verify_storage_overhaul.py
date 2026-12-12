"""Validate authored chest resources independently of the Gradle cache."""
from pathlib import Path
import json
from PIL import Image

ROOT = Path(__file__).resolve().parents[1]
RES = ROOT / 'src/main/resources'
ASSETS = RES / 'assets/slavicmyths'
DATA = RES / 'data/slavicmyths'
TIERS = ('iron_bound_chest', 'perunite_chest', 'alatyr_chest', 'peklo_chest', 'celestial_chest')


def load(path):
    return json.loads(path.read_text(encoding='utf-8'))


def main():
    catalog = {row.split('\t')[0]: row.split('\t')[1:] for row in
               (ASSETS / 'creative_catalog.tsv').read_text(encoding='utf-8').splitlines()
               if row and not row.startswith('#')}
    for index, chest in enumerate(TIERS):
        state = load(ASSETS / f'blockstates/{chest}.json')
        assert set(state['variants']) == {'facing=' + side for side in ('north', 'east', 'south', 'west')}
        for variant in state['variants'].values():
            assert variant['model'] == 'slavicmyths:block/' + chest
        model = load(ASSETS / f'models/block/{chest}.json')
        assert len(model['elements']) >= 11
        body = load(ASSETS / f'models/block/{chest}_body.json')
        lid = load(ASSETS / f'models/block/{chest}_lid.json')
        assert body['elements'] and lid['elements']
        assert len(body['elements']) + len(lid['elements']) == len(model['elements'])
        for reference in model['textures'].values():
            assert reference.startswith('slavicmyths:')
            with Image.open(ASSETS / ('textures/' + reference.split(':')[1] + '.png')) as image:
                image.verify()
        assert load(ASSETS / f'models/item/{chest}.json')['parent'] == 'slavicmyths:block/' + chest
        loot = load(DATA / f'loot_table/blocks/{chest}.json')
        assert loot['pools'][0]['entries'][0]['name'] == 'slavicmyths:' + chest
        direct = load(DATA / f'recipe/{chest}.json')
        upgrade = load(DATA / f'recipe/{chest}_upgrade.json')
        assert len(direct['ingredients']) == 9 and len(upgrade['ingredients']) == 8
        assert direct['ingredients'][1:] == upgrade['ingredients']
        assert direct['result'] == {'id': 'slavicmyths:' + chest, 'count': 1}
        assert upgrade['result'] == {'id': 'slavicmyths:' + chest + '_upgrade', 'count': 1}
        if index == 0:
            assert direct['ingredients'][0] == [{'item': 'minecraft:chest'}, {'item': 'slavicmyths:household_chest'}]
            assert direct['ingredients'].count({'tag': 'minecraft:logs'}) == 2
            assert direct['ingredients'].count({'item': 'minecraft:iron_ingot'}) == 6
        else:
            assert direct['ingredients'][0] == {'item': 'slavicmyths:' + TIERS[index - 1]}
        for ingredient in upgrade['ingredients']:
            identifier = ingredient.get('item', '')
            if identifier.startswith('slavicmyths:'):
                assert (ASSETS / f'models/item/{identifier.split(":")[1]}.json').is_file(), ('unknown material', identifier)
        for item in (chest, chest + '_upgrade'):
            assert catalog[item][0] == 'furniture'
            assert (ASSETS / f'models/item/{item}.json').is_file()
        for language in ('ru_ru', 'en_us'):
            text = load(ASSETS / f'lang/{language}.json')
            assert text['block.slavicmyths.' + chest]
            assert text['item.slavicmyths.' + chest + '_upgrade']
        assert 'slavicmyths:' + chest in load(RES / 'data/minecraft/tags/block/mineable/pickaxe.json')['values']
    print('Storage source resources PASS: 5 tiers, 10 recipes, models, textures, materials, loot, languages and catalog')


if __name__ == '__main__':
    main()
