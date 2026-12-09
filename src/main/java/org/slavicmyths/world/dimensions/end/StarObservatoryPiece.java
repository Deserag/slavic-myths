package org.slavicmyths.world.dimensions.end;

import java.util.EnumMap;
import java.util.Locale;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.*;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;

/** Chunk-clipped renderer. Prototype palette; no replacement of non-air or neighboring chunk writes. */
public final class StarObservatoryPiece extends StructurePiece {
    private final BlockPos origin;
    private final long seed;
    private final StarObservatoryPlan plan;
    public StarObservatoryPiece(BlockPos origin,long seed){
        super(StarObservatoryStructure.PIECE.get(),0,new BoundingBox(
            origin.getX()-StarObservatoryPlan.RADIUS,origin.getY()+StarObservatoryPlan.BOTTOM,origin.getZ()-StarObservatoryPlan.RADIUS,
            origin.getX()+StarObservatoryPlan.RADIUS,origin.getY()+StarObservatoryPlan.TOP,origin.getZ()+StarObservatoryPlan.RADIUS));
        this.origin=origin;this.seed=seed;this.plan=new StarObservatoryPlan(seed);
    }
    public StarObservatoryPiece(CompoundTag tag){
        super(StarObservatoryStructure.PIECE.get(),tag);
        origin=BlockPos.of(tag.getLong("Origin"));seed=tag.getLong("Seed");plan=new StarObservatoryPlan(seed);
    }
    @Override protected void addAdditionalSaveData(StructurePieceSerializationContext context,CompoundTag tag){
        tag.putLong("Origin",origin.asLong());tag.putLong("Seed",seed);tag.putInt("PlanVersion",plan.version());
    }
    private BlockState state(StarObservatoryPlan.Material m){
        return switch(m){
            case LAND -> Blocks.END_STONE.defaultBlockState();
            case ROCK -> DeepIslandBlocks.SLATE.get().defaultBlockState();
            case VEIN -> DeepIslandBlocks.MINERAL.get().defaultBlockState();
            case BRICK -> Blocks.END_STONE_BRICKS.defaultBlockState();
            case PURPLE -> Blocks.PURPUR_BLOCK.defaultBlockState();
            case BRASS -> Blocks.YELLOW_TERRACOTTA.defaultBlockState(); // replace with approved non-precious construction brass
            case GLASS -> LighthouseBlocks.LUMINOUS_GLASS.get().defaultBlockState();
            case GLOW -> LighthouseBlocks.LUMINOUS_STONE.get().defaultBlockState();
            case WOOD -> Blocks.DARK_OAK_PLANKS.defaultBlockState();
            case BOOKS -> Blocks.BOOKSHELF.defaultBlockState();
            case CHEST -> Blocks.CHEST.defaultBlockState();
            case DEVICE -> LighthouseBlocks.RUNIC_BLOCK.get().defaultBlockState(); // reserved puzzle anchor, not active yet
            case GATE -> Blocks.IRON_BLOCK.defaultBlockState(); // reserved gate, not active yet
            case LADDER -> Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING,Direction.EAST);
        };
    }
    @Override public void postProcess(WorldGenLevel world,StructureManager manager,ChunkGenerator generator,
                                     RandomSource random,BoundingBox clip,ChunkPos chunk,BlockPos pivot){
        if(!world.getLevel().dimension().equals(Level.END))return;
        var bounds=getBoundingBox();var p=new BlockPos.MutableBlockPos();
        var palette=new EnumMap<StarObservatoryPlan.Material,BlockState>(StarObservatoryPlan.Material.class);
        for(var m:StarObservatoryPlan.Material.values())palette.put(m,state(m));
        int lo=Math.max(Math.max(bounds.minY(),clip.minY()),world.getMinBuildHeight());
        int hi=Math.min(Math.min(bounds.maxY(),clip.maxY()),world.getMaxBuildHeight()-1);
        for(int x=Math.max(bounds.minX(),clip.minX());x<=Math.min(bounds.maxX(),clip.maxX());x++)
            for(int z=Math.max(bounds.minZ(),clip.minZ());z<=Math.min(bounds.maxZ(),clip.maxZ());z++){
                var column=plan.column(x-origin.getX(),z-origin.getZ());
                if(column.r()>StarObservatoryPlan.RADIUS)continue;
                for(int y=lo;y<=hi;y++){
                    var m=plan.material(column,y-origin.getY());
                    if(m==null)continue;
                    p.set(x,y,z);
                    if(!world.ensureCanWrite(p)||!world.getBlockState(p).isAir())continue;
                    if(!world.setBlock(p,palette.get(m),2))continue;
                    if(m==StarObservatoryPlan.Material.CHEST&&world.getBlockEntity(p) instanceof ChestBlockEntity chest){
                        for(var cache:StarObservatoryPlan.CACHES){
                            var at=cache.position();
                            if(at.x()!=column.x()||at.z()!=column.z()||at.y()!=y-origin.getY())continue;
                            String table="chests/star_observatory/"+cache.loot().name().toLowerCase(Locale.ROOT);
                            chest.setLootTable(ResourceKey.create(Registries.LOOT_TABLE,ResourceLocation.fromNamespaceAndPath("slavicmyths",table)),seed^p.asLong());
                            break;
                        }
                    }
                    if(m==StarObservatoryPlan.Material.LADDER)world.getChunk(p).markPosForPostprocessing(p.immutable());
                }
            }
    }
}
