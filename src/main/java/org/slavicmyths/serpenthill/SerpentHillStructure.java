package org.slavicmyths.serpenthill;

import org.slavicmyths.world.structures.StructureTerrain;
import java.util.*;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.*;
import org.slavicmyths.worldgen.*;
public final class SerpentHillStructure extends Structure {
 public static final MapCodec<SerpentHillStructure> CODEC=simpleCodec(SerpentHillStructure::new);
 private static final long MIN_ORIGIN_DISTANCE_SQUARED=2500L*2500L;
 public SerpentHillStructure(StructureSettings s){super(s);}
 @Override public StructureType<?> type(){return HillContent.STRUCTURE.get();}
 @Override public Optional<GenerationStub> findGenerationPoint(GenerationContext c){
  if(c.heightAccessor() instanceof net.minecraft.world.level.WorldGenLevel w&&w.getLevel().dimension()!=net.minecraft.world.level.Level.OVERWORLD)return Optional.empty();
  var center=c.chunkPos().getMiddleBlockPosition(0);
  long x=center.getX(),z=center.getZ();
  if(x*x+z*z<MIN_ORIGIN_DISTANCE_SQUARED)return Optional.empty();
  int minY=c.heightAccessor().getMinBuildHeight(),maxY=c.heightAccessor().getMaxBuildHeight();
  if(maxY-minY<144)return Optional.empty();
  int surface=StructureTerrain.rawHeight(c,center.getX(),center.getZ(),Heightmap.Types.OCEAN_FLOOR_WG);
  int y=Math.max(minY,Math.min(surface-12,maxY-144));
  var rotation=Rotation.getRandom(c.random());
  var origin=HillGeometry.origin(new BlockPos(center.getX()-64,y,center.getZ()-64),rotation);
  var piece=new SerpentHillPiece(origin,rotation,c.random().nextLong(),new UUID(c.random().nextLong(),c.random().nextLong()));
  var parts=List.<StructurePiece>of(piece);
  if(!StructureCoverageService.referencesFit(c.chunkPos(),parts)||!StructureCandidates.clearAccepted(c,c.chunkPos(),other->other==null||other.equals(HillContent.id("serpent_hill"))?0:other.getNamespace().equals("minecraft")&&StructureCandidates.vanilla(other,"village","woodland_mansion","pillager_outpost","ruined_portal")?12:other.getNamespace().equals("slavicmyths")?8:0,parts))return Optional.empty();
  return Optional.of(new GenerationStub(origin.offset(new BlockPos(97,81,82).rotate(rotation)),b->b.addPiece(piece)));
 }
}
