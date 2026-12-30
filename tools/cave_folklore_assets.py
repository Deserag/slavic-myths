"""Original UV atlases and loot for the three cave folklore creatures; no existing art is edited."""
from pathlib import Path
from PIL import Image, ImageDraw
import argparse
import io
import json

ROOT=Path(__file__).resolve().parents[1]
RES=ROOT/'src/main/resources'
PALETTES={
 'shubin':[(162,145,116),(70,48,36),(103,83,60),(93,58,50),(112,118,119),(181,187,178),(154,119,61),(77,79,75),(179,134,64),(235,185,88),(137,111,75),(35,30,27)],
 'zlyden':[(147,145,103),(75,81,53),(125,111,78),(82,64,68),(105,103,84),(197,183,130),(126,103,59),(47,46,34),(128,121,68),(222,206,113),(139,118,79),(32,30,24)],
 'skarbnik':[(91,98,93),(67,75,72),(111,114,102),(58,67,65),(99,108,109),(190,193,166),(178,139,65),(77,86,83),(176,139,70),(242,195,96),(115,105,73),(31,39,39)]}


def atlas(kind):
    image=Image.new('RGBA',(256,256),(38,37,32,255));draw=ImageDraw.Draw(image)
    for mat,color in enumerate(PALETTES[kind]):
        ox=mat%4*64;oy=mat//4*64
        def shade(delta):return tuple(max(0,min(255,c+delta)) for c in color)+(255,)
        draw.rectangle((ox,oy,ox+63,oy+63),fill=shade(0))
        if mat==9:continue
        if mat in (0,4,5,6):
            for x in range(0,64,8):draw.rectangle((ox+x,oy,ox+x+1,oy+63),fill=shade(9 if x%16==0 else -8))
            for y in range(6,64,16):draw.line((ox,oy+y,ox+63,oy+y),fill=shade(-9))
        elif mat in (7,8):
            for y in range(0,64,9):
                draw.line((ox,oy+y,ox+63,oy+y),fill=shade(-16))
                for x in range((y//9%2)*5,64,12):draw.line((ox+x,oy+y,ox+x,oy+min(63,y+8)),fill=shade(-12))
            if mat==8:
                for x in range(4,64,15):
                    for y in range(2,64,13):draw.line((ox+x,oy+y,ox+min(63,x+5),oy+min(63,y+4)),fill=shade(28),width=2)
        elif mat==2:
            for y in range(0,64,5):
                for x in range((y//5%2)*3,64,6):
                    draw.line((ox+x,oy+y,ox+min(63,x+2),oy+min(63,y+3)),fill=shade(13),width=1)
                    draw.point((ox+min(63,x+3),oy+min(63,y+1)),fill=shade(-12))
        else:
            for x in range(0,64,8):draw.line((ox+x,oy,ox+x,oy+63),fill=shade(-10))
            for y in range(3,64,8):
                for x in range((y//8%2)*4,64,8):draw.rectangle((ox+x,oy+y,ox+min(63,x+2),oy+min(63,y+1)),fill=shade(12))
    out=io.BytesIO();image.save(out,format='PNG');return out.getvalue()


def pool(item,minimum,maximum,chance=None,looting=False):
    entry={'type':'minecraft:item','name':item,'functions':[{'function':'minecraft:set_count','count':{'type':'minecraft:uniform','min':minimum,'max':maximum}}]}
    if looting:entry['functions'].append({'function':'minecraft:enchanted_count_increase','enchantment':'minecraft:looting','count':{'type':'minecraft:uniform','min':0,'max':1}})
    value={'rolls':1,'entries':[entry]}
    if chance is not None:value['conditions']=[{'condition':'minecraft:killed_by_player'},{'condition':'minecraft:random_chance','chance':chance}]
    return value


def files():
    loot={
      'shubin':[pool('minecraft:coal',3,7,looting=True),pool('minecraft:iron_nugget',1,3),pool('minecraft:flint',1,1,.2),pool('minecraft:diamond',1,1,.005)],
      'zlyden':[pool('minecraft:string',1,3,looting=True),pool('slavicmyths:linen_thread',1,1,.25),pool('minecraft:gold_nugget',1,1,.1),pool('minecraft:diamond',1,1,.0025)],
      'skarbnik':[pool('minecraft:raw_iron',2,4,looting=True),pool('minecraft:iron_nugget',2,4),pool('minecraft:amethyst_shard',1,2,.25),pool('minecraft:emerald',1,1,.03),pool('minecraft:diamond',1,1,.02)]}
    result={}
    for kind in PALETTES:
        result[f'assets/slavicmyths/textures/entity/cave_folklore/{kind}.png']=atlas(kind)
        result[f'assets/slavicmyths/models/item/{kind}_spawn_egg.json']=(json.dumps({'parent':'minecraft:item/template_spawn_egg'},indent=2)+'\n').encode()
        result[f'data/slavicmyths/loot_table/entities/{kind}.json']=(json.dumps({'type':'minecraft:entity','pools':loot[kind]},indent=2)+'\n').encode()
        result[f'data/slavicmyths/tales/{kind}.json']=(json.dumps({'part':'creatures','chapter':'depths','section':'inhabitants','title':f'tales.entry.{kind}.title','icon':f'slavicmyths:{kind}_spawn_egg','initial':0,'subjects':[f'entity/slavicmyths:{kind}'],'advancements':[],'links':[]},indent=2)+'\n').encode()
    return result


def atlas_pixels(data):
    # PNG encoders can produce different compressed streams for the same atlas.
    with Image.open(io.BytesIO(data), formats=["PNG"]) as image:
        if image.mode != "RGBA" or image.size != (256, 256) or image.n_frames != 1:
            raise ValueError("Expected a single 256x256 RGBA cave atlas")
        return image.tobytes()


def main():
    parser=argparse.ArgumentParser();parser.add_argument('--write',action='store_true');args=parser.parse_args()
    for relative,data in files().items():
        path=RES/relative
        if args.write:path.parent.mkdir(parents=True,exist_ok=True);path.write_bytes(data)
        else:
            actual=path.read_bytes()
            if path.suffix=='.json':actual=actual.replace(b'\r\n',b'\n')
            if path.suffix=='.png':
                actual,data=atlas_pixels(actual),atlas_pixels(data)
            if actual!=data:
                raise AssertionError('Asset differs from authoring source: '+relative)
    for locale in ('ru_ru','en_us'):
        lang=json.loads((RES/f'assets/slavicmyths/lang/{locale}.json').read_text(encoding='utf-8'))
        for kind in PALETTES:
            for key in (f'entity.slavicmyths.{kind}',f'item.slavicmyths.{kind}_spawn_egg',f'tales.entry.{kind}.title',
                        *(f'tales.entry.{kind}.{stage}' for stage in ('rumor','discovered','studied','verified'))):
                assert lang.get(key),'Missing translation: '+locale+'/'+key
        assert lang.get('message.slavicmyths.skarbnik.warning'),'Missing mining warning'
    for tag in ('nature_spirit','trait_bloodless','village_hostiles'):
        values=json.loads((RES/f'data/slavicmyths/tags/entity_type/{tag}.json').read_text())['values']
        assert all('slavicmyths:'+kind in values for kind in PALETTES),'Missing spirit tag: '+tag
    catalog=(RES/'assets/slavicmyths/creative_catalog.tsv').read_text(encoding='utf-8')
    entries=[row.split('\t')[0] for row in catalog.splitlines()]
    for kind in PALETTES:assert entries.count(kind+'_spawn_egg')==1,'Missing/duplicate creative egg: '+kind
    print('PASS cave folklore assets: three distinct 256px atlases, independent loot tables, eggs and tale entries')


if __name__=='__main__':main()
