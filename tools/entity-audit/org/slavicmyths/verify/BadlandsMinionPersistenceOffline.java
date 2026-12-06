package org.slavicmyths.verify;

import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import org.slavicmyths.entity.boss.badlands.persistence.BadlandsMinionPersistence;

/** Actual CompoundTag round-trip and missing-field semantics; no world or entity startup. */
public final class BadlandsMinionPersistenceOffline {
    private static int assertions;
    private static void check(boolean value) {
        if (!value) throw new AssertionError("Badlands minion NBT assertion " + assertions);
        assertions++;
    }
    public static void main(String[] args) {
        UUID owner=new UUID(1,2), fallback=new UUID(3,4), flock=new UUID(5,6), enemy=new UUID(7,8);
        BlockPos home=new BlockPos(-29,72,48);
        CompoundTag tag=new CompoundTag();
        tag.putString("Other","keep");
        BadlandsMinionPersistence.saveBasiliskGuard(tag,owner,900,-8);
        var guard=BadlandsMinionPersistence.readBasiliskGuard(tag,fallback);
        check(guard.owner().equals(owner)&&guard.life()==600&&guard.attack()==0);
        check(tag.getString("Other").equals("keep"));
        guard=BadlandsMinionPersistence.readBasiliskGuard(new CompoundTag(),fallback);
        check(guard.owner().equals(fallback)&&guard.life()==1&&guard.attack()==0);
        tag=new CompoundTag();
        BadlandsMinionPersistence.saveClayGolemMinion(tag,owner,-2);
        var clay=BadlandsMinionPersistence.readClayGolemMinion(tag,fallback);
        check(clay.owner().equals(owner)&&clay.life()==1);
        check(BadlandsMinionPersistence.readClayGolemMinion(new CompoundTag(),fallback).owner().equals(fallback));
        tag=new CompoundTag();
        BadlandsMinionPersistence.saveCopperTrialGolem(tag,owner,Long.MAX_VALUE);
        var copper=BadlandsMinionPersistence.readCopperTrialGolem(tag);
        check(copper.owner().equals(owner)&&copper.expires()==Long.MAX_VALUE);
        check(BadlandsMinionPersistence.readCopperTrialGolem(new CompoundTag()).owner()==null);
        tag=new CompoundTag();
        BadlandsMinionPersistence.saveGriffonVulture(tag,owner,flock,enemy,1000,home,12,true);
        var bird=BadlandsMinionPersistence.readGriffonVulture(tag,null,null,null,null);
        check(bird.bossOwner().equals(owner)&&bird.flock().equals(flock)&&bird.aggressor().equals(enemy));
        check(bird.angerUntil()==1000&&bird.home().equals(home)&&bird.pendingFlock()==6&&bird.dungeonFlock());
        bird=BadlandsMinionPersistence.readGriffonVulture(new CompoundTag(),owner,flock,enemy,home);
        check(bird.bossOwner().equals(owner)&&bird.flock().equals(flock)&&bird.aggressor().equals(enemy)&&bird.home().equals(home));
        check(bird.angerUntil()==0&&bird.pendingFlock()==0&&!bird.dungeonFlock());
        System.out.println("PASS Badlands minion NBT: "+assertions+" assertions");
    }
}
