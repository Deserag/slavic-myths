package org.slavicmyths.verify;

import java.util.Random;
import org.slavicmyths.entity.boss.desert.ai.*;
import org.slavicmyths.entity.boss.desert.rules.AntRules;
import org.slavicmyths.entity.boss.desert.rules.LamyaRules;

/** Compare selectors and lazy callback order to the pre-extraction decisions. */
public final class DesertAttackSelectionOffline {
    private static long assertions;

    private static final class Trace {
        final StringBuilder calls = new StringBuilder();
        final Random rng;
        final int phase, stagger;
        final int[] cd;
        final boolean ground, sight;
        final double rear;
        Trace(long seed, int phase, int stagger, int[] cd, boolean ground, boolean sight, double rear) {
            rng = new Random(seed); this.phase = phase; this.stagger = stagger;
            this.cd = cd; this.ground = ground; this.sight = sight; this.rear = rear;
        }
        int phase() { calls.append("p;"); return phase; }
        int stagger() { calls.append("m;"); return stagger; }
        boolean ground() { calls.append("g;"); return ground; }
        boolean sight() { calls.append("s;"); return sight; }
        double rear() { calls.append("r;"); return rear; }
        boolean ready(int a) {
            calls.append("c").append(a).append(';');
            return cd[a] == 0 && (a != 5 && a != 6 || a == 5 && phase >= 2 || a == 6 && phase >= 3);
        }
        int roll(int n) { calls.append("R").append(n).append(';'); return rng.nextInt(n); }
    }

    private static void equal(int expected, int actual, String label) {
        if (expected != actual) throw new AssertionError(label + ": " + expected + " != " + actual);
        assertions++;
    }
    private static void trace(Trace old, Trace now, String label) {
        if (!old.calls.toString().contentEquals(now.calls)) {
            throw new AssertionError(label + " callback order: " + old.calls + " != " + now.calls);
        }
        assertions++;
        old.calls.setLength(0); now.calls.setLength(0);
    }

    private static int legacyHala(double dist, int phase, int seq, int[] cd, Trace t) {
        if (dist<=5&&cd[8]==0) return 8;
        if (dist<=12&&cd[6]==0) return 6;
        if (phase==3&&dist<=30&&cd[9]==0&&seq>=3&&seq%5==0) return 9;
        if (phase>=2&&dist>=7&&dist<=12&&cd[7]==0&&seq>=4&&seq%6==0&&t.ground()) return 7;
        int[] spells={3,2,5,4};
        for(int i=0;i<spells.length;i++){int k=spells[(seq+i)%spells.length];if(cd[k]==0&&dist<=(k==2?40:32))return k;}
        return 0;
    }
    private static int legacyIndrik(double d, Trace t, int[] cd, int seq) {
        if(t.phase()>=2&&d<=20&&cd[6]==0&&seq%4==0)return 6;
        if(t.phase()>=2&&d<=10&&cd[5]==0&&seq%3==0)return 5;
        if(d<=6&&cd[3]==0)return 3;
        if(d<=9&&cd[4]==0)return 4;
        if(d>=5&&d<=24&&cd[7]==0)return 7;
        if(t.phase()==3&&d<=12&&cd[9]==0&&seq%4==2)return 9;
        if(d<=24&&cd[8]==0)return 8;
        return 0;
    }
    private static int legacyLamya(int p,int sequence,int[] cooldown,double d,Trace t) {
        int[] choices=p==3?new int[]{13,10,11,12,9,3,4,5,6,7,8}:p==2?new int[]{10,11,12,9,3,4,5,6,7,8}:new int[]{3,4,5,6,7,8};
        for(int i=0;i<choices.length;i++){int a=choices[(sequence+i)%choices.length];if(cooldown[a]>0||(LamyaRules.mask(a)&t.stagger())!=0||((a==6||a==8)&&d>3.5)||(a==7&&d>5))continue;return a;}
        return 0;
    }
    private static int legacySand(double dist,int near,Trace t) {
        if(t.phase()==3&&dist<=10&&t.ready(6)&&(near>=2||t.roll(5)==0))return 6;
        if(dist>6.5&&dist<=16&&t.ready(4))return 4;
        if(dist<=6&&t.phase()>=2&&t.ready(5)&&(near>1||t.roll(4)==0))return 5;
        if(dist<=4.4&&t.ready(2))return 2;
        if(dist<=6&&t.ready(3))return 3;
        return 0;
    }
    private static int legacyStorm(double d,int phase,int[] cd,int sequence) {
        if(phase==3&&d<10&&cd[5]==0&&sequence%3==0)return 5;
        if(phase>=2&&d<14&&cd[3]==0&&sequence%3==1)return 3;
        if(d<14&&cd[4]==0&&sequence%3==2)return 4;
        if(d<5&&cd[1]==0)return 1;
        if(d<17&&cd[2]==0)return 2;
        if(d<14&&cd[4]==0)return 4;
        return 0;
    }
    private static int legacyColony(double dist,int p,int[] cd,long ground,long air,int total) {
        if(dist<=24&&cd[5]==0&&ground<AntRules.cap(false,p))return 5;
        if(dist<=24&&p>=2&&cd[6]==0&&air<AntRules.cap(true,p))return 6;
        if(dist<=24&&p>=2&&cd[7]==0&&total>=5)return 7;
        return 0;
    }
    private static int legacyMelee(double dist,int[] cd,Trace t) {
        if(dist<=4.5&&t.rear()<-1&&cd[4]==0)return 4;
        if(dist<=4&&cd[2]==0)return 2;
        if(dist<=4&&cd[3]==0)return 3;
        return 0;
    }
    private static int legacyMinion(boolean flying,int rest,double d,Trace t) {
        if(flying&&t.ground())return 11;
        if(rest==0&&t.sight()&&(flying?d<12:d<2.1))return flying?13:2;
        return 0;
    }
    public static void main(String[] args) {
        Random random=new Random(0xD35E47);
        double[] boundaries={0,2.1,3.5,4,4.4,4.5,5,6,6.5,7,9,10,12,14,16,17,20,24,30,32,40,Double.NaN};
        for(int i=0;i<20000;i++){
            double d=i%3==0?boundaries[i%boundaries.length]:random.nextDouble()*42;
            if(i%3==1&&i<boundaries.length*6)d=Math.nextUp(boundaries[i%boundaries.length]);
            int p=1+random.nextInt(3),seq=random.nextInt(1024),near=random.nextInt(5),stagger=random.nextInt(8);
            int[] cd=new int[18];for(int j=0;j<cd.length;j++)cd[j]=random.nextInt(3)==0?20:0;
            boolean ground=random.nextBoolean(),sight=random.nextBoolean(),flying=random.nextBoolean();
            double rear=random.nextDouble()*6-3;int rest=random.nextInt(2),colonyGround=random.nextInt(23),colonyAir=random.nextInt(9);
            long seed=random.nextLong();
            Trace old=new Trace(seed,p,stagger,cd,ground,sight,rear),now=new Trace(seed,p,stagger,cd,ground,sight,rear);
            equal(legacyHala(d,p,seq,cd,old),HalaAttackAI.choose(d,p,seq,cd,now::ground),"Hala");trace(old,now,"Hala");
            equal(legacyIndrik(d,old,cd,seq),IndrikAttackAI.choose(d,now::phase,cd,seq),"Indrik");trace(old,now,"Indrik");
            equal(legacyLamya(p,seq,cd,d,old),LamyaAttackAI.choose(p,seq,cd,d,now::stagger),"Lamya");trace(old,now,"Lamya");
            equal(legacySand(d,near,old),SandKingAttackAI.choose(d,near,now::phase,now::ready,now::roll),"SandKing");trace(old,now,"SandKing");
            equal(legacyStorm(d,p,cd,seq),StormIdolAttackAI.choose(d,p,cd,seq),"StormIdol");
            equal(legacyColony(d,p,cd,colonyGround,colonyAir,colonyGround+colonyAir),AntQueenAttackAI.chooseColony(d,p,cd,colonyGround,colonyAir,colonyGround+colonyAir),"Ant colony");
            equal(legacyMelee(d,cd,old),AntQueenAttackAI.chooseMelee(d,cd,now::rear),"Ant queen melee");trace(old,now,"Ant queen melee");
            equal(legacyMinion(flying,rest,d,old),AntMinionAttackAI.choose(flying,rest,d,now::ground,now::sight),"Ant minion");trace(old,now,"Ant minion");
        }
        System.out.println("PASS desert attack selection: "+assertions+" decisions and callback trace assertions");
    }
}
