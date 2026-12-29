package org.slavicmyths.badlands.mine;

import org.slavicmyths.world.structures.StructureTerrain;

import org.slavicmyths.world.structures.StructureRegistry;

import org.slavicmyths.world.biomes.BiomePolicies;

import java.util.*;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.*;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import org.slavicmyths.worldgen.*;

public final class MountainMineStructure extends Structure {
    public static final MapCodec<MountainMineStructure> CODEC=simpleCodec(MountainMineStructure::new);
    public static final net.neoforged.neoforge.registries.DeferredHolder<StructureType<?>,StructureType<MountainMineStructure>> TYPE=
        StructureRegistry.STRUCTURES.register("badlands_mountain_mine",()->()->CODEC);
    public static final net.neoforged.neoforge.registries.DeferredHolder<StructurePieceType,StructurePieceType> PIECE=
        StructureRegistry.PIECES.register("badlands_mountain_mine",()->(ctx,tag)->new MountainMinePiece(tag));
    public MountainMineStructure(StructureSettings settings){super(settings);}
    public static void init(){}
    @Override public StructureType<?> type(){return TYPE.get();}
    @Override public Optional<GenerationStub> findGenerationPoint(GenerationContext c){
        int x=c.chunkPos().getMiddleBlockX(),z=c.chunkPos().getMiddleBlockZ();
        var plan=new MountainMinePlan(c.random().nextLong());
        try(var samples=StructureCoverageService.sampleTerrain(c)){
            // Keep the original site first. Shifts remain inside the owning chunk's
            // eight-chunk reference window even with the 94-block mine radius.
            for(int dz:new int[]{0,40,-40})for(int dx:new int[]{0,40,-40}){
                var site=candidate(c,plan,x+dx,z+dz);
                if(site.isPresent())return site;
            }
            return Optional.empty();
        }
    }
    private Optional<GenerationStub> candidate(GenerationContext c,MountainMinePlan plan,int x,int z){
            int ex=x+plan.entry.x(),ez=z+plan.entry.z();
            int surface=StructureTerrain.cachedHeight(c,ex,ez,Heightmap.Types.OCEAN_FLOOR_WG);
            var biome=c.biomeSource().getNoiseBiome(ex>>2,surface>>2,ez>>2,c.randomState().sampler());
            if(!BiomePolicies.isVanillaBadlands(biome)){StructureCoverageService.note(StructureCoverageService.Rejection.INVALID_BIOME,"last_biome",1);return Optional.empty();}
            if(surface!=StructureTerrain.cachedHeight(c,ex,ez,Heightmap.Types.WORLD_SURFACE_WG)){StructureCoverageService.note(StructureCoverageService.Rejection.DEEP_WATER,"last_water",1);return Optional.empty();}
            int low=Integer.MAX_VALUE,high=Integer.MIN_VALUE;
            for(int dx=-80;dx<=80;dx+=20)for(int dz=-80;dz<=80;dz+=20){
                if(plan.column(dx,dz,2)==null)continue;
                int h=StructureTerrain.cachedHeight(c,x+dx,z+dz,Heightmap.Types.OCEAN_FLOOR_WG);
                low=Math.min(low,h);high=Math.max(high,h);
            }
            if(high-low<12||high<90){StructureCoverageService.note(StructureCoverageService.Rejection.EXTREME_TERRAIN,"last_relief",1);return Optional.empty();}
            int y=low-MountainMinePlan.TOP-5;
            if(y+MountainMinePlan.BOTTOM<c.heightAccessor().getMinBuildHeight()+5||surface+2>=c.heightAccessor().getMaxBuildHeight()){StructureCoverageService.note(StructureCoverageService.Rejection.WORLD_BOUNDS,"last_bounds",1);return Optional.empty();}
            var origin=new BlockPos(x,y,z);
            var piece=new MountainMinePiece(plan,origin,surface-y);
            if(!StructureCoverageService.referencesFit(c.chunkPos(),List.of(piece))){StructureCoverageService.note(StructureCoverageService.Rejection.WORLD_BOUNDS,"last_reference",1);return Optional.empty();}
            if(!StructureCandidates.clearRegional(c,"badlands_mountain_mine",id->id!=null&&id.getPath().equals("basilisk_temple")?0:id!=null&&id.getNamespace().equals("slavicmyths")&&(id.getPath().equals("badlands_trial_dungeon")||id.getPath().equals("desert_trial_dungeon"))?14:id!=null&&(id.getNamespace().equals("slavicmyths")&&!id.getPath().equals("badlands_mountain_mine")||StructureCandidates.vanilla(id,"village","desert_pyramid","pillager_outpost"))?10:0)){StructureCoverageService.note(StructureCoverageService.Rejection.SPACING_CONFLICT,"last_spacing",1);return Optional.empty();}
            StructureCoverageService.note(StructureCoverageService.Rejection.ACCEPTED,"accepted",1);
            return Optional.of(new GenerationStub(new BlockPos(ex,surface,ez),b->b.addPiece(piece)));
    }
}
