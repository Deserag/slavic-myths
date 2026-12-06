package org.slavicmyths.dozhinnik;
import static org.slavicmyths.dozhinnik.DozhinnikRules.Skill;
public final class DozhinnikMeshCheck{
 private static void require(boolean ok,String message){if(!ok)throw new AssertionError(message);}
 public static void main(String[] args){
  require(DozhinnikMesh.bones(false)==64,"dwarf joints");require(DozhinnikMesh.bones(true)==77,"colossus joints");
  int frames=0;long faces=0;
  for(int phase=1;phase<=3;phase++)for(Skill s:Skill.values())if(s==Skill.NONE||s.available(phase))for(int t=0;t<Math.max(20,s.duration);t+=2){
   boolean walk=s==Skill.NONE;var mesh=DozhinnikMesh.frame(phase,t,walk,s,t,0,-1);require(mesh.size()==(phase==1?4176:5520),"geometry count "+s+" "+mesh.size());
   require(DozhinnikMesh.gripError(phase>1,s,t,walk,t)<1e-7,"IK/grip "+s+" "+t);
   for(var f:mesh)for(var v:new DozhinnikMesh.V[]{f.a(),f.b(),f.c(),f.d()})require(Double.isFinite(v.x())&&Double.isFinite(v.y())&&Double.isFinite(v.z()),"finite coordinates");
   frames++;faces+=mesh.size();
  }
  for(int t=0;t<=60;t++){require(!DozhinnikMesh.frame(1,t,false,Skill.NONE,0,t,-1).isEmpty(),"growth");require((t==60)==DozhinnikMesh.frame(3,t,false,Skill.NONE,0,0,t).isEmpty(),"death");}
  System.out.println("PASS: 64/77 joints, "+frames+" frames, "+faces+" quads; fixed grip and finite geometry");
 }
}
