// Deterministic initial RGBA 16x16 plant textures.
function png(kind){
 const W=16,H=16,px=Array.from({length:256},()=>[0,0,0,0]);let seed=kind.split("").reduce((a,c)=>Math.imul(a,31)+c.charCodeAt(0)|0,17);
 const rand=()=>{seed=(Math.imul(seed,1664525)+1013904223)|0;return(seed>>>0)/4294967296};
 const dot=(x,y,c)=>{if(x>=0&&x<16&&y>=0&&y<16){let d=Math.floor(rand()*13)-6;px[y*16+x]=[...c.map(v=>Math.max(0,Math.min(255,v+d))),255];}};
 const line=(x,y,a,b,c)=>{let n=Math.max(Math.abs(a-x),Math.abs(b-y));for(let i=0;i<=n;i++)dot(Math.round(x+(a-x)*i/Math.max(1,n)),Math.round(y+(b-y)*i/Math.max(1,n)),c)};
 const rect=(x,y,w,h,c)=>{for(let j=y;j<y+h;j++)for(let i=x;i<x+w;i++)dot(i,j,c)};
 const dark=[47,70,30],green=[77,102,39],bright=[106,129,53],cyan=[85,214,178],cyanDeep=[40,110,93];
 if(kind.endsWith("_vine")){
   const ghost=kind==="ghost_vine",thorn=kind==="thorn_vine";
   const c=thorn?[82,55,34]:ghost?cyanDeep:dark;
   const xs=thorn?[7,7,8,9,10,9,8,7,6,6,7,8,9,8,7,7]:[7,7,8,8,9,8,8,7,7,6,6,7,7,8,8,7];
   for(let y=0;y<16;y++){dot(xs[y],y,c);dot(xs[y]+1,y,thorn?[115,76,45]:ghost?[61,151,121]:green);}
   for(let y of [2,6,10,13]){let side=(y%3===0?-1:1),x=xs[y];line(x,y,x+side*4,y+2,ghost?cyanDeep:green);if(thorn){line(x+side*2,y+1,x+side*4,y-1,[176,140,98]);dot(x+side*4,y-1,[206,174,128]);}else{rect(x+side*4-1,y+1,3,3,ghost?cyan:bright);dot(x+side*5,y+3,ghost?[179,250,222]:green);}}
 }else if(kind==="hanging_moss"){for(let x=2;x<15;x+=2){let len=5+Math.floor(rand()*10);for(let y=0;y<len;y++){dot(x,y,y%3?green:bright);if(y<5||y%4===0)dot(x-1,y,dark);}}}
 else if(kind==="lightflower"){line(7,15,7,4,dark);line(7,11,3,7,green);line(8,12,12,8,green);for(const [x,y] of [[7,3],[6,4],[8,4],[7,5],[5,4],[9,4],[3,7],[12,8]]){dot(x,y,cyan);dot(x,y-1,[165,246,216]);}dot(7,4,[220,255,225]);}
 else if(kind==="black_reed"){for(const [x,h] of [[4,11],[8,14],[12,9]]){line(x,15,x,16-h,green);rect(x-1,16-h,3,4,[66,46,29]);line(x,13,x-3,9,dark);line(x,14,x+2,10,bright);}}
 else if(kind==="bracket_fungus"){for(let y=0;y<16;y++)for(let x=0;x<16;x++){let shade=y<3||y>12?[151,111,65]:[101,62,33];if(y%5===0)shade=[175,137,84];dot(x,y,shade);}}
 else if(kind==="bog_lily"){for(let y=0;y<16;y++)for(let x=0;x<16;x++){let shade=(x===7||x===8||y===7||y===8)?[96,119,51]:[65,85,36];dot(x,y,shade);}}
 const raw=[];for(let y=0;y<16;y++){raw.push(0);for(let x=0;x<16;x++)raw.push(...px[y*16+x]);}
 const be=n=>[(n>>>24)&255,(n>>>16)&255,(n>>>8)&255,n&255],chunk=(name,body)=>{const a=[...name].map(x=>x.charCodeAt(0)).concat(body);let crc=-1;for(const b of a){crc^=b;for(let i=0;i<8;i++)crc=(crc>>>1)^((crc&1)?0xedb88320:0);}return [...be(body.length),...a,...be((crc^-1)>>>0)]};
 let a=1,b=0;for(const v of raw){a=(a+v)%65521;b=(b+a)%65521;}let n=raw.length,z=[0x78,0x01,1,n&255,n>>>8,255-(n&255),255-(n>>>8),...raw,...be((b<<16)|a)];return [137,80,78,71,13,10,26,10,...chunk("IHDR",[...be(W),...be(H),8,6,0,0,0]),...chunk("IDAT",z),...chunk("IEND",[])];
}
const fs=require('node:fs');
const dir='src/main/resources/assets/slavicmyths/textures/block/';
fs.mkdirSync(dir,{recursive:true});
for(const kind of ["bog_vine","ghost_vine","thorn_vine","lightflower","black_reed","hanging_moss","bracket_fungus","bog_lily"]) fs.writeFileSync(dir+'deadbog_'+kind+'.png',Buffer.from(png(kind)));
