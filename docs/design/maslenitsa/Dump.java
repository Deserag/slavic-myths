package org.slavicmyths.maslenitsa;
import java.io.*;
public final class Dump{
 public static void main(String[] args) throws Exception{
  int form=Integer.parseInt(args[0]),motion=Integer.parseInt(args[1]);double t=Double.parseDouble(args[2]);
  var faces=args.length>3?MaslenitsaMesh.combatFrame(form,t,Integer.parseInt(args[3]),t,motion==2):MaslenitsaMesh.frame(form,t,motion);
  try(var out=new DataOutputStream(new BufferedOutputStream(System.out))){
   out.writeInt(faces.size());for(var f:faces){for(var v:new MaslenitsaMesh.V[]{f.a(),f.b(),f.c(),f.d()}){out.writeFloat((float)v.x());out.writeFloat((float)v.y());out.writeFloat((float)v.z());}out.writeInt(f.color());}
  }
 }
}
