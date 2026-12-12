function generate(displays, only) {
const out={}, colors=['35424c','536e76','a1c3c0','926c3d','3d263f','64364e','91283d','c94c50','263037','5e3a32','408b8b','81c9c4','c5e1d3','29313d','765b8b','e0b778'];
const rgb=s=>[parseInt(s.slice(0,2),16),parseInt(s.slice(2,4),16),parseInt(s.slice(4,6),16),255], pal=colors.map(rgb);
const shade=(c,k)=>c.map((v,i)=>i===3?v:Math.min(255,Math.round(v*k)));
function image(w,h){let data=new Uint8Array(w*h*4);return {w,h,data,put(x,y,c){x=Math.round(x);y=Math.round(y);if(x>=0&&x<w&&y>=0&&y<h)data.set(typeof c==='string'?rgb(c):c,(y*w+x)*4)},get(x,y){return x>=0&&x<w&&y>=0&&y<h?Array.from(data.slice((y*w+x)*4,(y*w+x)*4+4)):[0,0,0,0]}}}
function png(im){const u=n=>[(n>>>24)&255,(n>>>16)&255,(n>>>8)&255,n&255];const chunk=(t,d)=>{let a=Array.from(t,c=>c.charCodeAt(0)).concat(Array.from(d)),crc=0xffffffff;for(let x of a){crc^=x;for(let i=0;i<8;i++)crc=(crc>>>1)^((crc&1)?0xedb88320:0)}return u(d.length).concat(a,u((crc^0xffffffff)>>>0))};let raw=[];for(let y=0;y<im.h;y++)raw.push(0,...im.data.slice(y*im.w*4,(y+1)*im.w*4));let z=[0x78,1];for(let i=0;i<raw.length;i+=65535){let n=Math.min(65535,raw.length-i),v=(~n)&65535;z.push(i+n===raw.length?1:0,n&255,n>>8,v&255,v>>8,...raw.slice(i,i+n))}let a=1,b=0;for(let v of raw){a=(a+v)%65521;b=(b+a)%65521}z.push(...u((b<<16)|a));return [137,80,78,71,13,10,26,10].concat(chunk('IHDR',u(im.w).concat(u(im.h),[8,6,0,0,0])),chunk('IDAT',z),chunk('IEND',[]))}
function b64(a){let s='ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/',r='';for(let i=0;i<a.length;i+=3){let x=(a[i]<<16)|((a[i+1]||0)<<8)|(a[i+2]||0);r+=s[(x>>18)&63]+s[(x>>12)&63]+(i+1<a.length?s[(x>>6)&63]:'=')+(i+2<a.length?s[x&63]:'=')}return r}
function store(path,im){out[path]={encoding:'base64',content:b64(png(im))}}
if(only.includes('atlas')){const a=image(32,32);for(let n=0;n<16;n++)for(let y=0;y<8;y++)for(let x=0;x<8;x++)a.put(n%4*8+x,Math.floor(n/4)*8+y,shade(pal[n],x===0||y===0||x===7||y===7?.85:x+y===8?1.07:1));store('textures/item/sea_relic_materials.png',a)}
for(let id of only.filter(x=>x!=='atlas'&&x!=='icons')){
const cells=new Map(),key=(x,y,z)=>[x,y,z].join(','),B=(x,y,z,X,Y,Z,m)=>{for(let a=Math.round(x*2);a<Math.round(X*2);a++)for(let b=Math.round(y*2);b<Math.round(Y*2);b++)for(let c=Math.round(z*2);c<Math.round(Z*2);c++)cells.set(key(a,b,c),[a,b,c,m])},S=(x,y,X,Y,t,m)=>B(x,y,8-t/2,X,Y,8+t/2,m);
const grip=(a,b,m=9)=>{B(7,a,7,9,b,9,m);for(let y=a+1;y<b-1;y+=2)B(6.5,y,6.5,9.5,y+.5,9.5,m===4?6:8);B(6.5,a,6.5,9.5,a+1,9.5,3);B(6,b-1,6,10,b,10,3)};
if(id==='captain_sabre'||id==='fallen_oath'){let mor=id==='fallen_oath';grip(-5,8,mor?4:9);S(4,7,12,8.5,2.5,3);S(3.5,5,5,8,2,3);S(3.5,4,6,5.5,2,3);for(let [x,y,X,Y,t] of [[6,8,10,12,2],[5.5,12,10,16,2],[6,16,10.5,20,2],[7,20,11.5,23,1.5],[8.5,23,12.5,25.5,1.5],[10,25.5,13.5,27.5,1],[12,27.5,14,29,1],[13,29,14.5,30,1]]){S(x,y,X,Y,t,mor?4:1);S(mor?X-.5:x,y,mor?X:x+.5,Y,t,mor?12:2)}if(mor)for(let [x,y] of [[7,10],[7,14],[7.5,18],[8.5,21],[10,24]]){B(x,y,6.5,x+1,y+1,7,6);B(x,y,9,x+1,y+1,9.5,6)}}
else if(id==='dead_crew_hook'){grip(-2,13);S(5,12,11,15,3,0);S(8,15,12,23,3,1);S(5,23,12,26,3,1);S(2,21,6,25,2.5,1);S(1,17,4,22,2,2);S(2,15,4,18,1.5,2);S(5,23,11,24,3.5,3);S(8,16,9,22,3.5,10);for(let i=0;i<3;i++){let y=-5-i*3;B(6.5,y,7,9.5,y+1,9,0);B(6.5,y+2,7,9.5,y+3,9,0);B(6.5,y+1,7,7.5,y+2,9,0);B(8.5,y+1,7,9.5,y+2,9,0)}}
else if(id==='lost_soul_harpoon'){grip(-10,19);B(7,19,7,9,21,9,3);S(6,21,10,25,2,1);S(6.5,25,9.5,27.5,2,2);S(7,27.5,9,30,1.5,2);S(7.5,30,8.5,31.5,1,12);for(let s of [-1,1]){let x=s<0?3.5:9.5;S(x,21,x+3,22.5,1.5,1);S(s<0?3:11,22.5,s<0?5:13,25,1.5,2);S(s<0?4:10.5,25,s<0?5.5:12,26,1,2)}B(7.5,22,6.5,8.5,25,7,10)}
else if(id==='lost_soul_lantern'){B(6.5,4,6.5,9.5,12,9.5,9);B(6,11,6,10,13,10,3);B(6,1,6,10,4,10,3);B(4,-1,4,12,1,12,0);B(3,-3,3,13,-1,13,1);B(4,-12,4,12,-10,12,0);B(3,-10,3,13,-9,13,1);for(let x of [3.5,11])for(let z of [3.5,11])B(x,-9,z,x+1.5,-3,z+1.5,0);B(5,-9,5,11,-3,11,10);B(6,-8,6,10,-4,10,11);B(7,-7,7,9,-3,9,12);for(let z of [3,12]){B(4.5,-6,z,11.5,-5,z+1,3);B(7.5,-9,z,8.5,-3,z+1,0)}}
else if(id==='mor_abyss_hand'){B(4,1,4,12,11,12,4);B(3.5,1,3.5,12.5,3,12.5,5);B(4.5,3,3.5,11.5,4,4,6);B(4.5,8,3.5,11.5,9,4,6);for(let i=0;i<4;i++){let x=2.5+i*3;B(x,10,5,x+2.5,15,10,4);B(x,15,4-i*.5,x+2,19+i*.5,8-i*.5,5);B(x+.5,19+i*.5,2-i*.5,x+2,22+i*.5,6-i*.5,4);B(x+.5,22+i*.5,1-i*.5,x+1.5,23+i*.5,4-i*.5,6);B(x+.5,12,4.5,x+1,15,5,6);B(x+.5,16,3.5-i*.5,x+1,19,4-i*.5,7)}B(0,10,6,4,13,10,4);B(-1,13,4,2,17,8,5);B(-.5,17,2,2,19,6,4);B(0,18,1.5,1,20,3,6);B(6,5,3,10,8,4,6);B(7,6,2.5,9,7,3,7)}
else if(id==='sunken_scepter'){grip(-11,18,4);B(6,17,6,10,20,10,5);B(5,19,5,11,21,11,3);B(6,21,6,10,26,10,6);B(6.5,22,6.5,9.5,27,9.5,7);B(7,24,7,9,28,9,12);for(let [x,z,dx,dz] of [[3,7,-1,0],[11,7,1,0],[7,3,0,-1],[7,11,0,1]]){B(x,21,z,x+2,24,z+2,4);B(x+dx,24,z+dz,x+2+dx,27,z+2+dz,5);B(x,27,z,x+2,29,z+2,4);B(x-dx,29,z-dz,x+2-dx,30,z+2-dz,6)}}
else if(id==='depth_devourer'){grip(-9,16,4);B(5.5,15,5.5,10.5,18,10.5,3);for(let [x,y,X,Y,t] of [[-3,18,19,25,6],[-1,16,17,18,5],[-1,25,17,27,5],[-5,19,-3,24,4],[19,19,21,24,4],[-6,20,-5,23,3],[21,20,22,23,3]])S(x,y,X,Y,t,4);for(let s of [-1,1]){let x=s<0?-5:19;S(x,19,x+2,24,4,5);S(s<0?-6:21,20,s<0?-5:22,23,3,2)}for(let [x,X] of [[-2,2],[4,7],[9,12],[14,18]]){B(x,21,4.5,X,23,5,11);B(x,21,11,X,23,11.5,11)}B(7,17,4.5,9,26,5,6);B(7,17,11,9,26,11.5,6);for(let x of [3,11])for(let y of [19,24]){B(x,y,4.5,x+2,y+1,5,6);B(x,y,11,x+2,y+1,11.5,6)}B(6,27,6,10,29,10,5);B(7,29,7,9,30,9,3)}
else throw Error(id);
const points=[...cells.values()],minX=Math.min(...points.map(p=>p[0])),maxX=Math.max(...points.map(p=>p[0])),minY=Math.min(...points.map(p=>p[1])),maxY=Math.max(...points.map(p=>p[1])),scale=28/Math.max(maxX-minX+1,maxY-minY+1);
const im=image(32,32),depth=new Map();for(let [x,y,z,m] of points){let u=Math.floor((x-(minX+maxX)/2)*scale+16),v=Math.floor(((minY+maxY)/2-y)*scale+16),k=u+','+v,old=depth.get(k);if(!old||z>old[0])depth.set(k,[z,m])}for(let [k,[z,m]] of depth){let [x,y]=k.split(',').map(Number),l=depth.get((x-1)+','+y),t=depth.get(x+','+(y-1));im.put(x,y,shade(pal[m],!l||!t?1.15:l[0]>z||t[0]>z?.76:1))}for(let k of depth.keys()){let [x,y]=k.split(',').map(Number);for(let [dx,dy] of [[0,1],[0,-1],[1,0],[-1,0]])if(!depth.has((x+dx)+','+(y+dy)))im.put(x+dx,y+dy,'201c28')}store('textures/item/'+id+'.png',im);
const remaining=new Map(cells),elements=[];for(let [k,[x,y,z,m]] of remaining){let X=x+1,Y=y+1,Z=z+1;const good=(a,b,c)=>remaining.get(key(a,b,c))?.[3]===m;while(good(X,y,z))X++;outerY:while(true){for(let a=x;a<X;a++)if(!good(a,Y,z))break outerY;Y++}outerZ:while(true){for(let a=x;a<X;a++)for(let b=y;b<Y;b++)if(!good(a,b,Z))break outerZ;Z++}for(let a=x;a<X;a++)for(let b=y;b<Y;b++)for(let c=z;c<Z;c++)remaining.delete(key(a,b,c));let uv=[m%4*4+.5,Math.floor(m/4)*4+.5,m%4*4+3.5,Math.floor(m/4)*4+3.5];elements.push({from:[x/2,y/2,z/2],to:[X/2,Y/2,Z/2],faces:Object.fromEntries(['north','south','east','west','up','down'].map(f=>[f,{texture:'#atlas',uv}]))})}
if(elements.some(e=>e.from.some((v,i)=>v < -16||e.to[i]>32||v>=e.to[i])))throw Error('Bounds '+id);
for(let i=0;i<elements.length;i++)for(let j=i+1;j<elements.length;j++)if(elements[i].from.every((v,k)=>Math.max(v,elements[j].from[k])<Math.min(elements[i].to[k],elements[j].to[k])))throw Error('Overlap '+id);
out['models/item/'+id+'_held.json']={encoding:'utf-8',content:JSON.stringify({gui_light:'side',textures:{atlas:'slavicmyths:item/sea_relic_materials',particle:'slavicmyths:item/sea_relic_materials'},elements,display:displays[id]},null,2)+'\n'};
}
if(only.includes('icons')){
const sheet=image(128,64);
for(let n=0;n<26;n++){
const c=image(16,16),mor=n>=16,dark='201c2b',metal=mor?'694154':'65828a',light=mor?'d9a8b0':'c5e1d3',e=mor?'ce4853':'6bc9c4',hi=mor?'f2a0a1':'daf2d9',mid=mor?'88394d':'397f87',gold='b89057';
const px=(x,y,k)=>c.put(x,y,k),rect=(x,y,X,Y,k)=>{for(let a=x;a<=X;a++)for(let b=y;b<=Y;b++)px(a,b,k)},line=(x,y,X,Y,k,w=1)=>{let steps=Math.max(Math.abs(X-x),Math.abs(Y-y),1);for(let i=0;i<=steps;i++){let a=Math.round(x+(X-x)*i/steps),b=Math.round(y+(Y-y)*i/steps);for(let dx=0;dx<w;dx++)for(let dy=0;dy<w;dy++)px(a+dx-Math.floor(w/2),b+dy-Math.floor(w/2),k)}},path=(p,k,w=1)=>{for(let i=1;i<p.length;i++)line(...p[i-1],...p[i],k,w)};
const poly=(p,k)=>{for(let y=0;y<16;y++)for(let x=0;x<16;x++){let inside=false;for(let i=0,j=p.length-1;i<p.length;j=i++){let [a,b]=p[i],[d,f]=p[j];if((b>y+.5)!=(f>y+.5)&&x+.5<(d-a)*(y+.5-b)/(f-b)+a)inside=!inside}if(inside)px(x,y,k)}};
const blade=(x=2,y=13)=>{line(x,y,x+8,y-8,dark,5);line(x+2,y-2,x+10,y-10,metal,3);line(x+3,y-3,x+10,y-10,light);line(x,y,x+2,y-2,gold,2);line(x,y-4,x+4,y,gold,2)},spear=(x=2,y=13)=>{line(x,y,x+9,y-9,dark,3);line(x,y,x+9,y-9,metal);poly([[x+7,y-7],[x+7,y-11],[x+13,y-13],[x+11,y-7]],light);line(x+8,y-8,x+11,y-11,hi)},arc=p=>{path(p,dark,4);path(p,mid,3);path(p,e,2);path(p,hi)},ring=(y=11)=>arc([[2,y],[4,y-2],[11,y-2],[14,y],[11,y+2],[4,y+2],[2,y]]),spirit=(x,y)=>{poly([[x,y-4],[x+3,y-1],[x+2,y+2],[x,y+4],[x-3,y+1],[x-2,y-2]],e);px(x,y,hi);px(x+1,y-1,hi)},skull=(x,y)=>{rect(x-2,y-3,x+2,y+1,light);rect(x-1,y+2,x+1,y+3,light);px(x-1,y-1,dark);px(x+1,y-1,dark);px(x,y+1,dark)},tent=(x,y,X,Y)=>{let p=[[x,y],[x,y-3],[X,Y+2],[X,Y]];path(p,dark,5);path(p,metal,3);path(p,e);px(X,Y,hi)},burst=(x,y)=>{for(let [a,b] of [[-4,-2],[-2,-4],[2,-4],[4,-2],[4,2],[-4,2]])line(x,y,x+a,y+b,e,2);rect(x-1,y-1,x+1,y+1,hi)};
switch(n){
case 0:blade();poly([[1,2],[7,1],[8,6],[5,10],[2,7]],mid);path([[1,2],[7,1],[8,6],[5,10],[2,7],[1,2]],hi);rect(3,3,5,5,metal);break;
case 1:blade(3,12);for(let y of [5,9,13])line(0,y,5,y-2,e,2);break;
case 2:skull(4,8);skull(11,8);path([[1,13],[7,11],[14,13]],e,2);rect(7,1,8,5,gold);line(5,3,10,3,gold,2);break;
case 3:arc([[2,13],[4,9],[7,10],[9,6],[12,7],[13,3]]);path([[10,2],[14,2],[14,5],[12,6]],light,2);rect(1,12,3,14,gold);break;
case 4:arc([[2,4],[6,2],[12,3],[14,7],[12,11],[6,13],[2,11]]);path([[8,6],[5,8],[6,10],[8,10]],light,2);break;
case 5:path([[1,13],[5,10],[8,7],[12,3]],metal,3);path([[1,13],[5,10],[8,7],[12,3]],hi);poly([[9,1],[15,1],[15,7],[12,4]],e);rect(1,11,3,14,gold);break;
case 6:spear();line(1,7,5,4,e,2);line(2,11,5,9,e);break;
case 7:spear(1,12);spear(1,15);spear(4,14);break;
case 8:ring(10);arc([[3,5],[7,2],[12,3],[14,6],[11,8],[7,7],[7,5],[9,5]]);spear(1,14);break;
case 9:spirit(9,6);line(1,13,7,7,mid,3);line(2,11,6,7,e);break;
case 10:spirit(4,7);spirit(10,4);spirit(11,11);break;
case 11:for(let i=0;i<3;i++){let x=2+i*4,y=12-i*4;poly([[x,y-2],[x+3,y-2],[x+4,y],[x+2,y+2],[x-1,y+1]],i===2?hi:e)}break;
case 12:ring(11);skull(8,5);for(let x of [2,13])line(x,7,x,3,e,2);break;
case 13:blade(1,13);arc([[2,2],[6,5],[9,8],[13,12]]);break;
case 14:blade(4,12);for(let y of [4,8,12])line(0,y,5,y,e,2);arc([[6,14],[11,13],[14,10]]);break;
case 15:ring(11);skull(8,5);line(1,5,4,8,e,2);line(14,5,11,8,e,2);break;
case 16:tent(2,13,8,3);rect(10,4,12,9,light);path([[8,3],[12,2],[14,4],[13,8]],e,2);break;
case 17:tent(3,14,4,3);tent(8,14,10,2);tent(13,14,12,6);rect(1,13,14,14,mid);break;
case 18:ring(12);poly([[3,4],[6,2],[8,5],[11,2],[14,5],[12,9],[8,13],[4,9]],e);path([[4,5],[7,4],[8,6],[11,4],[13,5]],hi,2);break;
case 19:poly([[10,1],[14,5],[10,9],[7,6]],e);line(2,13,10,5,mid,4);line(3,12,12,3,hi,2);break;
case 20:poly([[1,12],[3,7],[14,1],[14,7]],mid);poly([[2,11],[13,2],[13,5]],e);line(2,12,13,3,hi,2);break;
case 21:skull(4,6);skull(11,6);ring(11);line(8,1,8,3,e,2);break;
case 22:arc([[1,4],[5,2],[12,3],[14,6],[9,8],[4,7]]);poly([[8,6],[5,10],[8,10],[6,15],[12,8],[9,8]],hi);break;
case 23:arc([[1,12],[4,9],[7,10],[10,7],[14,8]]);arc([[1,15],[5,13],[8,14],[12,11],[14,11]]);rect(4,4,10,6,metal);rect(6,1,8,4,gold);break;
case 24:line(8,1,8,8,gold,3);rect(3,6,12,9,dark);rect(4,6,11,8,metal);line(4,8,11,8,hi);burst(8,12);break;
case 25:ring(13);tent(3,12,4,4);tent(8,12,9,1);tent(13,12,12,5);px(8,5,hi);break;
}
const tile=image(16,16);for(let y=0;y<16;y++)for(let x=0;x<16;x++)if(c.get(x,y)[3])for(let [dx,dy] of [[0,0],[1,0],[-1,0],[0,1],[0,-1]])tile.put(x+dx,y+dy,dark);
for(let y=0;y<16;y++)for(let x=0;x<16;x++){let p=c.get(x,y);if(p[3])tile.put(x,y,p);sheet.put(n%8*16+x,Math.floor(n/8)*16+y,tile.get(x,y))}
}
store('textures/gui/weapon_skills/sea_relic_atlas.png',sheet);
}
return out;
}

if(typeof module!=='undefined')module.exports=generate;
if(typeof require!=='undefined'&&typeof module!=='undefined'&&require.main===module){throw new Error('Historical sea relic generator: run node tools/generate_marine_weapon_v2.js for the approved models; use sea_relic_visual_v3.js only for historical HUD art.');const fs=require('node:fs'),path=require('node:path'),root=path.join(__dirname,'../src/main/resources/assets/slavicmyths'),ids=["captain_sabre","dead_crew_hook","lost_soul_harpoon","lost_soul_lantern","fallen_oath","mor_abyss_hand","sunken_scepter","depth_devourer"],displays=Object.fromEntries(ids.map(id=>[id,JSON.parse(fs.readFileSync(path.join(root,'models/item',id+'_held.json'),'utf8')).display]));for(const [p,v] of Object.entries(generate(displays,[...ids,'atlas','icons'])))fs.writeFileSync(path.join(root,p),v.encoding==='base64'?Buffer.from(v.content,'base64'):v.content);}
