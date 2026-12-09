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
        if(!(c.biomeSource() instanceof EndGenerationContext.Access))return Optional.empty();
        if(Math.hypot((double)x,(double)z)<EndRegionLayout.OUTER_CENTER_MIN+r)return Optional.empty();
        if(y+StarObservatoryPlan.BOTTOM<c.heightAccessor().getMinBuildHeight()||y+StarObservatoryPlan.TOP>=c.heightAccessor().getMaxBuildHeight())return Optional.empty();
        // Yield to candidate lighthouse and End City starts. The existing lighthouse does not depend on this planner.
        if(!StructureCandidates.clear(c,id->StructureCandidates.vanilla(id,"end_city")?20:
            id!=null&&id.getNamespace().equals("slavicmyths")&&id.getPath().equals("great_lighthouse")?18:0))return Optional.empty();
        for(int dx=-r;dx<=r;dx+=16)for(int dz=-r;dz<=r;dz+=16){
            if(EndRegionLayout.customRegionAt(c.seed(),x+dx,z+dz).isPresent())return Optional.empty();
            if(StructureTerrain.rawHeight(c,x+dx,z+dz,Heightmap.Types.WORLD_SURFACE_WG)>y+StarObservatoryPlan.BOTTOM)return Optional.empty();
        }
        var origin=new BlockPos(x,y,z);
        var piece=new StarObservatoryPiece(origin,c.random().nextLong());
        if(!StructureCoverageService.referencesFit(c.chunkPos(),List.of(piece)))return Optional.empty();
        return Optional.of(new GenerationStub(origin,b->b.addPiece(piece)));
    }
}
