"""Render exact native model/UV exports; this is not a game screenshot."""
import json
from pathlib import Path
from PIL import Image,ImageDraw
from native_pose_preview_56 import draw

ROOT=Path(__file__).resolve().parents[1]
OUT=ROOT/'qa/output/cave-folklore'
def main():
    data=json.loads((OUT/'native-models.json').read_text())
    sheet=Image.new('RGB',(1400,430),'#202b30')
    for i,key in enumerate(['shubin','zlyden','skarbnik','skarbnik_exposed']):
        faces=data[key]
        if key=='zlyden':
            faces=[[[x*.75,24+(y-24)*.75,z*.75,u,v] for x,y,z,u,v in face] for face in faces]
        texture=Image.open(ROOT/('src/main/resources/assets/slavicmyths/textures/entity/cave_folklore/'+key.replace('_exposed','')+'.png')).convert('RGB')
        panel=draw(faces,texture,0,size=(400,430),scale=7,center_y=175).crop((40,0,390,430))
        sheet.paste(panel,(i*350,0))
        ImageDraw.Draw(sheet).text((i*350+12,12),key,fill='white')
    ImageDraw.Draw(sheet).text((12,408),'EXACT NATIVE MESH + UV / SOURCE PROJECTION, NOT A GAME SCREENSHOT',fill='white')
    sheet.save(OUT/'models-preview.png')
    print('PASS native source projection: qa/output/cave-folklore/models-preview.png')
if __name__=='__main__':main()
