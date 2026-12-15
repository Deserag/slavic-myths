"""Import the owner's labelled trial-rune sheet without redrawing the approved art.
Run: python tools/import_trial_rune_reference.py [path-to-approved-sheet]
The checked-in source and coordinate manifest make the extraction reproducible.
"""
from pathlib import Path
import hashlib, json, shutil, sys
import numpy as np
from PIL import Image, ImageDraw
from scipy import ndimage
ROOT=Path(__file__).resolve().parents[1]
MEDIA=ROOT/'docs/media/trial-runes-20261205'
SOURCE=MEDIA/'approved-labelled-reference.png'
OUT=ROOT/'src/main/resources/assets/slavicmyths/textures/item'
# Stable ID, name printed on the owner's sheet, extraction window (not label order inferred from rarity).
ROWS=[
 [('health','Здоровья',(289,18,465,183)),('guard','Защиты',(543,17,720,164)),('might','Силы',(787,17,963,184)),('recovery','Восстановления',(1047,16,1218,167)),('tempering','Закалки',(1311,17,1488,184))],
 [('vitality','Живучести',(248,245,406,400)),('blood','Кровавого лезвия',(438,246,586,399)),('fire','Пламенного сердца',(614,244,769,400)),('ice','Ледяного сердца',(794,243,947,400)),('toxin','Токсичности',(970,244,1130,399)),('mor','Моровой силы',(1160,243,1324,400)),('focus','Сосредоточения',(1347,243,1507,400))],
 [('laceration','Рассечения',(197,498,339,648)),('frostbite','Обморожения',(341,498,488,649)),('poison','Отравления',(490,498,631,647)),('stagger','Сокрушения',(635,498,781,648)),('thunder','Грозового удара',(782,498,930,648)),('ignition','Воспламенения',(932,498,1083,648)),('mastery','Мастерства',(1086,498,1230,648)),('fortress','Крепости',(1231,498,1374,648)),('steel','Стального тела',(1375,498,1520,648))],
 [('echo','Эха удара',(251,737,425,918)),('titan','Титана',(433,737,604,918)),('bastion','Неприступности',(606,737,780,918)),('elements','Повелителя стихий',(790,737,965,918)),('time','Искажения времени',(969,737,1142,918)),('doom','Неизбежной смерти',(1146,737,1326,918)),('immortal','Бессмертия',(1329,737,1520,918))]
]
def extract(sheet, box):
 im=sheet.crop(box).convert('RGB'); rgb=np.asarray(im).astype(float)
 # The smooth panel background is estimated independently on every scanline.
 # Only the connected rune silhouette is retained, excluding disconnected label fragments.
 background=np.median(np.concatenate([rgb[:,:3],rgb[:,-3:]],axis=1),axis=1)[:,None,:]
 distance=np.max(np.abs(rgb-background),axis=2)
 mask=distance>20
 labels,count=ndimage.label(mask)
 sizes=np.bincount(labels.ravel());sizes[0]=0
 component=labels==int(sizes.argmax())
 component=ndimage.binary_fill_holes(component)
 # Antialias fringe belongs only to the same silhouette; no panel rectangle survives.
 fringe=ndimage.binary_dilation(component,iterations=1)&(distance>9)
 alpha=np.where(component,255,np.where(fringe,np.clip((distance-9)/11*255,0,255),0)).astype('uint8')
 rgba=Image.fromarray(np.dstack([rgb.astype('uint8'),alpha]))
 rgba=rgba.crop(rgba.getbbox())
 rgba.thumbnail((30,30),Image.Resampling.NEAREST)
 result=Image.new('RGBA',(32,32));result.alpha_composite(rgba,((32-rgba.width)//2,(32-rgba.height)//2))
 return result

def historical_preview():
 MEDIA.mkdir(parents=True,exist_ok=True)
 if len(sys.argv)>1:
  candidate=Path(sys.argv[1])
  if candidate.resolve()!=SOURCE.resolve():shutil.copyfile(candidate,SOURCE)
 sheet=Image.open(SOURCE).convert('RGB');assert sheet.size==(1536,1024)
 manifest={'source':'approved-labelled-reference.png','source_sha256':hashlib.sha256(SOURCE.read_bytes()).hexdigest(),'size':[32,32],'runes':[]}
 preview=Image.new('RGB',(9*152,4*178),'#25252a');draw=ImageDraw.Draw(preview)
 for row,entries in enumerate(ROWS):
  for col,(suffix,label,box) in enumerate(entries):
   name='rune_trial_'+suffix;icon=extract(sheet,box);path=MEDIA/'historical-extraction'/(name+'.png');path.parent.mkdir(parents=True,exist_ok=True);icon.save(path)
   manifest['runes'].append({'id':name,'reference_label':'Руна '+label,'crop':box,'sha256':hashlib.sha256(path.read_bytes()).hexdigest()})
   x=col*152;y=row*178;preview.paste(icon.resize((128,128),Image.Resampling.NEAREST),(x+12,y+4),icon.resize((128,128),Image.Resampling.NEAREST));draw.text((x+4,y+139),suffix,fill='white')
 (MEDIA/'mapping.json').write_text(json.dumps(manifest,ensure_ascii=False,indent=2)+'\n',encoding='utf-8');preview.save(MEDIA/'import-preview.png')
 assert len(manifest['runes'])==28
 print('Imported all 28 approved rune sprites as transparent 32x32 PNG.')
def main():
 if len(sys.argv)>1:
  raise SystemExit('G13 uses approved master PNGs; historical references cannot overwrite production.')
 masters=ROOT/'tools/rune-art-g13'
 for entries in ROWS:
  for suffix,_,_ in entries:
   name='rune_trial_'+suffix+'.png'
   shutil.copyfile(masters/name,OUT/name)
 print('Restored 28 approved G13 master textures.')
if __name__=='__main__':main()
