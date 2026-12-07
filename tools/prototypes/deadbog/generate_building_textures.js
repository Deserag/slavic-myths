// Deterministic initial 16x16 building textures. Node.js, run from repository root.
function png(kind){
 const W=16,H=16,raw=[];let seed=kind.split("").reduce((a,c)=>Math.imul(a,31)+c.charCodeAt(0)|0,17);
 const rand=()=>{seed=(Math.imul(seed,1664525)+1013904223)|0;return (seed>>>0)/4294967296};
 for(let y=0;y<H;y++){raw.push(0);for(let x=0;x<W;x++){let v=Math.floor(rand()*17)-8,alpha=255,rgb=kind.startsWith("black")?[47,47,51]:[73,78,61];
 if(kind.includes("bricks")){const offset=y<8?0:4;let seam=y%8===0||(x+offset)%8===0;if(seam)v-=24;else if(y%8===1||(x+offset)%8===1)v+=10;
 if(kind.includes("cracked")&&(x===3+Math.floor(y/3)%5||y===5&&x>3&&x<8||x===12-Math.floor(y/4)))v-=33;
 if(kind.includes("mossy")&&((x*7+y*13+x*y)%17<5||x<3&&y>7))rgb=[71,91,40];}
 if(kind.endsWith("carved")){let d=Math.max(Math.abs(x-7.5),Math.abs(y-7.5));v+=Math.floor(d)%3===0?-25:12;if((x+y)%11===0&&d>5)v-=8;}
 if(kind.startsWith("door")||kind==="trapdoor"){
  rgb=[78,57,38];v+=x%4===0?-19:x%4===1?10:0;
  let xx=x,yy=y;if(kind==="door_item"){if(x<4||x>11||y<1||y>14)alpha=0;xx=(x-4)*2;yy=(y-1)*2;}
  if(kind==="door_top"||kind==="door_item"&&yy<16){if(xx>3&&xx<12&&yy>3&&yy<10&&(xx%4===1||xx%4===2))alpha=0;}
  if(kind==="trapdoor"){if(y>3&&y<12&&x>3&&x<12&&(x%5===1||x%5===2)&&(y%5===1||y%5===2))alpha=0; if(y<2||y>13||x<2||x>13)v-=15;}
  if((kind==="door_bottom"&&x===12&&y===3)||(kind==="door_item"&&x===10&&y===8))rgb=[150,137,104];
  if(alpha&&((x*7+y*13)%31<3))rgb=[70,80,40];
 }
 raw.push(...rgb.map(c=>Math.max(0,Math.min(255,c+v))),alpha);}}
 const be=n=>[(n>>>24)&255,(n>>>16)&255,(n>>>8)&255,n&255],chunk=(name,body)=>{const a=[...name].map(x=>x.charCodeAt(0)).concat(body);let crc=-1;for(const b of a){crc^=b;for(let i=0;i<8;i++)crc=(crc>>>1)^((crc&1)?0xedb88320:0);}return [...be(body.length),...a,...be((crc^-1)>>>0)]};
 let a=1,b=0;for(const v of raw){a=(a+v)%65521;b=(b+a)%65521;}let n=raw.length,z=[0x78,0x01,1,n&255,n>>>8,255-(n&255),255-(n>>>8),...raw,...be((b<<16)|a)];return [137,80,78,71,13,10,26,10,...chunk("IHDR",[...be(W),...be(H),8,6,0,0,0]),...chunk("IDAT",z),...chunk("IEND",[])];
}
const fs=require('node:fs');
const dir='src/main/resources/assets/slavicmyths/textures/';
for(const [id,kind] of [["block/deadbog_stone_bricks","stone_bricks"],["block/deadbog_stone_cracked_bricks","stone_cracked_bricks"],["block/deadbog_stone_mossy_bricks","stone_mossy_bricks"],["block/deadbog_stone_carved","stone_carved"],["block/deadbog_black_slate_bricks","black_slate_bricks"],["block/deadbog_black_slate_cracked_bricks","black_slate_cracked_bricks"],["block/deadbog_black_slate_mossy_bricks","black_slate_mossy_bricks"],["block/deadbog_black_slate_carved","black_slate_carved"],["block/deadbog_rotten_door_top","door_top"],["block/deadbog_rotten_door_bottom","door_bottom"],["block/deadbog_rotten_trapdoor","trapdoor"],["item/deadbog_rotten_door","door_item"]]) { fs.mkdirSync(require('node:path').dirname(dir+id),{recursive:true}); fs.writeFileSync(dir+id+'.png',Buffer.from(png(kind))); }
