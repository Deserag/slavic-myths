package org.slavicmyths.badlands;
import java.util.ArrayList;
import java.util.List;
/** Frozen occupied cells. The shell expands across seams rather than clipping the player. */
public record ClayGolemBurialPlan(int minX,int maxX,int minZ,int maxZ,int y) {
 public record Cell(int x,int y,int z){}
 public static ClayGolemBurialPlan at(double x,double y,double z){
  return new ClayGolemBurialPlan((int)Math.floor(x-.301),(int)Math.floor(x+.301),(int)Math.floor(z-.301),(int)Math.floor(z+.301),(int)Math.floor(y));
 }
 public List<Cell> shell(){
  List<Cell> out=new ArrayList<>();
  for(int h=0;h<4;h++)for(int x=minX-1;x<=maxX+1;x++)for(int z=minZ-1;z<=maxZ+1;z++)
   if(h==3||x<minX||x>maxX||z<minZ||z>maxZ)out.add(new Cell(x,y+h,z));
  return out;
 }
 public boolean overlaps(ClayGolemBurialPlan p){return y<=p.y+3&&y+3>=p.y&&minX-1<=p.maxX+1&&maxX+1>=p.minX-1&&minZ-1<=p.maxZ+1&&maxZ+1>=p.minZ-1;}
 public boolean valid(){return maxX>=minX&&maxX-minX<=1&&maxZ>=minZ&&maxZ-minZ<=1;}
}
