package org.slavicmyths.world.structures.forbiddencity;

import java.util.List;
import java.util.Optional;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.*;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.world.structures.StructureRegistry;
import org.slavicmyths.world.structures.StructureTerrain;
import org.slavicmyths.worldgen.StructureCandidates;
import org.slavicmyths.worldgen.StructureCoverageService;

public final class ForbiddenCityStructure extends Structure {
    public static final MapCodec<ForbiddenCityStructure> CODEC=simpleCodec(ForbiddenCityStructure::new);
    public static final DeferredHolder<StructureType<?>,StructureType<ForbiddenCityStructure>> TYPE=
        StructureRegistry.STRUCTURES.register("forbidden_city",()->()->CODEC);
    public static final DeferredHolder<StructurePieceType,StructurePieceType> PIECE=
        StructureRegistry.PIECES.register("forbidden_city",()->(ctx,tag)->new ForbiddenCityPiece(tag));
    public ForbiddenCityStructure(StructureSettings settings){super(settings);}
    public static void init(){}
    @Override public StructureType<?> type(){return TYPE.get();}
    @Override public Optional<GenerationStub> findGenerationPoint(GenerationContext c){
        int x=c.chunkPos().getMiddleBlockX(),z=c.chunkPos().getMiddleBlockZ(),sea=c.chunkGenerator().getSeaLevel();
        int low=Integer.MAX_VALUE,high=Integer.MIN_VALUE;
        for(int dx=-112;dx<=112;dx+=28)for(int dz=-112;dz<=112;dz+=28){
            var biome=c.biomeSource().getNoiseBiome((x+dx)>>2,(sea-8)>>2,(z+dz)>>2,c.randomState().sampler());
            if(!biome.is(BiomeTags.IS_OCEAN))return Optional.empty();
            int floor=StructureTerrain.rawHeight(c,x+dx,z+dz,Heightmap.Types.OCEAN_FLOOR_WG);
            if(floor>sea-22)return Optional.empty();
            low=Math.min(low,floor);high=Math.max(high,floor);
        }
        int y;
        try{y=ForbiddenCityElevation.street(c.heightAccessor().getMinBuildHeight()+1,c.heightAccessor().getMaxBuildHeight(),sea,high);}
        catch(IllegalArgumentException ex){return Optional.empty();}
        if(y-low>40||high-y>40)return Optional.empty();
        if(!StructureCandidates.clear(c,id->StructureCandidates.vanilla(id,"monument")?10:0))return Optional.empty();
        var origin=new BlockPos(x,y,z);
        var piece=new ForbiddenCityPiece(origin,c.random().nextLong(),sea-y,Math.max(c.heightAccessor().getMinBuildHeight()+1,Math.min(y-18,low-4)));
        if(!StructureCoverageService.referencesFit(c.chunkPos(),List.of(piece)))return Optional.empty();
        return Optional.of(new GenerationStub(origin,b->b.addPiece(piece)));
    }
}
