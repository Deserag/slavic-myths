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

/** Last-priority rare monument; existing End structures and region ownership are preserved. */
public final class DragonMotherIslandStructure extends Structure {
    public static final MapCodec<DragonMotherIslandStructure> CODEC=simpleCodec(DragonMotherIslandStructure::new);
    public static final DeferredHolder<StructureType<?>,StructureType<DragonMotherIslandStructure>> TYPE=
        StructureRegistry.STRUCTURES.register("dragon_mother_island",()->()->CODEC);
    public static final DeferredHolder<StructurePieceType,StructurePieceType> PIECE=
        StructureRegistry.PIECES.register("dragon_mother_island",()->(ctx,tag)->new DragonMotherIslandPiece(tag));
    public DragonMotherIslandStructure(StructureSettings settings){super(settings);}
    public static void init(){}
    @Override public StructureType<?> type(){return TYPE.get();}
    @Override public Optional<GenerationStub> findGenerationPoint(GenerationContext c){
        int x=c.chunkPos().getMiddleBlockX(),z=c.chunkPos().getMiddleBlockZ(),y=DragonMotherIslandPlan.FLOOR_Y,r=DragonMotherIslandPlan.RADIUS;
        if(!(c.biomeSource() instanceof EndGenerationContext.Access access)||access.slavicmyths$endContext()==null)return Optional.empty();
        if(Math.hypot((double)x,(double)z)<EndRegionLayout.OUTER_CENTER_MIN+r)return Optional.empty();
        if(y+DragonMotherIslandPlan.BOTTOM<c.heightAccessor().getMinBuildHeight()||y+DragonMotherIslandPlan.TOP>=c.heightAccessor().getMaxBuildHeight())return Optional.empty();
        int cell=EndRegionLayout.CELL_SIZE,edge=EndRegionLayout.EDGE_BUFFER;
        for(int cx=Math.floorDiv(x-r,cell);cx<=Math.floorDiv(x+r,cell);cx++)
            for(int cz=Math.floorDiv(z-r,cell);cz<=Math.floorDiv(z+r,cell);cz++){
                if(EndRegionLayout.reservedKind(c.seed(),cx,cz)==EndRegionLayout.Kind.VANILLA)continue;
                if(x+r>=cx*cell+edge&&x-r<=(cx+1)*cell-edge-1&&z+r>=cz*cell+edge&&z-r<=(cz+1)*cell-edge-1)return Optional.empty();
            }
        if(!StructureCandidates.clear(c,id->StructureCandidates.vanilla(id,"end_city")?20:
            id!=null&&id.getNamespace().equals("slavicmyths")&&List.of("great_lighthouse","star_observatory","sirin_palace").contains(id.getPath())?22:0))return Optional.empty();
        long seed=c.random().nextLong();
        var plan=new DragonMotherIslandPlan(seed);
        try(var samples=StructureCoverageService.sampleTerrain(c)){
            for(int dx=-r;dx<=r;dx+=8)for(int dz=-r;dz<=r;dz+=8){
                var col=plan.column(dx,dz);int bottom=plan.bottomAt(col);
                if(plan.topAt(col)<bottom)continue;
                if(StructureTerrain.rawHeight(c,x+dx,z+dz,Heightmap.Types.WORLD_SURFACE_WG)>=y+bottom-2)return Optional.empty();
            }
        }
        var origin=new BlockPos(x,y,z);var piece=new DragonMotherIslandPiece(origin,seed);
        if(EndNaturalHomesLayout.overlaps(c.seed(),piece.getBoundingBox()))return Optional.empty();
        if(!StructureCoverageService.referencesFit(c.chunkPos(),List.of(piece)))return Optional.empty();
        return Optional.of(new GenerationStub(origin,b->b.addPiece(piece)));
    }
}
