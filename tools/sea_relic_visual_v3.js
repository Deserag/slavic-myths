// Sea relic visual revision 3. No external silhouettes or borrowed item art.
// Run after the geometry generator: node tools/sea_relic_visual_v3.js
function art(){
const out={}, colors=['35424c','536e76','a1c3c0','926c3d','3d263f','64364e','91283d','c94c50','263037','5e3a32','408b8b','81c9c4','c5e1d3','29313d','765b8b','e0b778'];
const rgb=s=>[parseInt(s.slice(0,2),16),parseInt(s.slice(2,4),16),parseInt(s.slice(4,6),16),255], pal=colors.map(rgb);
const shade=(c,k)=>c.map((v,i)=>i===3?v:Math.min(255,Math.round(v*k)));
function image(w,h){let data=new Uint8Array(w*h*4);return {w,h,data,put(x,y,c){x=Math.round(x);y=Math.round(y);if(x>=0&&x<w&&y>=0&&y<h)data.set(typeof c==='string'?rgb(c):c,(y*w+x)*4)},get(x,y){return x>=0&&x<w&&y>=0&&y<h?Array.from(data.slice((y*w+x)*4,(y*w+x)*4+4)):[0,0,0,0]}}}
function png(im){const u=n=>[(n>>>24)&255,(n>>>16)&255,(n>>>8)&255,n&255];const chunk=(t,d)=>{let a=Array.from(t,c=>c.charCodeAt(0)).concat(Array.from(d)),crc=0xffffffff;for(let x of a){crc^=x;for(let i=0;i<8;i++)crc=(crc>>>1)^((crc&1)?0xedb88320:0)}return u(d.length).concat(a,u((crc^0xffffffff)>>>0))};let raw=[];for(let y=0;y<im.h;y++)raw.push(0,...im.data.slice(y*im.w*4,(y+1)*im.w*4));let z=[0x78,1];for(let i=0;i<raw.length;i+=65535){let n=Math.min(65535,raw.length-i),v=(~n)&65535;z.push(i+n===raw.length?1:0,n&255,n>>8,v&255,v>>8,...raw.slice(i,i+n))}let a=1,b=0;for(let v of raw){a=(a+v)%65521;b=(b+a)%65521}z.push(...u((b<<16)|a));return [137,80,78,71,13,10,26,10].concat(chunk('IHDR',u(im.w).concat(u(im.h),[8,6,0,0,0])),chunk('IDAT',z),chunk('IEND',[]))}
function b64(a){let s='ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/',r='';for(let i=0;i<a.length;i+=3){let x=(a[i]<<16)|((a[i+1]||0)<<8)|(a[i+2]||0);r+=s[(x>>18)&63]+s[(x>>12)&63]+(i+1<a.length?s[(x>>6)&63]:'=')+(i+2<a.length?s[x&63]:'=')}return r}
function store(path,im){out[path]={encoding:'base64',content:b64(png(im))}}

const a=image(64,64);
const palettes=[
['39444e','586b77','879ca4'],['536b76','7e98a3','b7c8ca'],['8bb8b6','c0d8d5','eff5e6'],['80582f','b48a4a','e9c47a'],
['38283f','634762','9a7892'],['64405c','925f7e','c591ad'],['7e233e','b73a50','e77079'],['9f3b4e','d36370','f0a2a3'],
['29343b','495b64','75868d'],['624039','8c5c49','bd8865'],['327d83','60aeb1','a2dfd8'],['65b7b7','9bdad7','e0fff0'],
['a5cbcc','d2e7db','f9fff0'],['333949','515b71','8794a2'],['705b88','9f84b7','d3b9e0'],['a47c43','d3ad6d','f7e4a5']];
for(let n=0;n<16;n++){const [s,m,h]=palettes[n];for(let y=0;y<16;y++)for(let x=0;x<16;x++){let q=m;if((x+3*y+n*3)%17===0||(x+3*y+n*3)%17===1)q=s;if((x+2*y+n)%23===0)q=h;if(y===3||y===12){if(x%5<2)q=h;else if(x%5===4)q=s}a.put(n%4*16+x,Math.floor(n/4)*16+y,q)}}
store('textures/item/sea_relic_materials.png',a);
const atlas=image(256,128);
for(let n=0;n<26;n++){
const c=image(32,32),mor=n>=16,dark=mor?'3b233d':'283d50',shadow=mor?'65324b':'385d7b',metal=mor?'a66b83':'81a9bc',light=mor?'e3a9b5':'cce6e6',e=mor?'e35a78':'6ecde7',mid=mor?'9e3b6a':'528fb9',hi=mor?'ffe2df':'ecffff',gold='d7ac68';
const px=(x,y,k)=>c.put(x,y,k),rect=(x,y,X,Y,k)=>{for(let a=Math.ceil(x);a<=X;a++)for(let b=Math.ceil(y);b<=Y;b++)px(a,b,k)};
function poly(p,k){for(let y=0;y<32;y++)for(let x=0;x<32;x++){let inside=false;for(let i=0,j=p.length-1;i<p.length;j=i++){let [a,b]=p[i],[d,f]=p[j];if((b>y+.5)!=(f>y+.5)&&x+.5<(d-a)*(y+.5-b)/(f-b)+a)inside=!inside}if(inside)px(x,y,k)}}
function line(x,y,X,Y,k,w=1){let steps=Math.max(Math.abs(X-x),Math.abs(Y-y),1);for(let i=0;i<=steps;i++){let a=Math.round(x+(X-x)*i/steps),b=Math.round(y+(Y-y)*i/steps);for(let dx=0;dx<w;dx++)for(let dy=0;dy<w;dy++)px(a+dx-Math.floor(w/2),b+dy-Math.floor(w/2),k)}}
const path=(p,k,w=1)=>{for(let i=1;i<p.length;i++)line(...p[i-1],...p[i],k,w)};
function spark(x,y,r=2){poly([[x,y-r-1],[x+1,y-1],[x+r+1,y],[x+1,y+1],[x,y+r+1],[x-1,y+1],[x-r-1,y],[x-1,y-1]],hi)}
function arc(p){path(p,shadow,6);path(p,mid,4);path(p,e,3);path(p.map(([x,y])=>[x,y-1]),hi,1)}
function ring(x=16,y=24,r=13){arc([[x-r,y],[x-r+3,y-3],[x-5,y-5],[x+5,y-5],[x+r-3,y-3],[x+r,y],[x+r-4,y+3],[x-4,y+4],[x-r+4,y+2],[x-r,y]])}
function blade(x,y,s=1,flip=false){const P=p=>p.map(([a,b])=>[x+(flip?-a:a)*s,y+b*s]);const L=(a,b,k,w)=>path(P([a,b]),k,Math.max(1,Math.round(w*s)));poly(P([[0,1],[3,4],[8,-1],[9,0],[12,-3],[10,-5],[22,-18],[24,-25],[17,-22],[5,-9],[3,-10],[0,-7],[2,-5],[-3,0]]),dark);poly(P([[5,-8],[17,-22],[24,-25],[21,-18],[8,-4]]),metal);poly(P([[7,-7],[20,-21],[24,-25],[21,-18],[8,-4]]),light);L([6,-7],[20,-21],hi,1);poly(P([[2,-10],[12,-3],[10,-1],[0,-7]]),gold);L([0,-1],[5,-6],shadow,4);L([0,-1],[5,-6],gold,1);poly(P([[-3,0],[0,3],[3,1],[0,-2]]),gold)}
function spear(x,y,s=1){const P=p=>p.map(([a,b])=>[x+a*s,y+b*s]);path(P([[0,0],[19,-22]]),dark,3);path(P([[0,0],[19,-22]]),metal,2);poly(P([[14,-15],[12,-22],[24,-28],[23,-16],[18,-13],[18,-19]]),shadow);poly(P([[14,-16],[15,-21],[24,-28],[22,-18],[18,-14],[18,-19]]),light);path(P([[16,-18],[23,-26]]),hi)}
function hammer(x=16,y=13,angle=0){const P=p=>p.map(([a,b])=>[x+a*Math.cos(angle)-b*Math.sin(angle),y+a*Math.sin(angle)+b*Math.cos(angle)]);poly(P([[-2,-16],[2,-16],[2,2],[-2,2]]),dark);poly(P([[-1,-16],[1,-16],[1,1],[-1,1]]),gold);poly(P([[-10,-2],[7,-2],[11,1],[11,7],[7,10],[-10,10],[-13,7],[-13,1]]),dark);poly(P([[-10,-2],[7,-2],[11,1],[8,3],[-11,3],[-13,1]]),light);poly(P([[-11,3],[8,3],[8,9],[-10,9],[-13,7],[-13,3]]),metal);poly(P([[8,3],[11,1],[11,7],[8,9]]),shadow);for(let a of [-8,-3,3])poly(P([[a,4],[a+2,4],[a+2,7],[a,7]]),e);path(P([[-10,3],[7,3]]),hi)}
function skull(x,y,s=1){const P=p=>p.map(([a,b])=>[x+a*s,y+b*s]);poly(P([[-6,-6],[-4,-9],[4,-9],[6,-6],[6,1],[3,3],[3,6],[-3,6],[-3,3],[-6,1]]),shadow);poly(P([[-5,-6],[-3,-8],[3,-8],[5,-6],[5,0],[2,2],[2,5],[-2,5],[-2,2],[-5,0]]),light);poly(P([[-4,-4],[-1,-4],[-1,0],[-4,-1]]),dark);poly(P([[1,-4],[4,-4],[4,-1],[1,0]]),dark);poly(P([[-1,1],[0,-1],[1,1]]),dark);path(P([[-3,-7],[3,-7]]),hi);path(P([[-2,4],[2,4]]),metal)}
function ghost(x,y,s=1){const P=p=>p.map(([a,b])=>[x+a*s,y+b*s]);poly(P([[0,-10],[5,-7],[7,-2],[5,2],[4,7],[0,4],[-3,10],[-5,4],[-7,1],[-6,-5]]),shadow);poly(P([[0,-8],[4,-5],[5,0],[2,3],[-1,5],[-3,7],[-4,1],[-5,-3]]),e);poly(P([[0,-7],[3,-4],[3,-1],[0,1],[-3,-2],[-2,-5]]),hi);path(P([[-1,-4],[1,-4]]),dark,1)}
function tent(p){path(p,dark,8);path(p,shadow,6);path(p.map(([x,y])=>[x-1,y]),metal,4);path(p.map(([x,y])=>[x-1,y-1]),e,2);for(let i=1;i<p.length-1;i++){let [x,y]=p[i];rect(x-1,y+1,x,y+2,hi)}let [x,y]=p[p.length-1];spark(x,y,1)}
function rupture(x=16,y=24){poly([[1,y+3],[8,y-2],[12,y],[16,y-6],[20,y],[25,y-3],[31,y+4],[21,y+2],[16,y+6],[10,y+3]],shadow);for(let [X,Y] of [[2,y+2],[6,y-3],[11,y-6],[20,y-5],[29,y-2],[30,y+4]]){path([[x,y],[Math.round((x+X)/2),Y+2],[X,Y]],mid,4);path([[x,y],[Math.round((x+X)/2),Y+2],[X,Y]],hi,1)}for(let [X,Y] of [[5,y-7],[10,y-9],[23,y-7],[27,y-5]])poly([[X,Y],[X+3,Y+1],[X+2,Y+4],[X-1,Y+3]],metal)}
function comet(x,y,dx,dy){path([[x-dx,y-dy],[x,y]],shadow,9);path([[x-dx,y-dy],[x,y]],mid,6);path([[x-dx/2,y-dy/2],[x,y]],e,4);poly([[x,y-5],[x+4,y-2],[x+5,y+1],[x,y+4],[x-4,y+1],[x-3,y-3]],e);poly([[x,y-3],[x+3,y],[x,y+2],[x-2,y]],hi)}
switch(n){
case 0:blade(7,28,.8);poly([[4,4],[12,2],[18,5],[17,14],[11,21],[5,16]],shadow);poly([[5,5],[12,4],[16,6],[15,13],[11,17],[7,13]],metal);path([[6,6],[12,5],[15,7]],hi);poly([[9,7],[12,6],[14,9],[11,13],[8,10]],e);spark(21,8);break;
case 1:for(let y of [8,17,26]){poly([[1,y+2],[11,y-1],[8,y+3],[2,y+5]],mid);line(2,y+2,9,y,hi)}blade(10,27,.85);spark(26,4);break;
case 2:ring(16,25);skull(8,15,.9);skull(24,15,.9);poly([[13,3],[17,3],[17,9],[23,9],[23,12],[9,12],[9,9],[13,9]],gold);spark(16,2,1);break;
case 3:arc([[3,27],[8,21],[13,22],[16,15],[22,15],[24,8]]);for(let [x,y] of [[7,23],[14,19],[20,15]]){path([[x-3,y+1],[x-3,y-2],[x,y-3],[x+3,y-1],[x+2,y+2],[x-1,y+3],[x-3,y+1]],light,2)}path([[20,4],[26,3],[29,7],[28,11],[24,13],[21,11]],gold,4);spark(29,3,1);break;
case 4:arc([[4,6],[11,3],[22,5],[28,11],[28,19],[21,25],[8,26],[3,21]]);path([[14,8],[9,11],[9,17],[13,19],[17,15]],metal,5);path([[14,8],[9,11],[9,17],[13,19]],light,2);spark(25,7);break;
case 5:path([[3,28],[9,22],[15,16],[22,9]],shadow,5);path([[3,28],[9,22],[15,16],[22,9]],light,2);poly([[19,2],[29,2],[29,12],[25,8],[20,13],[16,9],[21,5]],e);path([[20,3],[28,3],[28,10]],hi);rect(2,25,5,29,gold);break;
case 6:spear(4,28,.9);for(let y of [9,17,24]){line(1,y+2,8,y-2,mid,3);line(2,y+1,7,y-1,hi)}spark(27,4);break;
case 7:spear(1,24,.75);spear(7,30,.85);spear(14,29,.7);break;
case 8:ring(16,24);arc([[3,11],[9,5],[20,4],[28,10],[25,16],[17,17],[12,12],[16,9],[21,10]]);spear(4,29,.65);spark(26,6);break;
case 9:comet(23,9,20,-16);spark(27,5);break;
case 10:comet(10,9,8,-8);comet(24,6,9,-4);comet(23,22,18,-5);break;
case 11:for(let i=0;i<3;i++){let x=5+i*9,y=25-i*9;poly([[x-4,y],[x-2,y-4],[x+3,y-4],[x+5,y-1],[x+2,y+3],[x-3,y+3]],i===2?e:mid);path([[x-2,y-3],[x+2,y-3],[x+4,y-1]],hi)}spark(27,4);break;
case 12:ring(16,25);ghost(16,12,1.25);for(let x of [3,28]){line(x,20,x,11,mid,3);spark(x,9)}break;
case 13:blade(3,28,.9);blade(27,27,.8,true);arc([[3,5],[11,12],[21,20],[28,27]]);spark(16,15);break;
case 14:for(let y of [6,14,22]){poly([[1,y+3],[12,y-2],[8,y+2],[1,y+5]],mid);line(3,y+1,10,y-1,hi)}blade(10,28,.82);arc([[12,28],[22,26],[29,20]]);break;
case 15:ring(16,25);skull(16,12,1.15);path([[3,7],[6,14],[9,18]],e,3);path([[29,7],[26,14],[23,18]],e,3);spark(3,5);spark(28,5);break;
case 16:tent([[4,29],[4,21],[9,14],[14,8],[20,6],[25,10],[24,15]]);poly([[19,11],[25,11],[25,20],[22,25],[19,20]],light);rect(20,14,23,17,shadow);spark(26,8);break;
case 17:rupture(16,25);tent([[6,24],[4,17],[5,9],[9,5]]);tent([[15,25],[16,15],[20,5],[25,3]]);tent([[24,26],[28,19],[27,14]]);break;
case 18:ring(16,26);poly([[4,7],[8,3],[13,4],[16,8],[20,4],[25,3],[29,8],[28,15],[22,22],[16,27],[8,19],[3,13]],shadow);poly([[5,8],[9,5],[13,6],[16,10],[21,6],[25,5],[27,9],[26,14],[21,20],[16,24],[9,18],[5,13]],e);path([[6,9],[10,7],[14,10],[17,13],[21,9],[25,7]],hi,2);spark(16,17);break;
case 19:comet(23,8,20,-17);spark(26,4);spark(12,20,1);break;
case 20:poly([[1,27],[4,16],[28,2],[31,8],[29,13],[7,29]],shadow);poly([[2,26],[5,19],[28,4],[29,10],[7,28]],mid);poly([[3,26],[7,22],[28,5],[29,8],[8,27]],e);line(5,25,28,6,hi,2);spark(28,4);break;
case 21:ring(16,25);skull(8,14,.9);ghost(24,12,.9);tent([[16,27],[17,18],[15,10],[17,4]]);break;
case 22:arc([[2,9],[9,4],[22,4],[29,10],[24,16],[10,17],[4,13]]);poly([[18,8],[11,19],[16,19],[12,30],[25,15],[20,15],[24,8]],e);poly([[18,11],[14,18],[18,18],[15,25],[22,16],[18,16],[22,10]],hi);spark(28,16);break;
case 23:rupture(16,24);hammer(13,15,-.65);arc([[2,27],[8,25],[14,27],[22,23],[30,25]]);spark(25,19);break;
case 24:rupture(16,25);hammer(16,15,0);poly([[12,25],[16,21],[20,25],[16,30]],hi);spark(5,18);spark(26,17);break;
case 25:rupture(16,25);tent([[5,26],[4,19],[6,12],[10,9]]);tent([[15,26],[16,17],[13,9],[17,3]]);tent([[25,26],[27,18],[24,11],[28,7]]);spark(20,12);break;
}
let count=0;for(let y=0;y<32;y++)for(let x=0;x<32;x++){const q=c.get(x,y);if(q[3])count++;atlas.put(n%8*32+x,Math.floor(n/8)*32+y,q)}if(count<100)throw Error('Sparse icon '+n);
}
store('textures/gui/weapon_skills/sea_relic_atlas.png',atlas);
return out;
}
if(typeof module!=='undefined')module.exports=art;
if(typeof require!=='undefined'&&typeof module!=='undefined'&&require.main===module){const fs=require('node:fs'),path=require('node:path'),root=path.join(__dirname,'../src/main/resources/assets/slavicmyths');for(const [p,v] of Object.entries(art()))fs.writeFileSync(path.join(root,p),Buffer.from(v.content,'base64'));}
