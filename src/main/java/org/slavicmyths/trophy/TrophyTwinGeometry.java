package org.slavicmyths.trophy;

import java.util.ArrayList;
import java.util.List;

/** Shared immutable, native twin trophy cuboids; independent of client rendering APIs. */
public final class TrophyTwinGeometry {
 public record Box(String part,double x,double y,double z,double w,double h,double d,String material) {}
 public static final double BASE_Y=3.45;
 private final List<Box> boxes=new ArrayList<>();
 private void add(String part,double x,double y,double z,double w,double h,double d,String mat){
   if(x<-.001||y<-.001||z<-.001||x+w>32.001||y+h>16.001||z+d>32.001||w<=0||h<=0||d<=0)throw new IllegalArgumentException("Invalid twin trophy box: "+part);
   boxes.add(new Box(part,x,y,z,w,h,d,mat));
 }
 private void zmeyRaw(String name,double center,double x,double my,double z,double w,double h,double d,String mat){
   double s=.84;
   add(name,center+s*x,7.30-s*(my+h),18.2+s*z,w*s,h*s,d*s,mat);
 }
 private void head(String name,double cx,boolean fire){
   // Each half uses the actual MorovoyFireZmeyMesh material family:
   // Exact boss Skin mapping: SHADE/CHARCOAL cranium, HIDE muzzle/jaw, NEAR_BLACK brow.
   String crown=fire?"fire_charcoal":"mor_slate";
   String jaw=fire?"fire_obsidian":"mor_charcoal";
   String brow="near_black";
   String markings=fire?"fire_crack":"mor_vein";
   String crest="crest";
   String eye=fire?"fire_eye":"mor_eye";
   String horns="bone";
   zmeyRaw(name,cx,-4.6,-4.5,-10,9.2,7,11,crown);
   zmeyRaw(name,cx,-3.5,-.5,-15,7,3,8,jaw);
   zmeyRaw(name,cx,-3.8,2,-14,7.6,2.5,13,jaw);
   zmeyRaw(name,cx,-4.5,-5,-10,9,2,5,brow);
   for(int sign:new int[]{-1,1}){
      zmeyRaw(name,cx,sign<0?-4.7:3.4,-3,-8,1.3,1.8,2,eye);
      zmeyRaw(name,cx,sign*3.1-1,-10.2,-3.2,2,7,2.5,horns);
   }
   // Each crown has different form and material, not only the eye pigment.
   for(int i=0;i<4;i++){
      double h=fire?4.7+i*.72:3.5+i*.35;
      double bx=fire?(-1.9+.18*i):(-1.1-.10*i);
      zmeyRaw(name,cx,bx,-3.5-i*.42,-8+i*2.5,fire?2.5:1.9,h,2.5,crest);
   }
   for(int i=0;i<5;i++)zmeyRaw(name,cx,-3+i*1.4,0,-12.5,.8,2.4,1.2,horns);
   // Mor lineage: interlocking cold infection bars along brow, crest, lower cheek.
   // Fire lineage: short irregular glowing cracks on crown, cheeks and upper snout.
   for(int i=0;i<7;i++){
      double x=-3.95+i*1.28;
      if(fire){
         zmeyRaw(name,cx,x,-5.05+(i%3)*.22,-8.7, .52,1.12+(i%2)*.38,.73,markings);
         if(i%2==0)zmeyRaw(name,cx,x+.23,-1.55,-14.15,.62,.45,1.25,markings);
      }else{
         zmeyRaw(name,cx,x,-4.85+(i%2)*.18,-8.72,.38,.52,1.5,markings);
         if(i%2==0)zmeyRaw(name,cx,x-.10,-.90,-14.65,.42,.75,1.05,markings);
      }
   }
   for(int i=0;i<4;i++){
      double x=fire?-3.70+i*2.2:-3.65+i*2.1;
      zmeyRaw(name,cx,x,1.05,-11.7,.38,1.48,.45,markings);
   }
 }
 private void pair(){
   // Common branching collar occupies the second row of blocks, left and right heads separate.
   add("neck",13.7,3.45,24.6,4.6,5.2,5.9,"charcoal");
   add("neck",7.15,4.15,18.3,2.4,3.5,8.4,"mor_slate");
   add("neck",22.45,4.15,18.3,2.4,3.5,8.4,"fire_obsidian");
   for(int i=0;i<5;i++){
      add("neck",7.65,7.48,18.65+i*1.25,1.4,.33,.85,"mor_vein");
      add("neck",22.85,7.48,18.65+i*1.25,1.40,.33,.85,"fire_crack");
   }
   add("neck",8.2,4.30,24.3,7.85,3.5,3.3,"charcoal");
   add("neck",15.95,4.30,24.3,7.85,3.5,3.3,"charcoal");
   for(int k=0;k<4;k++)add("neck",13.6+k*1.25,8.05,24.6,1.01,1.52,1.3,"crest");
   head("mor_head",8.0,false);
   head("fire_head",24.0,true);
 }

 private static final List<Box> BOXES=make();
 private static List<Box> make(){var g=new TrophyTwinGeometry();g.pair();return List.copyOf(g.boxes);}
 public static List<Box> boxes(){return BOXES;}
}
