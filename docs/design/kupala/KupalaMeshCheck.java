package org.slavicmyths.kupala;
import static org.slavicmyths.kupala.KupalaRules.*;
public final class KupalaMeshCheck {
 static void check(boolean ok,String msg){if(!ok)throw new AssertionError(msg);}
 public static void main(String[] args){
  check(KupalaMesh.boneCount()==104,"V2 skeleton count");check(KupalaMesh.attachedGrip(),"Grip attachment");
  long quads=0;int frames=0;
  for(int phase=1;phase<=3;phase++)for(Skill s:Skill.values())if(s==Skill.NONE||s.allowed(phase)){
   for(int t=0;t<Math.max(20,s.duration);t+=4){var mesh=KupalaMesh.frame(phase,t,s,t,s==Skill.NONE,s.aerial,-1);check(mesh.size()>2000,"missing faces");for(var f:mesh)for(var v:new KupalaMesh.V[]{f.a(),f.b(),f.c(),f.d()})check(Double.isFinite(v.x())&&Double.isFinite(v.y())&&Double.isFinite(v.z()),"nonfinite");quads+=mesh.size();frames++;}
  }
  for(int t=0;t<=60;t+=3){var m=KupalaMesh.frame(3,0,Skill.NONE,0,false,false,t);if(t==60)check(m.isEmpty(),"death end");else if(t<40)check(m.size()>2000,"death before fade");}
  System.out.println("PASS: "+KupalaMesh.boneCount()+" bones, "+frames+" frames, "+quads+" finite quads and death");
 }
}
