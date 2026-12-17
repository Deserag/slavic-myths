package org.slavicmyths.client;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.charset.StandardCharsets;
import java.util.*;

/** Offline bounding-volume reference preview, not registered in Minecraft.
 * Raven: native skull cuboids centered on one anchor cell; beak points into the next cell.
 * Zmey: source head, jaw and horn coordinates from MorovoyFireZmeyMesh, uniformly scaled;
 * the neck branches are new, built to join the two heads without overlap.
 * Coordinates are 1/16-block units, X / Z are horizontal, Y is up. */
public final class TrophyNativePreviewV4 {
 public record Box(String part,double x,double y,double z,double w,double h,double d,String material) {}
 private final List<Box> boxes=new ArrayList<>();
 private void add(String part,double x,double y,double z,double w,double h,double d,String mat){
   if(x<-.001||y<-.001||z<-.001||x+w>32.001||y+h>16.001||z+d>32.001||w<=0||h<=0||d<=0)throw new IllegalArgumentException("Outside 2x2x1: "+part+" "+x+","+y+","+z+" dims "+w+","+h+","+d);
   boxes.add(new Box(part,x,y,z,w,h,d,mat));
 }
 // Match TrophyHeadsClient: X=8px on the anchor; positive Z is the forward cell.
 // Use native bounds Y[-17..13], Z[-47..17] at the same uniform .45 scale.
 private void ravenRaw(String part,double x,double my,double z,double w,double h,double d,String m){
   double s=.45;
   add(part,8+s*x,.48+s*(13-my-h),16-s*(z+d+15),w*s,h*s,d*s,m);
 }
 private void raven(){
   // Original MorovoyRavenModel skull pieces, including hooked beak. Never squash height.
   ravenRaw("skull",-11,-12,-15,22,20,26,"raven_black");
   ravenRaw("skull",-8,-12,-12,16,4,12,"raven_slate");
   ravenRaw("skull",-7,-7,8,14,10,9,"raven_black");
   ravenRaw("beak",-7,-1,-25,14,7,14,"beak");
   ravenRaw("beak",-5,0,-36,10,6,11,"beak");
   ravenRaw("beak",-3,2.5,-43,6,8,9,"beak");
   ravenRaw("beak",-1.8,7,-47,3.6,6,6,"beak");
   ravenRaw("skull",-6.9,1,-24,1,2,2,"raven_black");
   ravenRaw("skull",5.9,1,-24,1,2,2,"raven_black");
   ravenRaw("eyes",-11.7,-6.5,-11.5,2.2,4.2,5,"raven_eye");
   ravenRaw("eyes",9.5,-6.5,-11.5,2.2,4.2,5,"raven_eye");
   for(int i=0;i<3;i++)ravenRaw("feathers",-6+i*4.5,-15-(i%2)*2,0,3,6,12,"raven_slate");
   // Jaw from native skull child: PartPose.offset(0,4,-13)
   ravenRaw("jaw",-6,4,-25,12,3,12,"raven_slate");
   ravenRaw("jaw",-3,4,-34,6,3,10,"beak");
   ravenRaw("jaw",-2.5,3.5,-27,5,1,10,"raven_black");
 }
 private void pair(){for(var b:org.slavicmyths.trophy.TrophyTwinGeometry.boxes())add(b.part(),b.x(),b.y(),b.z(),b.w(),b.h(),b.d(),b.material());}
 public static List<Box> build(boolean raven){TrophyNativePreviewV4 v=new TrophyNativePreviewV4();if(raven)v.raven();else v.pair();return List.copyOf(v.boxes);}
 public static void main(String[] args)throws Exception{
   if(args.length!=2)throw new IllegalArgumentException("Usage: raven|twin file.json");
   boolean raven=args[0].equals("raven");
   StringBuilder b=new StringBuilder("{\"model\":\""+(raven?"raven_native_unscaled_shape":"twin_zmey_native_heads")+"\",\"cuboids\":[");
   boolean first=true;
   for(Box v:build(raven)){
     if(!first)b.append(',');first=false;
     b.append(String.format(Locale.ROOT,"{\"part\":\"%s\",\"x\":%.5f,\"y\":%.5f,\"z\":%.5f,\"w\":%.5f,\"h\":%.5f,\"d\":%.5f,\"material\":\"%s\"}",v.part(),v.x(),v.y(),v.z(),v.w(),v.h(),v.d(),v.material()));
   }
   Files.writeString(Path.of(args[1]),b.append("]}").toString(),StandardCharsets.UTF_8);
   System.out.println(args[0]+" cuboids "+build(raven).size());
 }
}