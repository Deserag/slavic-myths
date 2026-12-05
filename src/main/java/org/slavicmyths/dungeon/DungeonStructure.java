package org.slavicmyths.dungeon;

import org.slavicmyths.world.structures.StructureRegistry;

import java.util.*;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.*;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import org.slavicmyths.worldgen.StructureCandidates;
import org.slavicmyths.worldgen.StructureCoverageService;

/** Natural well and underground complex are one structure start. */
public final class DungeonStructure extends Structure {
    public static final MapCodec<DungeonStructure> CODEC=simpleCodec(DungeonStructure::new);
    public static final MapCodec<DungeonStructure> BADLANDS_CODEC=simpleCodec(settings->new DungeonStructure(settings,true));
    public static final net.neoforged.neoforge.registries.DeferredHolder<StructureType<?>,StructureType<DungeonStructure>> TYPE=
        StructureRegistry.STRUCTURES.register("desert_trial_dungeon",()->()->CODEC);
    public static final net.neoforged.neoforge.registries.DeferredHolder<StructureType<?>,StructureType<DungeonStructure>> BADLANDS_TYPE=
        StructureRegistry.STRUCTURES.register("badlands_trial_dungeon",()->()->BADLANDS_CODEC);
    public static final MapCodec<DungeonStructure> WINTER_CODEC=simpleCodec(settings->new DungeonStructure(settings,"winter"));
    public static final MapCodec<DungeonStructure> SAVANNA_CODEC=simpleCodec(settings->new DungeonStructure(settings,"savanna"));
    public static final net.neoforged.neoforge.registries.DeferredHolder<StructureType<?>,StructureType<DungeonStructure>> WINTER_TYPE=StructureRegistry.STRUCTURES.register("winter_trial_dungeon",()->()->WINTER_CODEC);
    public static final net.neoforged.neoforge.registries.DeferredHolder<StructureType<?>,StructureType<DungeonStructure>> SAVANNA_TYPE=StructureRegistry.STRUCTURES.register("savanna_trial_dungeon",()->()->SAVANNA_CODEC);
    public static final net.neoforged.neoforge.registries.DeferredHolder<StructurePieceType,StructurePieceType> PIECE=
        StructureRegistry.PIECES.register("trial_dungeon",()->(ctx,tag)->new DungeonPiece(tag));
    public static void init(){}
    private final boolean badlands;
    private final String region;
    public DungeonStructure(StructureSettings settings){this(settings,false);}
    private DungeonStructure(StructureSettings settings,boolean badlands){this(settings,badlands?"badlands":"desert");}
    private DungeonStructure(StructureSettings settings,String region){super(settings);this.region=region;this.badlands=region.equals("badlands");}
    @Override public StructureType<?> type(){return switch(region){case "badlands"->BADLANDS_TYPE.get();case "winter"->WINTER_TYPE.get();case "savanna"->SAVANNA_TYPE.get();default->TYPE.get();};}
    private int height(GenerationContext c,int x,int z,Heightmap.Types type){
        if(badlands)return StructureCoverageService.baseHeight(c.chunkGenerator(),x,z,type,c.heightAccessor(),c.randomState());
        return c.chunkGenerator().getBaseHeight(x,z,type,c.heightAccessor(),c.randomState());
    }
    private int height(GenerationContext c,int x,int z){return height(c,x,z,Heightmap.Types.OCEAN_FLOOR_WG);}
    private static final int[][] BADLANDS_OFFSETS={{0,0},{8,0},{0,8},{-8,0},{0,-8},{8,8},{-8,8},{-8,-8},{8,-8},{16,0},{0,16},{-16,0},{0,-16}};
    @Override public Optional<GenerationStub> findGenerationPoint(GenerationContext c){
        int x=c.chunkPos().getMiddleBlockX(),z=c.chunkPos().getMiddleBlockZ();
        long seed=c.random().nextLong();
        if(!badlands)return candidate(c,x,z,seed);
        // Keep the native owning chunk and placement salt. Try only a bounded set
        // of nearby sites on the rough Badlands terrain, with the same seeded plan.
        try(var samples=StructureCoverageService.sampleTerrain(c)){
            for(int[] offset:BADLANDS_OFFSETS){
                var result=candidate(c,x+offset[0],z+offset[1],seed);
                if(result.isPresent())return result;
            }
        }
        return Optional.empty();
    }
    private boolean dryWell(GenerationContext c,int x,int z,int surface){
        // The 5x5 entrance must sit on dry ground, not over a cliff or in a lake.
        for(int dx=-2;dx<=2;dx+=2)for(int dz=-2;dz<=2;dz+=2){
            int ground=height(c,x+dx,z+dz);
            if(Math.abs(ground-surface)>1||height(c,x+dx,z+dz,Heightmap.Types.WORLD_SURFACE_WG)!=ground)return false;
        }
        return true;
    }
    private Optional<GenerationStub> candidate(GenerationContext c,int x,int z,long seed){
        for(int count=4;count>=3;count--){
            DungeonPlan p=DungeonPlan.create(seed,count,DungeonPlan.VERSION,region);var entry=p.entrance();
            int wx=x+entry.x(),wz=z+entry.z(),surface=height(c,wx,wz);
            var biome=c.biomeSource().getNoiseBiome(wx>>2,surface>>2,wz>>2,c.randomState().sampler());
            if(!biomes().contains(biome))return Optional.empty();
            int water=height(c,wx,wz,Heightmap.Types.WORLD_SURFACE_WG);
            if(water!=surface||badlands&&!dryWell(c,wx,wz,surface))return Optional.empty();
            int low=surface;
            for(var b:p.boxes)if(b.floor()==0){
                for(int dx=b.x0();dx<=b.x1();dx+=8)for(int dz=b.z0();dz<=b.z1();dz+=8)low=Math.min(low,height(c,x+dx,z+dz));
                // Include the far edges that an eight-block grid may miss.
                if(badlands){
                    for(int dx=b.x0();dx<=b.x1();dx+=8)low=Math.min(low,height(c,x+dx,z+b.z1()));
                    for(int dz=b.z0();dz<=b.z1();dz+=8)low=Math.min(low,height(c,x+b.x1(),z+dz));
                    low=Math.min(low,height(c,x+b.x1(),z+b.z1()));
                }
            }
            int y;try{y=p.anchorY(low,c.heightAccessor().getMinBuildHeight(),c.heightAccessor().getMaxBuildHeight());}catch(IllegalArgumentException invalid){continue;}
            if(y>=low||surface+4>=c.heightAccessor().getMaxBuildHeight())continue;
            BlockPos origin=new BlockPos(x,y,z),well=new BlockPos(wx,surface,wz);
            DungeonPiece piece=new DungeonPiece(p,origin,surface-y,badlands);
            if(!StructureCoverageService.referencesFit(c.chunkPos(),List.of(piece)))continue;
            if(!StructureCandidates.clear(c,c.chunkPos(),id->id!=null&&!id.getPath().equals("basilisk_temple")&&(StructureCandidates.vanilla(id,"village","desert_pyramid","pillager_outpost")||id.getNamespace().equals("slavicmyths")&&!id.getPath().equals("badlands_mountain_mine")&&!id.getPath().equals(region+"_trial_dungeon"))?8:0))return Optional.empty();
            return Optional.of(new GenerationStub(well,b->b.addPiece(piece)));
        }
        return Optional.empty();
    }
}
