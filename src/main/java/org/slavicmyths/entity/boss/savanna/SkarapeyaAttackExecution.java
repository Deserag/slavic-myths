package org.slavicmyths.entity.boss.savanna;

import java.util.List;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import static org.slavicmyths.savanna.SkarapeyaRules.*;
import static org.slavicmyths.entity.boss.savanna.ai.SavannaMovement.flat;

/** Native attack timeline with authoritative transient aim and captive rescue damage. */
final class SkarapeyaAttackExecution {
 private final Skarapeya owner;
 private Vec3 aim=Vec3.ZERO;
 private UUID grabbed;
 private float escapeDamage;
 SkarapeyaAttackExecution(Skarapeya owner){this.owner=owner;}
 void aimAt(LivingEntity t){aim=t==null?owner.position():t.position();if(t!=null)owner.face(aim);}
 void resetEscapeDamage(){escapeDamage=0;}
 void clearCapture(){grabbed=null;}
 void rescueDamage(float before){if(grabbed!=null){escapeDamage+=Math.max(0,before-owner.getHealth());if(escapeDamage>=60)grabbed=null;}}
 void advance(ServerLevel w,LivingEntity t,List<LivingEntity> xs){int a=owner.action(),n=owner.age()+1;owner.attackAge(n);if(a==TRANSFORM){if(n%8==0)owner.ring(w,owner.position(),4,0);if(n>=LENGTH[a])owner.finish();return;}if(t==null){owner.finish();return;}if(n<=12){aim=t.position();owner.face(aim);}int p=owner.phase()==1?0:owner.first(),q=owner.phase()==1?-1:owner.second();if(owner.phase()==3&&a!=ULTIMATE&&n%8==0)owner.retreat(t,1.65);switch(a){
 case BITE->{if(n==18)owner.area(xs,7,.2,24,0,-1,.3);}
 case GRAB,COIL->{if(n==22&&owner.near(t,owner.position(),7)&&owner.hasLineOfSight(t)){grabbed=t.getUUID();escapeDamage=0;}if(grabbed!=null){var x=owner.lookup(w,grabbed);if(x==null||!owner.near(x,owner.position(),9)){grabbed=null;break;}Vec3 at=owner.position().add(owner.front().scale(3));if(w.noCollision(x,x.getBoundingBox().move(at.subtract(x.position())))){x.teleportTo(at.x,at.y,at.z);x.setDeltaMovement(Vec3.ZERO);x.fallDistance=0;}else grabbed=null;if(grabbed!=null&&a==COIL&&n>=25&&n<=85&&(n-25)%20==0)owner.hit(x,8,0,-1,0);if(grabbed!=null&&a==GRAB&&n==45){owner.hit(x,28,0,-1,1.8);grabbed=null;}if(n==85)grabbed=null;}}
 case TAIL->{if(n==22)owner.area(xs,10,-1,26,0,-1,1.8);}
 case CHARGE->{if(n>=16&&n<=32)owner.getNavigation().moveTo(aim.x,aim.y,aim.z,1.8);if(n==33)owner.area(xs,8,-.4,28,0,-1,1.3);}
 case RING->{if(n==10)owner.ring(w,aim,9,0);if(n==55)for(var x:xs)if(owner.near(x,aim,9)&&owner.front().dot(flat(x.position().subtract(aim)))<.75)owner.hit(x,30,0,-1,1);}
 case SPIT->{if(n==28){Vec3 from=owner.position().add(owner.front().scale(2)).add(0,4.5,0);for(int i=-2;i<=2;i++)owner.bolt(from,aim.add(i*1.5,1,0),0,-1,22);}}
 case SLASH->{if(n==24)owner.area(xs,8,.1,26,p,q,1.1);}
 case SPIN->{if(n==24||n==44)owner.area(xs,10,-1,24,p,q,1.2);}
 case BLADE_WAVE->{if(n==30)owner.wave(owner.position(),owner.front(),42,p,q,35,false);}
 case DUAL->{if(n==22)owner.area(xs,8,0,23,p,-1,.3);if(n==38)owner.area(xs,8,0,23,q<0?p:q,-1,.5);}
 case THROW->{if(n==25||n==46)owner.bolt(owner.position().add(0,4,0),aim.add(0,1,0),n==25||q<0?p:q,-1,28);}
 case HOROVOD->{if(n>=40&&n<=180&&n%20==0){double r=6+(n-40)*.14;for(int i=0;i<6;i++){double th=i*Math.PI/3+n*.035;Vec3 at=owner.position().add(r*Math.cos(th),0,r*Math.sin(th));owner.zone(w,at,2.2,140,i%2==0||q<0?p:q,-1,0);for(var x:xs)if(owner.near(x,at,2.2))owner.hit(x,30,p,q,0);}}}
 case DOUBLE->{if(n>=40&&n<=115&&(n-40)%15==0)owner.wave(owner.position(),owner.front(),24,((n-40)/15)%2==0||q<0?p:q,-1,35,false);}
 case PULSE->{if(n==35)owner.wave(owner.position(),owner.front(),42,p,q,30,false);}
 case GROUND->{if(n==40)for(int i=0;i<7;i++){double th=i*2*Math.PI/7;owner.zone(w,aim.add(Math.cos(th)*9,0,Math.sin(th)*9),4,owner.phase()==3?360:280,(p+i)%7,-1,28);}}
 case RAIN->{if(n>=40&&n<148&&(n-40)%6==0){double th=owner.attackRandom()*2*Math.PI,r=2+owner.attackRandom()*18;owner.zone(w,aim.add(Math.cos(th)*r,0,Math.sin(th)*r),2.3,120,1,-1,20);}}
 case GAZE->{if(n==42)owner.area(xs,25,.75,28,5,-1,0);}
 case BLOOD->{if(n==10)owner.ring(w,aim,5,6);if(n==45)for(var x:xs)if(owner.near(x,aim,5))owner.hit(x,40,6,-1,.5);}
 case ULTIMATE->{if(n<=420&&n%8==0){int m=Math.min(6,n/60);owner.attackFirst(m);owner.attackSecond((m+3)%7);owner.note(w);}if(n>=60&&n<=420&&n%60==0){int m=(n/60-1)%7;owner.wave(owner.position(),owner.front(),24,m,(m+3)%7,40,true);}if(n>=60&&n<=420&&n%30==0){double th=n*.04;owner.zone(w,aim.add(8*Math.cos(th),0,8*Math.sin(th)),4,100,owner.first(),owner.second(),0);}if(n>420)owner.getNavigation().stop();}
 default->{}
 }if(n>=LENGTH[a])owner.finish();}
}
