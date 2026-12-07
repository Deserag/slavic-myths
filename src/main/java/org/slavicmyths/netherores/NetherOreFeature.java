package org.slavicmyths.netherores;

import org.slavicmyths.world.structures.WorldgenStructureGuard;

import org.slavicmyths.world.biomes.NetherBiomeCatalog;

import net.minecraft.core.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.levelgen.feature.*;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import org.slavicmyths.registry.ModFeatures;

/** Chunk-clipped new-chunk mineral pass, after geology and decoration; no retro-gen/ticks. */
public final class NetherOreFeature extends Feature<NoneFeatureConfiguration> {
 public static final TagKey<Block> HOST=TagKey.create(Registries.BLOCK,ResourceLocation.fromNamespaceAndPath("slavicmyths","nether_ore_hosts"));
 static {ModFeatures.FEATURES.register("nether_minerals",NetherOreFeature::new);}
 public static void init(){}
 public NetherOreFeature(){super(NoneFeatureConfiguration.CODEC);}
 static int extra(net.minecraft.util.RandomSource r,float count){int whole=(int)count;return whole+(r.nextFloat()<count-whole?1:0);}
 public static boolean sulfurHeatAccepted(net.minecraft.util.RandomSource r,boolean hot){return hot||r.nextFloat()<2F/3;}
 public static int surfaceAttempts(net.minecraft.util.RandomSource r,int ore){return NetherMineral.ORDER.get(ore).surfaceAttempts(r);}
 public static int low(int minY,int suggested){return Math.max(minY+5,suggested);}
 public static int high(int maxY,int suggested){return Math.min(maxY-6,suggested);}
 @Override public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> c){
  var w=c.level();if(!(w instanceof net.minecraft.server.level.WorldGenRegion)||!w.getLevel().dimension().equals(Level.NETHER))return false;
  int bx=c.origin().getX()&~15,bz=c.origin().getZ()&~15;var chunk=w.getChunk(new BlockPos(bx,w.getMinBuildHeight()+10,bz));
  if(WorldgenStructureGuard.hasReferences(chunk))return false;
  // Keep the crater, dry arena and both access bridges free from the mineral pass.
  var ocean=org.slavicmyths.burningislands.IslandsWorldgen.context(w.getLevel());
  if(ocean!=null){var plan=ocean.plan(bx+8,bz+8);if(Math.hypot(bx+8-plan.x(),bz+8-plan.z())<54&&w.getBiome(new BlockPos(bx+8,plan.sea()+26,bz+8)).is(NetherBiomeCatalog.BURNING_ISLANDS))return false;}
  var r=c.random();boolean changed=false;
  for(NetherMineral ore:NetherMineral.ORDER){
   int low=low(w.getMinBuildHeight(),ore.minY),high=high(w.getMaxBuildHeight(),ore.maxY);if(high<low)continue;
   var biome=w.getBiome(new BlockPos(bx+8,(low+high)/2,bz+8)).unwrapKey().orElseThrow().location().getPath();
   float multiplier=ore.multiplier(biome);
   int tries=extra(r,ore.undergroundAttempts(multiplier));
   for(int i=0;i<tries;i++){
    int x=bx+1+r.nextInt(14),z=bz+1+r.nextInt(14),y=low+r.nextInt(high-low+1);BlockPos at=new BlockPos(x,y,z);
    if(ore==NetherMineral.SULFUR&&!sulfurHeatAccepted(r,nearHeat(w,at)))continue;
    int count=ore.veinCount(r);
    for(int j=0;j<count;j++){
     if(inside(at,bx,bz)&&host(w,at)&&enclosed(w,at)){w.setBlock(at,NetherOres.BLOCKS.get(ore.id).get().defaultBlockState(),2);changed=true;}
     at=at.relative(Direction.getRandom(r));if(at.getY()<low||at.getY()>high)break;
    }
   }
   float chance=ore.surfaceChance;
   for(int i=0,n=ore.surfaceAttempts(r);i<n;i++){if(r.nextFloat()>=chance*multiplier)continue;int x=bx+1+r.nextInt(14),z=bz+1+r.nextInt(14);
    // An exposed embedded mineral replaces existing rock, never fills lava/air.
    for(int y=high(w.getMaxBuildHeight(),Integer.MAX_VALUE);y>=low(w.getMinBuildHeight(),Integer.MIN_VALUE);y--){var at=new BlockPos(x,y,z);if(!host(w,at)||!exposed(w,at))continue;
     if(ore==NetherMineral.SULFUR&&!sulfurHeatAccepted(r,nearHeat(w,at)))break;
     int count=ore.surfaceCount(r);
     for(int j=0;j<count;j++){var q=at.offset(j%2,0,j/2);if(inside(q,bx,bz)&&host(w,q)&&exposed(w,q)){w.setBlock(q,NetherOres.BLOCKS.get(ore.id).get().defaultBlockState(),2);changed=true;}}
     break;
    }
   }
  }return changed;
 }
 /** Only this new chunk's natural magma/lava, bounded343 probes, no neighboring chunk loads. */
 private static boolean nearHeat(WorldGenLevel w,BlockPos p){int bx=p.getX()&~15,bz=p.getZ()&~15;for(int dx=-3;dx<=3;dx++)for(int dz=-3;dz<=3;dz++)for(int dy=-3;dy<=3;dy++){BlockPos q=p.offset(dx,dy,dz);if(q.getX()<bx||q.getX()>bx+15||q.getZ()<bz||q.getZ()>bz+15||q.getY()<w.getMinBuildHeight()||q.getY()>=w.getMaxBuildHeight())continue;var state=w.getBlockState(q);if(state.is(Blocks.MAGMA_BLOCK)||state.getFluidState().is(net.minecraft.tags.FluidTags.LAVA))return true;}return false;}
 private static boolean inside(BlockPos p,int x,int z){return p.getX()>x&&p.getX()<x+15&&p.getZ()>z&&p.getZ()<z+15;}
 private static boolean host(WorldGenLevel w,BlockPos p){return w.ensureCanWrite(p)&&w.getBlockState(p).is(HOST)&&w.getBlockEntity(p)==null;}
 private static boolean enclosed(WorldGenLevel w,BlockPos p){for(Direction d:Direction.values()){var s=w.getBlockState(p.relative(d));if(s.isAir()||!s.getFluidState().isEmpty())return false;}return true;}
 private static boolean exposed(WorldGenLevel w,BlockPos p){int rock=0;boolean open=false;for(Direction d:Direction.values()){var s=w.getBlockState(p.relative(d));if(!s.getFluidState().isEmpty())return false;open|=s.isAir();if(s.is(HOST))rock++;}return open&&rock>=2;}
}
