package org.slavicmyths.buyan;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

/** Persistent, resumable progress for explicit large-island construction. */
public final class BuyanState extends SavedData {
    /** The water level is measured at construction time, not assumed from the generator. */
    public record Site(int x, int z, int radius, int waterLevel) {}

    private static final String ID = "slavicmyths_buyan_2621";
    private final List<Site> completed = new ArrayList<>();
    public boolean active;
    public boolean paused;
    public int centerX;
    public int centerZ;
    public int radius;
    public int waterLevel = 63;
    public int chunkIndex;
    public int columnIndex;
    public int traversalVersion = 4;
    public int skippedChunks;
    public int skippedColumns;
    public String lastError = "";

    public static BuyanState get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(
            new SavedData.Factory<>(BuyanState::new, BuyanState::load), ID);
    }

    public List<Site> completedSites() {
        return List.copyOf(completed);
    }

    public boolean overlaps(int x, int z, int newRadius) {
        for (Site site : completed) {
            long dx = (long) x - site.x();
            long dz = (long) z - site.z();
            long exclusion = (long) newRadius + site.radius()
                + BuyanTerrain.margin(newRadius) + BuyanTerrain.margin(site.radius()) + 128;
            if (dx * dx + dz * dz < exclusion * exclusion) return true;
        }
        return false;
    }

    public void begin(int x, int z, int r, int measuredWaterLevel) {
        if (active) throw new IllegalStateException("Buyan construction is already reserved");
        active = true;
        paused = false;
        centerX = x;
        centerZ = z;
        radius = r;
        waterLevel = measuredWaterLevel;
        chunkIndex = 0;
        columnIndex = 0;
        traversalVersion = 4;
        skippedChunks = 0;
        skippedColumns = 0;
        lastError = "";
        setDirty();
    }

    public void progress(int chunk, int column) {
        chunkIndex = chunk;
        columnIndex = column;
        setDirty();
    }

    public void skipChunk() {
        skippedChunks++;
        setDirty();
    }

    public void skipColumn() {
        skippedColumns++;
        setDirty();
    }

    public void pause(String reason) {
        paused = true;
        lastError = reason;
        setDirty();
    }

    public void resume() {
        paused = false;
        lastError = "";
        setDirty();
    }

    public void finish() {
        completed.add(new Site(centerX, centerZ, radius, waterLevel));
        active = false;
        paused = false;
        lastError = "";
        setDirty();
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        return BuyanStatePersistence.save(tag, this, completed);
    }

    public static BuyanState load(CompoundTag tag, HolderLookup.Provider registries) {
        BuyanState data = new BuyanState();
        BuyanStatePersistence.load(tag, data, data.completed);
        if (data.active && data.traversalVersion != 4) {
            // Terrain calculations have changed. Resuming an older partial
            // island would produce irreversible seams; never resume it.
            data.paused = true;
            data.lastError = "Старое задание нельзя продолжить: изменился расчёт уровня воды. "
                + "Сделайте копию сохранения и создайте новый тестовый мир.";
            data.setDirty();
        }
        if (data.active && data.radius != BuyanTerrain.MAX_RADIUS) {
            data.paused = true;
            data.lastError = "Старое задание с другим радиусом несовместимо. "
                + "Для нового основания создайте тестовый мир.";
            data.setDirty();
        }
        return data;
    }
}
