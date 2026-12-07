package org.slavicmyths.verify;

import java.util.Arrays;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.phys.Vec3;
import org.slavicmyths.entity.boss.desert.persistence.DesertPersistence;

/** Real NBT data only; no entity initialization, registry bootstrap or server. */
public final class DesertPersistenceOffline {
    private static int assertions;
    private static void check(boolean ok) {
        if (!ok) throw new AssertionError("Desert persistence assertion " + assertions);
        assertions++;
    }
    private static void home(Vec3 expected, Vec3 actual) {
        check(expected.equals(actual));
    }
    private static void array(int[] expected, int[] actual) {
        check(Arrays.equals(expected, actual));
    }
    public static void main(String[] args) {
        Vec3 origin = new Vec3(-32.25, 70.5, 15.125);
        Vec3 fallback = new Vec3(1, 2, 3);
        int[] source = {-4, 17, 200};
        int[] target = {99, 99, 99, 31};
        CompoundTag tag = new CompoundTag();
        tag.putString("Unrelated", "keep");
        DesertPersistence.saveAntQueen(tag, source, origin);
        home(origin, DesertPersistence.readAntQueen(tag, target, fallback));
        array(new int[]{0, 17, 200, 31}, target);
        check(tag.getString("Unrelated").equals("keep"));
        home(fallback, DesertPersistence.readAntQueen(new CompoundTag(), target, fallback));
        tag = new CompoundTag();
        UUID owner = new UUID(42, 99);
        DesertPersistence.saveAntMinion(tag, owner, -3, true, 12, true, false, 999L);
        var ant = DesertPersistence.readAntMinion(tag);
        check(ant.owner().equals(owner) && ant.slot() == 0 && ant.dispersing() && ant.flee() == 12);
        check(ant.playerBound() && !ant.accessoryBound() && ant.playerUntil() == 999L);
        check(DesertPersistence.readAntMinion(new CompoundTag()).owner() == null);
        tag = new CompoundTag();
        DesertPersistence.saveHala(tag, source, -7, origin);
        var hala = DesertPersistence.readHala(tag, null, target, fallback);
        home(origin, hala.home());check(hala.sequence() == -7);
        array(new int[]{0, 17, 200, 31}, target);
        tag = new CompoundTag();
        DesertPersistence.saveIndrik(tag, source, 12, origin);
        var indrik = DesertPersistence.readIndrik(tag, null, target, fallback);
        home(origin, indrik.home());check(indrik.sequence() == 12);
        array(new int[]{0, 17, 200, 31}, target);
        tag = new CompoundTag();
        int[] stun = {-4, 57, 110};
        DesertPersistence.saveLamya(tag, source, stun, -5, 8, origin);
        int[] readStun = {1, 2, 3};
        var lamya = DesertPersistence.readLamya(tag, null, target, readStun, fallback);
        home(origin, lamya.home());check(lamya.sequence() == 0 && lamya.seenPhase() == 3);
        array(new int[]{0, 57, 100}, readStun);
        array(new int[]{0, 17, 200, 31}, target);
        tag = new CompoundTag();
        DesertPersistence.saveSandKing(tag, source, origin);
        home(origin, DesertPersistence.readSandKing(tag, null, target, fallback));
        array(new int[]{0, 17, 200, 31}, target);
        tag = new CompoundTag();
        DesertPersistence.saveStormIdol(tag, source, 23, origin);
        var storm = DesertPersistence.readStormIdol(tag, null, target, fallback);
        home(origin, storm.home());check(storm.sequence() == 23);
        array(new int[]{0, 17, 200, 31}, target);
        // Missing optional home retains the previously assigned value.
        home(fallback, DesertPersistence.readStormIdol(new CompoundTag(), null, target, fallback).home());
        check(DesertPersistence.readLamya(new CompoundTag(), null, target, readStun, fallback).seenPhase() == 1);
        System.out.println("PASS desert persistence NBT: " + assertions + " assertions");
    }
}
