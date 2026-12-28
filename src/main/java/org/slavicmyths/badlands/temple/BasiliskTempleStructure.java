package org.slavicmyths.badlands.temple;

import org.slavicmyths.world.structures.StructureTerrain;

import org.slavicmyths.world.structures.StructureRegistry;
import java.util.*;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.*;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import org.slavicmyths.worldgen.*;
public final class BasiliskTempleStructure extends Structure {
    public static final MapCodec<BasiliskTempleStructure> CODEC=simpleCodec(BasiliskTempleStructure::new);
    public static final net.neoforged.neoforge.registries.DeferredHolder<StructureType<?>,StructureType<BasiliskTempleStructure>> TYPE=StructureRegistry.STRUCTURES.register("basilisk_temple",()->()->CODEC);
    public static final net.neoforged.neoforge.registries.DeferredHolder<StructurePieceType,StructurePieceType> PIECE=StructureRegistry.PIECES.register("basilisk_temple",()->(ctx,n)->new BasiliskTemplePiece(n));
    public static void init(){}
    public BasiliskTempleStructure(StructureSettings settings){super(settings);}
    @Override public StructureType<?> type(){return TYPE.get();}
    @Override public Optional<GenerationStub> findGenerationPoint(GenerationContext c){
        int x=c.chunkPos().getMiddleBlockX(),z=c.chunkPos().getMiddleBlockZ();
        try(var samples=StructureCoverageService.sampleTerrain(c)){
            for(int[] offset:new int[][]{{0,0},{8,0},{-8,0},{0,8},{0,-8},{16,0},{-16,0},{0,16},{0,-16},{8,8},{-8,8},{8,-8},{-8,-8}}){
                var candidate=candidate(c,x+offset[0],z+offset[1]);if(candidate.isPresent())return candidate;
            }
        }return Optional.empty();
    }
    private Optional<GenerationStub> candidate(GenerationContext c,int x,int z){
        try(var samples=StructureCoverageService.sampleTerrain(c)){
            int center=StructureTerrain.cachedHeight(c,x,z,Heightmap.Types.OCEAN_FLOOR_WG);
            if(!biomes().contains(c.biomeSource().getNoiseBiome(x>>2,center>>2,z>>2,c.randomState().sampler())))return Optional.empty();
            int[] heights=new int[25];int i=0;
            for(int dx=-28;dx<=28;dx+=14)for(int dz=-28;dz<=28;dz+=14){
                int h=StructureTerrain.cachedHeight(c,x+dx,z+dz,Heightmap.Types.OCEAN_FLOOR_WG);
                int water=StructureTerrain.cachedHeight(c,x+dx,z+dz,Heightmap.Types.WORLD_SURFACE_WG);
                var b=c.biomeSource().getNoiseBiome((x+dx)>>2,h>>2,(z+dz)>>2,c.randomState().sampler());
                if(h!=water)return Optional.empty();
                heights[i++]=h;
            }
            Arrays.sort(heights);int y=heights[12];
            if(y-heights[0]>12||heights[24]-y>12||y-12<c.heightAccessor().getMinBuildHeight()||y+BasiliskTemplePlan.H>=c.heightAccessor().getMaxBuildHeight())return Optional.empty();
            var origin=new BlockPos(x,y,z);
            var piece=new BasiliskTemplePiece(origin,c.random().nextLong());
            if(!StructureCoverageService.referencesFit(c.chunkPos(),List.of(piece)))return Optional.empty();
            if(!StructureCandidates.clearRegional(c,"basilisk_temple",id->id==null?0:id.getNamespace().equals("slavicmyths")&&!id.getPath().equals("basilisk_temple")?
                (id.getPath().contains("trial_dungeon")||id.getPath().equals("badlands_mountain_mine")?14:7):
                StructureCandidates.vanilla(id,"village","desert_pyramid","pillager_outpost")?6:0))return Optional.empty();
            return Optional.of(new GenerationStub(origin,b->b.addPiece(piece)));
        }
    }
}
