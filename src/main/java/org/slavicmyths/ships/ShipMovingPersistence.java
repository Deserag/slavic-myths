package org.slavicmyths.ships;

import java.util.Set;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;

/** Detached-body schema validation and open-door encoding; native constructors remain authoritative. */
final class ShipMovingPersistence {
    private ShipMovingPersistence() {}

    static boolean validHeader(CompoundTag tag) {
        if (tag == null || tag.getInt("Version") != 1
                || tag.contains("TravelMode", Tag.TAG_STRING)
                    && !ShipMovingContraption.TravelMode.WATER.name().equals(tag.getString("TravelMode"))
                    && !ShipMovingContraption.TravelMode.AIR.name().equals(tag.getString("TravelMode"))
                || !tag.contains("Cargo", Tag.TAG_LIST)
                || !tag.contains("X", Tag.TAG_DOUBLE)
                || !tag.contains("Z", Tag.TAG_DOUBLE)
                || !tag.contains("Yaw", Tag.TAG_DOUBLE)) return false;
        return true;
    }

    static int[] encodeDoors(Set<BlockPos> openDoors) {
        int[] doors = new int[openDoors.size() * 3];
        int index = 0;
        for (BlockPos door : openDoors) {
            doors[index++] = door.getX();
            doors[index++] = door.getY();
            doors[index++] = door.getZ();
        }
        return doors;
    }

    static boolean restoreDoors(CompoundTag tag, Predicate<BlockPos> toggle) {
        int[] doors = tag.getIntArray("OpenDoors");
        if (doors.length % 3 != 0 || doors.length > 192) return false;
        for (int i = 0; i < doors.length; i += 3)
            if (!toggle.test(new BlockPos(doors[i], doors[i + 1], doors[i + 2])))
                return false;
        return true;
    }
}
