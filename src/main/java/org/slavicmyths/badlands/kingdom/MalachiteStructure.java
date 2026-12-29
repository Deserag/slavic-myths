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
            // Refine only in a compatible massif. The first nine anchors keep their order.
            int cx=ox+W/2,cz=oz+D/2;
            if(dryBadlands(c,cx,cz,StructureTerrain.cachedHeight(c,cx,cz,Heightmap.Types.OCEAN_FLOOR_WG))){
                for(int dz:new int[]{-20,20,0,-40,40})for(int dx:new int[]{-14,14,0,-28,28}){
                    if(Math.abs(dz)!=20&&Math.abs(dx)!=14)continue;
                    var site=candidate(c,ox+dx,oz+dz);
                    if(site.isPresent())return site;
                }
            }
            return Optional.empty();
        }
    }
    private static Optional<GenerationStub> reject(String stage){
        var reason=stage.endsWith("water")?StructureCoverageService.Rejection.DEEP_WATER:
            stage.contains("biome")||stage.endsWith("center")?StructureCoverageService.Rejection.INVALID_BIOME:
            StructureCoverageService.Rejection.EXTREME_TERRAIN;
        StructureCoverageService.note(reason,"last_"+stage,1);
        return Optional.empty();
    }
    private Optional<GenerationStub> candidate(GenerationContext c,int ox,int oz){
            int cx=ox+W/2,cz=oz+D/2;
            if(!dryBadlands(c,cx,cz,StructureTerrain.cachedHeight(c,cx,cz,Heightmap.Types.OCEAN_FLOOR_WG)))return reject("massif_center");
            int[] summit=new int[9];int i=0,summitBadlands=0;
            for(int x:new int[]{68,96,124})for(int z:new int[]{108,126,144}){
                int y=StructureTerrain.cachedHeight(c,ox+x,oz+z,Heightmap.Types.OCEAN_FLOOR_WG);
                if(y!=StructureTerrain.cachedHeight(c,ox+x,oz+z,Heightmap.Types.WORLD_SURFACE_WG))
                    return reject("summit_water");
                if(BiomePolicies.isVanillaBadlands(c.biomeSource().getNoiseBiome((ox+x)>>2,y>>2,(oz+z)>>2,c.randomState().sampler())))summitBadlands++;
                else if(x==96&&z==126)return reject("summit_center");
                summit[i++]=y;
            }
            if(summitBadlands<7)return reject("summit_biome");
            Arrays.sort(summit);
            int preferred=summit[4]-53;
            if(summit[8]<95){StructureCoverageService.note(StructureCoverageService.Rejection.EXTREME_TERRAIN,"last_summit_height",1);return Optional.empty();}
            int foot=StructureTerrain.cachedHeight(c,ox+94,oz+12,Heightmap.Types.OCEAN_FLOOR_WG);
            if(!dryBadlands(c,ox+94,oz+12,foot)||summit[4]-foot<18){StructureCoverageService.note(StructureCoverageService.Rejection.EXTREME_TERRAIN,"last_foot",1);return Optional.empty();}
            // The chosen summit must be part of a vanilla massif, not a narrow pillar over a valley.
            if(summit[0]<preferred+27||summit[8]-summit[0]>35){StructureCoverageService.note(StructureCoverageService.Rejection.EXTREME_TERRAIN,"last_summit_relief",1);return Optional.empty();}
            var plan=MalachitePlan.get();
            int[] bases=new int[((W+19)/20)*((D+19)/20)];
            int checked=0,badlands=0,lowest=Integer.MAX_VALUE,highest=Integer.MIN_VALUE;
            for(int x=12;x<W;x+=20)for(int z=10;z<D;z+=20){
                int top=plan.top(x,z);if(top<0)continue;
                int y=StructureTerrain.cachedHeight(c,ox+x,oz+z,Heightmap.Types.OCEAN_FLOOR_WG);
                if(y!=StructureTerrain.cachedHeight(c,ox+x,oz+z,Heightmap.Types.WORLD_SURFACE_WG))
                    return reject("slope_water");
                if(BiomePolicies.isVanillaBadlands(c.biomeSource().getNoiseBiome((ox+x)>>2,y>>2,(oz+z)>>2,c.randomState().sampler())))badlands++;
                lowest=Math.min(lowest,y);highest=Math.max(highest,y);checked++;
                bases[checked-1]=y-Math.min(top,52)-1;
            }
            if(checked<20||badlands*5<checked*4||highest-lowest<20){
                StructureCoverageService.note(StructureCoverageService.Rejection.EXTREME_TERRAIN,"last_profile",1);
                return Optional.empty();
            }
            // Retain the original datum whenever valid. Fit the rigid model as one
            // unit; never alter its columns, foundation, or the 27/42-block budgets.
            int base=Integer.MIN_VALUE;
            for(int step=0;step<=28;step++){
                int y=preferred+(step%2==0?-step/2:(step+1)/2);
                if(y<c.heightAccessor().getMinBuildHeight()+5||y+H>=c.heightAccessor().getMaxBuildHeight()
                        ||summit[0]<y+27||Math.abs(foot-(y+9))>27)continue;
                int large=0;
                for(int j=0;j<checked;j++){
                    int delta=Math.abs(bases[j]-y);
                    if(delta>42){large=checked;break;}
                    if(delta>27)large++;
                }
                if(large*3>checked)continue;
                if(!biomes().contains(c.biomeSource().getNoiseBiome((ox+96)>>2,(y+53)>>2,(oz+126)>>2,c.randomState().sampler())))continue;
                base=y;
                break;
            }
            if(base==Integer.MIN_VALUE){
                StructureCoverageService.note(StructureCoverageService.Rejection.EXTREME_TERRAIN,"last_height_fit",1);
                return Optional.empty();
            }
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
