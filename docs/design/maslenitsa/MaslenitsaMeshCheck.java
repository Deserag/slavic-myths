package org.slavicmyths.maslenitsa;
import java.util.*;
/** Run without NeoForge: javac -d <tmp> MaslenitsaMesh.java MaslenitsaMeshCheck.java; java -cp <tmp> org.slavicmyths.maslenitsa.MaslenitsaMeshCheck */
public final class MaslenitsaMeshCheck{
 private static void require(boolean value,String msg){if(!value)throw new AssertionError(msg);}
 public static void main(String[] args){
  require(MaslenitsaMesh.sharedRig(),"Form skeletons differ");require(MaslenitsaMesh.boneCount()==241,"Unexpected bone count");
  long faces=0;
  for(int form=1;form<=3;form++)for(int motion=0;motion<3;motion++)for(int tick=0;tick<160;tick+=4){
   var mesh=MaslenitsaMesh.frame(form,tick,motion);require(mesh.size()>1800,"Missing geometry");
   double bottom=Double.POSITIVE_INFINITY,top=Double.NEGATIVE_INFINITY;
   for(var f:mesh){for(var p:new MaslenitsaMesh.V[]{f.a(),f.b(),f.c(),f.d()}){require(Double.isFinite(p.x())&&Double.isFinite(p.y())&&Double.isFinite(p.z()),"Nonfinite position");require(Math.abs(p.x())<100&&Math.abs(p.z())<100&&p.y()>-15&&p.y()<150,"Excessive geometry");bottom=Math.min(bottom,p.y());top=Math.max(top,p.y());}
    var normal=f.b().sub(f.a()).cross(f.c().sub(f.a())); require(normal.dot(normal)>1e-12,"Degenerate quad");
   }
   require(top>100&&bottom<1,"Unexpected scale");faces+=mesh.size();
   // Check both sleeve meshes: angular seam, ring seam, and retained ring diameter.
   if(form<3){int rows=form==1?18:12,per=rows*20+40,base=mesh.size()-24*48-2*per;
    for(int side=0;side<2;side++)for(int j=0;j<rows;j++)for(int i=0;i<20;i++){
     int start=base+side*per;var a=mesh.get(start+j*20+i);var b=mesh.get(start+j*20+(i+1)%20);
     require(a.b().equals(b.a())&&a.c().equals(b.d()),"Open sleeve angular seam");
     if(j<rows-1){var next=mesh.get(start+(j+1)*20+i);require(a.d().equals(next.a())&&a.c().equals(next.b()),"Open sleeve ring seam");}
     var opposite=mesh.get(start+j*20+(i+10)%20).a();var diameter=a.a().sub(opposite);require(diameter.dot(diameter)>20.25,"Collapsed sleeve diameter");
    }
   }
   // Bodice and skirt are one garment with exactly identical waist coordinates.
   int sleeveFaces=form==1?2*(18*20+40):form==2?2*(12*20+40):0;
   int bodiceStart=mesh.size()-24*48-sleeveFaces-48-24*48;
   int skirtStart=mesh.size()-24*48;
   for(int i=0;i<48;i++){
    var upper=mesh.get(bodiceStart+i);var lower=mesh.get(skirtStart+i);
    require(upper.a().equals(lower.a())&&upper.b().equals(lower.d()),"Waist seam");
   }
   // The old coplanar overlay boxes are not allowed in the clothing bone groups.
   var model=MaslenitsaMesh.MODELS[form-1];
   for(var box:model.boxes()){
    String name=model.bones().get(box.bone()).name();
    require(!Set.of("pelvis","spine","spine_mid").contains(name),"Rigid clothing overlap");
    if(form==1)require(!Set.of("Lupper","Rupper","Lelbow","Relbow","Ltwist","Rtwist").contains(name),"Sleeve internal geometry");
   }
   // Verify every adjacent pair of skirt cells has byte-identical shared vertices after grounding.
   int first=mesh.size()-24*48;
   for(int j=0;j<24;j++)for(int i=0;i<48;i++){
    var a=mesh.get(first+j*48+i);var b=mesh.get(first+j*48+(i+1)%48);
    require(a.d().equals(b.a())&&a.c().equals(b.b()),"Open vertical skirt seam");
    if(j<23){var next=mesh.get(first+(j+1)*48+i);require(a.b().equals(next.a())&&a.c().equals(next.d()),"Open horizontal skirt seam");}
   }
  }
  for(int phase=1;phase<=3;phase++)for(var skill:MaslenitsaRules.Skill.values())if(skill.allowed(phase)){
   for(int t=0;t<skill.duration;t+=3){
    var mesh=MaslenitsaMesh.combatFrame(phase,t,skill.id,t,phase>1);
    require(mesh.size()>2000,"Missing combat model");
    for(var f:mesh)for(var v:new MaslenitsaMesh.V[]{f.a(),f.b(),f.c(),f.d()})require(Double.isFinite(v.x())&&Double.isFinite(v.y())&&Double.isFinite(v.z()),"Combat geometry nonfinite");
   }
  }
  for(int phase=1;phase<=3;phase++){
   int previous=Integer.MAX_VALUE;
   for(int tick=0;tick<=MaslenitsaRules.DEATH_TICKS;tick+=3){
    var mesh=MaslenitsaMesh.deathFrame(phase,tick);
    if(tick<48)require(mesh.size()>1800,"Death geometry missing before dissolve");
    else if(tick>48)require(mesh.size()<=previous,"Death dissolve reverses");
    for(var face:mesh)for(var v:new MaslenitsaMesh.V[]{face.a(),face.b(),face.c(),face.d()})
     require(Double.isFinite(v.x())&&Double.isFinite(v.y())&&Double.isFinite(v.z()),"Death geometry nonfinite");
    previous=mesh.size();
   }
   require(MaslenitsaMesh.deathFrame(phase,MaslenitsaRules.DEATH_TICKS).isEmpty(),"Death did not finish");
  }
  System.out.println("PASS: 241 shared bones, 360 preview frames, "+faces+" quads; sleeve/skirt seams, combat and death geometry");
 }
}
