from PIL import Image, ImageDraw, ImageFont
from pathlib import Path
P=Path('work/intermediate-armor-reference-v1');P.mkdir(exist_ok=True)
# Dark outline, shadow, main, light, trim, accent, fabric. All original palettes.
SETS={
 'north_hunter':('#172731','#354b5a','#708e9b','#bfd6db','#e2dfb9','#78d1de','#635a4c'),
 'volkolak':('#241d1c','#493b36','#806356','#bca28b','#e6ceaa','#c3a451','#453c43'),
 'fire_serpent':('#29191c','#652e28','#a84929','#e78843','#eeb858','#ffe07a','#4c242a'),
 'hearth_guardian':('#241e1b','#48403b','#786251','#b18361','#d8a061','#f6bc75','#373331'),
 'podvey':('#1c3038','#3d5a60','#658785','#a3c4b8','#d9dfbd','#8ce2d2','#344d55')}
# Different physical silhouettes: open fur hood, pointed beast mask, crested scale helm,
# round copper kettle, winged wind cowl. Each has its own shoulder and leg construction.
HEAD=[[(6,8),(10,4),(22,4),(26,8),(27,20),(23,25),(19,25),(19,17),(13,17),(13,25),(9,25),(5,20)],[(5,4),(11,8),(14,6),(18,6),(21,8),(27,4),(27,18),(22,25),(16,28),(10,25),(5,18)],[(8,7),(14,7),(16,2),(19,7),(24,7),(27,12),(25,23),(21,27),(18,25),(18,18),(14,18),(14,25),(11,27),(7,23),(5,12)],[(8,6),(12,4),(20,4),(24,6),(27,13),(27,20),(22,24),(20,21),(12,21),(10,24),(5,20),(5,13)],[(3,6),(10,9),(12,4),(20,4),(22,9),(29,6),(25,14),(25,23),(20,26),(18,16),(14,16),(12,26),(7,23),(7,14)]]
CHEST=[[(4,9),(12,5),(16,9),(20,5),(28,9),(29,16),(23,19),(23,28),(9,28),(9,19),(3,16)],[(3,6),(10,7),(12,10),(20,10),(22,7),(29,6),(29,16),(24,20),(22,28),(10,28),(8,20),(3,16)],[(2,11),(7,5),(12,7),(16,10),(20,7),(25,5),(30,11),(27,20),(23,18),(22,28),(10,28),(9,18),(5,20)],[(4,8),(11,5),(14,8),(18,8),(21,5),(28,8),(30,14),(25,19),(24,27),(8,27),(7,19),(2,14)],[(2,6),(11,8),(14,5),(18,5),(21,8),(30,6),(27,16),(23,21),(25,28),(7,28),(9,21),(5,16)]]
LEGS=[[(6,5),(26,5),(25,17),(23,28),(17,28),(16,15),(15,15),(15,28),(9,28),(7,17)],[(6,5),(26,5),(26,15),(24,20),(23,28),(17,27),(16,15),(15,27),(9,28),(8,20),(6,15)],[(5,5),(27,5),(24,17),(25,22),(22,29),(17,28),(16,15),(15,28),(10,29),(7,22),(8,17)],[(6,5),(26,5),(26,13),(23,16),(24,28),(17,28),(16,16),(15,28),(8,28),(9,16),(6,13)],[(6,5),(26,5),(24,13),(27,18),(22,28),(17,25),(16,15),(15,25),(10,28),(5,18),(8,13)]]
BOOT=[[(6,5),(13,5),(14,22),(16,24),(16,28),(3,28),(3,23),(6,20)],[(5,6),(13,4),(14,21),(16,23),(16,28),(2,28),(3,23),(5,20)],[(7,4),(13,6),(14,20),(16,23),(15,28),(2,28),(3,23),(6,19)],[(5,6),(14,6),(14,21),(16,23),(16,28),(2,28),(2,23),(5,21)],[(7,4),(14,7),(12,19),(16,23),(14,28),(2,27),(3,23),(7,20)]]

def motif(d,x,y,w,h,k,p):
 o,s,m,l,t,a,f=p
 # localized material patterns, not random noise
 if k==0:
  for yy in range(y+1,y+h-1,4):
   d.line((x+1,yy,x+w-2,yy),fill=s);d.line((x+1,yy+1,x+w-3,yy+1),fill=l)
   if w>5:d.point((x+w//2,yy),fill=a)
 elif k==1:
  for xx in range(x+1,x+w-1,3):
   d.line((xx,y+1,xx,y+h-2),fill=s);d.point((xx+1,y+2),fill=t)
  if w>5:d.line((x+1,y+h-3,x+w-2,y+2),fill=l)
 elif k==2:
  for yy in range(y+1,y+h-1,3):
   for xx in range(x+1+(yy%2),x+w-1,4):
    d.line((xx,yy,min(xx+2,x+w-2),yy),fill=l);d.point((xx,min(yy+1,y+h-2)),fill=s)
 elif k==3:
  d.rectangle((x+1,y+1,x+w-2,y+h-2),outline=t)
  if w>5 and h>5:
   cx=x+w//2;cy=y+h//2;d.polygon([(cx,cy-2),(cx+2,cy),(cx,cy+2),(cx-2,cy)],fill=a);d.point((cx,cy),fill=o)
 else:
  for yy in range(y+1,y+h-1,4):
   d.line((x+1,yy,x+w-2,min(yy+2,y+h-2)),fill=t);d.point((x+w-2,yy),fill=a)

def icon(k,p,part):
 o,s,m,l,t,a,f=p;im=Image.new('RGBA',(32,32));d=ImageDraw.Draw(im)
 shape=[HEAD[k],CHEST[k],LEGS[k],BOOT[k]][part]
 shapes=[shape] if part!=3 else [shape,[(32-x,y) for x,y in shape]]
 for poly in shapes:d.polygon(poly,fill=m,outline=o,width=2)
 mask=im.getchannel('A');detail=Image.new('RGBA',(32,32));q=ImageDraw.Draw(detail)
 if part==0:
  q.polygon([(7,10),(11,6),(21,6),(25,10),(24,14),(8,14)],fill=l);q.rectangle((10,15,21,17),fill=o);q.line((9,13,22,13),fill=t,width=2)
  if k==1:q.polygon([(9,17),(13,18),(16,23),(19,18),(23,17),(20,24),(16,27),(12,24)],fill=s);q.point((11,15),fill=a);q.point((20,15),fill=a)
  elif k==2:q.line((16,4,16,12),fill=a,width=2);motif(q,7,18,6,6,k,p);motif(q,19,18,6,6,k,p)
  else:q.rectangle((12,18,19,27),fill=(0,0,0,0));q.line((8,19,10,23),fill=t);q.line((23,19,21,23),fill=t)
 elif part==1:
  q.polygon([(5,10),(11,7),(13,11),(9,17),(4,16)],fill=l);q.polygon([(27,10),(21,7),(19,11),(23,17),(28,16)],fill=s)
  q.rectangle((10,12,21,25),fill=f);motif(q,10,12,12,13,k,p);q.line((10,25,21,25),fill=t,width=2);q.rectangle((14,24,17,26),fill=a)
  if k in (0,1):q.line((6,11,11,10,14,13,18,13,21,10,26,11),fill=t,width=2)
  if k==4:q.line((6,10,12,13,16,12,20,13,26,10),fill=a,width=2)
 elif part==2:
  q.rectangle((7,6,24,9),fill=f);q.rectangle((14,6,17,9),fill=t);motif(q,8,11,7,15,k,p);motif(q,17,11,7,15,k,p);q.line((10,26,14,26),fill=l);q.line((18,26,22,26),fill=l)
 else:
  for dx in (0,15):
   q.rectangle((6+dx,7,12+dx,10),fill=t);motif(q,5+dx,11,9,13,k,p);q.line((4+dx,25,14+dx,25),fill=l,width=2)
 detail.putalpha(Image.composite(detail.getchannel('A'),Image.new('L',(32,32)),mask));im.alpha_composite(detail)
 if part==0 and k!=1:
  d=ImageDraw.Draw(im);d.rectangle((13,18,18,27),fill=(0,0,0,0))
 return im

def face(w,h,k,p,kind):
 o,s,m,l,t,a,f=p;im=Image.new('RGBA',(w,h));d=ImageDraw.Draw(im)
 d.rectangle((0,0,w-1,h-1),fill=m);d.line((0,0,w-1,0),fill=l);d.line((0,0,0,h-1),fill=s);d.line((w-1,0,w-1,h-1),fill=o);d.line((0,h-1,w-1,h-1),fill=s)
 if w>=4 and h>=4:motif(d,0,0,w,h,k,p)
 if kind=='headfront':
  if k==1:d.rectangle((1,3,2,4),fill=o);d.rectangle((5,3,6,4),fill=o);d.point((2,3),fill=a);d.point((5,3),fill=a);d.rectangle((3,5,4,6),fill=s)
  else:d.rectangle((2,3,5,7),fill=(0,0,0,0));d.line((1,2,6,2),fill=t)
 elif kind=='chestfront':d.line((1,1,w-2,1),fill=t);d.line((w//2,2,w//2,8),fill=a);d.line((0,h-2,w-1,h-2),fill=t)
 elif kind=='arm':d.rectangle((0,7,w-1,h-1),fill=(0,0,0,0));d.line((0,6,w-1,6),fill=t)
 elif kind=='boot':d.rectangle((0,0,w-1,6),fill=(0,0,0,0));d.line((0,7,w-1,7),fill=t)
 elif kind=='leg':d.rectangle((0,10,w-1,h-1),fill=(0,0,0,0));d.line((0,0,w-1,0),fill=t)
 elif kind=='belt':d.rectangle((0,4,w-1,h-1),fill=(0,0,0,0));d.line((0,2,w-1,2),fill=t)
 return im

def cube(atlas,x,y,w,h,z,k,p,kind):
 for xx,yy,fw,fh,name in [(x+z,y,w,z,'top'),(x+z+w,y,w,z,'bottom'),(x,y+z,z,h,'side'),(x+z,y+z,w,h,'front'),(x+z+w,y+z,z,h,'side'),(x+2*z+w,y+z,w,h,'back')]:
  if name in ('top','bottom') and ((name=='top' and kind=='boot') or (name=='bottom' and kind in ('arm','leg','belt'))):continue
  tag={'head':'headfront' if name=='front' else 'plain','chest':'chestfront' if name=='front' else 'plain'}.get(kind,kind)
  if name in ('top','bottom'):tag='plain'
  atlas.paste(face(fw,fh,k,p,tag),(xx,yy))

def layers(k,p):
 a=Image.new('RGBA',(64,32));b=a.copy()
 cube(a,0,0,8,8,8,k,p,'head');cube(a,16,16,8,12,4,k,p,'chest');cube(a,40,16,4,12,4,k,p,'arm');cube(a,0,16,4,12,4,k,p,'boot')
 cube(b,16,16,8,12,4,k,p,'belt');cube(b,0,16,4,12,4,k,p,'leg');return a,b

def figure(a,b,back=False):
 im=Image.new('RGBA',(16,32));d=ImageDraw.Draw(im);skin='#b18469';d.rectangle((4,0,11,7),fill=skin);d.rectangle((0,8,15,19),fill='#444750');d.rectangle((4,20,11,31),fill='#414550')
 def paste(i,box,xy,flip=False):
  f=i.crop(box);im.alpha_composite(f.transpose(Image.Transpose.FLIP_LEFT_RIGHT) if flip else f,xy)
 hx=24 if back else 8;cx=32 if back else 20;ax=52 if back else 44;lx=12 if back else 4
 paste(a,(hx,8,hx+8,16),(4,0));paste(a,(cx,20,cx+8,32),(4,8));paste(b,(cx,20,cx+8,32),(4,8))
 for x,flip in [(0,False),(12,True)]:paste(a,(ax,20,ax+4,32),(x,8),flip)
 for x,flip in [(4,False),(8,True)]:paste(b,(lx,20,lx+4,32),(x,20),flip);paste(a,(lx,20,lx+4,32),(x,20),flip)
 return im
sheet=Image.new('RGB',(800,5*164+40),'#24292e');sd=ImageDraw.Draw(sheet);font=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',16)
sd.text((24,12),'SLAVIC MYTHS  /  INTERMEDIATE ARMOR  /  ORIGINAL PIXEL STUDIES',font=font,fill='#e5e9ec')
for k,(name,p) in enumerate(SETS.items()):
 y=40+k*164;sd.rectangle((12,y,788,y+154),fill='#333b43');sd.text((24,y+9),name.replace('_',' ').upper(),font=font,fill='#e9e9df')
 for i,part in enumerate(('helmet','chestplate','leggings','boots')):
  im=icon(k,p,i);im.save(P/f'{name}_{part}.png');im=im.resize((96,96),Image.Resampling.NEAREST);sheet.paste(im,(24+i*111,y+40),im)
 a,b=layers(k,p);a.save(P/f'{name}_layer_1.png');b.save(P/f'{name}_layer_2.png')
 for j,back in enumerate((False,True)):
  f=figure(a,b,back).resize((56,112),Image.Resampling.NEAREST);sheet.paste(f,(577+j*97,y+28),f)
sheet.save(P/'contact.png')
