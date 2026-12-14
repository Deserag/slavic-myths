// Rebuild the 18 approved inventory sprites and their variable-depth held geometry.
import fs from 'node:fs';
const abc="ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/";
function dec(s){let out=[],n=0,b=0;for(let ch of s){if(ch==="=")break;let x=abc.indexOf(ch);if(x<0)continue;b=(b<<6)|x;n+=6;if(n>=8){n-=8;out.push((b>>n)&255)}}return out}
function b64(a){let s="";for(let i=0;i<a.length;i+=3){let x=(a[i]<<16)|((a[i+1]||0)<<8)|(a[i+2]||0);s+=abc[(x>>18)&63]+abc[(x>>12)&63]+(i+1<a.length?abc[(x>>6)&63]:"=")+(i+2<a.length?abc[x&63]:"=")}return s}
function unpack(s){let a=dec(s),o=[];for(let i=0;i<a.length;){let f=a[i++];for(let j=0;j<8&&i<a.length;j++){if(f&(1<<j)){let v=a[i++]*256+a[i++],len=(v>>12)+3,off=v&4095;if(!off||off>o.length)throw Error("bad offset");for(let k=0;k<len;k++)o.push(o[o.length-off]);}else o.push(a[i++]);}}if(o.length!==557)throw Error("bad size "+o.length);return {pal:[0,0,0,...o.slice(0,45)],pix:o.slice(45).flatMap(x=>[x>>4,x&15])}}
const u32=n=>[(n>>>24)&255,(n>>>16)&255,(n>>>8)&255,n&255];
function crc(a){let n=0xffffffff;for(let x of a){n^=x;for(let i=0;i<8;i++)n=(n>>>1)^((n&1)?0xedb88320:0)}return (n^0xffffffff)>>>0}
function chunk(t,d){let a=[...t].map(c=>c.charCodeAt(0)).concat(d);return [...u32(d.length),...a,...u32(crc(a))]}
function png(pal,pix){let raw=[];for(let y=0;y<32;y++){raw.push(0);for(let x=0;x<32;x+=2)raw.push(pix[y*32+x]*16+pix[y*32+x+1]);}let n=raw.length,aa=1,bb=0;for(let x of raw){aa=(aa+x)%65521;bb=(bb+aa)%65521}let z=[0x78,0x01,1,n&255,n>>8,(~n)&255,((~n)>>8)&255,...raw,...u32((bb<<16)|aa)];return b64([137,80,78,71,13,10,26,10,...chunk("IHDR",[...u32(32),...u32(32),4,3,0,0,0]),...chunk("PLTE",pal),...chunk("tRNS",[0]),...chunk("IDAT",z),...chunk("IEND",[])])}
const round=x=>Math.round(x*10000)/10000;
function buildModel(id,src,sp){
 let [type,gx,gy,angle,target,maxDepth]=sp;
 const mask=src.pix.map((v,i)=>v>0&&(type!=="bracer"||i%32<16));
 const at=(x,y)=>x>=0&&y>=0&&x<32&&y<32&&mask[y*32+x];
 // Every item has a physical contact point: nearest opaque pixel to the selected grip.
 let nearest=null;
 for(let y=0;y<32;y++)for(let x=0;x<32;x++)if(at(x,y)){
  let d=(x+.5-gx)**2+(y+.5-gy)**2;if(nearest===null||d<nearest.d)nearest={x:x+.5,y:y+.5,d};
 }
 if(!nearest)throw Error(id);gx=nearest.x;gy=nearest.y;
 const c=Math.cos(angle*Math.PI/180),s=Math.sin(angle*Math.PI/180);
 const rot=(x,y)=>{let a=x-gx,b=gy-y;return [a*c-b*s,a*s+b*c]};
 let minX=Infinity,minY=Infinity,maxX=-Infinity,maxY=-Infinity;
 for(let y=0;y<32;y++)for(let x=0;x<32;x++)if(at(x,y))for(let dy=0;dy<=1;dy++)for(let dx=0;dx<=1;dx++){
  let [u,v]=rot(x+dx,y+dy);minX=Math.min(minX,u);maxX=Math.max(maxX,u);minY=Math.min(minY,v);maxY=Math.max(maxY,v);
 }
 let unit=target/Math.max(maxX-minX,maxY-minY);
 const depth=new Array(1024).fill(0);
 // A stepped, nonuniform cross section: edge bevel, solid core, thick grip and relic body.
 for(let y=0;y<32;y++)for(let x=0;x<32;x++)if(at(x,y)){
  let d=4;
  for(let dy=-3;dy<=3;dy++)for(let dx=-3;dx<=3;dx++)if(!at(x+dx,y+dy))d=Math.min(d,Math.abs(dx)+Math.abs(dy));
  let f=d===1?.49:d===2?.76:1;
  let grip=Math.hypot(x+.5-gx,y+.5-gy);
  if(grip<2.1)f=Math.max(f,.9);
  if(type==="sword"&&grip>8)f*=.79;
  if((type==="staff"||type==="scythe"||type==="wing_blade"||type==="quill")&&grip<7)f=Math.max(f,.82);
  depth[y*32+x]=round(maxDepth*f);
 }
 const get=(x,y)=>x>=0&&y>=0&&x<32&&y<32?depth[y*32+x]:0;
 let els=[];
 const face=uv=>({texture:"#surface",uv:uv.map(round)});
 for(let y=0;y<32;y++){
  for(let x=0;x<32;){
   let d=get(x,y);if(!d){x++;continue}
   let up=get(x,y-1)<d,down=get(x,y+1)<d,start=x;
   while(x+1<32&&get(x+1,y)===d&&(get(x+1,y-1)<d)===up&&(get(x+1,y+1)<d)===down)x++;
   let end=x+1,u0=start/2,u1=end/2,v0=y/2,v1=(y+1)/2;
   let faces={north:face([u1,v0,u0,v1]),south:face([u0,v0,u1,v1])};
   if(get(start-1,y)<d)faces.west=face([u0+.04,v0+.04,u0+.46,v1-.04]);
   if(get(end,y)<d)faces.east=face([u1-.46,v0+.04,u1-.04,v1-.04]);
   if(up)faces.up=face([u0,v0+.04,u1,v1-.04]);
   if(down)faces.down=face([u0,v0+.04,u1,v1-.04]);
   let e={from:[8+(start-gx)*unit,8+(gy-y-1)*unit,8-d/2].map(round),to:[8+(end-gx)*unit,8+(gy-y)*unit,8+d/2].map(round),faces};
   if(angle)e.rotation={origin:[8,8,8],axis:"z",angle,rescale:false};
   if(e.from.some(v=>v< -16)||e.to.some(v=>v>32))throw Error("element bounds "+id);
   els.push(e);x=end;
  }
 }
 const long=["sword","staff","scythe","wing_blade","quill","chain"].includes(type),glove=["gauntlet","bracer"].includes(type),book=type==="book"||type==="open_book";
 const pose=(r,t,k)=>({rotation:r,translation:t,scale:[k,k,k]});
 const display={
  thirdperson_righthand:pose(long?[0,-90,0]:glove?[0,-90,-10]:book?[28,-10,-8]:[12,-20,0],long?[0,2.5,0]:[0,1.4,0],1),
  thirdperson_lefthand:pose(long?[0,90,0]:glove?[0,90,10]:book?[28,10,8]:[12,20,0],long?[0,2.5,0]:[0,1.4,0],1),
  firstperson_righthand:pose(long?[0,-90,7]:glove?[0,-65,-12]:book?[32,-25,-7]:[10,-30,0],long?[1,2.5,0]:[1,2,0],long?.82:.94),
  firstperson_lefthand:pose(long?[0,90,-7]:glove?[0,65,12]:book?[32,25,7]:[10,30,0],long?[1,2.5,0]:[1,2,0],long?.82:.94),
  ground:pose([0,0,0],[0,3,0],.4),fixed:pose([0,180,0],[0,0,0],.7)
 };
 let texture="slavicmyths:item/"+id;
 const held={gui_light:"front",textures:{surface:texture,particle:texture},elements:els,display};
 const root={loader:"neoforge:separate_transforms",base:{parent:"slavicmyths:item/"+id+"_held"},perspectives:{gui:{parent:"minecraft:item/generated",textures:{layer0:texture}}},textures:{particle:texture}};
 if(type==="ring")root.overrides=["dagger","sword","hammer","axe","spear","staff"].map((n,i)=>({predicate:{"slavicmyths:academy_ring_form":(i+1)/6},model:"slavicmyths:item/academy/ring_"+n}));
 return {held,root,meta:{id,type,gripPixel:[gx,gy],gripModel:[8,8,8],rotation:angle,sizeModel:target,dimensions:[round((maxX-minX)*unit),round((maxY-minY)*unit),maxDepth],unit:round(unit),elements:els.length,firstPersonScale:long?.82:.94,thirdPersonScale:1,pairedIcon:type==="bracer"}};
}
const names=["end_kladenets","end_watcher_lantern","end_dream_grimoire","end_primordial_bone","end_whale_resonator","end_world_eye","end_oblivion_chain","end_living_star_chalice","end_sphere_choir","end_rift_rings","end_void_gauntlet","end_heaven_wing","academy_dream_grimoire","academy_reality_tome","academy_mentor_bracers","academy_archive_quill","academy_alchemist_gauntlet","academy_arsenal_ring"],spec=[["sword",6.5,26.5,45,21,1.3],["staff",7.5,26,45,25,2.1],["open_book",16,25,0,9.5,2.5],["scythe",6.5,26,45,24,1.8],["organ",16,22,0,10.5,3.2],["staff",7.5,26,45,24,2.5],["chain",7,26,0,18,1.5],["chalice",16,24,0,9.2,3.6],["orbital",16,26,0,11,2.7],["rings",16,19,0,7,1.4],["gauntlet",10,22,45,8.5,3.5],["wing_blade",6,26,45,18,1.8],["book",16,25,0,9.5,2.8],["book",16,25,0,10,2.8],["bracer",8,15,0,8,3.5],["quill",8,25,45,14,1.45],["gauntlet",11,19,45,9,3.6],["ring",16,24,0,4.8,1.7]];
const rows=JSON.parse(fs.readFileSync('tools/end-drop/weapon_sprite_source.json','utf8'));
const root='src/main/resources/assets/slavicmyths/',manifest=[];
for(let i=0;i<names.length;i++){
 const id=names[i],sprite=unpack(rows[i]),m=buildModel(id,sprite,spec[i]);
 fs.writeFileSync(root+'textures/item/'+id+'.png',Buffer.from(png(sprite.pal,sprite.pix),'base64'));
 fs.writeFileSync(root+'models/item/'+id+'.json',JSON.stringify(m.root,null,2)+'\n');
 fs.writeFileSync(root+'models/item/'+id+'_held.json',JSON.stringify(m.held)+'\n');
 manifest.push(m.meta);
}
fs.writeFileSync('tools/end-drop/weapon_visual_manifest.json',JSON.stringify(manifest,null,2)+'\n');
