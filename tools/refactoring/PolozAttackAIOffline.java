package org.slavicmyths.refactoring;
import java.util.*;
import java.util.function.*;
import org.slavicmyths.entity.boss.serpent.poloz.ai.PolozAttackAI;
public final class PolozAttackAIOffline {
 static int reference(IntSupplier phase, IntUnaryOperator random, int[] cooldowns, DoubleSupplier headDistance, DoubleSupplier tailDistance, BooleanSupplier ringSpace, DoubleSupplier targetDistance, IntSupplier minions){int pool=phase.getAsInt()==1?4:6,start=random.applyAsInt(pool);for(int k=0;k<pool;k++){int skill=1+(start+k)%pool;if(cooldowns[skill-1]>0)continue;if(skill==1&&headDistance.getAsDouble()>36)continue;if(skill==4&&tailDistance.getAsDouble()>81)continue;if(skill==5&&(!ringSpace.getAsBoolean()||targetDistance.getAsDouble()>20))continue;if(skill==6&&minions.getAsInt()+(phase.getAsInt()==3?6:4)>8)continue;return skill;}return 0;}
 static int run(boolean candidate,int phase,int start,int[] cds,double head,double tail,boolean ring,double target,int minions,List<String> calls){
  IntSupplier p=()->{calls.add("phase");return phase;}; IntUnaryOperator r=n->{calls.add("rng:"+n);return start%n;}; DoubleSupplier h=()->{calls.add("head");return head;},t=()->{calls.add("tail");return tail;},d=()->{calls.add("target");return target;}; BooleanSupplier b=()->{calls.add("ring");return ring;}; IntSupplier m=()->{calls.add("minions");return minions;};
  return candidate?PolozAttackAI.choose(p,r,cds,h,t,b,d,m):reference(p,r,cds,h,t,b,d,m);
 }
 public static void main(String[] args){long count=0;double[] distances={0,20,20.01,36,36.01,81,81.01,Double.NaN};for(int p=1;p<=3;p++)for(int start=0;start<6;start++)for(int mask=0;mask<64;mask++)for(double d:distances)for(boolean ring:new boolean[]{false,true})for(int m:new int[]{0,2,4,8}){int[] cds=new int[6];for(int i=0;i<6;i++)cds[i]=(mask>>i)&1;List<String>a=new ArrayList<>(),b=new ArrayList<>();int x=run(false,p,start,cds,d,d,ring,d,m,a),y=run(true,p,start,cds,d,d,ring,d,m,b);if(x!=y||!a.equals(b))throw new AssertionError("selection/trace "+a+" "+b);count++;}for(int i=-2;i<10;i++)if(PolozAttackAI.windup(i)!=(i==1?30:i==2||i==3||i==5?40:24))throw new AssertionError("windup");System.out.println("PASS Poloz attack selection "+count+" cases and lazy callback traces");}
}
