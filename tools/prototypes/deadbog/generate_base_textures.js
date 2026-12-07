// Deterministic initial 16x16 PNGs. Node.js, run from repository root.
function png(kind){
 const W=16,H=16,base={soil:[66,48,35],peat:[49,34,25],mire:[54,51,37],moss:[81,94,42],stone:[69,74,58],slate:[43,43,48],roots:[71,76,58],bark:[65,48,33],planks:[86,63,41],vbrick:[76,80,65],vplanks:[86,63,41],carved:[76,80,65],pillar:[76,80,65],bark_top:[91,70,44],pillar_top:[77,81,66]}[kind];if(!base)throw Error(kind);
 let seed=kind.split("").reduce((a,c)=>Math.imul(a,31)+c.charCodeAt(0)|0,17),raw=[];
 function rand(){seed=(Math.imul(seed,1664525)+1013904223)|0;return (seed>>>0)/4294967296}
 for(let y=0;y<H;y++){raw.push(0);for(let x=0;x<W;x++){let v=Math.floor(rand()*21)-10,rgb=base.slice();let moss=((x*7+y*13+(x*y)%19)%23)<5;
 if(kind==="soil"||kind==="peat"){if(moss)rgb=kind==="soil"?[79,80,39]:[82,59,39];if((x+y*3)%17===0)v-=13;}
 if(kind==="mire"){if((x+y*3)%13<2)rgb=[73,92,77];else if(moss)rgb=[70,78,43];}
 if(kind==="moss"){if(moss)rgb=[106,117,51];else if((x+3*y)%9===0)rgb=[51,64,32];}
 if(kind==="stone"&&moss)rgb=[75,85,50];
 if(kind==="slate")v+=y%4===0?-14:y%4===1?10:0;
 if(kind==="roots"){if(Math.abs(x-((Math.floor(y/3)*2+3)%16))<=1||Math.abs(x-(12-Math.floor(y/4)))<=1)rgb=[91,61,38];else if(moss)rgb=[78,91,46];}
 if(kind==="bark"){v+=x%4===0?-15:x%4===1?9:0;if(moss)rgb=[74,85,41];}
 if(kind==="bark_top"){let d=Math.max(Math.abs(x-7.5),Math.abs(y-7.5));v+=Math.floor(d)%3===0?-17:7;if(d>6.5)rgb=[56,43,31];}
 if(kind==="planks"||kind==="vplanks"){v+=y%4===0?-23:y%4===1?8:0;if(x===(y<8?5:12))v-=13;}
 if(kind==="vbrick"){if(y%8===0||x===(y<8?8:4))v-=27;else if(y%8===1)v+=12;}
 if(kind==="carved"){let d=Math.max(Math.abs(x-7.5),Math.abs(y-7.5));v+=Math.floor(d)%3===0?-24:9;}
 if(kind==="pillar"){v+=x%5===0?-19:x%5===1?11:0;if(y<2||y>13)v+=14;}
 if(kind==="pillar_top"){let d=Math.max(Math.abs(x-7.5),Math.abs(y-7.5));v+=d>5?-13:9;}
 if(["vbrick","vplanks","carved","pillar","pillar_top"].includes(kind)){let a=3+Math.floor(y/3)%3,b=12-Math.floor(y/4)%3;if(Math.abs(x-a)<=1||x===b||((y%4===1)&&Math.abs(x-a)<=3))rgb=[79,95,38];}
 raw.push(...rgb.map(c=>Math.max(0,Math.min(255,c+v))));}}
 const be=n=>[(n>>>24)&255,(n>>>16)&255,(n>>>8)&255,n&255];const chunk=(name,body)=>{const a=[...name].map(x=>x.charCodeAt(0)).concat(body);let crc=-1;for(const b of a){crc^=b;for(let i=0;i<8;i++)crc=(crc>>>1)^((crc&1)?0xedb88320:0);}return [...be(body.length),...a,...be((crc^-1)>>>0)]};
 let a=1,b=0;for(const v of raw){a=(a+v)%65521;b=(b+a)%65521;}let n=raw.length;let z=[0x78,0x01,1,n&255,n>>>8,255-(n&255),255-(n>>>8),...raw,...be((b<<16)|a)];return [137,80,78,71,13,10,26,10,...chunk("IHDR",[...be(W),...be(H),8,2,0,0,0]),...chunk("IDAT",z),...chunk("IEND",[])];
}
const fs=require('node:fs');
const dir='src/main/resources/assets/slavicmyths/textures/block/';
fs.mkdirSync(dir,{recursive:true});
for(const [id,kind] of [["deadbog_peat_soil","soil"],["deadbog_peat","peat"],["deadbog_mire","mire"],["deadbog_moss","moss"],["deadbog_stone","stone"],["deadbog_black_slate","slate"],["deadbog_rooted_stone","roots"],["deadbog_rotten_log","bark"],["deadbog_rotten_log_top","bark_top"],["deadbog_rotten_planks","planks"],["deadbog_vined_bricks","vbrick"],["deadbog_vined_planks","vplanks"],["deadbog_vined_carved","carved"],["deadbog_vined_pillar","pillar"],["deadbog_vined_pillar_top","pillar_top"]]) fs.writeFileSync(dir+id+'.png',Buffer.from(png(kind)));
