package org.slavicmyths.dozhinnik;
import java.util.List;

/** Approved combat contract; no healing or summoned minions. Times are server ticks. */
public final class DozhinnikRules {
 public static final float MAX_HP=1800;
 public static final int PHASE_TWO=1200,PHASE_THREE=480,TRANSFORM=60,MAX_BLOCKS=192,MAX_WORLD_BLOCKS=1024;
 public static final double TARGET_RANGE=48,ARENA_RANGE=54;
 public enum Skill {
  NONE(0,0,0,0,0,0),
  DOUBLE_REAP(1,1,39,13,3.0,14,24),
  LOW_CUT(2,1,32,14,3.0,18),
  LEAP(3,1,42,24,12,26),
  STRAW_SPIN(4,1,47,13,3.6,10,23,33),
  ROOT_TRAP(5,1,39,23,19,8),
  WOOD_AMBUSH(6,1,52,15,12,24,36),
  GREAT_REAP(7,2,48,25,9,32),
  EARTH_RIFT(8,2,64,24,20,32,30,36,42),
  LOG_WALL(9,2,48,24,25,0),
  ROOT_DOMINION(10,2,49,26,28,8),
  SKY_GRAB(11,2,61,32,48,24),
  QUAKE(13,3,78,25,28,22,39,53),
  WOOD_MAZE(14,3,56,28,30,0),
  EARTH_CONSUME(15,3,66,22,18,36,44),
  RISE(16,3,52,26,25,30),
  SKY_HARVEST(17,3,66,34,48,34),
  FINAL_REAP(18,3,96,24,26,28,46,61,76);
  public final int id,phase,duration,first;
  public final double reach;public final float damage;public final List<Integer> impacts;
  Skill(int id,int phase,int duration,int first,double reach,float damage,Integer... later){
   this.id=id;this.phase=phase;this.duration=duration;this.first=first;this.reach=reach;this.damage=damage;
   var a=new java.util.ArrayList<Integer>();if(first>0)a.add(first);a.addAll(List.of(later));impacts=List.copyOf(a);
  }
  public static Skill byId(int id){for(Skill a:values())if(a.id==id)return a;return NONE;}
  public boolean available(int phase){return this!=NONE&&this.phase==phase;}
  public boolean aerial(){return this==SKY_GRAB||this==SKY_HARVEST;}
 }
 public enum Material { LOG,STONE,EARTH,VINE }
 public static int lifetime(Material m){return switch(m){case LOG->600;case STONE->400;case EARTH->500;case VINE->240;};}
 public static int phase(float hp){return hp>PHASE_TWO?1:hp>PHASE_THREE?2:3;}
 public static int cooldown(int p){return p==1?19:p==2?27:16;}
 public static boolean air(double dy,boolean flying){return flying||dy>3.5;}
 public static boolean arc(double distance,double dot,double reach,double degrees){return distance<=reach&&(distance<.05||degrees>=360||dot>=Math.cos(Math.toRadians(degrees*.5)));}
 public static boolean expires(long now,long deadline,boolean ended){return ended||now>=deadline;}
 public static boolean capacity(int owner,int world){return owner<MAX_BLOCKS&&world<MAX_WORLD_BLOCKS;}
 private DozhinnikRules(){}
}
