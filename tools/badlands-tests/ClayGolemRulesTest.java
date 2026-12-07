import org.slavicmyths.entity.boss.badlands.geometry.ClayGolemPose;
import org.slavicmyths.entity.boss.badlands.rules.ClayGolemRules;
import static org.slavicmyths.entity.boss.badlands.rules.ClayGolemRules.*;
public class ClayGolemRulesTest {
 static void check(boolean b){if(!b)throw new AssertionError();}
 public static void main(String[] args){
  check(HP==1800&&phase(901)==1&&phase(900)==2);
  check(armor(ALL)==24&&armor(0)==6&&speed(0)==1.5F);
  check(duration(SLAM,0)<duration(SLAM,ALL));
  check(Math.abs(contact(SLAM,ALL,1)/(double)duration(SLAM,ALL)-.60)<.02);
  check(Math.abs(contact(THROW,ALL,1)/(double)duration(THROW,ALL)-.56)<.03);
  check(movement(ALL)==.14&&movement(0)<.19);
  var sweep=org.slavicmyths.entity.boss.badlands.geometry.ClayGolemPose.sample(SWEEP,.52F,0,0);check(sweep.heavyYaw()>50);
  // Sub-frame sampling at 240 Hz must be finite and continuous, even at fastest armor stage.
  for(int action=IDLE;action<=DEATH;action++){
   int ticks=duration(action,0),release=contact(action,0,2);
   var prev=org.slavicmyths.entity.boss.badlands.geometry.ClayGolemPose.sample(action,0,0,0);
   for(int i=1;i<=ticks*12;i++){
    float p=org.slavicmyths.entity.boss.badlands.geometry.ClayGolemPose.contactProgress(action,i/12F,ticks,release);
    var next=org.slavicmyths.entity.boss.badlands.geometry.ClayGolemPose.sample(action,p,0,0);
    float[] a=prev.channels(),b=next.channels();
    for(int j=0;j<a.length;j++)check(Float.isFinite(b[j])&&Math.abs(a[j]-b[j])<12);
    float[] point=next.point(13,-23,-5,59),fast=new float[3];next.prepare().point(13,-23,-5,59,fast);
    for(int j=0;j<3;j++)check(Math.abs(point[j]-fast[j])<.0001F);
    prev=next;
   }
  }
  var outgoing=org.slavicmyths.entity.boss.badlands.geometry.ClayGolemPose.sample(SLAM,.44F,0,0);
  var incoming=org.slavicmyths.entity.boss.badlands.geometry.ClayGolemPose.sample(IDLE,0,0,0);
  check(outgoing.blend(incoming,0).equals(outgoing));check(outgoing.blend(incoming,1).equals(incoming));
  check(Math.abs(org.slavicmyths.entity.boss.badlands.geometry.ClayGolemPose.contactProgress(BURIAL,30,duration(BURIAL,0),30)-.55F)<.00001F);
  float clock=0;for(int i=0;i<100;i++){float next=org.slavicmyths.entity.boss.badlands.geometry.ClayGolemPose.advanceClock(clock,(i/4)*4,80);check(next>=clock&&next-clock<1.36F);clock=next;}check(clock==80);
  check(!allowed(SLAM,2,ALL&~(1<<HEAVY),0));
  check(allowed(REBUILD,1,0,2)&&!allowed(REBUILD,1,0,3)&&!allowed(REBUILD,2,0,0));
  check(!allowed(BURST,1,ALL,0)&&allowed(BURST,2,ALL,0));
  check(trapLimit(1)==3&&trapLimit(2)==5&&trapTicks(2)==200&&contact(BURIAL,ALL,2)==30);
  check(damage(SLAM,2)==36&&damage(BURST,2)==36);
  var centered=org.slavicmyths.badlands.ClayGolemBurialPlan.at(.5,64,.5);
  var seam=org.slavicmyths.badlands.ClayGolemBurialPlan.at(.99,64,.99);
  check(centered.shell().size()==33&&seam.shell().size()==52);
  check(seam.valid()&&seam.overlaps(centered)&&!seam.overlaps(org.slavicmyths.badlands.ClayGolemBurialPlan.at(9.5,64,9.5)));
  System.out.println("ClayGolemRulesTest passed");
 }
}
