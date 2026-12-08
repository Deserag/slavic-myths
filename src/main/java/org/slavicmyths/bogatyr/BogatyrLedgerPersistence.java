package org.slavicmyths.bogatyr;

import java.util.Map;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;

/** Existing overworld hero UUID and victory history schema. */
final class BogatyrLedgerPersistence {
    private BogatyrLedgerPersistence() {}

    static void load(CompoundTag n, Map<UUID, UUID> heroes, Map<UUID, CompoundTag> victories) {
        for(var t:n.getList("Heroes",Tag.TAG_COMPOUND)){var a=(CompoundTag)t;if(a.hasUUID("Owner")&&a.hasUUID("Entity"))heroes.put(a.getUUID("Owner"),a.getUUID("Entity"));}for(var t:n.getList("Victories",Tag.TAG_COMPOUND)){var a=(CompoundTag)t;if(a.hasUUID("playerId"))victories.put(a.getUUID("playerId"),a.copy());}
    }

    static CompoundTag save(CompoundTag n, Map<UUID, UUID> heroes, Map<UUID, CompoundTag> victories) {n.putInt("schemaVersion",1);var h=new ListTag();heroes.forEach((owner,entity)->{var a=new CompoundTag();a.putUUID("Owner",owner);a.putUUID("Entity",entity);h.add(a);});n.put("Heroes",h);var v=new ListTag();victories.values().forEach(a->v.add(a.copy()));n.put("Victories",v);return n;}
}
