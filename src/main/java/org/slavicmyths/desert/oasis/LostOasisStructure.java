package org.slavicmyths.desert.oasis;

import org.slavicmyths.world.structures.StructureTerrain;

import org.slavicmyths.world.structures.StructureRegistry;

import java.util.*;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import org.slavicmyths.world.biomes.BiomeTagCatalog;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.*;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import org.slavicmyths.worldgen.StructureCandidates;
import org.slavicmyths.worldgen.StructureCoverageService;

public final class LostOasisStructure extends Structure {
    public static final MapCodec<LostOasisStructure> CODEC=simpleCodec(LostOasisStructure::new);
    public static final net.neoforged.neoforge.registries.DeferredHolder<StructureType<?>,StructureType<LostOasisStructure>> TYPE=StructureRegistry.STRUCTURES.register("lost_oasis",()->()->CODEC);
    public static final net.neoforged.neoforge.registries.DeferredHolder<StructurePieceType,StructurePieceType> PIECE=StructureRegistry.PIECES.register("lost_oasis",()->(ctx,n)->new LostOasisPiece(n));
    public static void init(){}
    public LostOasisStructure(StructureSettings settings){super(settings);}
    @Override public StructureType<?> type(){return TYPE.get();}
    @Override public Optional<GenerationStub> findGenerationPoint(GenerationContext c){
        int x=c.chunkPos().getMiddleBlockX(),z=c.chunkPos().getMiddleBlockZ();
        int min=c.heightAccessor().getMinBuildHeight(),max=c.heightAccessor().getMaxBuildHeight();
        if(max-min<LostOasisPlan.H+5)return Optional.empty();
        int surface=StructureTerrain.rawHeight(c,x,z,Heightmap.Types.OCEAN_FLOOR_WG);
        if(!c.biomeSource().getNoiseBiome(x>>2,surface>>2,z>>2,c.randomState().sampler()).is(BiomeTagCatalog.DESERT_ENCOUNTERS))return Optional.empty();
        // No slope rejection: use the median terrain elevation and level the footprint.
        int median=StructureTerrain.rawFloorMedian5x5(c,x,z,24,26);
        BlockPos origin=new BlockPos(x-LostOasisPlan.CX,LostOasisBuild.anchor(median,min,max),z-LostOasisPlan.CZ);
        LostOasisPiece piece=new LostOasisPiece(origin,min+1,max-1);
        if(!StructureCoverageService.referencesFit(c.chunkPos(),List.of(piece)))return Optional.empty();
        if(!StructureCandidates.clearRegional(c,"lost_oasis",id->id==null?0:id.toString().equals("slavicmyths:desert_trial_dungeon")||id.toString().equals("slavicmyths:sun_temple")?10:(StructureCandidates.vanilla(id,"village","desert_pyramid","pillager_outpost")||id.getNamespace().equals("slavicmyths")&&!id.getPath().equals("lost_oasis"))?8:0))return Optional.empty();
        return Optional.of(new GenerationStub(new BlockPos(x,origin.getY(),z),b->b.addPiece(piece)));
    }
}
