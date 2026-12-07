package org.slavicmyths.refactoring;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.phys.Vec3;
import org.slavicmyths.entity.boss.marine.persistence.MarineBossSaveData;

public final class MarinePersistenceOffline {
    private static int checks;
    private static void check(boolean ok){checks++;if(!ok)throw new AssertionError("Marine native NBT "+checks);}
    public static void main(String[] args){
        UUID owner=UUID.fromString("12345678-1234-5678-90ab-1234567890ab");
        Vec3 previous=new Vec3(1,2,3),home=new Vec3(-4.3,1.9,8.7);
        for(int v:new int[]{Integer.MIN_VALUE,-1,0,1,20,21,22,1000,Integer.MAX_VALUE}){
            int a=v,b=v^1,c=v^2,d=v^3,e=v^4,f=v^5,g=v^6;
            CompoundTag tag=new CompoundTag();tag.putString("External","keep");
            MarineBossSaveData.writeSerpent(tag,a,b,c);
            check(tag.getInt("BiteCd")==a&&tag.getInt("GrabCd")==b&&tag.getInt("VortexCd")==c&&tag.contains("BiteCd",3));
            var s=MarineBossSaveData.readSerpent(tag);
            check(s.bite()==Math.max(0,a)&&s.grab()==Math.max(0,b)&&s.vortex()==Math.max(0,c));
            check(tag.getAllKeys().size()==4);
            CompoundTag p=new CompoundTag();MarineBossSaveData.writePike(p,a,b,c,d);
            var ps=MarineBossSaveData.readPike(p);
            check(p.getInt("BiteCd")==a&&p.getInt("GrabCd")==b&&p.getInt("TailCd")==c&&p.getInt("LeapCd")==d);
            check(ps.bite()==Math.max(0,a)&&ps.grab()==Math.max(0,b)&&ps.tail()==Math.max(0,c)&&ps.leap()==Math.max(0,d));
            check(p.getAllKeys().size()==4);
            for(Vec3 pos:new Vec3[]{null,home}){
                CompoundTag z=new CompoundTag();MarineBossSaveData.writeZmey(z,a,b,c,d,e,pos);
                var zs=MarineBossSaveData.readZmey(z,previous);
                check(z.getInt("BiteCooldown")==a&&z.getInt("TailCooldown")==b&&z.getInt("GrabCooldown")==c&&z.getInt("StormCooldown")==d&&z.getInt("FlightCooldown")==e);
                check(zs.bite()==a&&zs.tail()==b&&zs.grab()==c&&zs.storm()==d&&zs.flight()==e);
                check(z.contains("HomeX",6)==(pos!=null)&&zs.home().equals(pos==null?previous:pos));
                check(z.getAllKeys().size()==(pos==null?5:8));
                CompoundTag turtle=new CompoundTag();MarineBossSaveData.writeTurtle(turtle,a,b,pos);
                var ts=MarineBossSaveData.readTurtle(turtle,previous);
                check(turtle.getInt("Recovery")==a&&turtle.getInt("AttackSelection")==b);
                check(ts.recovery()==Math.clamp(a,0,21)&&ts.selection()==Math.max(0,b));
                check(ts.home().equals(pos==null?previous:pos)&&turtle.getAllKeys().size()==(pos==null?2:5));
            }
            for(UUID id:new UUID[]{null,owner}){
                CompoundTag q=new CompoundTag();MarineBossSaveData.writePharaohka(q,a,b,c,id,d,e,f,g);
                var qs=MarineBossSaveData.readPharaohka(q);
                check(q.getInt("DryTicks")==a&&q.getInt("MeleeCooldown")==b&&q.getInt("ShieldCooldown")==c);
                check(q.getInt("DashCooldown")==e&&q.getInt("SummonCooldown")==f&&q.getInt("CurrentCooldown")==g);
                check(qs.dry()==a&&qs.melee()==Math.max(0,b)&&qs.shield()==Math.max(0,c));
                check(qs.dash()==Math.max(0,e)&&qs.summon()==Math.max(0,f)&&qs.current()==Math.max(0,g));
                check(java.util.Objects.equals(qs.summoner(),id)&&qs.life()==(id==null?0:Math.max(0,d)));
                check(q.hasUUID("Summoner")== (id!=null)&&q.contains("MinionLife",3)==(id!=null)&&q.getAllKeys().size()==(id==null?6:8));
            }
            check(tag.getString("External").equals("keep"));
        }
        CompoundTag empty=new CompoundTag();
        check(MarineBossSaveData.readSerpent(empty).equals(new MarineBossSaveData.Serpent(0,0,0)));
        check(MarineBossSaveData.readPike(empty).equals(new MarineBossSaveData.Pike(0,0,0,0)));
        check(MarineBossSaveData.readZmey(empty,previous).home().equals(previous));
        check(MarineBossSaveData.readTurtle(empty,previous).home().equals(previous));
        empty.putDouble("HomeX",4);
        check(MarineBossSaveData.readZmey(empty,previous).home().equals(new Vec3(4,0,0)));
        combatTimelines();
        System.out.println("PASS "+checks+" marine native save keys and ordered attack/defense assertions");
    }

    // Exercise production timelines against independent original event traces without constructing entities/worlds.
    private static void combatTimelines(){
        Vec3 p=new Vec3(1,2,3), f=new Vec3(1,0,0), lock=new Vec3(9,8,7);
        for(int state=-1;state<=12;state++)for(int tick=-1;tick<=80;tick++)
            for(boolean locked:new boolean[]{false,true}){
                java.util.List<String> got=new java.util.ArrayList<>(), expected=new java.util.ArrayList<>();
                org.slavicmyths.entity.boss.marine.combat.ZhelvaAttackExecution.execute(state,tick,
                    ()->p,()->f,()->locked?lock:null,(t,a)->got.add("warning:"+t+":"+a),
                    (at,r,h,d,dot,dir)->got.add(impact(at,r,h,d,dot,dir)),
                    ()->got.add("wave"),(at,i)->at.add(i,0,0),(at,s)->got.add("swim:"+at+":"+s));
                if(state!=0&&state!=1){
                    expected.add("warning:"+tick+":"+state);
                    if(state==2&&tick==21)expected.add(impact(p.add(f.scale(3.6)).add(0,1.4,0),3.4,2.9,16F,-.2,1));
                    if((state==3||state==4)&&tick==25)expected.add(impact(p.add(0,1,0),5.4,2.6,13F,0,state==3?0:2));
                    if(state==5&&tick==32)expected.add("wave");
                    if(state==7&&tick==36)for(int i=0;i<3;i++)expected.add(impact(p.add(i,0,0),2.6,5.5,11F,-1,1));
                    if(locked&&state==8&&tick==36)expected.add(impact(lock,3.8,5,12F,-1,1));
                    if(locked&&state==11&&tick==30)expected.add(impact(lock,2.8,17,10F,-1,1));
                    if(state==9&&locked&&tick>=19&&tick<=38)expected.add("swim:"+lock+":"+ .31);
                    if(state==9&&tick==39)expected.add(impact(p.add(f.scale(2.8)),4.2,3.1,17F,-.1,1));
                    if(state==10&&tick==41)expected.add(impact(p.add(0,1.4,0),5.7,3.6,19F,-1,1));
                }
                check(got.equals(expected));
                boolean exposed=(state==2&&tick>=9&&tick<=27)||(state==5&&tick>=19&&tick<=34)
                    ||((state==9||state==10)&&tick>=30&&tick<=48);
                check(org.slavicmyths.entity.boss.marine.rules.ZhelvaRules.exposedHead(state,tick)==exposed);
                final int a=state;
                for(boolean head:new boolean[]{false,true})for(boolean frontal:new boolean[]{false,true})
                    for(boolean origin:new boolean[]{false,true}){
                        float damage=Float.NaN;
                        for(float amount:new float[]{.01F,20F,Float.POSITIVE_INFINITY,Float.NaN}){
                            damage=exposed&&frontal?amount*(head?1.65F:1.38F):a==6?amount*.57F:!frontal&&origin?amount*.84F:amount;
                            int[] calls={0};
                            float actual=org.slavicmyths.entity.boss.marine.rules.ZhelvaRules.effectiveDamage(amount,head,frontal,origin,
                                ()->{calls[0]++;return exposed;},()->{calls[0]++;return a;});
                            check(Float.floatToIntBits(damage)==Float.floatToIntBits(actual)&&calls[0]==(exposed&&frontal?1:2));
                        }
                    }
            }
        for(int state=-1;state<=8;state++)for(int tick=-1;tick<=80;tick++)
            for(int age=0;age<6;age++)for(boolean target:new boolean[]{false,true}){
                java.util.List<String> got=new java.util.ArrayList<>(), expected=new java.util.ArrayList<>();
                final int a=age;
                org.slavicmyths.entity.boss.marine.combat.StratimBirdAttackExecution.execute(state,tick,()->a,
                    target?()->p:null,(at,s)->got.add("fly:"+at+":"+s),(r,d,k,n)->got.add(hit(r,d,k,n)),
                    ()->got.add("particles"),()->got.add("clear"));
                switch(state){
                    case 2 -> {if(tick==11)expected.add(hit(5,22,.65,1));}
                    case 3 -> {if(tick>=13&&tick<=17)expected.add(hit(6,25,1,2));}
                    case 4 -> {
                        if(target&&tick<29)expected.add("fly:"+p.add(0,1,0)+":"+1.25);
                        if(tick>=20&&tick<=32)expected.add(hit(5,33,1.35,2));
                    }
                    case 5 -> {
                        if(tick==15)expected.add(hit(13,17,1.6,24));
                        if(tick>8&&tick<25&&age%3==0)expected.add("particles");
                    }
                    case 6 -> {
                        if(tick%4==0)expected.add("particles");
                        if(tick==25||tick==45||tick==65)expected.add(hit(17,12,.6,30));
                        if(tick==35||tick==55)expected.add("clear");
                    }
                    default -> {}
                }
                check(got.equals(expected));
            }
        for(double h:new double[]{Double.NaN,6.99,7,8,9.4,9.41,Double.POSITIVE_INFINITY})
            for(double v:new double[]{Double.NaN,-3.11,-3.1,0,3.1,3.11,Double.POSITIVE_INFINITY})
                check(org.slavicmyths.entity.boss.marine.rules.ZhelvaRules.insideWaveBand(h,v)==(h>=7&&h<=9.4&&Math.abs(v)<=3.1));
    }
    private static String impact(Vec3 at,double r,double h,float d,double dot,int dir){
        return at+":"+r+":"+h+":"+d+":"+dot+":"+dir;
    }
    private static String hit(double r,float d,double k,int n){return r+":"+d+":"+k+":"+n;}
}
