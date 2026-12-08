"""Check the first v4 collection definitions; no claim of runtime acceptance."""
from pathlib import Path
import json
R=Path(__file__).resolve().parents[1]
res=R/'src/main/resources'
read=lambda p: json.loads(p.read_text(encoding='utf-8'))
sets=read(R/'docs/implementation/advancements-v4/ARMOR_COLLECTIONS.json')
icons=set()
for s in sets:
    a=read(res/f"data/slavicmyths/advancement/{s['id']}.json")
    assert a['requirements']==[[x] for x in s['recipes']]
    assert set(a['criteria'])==set(s['recipes'])
    assert a['display']['frame']=='challenge'
    assert s['icon'] not in icons
    icons.add(s['icon'])
    assert (res/f"assets/slavicmyths/models/item/{s['icon']}.json").is_file()
    for r in s['recipes']:
        assert a['criteria'][r]['trigger']=='minecraft:recipe_crafted'
        assert a['criteria'][r]['conditions']['recipe_id']=='slavicmyths:'+r
        recipe=read(res/f'data/slavicmyths/recipe/{r}.json')
        assert recipe['result']['id']=='slavicmyths:'+r
    for i,lang in enumerate(('ru_ru','en_us')):
        l=read(res/f'assets/slavicmyths/lang/{lang}.json')
        for field in ('title','description'):
            assert l[a['display'][field]['translate']]==s['title' if field=='title' else 'desc'][i]
print('v4 armor collection resource contract: PASS; runtime NOT RUN')

# Five independent vanilla tabs, with preserved legacy root ID.
roots = ["root","tab_exploration","tab_combat","tab_stories","tab_crafting"]
parents = {"first_structure":"tab_exploration","meet_bandits":"tab_combat","tales_come_alive":"tab_stories","linen_woven":"tab_crafting","self_brewed_beer":"tab_crafting","first_ritual":"tab_crafting","craft_earth_world":"tab_crafting","craft_sisters_armor":"tab_crafting"}
folder = res/'data/slavicmyths/advancement'
nodes = {p.stem: read(p) for p in folder.glob('*.json')}
visible = {k for k, n in nodes.items() if 'display' in n}
assert {k for k in visible if 'parent' not in nodes[k]} == set(roots)
assert len({nodes[k]['display']['icon']['id'] for k in roots}) == 5
for k in roots:
    n = nodes[k]
    assert 'background' in n['display'] and not n['display']['show_toast'] and not n['display']['announce_to_chat']
    for lang in ('ru_ru', 'en_us'):
        assert read(res/f'assets/slavicmyths/lang/{lang}.json')[n['display']['title']['translate']]
for k, parent in parents.items():
    assert nodes[k]['parent'] == 'slavicmyths:' + parent
for k in visible:
    seen = set()
    while k not in roots:
        assert k not in seen and k in nodes, ('cycle or missing parent', k)
        seen.add(k)
        parent = nodes[k].get('parent', '')
        assert parent.startswith('slavicmyths:'), (k, parent)
        k = parent.split(':', 1)[1]
print('v4 five-tab graph contract: PASS; runtime NOT RUN')
