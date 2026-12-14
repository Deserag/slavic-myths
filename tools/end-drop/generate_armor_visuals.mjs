// Deterministic armor source. Run from repository root with Node.js.
import fs from 'node:fs';
const root='src/main/resources/assets/slavicmyths/';
const oldDev={"parts":[{"slot":"chest","bone":"body","name":"tendril_-1_0_0","mat":2,"offset":[-0.75,-1.225,-0.75],"size":[1.5,2.45,1.5],"pivot":[-2.5,2.2,3.2],"rotation":[0.32,-0.32,-0.54],"animation":"tendril"},{"slot":"chest","bone":"body","name":"tendril_-1_0_1","mat":3,"offset":[-0.7,-1.165,-0.75],"size":[1.4,2.33,1.5],"pivot":[-3.885738684473271,3.442200344609342,3.9000000000000004],"rotation":[0.4368255026925951,-0.32,-0.54],"animation":"tendril"},{"slot":"chest","bone":"body","name":"tendril_-1_0_2","mat":3,"offset":[-0.65,-1.105,-0.75],"size":[1.3,2.21,1.5],"pivot":[-5.246530612342614,4.356010568108346,4.6],"rotation":[0.5352068272698568,-0.32,-0.54],"animation":"tendril"},{"slot":"chest","bone":"body","name":"tendril_-1_0_3","mat":3,"offset":[-0.6,-1.0450000000000002,-0.75],"size":[1.2,2.0900000000000003,1.5],"pivot":[-6.56045393535641,4.699854300574916,5.3],"rotation":[0.5996117257901679,-0.32,-0.54],"animation":"tendril"},{"slot":"chest","bone":"body","name":"tendril_-1_0_4","mat":2,"offset":[-0.55,-0.9850000000000001,-0.75],"size":[1.1,1.9700000000000002,1.5],"pivot":[-7.811269837993076,4.3828324487687915,6],"rotation":[0.6198720809124516,-0.32,-0.54],"animation":"tendril"},{"slot":"chest","bone":"body","name":"tendril_-1_0_5","mat":3,"offset":[-0.5,-0.925,-0.75],"size":[1,1.85,1.5],"pivot":[-8.990391568124362,3.4887534295536606,6.7],"rotation":[0.5927892280477045,-0.32,-0.54],"animation":"tendril"},{"slot":"chest","bone":"body","name":"tendril_-1_0_6","mat":3,"offset":[-0.44999999999999996,-0.8650000000000001,-0.75],"size":[0.8999999999999999,1.7300000000000002,1.5],"pivot":[-10.097925619989324,2.25397743931524,7.3999999999999995],"rotation":[0.5226389541653452,-0.32,-0.54],"animation":"tendril"},{"slot":"chest","bone":"body","name":"tendril_-1_1_0","mat":2,"offset":[-0.75,-1.225,-0.75],"size":[1.5,2.45,1.5],"pivot":[-2.76,4.3388005166533485,3.3600000000000003],"rotation":[0.32,-0.32,-0.54],"animation":"tendril"},{"slot":"chest","bone":"body","name":"tendril_-1_1_1","mat":1,"offset":[-0.7,-1.165,-0.75],"size":[1.4,2.33,1.5],"pivot":[-4.145738684473271,5.42786457431724,4.0600000000000005],"rotation":[0.4368255026925951,-0.32,-0.54],"animation":"tendril"},{"slot":"chest","bone":"body","name":"tendril_-1_1_2","mat":1,"offset":[-0.65,-1.105,-0.75],"size":[1.3,2.21,1.5],"pivot":[-5.506530612342614,6.0337113542382985,4.76],"rotation":[0.5352068272698568,-0.32,-0.54],"animation":"tendril"},{"slot":"chest","bone":"body","name":"tendril_-1_1_3","mat":1,"offset":[-0.6,-1.0450000000000002,-0.75],"size":[1.2,2.0900000000000003,1.5],"pivot":[-6.82045393535641,5.996178207697286,5.46],"rotation":[0.5996117257901679,-0.32,-0.54],"animation":"tendril"},{"slot":"chest","bone":"body","name":"tendril_-1_1_4","mat":2,"offset":[-0.55,-0.9850000000000001,-0.75],"size":[1.1,1.9700000000000002,1.5],"pivot":[-8.071269837993075,5.325187458892341,6.16],"rotation":[0.6198720809124516,-0.32,-0.54],"animation":"tendril"},{"slot":"chest","bone":"body","name":"tendril_-1_1_5","mat":1,"offset":[-0.5,-0.925,-0.75],"size":[1,1.85,1.5],"pivot":[-9.25039156812436,4.198123323034956,6.86],"rotation":[0.5927892280477045,-0.32,-0.54],"animation":"tendril"},{"slot":"chest","bone":"body","name":"tendril_-1_1_6","mat":1,"offset":[-0.44999999999999996,-0.8650000000000001,-0.75],"size":[0.8999999999999999,1.7300000000000002,1.5],"pivot":[-10.357925619989324,2.91293832419219,7.56],"rotation":[0.5226389541653452,-0.32,-0.54],"animation":"tendril"},{"slot":"chest","bone":"body","name":"tendril_-1_2_0","mat":2,"offset":[-0.75,-1.225,-0.75],"size":[1.5,2.45,1.5],"pivot":[-3.02,6.411606183487589,3.52],"rotation":[0.32,-0.32,-0.54],"animation":"tendril"},{"slot":"chest","bone":"body","name":"tendril_-1_2_1","mat":3,"offset":[-0.7,-1.165,-0.75],"size":[1.4,2.33,1.5],"pivot":[-4.40573868447327,7.250251105441263,4.22],"rotation":[0.4368255026925951,-0.32,-0.54],"animation":"tendril"},{"slot":"chest","bone":"body","name":"tendril_-1_2_2","mat":3,"offset":[-0.65,-1.105,-0.75],"size":[1.3,2.21,1.5],"pivot":[-5.766530612342614,7.494015953297934,4.92],"rotation":[0.5352068272698568,-0.32,-0.54],"animation":"tendril"},{"slot":"chest","bone":"body","name":"tendril_-1_2_3","mat":3,"offset":[-0.6,-1.0450000000000002,-0.75],"size":[1.2,2.0900000000000003,1.5],"pivot":[-7.0804539353564095,7.078458651946708,5.619999999999999],"rotation":[0.5996117257901679,-0.32,-0.54],"animation":"tendril"},{"slot":"chest","bone":"body","name":"tendril_-1_2_4","mat":2,"offset":[-0.55,-0.9850000000000001,-0.75],"size":[1.1,1.9700000000000002,1.5],"pivot":[-8.331269837993077,6.113436611354678,6.32],"rotation":[0.6198720809124516,-0.32,-0.54],"animation":"tendril"},{"slot":"chest","bone":"body","name":"tendril_-1_2_5","mat":3,"offset":[-0.5,-0.925,-0.75],"size":[1,1.85,1.5],"pivot":[-9.510391568124362,4.85406464143105,7.02],"rotation":[0.5927892280477045,-0.32,-0.54],"animation":"tendril"},{"slot":"chest","bone":"body","name":"tendril_-1_2_6","mat":3,"offset":[-0.44999999999999996,-0.8650000000000001,-0.75],"size":[0.8999999999999999,1.7300000000000002,1.5],"pivot":[-10.617925619989323,3.633272382326782,7.719999999999999],"rotation":[0.5226389541653452,-0.32,-0.54],"animation":"tendril"},{"slot":"chest","bone":"body","name":"tendril_1_0_0","mat":2,"offset":[-0.75,-1.225,-0.75],"size":[1.5,2.45,1.5],"pivot":[2.5,2.2,3.2],"rotation":[0.32,0.32,0.54],"animation":"tendril"},{"slot":"chest","bone":"body","name":"tendril_1_0_1","mat":3,"offset":[-0.7,-1.165,-0.75],"size":[1.4,2.33,1.5],"pivot":[3.885738684473271,3.442200344609342,3.9000000000000004],"rotation":[0.4368255026925951,0.32,0.54],"animation":"tendril"},{"slot":"chest","bone":"body","name":"tendril_1_0_2","mat":3,"offset":[-0.65,-1.105,-0.75],"size":[1.3,2.21,1.5],"pivot":[5.246530612342614,4.356010568108346,4.6],"rotation":[0.5352068272698568,0.32,0.54],"animation":"tendril"},{"slot":"chest","bone":"body","name":"tendril_1_0_3","mat":3,"offset":[-0.6,-1.0450000000000002,-0.75],"size":[1.2,2.0900000000000003,1.5],"pivot":[6.56045393535641,4.699854300574916,5.3],"rotation":[0.5996117257901679,0.32,0.54],"animation":"tendril"},{"slot":"chest","bone":"body","name":"tendril_1_0_4","mat":2,"offset":[-0.55,-0.9850000000000001,-0.75],"size":[1.1,1.9700000000000002,1.5],"pivot":[7.811269837993076,4.3828324487687915,6],"rotation":[0.6198720809124516,0.32,0.54],"animation":"tendril"},{"slot":"chest","bone":"body","name":"tendril_1_0_5","mat":3,"offset":[-0.5,-0.925,-0.75],"size":[1,1.85,1.5],"pivot":[8.990391568124362,3.4887534295536606,6.7],"rotation":[0.5927892280477045,0.32,0.54],"animation":"tendril"},{"slot":"chest","bone":"body","name":"tendril_1_0_6","mat":3,"offset":[-0.44999999999999996,-0.8650000000000001,-0.75],"size":[0.8999999999999999,1.7300000000000002,1.5],"pivot":[10.097925619989324,2.25397743931524,7.3999999999999995],"rotation":[0.5226389541653452,0.32,0.54],"animation":"tendril"},{"slot":"chest","bone":"body","name":"tendril_1_1_0","mat":2,"offset":[-0.75,-1.225,-0.75],"size":[1.5,2.45,1.5],"pivot":[2.76,4.3388005166533485,3.3600000000000003],"rotation":[0.32,0.32,0.54],"animation":"tendril"},{"slot":"chest","bone":"body","name":"tendril_1_1_1","mat":1,"offset":[-0.7,-1.165,-0.75],"size":[1.4,2.33,1.5],"pivot":[4.145738684473271,5.42786457431724,4.0600000000000005],"rotation":[0.4368255026925951,0.32,0.54],"animation":"tendril"},{"slot":"chest","bone":"body","name":"tendril_1_1_2","mat":1,"offset":[-0.65,-1.105,-0.75],"size":[1.3,2.21,1.5],"pivot":[5.506530612342614,6.0337113542382985,4.76],"rotation":[0.5352068272698568,0.32,0.54],"animation":"tendril"},{"slot":"chest","bone":"body","name":"tendril_1_1_3","mat":1,"offset":[-0.6,-1.0450000000000002,-0.75],"size":[1.2,2.0900000000000003,1.5],"pivot":[6.82045393535641,5.996178207697286,5.46],"rotation":[0.5996117257901679,0.32,0.54],"animation":"tendril"},{"slot":"chest","bone":"body","name":"tendril_1_1_4","mat":2,"offset":[-0.55,-0.9850000000000001,-0.75],"size":[1.1,1.9700000000000002,1.5],"pivot":[8.071269837993075,5.325187458892341,6.16],"rotation":[0.6198720809124516,0.32,0.54],"animation":"tendril"},{"slot":"chest","bone":"body","name":"tendril_1_1_5","mat":1,"offset":[-0.5,-0.925,-0.75],"size":[1,1.85,1.5],"pivot":[9.25039156812436,4.198123323034956,6.86],"rotation":[0.5927892280477045,0.32,0.54],"animation":"tendril"},{"slot":"chest","bone":"body","name":"tendril_1_1_6","mat":1,"offset":[-0.44999999999999996,-0.8650000000000001,-0.75],"size":[0.8999999999999999,1.7300000000000002,1.5],"pivot":[10.357925619989324,2.91293832419219,7.56],"rotation":[0.5226389541653452,0.32,0.54],"animation":"tendril"},{"slot":"chest","bone":"body","name":"tendril_1_2_0","mat":2,"offset":[-0.75,-1.225,-0.75],"size":[1.5,2.45,1.5],"pivot":[3.02,6.411606183487589,3.52],"rotation":[0.32,0.32,0.54],"animation":"tendril"},{"slot":"chest","bone":"body","name":"tendril_1_2_1","mat":3,"offset":[-0.7,-1.165,-0.75],"size":[1.4,2.33,1.5],"pivot":[4.40573868447327,7.250251105441263,4.22],"rotation":[0.4368255026925951,0.32,0.54],"animation":"tendril"},{"slot":"chest","bone":"body","name":"tendril_1_2_2","mat":3,"offset":[-0.65,-1.105,-0.75],"size":[1.3,2.21,1.5],"pivot":[5.766530612342614,7.494015953297934,4.92],"rotation":[0.5352068272698568,0.32,0.54],"animation":"tendril"},{"slot":"chest","bone":"body","name":"tendril_1_2_3","mat":3,"offset":[-0.6,-1.0450000000000002,-0.75],"size":[1.2,2.0900000000000003,1.5],"pivot":[7.0804539353564095,7.078458651946708,5.619999999999999],"rotation":[0.5996117257901679,0.32,0.54],"animation":"tendril"},{"slot":"chest","bone":"body","name":"tendril_1_2_4","mat":2,"offset":[-0.55,-0.9850000000000001,-0.75],"size":[1.1,1.9700000000000002,1.5],"pivot":[8.331269837993077,6.113436611354678,6.32],"rotation":[0.6198720809124516,0.32,0.54],"animation":"tendril"},{"slot":"chest","bone":"body","name":"tendril_1_2_5","mat":3,"offset":[-0.5,-0.925,-0.75],"size":[1,1.85,1.5],"pivot":[9.510391568124362,4.85406464143105,7.02],"rotation":[0.5927892280477045,0.32,0.54],"animation":"tendril"},{"slot":"chest","bone":"body","name":"tendril_1_2_6","mat":3,"offset":[-0.44999999999999996,-0.8650000000000001,-0.75],"size":[0.8999999999999999,1.7300000000000002,1.5],"pivot":[10.617925619989323,3.633272382326782,7.719999999999999],"rotation":[0.5226389541653452,0.32,0.54],"animation":"tendril"},{"slot":"chest","bone":"body","name":"tail_0","mat":2,"offset":[-1.15,-1.15,-0.75],"size":[2.3,2.3,1.65],"pivot":[0,10.4,3.4],"rotation":[0.12,0,0.05],"animation":"tail"},{"slot":"chest","bone":"body","name":"tail_1","mat":1,"offset":[-1.085,-1.085,-0.75],"size":[2.17,2.17,1.65],"pivot":[0.32734443462130397,10.871849840924177,4.2299999999999995],"rotation":[0.12,0.12,0.05],"animation":"tail"},{"slot":"chest","bone":"body","name":"tail_2","mat":1,"offset":[-1.02,-1.02,-0.75],"size":[2.04,2.04,1.65],"pivot":[0.6389091975989994,11.295793162043589,5.06],"rotation":[0.12,0.24,0.05],"animation":"tail"},{"slot":"chest","bone":"body","name":"tail_3","mat":2,"offset":[-0.9549999999999998,-0.9549999999999998,-0.75],"size":[1.9099999999999997,1.9099999999999997,1.65],"pivot":[0.9196752779601507,11.628787352451498,5.89],"rotation":[0.12,0.36,0.05],"animation":"tail"},{"slot":"chest","bone":"body","name":"tail_4","mat":1,"offset":[-0.8899999999999999,-0.8899999999999999,-0.75],"size":[1.7799999999999998,1.7799999999999998,1.65],"pivot":[1.156108318348454,11.837023790433838,6.72],"rotation":[0.12,0.48,0.05],"animation":"tail"},{"slot":"chest","bone":"body","name":"tail_5","mat":1,"offset":[-0.825,-0.825,-0.75],"size":[1.65,1.65,1.65],"pivot":[1.3368110400921531,11.899360404562259,7.549999999999999],"rotation":[0.12,0.6,0.05],"animation":"tail"},{"slot":"chest","bone":"body","name":"tail_6","mat":2,"offset":[-0.7599999999999999,-0.7599999999999999,-0.75],"size":[1.5199999999999998,1.5199999999999998,1.65],"pivot":[1.4530726501773978,11.809468210527989,8.379999999999999],"rotation":[0.12,0.72,0.05],"animation":"tail"},{"slot":"chest","bone":"body","name":"tail_7","mat":1,"offset":[-0.6949999999999998,-0.6949999999999998,-0.75],"size":[1.3899999999999997,1.3899999999999997,1.65],"pivot":[1.4992887459082187,11.57647388762663,9.209999999999999],"rotation":[0.12,0.84,0.05],"animation":"tail"},{"slot":"chest","bone":"body","name":"tail_8","mat":1,"offset":[-0.6299999999999999,-0.6299999999999999,-0.75],"size":[1.2599999999999998,1.2599999999999998,1.65],"pivot":[1.4732314757064278,11.22403315464069,10.04],"rotation":[0.12,0.96,0.05],"animation":"tail"}]};
function build(name,old){
 const kind=name==="end_wanderer"?"wanderer":name==="end_lord"?"lord":name==="academy_magister"?"mage":name;
 const mor=kind==="creator"||kind==="devourer",dev=kind==="devourer",wander=kind==="wanderer",lord=kind==="lord",mage=kind==="mage";
 const parts=[];let serial=0;
 const round=x=>Math.round(x*1000)/1000;
 function add(slot,bone,label,mat,o,s,p=[0,0,0],r=[0,0,0],animation="",group=""){
  if(s.some(v=>v<=0))throw Error(label);
  parts.push({slot,bone,name:label+"_"+serial++,mat,offset:o.map(round),size:s.map(round),pivot:p.map(round),rotation:r.map(round),animation,...(group?{group}:{})});
 }
 const H=(label,m,o,s,p,r)=>add("head","head",label,m,o,s,p,r);
 const B=(label,m,o,s,p,r,anim,g)=>add("chest","body",label,m,o,s,p,r,anim,g);
 const sideBox=(f,side,label,m,x,y,z,w,h,d)=>f(label,m,[side<0?-x-w:x,y,z],[w,h,d]);
 function strip(f,label,m,x,y,z,len,h,depth,angle){
  f(label,m,[-len/2,-h/2,-depth/2],[len,h,depth],[x,y,z],[0,0,angle]);
 }
 function gem(f,label,x,y,z,size){
  const n=size*.7071;
  f(label+"_bezel",3,[-n/2,-n/2,-.33],[n,n,.66],[x,y,z],[0,0,Math.PI/4]);
  f(label+"_rim",2,[-n*.39,-n*.39,-.27],[n*.78,n*.78,.54],[x,y,z-.43],[0,0,Math.PI/4]);
  f(label+"_heart",5,[-n*.31,-n*.31,-.23],[n*.62,n*.62,.46],[x,y,z-.75],[0,0,Math.PI/4]);
  f(label+"_facet",6,[-n*.19,-n*.19,-.12],[n*.38,n*.38,.24],[x-.13,y-.16,z-1.0],[0,0,Math.PI/4]);
 }
 // Helmet: deliberately open hood for Wanderer, angular crown for Lord/Magister, full bone mask for Mor.
 H("rear_shell",wander?1:0,[-4.45,-8.5,3.8],[8.9,8.7,1.05]);
 H("crown_shell",wander?2:1,[-4.15,-9,-3.8],[8.3,1.35,7.6]);
 for(const s of [-1,1]){
  sideBox(H,s,"side_shell",wander?1:0,3.8,-7.7,-3.95,1.0,7.95,7.75);
  if(wander){
   sideBox(H,s,"hood_outer_lower",2,4.0,-5.7,-4.95,1.1,5.55,1.35);
   sideBox(H,s,"hood_outer_middle",3,3.6,-7.35,-4.95,1.2,1.6,1.4);
   sideBox(H,s,"hood_outer_upper",2,2.7,-8.7,-4.95,1.5,1.3,1.4);
   sideBox(H,s,"hood_top_arch",3,1.2,-9.6,-4.85,1.55,1.35,1.55);
   sideBox(H,s,"hood_inner_fold",4,3.15,-6.8,-4.7,.67,6.6,.65);
   sideBox(H,s,"hood_side_panel",2,4.72,-6.5,-2.9,.45,5.1,5.8);
   sideBox(H,s,"hood_side_edge",3,4.9,-6.35,-3.45,.42,4.75,.8);
  }else if(mor){
   sideBox(H,s,"temple_bone",2,3.35,-6.0,-4.95,1.25,5.7,1.15);
   sideBox(H,s,"cheek_outer",3,2.8,-2.9,-5.12,.95,2.45,.65);
   strip(H,"brow_bone",2,s*2.35,-7.0,-5.05,3.8,1.1,.95,s*-.58);
   strip(H,"brow_light",3,s*2.25,-7.3,-5.64,3.35,.47,.35,s*-.58);
   sideBox(H,s,"eye",6,.55,-5.65,-4.97,2.35,.8,.42);
   // Continuous stepped curved horn, silhouette matches the pixel icon.
   const rows=[[3.8,-8.7,2.3,2.15],[4.9,-10.0,2.3,2.3],[5.3,-12.0,1.9,2.15],[4.9,-13.65,1.8,2.0],[4.35,-14.85,1.45,1.45]];
   for(let q=0;q<rows.length;q++){let [x,y,w,h]=rows[q];sideBox(H,s,"horn_segment",q===4?8:7,x,y,-3.55+q*.17,w,h,2.0-q*.23);sideBox(H,s,"horn_ridge",8,x+.13,y+.1,-3.72+q*.17,Math.max(.5,w-.32),.43,.34);}
  }else if(lord){
   strip(H,"crown_brow",2,s*2.3,-6.9,-5.0,4.25,.84,.9,s*-.35);
   sideBox(H,s,"face_edge",2,3.48,-6.1,-4.97,.85,5.5,.9);
   sideBox(H,s,"eye",5,.5,-5.5,-5,2.5,.63,.36);
   const rows=[[3.7,-9.3,1.75,2.0],[4.6,-11.0,1.55,2],[4.95,-12.55,1.15,1.85],[5.0,-13.5,.7,1.2]];
   for(let q=0;q<rows.length;q++){let [x,y,w,h]=rows[q];sideBox(H,s,"gold_horn",q===3?3:2,x,y,-3.55,w,h,1.55-q*.22);}
  }else{
   sideBox(H,s,"gold_hood_edge",2,3.65,-7.55,-4.95,.94,7.2,1);
   strip(H,"crown_arch",2,s*2.3,-8.1,-5.0,3.9,.9,.85,s*.60);
   sideBox(H,s,"crown_fin",2,2.7,-10.3,-3.85,1.2,1.7,1.7);
   sideBox(H,s,"eye",6,.7,-5.6,-5.03,2.1,.6,.35);
  }
 }
 if(wander){
  H("hood_top",2,[-1.45,-10,-4.75],[2.9,1.65,7.7]);
  H("fabric_mask",0,[-3.4,-3.2,-4.52],[6.8,3.35,.72]);
  gem(H,"forehead",0,-8.4,-5.34,2.6);
 }else{
  H("visor",0,[-3.45,-5.9,-4.48],[6.9,6.15,.85]);
  if(mor){H("nose_bone",2,[-.6,-7.9,-5.32],[1.2,3.0,.73]);gem(H,"forehead",0,-7.8,-5.8,1.8);}
  else if(lord){H("jaw",1,[-3.65,-2.45,-5.0],[7.3,2.5,.7]);gem(H,"forehead",0,-7.8,-5.32,2);}
  else{H("crown_spire",2,[-.85,-11.4,-4.65],[1.7,3.3,1.1]);H("crown_tip",3,[-.47,-12.2,-4.5],[.94,1.05,.8]);gem(H,"forehead",0,-8.1,-5.45,2.45);}
 }
 // Body shell, no flat striped slabs. Frontal armor geometry is separate from backing.
 B("torso_undercoat",0,[-4.35,-.18,-2.4],[8.7,12.25,4.8]);
 B("back_plate",1,[-3.85,.45,2.44],[7.7,10.7,.74]);
 B("abdomen",1,[-3.65,5.45,-2.8],[7.3,5.35,.72]);
 if(mor){
  B("spine_front",2,[-.48,1.6,-3.55],[.96,9.3,.77]);
  for(let q=0;q<4;q++)for(const s of [-1,1]){
   const len=3.45-q*.26;strip(B,"rib",2,s*(.42+len/2),2.6+q*2.05,-3.4,len, .87,.85,s*(q===0?-.31:-.19));
   strip(B,"rib_highlight",3,s*(.42+len/2),2.35+q*2.05,-3.93,len-.36,.34,.26,s*(q===0?-.31:-.19));
  }
  for(const s of [-1,1]){strip(B,"collar",2,s*2.45,.6,-3.5,3.55,1.2,1.05,s*-.35);strip(B,"lower_accent",5,s*2.65,8.6,-3.6,1.8,.52,.33,s*.9);}
  gem(B,"heart",0,2.1,-4.15,3.4);
 }else{
  for(const s of [-1,1]){
   strip(B,"upper_pectoral",2,s*2.12,1.95,-3.05,4.15,2.25,1.1,s*-.49);
   strip(B,"upper_pectoral_shine",3,s*2.18,1.45,-3.69,3.72,.45,.32,s*-.49);
   strip(B,"mid_pectoral",wander?2:1,s*1.83,4.0,-3.08,3.8,2.0,.98,s*-.56);
   strip(B,"mid_pectoral_trim",wander?3:2,s*1.74,4.45,-3.69,3.55,.47,.35,s*-.56);
   strip(B,"lower_pectoral",wander?2:1,s*1.52,6.0,-3.05,3.15,1.7,.92,s*-.57);
   strip(B,"lower_trim",wander?3:2,s*1.46,6.42,-3.63,2.85,.45,.3,s*-.57);
   sideBox(B,s,"waist_lateral",4,2.35,7.75,-3.19,1.35,2.65,.55);
  }
  B("center_abdominal_plate",wander?2:1,[-1.14,6.5,-3.35],[2.28,3.9,.8]);
  gem(B,"heart",0,3.35,-4.03,wander?3.7:mage?3.0:3.25);
 }
 B("waist_trim",2,[-4.18,10.72,-2.99],[8.36,.62,.75]);
 // Each arm: silhouette, stepped shoulder shells, articulated forearm.
 for(const s of [-1,1]){
  const bone=s<0?"right_arm":"left_arm",cx=s, x=cx-2.2;
  const A=(label,m,o,size,p,r)=>add("chest",bone,label,m,o,size,p,r);
  A("sleeve",0,[x,-2.02,-2.2],[4.4,11.9,4.4]);
  A("pauldron_base",mor?7:wander?2:1,[cx-2.65,-2.85,-2.75],[5.3,2.5,5.5]);
  A("pauldron_outer",wander?3:mor?7:2,[cx-3.0,-3.2,-2.9],[6.0,1.25,5.8]);
  A("pauldron_lower",mor?1:wander?2:1,[cx-2.7,-1.25,-2.8],[5.4,1.55,5.6]);
  A("pauldron_edge",2,[cx-2.75,.1,-2.98],[5.5,.55,5.96]);
  if(mor||lord){
   for(let q=0;q<3;q++){
    let p=[cx+s*(2.25+q*.18),-2.25+q*.84,-.25];
    A("shoulder_blade",mor?7:1,[s<0?-1.8:0,-.52,-2.25],[1.8,1.05,4.5],p,[0,0,s*-.56]);
    A("shoulder_bone_edge",2,[s<0?-1.97:1.55,-.58,-2.34],[.48,1.17,4.68],p,[0,0,s*-.56]);
   }
  }
  A("forearm_shell",1,[cx-2.3,4.65,-2.37],[4.6,4.35,4.74]);
  A("forearm_front",mor?7:wander?2:1,[cx-1.62,5.1,-2.82],[3.24,2.5,.53]);
  A("bracer_top",2,[cx-2.42,4.15,-2.51],[4.84,.77,5.02]);
  A("bracer_bottom",2,[cx-2.42,8.65,-2.51],[4.84,.72,5.02]);
  gem(A,"arm_crystal",cx,6.3,-3.03,1.7);
 }
 // Back adornments: fan-like segmented wings, travel mantle, mage rune halo; existing devourer tentacles retained.
 if(mor&&!dev||lord){
  for(const s of [-1,1]){
   for(let q=0;q<4;q++){
    const len=(mor?5.55:6.4)+q*.32,angle=s*(-.82+q*.10),pivot=[s*(3.25+q*.72),1.25+q*1.42,3.28+q*.32],g="wing_"+s+"_"+q,off=s<0?-len:0;
    B("wing_feather",mor?7:1,[off,-.64,-.56],[len,1.28,1.12],pivot,[0,s*.14,angle],"wing",g);
    B("wing_inlay",mor?8:4,[off+.28,-.43,-.78],[len-.56,.74,.34],pivot,[0,s*.14,angle],"wing",g);
    B("wing_tip",2,[s<0?-len-.10:len-.95,-.71,-.68],[1.05,1.42,1.36],pivot,[0,s*.14,angle],"wing",g);
    B("wing_crystal",5,[s<0?-len+1.05:len-2.10,-.3,-.96],[1.05,.6,.26],pivot,[0,s*.14,angle],"wing",g);
   }
  }
 }else if(dev){
  for(const p of old.parts.filter(p=>p.slot==="chest"&&p.animation)){
   const m=p.name.includes("membrane")?4:p.mat===2?7:p.mat===3?8:p.mat===4?5:1;
   add(p.slot,p.bone,"legacy_"+p.name,m,p.offset,p.size,p.pivot,p.rotation,p.animation,p.name);
  }
 }else{
  for(let q=0;q<5;q++){
   const x=-4+q*1.6,p=[0,2.25,2.9],r=[.13,0,0],height=mage?17.2:10.4,g="mantle";
   B("mantle_panel",q===0||q===4?2:4,[x,0,0],[1.54,height,.58],p,r,"cape",g);
   if(q===1||q===3)B("mantle_trim",2,[x+.32,.1,.61],[.38,height-.35,.25],p,r,"cape",g);
   if(q===2)B("mantle_rune",5,[x+.4,3,.62],[.75,4.7,.24],p,r,"cape",g);
  }
  if(mage)for(let q=0;q<14;q++){
   let ang=q*Math.PI/7,p=[Math.cos(ang)*5.35,-4.5+Math.sin(ang)*5.35,4.45],g="halo";
   B("halo_rune",q%2===0?2:3,[-.37,-.78,-.31],[.74,1.56,.62],p,[0,0,ang],"halo",g);
  }
 }
 // Leggings and boots: distinct vertical silhouettes, not horizontal bars.
 add("legs","body","belt_under",0,[-4.35,9.75,-2.65],[8.7,2.52,5.3]);
 add("legs","body","belt_face",2,[-4.15,10.1,-3.05],[8.3,1.3,.65]);
 const Lbelt=(label,m,o,s,p,r)=>add("legs","body",label,m,o,s,p,r);
 gem(Lbelt,"belt",0,10.78,-3.56,1.9);
 for(const s of [-1,1]){
  const bone=s<0?"right_leg":"left_leg";
  const L=(label,m,o,size,p,r)=>add("legs",bone,label,m,o,size,p,r);
  const F=(label,m,o,size,p,r)=>add("feet",bone,label,m,o,size,p,r);
  L("leg_shell",0,[-2.15,.0,-2.16],[4.3,8.3,4.32]);
  L("thigh_face",mor?7:wander?4:1,[-1.52,.62,-2.54],[3.04,5.1,.68]);
  for(const e of [-1,1]){
   sideBox(L,e,"vertical_trim",2,1.48,.5,-2.84,.59,6.9,.52);
   if(wander||mage)sideBox(L,e,"panel_light",3,1.5,1.25,-3.04,.34,4.65,.26);
  }
  L("knee_plate",mor?7:wander?2:1,[-1.65,5.65,-2.95],[3.3,1.9,.86]);
  for(const e of [-1,1])strip(L,"knee_chevron",2,e*.82,6.35,-3.57,1.87,.65,.36,e*.55);
  gem(L,"knee_crystal",0,6.15,-3.72,1.38);
  if(mage||wander){
   L("hip_skirt",wander?2:4,[s<0?-2.65:1.05,-.2,-2.72],[1.6,4.65,.73],[0,0,0],[0,0,s*.11]);
   L("hip_skirt_edge",2,[s<0?-2.65:2.28,-.2,-3.21],[.37,4.65,.35],[0,0,0],[0,0,s*.11]);
  }
  F("boot_base",0,[-2.3,7.8,-2.65],[4.6,4.45,4.95]);
  F("toe_cap",mor?7:wander?2:1,[-2.38,10.05,-3.48],[4.76,1.8,2.75]);
  F("sole",1,[-2.45,11.82,-3.52],[4.9,.5,5.9]);
  F("ankle_band",2,[-2.43,8.0,-2.85],[4.86,.8,5.7]);
  F("shin_plate",mor?7:wander?2:1,[-1.68,8.75,-3.05],[3.36,1.45,.72]);
  if(mor){
   for(let q=0;q<3;q++){let x=-1.52+q*1.16;F("toe_claw",2,[x,10.34,-3.76],[.8,1.4,.8]);F("toe_claw_tip",3,[x+.17,9.97,-3.8],[.46,.63,.56]);}
  }else{
   F("toe_trim",2,[-2.25,11.07,-3.77],[4.5,.55,.42]);
   gem(F,"toe_crystal",0,10.63,-3.8,1.65);
  }
 }
 return {atlas:[256,64],textureScale:2,tilesPerRow:8,parts};
}
function makePng(hex){
 const abc="ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/";
 function b64(a){let s="";for(let i=0;i<a.length;i+=3){let x=(a[i]<<16)|((a[i+1]||0)<<8)|(a[i+2]||0);s+=abc[(x>>18)&63]+abc[(x>>12)&63]+(i+1<a.length?abc[(x>>6)&63]:"=")+(i+2<a.length?abc[x&63]:"=")}return s}
 const u32=n=>[(n>>>24)&255,(n>>>16)&255,(n>>>8)&255,n&255];
 function crc(a){let n=0xffffffff;for(let x of a){n^=x;for(let i=0;i<8;i++)n=(n>>>1)^((n&1)?0xedb88320:0)}return (n^0xffffffff)>>>0}
 function chunk(t,d){let a=[...t].map(c=>c.charCodeAt(0)).concat(d);return [...u32(d.length),...a,...u32(crc(a))]}
 const rgb=h=>[parseInt(h.slice(1,3),16),parseInt(h.slice(3,5),16),parseInt(h.slice(5,7),16)];
 const shade=(c,k)=>c.map(x=>Math.max(0,Math.min(255,Math.round(x*k))));
 const palette=hex.flatMap(h=>{let c=rgb(h);return [.62,.81,1,1.13,1.27].map(k=>shade(c,k))});
 const w=512,h=128,raw=[];
 for(let y=0;y<h;y++){raw.push(0);for(let x=0;x<w;x++){
  const t=(x>>6)+(y>>6)*8,u=x&63,v=y&63;
  const hash=(Math.imul((u>>2)+7,73856093)^Math.imul((v>>2)+13,19349663)^Math.imul(t+1,83492791))>>>0;
  let k=2;const cluster=hash%17;if(cluster===0)k=1;else if(cluster===1||cluster===2)k=3;
  // Restrained pixel-grain; distinct crystals, fabric, bone, metal.
  if(t===5||t===6||t===12){k=(u+v)%13<2?4:(u-v+64)%17<3?1:((u>>3)+(v>>3))%3===0?3:2;}
  else if(t===0||t===4||t===9||t===13){if(((u>>1)+(v>>1))%5===0)k=1;else if(hash%19===0)k=3;}
  else if(t===2||t===3||t===11){if((u+2*v)%23<2)k=3;else if(hash%29===0)k=1;}
  else if(t===7||t===8){if((u-v+128)%15<2)k=3;else if(hash%13===0)k=1;}
  raw.push(t*5+k);
 }}
 let aa=1,bb=0;for(let x of raw){aa=(aa+x)%65521;bb=(bb+aa)%65521}
 let z=[0x78,0x01];for(let i=0;i<raw.length;i+=60000){let d=raw.slice(i,i+60000),n=d.length;z.push(i+n===raw.length?1:0,n&255,n>>8,(~n)&255,((~n)>>8)&255,...d);}z.push(...u32((bb<<16)|aa));
 return b64([137,80,78,71,13,10,26,10,...chunk("IHDR",[...u32(w),...u32(h),8,3,0,0,0]),...chunk("PLTE",palette.flat()),...chunk("IDAT",z),...chunk("IEND",[])]);
}
function refineRig(name,rig){
 const mor=name==="creator"||name==="devourer",wander=name==="end_wanderer",lord=name==="end_lord";
 const round=x=>Math.round(x*1000)/1000;
 for(const p of rig.parts){
  const n=p.name;
  if((mor||lord)&&p.animation==="wing"){
   const f=mor?1.38:1.24,s=Math.sign(p.pivot[0]);p.offset[0]*=f;p.size[0]*=f;p.pivot[0]+=s*.55;p.pivot[1]-=mor?1.1:.65;
   p.rotation[2]-=s*.08;
  }
  if(mor&&n.startsWith("horn_segment_")){
   const y=p.offset[1],s=p.offset[0]<0?-1:1,inner=s<0?-p.offset[0]-p.size[0]:p.offset[0],w=p.size[0]*(y>-12?1.30:1.15);
   p.offset[0]=s<0?-inner-w:inner;p.size[0]=w;p.size[2]+=.35;
   if(y<-11)p.mat=8;
  }
  if(mor&&n.startsWith("rib_")&&!n.startsWith("rib_highlight_")){p.size[1]*=1.30;p.offset[1]=-p.size[1]/2;p.size[2]+=.08;}
  if(mor&&n.startsWith("rib_highlight_")){p.size[1]*=1.25;p.offset[1]=-p.size[1]/2;}
  if(mor&&n.startsWith("shoulder_blade_")){p.offset[2]-=.45;p.size[2]+=.6;p.size[1]*=1.25;}
  if(mor&&n.startsWith("shoulder_bone_edge_")){p.offset[2]-=.50;p.size[2]+=.65;p.size[0]+=.15;p.size[1]*=1.15;}
  if(wander&&n.startsWith("hood_outer_")){const s=p.offset[0]<0?-1:1;let inner=s<0?-p.offset[0]-p.size[0]:p.offset[0];p.size[0]+=.28;p.offset[0]=s<0?-inner-p.size[0]:inner;p.mat=2;}
  if(wander&&n.startsWith("hood_inner_fold_"))p.mat=1;
  if(wander&&n.startsWith("upper_pectoral_")&&!n.startsWith("upper_pectoral_shine_")){p.size[1]*=1.28;p.offset[1]=-p.size[1]/2;}
  if(wander&&(n.startsWith("mid_pectoral_")&&!n.startsWith("mid_pectoral_trim_")||n.startsWith("lower_pectoral_"))){p.size[1]*=1.17;p.offset[1]=-p.size[1]/2;}
  if(mor&&n.startsWith("toe_claw_")&&!n.startsWith("toe_claw_tip_")){p.size[0]+=.14;p.size[1]+=.15;}
  for(const key of ["offset","size","pivot","rotation"])p[key]=p[key].map(round);
 }
 function add(slot,bone,label,mat,offset,size,pivot,rotation){
  rig.parts.push({slot,bone,name:"refined_"+label,mat,offset,size,pivot,rotation,animation:""});
 }
 if(mor){
  for(const s of [-1,1]){
   const bone=s<0?"right_arm":"left_arm",cx=s;
   add("chest",bone,"bone_pauldron_"+s,2,[-1.95,-.50,-.45],[3.9,1.0,.90],[cx+s*.1,-1.65,-3.18],[0,0,s*.60]);
   add("chest",bone,"bone_pauldron_light_"+s,3,[-1.72,-.18,-.16],[3.44,.36,.32],[cx+s*.10,-1.83,-3.74],[0,0,s*.60]);
   add("chest",bone,"purple_pauldron_"+s,8,[-1.35,-.32,-.24],[2.7,.64,.48],[cx+s*.2,-.54,-3.24],[0,0,s*.60]);
  }
 }
 if(wander){
  for(const s of [-1,1]){
   const x=s*2.85;
   add("head","head","hood_diagonal_"+s,3,[-1.5,-.4,-.4],[3,.8,.8],[x,-7.72,-5.27],[0,0,s*.72]);
   add("chest","body","silver_collar_"+s,3,[-1.8,-.4,-.35],[3.6,.8,.7],[s*2.2,.55,-3.43],[0,0,s*-.34]);
  }
  add("chest","body","lower_silver_guard",2,[-.8,8.75,-3.83],[1.6,1.52,.46],[0,0,0],[0,0,0]);
 }
 return rig;
}
const colors={
  "end_wanderer": [
    "#21182c",
    "#817392",
    "#c6bdd9",
    "#f2ecff",
    "#55406d",
    "#9b35d8",
    "#f0b5ff",
    "#a99abf",
    "#c4b1df",
    "#51435f",
    "#76628b",
    "#eee7f5",
    "#baa4d0",
    "#342842",
    "#7252a0",
    "#ded6f0"
  ],
  "end_lord": [
    "#181020",
    "#3b264c",
    "#c69a50",
    "#f7df99",
    "#67418b",
    "#ac55e8",
    "#e2b9ff",
    "#46245f",
    "#8151ae",
    "#33243f",
    "#8d5f30",
    "#ead3a0",
    "#7e4fbc",
    "#24182e",
    "#522d73",
    "#dbb66a"
  ],
  "academy_magister": [
    "#14192c",
    "#2b426c",
    "#c49a51",
    "#f3d996",
    "#243758",
    "#36a9c5",
    "#a9f6f7",
    "#344d77",
    "#527ca0",
    "#202d46",
    "#986b38",
    "#dfbc76",
    "#5cc7db",
    "#111e34",
    "#477099",
    "#d2c3a0"
  ],
  "creator": [
    "#170d20",
    "#3b174a",
    "#c7b9a2",
    "#f0e2c6",
    "#4c235c",
    "#a82de1",
    "#f1a4ff",
    "#5a1470",
    "#8e28a8",
    "#301239",
    "#60425e",
    "#e6d3ad",
    "#ce58f5",
    "#201027",
    "#742e99",
    "#bfa9a4"
  ],
  "devourer": [
    "#190e19",
    "#442035",
    "#c9b8a2",
    "#eee1c8",
    "#55213f",
    "#cf3974",
    "#ffb5ce",
    "#63204e",
    "#9c326a",
    "#351425",
    "#754657",
    "#ead1bc",
    "#de5f97",
    "#251122",
    "#8c2454",
    "#bca0a0"
  ]
};
for(const name of Object.keys(colors)){
 const mor=name==='creator'||name==='devourer';
 const rig=mor?root+'academy/armor_'+name+'_rig.json':root+'armor/end_drop/'+name+'_rig.json';
 fs.writeFileSync(rig,JSON.stringify(refineRig(name,build(name,name==='devourer'?oldDev:null)),null,2)+'\n');
 const texture=Buffer.from(makePng(colors[name]),'base64');
 const paths=mor?[root+'textures/armor/academy/'+name+'_layer_1.png',root+'textures/armor/academy/'+name+'_layer_2.png']:[root+'textures/armor/end_drop/'+name+'.png'];
 for(const path of paths)fs.writeFileSync(path,texture);
}
