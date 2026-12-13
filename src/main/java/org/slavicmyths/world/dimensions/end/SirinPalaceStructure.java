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

public final class SirinPalaceStructure extends Structure {
    public static final MapCodec<SirinPalaceStructure> CODEC=simpleCodec(SirinPalaceStructure::new);
    public static final DeferredHolder<StructureType<?>,StructureType<SirinPalaceStructure>> TYPE=
        StructureRegistry.STRUCTURES.register("sirin_palace",()->()->CODEC);
    public static final DeferredHolder<StructurePieceType,StructurePieceType> PIECE=
        StructureRegistry.PIECES.register("sirin_palace",()->(ctx,tag)->new SirinPalacePiece(tag));
    public SirinPalaceStructure(StructureSettings settings){super(settings);}
    public static void init(){}
    @Override public StructureType<?> type(){return TYPE.get();}
    @Override public Optional<GenerationStub> findGenerationPoint(GenerationContext c){
        int x=c.chunkPos().getMiddleBlockX(),z=c.chunkPos().getMiddleBlockZ(),y=SirinPalacePlan.FLOOR_Y,r=SirinPalacePlan.RADIUS;
        if(!(c.biomeSource() instanceof EndGenerationContext.Access))return Optional.empty();
        if(Math.hypot((double)x,(double)z)<EndRegionLayout.OUTER_CENTER_MIN+r)return Optional.empty();
        if(y+SirinPalacePlan.BOTTOM<c.heightAccessor().getMinBuildHeight()||y+SirinPalacePlan.TOP>=c.heightAccessor().getMaxBuildHeight())return Optional.empty();
        if(!StructureCandidates.clear(c,id->StructureCandidates.vanilla(id,"end_city")?14:
            id!=null&&id.getNamespace().equals("slavicmyths")&&(id.getPath().equals("great_lighthouse")||id.getPath().equals("star_observatory"))?18:0))return Optional.empty();
        try(var samples=StructureCoverageService.sampleTerrain(c)){
            for(int dx=-r;dx<=r;dx+=16)for(int dz=-r;dz<=r;dz+=16){
                if(Math.hypot(dx,dz)>r+12)continue;
                if(EndRegionLayout.customRegionAt(c.seed(),x+dx,z+dz).isPresent())return Optional.empty();
                if(StructureTerrain.rawHeight(c,x+dx,z+dz,Heightmap.Types.WORLD_SURFACE_WG)>=y+SirinPalacePlan.BOTTOM)return Optional.empty();
            }
        }
        var origin=new BlockPos(x,y,z);
        var piece=new SirinPalacePiece(origin,c.random().nextLong());
        if(EndNaturalHomesLayout.overlaps(c.seed(),piece.getBoundingBox()))return Optional.empty();
        if(!StructureCoverageService.referencesFit(c.chunkPos(),List.of(piece)))return Optional.empty();
        return Optional.of(new GenerationStub(origin,b->b.addPiece(piece)));
    }
}
