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
        try(var samples=StructureCoverageService.sampleTerrain(c)){
            int x=c.chunkPos().getMiddleBlockX(),z=c.chunkPos().getMiddleBlockZ(),y=StarObservatoryPlan.FLOOR_Y;
            int r=StarObservatoryPlan.RADIUS;
            if(!(c.biomeSource() instanceof EndGenerationContext.Access access)||access.slavicmyths$endContext()==null)
                return reject(StructureCoverageService.Rejection.INVALID_BIOME,"endContext",0);
            if(Math.hypot((double)x,(double)z)<EndRegionLayout.OUTER_CENTER_MIN+r)
                return reject(StructureCoverageService.Rejection.UNIQUE_STRUCTURE_RULE,"entryRing",1);
            if(y+StarObservatoryPlan.BOTTOM<c.heightAccessor().getMinBuildHeight()||y+StarObservatoryPlan.TOP>=c.heightAccessor().getMaxBuildHeight())
                return reject(StructureCoverageService.Rejection.WORLD_BOUNDS,"originY",y);
            // Preserve all custom region ownership, regardless of terrain material.
            int cell=EndRegionLayout.CELL_SIZE,edge=EndRegionLayout.EDGE_BUFFER;
            for(int cx=Math.floorDiv(x-r,cell);cx<=Math.floorDiv(x+r,cell);cx++)
                for(int cz=Math.floorDiv(z-r,cell);cz<=Math.floorDiv(z+r,cell);cz++){
                    if(EndRegionLayout.reservedKind(c.seed(),cx,cz)==EndRegionLayout.Kind.VANILLA)continue;
                    int left=cx*cell+edge,right=(cx+1)*cell-edge-1;
                    int near=cz*cell+edge,far=(cz+1)*cell-edge-1;
                    if(x+r>=left&&x-r<=right&&z+r>=near&&z-r<=far)
                        return reject(StructureCoverageService.Rejection.PROTECTED_STRUCTURE,"customRegion",1);
                }
            long seed=c.random().nextLong();
            var plan=new StarObservatoryPlan(seed);
            // Test the authored column bottom, not the deepest central spire at every empty corner.
            // Retain a two-block air gap at each sampled occupied column and never replace native blocks.
            if(!clearColumn(c,plan,x,y,z,0,0))return Optional.empty();
            for(int dx=-r;dx<=r;dx+=8)for(int dz=-r;dz<=r;dz+=8)
                if(!clearColumn(c,plan,x,y,z,dx,dz))return Optional.empty();
            var origin=new BlockPos(x,y,z);
            var piece=new StarObservatoryPiece(origin,seed);
            if(EndNaturalHomesLayout.overlaps(c.seed(),piece.getBoundingBox()))return Optional.empty();
            if(!StructureCoverageService.referencesFit(c.chunkPos(),List.of(piece)))
                return reject(StructureCoverageService.Rejection.WORLD_BOUNDS,"references",0);
            if(!StructureCandidates.clearAccepted(c,c.chunkPos(),id->StructureCandidates.vanilla(id,"end_city")?1:
                id!=null&&id.getNamespace().equals("slavicmyths")&&id.getPath().equals("great_lighthouse")?1:0,List.of(piece)))
                return reject(StructureCoverageService.Rejection.SPACING_CONFLICT,"acceptedNeighbor",1);
            StructureCoverageService.note(StructureCoverageService.Rejection.ACCEPTED,"originY",y);
            return Optional.of(new GenerationStub(origin,b->b.addPiece(piece)));
        }
    }
    private static boolean clearColumn(GenerationContext c,StarObservatoryPlan plan,int x,int y,int z,int dx,int dz){
        var column=plan.column(dx,dz);
        if(column.r()>StarObservatoryPlan.RADIUS)return true;
        int bottom=StarObservatoryPlan.BOTTOM;
        while(bottom<=StarObservatoryPlan.TOP&&plan.material(column,bottom)==null)bottom++;
        if(bottom>StarObservatoryPlan.TOP)return true;
        int nativeHeight=StructureTerrain.rawHeight(c,x+dx,z+dz,Heightmap.Types.WORLD_SURFACE_WG);
        if(nativeHeight<=y+bottom-2)return true;
        StructureCoverageService.note(StructureCoverageService.Rejection.EXTREME_TERRAIN,java.util.Map.of(
            "nativeHeight",(long)nativeHeight,"plannedBottom",(long)(y+bottom),"dx",(long)dx,"dz",(long)dz));
        return false;
    }
    private static Optional<GenerationStub> reject(StructureCoverageService.Rejection reason,String name,long value){
        StructureCoverageService.note(reason,name,value);
        return Optional.empty();
    }
}
