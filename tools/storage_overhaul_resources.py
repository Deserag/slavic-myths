"""Author original storage assets and recipes; does not launch Minecraft."""
from pathlib import Path
import json
import re
from PIL import Image, ImageDraw
import numpy as np

ROOT = Path(__file__).resolve().parents[1]
RES = ROOT / 'src/main/resources'
ASSETS = RES / 'assets/slavicmyths'
DATA = RES / 'data/slavicmyths'
TIERS = [
    ('iron_bound_chest', 'Железный окованный сундук', 'Iron-bound Chest', 54, (102, 79, 51), (174, 184, 190)),
    ('perunite_chest', 'Перунитовый сундук', 'Perunite Chest', 81, (58, 68, 87), (94, 172, 212)),
    ('alatyr_chest', 'Алатырский сундук', 'Alatyr Chest', 108, (101, 83, 67), (226, 202, 136)),
    ('peklo_chest', 'Пекельный сундук', 'Peklo Chest', 135, (55, 37, 39), (218, 91, 39)),
    ('celestial_chest', 'Сундук небесных тайн', 'Chest of Celestial Secrets', 162, (45, 37, 72), (162, 202, 211)),
]


def write(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, ensure_ascii=False, indent=2) + '\n', encoding='utf-8')


def cuboid(start, end, texture):
    return {'from': start, 'to': end, 'faces': {face: {'texture': '#' + texture}
            for face in ('north', 'south', 'east', 'west', 'up', 'down')}}


def recipe(ingredients, result):
    return {'type': 'minecraft:crafting_shapeless', 'category': 'misc', 'ingredients': ingredients,
            'result': {'id': 'slavicmyths:' + result, 'count': 1}}


def item(name):
    return {'item': name if ':' in name else 'slavicmyths:' + name}


def generate():
    catalog = ASSETS / 'creative_catalog.tsv'
    original = catalog.read_text(encoding='utf-8').splitlines()
    ids = {line.split('\t')[0] for line in original if line and not line.startswith('#')}
    labels = {'ru_ru': {}, 'en_us': {}}
    preview = Image.new('RGB', (1000, 245), '#201e23')
    canvas = ImageDraw.Draw(preview)
    depth_buffer = np.full((245, 1000), -np.inf)
    for index, (name, ru, en, capacity, wood, metal) in enumerate(TIERS):
        for suffix, color in [('wood', wood), ('metal', metal)]:
            image = Image.new('RGB', (32, 32), color)
            draw = ImageDraw.Draw(image)
            for y in range(32):
                for x in range(32):
                    delta = ((x * 19 + y * 11) % 9) - 4
                    if suffix == 'wood' and x % 8 == 0: delta -= 25
                    draw.point((x, y), fill=tuple(max(0, min(255, c + delta)) for c in color))
            target = ASSETS / f'textures/block/{name}_{suffix}.png'
            target.parent.mkdir(parents=True, exist_ok=True)
            image.save(target)
        # Give wood, bands and rim independent depths; coplanar faces flicker during lid rotation.
        elements = [cuboid([1, 1.125, 1], [15, 10.875, 15], 'wood'), cuboid([1, 11.125, 1], [15, 14, 15], 'wood')]
        for x in (2, 12):
            elements.extend([cuboid([x, 0, 0.75], [x + 2, 10.9375, 15.25], 'metal'),
                             cuboid([x, 11.0625, 0.5], [x + 2, 14.5, 15.5], 'metal')])
        elements.extend([cuboid([0.75, 1, 0.5], [15.25, 2, 15.5], 'metal'),
                         cuboid([0.75, 10, 0.5], [15.25, 11, 15.5], 'metal'),
                         cuboid([6, 8, 0], [10, 12, 1], 'metal'),
                         cuboid([7, 9, -0.5], [9, 10, 0.5], 'wood')])
        for mark in range(index + 1):
            elements.append(cuboid([4 + mark * 1.5, 4, 0.5], [5 + mark * 1.5, 7, 1], 'metal'))
        if index >= 2:
            elements.extend([cuboid([0, 2, 2], [1, 10, 4], 'metal'),
                             cuboid([15, 2, 2], [16, 10, 4], 'metal')])
        model = {'parent': 'minecraft:block/block', 'textures': {'particle': f'slavicmyths:block/{name}_wood',
                 'wood': f'slavicmyths:block/{name}_wood', 'metal': f'slavicmyths:block/{name}_metal'}, 'elements': elements}
        write(ASSETS / f'models/block/{name}.json', model)
        lid = [element for element in elements if element['from'][1] >= 11 or
               (element['from'][0] >= 6 and element['to'][0] <= 10 and element['from'][2] <= 0)]
        for part, selected in [('body', [element for element in elements if element not in lid]), ('lid', lid)]:
            write(ASSETS / f'models/block/{name}_{part}.json', dict(model, elements=selected))
        write(ASSETS / f'models/item/{name}.json', {'parent': f'slavicmyths:block/{name}'})
        write(ASSETS / f'blockstates/{name}.json', {'variants': {f'facing={face}': {'model': f'slavicmyths:block/{name}', 'y': angle}
              for face, angle in [('north', 0), ('east', 90), ('south', 180), ('west', 270)]}})
        write(DATA / f'loot_table/blocks/{name}.json', {'type': 'minecraft:block', 'pools': [{'rolls': 1,
              'entries': [{'type': 'minecraft:item', 'name': 'slavicmyths:' + name,
                           'functions': [{'function': 'minecraft:copy_components', 'source': 'block_entity',
                                          'include': ['minecraft:custom_name']}]}],
              'conditions': [{'condition': 'minecraft:survives_explosion'}]}]})
        if index == 0:
            materials = [{'tag': 'minecraft:logs'}] * 2 + [item('minecraft:iron_ingot')] * 6
            previous = [item('minecraft:chest'), item('household_chest')]
        else:
            materials = ([item('perunite')] * 8 if index == 1 else [item('alatyr_ingot')] * 8 if index == 2
                         else [item('fiery_iron_ingot')] * 6 + [item('minecraft:netherite_ingot')] * 2 if index == 3
                         else [item('end_crystal_shard')] * 6 + [item('minecraft:obsidian')] * 2)
            previous = item(TIERS[index - 1][0])
        write(DATA / f'recipe/{name}.json', recipe([previous] + materials, name))
        write(DATA / f'recipe/{name}_upgrade.json', recipe(materials, name + '_upgrade'))
        icon = Image.new('RGBA', (16, 16))
        draw = ImageDraw.Draw(icon)
        draw.rectangle((2, 1, 13, 14), fill=wood + (255,), outline=metal + (255,), width=2)
        draw.line((5, 4, 10, 11), fill=metal + (255,), width=2)
        draw.line((10, 4, 5, 11), fill=metal + (255,), width=2)
        icon_path = ASSETS / f'textures/item/{name}_upgrade.png'
        icon_path.parent.mkdir(parents=True, exist_ok=True)
        icon.save(icon_path)
        write(ASSETS / f'models/item/{name}_upgrade.json', {'parent': 'minecraft:item/generated',
              'textures': {'layer0': f'slavicmyths:item/{name}_upgrade'}})
        for lang, chest_name, upgrade_name in [('ru_ru', ru, 'Улучшение: ' + ru), ('en_us', en, en + ' Upgrade')]:
            labels[lang]['block.slavicmyths.' + name] = chest_name
            labels[lang]['item.slavicmyths.' + name + '_upgrade'] = upgrade_name
        for entry in (name, name + '_upgrade'):
            if entry not in ids: original.append(entry + '\tfurniture\tthree_worlds_storage')
        # Orthographic projection of the exact authored cuboids, in a consistent camera.
        origin = (index * 200 + 100, 210)
        def project(point):
            x, y, z = point
            return (origin[0] + (x - z) * 4.5, origin[1] - y * 5 - (x + z) * 2, -x + y * .8 - z)
        pixels = np.array(preview)
        def triangle(points, color):
            p, q, r = [project(point) for point in points]
            low_x, high_x = max(0, int(min(p[0], q[0], r[0]))), min(999, int(max(p[0], q[0], r[0])) + 1)
            low_y, high_y = max(0, int(min(p[1], q[1], r[1]))), min(244, int(max(p[1], q[1], r[1])) + 1)
            yy, xx = np.mgrid[low_y:high_y+1, low_x:high_x+1]
            denominator = (q[1]-r[1])*(p[0]-r[0])+(r[0]-q[0])*(p[1]-r[1])
            if abs(denominator) < .001: return
            a = ((q[1]-r[1])*(xx-r[0])+(r[0]-q[0])*(yy-r[1]))/denominator
            b = ((r[1]-p[1])*(xx-r[0])+(p[0]-r[0])*(yy-r[1]))/denominator
            c = 1-a-b
            depths = a*p[2]+b*q[2]+c*r[2]
            current = depth_buffer[low_y:high_y+1, low_x:high_x+1]
            visible = (a >= 0) & (b >= 0) & (c >= 0) & (depths > current)
            pixels[low_y:high_y+1, low_x:high_x+1][visible] = color
            current[visible] = depths[visible]
        for element in elements:
            x, y, z = element['from']; a, b, c = element['to']
            color = wood if element['faces']['up']['texture'] == '#wood' else metal
            for face, shade in [([(x,y,z),(a,y,z),(a,b,z),(x,b,z)], .85),
                                ([(x,y,z),(x,y,c),(x,b,c),(x,b,z)], .65),
                                ([(x,b,z),(a,b,z),(a,b,c),(x,b,c)], 1.15)]:
                shaded = tuple(min(255, int(v * shade)) for v in color)
                triangle(face[:3], shaded)
                triangle([face[0], face[2], face[3]], shaded)
        preview = Image.fromarray(pixels)
        canvas = ImageDraw.Draw(preview)
        canvas.text((index * 200 + 12, 12), en, fill='white')
        canvas.text((index * 200 + 12, 32), f'{capacity} slots', fill='#cabd9c')
    ui = {
        'search': ('Поиск / @мод / #тег', 'Search / @mod / #tag'),
        'previous': ('<', '<'), 'next': ('>', '>'), 'sort': ('Порядок', 'Sort'),
        'sort_mode': ('Режим', 'Mode'), 'deposit': ('Всё >', 'All >'), 'matching': ('Такие >', 'Match >'),
        'refill': ('< Стаки', '< Refill'), 'hotbar': ('Хотбар', 'Hotbar'), 'automatic': ('Авто', 'Auto'),
        'mode.0': ('По названию', 'By name'), 'mode.1': ('По количеству', 'By count'),
        'mode.2': ('По категории', 'By category'), 'mode.3': ('По редкости', 'By rarity'),
    }
    tips = {
        'filter': ('Предмет на курсоре: добавить/удалить образец фильтра (до 9). Пустой курсор: очистить.',
                   'Cursor item: add/remove a filter sample (up to 9). Empty cursor: clear filters.'),
        'blacklist': ('Переключить белый/чёрный список фильтра', 'Toggle filter whitelist/blacklist'),
        'previous': ('Предыдущая страница', 'Previous page'), 'next': ('Следующая страница', 'Next page'),
        'sort': ('Объединить стаки и отсортировать. СКМ по слоту — закрепить.', 'Merge and sort. Middle-click a slot to pin it.'),
        'sort_mode': ('Сменить режим сортировки', 'Cycle sort mode'),
        'deposit': ('Переместить все предметы в сундук', 'Deposit all inventory items'),
        'matching': ('Переместить только уже имеющиеся в сундуке предметы', 'Deposit matching items only'),
        'refill': ('Пополнить неполные стаки игрока', 'Refill existing player stacks'),
        'hotbar': ('Включить/исключить хотбар из массовых операций', 'Include/exclude hotbar from bulk operations'),
        'automatic': ('Сортировать после изменений при закрытом интерфейсе', 'Sort after changes while the chest is closed'),
    }
    for key, values in ui.items():
        for lang, value in zip(('ru_ru', 'en_us'), values): labels[lang]['storage.slavicmyths.' + key] = value
    for key, values in tips.items():
        for lang, value in zip(('ru_ru', 'en_us'), values): labels[lang]['storage.slavicmyths.' + key + '.tip'] = value
    for lang, additions in labels.items():
        path = ASSETS / f'lang/{lang}.json'
        text = path.read_text(encoding='utf-8')
        data = json.loads(text)
        for key, value in additions.items():
            encoded = json.dumps(key, ensure_ascii=False) + ': ' + json.dumps(value, ensure_ascii=False)
            if key in data:
                text = re.sub(r'(?m)^  ' + re.escape(json.dumps(key)) + r':.*?(,?)$',
                              lambda match: '  ' + encoded + match[1], text)
            else:
                closing = text.rfind('}')
                text = text[:closing].rstrip() + ',\n  ' + encoded + '\n' + text[closing:]
        path.write_text(text, encoding='utf-8')
    catalog.write_text('\n'.join(original) + '\n', encoding='utf-8')
    tag_path = RES / 'data/minecraft/tags/block/mineable/pickaxe.json'
    tag = json.loads(tag_path.read_text(encoding='utf-8')) if tag_path.exists() else {'replace': False, 'values': []}
    for tier in TIERS:
        value = 'slavicmyths:' + tier[0]
        if value not in tag['values']: tag['values'].append(value)
    write(tag_path, tag)
    path = ROOT / 'docs/media/storage/chest_tiers.png'
    path.parent.mkdir(parents=True, exist_ok=True)
    preview.save(path)
    print('Generated five chest tiers, ten recipes, original models/textures and localization.')


if __name__ == '__main__':
    generate()
