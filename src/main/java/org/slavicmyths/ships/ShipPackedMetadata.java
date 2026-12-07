package org.slavicmyths.ships;

import java.util.function.Supplier;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;

/** FirstShip packed-item metadata validation; native cargo commit remains separate. */
record ShipPackedMetadata(int geometry, ShipBuildConfiguration modular, int rig, int fabric, ShipDesign design) {
    static ShipPackedMetadata decode(CompoundTag pack, Supplier<HolderLookup.Provider> registries) {
        int packVersion = pack.getInt("Version");
        if ((packVersion != 1 && packVersion != 2)
                || !pack.contains("Modules", Tag.TAG_LIST)) return null;
        int loadedGeometry = pack.contains("GeometryVersion", Tag.TAG_INT)
                ? pack.getInt("GeometryVersion") : 2;
        if (loadedGeometry < 2 || loadedGeometry > 10) return null;
        ShipBuildConfiguration loadedModular = null;
        if (pack.contains(ShipBuildConfiguration.NBT_KEY, Tag.TAG_COMPOUND)) {
            try { loadedModular = ShipBuildConfiguration.load(pack.getCompound(ShipBuildConfiguration.NBT_KEY)); }
            catch (RuntimeException invalid) { return null; }
        }
        if (loadedModular != null && (!ShipWoodTypes.supported(loadedModular.wood()) || !loadedModular.sails().valid(registries.get()))) return null;
        if ((loadedGeometry == 9) != (loadedModular != null)) return null;
        int loadedRig = packVersion == 1 ? 1 : pack.getInt("RigLevel");
        int loadedFabric = packVersion == 1 ? 1 : pack.getInt("FabricQuality");
        try { new ShipRigging(loadedRig, loadedFabric); }
        catch (IllegalArgumentException invalid) { return null; }
        ShipDesign loadedDesign;
        try {
            loadedDesign = pack.contains("Design", Tag.TAG_COMPOUND)
                    ? ShipDesign.load(pack.getCompound("Design")) : ShipDesign.defaults();
            // This entity implements a real small hull only. Never interpret a
            // saved future medium/large vessel as a small one.
            if (!loadedDesign.hullSize().equals("small")) return null;
        } catch (IllegalArgumentException invalid) { return null; }
        return new ShipPackedMetadata(loadedGeometry, loadedModular, loadedRig, loadedFabric, loadedDesign);
    }
}
