package org.slavicmyths.verify;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.world.phys.Vec3;
import org.slavicmyths.badlands.ClayGolemBurialPlan;
import org.slavicmyths.entity.boss.badlands.persistence.BadlandsBossPersistence;

/** Actual NBT schemas, with no native entity or game initialization. */
public final class BadlandsBossPersistenceOffline {
    private static int assertions;
    private static void check(boolean value) {
        if(!value)throw new AssertionError("Badlands boss persistence "+assertions);
        assertions++;
    }
    private record Puddle(Vec3 position,long until) {}
    private record Temporary(BlockPos pos,long expires) {}
    private record Trap(ClayGolemBurialPlan plan,long expires,int phase) {}
    private static void ready(long[] data){check(Arrays.equals(data,new long[]{-3,17,99}));}
    public static void main(String[] args) {
        Vec3 home=new Vec3(-32.25,71.5,15.125),fallback=new Vec3(4,5,6);
        long[] source={-3,17},target={0,0,99};
        UUID first=new UUID(0,1),second=new UUID(0,2);
        CompoundTag tag=new CompoundTag();tag.putString("Other","keep");
        Set<UUID> members=new LinkedHashSet<>();
        for(int i=1;i<=8;i++)members.add(new UUID(0,i));
        BadlandsBossPersistence.saveAspid(tag,3,44,8,true,true,900,-20,source,members,home);
        check(tag.getInt("AspidPhase")==3&&tag.getFloat("AspidHeat")==44&&tag.getInt("AspidCooling")==8&&tag.getBoolean("AspidAir"));
        Set<UUID> loaded=new LinkedHashSet<>();loaded.add(new UUID(9,9));
        BadlandsBossPersistence.readAspidParticipants(tag,loaded);
        check(loaded.size()==6&&new ArrayList<>(loaded).equals(new ArrayList<>(members).subList(0,6)));
        var aspid=BadlandsBossPersistence.readAspidState(tag,target,fallback);
        check(aspid.overheatPending()&&aspid.airTicks()==600&&aspid.groundTicks()==0&&aspid.home().equals(home));ready(target);
        check(tag.getString("Other").equals("keep"));
        check(BadlandsBossPersistence.readAspidState(new CompoundTag(),target,fallback).home().equals(fallback));

        tag=new CompoundTag();
        BadlandsBossPersistence.saveGoldLizard(tag,3,source,home);
        check(tag.getInt("GoldLizardPhase")==3);
        check(BadlandsBossPersistence.readGoldLizard(tag,target,fallback).equals(home));ready(target);
        check(BadlandsBossPersistence.readGoldLizard(new CompoundTag(),target,fallback).equals(fallback));

        tag=new CompoundTag();Map<UUID,Long> threats=new HashMap<>();threats.put(first,220L);threats.put(second,-1L);
        BadlandsBossPersistence.saveGriffonBoss(tag,2,6,true,true,20,source,11.5F,7.25F,-3,home,threats);
        check(tag.getInt("GriffonPhase")==2);
        Map<UUID,Long> readThreats=new HashMap<>();readThreats.put(new UUID(9,9),1L);
        var griffon=BadlandsBossPersistence.readGriffon(tag,target,fallback,readThreats);
        check(griffon.flockSize()==6&&griffon.flockCreated()&&griffon.callUsed()&&griffon.reinforcements()==3);
        check(griffon.leftDamage()==11.5F&&griffon.rightDamage()==7.25F&&griffon.groundWindow()==-3&&griffon.home().equals(home));
        check(readThreats.equals(threats));ready(target);
        check(BadlandsBossPersistence.readGriffon(new CompoundTag(),target,fallback,readThreats).reinforcements()==3);
        check(readThreats.isEmpty());

        tag=new CompoundTag();List<Puddle> puddles=new ArrayList<>();
        for(int i=0;i<10;i++)puddles.add(new Puddle(new Vec3(i,3,4),100+i));
        BadlandsBossPersistence.saveBasilisk(tag,true,2,source,home,puddles,Puddle::position,Puddle::until,-7);
        check(tag.getBoolean("BasiliskScaled")&&tag.getInt("BasiliskPhase")==2);
        List<Puddle> readPuddles=new ArrayList<>();readPuddles.add(new Puddle(fallback,0));
        var basilisk=BadlandsBossPersistence.readBasilisk(tag,target,fallback,readPuddles,Puddle::new);
        check(basilisk.home().equals(home)&&basilisk.sequence()==-7);
        check(readPuddles.equals(puddles.subList(0,8)));ready(target);
        check(BadlandsBossPersistence.readBasilisk(new CompoundTag(),target,fallback,readPuddles,Puddle::new).home().equals(fallback));
        check(readPuddles.isEmpty());

        tag=new CompoundTag();
        List<Temporary> blocks=List.of(new Temporary(new BlockPos(-1,4,8),50),new Temporary(new BlockPos(2,5,-3),151));
        ClayGolemBurialPlan plan=ClayGolemBurialPlan.at(.5,64,.5);
        List<Trap> traps=List.of(new Trap(plan,100,1),new Trap(plan,200,9));
        BadlandsBossPersistence.saveClayGolem(tag,123,2,9,source,new float[]{-2,Float.NaN,22},home,
                blocks,Temporary::pos,Temporary::expires,traps,Trap::plan,Trap::expires,Trap::phase);
        check(tag.getInt("ClayMask")==123&&tag.getInt("ClayPhase")==2);
        List<Temporary> readBlocks=new ArrayList<>();List<Trap> readTraps=new ArrayList<>();
        float[] damage={0,0,0,77,88,99,111};
        var clay=BadlandsBossPersistence.readClay(tag,target,damage,fallback,readBlocks,readTraps,()->100L,Temporary::new,Trap::new);
        check(clay.home().equals(home)&&clay.rebuilds()==3);
        check(damage[0]==-2&&Float.isNaN(damage[1])&&damage[2]==22&&damage[3]==77);
        check(readBlocks.equals(List.of(blocks.get(1))));
        check(readTraps.equals(List.of(new Trap(plan,200,2))));ready(target);
        check(BadlandsBossPersistence.readClay(new CompoundTag(),target,damage,fallback,readBlocks,readTraps,()->100L,Temporary::new,Trap::new).home().equals(fallback));
        check(readBlocks.isEmpty()&&readTraps.isEmpty());

        tag=new CompoundTag();Set<UUID> participants=new LinkedHashSet<>(List.of(first,second)),claims=new HashSet<>(List.of(second));
        BadlandsBossPersistence.saveCopperMistress(tag,true,false,home,source,participants,claims);
        check(tag.getBoolean("CopperPassed")&&!tag.getBoolean("CopperActive"));
        check(BadlandsBossPersistence.readCopperHome(tag,fallback).equals(Vec3.atBottomCenterOf(BlockPos.containing(home))));
        check(BadlandsBossPersistence.readCopperHome(new CompoundTag(),fallback).equals(fallback));
        ListTag ids=tag.getList("CopperParticipants",8);ids.add(StringTag.valueOf("invalid"));tag.put("CopperParticipants",ids);
        Set<UUID> readMembers=new LinkedHashSet<>(),readClaims=new HashSet<>();UUID prior=new UUID(9,9);readMembers.add(prior);readClaims.add(prior);
        BadlandsBossPersistence.readCopperClaims(tag,target,readMembers,readClaims);
        check(new ArrayList<>(readMembers).equals(List.of(prior,first,second))&&readClaims.equals(claims));ready(target);
        BadlandsBossPersistence.readCopperClaims(new CompoundTag(),target,readMembers,readClaims);
        check(readMembers.size()==3&&readClaims.isEmpty());
        System.out.println("PASS Badlands boss NBT: "+assertions+" assertions");
    }
}
