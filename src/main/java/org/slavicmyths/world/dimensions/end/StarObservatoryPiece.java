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
            case PURPLE -> StarObservatoryBlocks.PURPLE.get().defaultBlockState();
            case BRASS -> StarObservatoryBlocks.BRASS.get().defaultBlockState();
            case GLASS -> LighthouseBlocks.LUMINOUS_GLASS.get().defaultBlockState();
            case GLOW -> LighthouseBlocks.LUMINOUS_STONE.get().defaultBlockState();
            case WOOD -> Blocks.DARK_OAK_PLANKS.defaultBlockState();
            case BOOKS -> Blocks.BOOKSHELF.defaultBlockState();
            case CHEST -> Blocks.CHEST.defaultBlockState();
            case DEVICE, LOCK -> StarObservatoryBlocks.PROJECTOR.get().defaultBlockState();
            case GATE -> StarObservatoryBlocks.GATE.get().defaultBlockState();
            case COLUMN -> StarObservatoryBlocks.COLUMN.get().defaultBlockState();
            case TILE -> StarObservatoryBlocks.TILE.get().defaultBlockState();
            case DESK -> Blocks.DARK_OAK_SLAB.defaultBlockState();
            case LANTERN -> LighthouseBlocks.LANTERN.get().defaultBlockState();
            case FENCE -> StarObservatoryBlocks.BRASS_FENCE.get().defaultBlockState();
            case CYAN_GLASS -> StarObservatoryBlocks.CYAN_GLASS.get().defaultBlockState();
            case TRUNK -> CelestialGroveBlocks.LOG.get().defaultBlockState();
            case LEAVES -> CelestialGroveBlocks.SPIRE_LEAVES.get().defaultBlockState().setValue(net.minecraft.world.level.block.LeavesBlock.PERSISTENT,true);
            case LADDER -> Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING,Direction.EAST);
        };
    }
    public StarObservatoryPlan.Column manualColumn(int x,int z){return plan.column(x-origin.getX(),z-origin.getZ());}
    public boolean manualAffects(StarObservatoryPlan.Column c,int y){
        int dy=y-origin.getY(),x=c.x(),z=c.z();double r=c.r();
        if(plan.material(c,dy)!=null)return true;
        if(Math.hypot(x-63,z)<=20&&dy>=25&&dy<=34)return true;
        if(r<=35&&dy>=49&&dy<=141)return true;
        if(x>=-83&&x<=-50&&z>=19&&z<=43&&dy>=11&&dy<=44)return true;
        if(z>=30&&z<=104&&Math.abs(x)<=7){int h=48-Math.min(38,Math.max(0,z-33));if(dy>h&&dy<=Math.max(h+(z<=43?8:5),z<=41?50:Integer.MIN_VALUE))return true;}
        if(x>=34&&x<=58&&Math.abs(z)<=4&&dy>82-x&&dy<=87-x)return true;
        if(x>=-8&&x<=8&&z>=5&&z<=16&&dy>=-11&&dy<=-5)return true;
        if(x>=-23&&x<=-19&&z>=-11&&z<=-8&&dy>=-11&&dy<=48)return true;
        return dy>=-11&&dy<=-8&&((x>=-22&&x<=3&&z>=-10&&z<=-8)||(x>=-2&&x<=3&&z>=-10&&z<=4));
    }
    public BlockState manualState(StarObservatoryPlan.Column c,int y){
        var m=plan.material(c,y-origin.getY());return m==null?Blocks.AIR.defaultBlockState():state(m);
    }
    public void manualInitialize(net.minecraft.server.level.ServerLevel world,BlockPos pos){
        var c=manualColumn(pos.getX(),pos.getZ());int y=pos.getY()-origin.getY();
        var m=plan.material(c,y);if(m==null)return;
        if(m==StarObservatoryPlan.Material.CHEST&&world.getBlockEntity(pos) instanceof ChestBlockEntity chest){
            for(var cache:StarObservatoryPlan.CACHES){var at=cache.position();if(at.x()==c.x()&&at.z()==c.z()&&at.y()==y){
                chest.setLootTable(ResourceKey.create(Registries.LOOT_TABLE,ResourceLocation.fromNamespaceAndPath("slavicmyths","chests/star_observatory/"+cache.loot().name().toLowerCase(Locale.ROOT))),seed^pos.asLong());break;}}
        }
        if((m==StarObservatoryPlan.Material.DEVICE||m==StarObservatoryPlan.Material.LOCK)&&world.getBlockEntity(pos) instanceof ObservatoryProjectorBlock.Tile tile){
            int slot=3;for(int i=0;i<StarObservatoryPlan.DEVICES.size();i++){var a=StarObservatoryPlan.DEVICES.get(i);if(a.x()==c.x()&&a.z()==c.z()&&a.y()==y){slot=i;break;}}
            if(slot!=StarObservatoryPlan.RESIDENT_DEVICE)tile.bind(origin,slot);
        }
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
                    if((m==StarObservatoryPlan.Material.DEVICE||m==StarObservatoryPlan.Material.LOCK)&&world.getBlockEntity(p) instanceof ObservatoryProjectorBlock.Tile tile){
                        int slot=3;
                        if(m==StarObservatoryPlan.Material.DEVICE){
                            for(int i=0;i<StarObservatoryPlan.DEVICES.size();i++){
                                var a=StarObservatoryPlan.DEVICES.get(i);
                                if(a.x()==column.x()&&a.z()==column.z()&&a.y()==y-origin.getY()){slot=i;break;}
                            }
                        }
                        tile.bind(origin,slot);
                    }
                    if(m==StarObservatoryPlan.Material.LADDER||m==StarObservatoryPlan.Material.FENCE||m==StarObservatoryPlan.Material.LANTERN)world.getChunk(p).markPosForPostprocessing(p.immutable());
                }
            }
    }
}
