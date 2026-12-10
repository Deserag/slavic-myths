package org.slavicmyths.world.dimensions.end;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.structure.*;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.world.structures.StructureRegistry;
import org.slavicmyths.worldgen.StructureCandidates;
import org.slavicmyths.worldgen.StructureCoverageService;

public final class ChernorizetsTempleStructure extends Structure {
    public static final MapCodec<ChernorizetsTempleStructure> CODEC=simpleCodec(ChernorizetsTempleStructure::new);
    public static final DeferredHolder<StructureType<?>,StructureType<ChernorizetsTempleStructure>> TYPE=
        StructureRegistry.STRUCTURES.register("chernorizets_temple",()->()->CODEC);
    public static final DeferredHolder<StructurePieceType,StructurePieceType> PIECE=
        StructureRegistry.PIECES.register("chernorizets_temple",()->(ctx,tag)->new ChernorizetsTemplePiece(tag));
    public ChernorizetsTempleStructure(StructureSettings settings){super(settings);}
    public static void init(){}
    @Override public StructureType<?> type(){return TYPE.get();}
    @Override public Optional<GenerationStub> findGenerationPoint(GenerationContext c){
        if(!(c.biomeSource() instanceof EndGenerationContext.Access access)||access.slavicmyths$endContext()==null)return Optional.empty();
        int x=c.chunkPos().getMiddleBlockX(),z=c.chunkPos().getMiddleBlockZ();
        if(Math.hypot((double)x,(double)z)<EndRegionLayout.OUTER_CENTER_MIN+50)return Optional.empty();
        var profile=access.slavicmyths$endContext().planAt(x,z).orElse(null);
        if(!(profile instanceof ObsidianRidgeProfile.Plan ridge)||ridge.region().entry())return Optional.empty();
        // Reject nearby existing large-structure candidates; avoid recursive acceptance checks.
        if(!StructureCandidates.clear(c,id->StructureCandidates.vanilla(id,"end_city")?12:
            id!=null&&id.getNamespace().equals("slavicmyths")&&List.of("great_lighthouse","star_observatory","sirin_palace","dragon_mother_island").contains(id.getPath())?18:0))return Optional.empty();
        int[] heights=new int[441];int n=0;
        for(int dx=-50;dx<=50;dx+=5)for(int dz=-50;dz<=50;dz+=5){
            if(!ChernorizetsTemplePlan.footprint(dx,dz))continue;
            var col=ridge.columnAt(x+dx,z+dz).orElse(null);if(col==null)return Optional.empty();
            heights[n++]=col.topY();
        }
        Arrays.sort(heights,0,n);int y=heights[n/2]+1;
        if(y-18<c.heightAccessor().getMinBuildHeight()||y+42>=c.heightAccessor().getMaxBuildHeight())return Optional.empty();
        // Check every column, not only the sampling grid: never extend the foundation over void.
        int support=0,area=0;
        for(int dx=-50;dx<=50;dx++)for(int dz=-50;dz<=50;dz++){
            if(!ChernorizetsTemplePlan.footprint(dx,dz))continue;
            var col=ridge.columnAt(x+dx,z+dz).orElse(null);
            if(col==null||col.topY()<y-11||col.topY()>y+22)return Optional.empty();
            double r=Math.hypot(dx,dz);
            if(r>48&&col.topY()<y-4||r>46&&col.topY()<y-9)return Optional.empty();
            if(col.solid(y-18)||col.solid(y-12))support++;
            area++;
        }
        if(support*100<area*65)return Optional.empty();
        var at=new BlockPos(x,y,z);var piece=new ChernorizetsTemplePiece(at,c.random().nextLong());
        if(!StructureCoverageService.referencesFit(c.chunkPos(),List.of(piece)))return Optional.empty();
        return Optional.of(new GenerationStub(at,b->b.addPiece(piece)));
    }
}
