package org.slavicmyths.buyan;

import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import org.slavicmyths.buyan.BuyanState.Site;

/** Existing construction progress and completed-island schema. Resume policy stays in BuyanState. */
final class BuyanStatePersistence {
    private BuyanStatePersistence() {}

    static CompoundTag save(CompoundTag tag, BuyanState data, List<Site> completed) {
        tag.putInt("Schema", 4);
        tag.putBoolean("Active", data.active);
        tag.putBoolean("Paused", data.paused);
        tag.putInt("CenterX", data.centerX);
        tag.putInt("CenterZ", data.centerZ);
        tag.putInt("Radius", data.radius);
        tag.putInt("WaterLevel", data.waterLevel);
        tag.putInt("Chunk", data.chunkIndex);
        tag.putInt("Column", data.columnIndex);
        tag.putInt("Traversal", data.traversalVersion);
        tag.putInt("SkippedChunks", data.skippedChunks);
        tag.putInt("SkippedColumns", data.skippedColumns);
        tag.putString("Error", data.lastError);
        ListTag sites = new ListTag();
        for (Site site : completed) {
            CompoundTag entry = new CompoundTag();
            entry.putInt("X", site.x());
            entry.putInt("Z", site.z());
            entry.putInt("Radius", site.radius());
            entry.putInt("WaterLevel", site.waterLevel());
            sites.add(entry);
        }
        tag.put("Completed", sites);
        return tag;
    }

    static void load(CompoundTag tag, BuyanState data, List<Site> completed) {
        data.active = tag.getBoolean("Active");
        data.paused = tag.getBoolean("Paused");
        data.centerX = tag.getInt("CenterX");
        data.centerZ = tag.getInt("CenterZ");
        data.radius = tag.getInt("Radius");
        data.waterLevel = tag.contains("WaterLevel") ? tag.getInt("WaterLevel") : 63;
        data.chunkIndex = Math.max(0, tag.getInt("Chunk"));
        data.columnIndex = Math.clamp(tag.getInt("Column"), 0, 255);
        data.traversalVersion = tag.contains("Traversal") ? tag.getInt("Traversal") : 1;
        data.skippedChunks = Math.max(0, tag.getInt("SkippedChunks"));
        data.skippedColumns = Math.max(0, tag.getInt("SkippedColumns"));
        data.lastError = tag.getString("Error");
        for (Tag value : tag.getList("Completed", 10)) {
            CompoundTag site = (CompoundTag) value;
            int radius = site.getInt("Radius");
            // Keep records for previously generated large islands (500–1200),
            // even though NEW builds are limited to 300–400 blocks.
            if (radius >= BuyanTerrain.MIN_RADIUS && radius <= 1200) {
                completed.add(new Site(site.getInt("X"), site.getInt("Z"), radius,
                    site.contains("WaterLevel") ? site.getInt("WaterLevel") : 63));
            }
        }
    }
}
