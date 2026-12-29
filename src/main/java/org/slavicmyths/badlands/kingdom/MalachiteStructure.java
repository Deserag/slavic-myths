package org.slavicmyths.badlands.kingdom;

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
import static org.slavicmyths.badlands.kingdom.MalachitePlan.*;

public final class MalachiteStructure extends Structure {
    public static final MapCodec<MalachiteStructure> CODEC=simpleCodec(MalachiteStructure::new);
    public static final net.neoforged.neoforge.registries.DeferredHolder<StructureType<?>,StructureType<MalachiteStructure>> TYPE=
        StructureRegistry.STRUCTURES.register("malachite_kingdom",()->()->CODEC);
    public static final net.neoforged.neoforge.registries.DeferredHolder<StructurePieceType,StructurePieceType> PIECE=
        StructureRegistry.PIECES.register("malachite_kingdom",()->(ctx,tag)->new MalachitePiece(tag));
    public MalachiteStructure(StructureSettings settings){super(settings);}
    public static void init(){}
    @Override public StructureType<?> type(){return TYPE.get();}
    private boolean dryBadlands(GenerationContext c,int x,int z,int y){
        var b=c.biomeSource().getNoiseBiome(x>>2,y>>2,z>>2,c.randomState().sampler());
        return BiomePolicies.isVanillaBadlands(b)
            &&y==StructureTerrain.cachedHeight(c,x,z,Heightmap.Types.WORLD_SURFACE_WG);
    }
    @Override public Optional<GenerationStub> findGenerationPoint(GenerationContext c){
        int ox=c.chunkPos().getMiddleBlockX()-W/2,oz=c.chunkPos().getMiddleBlockZ()-D/2;
        try(var samples=StructureCoverageService.sampleTerrain(c)){
            // Search around the original anchor without changing the approved plan,
            // slope limits or the native eight-chunk reference bound.
            for(int dz:new int[]{0,-40,40})for(int dx:new int[]{0,-28,28}){
                var site=candidate(c,ox+dx,oz+dz);
                if(site.isPresent())return site;
            }
            return Optional.empty();
        }
    }
    private Optional<GenerationStub> candidate(GenerationContext c,int ox,int oz){
            int[] summit=new int[9];int i=0;
            for(int x:new int[]{68,96,124})for(int z:new int[]{108,126,144}){
                int y=StructureTerrain.cachedHeight(c,ox+x,oz+z,Heightmap.Types.OCEAN_FLOOR_WG);
                if(!dryBadlands(c,ox+x,oz+z,y)){StructureCoverageService.note(StructureCoverageService.Rejection.EXTREME_TERRAIN,"last_summit_biome_or_water",1);return Optional.empty();}
                summit[i++]=y;
            }
            Arrays.sort(summit);
            int base=summit[4]-53;
            if(base<c.heightAccessor().getMinBuildHeight()+5||base+H>=c.heightAccessor().getMaxBuildHeight()||summit[8]<95){StructureCoverageService.note(StructureCoverageService.Rejection.EXTREME_TERRAIN,"last_summit_height",1);return Optional.empty();}
            int foot=StructureTerrain.cachedHeight(c,ox+94,oz+12,Heightmap.Types.OCEAN_FLOOR_WG);
            if(!dryBadlands(c,ox+94,oz+12,foot)||summit[4]-foot<23||Math.abs(foot-(base+9))>27){StructureCoverageService.note(StructureCoverageService.Rejection.EXTREME_TERRAIN,"last_foot",1);return Optional.empty();}
            // The chosen summit must be part of a vanilla massif, not a narrow pillar over a valley.
            if(summit[0]<base+27||summit[8]-summit[0]>35){StructureCoverageService.note(StructureCoverageService.Rejection.EXTREME_TERRAIN,"last_summit_relief",1);return Optional.empty();}
            var plan=MalachitePlan.get();
            int checked=0,large=0,lowest=Integer.MAX_VALUE,highest=Integer.MIN_VALUE;
            for(int x=12;x<W;x+=20)for(int z=10;z<D;z+=20){
                int top=plan.top(x,z);if(top<0)continue;
                int y=StructureTerrain.cachedHeight(c,ox+x,oz+z,Heightmap.Types.OCEAN_FLOOR_WG);
                if(!dryBadlands(c,ox+x,oz+z,y)){StructureCoverageService.note(StructureCoverageService.Rejection.EXTREME_TERRAIN,"last_slope_biome_or_water",1);return Optional.empty();}
                lowest=Math.min(lowest,y);highest=Math.max(highest,y);checked++;
                int delta=Math.abs(y-(base+Math.min(top,52)+1));
                if(delta>42){StructureCoverageService.note(StructureCoverageService.Rejection.EXTREME_TERRAIN,"last_height_delta",1);return Optional.empty();}
                if(delta>27)large++;
            }
            if(checked<20||large*3>checked||highest-lowest<24){StructureCoverageService.note(StructureCoverageService.Rejection.EXTREME_TERRAIN,"last_profile",1);return Optional.empty();}
            BlockPos origin=new BlockPos(ox,base,oz);
            var piece=new MalachitePiece(origin,c.heightAccessor().getMinBuildHeight()+1,c.heightAccessor().getMaxBuildHeight()-1);
            if(!StructureCoverageService.referencesFit(c.chunkPos(),List.of(piece))){StructureCoverageService.note(StructureCoverageService.Rejection.WORLD_BOUNDS,"last_reference",1);return Optional.empty();}
            // Previously accepted structures keep priority. Explicit candidate separation for the
            // existing dungeons/temple whose planners are intentionally outside clearAccepted's DAG.
            if(!StructureCandidates.clearRegional(c,"malachite_kingdom",id->id!=null&&id.getNamespace().equals("slavicmyths")&&Set.of("badlands_trial_dungeon","desert_trial_dungeon","badlands_mountain_mine","basilisk_temple","chud_city","chud_abandoned","serpent_hill").contains(id.getPath())?14:0)){StructureCoverageService.note(StructureCoverageService.Rejection.SPACING_CONFLICT,"last_spacing",1);return Optional.empty();}
            if(!StructureCandidates.clearAccepted(c,c.chunkPos(),id->id!=null&&(id.getNamespace().equals("slavicmyths")||StructureCandidates.vanilla(id,"village","mineshaft","desert_pyramid","pillager_outpost","stronghold","trial_chambers"))?1:0,List.of(piece))){StructureCoverageService.note(StructureCoverageService.Rejection.SPACING_CONFLICT,"last_intersection",1);return Optional.empty();}
            StructureCoverageService.note(StructureCoverageService.Rejection.ACCEPTED,"accepted",1);
            return Optional.of(new GenerationStub(origin.offset(96,53,126),b->b.addPiece(piece)));
    }
}
