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

/** Locate-compatible, rare monument with its own floating island, outside the protected entry ring. */
public final class GreatLighthouseStructure extends Structure {
    public static final MapCodec<GreatLighthouseStructure> CODEC=simpleCodec(GreatLighthouseStructure::new);
    public static final DeferredHolder<StructureType<?>,StructureType<GreatLighthouseStructure>> TYPE=
        StructureRegistry.STRUCTURES.register("great_lighthouse",()->()->CODEC);
    public static final DeferredHolder<StructurePieceType,StructurePieceType> PIECE=
        StructureRegistry.PIECES.register("great_lighthouse",()->(ctx,tag)->new GreatLighthousePiece(tag));

    public GreatLighthouseStructure(StructureSettings settings){super(settings);}
    public static void init(){}
    @Override public StructureType<?> type(){return TYPE.get();}
    @Override public Optional<GenerationStub> findGenerationPoint(GenerationContext c){
        int x=c.chunkPos().getMiddleBlockX(),z=c.chunkPos().getMiddleBlockZ(),y=LighthousePlan.FLOOR_Y;
        if(!(c.biomeSource() instanceof EndGenerationContext.Access))return Optional.empty();
        if(Math.hypot((double)x,(double)z)<EndRegionLayout.OUTER_CENTER_MIN+LighthousePlan.RADIUS)return Optional.empty();
        if(y+LighthousePlan.BOTTOM<c.heightAccessor().getMinBuildHeight()||y+LighthousePlan.TOP>=c.heightAccessor().getMaxBuildHeight())return Optional.empty();
        // Keep the entire footprint clear of the custom region ownership. Native End terrain is retained below.
        for(int dx=-LighthousePlan.RADIUS;dx<=LighthousePlan.RADIUS;dx+=20)
            for(int dz=-LighthousePlan.RADIUS;dz<=LighthousePlan.RADIUS;dz+=20){
                if(EndRegionLayout.customRegionAt(c.seed(),x+dx,z+dz).isPresent())return Optional.empty();
                if(StructureTerrain.rawHeight(c,x+dx,z+dz,Heightmap.Types.WORLD_SURFACE_WG)>70)return Optional.empty();
            }
        if(!StructureCandidates.clear(c,id->StructureCandidates.vanilla(id,"end_city")?12:0))return Optional.empty();
        var origin=new BlockPos(x,y,z);
        var piece=new GreatLighthousePiece(origin,c.random().nextLong());
        if(EndNaturalHomesLayout.overlaps(c.seed(),piece.getBoundingBox()))return Optional.empty();
        if(!StructureCoverageService.referencesFit(c.chunkPos(),List.of(piece)))return Optional.empty();
        return Optional.of(new GenerationStub(origin,b->b.addPiece(piece)));
    }
}
