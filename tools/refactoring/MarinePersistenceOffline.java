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
        System.out.println("PASS "+checks+" marine native save keys, signed/clamped cooldown, owner and home assertions");
    }
}
