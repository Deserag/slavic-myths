package org.slavicmyths.world.dimensions.end;

import java.util.List;
import java.util.Optional;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.*;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.world.structures.StructureRegistry;
import org.slavicmyths.world.structures.StructureTerrain;
import org.slavicmyths.worldgen.StructureCandidates;
import org.slavicmyths.world.structures.NativeStructureCatalog;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import org.slavicmyths.worldgen.StructureCoverageService;

/** Rare End monument. Uses native starts/references; reserves no already-owned custom island. */
public final class StarObservatoryStructure extends Structure {
    public static final MapCodec<StarObservatoryStructure> CODEC=simpleCodec(StarObservatoryStructure::new);
    public static final DeferredHolder<StructureType<?>,StructureType<StarObservatoryStructure>> TYPE=
        StructureRegistry.STRUCTURES.register("star_observatory",()->()->CODEC);
    public static final DeferredHolder<StructurePieceType,StructurePieceType> PIECE=
        StructureRegistry.PIECES.register("star_observatory",()->(ctx,tag)->new StarObservatoryPiece(tag));
    public StarObservatoryStructure(StructureSettings settings){super(settings);}
    public static void init(){}
    @Override public StructureType<?> type(){return TYPE.get();}
    @Override public Optional<GenerationStub> findGenerationPoint(GenerationContext c){
        int x=c.chunkPos().getMiddleBlockX(),z=c.chunkPos().getMiddleBlockZ(),y=StarObservatoryPlan.FLOOR_Y;
        int r=StarObservatoryPlan.RADIUS;
        if(!(c.biomeSource() instanceof EndGenerationContext.Access access)||access.slavicmyths$endContext()==null)return Optional.empty();
        if(Math.hypot((double)x,(double)z)<EndRegionLayout.OUTER_CENTER_MIN+r)return Optional.empty();
        if(y+StarObservatoryPlan.BOTTOM<c.heightAccessor().getMinBuildHeight()||y+StarObservatoryPlan.TOP>=c.heightAccessor().getMaxBuildHeight())return Optional.empty();
        // Yield to candidate lighthouse and End City starts. The existing lighthouse does not depend on this planner.
        if(!clearMonumentCandidates(c))return Optional.empty();
        // Reserve every column against custom regions (pure math, no world/chunk loads).
        // Native-height probes on an eight-block grid are conservative; the piece also never replaces native blocks.
        for(int dx=-r;dx<=r;dx++)for(int dz=-r;dz<=r;dz++)
            if(EndRegionLayout.customRegionAt(c.seed(),x+dx,z+dz).isPresent())return Optional.empty();
        try(var samples=StructureCoverageService.sampleTerrain(c)){
            for(int dx=-r;dx<=r;dx+=8)for(int dz=-r;dz<=r;dz+=8)
                if(StructureTerrain.rawHeight(c,x+dx,z+dz,Heightmap.Types.WORLD_SURFACE_WG)>y+StarObservatoryPlan.BOTTOM)return Optional.empty();
        }
        var origin=new BlockPos(x,y,z);
        var piece=new StarObservatoryPiece(origin,c.random().nextLong());
        if(!StructureCoverageService.referencesFit(c.chunkPos(),List.of(piece)))return Optional.empty();
        return Optional.of(new GenerationStub(origin,b->b.addPiece(piece)));
    }
    /** Enumerate every relevant placement cell, not merely the nine sample corners.
     * Reserve against potential starts, even if a candidate later fails its biome/terrain check.
     * This intentionally gives the existing End City and Great Lighthouse absolute priority.
     */
    private static boolean clearMonumentCandidates(GenerationContext c){
        var registry=NativeStructureCatalog.structures(c.registryAccess());
        for(var set:NativeStructureCatalog.sets(c.registryAccess())){
            if(!(set.placement() instanceof RandomSpreadStructurePlacement placement))continue;
            int radius=0;
            for(var entry:set.structures()){
                var id=registry.getKey(entry.structure().value());
                if(StructureCandidates.vanilla(id,"end_city"))radius=Math.max(radius,20);
                if(id!=null&&id.getNamespace().equals("slavicmyths")&&id.getPath().equals("great_lighthouse"))radius=Math.max(radius,18);
            }
            if(radius==0)continue;
            int spacing=placement.spacing(),cx=c.chunkPos().x,cz=c.chunkPos().z;
            for(int gx=Math.floorDiv(cx-radius,spacing);gx<=Math.floorDiv(cx+radius,spacing);gx++)
                for(int gz=Math.floorDiv(cz-radius,spacing);gz<=Math.floorDiv(cz+radius,spacing);gz++){
                    ChunkPos q=placement.getPotentialStructureChunk(c.seed(),gx*spacing,gz*spacing);
                    if(Math.abs(q.x-cx)<=radius&&Math.abs(q.z-cz)<=radius)return false;
                }
        }
        return true;
    }
}
