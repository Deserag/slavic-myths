package org.slavicmyths.refactoring;

import java.util.Set;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.phys.Vec3;
import org.slavicmyths.entity.boss.mor.higher.HigherSnapshot;

public final class HigherMorPersistenceOffline {
 private static int checks;
 private static void check(boolean ok){checks++;if(!ok)throw new AssertionError("higher snapshot check "+checks);}
 private static final String P="slavicmyths:higher_";
 public static void main(String[] args){
  var absent=HigherSnapshot.read(new CompoundTag());
  check(!absent.phase()&&absent.clock()==0&&absent.skill()==0&&absent.heading().equals(Vec3.ZERO));
  for(int skill=-1;skill<=20;skill++)for(int n:new int[]{Integer.MIN_VALUE,-1,0,1,39,40,41,47,48,49,59,60,61,189,190,191,239,240,241,Integer.MAX_VALUE})
   for(Vec3 heading:new Vec3[]{Vec3.ZERO,new Vec3(1,0,0),new Vec3(.3,.4,.5),new Vec3(2,0,0),new Vec3(Double.NaN,0,0),new Vec3(0,Double.POSITIVE_INFINITY,0)}){
    CompoundTag tag=new CompoundTag();tag.putBoolean(P+"phase",true);tag.putInt(P+"clock",n);tag.putInt(P+"wait",n);
    tag.putInt(P+"beam",n);tag.putInt(P+"cloud",n);tag.putInt(P+"ground",n);tag.putInt(P+"skill",skill);
    tag.putDouble(P+"x",heading.x);tag.putDouble(P+"y",heading.y);tag.putDouble(P+"z",heading.z);
    var s=HigherSnapshot.read(tag);
    check(s.phase());check(s.clock()==Math.clamp(n,0,48));check(s.waitTicks()==Math.clamp(n,0,40));
    check(s.beam()==Math.clamp(n,0,190));check(s.cloud()==Math.clamp(n,0,240));check(s.ground()==Math.clamp(n,0,60));
    check(s.skill()==((skill==10||skill==11||skill==12||skill==13||skill==15)?skill:0));
    Vec3 expected=Double.isFinite(heading.x)&&Double.isFinite(heading.y)&&Double.isFinite(heading.z)&&heading.lengthSqr()<=1.01?heading:Vec3.ZERO;
    check(s.heading().equals(expected));
    CompoundTag saved=new CompoundTag();saved.putString("ExternalData","retained");s.write(saved);
    check(saved.getAllKeys().equals(Set.of("ExternalData",P+"phase",P+"clock",P+"wait",P+"beam",P+"cloud",P+"ground",P+"skill",P+"x",P+"y",P+"z")));
    check(saved.contains(P+"phase",1)&&saved.contains(P+"skill",3)&&saved.contains(P+"x",6));
    check(saved.getString("ExternalData").equals("retained"));check(HigherSnapshot.read(saved).equals(s));
   }
  System.out.println("PASS "+checks+" higher Mor actual NBT schema, clamp, legacy and roundtrip assertions");
 }
}
