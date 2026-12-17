// Deterministic native-pixel Znakharstvo folk sprites. No external dependencies.
function folkArt(){
 const effect={
 poison:['#677d35','#a5b84f','leaf'],paralysis:['#a9882f','#e5c762','bolt'],weakness:['#a79972','#d5c9a5','down'],
 necrotic:['#4b4546','#88817b','skull'],sleep:['#766182','#b6a1c8','moon'],mor:['#545d35','#91935e','cross'],
 bleed:['#9e3734','#db6753','drop'],exhaustion:['#766052','#b39b7b','hour'],frost:['#6d98a8','#b9dbe0','snow'],
 heal:['#6a8b46','#bbcf79','flower'],cleanse:['#a4a99b','#e2dfc7','cross'],vital:['#a94b3b','#e2a56d','heart'],
 food:['#a47b3d','#d5b568','grain'],guard:['#63796e','#a6bbaa','shield'],swift:['#708e8d','#add0c5','wing'],
 warm:['#a65834','#e4a35a','flame'],strength:['#975039','#d08a50','bolt'],reflection:['#758b9b','#d5e0dc','snow'],
 hunger:['#98804c','#d1b873','grain'],nightmare:['#5f4c70','#a68ab1','moon'],lift:['#75938a','#bad7bd','up'],
 death:['#54464b','#a29a8c','skull'],immobility:['#8c795d','#c4b393','cross'],blood:['#963e38','#d77860','drop'],
 ghost:['#738a87','#bdcfbf','moon'],rebirth:['#ae843d','#f0cd76','flower'],nature:['#647e40','#b5c775','leaf'],
 last_breath:['#937b60','#e2c7a2','wing'],death_call:['#5f4650','#a88c87','skull'],healer:['#6a8b46','#bbcf79','flower'],
 poisoner:['#677d35','#a5b84f','leaf'],last_chance:['#a08248','#e4c87c','hour'],vampirism:['#963e38','#d77860','drop'],
 cleansing:['#a4a99b','#e2dfc7','cross'],vitality:['#a94b3b','#e2a56d','heart']};
 const motifs={leaf:['011','110','100'],bolt:['010','110','011'],down:['010','111','010'],up:['010','111','010'],skull:['111','101','010'],moon:['110','100','110'],cross:['010','111','010'],drop:['010','111','111'],hour:['111','010','111'],snow:['101','010','101'],flower:['010','111','010'],heart:['101','111','010'],grain:['101','010','101'],shield:['111','101','010'],wing:['100','110','011'],flame:['010','110','111']};
 const P={edge:'#563c2b',wood:'#805338',woodL:'#b58450',woodD:'#69432d',clay:'#9e6142',clayL:'#c48758',clayD:'#794831',cloth:'#c8ae80',clothL:'#e5d1a5',clothD:'#a68a62',red:'#a44335',redL:'#d06c4e',bone:'#e1d3b0',cord:'#987044'};
 const prep=['clay_vessel','herbal_powder','bone_powder','healing_extract','berry_extract','poison_concentrate','cleansing_base','ointment_base','mystic_base','blood_base','powder_protection'];
 const poison=['poison','paralysis','weakness','necrotic','sleep','mor','bleed','exhaustion','frost'];
 const rel=['last_breath','cleanse','food','blood','guard','ghost','rebirth','death_call','nature','frost'];
 const tmpl=['vitality','vampirism','cleansing','healer','poisoner','last_chance'];
 const ids=[...prep,...poison.flatMap(k=>[1,2,3].map(n=>'coating_'+k+(n===1?'':'_'+n))),...['strength','guard','swift','cleanse','food'].map(k=>'decoction_'+k),...Array.from({length:16},(_,i)=>'vitality_'+(1+(i>>2))+'_'+(1+i%4)),...['heal','food','cleanse','guard','swift','warm'].map(k=>'bandage_'+k),...['heal','cleanse','vital','reflection'].map(k=>'staff_'+k),...['heal','cleanse','vital'].map(k=>'charge_'+k),'ritual_needle','doll_blank','doll_bound',...['weakness','immobility','hunger','nightmare','lift','heal','death'].map(k=>'ritual_'+k),...rel.map(k=>'relic_'+k),...tmpl.map(k=>'template_'+k)];
 function canvas(n=16){const d=new Uint8Array(n*n*4);function px(x,y,c){x=Math.round(x);y=Math.round(y);if(x<0||y<0||x>=n||y>=n)return;let i=(y*n+x)*4,v=parseInt(c.slice(1),16);d[i]=v>>16;d[i+1]=v>>8&255;d[i+2]=v&255;d[i+3]=255;}
 function rect(x,y,w,h,c){for(let j=y;j<y+h;j++)for(let i=x;i<x+w;i++)px(i,j,c);}
 function poly(a,c){for(let y=0;y<n;y++)for(let x=0;x<n;x++){let q=false;for(let i=0,j=a.length-1;i<a.length;j=i++){let [xi,yi]=a[i],[xj,yj]=a[j];if((yi>y+.5)!==(yj>y+.5)&&(x+.5<(xj-xi)*(y+.5-yi)/(yj-yi)+xi))q=!q;}if(q)px(x,y,c);}}
 function line(x,y,X,Y,c,w=1){let dx=Math.abs(X-x),sx=x<X?1:-1,dy=-Math.abs(Y-y),sy=y<Y?1:-1,e=dx+dy;while(true){rect(x-Math.floor(w/2),y-Math.floor(w/2),w,w,c);if(x===X&&y===Y)break;let t=2*e;if(t>=dy){e+=dy;x+=sx;}if(t<=dx){e+=dx;y+=sy;}}}
 return {n,d,px,rect,poly,line};}
 function motif(c,k,x,y,color){let m=motifs[k]||motifs.cross;m.forEach((s,j)=>[...s].forEach((v,i)=>{if(v==='1')c.px(x+i,y+j,color)}));}
 function jar(c,e,tier=0,dur=0,kind='jar'){let {rect,poly,px}=c;
 let bowl=kind==='bowl',y=bowl?7:4;
 poly([[5,y],[11,y],[14,y+3],[14,12],[12,14],[4,14],[2,12],[2,y+3]],P.edge);
 poly([[5,y+1],[11,y+1],[13,y+3],[13,12],[11,13],[5,13],[3,12],[3,y+3]],P.clay);
 rect(3,y+4,2,Math.max(1,12-y-4),P.clayL);rect(12,y+4,1,Math.max(1,12-y-4),P.clayD);rect(5,13,6,1,P.clayD);
 rect(4,y,8,1,P.clayL);rect(3,y+1,10,2,P.edge);rect(4,y+1,8,1,e[0]);rect(5,y+1,4,1,e[1]);rect(3,y+3,10,1,P.clayL);
 if(!bowl){rect(4,y+4,8,1,P.clothD);rect(4,y+4,3,1,P.clothL);motif(c,e[2],6,y+5,P.clothL);
 if(tier)for(let i=0;i<tier;i++)px(5+i*2,12,e[1]);if(dur)for(let i=0;i<dur;i++)px(5+i*2,y+4,P.redL);
 }else{rect(5,11,6,1,P.clothD);for(let i=5;i<12;i+=2)px(i,11,P.clothL);}
 }
 function pouch(c,e,tag=true){let {rect,poly,px,line}=c;
 poly([[4,2],[12,2],[11,5],[14,10],[13,13],[11,15],[4,15],[2,12],[3,8],[6,5]],P.edge);
 poly([[5,3],[11,3],[10,5],[13,10],[12,13],[4,14],[3,11],[4,8],[7,5]],P.cloth);
 rect(5,3,1,2,P.clothL);rect(8,3,1,2,P.clothD);rect(5,5,7,1,P.red);line(10,5,12,8,P.redL);
 rect(4,9,1,3,P.clothL);rect(11,10,1,3,P.clothD);rect(5,13,6,1,P.clothD);
 if(tag)motif(c,e[2],6,9,e[0]);else {rect(6,9,3,3,e[0]);px(6,9,e[1]);}
 }
 function parcel(c,e){let {poly,rect,line}=c;poly([[2,5],[8,2],[14,6],[14,11],[8,14],[2,10]],P.edge);poly([[3,5],[8,3],[13,6],[8,10],[3,8]],P.clothL);poly([[3,8],[8,11],[13,7],[13,10],[8,13],[3,10]],P.clothD);line(5,4,11,9,P.red);line(10,4,5,10,P.cord);motif(c,e[2],7,6,e[0]);}
 function bandage(c,e){let {poly,rect,line,px}=c;poly([[3,5],[9,2],[14,5],[14,10],[8,14],[2,10],[2,7]],P.edge);poly([[3,6],[9,3],[13,5],[8,8]],P.clothL);poly([[3,7],[8,9],[13,6],[13,10],[8,13],[3,10]],P.cloth);line(4,8,8,10,P.clothD);line(8,10,12,8,P.clothD);rect(8,5,3,1,e[0]);motif(c,e[2],7,8,e[0]);px(11,6,e[1]);}
 function doll(c,bound){let {rect,poly,line,px}=c;poly([[6,1],[10,1],[12,3],[11,6],[15,7],[15,10],[11,9],[12,14],[9,15],[8,12],[7,15],[4,14],[5,9],[1,10],[1,7],[5,6],[4,3]],P.edge);rect(6,2,4,4,P.clothL);rect(5,3,1,2,P.clothD);rect(10,3,1,2,P.cloth);rect(2,7,12,2,P.cloth);rect(6,6,4,6,P.cloth);rect(5,11,2,3,P.clothL);rect(9,11,2,3,P.clothD);rect(5,6,6,1,P.cord);rect(3,8,1,1,P.clothL);rect(12,8,1,1,P.clothL);if(bound){line(5,6,10,11,P.red);line(10,6,5,11,P.red);rect(5,10,6,1,P.redL);line(11,10,13,13,P.red);}else{rect(6,10,4,1,P.cord);px(8,4,P.cloth);}}
 function needle(c){let {line,rect,px}=c;line(2,14,12,3,P.edge,2);line(2,13,11,4,P.bone);rect(11,2,3,3,P.cord);px(12,3,P.edge);line(13,5,10,8,P.red);line(10,8,13,12,P.red);px(13,13,P.redL);}
 function staff(c,k){let {line,rect,poly,px}=c;let e=effect[k];line(3,29,23,9,P.edge,5);line(4,28,23,9,P.wood,3);line(4,27,22,9,P.woodL);line(22,10,24,4,P.edge,4);line(23,9,24,4,P.woodL,2);line(24,4,28,4,P.edge,4);line(24,4,28,4,P.woodL,2);line(28,4,29,8,P.edge,3);line(28,5,28,8,P.woodL);for(let i=0;i<3;i++)line(14+i,16-i,18+i,20-i,P.clothL,2);line(17,15,20,18,P.red,2);
 if(k==='reflection'){poly([[22,5],[27,5],[29,7],[29,12],[26,15],[22,14],[20,12],[20,7]],P.edge);poly([[22,6],[27,6],[28,8],[28,12],[25,14],[22,13],[21,11],[21,8]],P.woodL);rect(23,8,4,4,'#aec1c0');line(23,10,26,8,'#e1e4d7');line(24,15,24,19,P.cord);rect(23,19,3,3,P.bone);}
 else if(k==='cleanse'){line(26,9,26,15,P.cord);poly([[24,14],[28,14],[29,18],[23,18]],'#9a733b');rect(24,16,4,1,'#d7ad62');px(26,19,P.woodD);line(19,12,19,22,P.clothL,2);line(19,18,19,21,P.red);}
 else{for(let i=0;i<3;i++){line(21,13,17+i*3,5+i*2,'#556337',2);line(17+i*3,6+i*2,15+i*3,8+i*2,e[0],2);line(17+i*3,8+i*2,19+i*3,10+i*2,e[1],2);}line(22,13,24,20,P.cord);if(k==='vital'){for(let i=0;i<3;i++){rect(22+i*2,19+i%2,3,3,P.red);px(22+i*2,19+i%2,P.redL);}}else{for(let i=0;i<3;i++){rect(22+i*2,18+i%2,3,3,P.clothL);px(23+i*2,19+i%2,'#d6ac52');}}}
 }
 function charm(c,e,k){let {rect,poly,line,px}=c;
 if(['nature','food','heal'].includes(k)){line(3,13,12,3,P.edge,2);line(4,12,12,3,P.cord);for(let i=0;i<3;i++){poly([[5+i*2,10-i*2],[2+i*2,7-i*2],[3+i*2,5-i*2],[7+i*2,8-i*2]],e[0]);px(3+i*2,6-i*2,e[1]);}rect(5,10,4,2,P.red);}
 else if(['death_call','last_breath','ghost'].includes(k)){line(7,2,10,2,P.cord,2);line(10,2,12,5,P.cord);poly([[5,5],[11,5],[13,8],[10,14],[7,15],[4,10],[3,7]],P.edge);poly([[5,6],[10,6],[12,8],[9,13],[7,14],[5,10],[4,7]],P.bone);motif(c,e[2],6,8,e[0]);}
 else{line(6,2,10,2,P.red,2);line(6,2,5,5,P.red);line(10,2,11,5,P.red);poly([[5,4],[11,4],[14,8],[13,12],[10,15],[6,15],[2,11],[2,8]],P.edge);poly([[5,5],[11,5],[13,8],[12,12],[10,14],[6,14],[3,11],[3,8]],P.woodL);rect(5,7,6,6,P.wood);motif(c,e[2],6,8,e[1]);px(5,6,P.clothL);px(11,12,P.woodD);}
 }
 function template(c,e){let {rect,poly,line,px}=c;poly([[3,2],[12,2],[14,4],[13,13],[11,14],[3,14],[2,12],[2,4]],P.edge);rect(3,3,9,10,P.cloth);rect(3,3,8,1,P.clothL);rect(4,12,8,1,P.clothD);line(4,4,4,11,P.red);line(11,4,11,11,P.red);motif(c,e[2],6,6,e[0]);rect(7,11,2,2,P.red);px(7,11,P.redL);}
 // Keep the original pixel silhouette; replace the uniform dark stroke with
 // material-specific directional shading. Interior recesses and motifs remain intact.
 function softenOutline(c,id){
   const {n,d}=c, old=d.slice(), edge=0x563c2b;
   const rgb=(x,y)=>{const i=(y*n+x)*4;return old[i]*65536+old[i+1]*256+old[i+2];};
   const visible=(x,y)=>x>=0&&y>=0&&x<n&&y<n&&old[(y*n+x)*4+3]!==0;
   const families={
     clay:[P.clayL,P.clay,P.clayD],
     linen:[P.clothL,P.cloth,P.clothD],
     wood:[P.woodL,P.wood,P.woodD],
     bone:[P.bone,'#c7b797','#ad9c7d'],
     cord:['#c19a67',P.cord,'#81603d']
   };
   const family=id.startsWith('coating_')||id.startsWith('decoction_')||id.startsWith('vitality_')||['clay_vessel','healing_extract','berry_extract','poison_concentrate','ointment_base','blood_base'].includes(id)?'clay':
      id==='ritual_needle'?'bone':
      id.startsWith('staff_')||id==='mystic_base'?'wood':
      id.startsWith('relic_')?(['relic_death_call','relic_last_breath','relic_ghost'].includes(id)?'bone':['relic_nature','relic_food'].includes(id)?'cord':'wood'):'linen';
   const colors=families[family];
   for(let y=0;y<n;y++)for(let x=0;x<n;x++){
     if(!visible(x,y)||rgb(x,y)!==edge)continue;
     // Cardinal neighbours describe the visible face at this edge.
     const left=!visible(x-1,y),right=!visible(x+1,y),top=!visible(x,y-1),bottom=!visible(x,y+1);
     if(!(left||right||top||bottom))continue;
     const shade=top||left?((bottom||right)?1:0):2;
     c.px(x,y,colors[shade]);
   }
   return c;
 }
 function hasDarkOutline(c){
   const {n,d}=c;
   const opaque=(x,y)=>x>=0&&y>=0&&x<n&&y<n&&d[(y*n+x)*4+3]>0;
   for(let y=0;y<n;y++)for(let x=0;x<n;x++){
     const i=(y*n+x)*4;
     if(opaque(x,y)&&d[i]===86&&d[i+1]===60&&d[i+2]===43&&
       (!opaque(x-1,y)||!opaque(x+1,y)||!opaque(x,y-1)||!opaque(x,y+1)))return true;
   }
   return false;
 }
 function render(id){let c=canvas(id.startsWith('staff_')?32:16);let k=id.split('_').slice(1).join('_');
 if(id.startsWith('coating_')){let m=id.match(/^coating_(\w+?)(?:_([23]))?$/);jar(c,effect[m[1]],Number(m[2]||1));}
 else if(id.startsWith('vitality_')){let [,p,d]=id.split('_');jar(c,effect.vital,+p,+d);}
 else if(id.startsWith('decoction_'))jar(c,effect[k],0,0);
 else if(id.startsWith('bandage_'))bandage(c,effect[k]);
 else if(id.startsWith('staff_'))staff(c,k);
 else if(id.startsWith('charge_')){parcel(c,effect[k]);c.rect(9,10,2,2,effect[k][1]);}
 else if(id.startsWith('relic_'))charm(c,effect[k],k);
 else if(id.startsWith('template_'))template(c,effect[k]);
 else if(id==='doll_blank'||id==='doll_bound')doll(c,id.endsWith('bound'));
 else if(id==='ritual_needle')needle(c);
 else if(id.startsWith('ritual_')){pouch(c,effect[k]);c.rect(5,12,6,1,P.red);c.px(7,12,P.redL);}
 else switch(id){
 case 'clay_vessel':{c.poly([[5,3],[11,3],[14,6],[14,12],[12,14],[4,14],[2,12],[2,6]],P.edge);c.poly([[5,4],[11,4],[13,7],[13,12],[11,13],[5,13],[3,12],[3,7]],P.clay);c.rect(4,3,8,1,P.clayL);c.rect(3,4,10,2,P.edge);c.rect(4,4,8,1,P.clayD);c.rect(3,7,2,4,P.clayL);c.rect(12,7,1,5,P.clayD);c.rect(5,11,6,1,P.clayL);c.rect(5,13,6,1,P.clayD);break;}
 case 'herbal_powder':pouch(c,effect.heal);break;case 'bone_powder':pouch(c,effect.cleanse);break;
 case 'healing_extract':jar(c,effect.heal);break;case 'berry_extract':jar(c,effect.bleed);break;
 case 'poison_concentrate':jar(c,effect.poison,0,0);break;case 'cleansing_base':parcel(c,effect.cleanse);break;
 case 'ointment_base':jar(c,effect.cleanse,0,0,'bowl');break;case 'mystic_base':{c.poly([[2,5],[9,2],[14,5],[14,11],[8,14],[2,11]],P.edge);c.poly([[3,5],[9,3],[13,5],[8,8]],P.woodL);c.poly([[3,7],[8,9],[13,6],[13,10],[8,13],[3,10]],P.wood);motif(c,'snow',7,4,P.woodD);c.rect(7,9,2,2,P.cord);break;}
 case 'blood_base':jar(c,effect.blood,0,0,'bowl');break;case 'powder_protection':pouch(c,effect.guard);break;
 default:throw Error(id);}
 return softenOutline(c,id);}
 function block(side){let c=canvas(),{rect,px,line}=c;rect(0,0,16,16,P.wood);for(let y=0;y<16;y++){if(y%5===0)rect(0,y,16,1,P.woodD);else for(let x=0;x<16;x++)if((x*7+y*11)%13===0)px(x,y,P.woodL);}
 if(side==='top'){rect(0,0,16,1,P.woodL);rect(0,15,16,1,P.edge);rect(1,2,7,8,P.cloth);rect(1,2,7,1,P.red);rect(1,9,7,1,P.red);motif(c,'cross',3,5,P.red);rect(10,2,5,5,P.edge);rect(11,3,3,3,P.clay);px(12,4,'#82944a');line(10,7,14,11,P.cord);line(10,10,13,13,'#6d823f',2);px(12,10,'#b4bd72');rect(2,12,4,2,P.bone);line(3,12,6,13,P.red);}
 else{rect(0,0,16,2,P.woodL);rect(0,2,16,1,P.edge);rect(1,3,2,13,P.woodD);rect(13,3,2,13,P.woodD);rect(4,3,8,10,P.cloth);rect(4,3,8,1,P.red);rect(4,11,8,1,P.red);motif(c,'cross',6,6,P.red);rect(4,13,8,1,P.edge);line(0,14,15,14,P.woodD);}return c;}
 const enc='ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/';
 function b64(a){let s='';for(let i=0;i<a.length;i+=3){let v=a[i]<<16|(a[i+1]||0)<<8|(a[i+2]||0);s+=enc[v>>18]+enc[v>>12&63]+(i+1<a.length?enc[v>>6&63]:'=')+(i+2<a.length?enc[v&63]:'=');}return s;}
 function u32(v){return [v>>>24,v>>>16&255,v>>>8&255,v&255];}
 function crc(a){let v=-1;for(let b of a){v^=b;for(let j=0;j<8;j++)v=(v>>>1)^((v&1)?0xedb88320:0);}return (v^-1)>>>0;}
 function chunk(t,d){let a=[...t].map(x=>x.charCodeAt(0)).concat(d);return [...u32(d.length),...a,...u32(crc(a))];}
 function png(c){let a=[];for(let y=0;y<c.n;y++)a.push(0,...c.d.slice(y*c.n*4,(y+1)*c.n*4));let s=1,t=0;for(let v of a){s=(s+v)%65521;t=(t+s)%65521;}let n=a.length,z=[0x78,0x01,1,n&255,n>>8,~n&255,(~n>>8)&255,...a,...u32((t<<16)|s)];return b64([137,80,78,71,13,10,26,10,...chunk('IHDR',[...u32(c.n),...u32(c.n),8,6,0,0,0]),...chunk('IDAT',z),...chunk('IEND',[])]);}
 // All Znakhar items are native single-layer sprites, with normal vanilla edge extrusion.
 // Staffs use the handheld pose; the smaller ritual needle must not resemble a dagger.
 function model(id){
   const staff=id.startsWith('staff_'),needle=id==='ritual_needle';
   const m={parent:staff||needle?'minecraft:item/handheld':'minecraft:item/generated',textures:{layer0:'slavicmyths:item/znakhar_'+id}};
   if(staff||needle){
     const third=staff?0.80:0.48,first=staff?0.60:0.46;
     const hand=(rotation,translation,s)=>({rotation,translation,scale:[s,s,s]});
     m.display={
       thirdperson_righthand:hand([0,-90,55],[0,staff?4:2.5,0.5],third),
       thirdperson_lefthand:hand([0,90,-55],[0,staff?4:2.5,0.5],third),
       firstperson_righthand:hand([0,-90,25],[1.13,staff?3.2:2.2,1.13],first),
       firstperson_lefthand:hand([0,90,-25],[1.13,staff?3.2:2.2,1.13],first)
     };
   }
   return JSON.stringify(m,null,2)+'\n';
 }
 return {ids,render,block,png,model,hasDarkOutline};
}
if(typeof module!=='undefined')module.exports=folkArt;
if(typeof require!=='undefined' && require.main===module){
 const fs=require('node:fs'),path=require('node:path'),assert=require('node:assert/strict');
 const art=folkArt(), root=path.resolve(__dirname,'..','src','main','resources','assets','slavicmyths'), check=process.argv.includes('--check');
 const seen=new Set();let count=0;
 function file(p,data){p=path.join(root,p);if(check)assert.deepEqual(fs.readFileSync(p),data,p);else{fs.mkdirSync(path.dirname(p),{recursive:true});fs.writeFileSync(p,data);}count++;}
 for(const id of art.ids){let sprite=art.render(id),b=art.png(sprite);assert(!art.hasDarkOutline(sprite),'Uniform dark outline '+id);assert(!seen.has(b),'Duplicate sprite '+id);seen.add(b);
 assert(sprite.d.some((v,i)=>i%4===3&&v===255),'Empty '+id);
 assert(sprite.d.some((v,i)=>i%4===3&&v===0),'No transparency '+id);
 file('textures/item/znakhar_'+id+'.png',Buffer.from(b,'base64'));
 const model=JSON.parse(art.model(id));
 assert(['minecraft:item/generated','minecraft:item/handheld'].includes(model.parent),'Non-vanilla item geometry '+id);
 assert(!model.elements&&!model.overrides&&Object.keys(model.textures).join(',')==='layer0','Non-sprite geometry '+id);
 file('models/item/znakhar_'+id+'.json',Buffer.from(art.model(id)));}
 for(const side of ['top','side'])file('textures/block/znakhar_table_'+side+'.png',Buffer.from(art.png(art.block(side)),'base64'));
 console.log('Znakhar folk art: '+(check?'verified ':'written ')+count+' files; '+seen.size+' unique item sprites');
}

