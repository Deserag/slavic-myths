package org.slavicmyths.navya.mixin;

import org.slavicmyths.world.biomes.NetherBiomeCatalog;
import java.util.ArrayList;
import com.mojang.datafixers.util.Pair;
import net.minecraft.core.*;
import net.minecraft.world.level.biome.*;
import org.spongepowered.asm.mixin.*;
import org.slavicmyths.navya.*;
@Mixin(MultiNoiseBiomeSourceParameterList.class)
public abstract class NetherParametersMixin implements NavyaPresetAccess {
 @Shadow @Final @Mutable private Climate.ParameterList<Holder<Biome>> parameters;
 @Override @Unique public void slavicmyths$append(Holder<Biome> holder){
  var key=holder.unwrapKey().orElseThrow();
  if(parameters.values().stream().anyMatch(pair->pair.getSecond().is(key)))return;
  var values=new ArrayList<>(parameters.values());
  values.add(Pair.of(NetherBiomeCatalog.climatePoint(key),holder));parameters=new Climate.ParameterList<>(values);
 }
}
