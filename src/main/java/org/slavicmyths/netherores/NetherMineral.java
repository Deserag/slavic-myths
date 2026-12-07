package org.slavicmyths.netherores;

import java.util.List;
import net.minecraft.util.RandomSource;
import org.slavicmyths.world.biomes.NetherBiomeCatalog;

/** Ordered mineral generation parameters. Order and random calls are worldgen compatibility contracts. */
enum NetherMineral {
 LIVINGSTONE("livingstone_ore",12,24,176,3,4,2,1F,1,3),
 ALATYRITE("alatyrite_ore",1,12,132,1,3,1,.25F,1,2),
 RUNNIK("runnik_ore",1,20,144,1,2,1,.25F,1,1),
 INFERNAL("infernal_ore",5,24,160,2,3,1,.8F,1,2),
 SULFUR("sulfur_deposit",2,24,148,1,4,0,1F,1,5);

 static final List<NetherMineral> ORDER = List.of(values());
 final String id;
 final int attempts,minY,maxY,veinBase,veinRange,surfaceTries,surfaceBase,surfaceRange;
 final float surfaceChance;
 NetherMineral(String id,int attempts,int minY,int maxY,int veinBase,int veinRange,
               int surfaceTries,float surfaceChance,int surfaceBase,int surfaceRange){
  this.id=id;this.attempts=attempts;this.minY=minY;this.maxY=maxY;
  this.veinBase=veinBase;this.veinRange=veinRange;this.surfaceTries=surfaceTries;
  this.surfaceChance=surfaceChance;this.surfaceBase=surfaceBase;this.surfaceRange=surfaceRange;
 }
 float multiplier(String biome){
  boolean boosted=switch(this){
   case ALATYRITE -> biome.equals("soul_sand_valley")||biome.equals(NetherBiomeCatalog.NAVYA_GROVE.location().getPath());
   case RUNNIK -> biome.equals("warped_forest")||biome.equals(NetherBiomeCatalog.LOST_HALLS.location().getPath());
   case INFERNAL -> biome.equals("basalt_deltas")||biome.equals(NetherBiomeCatalog.BLACK_CINDER.location().getPath())||biome.equals(NetherBiomeCatalog.BURNING_ISLANDS.location().getPath());
   default -> false;
  };
  return boosted?1.25F:1F;
 }
 float undergroundAttempts(float multiplier){return attempts*multiplier*(this==SULFUR?1.5F:1F);}
 int surfaceAttempts(RandomSource r){return this==SULFUR?NetherOreFeature.extra(r,(2+r.nextInt(3))*1.5F):surfaceTries;}
 int veinCount(RandomSource r){return veinBase+r.nextInt(veinRange);}
 int surfaceCount(RandomSource r){return surfaceRange==1?surfaceBase:surfaceBase+r.nextInt(surfaceRange);}
}
