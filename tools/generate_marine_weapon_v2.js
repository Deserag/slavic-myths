// Regenerate the exact approved V2 marine item assets, or verify without writes using --check.
function generate(data) {
 const assets="src/main/resources/assets/slavicmyths/", java="src/main/java/org/slavicmyths/client/", result={}, names=["anchor","staff","harpoon","trident"], round=x=>Math.round(x*1000)/1000, write=(p,v)=>result[p]=JSON.stringify(v,null,2)+"\n", scale=s=>[s,s,s], display=(rotation,translation,s)=>({rotation,translation,scale:scale(s)}), axes=[0,1,2], rad=v=>v*Math.PI/180;
 const expected=[87,56,72,84,75,88,60,30,93,27,54,34];
 function rotate(p,a){let [x,y,z]=p,[X,Y,Z]=a.map(rad);[x,y]=[x*Math.cos(Z)-y*Math.sin(Z),x*Math.sin(Z)+y*Math.cos(Z)];[x,z]=[x*Math.cos(Y)+z*Math.sin(Y),-x*Math.sin(Y)+z*Math.cos(Y)];[y,z]=[y*Math.cos(X)-z*Math.sin(X),y*Math.sin(X)+z*Math.cos(X)];return [x,y,z]}
 function bounds(points){return [axes.map(k=>Math.min(...points.map(p=>p[k]))),axes.map(k=>Math.max(...points.map(p=>p[k])))]}
 function frame(m,a,maxSize){let pts=m.parts.flatMap(p=>Array.from({length:8},(_,n)=>rotate(axes.map(k=>p[k+((n>>k)&1)*3]),a)));let [lo,hi]=bounds(pts),s=Math.min(1,maxSize/Math.max(...axes.map(k=>hi[k]-lo[k])));s=Math.floor(s*1000)/1000;return display(a,axes.map(k=>round(-(lo[k]+hi[k])*s/2)),s)}
 const f=n=>`${round(n)}F`, lines=["package org.slavicmyths.client;","","/** Exact approved marine V2 geometry, generated from tools/marine_weapon_geometry_v2.json. */","final class MarineWeaponGeometryV2 {","    private MarineWeaponGeometryV2() {}","    static void add(MarineWeaponModels target) {",...names.map(n=>`        ${n}(target);`),"    }"];
 if(data.version!==2||data.models.length!==12||data.palette.length!==19)throw Error("Invalid V2 source");
 for(const [i,m] of data.models.entries()){
  let hash=2166136261;
  if(m.parts.length!==expected[i])throw Error("Part count "+m.id);
  for(const [j,p] of m.parts.entries()){
   if(p.length!==7||p.some(x=>!Number.isFinite(x))||!Number.isInteger(p[6])||p[6]<0||p[6]>=data.palette.length||axes.some(k=>p[k]>=p[k+3]||p[k]+8 < -16||p[k+3]+8>32))throw Error("Bounds "+m.id);
   for(const [k,v] of p.entries())hash=Math.imul(hash^(k<6?Math.round(v*1000):v),16777619)>>>0;
   for(const q of m.parts.slice(0,j))if(axes.every(k=>Math.min(p[k+3],q[k+3])-Math.max(p[k],q[k])>1e-8))throw Error("Intersection "+m.id+" "+j);
  }
  if(hash!==m.hash)throw Error("Checksum "+m.id);
  let d=m.kind==="claw"?{
   thirdperson_righthand:display([-90,0,0],[0,-2,0],1),thirdperson_lefthand:display([-90,0,0],[0,-2,0],1),
   firstperson_righthand:display([-55,0,0],[-1,0,0],1),firstperson_lefthand:display([-55,0,0],[-1,0,0],1)
  }:{
   thirdperson_righthand:display([0,-90,m.tilt],[0,0,0],1),thirdperson_lefthand:display([0,90,-m.tilt],[0,0,0],1),
   firstperson_righthand:display([0,-90,-20],[1,2,1],1),firstperson_lefthand:display([0,90,20],[1,2,1],1)
  };
  d.ground=frame(m,[0,0,0],14);d.ground.translation[1]+=2;
  d.fixed=frame(m,[0,180,0],14);
  let gui=frame(m,[20,35,-35],14);
  if(i<4){
   let name=names[i];
   lines.push(`    private static void ${name}(MarineWeaponModels target) {`);
   for(let [x,y,z,X,Y,Z,c] of m.parts){
    lines.push(`        target.box("${name}", 0xff${data.palette[c]}, ${[x,-Y,-Z,X-x,Y-y,Z-z].map(f).join(", ")});`);
   }
   lines.push("    }");
   write(assets+"models/item/"+m.id+".json",{parent:"builtin/entity",gui_light:"front",textures:{particle:"minecraft:block/prismarine"},display:{gui,...d}});
   if(m.id==="storm_harpoon")write(assets+"models/item/storm_harpoon_ammo.json",{parent:"slavicmyths:item/storm_harpoon"});
  } else {
   const texture="slavicmyths:item/marine_weapons_v2", elements=m.parts.map(p=>{const c=p[6],u=c%8*2,v=Math.floor(c/8)*2,uv=[u+.25,v+.25,u+1.75,v+1.75];return {from:p.slice(0,3).map(n=>round(n+8)),to:p.slice(3,6).map(n=>round(n+8)),faces:Object.fromEntries(["north","south","west","east","up","down"].map(s=>[s,{texture:"#surface",uv}]))}});
   write(assets+"models/item/"+m.id+"_held.json",{gui_light:"side",textures:{surface:texture,particle:texture},elements,display:d});
   write(assets+"models/item/"+m.id+".json",{parent:"slavicmyths:item/"+m.id+"_held",display:{gui}});
  }
 }
 lines.push("}","");result[java+"MarineWeaponGeometryV2.java"]=lines.join("\n");
 function png(w,h,color){let u=n=>[n>>>24&255,n>>>16&255,n>>>8&255,n&255],chunk=(type,bytes)=>{let buf=[...Array.from(type,x=>x.charCodeAt(0)),...bytes],crc=0xffffffff;for(let x of buf){crc^=x;for(let i=0;i<8;i++)crc=(crc>>>1)^((crc&1)?0xedb88320:0)}return [...u(bytes.length),...buf,...u((crc^0xffffffff)>>>0)]};let raw=[];for(let y=0;y<h;y++){raw.push(0);for(let x=0;x<w;x++)raw.push(...color(x,y))}let z=[0x78,1];for(let i=0;i<raw.length;i+=65535){let n=Math.min(65535,raw.length-i),v=(~n)&65535;z.push(i+n===raw.length?1:0,n&255,n>>8,v&255,v>>8,...raw.slice(i,i+n))}let a=1,b=0;for(let v of raw){a=(a+v)%65521;b=(b+a)%65521}z.push(...u((b<<16)|a));return [137,80,78,71,13,10,26,10,...chunk("IHDR",[...u(w),...u(h),8,6,0,0,0]),...chunk("IDAT",z),...chunk("IEND",[])]}
 function b64(arr){let alphabet="ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/",s="";for(let i=0;i<arr.length;i+=3){let x=(arr[i]<<16)|((arr[i+1]||0)<<8)|(arr[i+2]||0);s+=alphabet[x>>18&63]+alphabet[x>>12&63]+(i+1<arr.length?alphabet[x>>6&63]:"=")+(i+2<arr.length?alphabet[x&63]:"=")}return s}
 const rgb=s=>[parseInt(s.slice(0,2),16),parseInt(s.slice(2,4),16),parseInt(s.slice(4,6),16),255];
 result[assets+"textures/item/marine_weapons_v2.png"]={base64:b64(png(64,64,(x,y)=>rgb(data.palette[Math.floor(y/8)*8+Math.floor(x/8)]||"ffffff")))};
 result[assets+"textures/item/marine_weapon_v2_white.png"]={base64:b64(png(64,64,()=>[255,255,255,255]))};
 return result;
}
if(require.main===module){const fs=require('node:fs'),path=require('node:path'),root=path.join(__dirname,'..'),data=JSON.parse(fs.readFileSync(path.join(__dirname,'marine_weapon_geometry_v2.json'),'utf8')),check=process.argv.includes('--check'),out=generate(data);for(const [p,v] of Object.entries(out)){const file=path.join(root,p),bytes=typeof v==='string'?Buffer.from(v,'utf8'):Buffer.from(v.base64,'base64');if(check){if(!fs.readFileSync(file).equals(bytes))throw Error('Asset drift: '+p)}else{fs.mkdirSync(path.dirname(file),{recursive:true});fs.writeFileSync(file,bytes)}}console.log('Marine V2: 12 models, 760 non-overlapping cuboids, approved geometry checksums verified; '+Object.keys(out).length+' generated files '+(check?'match':'written'));}
module.exports=generate;
