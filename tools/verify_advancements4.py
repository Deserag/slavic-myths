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
    assert a['parent']=='slavicmyths:'+s['parent']
    assert a['display']['icon']['id']=='slavicmyths:'+s['icon']
    assert s['icon'] not in icons
    icons.add(s['icon'])
    assert (res/f"assets/slavicmyths/models/item/{s['icon']}.json").is_file()
    for r in s['recipes']:
        assert a['criteria'][r]['trigger']=='minecraft:recipe_crafted'
        assert a['criteria'][r]['conditions']['recipe_id']=='slavicmyths:'+r
        assert a['criteria'][r]['conditions']['player']==[{'condition':'minecraft:inverted','term':{'condition':'minecraft:entity_properties','entity':'this','predicate':{'type_specific':{'type':'minecraft:player','gamemode':'creative'}}}}]
        recipe=read(res/f'data/slavicmyths/recipe/{r}.json')
        assert recipe['result']['id']=='slavicmyths:'+r
    for i,lang in enumerate(('ru_ru','en_us')):
        l=read(res/f'assets/slavicmyths/lang/{lang}.json') | read(res/f'assets/slavicmyths_advancements_v4/lang/{lang}.json')
        for field in ('title','description'):
            assert l[a['display'][field]['translate']]==s['title' if field=='title' else 'desc'][i]
print('v4 armor collection resource contract: PASS; runtime NOT RUN')

# Five independent vanilla tabs, with preserved legacy root ID.
roots = ["root","tab_exploration","tab_combat","tab_stories","tab_crafting"]
parents = {"first_structure":"tab_exploration","meet_bandits":"tab_combat","tales_come_alive":"tab_stories","linen_woven":"tab_crafting","self_brewed_beer":"tab_crafting","first_ritual":"tab_crafting"}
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

# Verify persisted data against the last pre-tab v4 snapshot, not against regenerated fixtures.
import subprocess
baseline = '67881e4d4ed8812b8d77bbc59c7b2236516b0488'
relative = folder.relative_to(R).as_posix() + '/'
def git(*args):
    return subprocess.check_output(['git', *args], cwd=R)
old_paths = git('ls-tree', '-r', '--name-only', baseline, '--', relative).decode('utf-8').splitlines()
assert old_paths, 'pre-tab baseline is missing'
changed = set(git('diff', '--name-only', baseline, '--', relative).decode('utf-8').splitlines())
for path in old_paths:
    assert (R/path).is_file(), ('removed legacy advancement', path)
    if path not in changed or not path.endswith('.json'):
        continue
    old = git('show', baseline + ':' + path)
    if '/recipes/' in path:
        assert old == (R/path).read_bytes(), ('changed recipe unlock', path)
        continue
    a, b = json.loads(old), read(R/path)
    for field in ('criteria', 'requirements', 'rewards'):
        assert a.get(field) == b.get(field), ('changed saved semantics', path, field)
print('v4 legacy save and recipe contracts: PASS; runtime NOT RUN')

# Regional expansion manifest, exact criterion graph and bilingual localization.
catalog=read(R/'docs/implementation/advancements-v4/REGIONAL_IMPLEMENTATION.json')
entries={row['id']:row for row in catalog['entries']}
assert len(entries)==len(catalog['entries'])
icons=[row['icon'] for row in entries.values()]
assert len(icons)==len(set(icons)), 'duplicate new achievement art'
languages={lang:read(res/f'assets/slavicmyths_advancements_v4/lang/{lang}.json') for lang in ('ru_ru','en_us')}
for id,row in entries.items():
    node=nodes[id]
    assert node['parent']=='slavicmyths:'+row['parent']
    assert node['display']['icon']['id']==row['icon']
    assert list(node['criteria'])==row['criteria']
    assert node['requirements']==[[c] for c in row['criteria']]
    assert all(c['trigger']=='minecraft:impossible' for c in node['criteria'].values())
    for field in ('title','description'):
        key=node['display'][field]['translate']
        assert all(languages[lang][key].strip() for lang in languages), (id,key)
    if row['icon'].startswith('slavicmyths:'):
        assert (res/f"assets/slavicmyths/models/item/{row['icon'].split(':')[1]}.json").is_file()
for id,conditions in catalog['composites'].items():
    assert conditions==entries[id]['criteria']
    assert all(k in nodes and k!=id for k in conditions)
    def visit(k,path):
        assert k not in path, ('composite cycle',k)
        for child in catalog['composites'].get(k,[]):
            visit(child,path|{k})
    visit(id,set())
for entity,id in catalog['direct'].items():
    assert id=='victory_'+entity and id in entries
assert len(catalog['composites']['conquer_desert'])==6
assert len(catalog['composites']['conquer_seas'])==6
assert len(catalog['composites']['conquer_depths'])==7
assert len(catalog['composites']['conquer_nether'])==7
assert len(catalog['composites']['explore_end_biomes'])==8
for subject,id in catalog.get('discoveries',{}).items():
    assert id in entries
    kind,resource=subject.split('/',1)
    if kind in ('biome','structure'):
        ns,path=resource.split(':',1)
        assert (res/f'data/{ns}/worldgen/{kind}/{path}.json').is_file(), subject
print(f"REGIONAL_ADVANCEMENTS_PASS entries={len(entries)} composites={len(catalog['composites'])} direct={len(catalog['direct'])} discoveries={len(catalog.get('discoveries',{}))}")

for id,conditions in catalog.get('manualCriteria',{}).items():
    assert conditions==entries[id]['criteria']
    assert len(conditions)==len(set(conditions))
    if id=='farm_all_crops':
        for crop in conditions:
            assert (res/f'assets/slavicmyths/blockstates/{crop}.json').is_file(),crop
    elif id in ('craft_dragon_armor','craft_poloz_armor'):
        prefix='dragon' if id=='craft_dragon_armor' else 'poloz'
        assert conditions==[prefix+'_'+part for part in ('helmet','chestplate','leggings','boots')],id
        for item in conditions:
            assert (res/f'assets/slavicmyths/models/item/{item}.json').is_file(),item
    elif id in ('brew_classic_beers','brew_special_beers'):
        import re
        brewing=(R/'src/main/java/org/slavicmyths/brewing/Brewing.java').read_text(encoding='utf-8')
        drinks=(R/'src/main/java/org/slavicmyths/brewing/DrinkCatalog.java').read_text(encoding='utf-8')
        classic=re.findall(r'"([a-z_]+)"',re.search(r'BEERS=\{([^}]+)\}',brewing).group(1))
        special=re.findall(r'new Drink\("([a-z_]+)","[^"]*","[^"]*",Kind\.BEER,',drinks)
        assert set(conditions)==set(classic if id=='brew_classic_beers' else special),id
    else:
        recipes=(R/'src/main/java/org/slavicmyths/znakharstvo/ZnakharRecipes.java').read_text(encoding='utf-8')
        for recipe in conditions:
            assert 'recipe("'+recipe+'",' in recipes, recipe
print('manual criterion contracts: PASS')

# Custom story icons are display-only and must be real unique transparent PNGs.
from PIL import Image
import hashlib
art=read(R/'docs/implementation/advancements-v4/ACHIEVEMENT_ICONS.json')
creative=(res/'assets/slavicmyths/creative_catalog.tsv').read_text(encoding='utf-8').splitlines()
registration=(R/'src/main/java/org/slavicmyths/progression/AchievementIcons.java').read_text(encoding='utf-8')
seen=set()
for row in art:
    id=row['id']; item='achievement_icon_'+id
    assert nodes[id]['display']['icon']['id']=='slavicmyths:'+item,id
    assert '"'+id+'"' in registration,id
    assert item+'\thidden\tadvancement_icons' in creative,id
    model=read(res/f'assets/slavicmyths/models/item/{item}.json')
    assert model['textures']['layer0']=='slavicmyths:item/achievement_icons/'+id,id
    png=res/f'assets/slavicmyths/textures/item/achievement_icons/{id}.png'
    if row.get('gitBlobSha'):
        raw=png.read_bytes()
        assert hashlib.sha1(f'blob {len(raw)}\0'.encode()+raw).hexdigest()==row['gitBlobSha'],id
    with Image.open(png) as im:
        assert im.size==(32,32) and im.mode=='RGBA',id
        alpha=im.getchannel('A');assert alpha.getextrema()==(0,255),id
        digest=hashlib.sha256(im.tobytes()).hexdigest()
        assert digest not in seen,id
        seen.add(digest)
    assert not (res/f'data/slavicmyths/recipe/{item}.json').exists(),id
print(f'Custom advancement icon contract: PASS ({len(art)} icons)')

combat_art=[row for row in art if row.get('group')=='combat']
assert len(combat_art)==68 and {row['approvedSheetIndex'] for row in combat_art}==set(range(1,69))
assert all(entries[row['id']]['icon']=='slavicmyths:achievement_icon_'+row['id'] for row in combat_art)
print('Approved combat icon sheet mapping: PASS (68/68)')

armor_art=[row for row in art if row.get('group')=='armor']
assert len(armor_art)==8 and {row['approvedSheetIndex'] for row in armor_art}==set(range(1,9))
assert {row['id'] for row in armor_art}=={s['id'] for s in sets if s['id']!='craft_infernal_armor'}
assert all(s['icon']=='achievement_icon_'+s['id'] for s in sets if s['id']!='craft_infernal_armor')
print('Approved armor icon sheet mapping: PASS (8/8)')

exploration_art=[row for row in art if row.get('group')=='exploration']
assert len(exploration_art)==48 and {row['approvedSheetIndex'] for row in exploration_art}==set(range(1,49))
exploration_ids={id for id in entries if id.startswith(('discover_','explore_','visit_dimension_')) or id in ('visit_three_dimensions','great_explorer')}
assert {row['id'] for row in exploration_art}==exploration_ids-{'discover_star_observatory'}
assert all(entries[row['id']]['icon']=='slavicmyths:achievement_icon_'+row['id'] for row in exploration_art)
print('Approved exploration icon sheet mapping: PASS (48/48)')

znakhar_art=[row for row in art if row.get('group')=='znakhar']
assert len(znakhar_art)==11 and {row['approvedSheetIndex'] for row in znakhar_art}==set(range(1,12))
assert {row['id'] for row in znakhar_art}=={id for id in entries if id.startswith('znakhar_')}
assert all(entries[row['id']]['icon']=='slavicmyths:achievement_icon_'+row['id'] for row in znakhar_art)
assert {row['id']:row['approvedSheetIndex'] for row in znakhar_art}['znakhar_all_remedies']==6
assert {row['id']:row['approvedSheetIndex'] for row in znakhar_art}['znakhar_three_staffs']==9
print('Approved folk medicine icon sheet mapping: PASS (11/11)')

brewing_art=[row for row in art if row.get('group')=='brewing']
assert len(brewing_art)==3 and {row['approvedSheetIndex'] for row in brewing_art}==set(range(1,4))
assert {row['id'] for row in brewing_art}=={'brew_classic_beers','brew_special_beers','master_brewer'}
assert all(entries[row['id']]['icon']=='slavicmyths:achievement_icon_'+row['id'] for row in brewing_art)
print('Approved brewing icon sheet mapping: PASS (3/3)')

shipbuilding_art=[row for row in art if row.get('group')=='shipbuilding']
assert len(shipbuilding_art)==6 and {row['approvedSheetIndex'] for row in shipbuilding_art}==set(range(1,7))
assert {row['id'] for row in shipbuilding_art}=={'raft_built','raft_launched','raft_cargo','ship_built','ship_launched','master_shipwright'}
assert all(entries[row['id']]['icon']=='slavicmyths:achievement_icon_'+row['id'] for row in shipbuilding_art)
assert {row['id']:row['approvedSheetIndex'] for row in shipbuilding_art}=={'raft_built':1,'raft_launched':3,'raft_cargo':4,'ship_built':2,'ship_launched':5,'master_shipwright':6}
print('Approved shipbuilding icon sheet mapping: PASS (6/6)')

story_allies_art=[row for row in art if row.get('group')=='story_allies']
assert len(story_allies_art)==4 and {row['approvedSheetIndex'] for row in story_allies_art}==set(range(1,5))
assert {row['id']:row['approvedSheetIndex'] for row in story_allies_art}=={'hero_brotherhood':2,'friends_of_tales':4,'wolf_companion':3,'embodiment_of_tales':1}
assert all(entries[row['id']]['icon']=='slavicmyths:achievement_icon_'+row['id'] for row in story_allies_art)
print('Approved story and allies icon sheet mapping: PASS (4/4)')

peaceful_art=[row for row in art if row.get('group')=='peaceful']
assert len(peaceful_art)==2
assert {row['id']:row['approvedSheetIndex'] for row in peaceful_art}=={'farm_all_crops':1,'master_peaceful_life':2}
assert all(entries[row['id']]['icon']=='slavicmyths:achievement_icon_'+row['id'] for row in peaceful_art)
print('Approved peaceful life icon sheet mapping: PASS (2/2)')

# Audit additions do not mutate old criteria, existing approved art or legacy reward IDs.
audit=read(R/'docs/implementation/advancements-v4/AUDIT_20261209.json')
assert len(audit['additions'])==9
assert set(audit['additions'])=={'victory_stargazer','discover_star_observatory','conquer_end','victory_buried_volkhv','victory_unresting_prince','conquer_kurgans','craft_dragon_armor','craft_poloz_armor','craft_infernal_armor'}
assert all(id in nodes for id in audit['additions'])
assert catalog['direct']['stargazer']=='victory_stargazer'
assert catalog['discoveries']['structure/slavicmyths:star_observatory']=='discover_star_observatory'
assert catalog['composites']['conquer_end']==['victory_lighthouse_guardian','victory_stargazer']
assert catalog['composites']['conquer_kurgans']==['victory_kurgan_voevoda','victory_buried_volkhv','victory_unresting_prince']
assert nodes['craft_dragon_armor']['parent']=='slavicmyths:defeat_gorynych'
assert nodes['craft_poloz_armor']['parent']=='slavicmyths:great_poloz_fall'
assert nodes['craft_infernal_armor']['parent']=='slavicmyths:conquer_nether'
j=R/'src/main/java/org/slavicmyths'
regional_java=(j/'progression/RegionalAdvancements.java').read_text(encoding='utf-8')
for entity,id in catalog['direct'].items():
    assert 'Map.entry("'+entity+'","'+id+'")' in regional_java,entity
for subject,id in catalog['discoveries'].items():
    assert 'Map.entry("'+subject+'","'+id+'")' in regional_java,subject
for id,requirements in catalog['composites'].items():
    assert 'Map.entry("'+id+'",List.of('+','.join('"'+x+'"' for x in requirements)+'))' in regional_java,id
kurgan=(j/'kurgan/KurganEncounters.java').read_text(encoding='utf-8')
assert 'if(accepted&&natural)' in kurgan and 'case VOLKHV -> "victory_buried_volkhv"' in kurgan and 'case PRINCE -> "victory_unresting_prince"' in kurgan
assert 'craftedDragonArmor(p,e.getCrafting())' in (j/'tales/TaleEvents.java').read_text(encoding='utf-8')
assert 'if(left==0&&!result.isEmpty())org.slavicmyths.progression.RegionalAdvancements.upgradedPolozArmor(server,result)' in (j/'content/armor/rewards/PolozArmorEffects.java').read_text(encoding='utf-8')
assert 'reconcileSavedComposites(p)' in (j/'tales/TaleEvents.java').read_text(encoding='utf-8')
# Compare all v4 data existing at the audit base, not only the pre-v4 legacy baseline.
audit_base=audit['baseline']
for path in git('ls-tree','-r','--name-only',audit_base,'--',relative).decode('utf-8').splitlines():
    if not path.endswith('.json'):continue
    a,b=json.loads(git('show',audit_base+':'+path)),read(R/path)
    for field in ('criteria','requirements','rewards'):
        assert a.get(field)==b.get(field),('audit altered an existing saved criterion/reward contract',path,field)
print('Advancement audit additions and prior definitions: PASS; runtime NOT RUN')
