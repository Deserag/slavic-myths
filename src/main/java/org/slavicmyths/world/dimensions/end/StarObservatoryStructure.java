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
        // The entire bounding square is outside the entry ring. Test intersection with
        // each eligible region's exact rectangular ownership area, rather than 63k point queries.
        int cell=EndRegionLayout.CELL_SIZE,edge=EndRegionLayout.EDGE_BUFFER;
        for(int cx=Math.floorDiv(x-r,cell);cx<=Math.floorDiv(x+r,cell);cx++)
            for(int cz=Math.floorDiv(z-r,cell);cz<=Math.floorDiv(z+r,cell);cz++){
                if(EndRegionLayout.reservedKind(c.seed(),cx,cz)==EndRegionLayout.Kind.VANILLA)continue;
                int left=cx*cell+edge,right=(cx+1)*cell-edge-1;
                int near=cz*cell+edge,far=(cz+1)*cell-edge-1;
                if(x+r>=left&&x-r<=right&&z+r>=near&&z-r<=far)return Optional.empty();
            }
        try(var samples=StructureCoverageService.sampleTerrain(c)){
            for(int dx=-r;dx<=r;dx+=8)for(int dz=-r;dz<=r;dz+=8)
                if(StructureTerrain.rawHeight(c,x+dx,z+dz,Heightmap.Types.WORLD_SURFACE_WG)>y+StarObservatoryPlan.BOTTOM)return Optional.empty();
        }
        var origin=new BlockPos(x,y,z);
        var piece=new StarObservatoryPiece(origin,c.random().nextLong());
        if(!StructureCoverageService.referencesFit(c.chunkPos(),List.of(piece)))return Optional.empty();
        // Acyclic priority: observatory yields to accepted End City and Great Lighthouse footprints.
        // Reuse the shared planner/cache; a rejected candidate must not reserve empty space.
        if(!StructureCandidates.clearAccepted(c,c.chunkPos(),id->StructureCandidates.vanilla(id,"end_city")?1:
            id!=null&&id.getNamespace().equals("slavicmyths")&&id.getPath().equals("great_lighthouse")?1:0,List.of(piece)))return Optional.empty();
        return Optional.of(new GenerationStub(origin,b->b.addPiece(piece)));
    }
}
