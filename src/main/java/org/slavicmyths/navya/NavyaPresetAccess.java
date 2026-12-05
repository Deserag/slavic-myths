package org.slavicmyths.navya;
import net.minecraft.core.Holder;
import net.minecraft.world.level.biome.Biome;
/** Append to an already loaded preset; never create bootstrap registry references. */
public interface NavyaPresetAccess extends org.slavicmyths.world.biomes.NetherPresetAccess {
    @Override void slavicmyths$append(Holder<Biome> biome);
}
