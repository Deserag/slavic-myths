"""Verify all staged or activated intermediate armor resources, without a Minecraft client."""
from pathlib import Path
from collections import Counter
import json
from PIL import Image

ROOT=Path(__file__).resolve().parents[2]
LIVE=ROOT/'src/main/resources'
DRAFT=ROOT/'docs/design/intermediate-armor/resources'
if not DRAFT.exists(): # local working copy
    DRAFT=Path(__file__).resolve().parent/'pending'
    LIVE=Path(__file__).resolve().parent/'src/main/resources'
R=LIVE if (LIVE/'data/slavicmyths/recipe/north_hunter_helmet.json').exists() else DRAFT
SLOTS=('helmet','chestplate','leggings','boots')
BUDGETS={
 'north_hunter':{'winter_steel_ingot':6,'gluheya_frost_shard':1,'wolverine_frost_fang':1,'auka_frost_core':1},
 'volkolak':{'klyk_volkolaka':6,'nochnoy_kogot':2},
 'fire_serpent':{'pylayuschaya_cheshuya':6,'ognennoe_pero':2},
 'hearth_guardian':{'ovinnaya_zola':8,'iskra_ovinnika':2},
 'podvey':{'uzel_podveya':4,'vihrevaya_nit':2},
}
def read(p):return json.loads((R/p).read_text())
def texture(p,size):
    with Image.open(R/p) as im:
        assert im.mode=='RGBA' and im.size==size,p
        assert im.getchannel('A').getextrema()==(0,255),p
        assert len(im.getcolors(4096))>=5,p
for kind,budget in BUDGETS.items():
    tally=Counter()
    for slot in SLOTS:
        key=f'{kind}_{slot}'
        recipe=read(f'data/slavicmyths/recipe/{key}.json')
        assert recipe['type']=='slavicmyths:armorer_shapeless'
        assert recipe['copy_components'] is True
        assert recipe['result']=={'id':f'slavicmyths:{key}','count':1}
        ingredients=[x['item'] for x in recipe['ingredients']]
        assert ingredients[0]==f'minecraft:iron_{slot}'
        assert len(ingredients)<=16
        assert all(x.startswith('slavicmyths:') for x in ingredients[1:])
        tally.update(x.split(':')[1] for x in ingredients[1:])
        model=read(f'assets/slavicmyths/models/item/{key}.json')
        assert model['textures']['layer0']==f'slavicmyths:item/{key}'
        texture(f'assets/slavicmyths/textures/item/{key}.png',(32,32))
        for lang in ('ru_ru','en_us'):
            loc=read(f'assets/slavicmyths_hunt_armor/lang/{lang}.json')
            assert loc[f'item.slavicmyths.{key}']
            assert loc[f'armor.slavicmyths.hunt.{kind}.set']
            assert loc['armor.slavicmyths.hunt.craft']
    assert tally==budget,(kind,tally,budget)
    for layer in (1,2):
        texture(f'assets/slavicmyths/textures/models/armor/{kind}_armor_layer_{layer}.png',(64,32))
print('Hunt armor resource checks PASS: 20 recipes, 20 icons, 10 UV atlases, both locales; '+('active' if R==LIVE else 'draft')+' resources.')
