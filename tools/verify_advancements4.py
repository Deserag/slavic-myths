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
