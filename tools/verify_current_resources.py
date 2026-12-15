"""Current NeoForge source/JAR integrity. Does not claim historical port or runtime acceptance."""
from pathlib import Path
import hashlib,json,re,sys,zipfile
from PIL import Image
R=Path(__file__).resolve().parents[1];RES=R/'src/main/resources';A=RES/'assets/slavicmyths'
PROCESSED=R/'build/resources/main'; EFFECTIVE=PROCESSED/'assets/slavicmyths'
GENERATORS=('badlandsRewardResources','sand-king-resources','hala-resources','indrik-resources','lamya-resources','lost-oasis-resources','sirin-guard-resources')
WOOD_FAMILIES=('ice_pine','frost_willow','date_palm','tamarisk','baobab','marula')
WOOD_SUFFIXES=('log','wood','stripped_log','stripped_wood','planks','leaves','sapling','stairs','slab','fence','fence_gate','door','trapdoor','pressure_plate','button','sign','wall_sign','hanging_sign','wall_hanging_sign')
SAVANNA_PLANTS=('wild_aloe','red_grass','elephant_grass','thorn_bush','kiwano','wild_sorghum')
SAVANNA_ANIMALS=('aurochs','saiga','tarpan','jayran','jackal','striped_hyena','persian_leopard','pheasant','steppe_eagle')

def read_json(path):
    return json.loads(path.read_text(encoding='utf-8'))

def verify_transformed_source(rel,source,output,generated):
    """Only documented processResources transforms may differ from authored bytes."""
    if rel=='META-INF/neoforge.mods.toml':
        return 'metadata expansion'
    if rel in ('assets/slavicmyths/textures/entity/gneteya_albedo.png','assets/slavicmyths/textures/entity/tryaseya_albedo.png'):
        with Image.open(source) as original, Image.open(output) as actual:
            assert original.size==actual.size==(512,512)
            assert original.convert('RGBA').getchannel('A').tobytes()==actual.convert('RGBA').getchannel('A').tobytes()
        return 'sisters atlas'
    if source.read_bytes()==output.read_bytes():
        return None
    if rel in generated:
        assert any(p.read_bytes()==output.read_bytes() for p in generated[rel]),('generated overlay differs from output',rel)
        return 'declared generator overlay'
    if rel in ('assets/slavicmyths/lang/en_us.json','assets/slavicmyths/lang/ru_ru.json','assets/slavicmyths/sounds.json'):
        before,after=read_json(source),read_json(output)
        filename=source.name
        allowed={}
        for family in ('hala','indrik','lamya') if filename!='sounds.json' else ('lamya',):
            fragment=R/'tools'/family/filename
            if fragment.is_file(): allowed.update(read_json(fragment))
        sirin_fragment=(R/'build/generated/sirin-guard-resources/sirin_sound_fragment.json'
            if filename=='sounds.json' else RES/'assets/slavicmyths_sirin/lang'/filename)
        assert sirin_fragment.is_file(),('missing declared Sirin merge fragment',str(sirin_fragment))
        allowed.update(read_json(sirin_fragment))
        winter_keys=set()
        if filename!='sounds.json':
            winter_keys={f'block.slavicmyths.{f}_{suffix}' for f in WOOD_FAMILIES for suffix in WOOD_SUFFIXES}
            winter_keys.update(('block.slavicmyths.hanging_frost_willow_leaves','block.slavicmyths.hanging_date_palm_leaves','item.slavicmyths.date','item.slavicmyths.marula_fruit'))
            winter_keys.update('block.slavicmyths.'+p for p in SAVANNA_PLANTS)
            winter_keys.update('entity.slavicmyths.'+a for a in SAVANNA_ANIMALS)
            winter_keys.update('item.slavicmyths.'+a+'_spawn_egg' for a in SAVANNA_ANIMALS)
        assert before.keys() <= after.keys(),('removed authored keys',rel,sorted(before.keys()-after.keys())[:20])
        for key,value in after.items():
            if key in before and value==before[key]: continue
            if key in winter_keys:
                assert isinstance(value,str) and value,('invalid generated translation',key)
            else:
                assert key in allowed and value==allowed[key],('unexpected generated mapping',rel,key)
        return 'declared language/sound additions'
    if rel.startswith(('data/minecraft/tags/block/','data/minecraft/tags/item/')) and rel.endswith('.json'):
        before,after=read_json(source),read_json(output)
        assert {k:v for k,v in before.items() if k!='values'}=={k:v for k,v in after.items() if k!='values'},('tag metadata changed',rel)
        assert all(v in after['values'] for v in before['values']),('tag values removed',rel)
        for v in after['values']:
            if v in before['values']:continue
            assert isinstance(v,str) and any(v.startswith(('slavicmyths:'+f+'_','#slavicmyths:'+f+'_')) for f in WOOD_FAMILIES),('unexpected tag addition',rel,v)
        return 'winter tag extension'
    # Winter wood clones/recolors these specific resource families; their required
    # outputs are also enforced by winter-wood.gradle. No arbitrary path exemption.
    path=Path(rel)
    stem=path.stem
    known_wood=any(stem==f or stem.startswith(f+'_') for f in WOOD_FAMILIES) or stem in ('hanging_frost_willow_leaves','hanging_date_palm_leaves','date','marula_fruit')
    wood_roots=('assets/slavicmyths/blockstates/','assets/slavicmyths/models/block/','assets/slavicmyths/models/item/','assets/slavicmyths/textures/block/','assets/slavicmyths/textures/item/','assets/slavicmyths/textures/entity/signs/','data/slavicmyths/recipe/','data/slavicmyths/loot_table/blocks/','data/slavicmyths/tags/block/','data/slavicmyths/tags/item/')
    if known_wood and rel.startswith(wood_roots):
        assert path.suffix in ('.png','.json'),('unexpected winter output type',rel)
        return 'winter wood derived resource'
    raise AssertionError(('unexpected processed source mismatch',rel))

def main():
    props=dict(line.split('=',1) for line in (R/'gradle.properties').read_text().splitlines() if '=' in line and not line.startswith('#'))
    assert props['minecraft_version']=='1.21.1' and props['neo_version']=='21.1.255'
    assert 'JavaLanguageVersion.of(21)' in (R/'build.gradle').read_text()
    version=props['mod_version'];jar=R/'build/libs'/('slavicmyths-'+version+'.jar')
    assert jar.is_file() and len(list((R/'build/libs').glob('slavicmyths-*.jar')))==1
    assert EFFECTIVE.is_dir(),'processResources output missing; run clean build'
    count=0;json_count=0;png_count=0;model_count=0
    generated={}
    for name in GENERATORS:
        folder=R/'build/generated'/name
        assert folder.is_dir(),('expected generator output missing',name)
        for path in folder.rglob('*'):
            if path.is_file():
                rel=path.relative_to(folder).as_posix()
                if name=='sirin-guard-resources' and rel=='sirin_sound_fragment.json':
                    # processResources consumes this exact merge input and explicitly excludes it.
                    assert not (PROCESSED/rel).exists(),('merge fragment leaked into resources',rel)
                    continue
                generated.setdefault(rel,[]).append(path)
    transformed={}
    for p in RES.rglob('*.json'):json.loads(p.read_text(encoding='utf-8'));json_count+=1
    for p in A.rglob('*.png'):
        with Image.open(p) as im:im.verify()
        png_count+=1
    def own_ref(reference,kind):
        if reference.startswith('slavicmyths:'):
            target=EFFECTIVE/kind/(reference.split(':',1)[1]+('.json' if kind=='models' else '.png'))
            assert target.is_file(),(reference,str(target))
    def model_refs(data):
        if isinstance(data,dict):
            if isinstance(data.get('parent'),str):own_ref(data['parent'],'models')
            for value in data.get('textures',{}).values():
                if isinstance(value,str) and not value.startswith('#'):own_ref(value,'textures')
            for value in data.values():model_refs(value)
        elif isinstance(data,list):
            for value in data:model_refs(value)
    # Resolve actual shipped model references, including resources generated at build time.
    for p in PROCESSED.rglob('*.json'):read_json(p)
    for p in EFFECTIVE.rglob('*.png'):
        with Image.open(p) as im:im.verify()
    for p in (EFFECTIVE/'models').rglob('*.json'):model_refs(read_json(p));model_count+=1
    for p in (EFFECTIVE/'blockstates').glob('*.json'):
        def block_refs(data):
            if isinstance(data,dict):
                if 'model' in data:own_ref(data['model'],'models')
                for value in data.values():block_refs(value)
            elif isinstance(data,list):
                for value in data:block_refs(value)
        block_refs(json.loads(p.read_text()))
    # Keep tab admission in sync with the runtime catalogue, including the dedicated runes tab.
    catalog_source=(R/'src/main/java/org/slavicmyths/registry/CreativeCatalog.java').read_text(encoding='utf-8')
    match=re.search(r'\bTABS\s*=\s*List\.of\((.*?)\)\s*;',catalog_source,re.S)
    assert match, 'Cannot locate literal CreativeCatalog.TABS'
    assert re.fullmatch(r'\s*"[a-z0-9_]+"(?:\s*,\s*"[a-z0-9_]+")*\s*',match.group(1)), 'Unexpected CreativeCatalog.TABS syntax'
    tabs=re.findall(r'"([a-z0-9_]+)"',match.group(1))
    assert len(tabs)==len(set(tabs)) and 'hidden' not in tabs, 'Invalid runtime tab definitions'
    allowed_tabs=set(tabs)|{'hidden'}
    for language in ['ru_ru','en_us']:
        lang={}
        # Minecraft loads language keys from every resource namespace, including
        # the shipped slavicmyths_localization and advancement language carriers.
        for carrier in sorted((PROCESSED/'assets').glob('*/lang/'+language+'.json')):
            lang.update(read_json(carrier))
        for line in (A/'creative_catalog.tsv').read_text(encoding='utf-8').splitlines():
            if not line or line.startswith('#'):continue
            fields=line.split('\t')
            assert len(fields)==3 and fields[1] in allowed_tabs and fields[2],('invalid creative catalogue row',line)
            id=fields[0]
            assert any(isinstance(lang.get(prefix+'slavicmyths.'+id),str) and lang[prefix+'slavicmyths.'+id] for prefix in ['item.','block.']),('translation',language,id)
            assert (EFFECTIVE/'models/item'/(id+'.json')).is_file(),('catalogue model',id)
    assert json.loads((RES/'pack.mcmeta').read_text())['pack']['pack_format']==34
    assert not (RES/'META-INF/mods.toml').exists()
    with zipfile.ZipFile(jar) as archive:
        names=archive.namelist();assert len(names)==len(set(names)),'duplicate JAR entries'
        assert 'sirin_sound_fragment.json' not in names,'merge fragment leaked into production JAR'
        qa_classes=('BuyanSupportGameTests','BuyanTrophyGameTests','BuyanIslandAuditServer','BuyanVisualAuditClient','BuyanBlueprintOffline')
        assert not any(name.startswith('data/slavicmyths_buyan_final/') or any('/'+test+'.class' in name or '/'+test+'$' in name for test in qa_classes) for name in names),'Buyan QA fixture leaked into production JAR'
        metadata=archive.read('META-INF/neoforge.mods.toml').decode('utf-8');assert 'modId="slavicmyths"' in metadata and 'version="'+version+'"' in metadata
        for path in RES.rglob('*'):
            if not path.is_file():continue
            rel=path.relative_to(RES).as_posix(); output=PROCESSED/rel
            if rel=='assets/slavicmyths/models/item/winter_mesh/README.txt':
                # processResources excludes this authoring note from the distribution.
                assert not output.exists() and rel not in names,('authoring note leaked into production',rel)
                continue
            assert output.is_file(),('authored source missing from processed output',rel)
            reason=verify_transformed_source(rel,path,output,generated)
            if reason:transformed[rel]=reason
            count+=1
        processed_count=0
        for path in PROCESSED.rglob('*'):
            if not path.is_file():continue
            rel=path.relative_to(PROCESSED).as_posix()
            assert archive.read(rel)==path.read_bytes(),('packaged output mismatch',rel)
            processed_count+=1
        for rel,candidates in generated.items():
            output=PROCESSED/rel
            assert output.is_file(),('generator output not packaged',rel)
            assert any(p.read_bytes()==output.read_bytes() for p in candidates),('generator output differs',rel)
        classes=[name for name in names if name.endswith('.class')]
        for name in classes:assert int.from_bytes(archive.read(name)[6:8],'big')==65,('not Java21',name)
        assert not any(name.startswith(('mezz/','top/theillusivec4/','org/slavicmyths/verify/','org/slavicmyths/hellqa/','org/slavicmyths/hellvisualqa/','tools/smoke/')) or 'Weapons87Continuation' in name or 'Heads140Offline' in name for name in names),'test/dependency classes in production'
        assert 'data/slavicmyths/structure/port_empty.nbt' not in names
    report={'scope':'CURRENT_SOURCE_AND_PRODUCTION_JAR; historical port acceptance not asserted','version':version,'jar':str(jar.resolve()),'sha256':hashlib.sha256(jar.read_bytes()).hexdigest(),'resources':count,'processed_resources':processed_count,'declared_transforms':transformed,'json':json_count,'png':png_count,'models':model_count,'java21_classes':len(classes),'runtime_launches':'NOT_TRACKED_BY_STATIC_CHECK','runtime':'NOT_ASSESSED_BY_RESOURCE_CHECK; see actual QA logs'}
    out=R/'build/current-resources.json';out.write_text(json.dumps(report,indent=2)+'\n')
    print('PASS current NeoForge resources:',json.dumps(report))
if __name__=='__main__':main()
