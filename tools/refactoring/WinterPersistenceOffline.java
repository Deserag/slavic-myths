package org.slavicmyths.refactoring;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import org.slavicmyths.combat.CreatureHealthBalance;
import org.slavicmyths.entity.boss.winter.persistence.WinterBossSaveData;
import org.slavicmyths.entity.boss.winter.karachun.persistence.KarachunSaveData;
import org.slavicmyths.winterboss.ShipCaptainCombat;
public final class WinterPersistenceOffline {
    private static int checks;
    private static void check(boolean ok){checks++;if(!ok)throw new AssertionError("Winter native NBT "+checks);}
    public static void main(String[] args){
        UUID session=UUID.fromString("12345678-1234-5678-90ab-1234567890ab"),owner=UUID.fromString("87654321-4321-8765-ba09-ba0987654321");
        for(int v:new int[]{Integer.MIN_VALUE,-1,0,1,25,100,1000,Integer.MAX_VALUE}){
            for(boolean phase:new boolean[]{false,true}){
                CompoundTag tag=new CompoundTag();tag.putString("ExternalData","keep");
                WinterBossSaveData.writeWolverine(tag,v,v,v,phase);
                check(tag.getInt("WolverineRoar")==v&&tag.getInt("WolverineBuff")==v&&tag.getInt("WolverineAttack")==v);
                check(WinterBossSaveData.wolverineRoar(tag)==Math.max(0,v)&&WinterBossSaveData.wolverineBuff(tag)==Math.max(0,v)&&WinterBossSaveData.wolverineAttack(tag)==Math.max(0,v));
                check(WinterBossSaveData.wolverinePhase(tag)==phase&&tag.contains("WolverinePhaseTwo",1));
                WinterBossSaveData.writeOwl(tag,v,phase);
                check(WinterBossSaveData.owlCursor(tag)==v&&WinterBossSaveData.owlPhase(tag)==phase&&tag.contains("OwlCursor",3));
                WinterBossSaveData.writeQueen(tag,((long)v)*4000000000L,phase);
                check(WinterBossSaveData.queenReadyAt(tag)==((long)v)*4000000000L&&WinterBossSaveData.queenInterrupted(tag)==phase&&tag.contains("QueenReadyAt",4));
                check(tag.getString("ExternalData").equals("keep"));
                ShipCaptainCombat source=new ShipCaptainCombat(),restored=new ShipCaptainCombat();
                for(var a:ShipCaptainCombat.Attack.values())source.restoreCooldown(a,v);
                WinterBossSaveData.writeCaptain(tag,source);WinterBossSaveData.readCaptain(tag,restored);
                for(var a:ShipCaptainCombat.Attack.values()){
                    check(tag.getInt("CaptainCooldown_"+a.name())==Math.max(0,Math.min(a.cooldown,v)));
                    check(restored.cooldown(a)==source.cooldown(a));
                }
            }
        }
        for(UUID s:new UUID[]{null,session})for(UUID o:new UUID[]{null,owner}){
            CompoundTag tag=new CompoundTag();Vec3 pos=new Vec3(-4.3,1.9,8.7);
            WinterBossSaveData.writeFrost(tag,s,o,pos);
            check(tag.hasUUID("FrostSession")== (s!=null)&&tag.hasUUID("FrostOwner")== (o!=null));
            check(java.util.Objects.equals(WinterBossSaveData.frostSession(tag,owner),s==null?owner:s));
            check(java.util.Objects.equals(WinterBossSaveData.frostOwner(tag,session),o==null?session:o));
            check(tag.getLong("FrostAnchor")==BlockPos.containing(pos).asLong()&&WinterBossSaveData.frostAnchor(tag).equals(Vec3.atBottomCenterOf(BlockPos.containing(pos))));
        }
        for(float maximum:new float[]{Float.NaN,Float.NEGATIVE_INFINITY,-1,0,100,1200,1600,2000,Float.POSITIVE_INFINITY}){
            for(int version:new int[]{0,1,2})for(boolean hasHealth:new boolean[]{false,true}){
                CompoundTag tag=new CompoundTag();tag.putInt(CreatureHealthBalance.KEY,version);KarachunSaveData.write(tag,maximum,session);
                if(hasHealth)tag.putFloat("Health",400);
                int[] calls={0};var got=KarachunSaveData.prepare(tag,()->{calls[0]++;return 1337;});
                float old=Float.isFinite(maximum)&&maximum>0?maximum:1200;
                float expected=old==1600F?1200F:old;
                boolean migrate=version<1||old==1600F,configured=old==1200F&&version<1;
                if(configured)expected=1337;
                check(got.maximum()==expected);check(calls[0]==(configured?1:0));
                check((got.tag()!=tag)==migrate&&got.tag().getInt(CreatureHealthBalance.KEY)==(migrate?1:version));
                check(KarachunSaveData.hasSession(got.tag())&&session.equals(KarachunSaveData.session(got.tag())));
                check(got.tag().contains("Health")==hasHealth);
                if(hasHealth)check(got.tag().getFloat("Health")== (migrate?CreatureHealthBalance.proportional(400,old,expected):400));
                check(Float.floatToIntBits(tag.getFloat("NightMax"))==Float.floatToIntBits(maximum));
            }
        }
        CompoundTag empty=new CompoundTag();check(KarachunSaveData.prepare(empty,()->1200).maximum()==1200);
        check(!KarachunSaveData.hasSession(empty)&&WinterBossSaveData.owlCursor(empty)==0&&!WinterBossSaveData.owlPhase(empty)&&WinterBossSaveData.queenReadyAt(empty)==0&&!WinterBossSaveData.queenInterrupted(empty));
        System.out.println("PASS "+checks+" winter native NBT and migration assertions");
    }
}
