package org.slavicmyths.military;

import java.util.Map;
import java.util.Set;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;

/** Persisted settlement raid records and their active-anchor index. */
final class BanditRaidPersistence {
    private BanditRaidPersistence() {}

    static void load(CompoundTag n, Map<Long, CompoundTag> settlements, Set<Long> activeKeys) {
        for (Tag t : n.getList("Settlements", 10)) {
            var q = (CompoundTag)t;
            settlements.put(q.getLong("Anchor"), q);
            if (q.getBoolean("Active")) activeKeys.add(q.getLong("Anchor"));
        }
    }

    static CompoundTag save(CompoundTag n, Map<Long, CompoundTag> settlements) {
        ListTag a = new ListTag();
        settlements.values().forEach(q -> a.add(q.copy()));
        n.put("Settlements", a);
        return n;
    }
}
