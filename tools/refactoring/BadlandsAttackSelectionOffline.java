package org.slavicmyths.refactoring;

import java.util.Random;
import org.slavicmyths.entity.boss.badlands.ai.*;
import org.slavicmyths.entity.boss.badlands.rules.*;
import org.slavicmyths.entity.boss.badlands.rules.AspidRules.Attack;
import static org.slavicmyths.entity.boss.badlands.rules.AspidRules.Attack.*;

/** Differential test of the extracted decision loops, without native entity startup. */
public final class BadlandsAttackSelectionOffline {
    private static long assertions;

    private static final class Trace {
        final StringBuilder calls=new StringBuilder();
        final int phase,mask,cooling;
        final boolean air,sight;
        final long time;
        final double heat,distance,tail,height;
        final long[] ready;
        Trace(int phase,int mask,int cooling,boolean air,boolean sight,long time,
              double heat,double distance,double tail,double height,long[] ready) {
            this.phase=phase;this.mask=mask;this.cooling=cooling;this.air=air;this.sight=sight;
            this.time=time;this.heat=heat;this.distance=distance;this.tail=tail;this.height=height;this.ready=ready;
        }
        Trace copy(){return new Trace(phase,mask,cooling,air,sight,time,heat,distance,tail,height,ready);}
        int phase(){calls.append("p;");return phase;}
        int mask(){calls.append("m;");return mask;}
        int cooling(){calls.append("c;");return cooling;}
        boolean airborne(){calls.append("a;");return air;}
        boolean sight(){calls.append("s;");return sight;}
        long now(){calls.append("n;");return time;}
        double heat(){calls.append("h;");return heat;}
        double distance(){calls.append("d;");return distance;}
        double tail(){calls.append("t;");return tail;}
        double height(){calls.append("y;");return height;}
        boolean available(int a){calls.append("r").append(a).append(';');return ready[a]<=time;}
    }

    private static AspidAttackAI.Choice legacyAspid(int sequence,long[] ready,int airTicks,int groundTicks,Trace t) {
        Attack[] choices=t.airborne()?new Attack[]{DIVE,WING_PASS,SKY_WHIP,COPPER_DUST,BLADE_RAIN,VORTEX,ULTIMATE,LAND}:
            new Attack[]{BITE,TAIL,BODY_WAVE,SLAM,COILS,COPPER_DUST,TAKEOFF};
        double d=t.distance();
        for(int i=0;i<choices.length;i++){
            Attack a=choices[Math.floorMod(sequence+i,choices.length)];
            if(!a.allowed(t.phase(),t.airborne(),t.cooling()>0)||ready[a.ordinal()]>t.now())continue;
            if(t.airborne()&&a!=LAND&&a!=ULTIMATE&&airTicks+a.duration>AspidRules.maxFlight(t.phase()))continue;
            if(a==COILS&&t.phase()==2||a==TAKEOFF&&groundTicks<AspidRules.minGround(t.phase())||a==ULTIMATE&&t.heat()>75||a==LAND&&airTicks<100)continue;
            double range=switch(a){case BITE->7;case TAIL,SLAM,BODY_WAVE->30;case COILS->7;case COPPER_DUST->18;case TAKEOFF,LAND->96;default->48;};
            if(d>range)continue;if(a==COILS&&d<2.8)continue;if(a==TAIL&&t.tail()>15)continue;
            return new AspidAttackAI.Choice(a,i+1);
        }
        return new AspidAttackAI.Choice(IDLE,0);
    }
    private static BasiliskAttackAI.Choice legacyBasilisk(int sequence,Trace t) {
        for(int i=0;i<12;i++){
            var a=BasiliskRules.Attack.values()[Math.floorMod(sequence+i,12)];
            if(t.available(a.ordinal()))return new BasiliskAttackAI.Choice(a,i+1);
        }
        return null;
    }
    private static BadlandsAttackChoice legacyClay(int sequence,double d,int rebuilds,long[] ready,Trace t) {
        int[] order={1,2,3,4,5,6,11,7,8,9,10};
        for(int i=0;i<order.length;i++){
            int a=order[Math.floorMod(sequence+i,order.length)];
            double reach=switch(a){case 1,2->7;case 6->16;case 10->12;case 3->18;case 5->16;case 4,9,11->32;case 7,8->24;default->0;};
            if(!ClayGolemRules.allowed(a,t.phase(),t.mask(),rebuilds)||ready[a]>t.now()||d>reach||(!t.sight()&&a!=8&&a!=7)||a==4&&d<7||a==9&&d<10)continue;
            return new BadlandsAttackChoice(a,i+1);
        }
        return new BadlandsAttackChoice(0,0);
    }
    private static BadlandsAttackChoice legacyGold(int sequence,double d,long[] ready,Trace t) {
        int[] order={1,2,3,5,4,6,7};
        for(int i=0;i<order.length;i++){
            int a=order[Math.floorMod(sequence+i,order.length)];
            double reach=switch(a){case 1->6;case 2->7;case 3->24;case 5->12;case 4->28;case 6->20;case 7->18;default->0;};
            if(GoldLizardRules.allowed(a,t.phase())&&ready[a]<=t.now()&&d<=reach&&(a==4||t.sight())&&(a!=3||d>5)&&(a!=6||d>6))return new BadlandsAttackChoice(a,i+1);
        }
        return new BadlandsAttackChoice(0,0);
    }
    private static BadlandsAttackChoice legacyGriffon(int sequence,int groundWindow,boolean callUsed,double d,Trace t) {
        int[] options=t.phase()==1?new int[]{5,4,8,6,3}:new int[]{5,4,7,9};
        for(int i=0;i<options.length;i++){
            int a=options[Math.floorMod(sequence+i,options.length)];
            if(!t.available(a)||a==8&&callUsed||groundWindow>0&&(a==3||a==6))continue;
            boolean close=a==5?d<=4.2:a==4?d<=6:a==6?d<=14:a==7?d<=8:a==9?d<=18:a==3?d<=30:d<=26;
            if(close&&t.height()<12&&t.sight())return new BadlandsAttackChoice(a,i+1);
        }
        return new BadlandsAttackChoice(0,0);
    }
    private static void equal(Object expected,Object actual,Trace old,Trace now,String label) {
        if(!java.util.Objects.equals(expected,actual))throw new AssertionError(label+" decision: "+expected+" != "+actual);
        assertions++;
        if(!old.calls.toString().contentEquals(now.calls))throw new AssertionError(label+" callback order: "+old.calls+" != "+now.calls);
        assertions++;
        old.calls.setLength(0);now.calls.setLength(0);
    }
    public static void main(String[] args) {
        Random random=new Random(0xBAD1A);
        double[] limits={0,2.8,4.2,5,6,7,8,10,12,14,15,16,18,20,24,26,28,30,32,48,96,Double.NaN};
        for(int i=0;i<20000;i++){
            double d=i%4==0?limits[(i/4)%limits.length]:i%4==1?Math.nextUp(limits[(i/4)%limits.length]):i%4==2?Math.nextDown(limits[(i/4)%limits.length]):random.nextDouble()*100;
            int seq=i%19==0?Integer.MAX_VALUE:i%19==1?Integer.MIN_VALUE:random.nextInt();
            int p=1+random.nextInt(3),mask=random.nextInt(128),cooling=random.nextInt(3);
            int airTicks=random.nextInt(601),groundTicks=random.nextInt(601),rebuilds=random.nextInt(5),window=random.nextInt(3)-1;
            long time=random.nextInt(1000);
            long[] ready=new long[18];for(int j=0;j<ready.length;j++)ready[j]=time+random.nextInt(3)-1;
            boolean callUsed=random.nextBoolean();
            Trace old=new Trace(p,mask,cooling,random.nextBoolean(),random.nextBoolean(),time,random.nextDouble()*100,d,random.nextDouble()*30,random.nextDouble()*24,ready),now=old.copy();
            equal(legacyAspid(seq,ready,airTicks,groundTicks,old),AspidAttackAI.choose(seq,ready,airTicks,groundTicks,now::airborne,now::phase,now::cooling,now::now,now::heat,now::distance,now::tail),old,now,"Aspid");
            equal(legacyBasilisk(seq,old),BasiliskAttackAI.choose(seq,a->now.available(a.ordinal())),old,now,"Basilisk");
            equal(legacyClay(seq,d,rebuilds,ready,old),ClayGolemAttackAI.choose(seq,d,now::phase,now::mask,rebuilds,ready,now::now,now::sight),old,now,"Clay");
            equal(legacyGold(seq,d,ready,old),GoldLizardAttackAI.choose(seq,d,now::phase,ready,now::now,now::sight),old,now,"Gold");
            equal(legacyGriffon(seq,window,callUsed,d,old),GriffonBossAttackAI.choose(seq,now::phase,window,callUsed,d,now::available,now::height,now::sight),old,now,"Griffon");
        }
        System.out.println("PASS Badlands attack selection: "+assertions+" decisions and callback trace assertions");
    }
}
