package org.slavicmyths.depths;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

/** Only compact instance/phase metadata is persistent; block blueprints are rebuilt deterministically. */
public final class DepthsSavedData extends SavedData {
    public static final class Entry {
        public DepthsPlan plan;
        public UUID player;
        public String status = "PENDING", phase = "BLOCKS", source = "COMMAND";
        public int cursor, mobs, chests, mapId = -1;
        public boolean rewardDelivered;

        public Entry(DepthsPlan plan, UUID player, String source) {
            this.plan = plan;
            this.player = player;
            this.source = source;
        }

        public CompoundTag save() {
            return DepthsPersistence.writeEntry(this);
        }

        public static Entry load(CompoundTag tag) {
            return DepthsPersistence.readEntry(tag);
        }
    }

    public final Map<UUID, Entry> entries = new LinkedHashMap<>();

    public static DepthsSavedData get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(
                new SavedData.Factory<>(DepthsSavedData::new, DepthsSavedData::load),
                DepthsPersistence.DATA_ID);
    }

    private static DepthsSavedData load(CompoundTag tag, HolderLookup.Provider registries) {
        DepthsSavedData data = new DepthsSavedData();
        DepthsPersistence.readInstances(tag, data);
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        return DepthsPersistence.writeInstances(tag, this);
    }

    public boolean overlaps(DepthsPlan.Box box) {
        return entries.values().stream().anyMatch(entry -> entry.plan.bounds().intersects(box, 16));
    }
}
