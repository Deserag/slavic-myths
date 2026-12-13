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
        // Candidate centers may fall near the edge of a ridge. Move toward its main island,
        // within the native 8-chunk reference window; never create a new island.
        int towardsX=ridge.region().centerX()-x,towardsZ=ridge.region().centerZ()-z;
        double distance=Math.hypot(towardsX,towardsZ);
        if(distance>108)return Optional.empty();
        if(distance>1){double shift=Math.min(70,distance);x+=(int)Math.round(towardsX/distance*shift);z+=(int)Math.round(towardsZ/distance*shift);}
        // Use the entire footprint's height range; a median alone rejects nearly every ridge slope.
        int min=Integer.MAX_VALUE,max=Integer.MIN_VALUE;
        int[] heights=new int[8000];int n=0;
        for(int dx=-50;dx<=50;dx++)for(int dz=-50;dz<=50;dz++){
            if(!ChernorizetsTemplePlan.footprint(dx,dz))continue;
            var col=ridge.columnAt(x+dx,z+dz).orElse(null);if(col==null)return Optional.empty();
            int h=col.topY();min=Math.min(min,h);max=Math.max(max,h);heights[n++]=h;
        }
        if(max-min>50)return Optional.empty();
        Arrays.sort(heights,0,n);
        int y=Math.max(max-33,Math.min(min+17,heights[n/2]+1));
        if(y-18<c.heightAccessor().getMinBuildHeight()||y+42>=c.heightAccessor().getMaxBuildHeight())return Optional.empty();
        // Reject unsupported islands, preserve the native solid shell. Deep ravines are filled only within the footprint.
        int support=0;
        for(int dx=-50;dx<=50;dx++)for(int dz=-50;dz<=50;dz++){
            if(!ChernorizetsTemplePlan.footprint(dx,dz))continue;
            var col=ridge.columnAt(x+dx,z+dz).orElseThrow();
            for(int sy=y-18;sy<=Math.min(y,col.topY());sy++)if(col.solid(sy)){support++;break;}
        }
        if(support*100<n*90)return Optional.empty();
        var at=new BlockPos(x,y,z);var piece=new ChernorizetsTemplePiece(at,c.random().nextLong());
        if(EndNaturalHomesLayout.overlaps(c.seed(),piece.getBoundingBox()))return Optional.empty();
        if(!StructureCoverageService.referencesFit(c.chunkPos(),List.of(piece)))return Optional.empty();
        // Nearby random-spread candidates are not actual structures: many are discarded by
        // their own terrain and biome tests. Only accepted native bounding boxes can veto this site.
        if(!StructureCandidates.clearAccepted(c,c.chunkPos(),id->StructureCandidates.vanilla(id,"end_city")?1:
            id!=null&&id.getNamespace().equals("slavicmyths")&&List.of("great_lighthouse","star_observatory","sirin_palace","dragon_mother_island").contains(id.getPath())?1:0,List.of(piece)))return Optional.empty();
        return Optional.of(new GenerationStub(at,b->b.addPiece(piece)));
    }
}
