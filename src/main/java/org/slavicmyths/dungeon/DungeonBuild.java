package org.slavicmyths.dungeon;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.slavicmyths.badlands.light.BadlandsLights;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;

/** Bounded server-thread placement. Shells first, interior carve second, fixtures last. */
@EventBusSubscriber(modid="slavicmyths")
public final class DungeonBuild {
    private record Palette(BlockState wall,BlockState floor,BlockState trim,BlockState column,BlockState stairs,BlockState cracked,BlockState accent,BlockState mosaic) {}
    private static final Palette DESERT=new Palette(Blocks.SANDSTONE.defaultBlockState(),Blocks.SMOOTH_SANDSTONE.defaultBlockState(),Blocks.CHISELED_SANDSTONE.defaultBlockState(),Blocks.CUT_SANDSTONE.defaultBlockState(),Blocks.SMOOTH_SANDSTONE_STAIRS.defaultBlockState(),Blocks.SANDSTONE.defaultBlockState(),Blocks.CHISELED_SANDSTONE.defaultBlockState(),Blocks.SMOOTH_SANDSTONE.defaultBlockState());
    private static BlockState regional(String id){return org.slavicmyths.badlands.BadlandsBlocks.get(id).defaultBlockState();}
    private static Palette palette(boolean badlands){return badlands?new Palette(regional("terracotta_bricks"),regional("polished_terracotta"),regional("carved_terracotta"),regional("terracotta_pillar"),regional("polished_terracotta_stairs"),regional("cracked_terracotta_bricks"),regional("copper_inlaid_stone"),regional("terracotta_mosaic")):DESERT;}
    private static Palette palette(String region){return switch(region){
        case "badlands"->palette(true);
        case "winter"->new Palette(Blocks.STONE_BRICKS.defaultBlockState(),Blocks.POLISHED_ANDESITE.defaultBlockState(),Blocks.CHISELED_STONE_BRICKS.defaultBlockState(),Blocks.BLUE_ICE.defaultBlockState(),Blocks.STONE_BRICK_STAIRS.defaultBlockState(),Blocks.CRACKED_STONE_BRICKS.defaultBlockState(),Blocks.BLUE_ICE.defaultBlockState(),Blocks.POLISHED_DIORITE.defaultBlockState());
        case "savanna"->new Palette(Blocks.STONE_BRICKS.defaultBlockState(),Blocks.ACACIA_PLANKS.defaultBlockState(),Blocks.CHISELED_STONE_BRICKS.defaultBlockState(),Blocks.STRIPPED_ACACIA_LOG.defaultBlockState(),Blocks.ACACIA_STAIRS.defaultBlockState(),Blocks.MOSSY_STONE_BRICKS.defaultBlockState(),Blocks.ACACIA_WOOD.defaultBlockState(),Blocks.POLISHED_ANDESITE.defaultBlockState());
        default->DESERT;
    };}
    private static final Map<ServerLevel,Job> JOBS=new IdentityHashMap<>();
    private static final int BUDGET=4096;
    private record Layer(DungeonPlan.Box box,int pass,boolean legacy){Layer(DungeonPlan.Box box,int pass){this(box,pass,false);}}
    private static boolean roomShell(DungeonPlan.Box box){return box.kind()!=DungeonPlan.Kind.SHAFT&&box.kind()!=DungeonPlan.Kind.STAIR_DESCENT&&box.kind()!=DungeonPlan.Kind.POOL;}
    private static List<Layer> layers(DungeonPlan plan,int wellY){
        List<Layer> layers=new ArrayList<>();
        for(var box:plan.boxes)if(roomShell(box))layers.add(new Layer(box,0));
        for(var box:plan.boxes)if(roomShell(box))layers.add(new Layer(box,1));
        for(var box:plan.boxes)if(roomShell(box)&&box.kind()!=DungeonPlan.Kind.CORRIDOR)layers.add(new Layer(box,2,plan.version==1));
        for(var box:plan.boxes)if(box.kind()==DungeonPlan.Kind.SHAFT)layers.add(new Layer(box,3));
        // Finish every basin liner before placing any water, including in superflat air.
        for(var box:plan.boxes)if(box.kind()==DungeonPlan.Kind.POOL)layers.add(new Layer(box,5));
        for(var box:plan.boxes)if(box.kind()==DungeonPlan.Kind.POOL)layers.add(new Layer(box,7));
        for(var box:plan.boxes)if(box.kind()==DungeonPlan.Kind.STAIR_DESCENT)layers.add(new Layer(box,6));
        var entry=plan.entrance();
        layers.add(new Layer(new DungeonPlan.Box(entry.x()-2,1,entry.z()-2,entry.x()+2,wellY-2,entry.z()+2,DungeonPlan.Kind.SHAFT,0),3));
        layers.add(new Layer(new DungeonPlan.Box(entry.x()-2,wellY-1,entry.z()-2,entry.x()+2,wellY+4,entry.z()+2,DungeonPlan.Kind.WELL,0),4));
        return layers;
    }
    static BoundingBox bounds(DungeonPlan plan,BlockPos origin,int wellY){
        List<Layer> layers=layers(plan,wellY);var b=layers.getFirst().box;
        BoundingBox result=new BoundingBox(origin.getX()+b.x0(),origin.getY()+b.y0(),origin.getZ()+b.z0(),origin.getX()+b.x1(),origin.getY()+b.y1(),origin.getZ()+b.z1());
        for(var layer:layers){b=layer.box;result.encapsulate(new BoundingBox(origin.getX()+b.x0(),origin.getY()+b.y0(),origin.getZ()+b.z0(),origin.getX()+b.x1(),origin.getY()+b.y1(),origin.getZ()+b.z1()));}
        return result;
    }
    static void render(WorldGenLevel world,BlockPos origin,DungeonPlan plan,int wellY,BoundingBox clip,boolean badlands){
        Palette materials=palette(plan.region);
        for(var layer:layers(plan,wellY)){
            var b=layer.box;
            for(int y=Math.max(b.y0(),clip.minY()-origin.getY());y<=Math.min(b.y1(),clip.maxY()-origin.getY());y++)
                for(int z=Math.max(b.z0(),clip.minZ()-origin.getZ());z<=Math.min(b.z1(),clip.maxZ()-origin.getZ());z++)
                    for(int x=Math.max(b.x0(),clip.minX()-origin.getX());x<=Math.min(b.x1(),clip.maxX()-origin.getX());x++){
                        BlockState state=stateAt(layer,x,y,z,materials,badlands);
                        if(state!=null)world.setBlock(origin.offset(x,y,z),state,Block.UPDATE_CLIENTS);
                    }
        }
    }
    private static final class Job{
        final ServerLevel world;final BlockPos origin;final DungeonPlan plan;final List<Layer> layers;final java.util.function.IntConsumer onComplete;final boolean badlands;final Palette materials;
        int index,x,y,z;
        Job(ServerLevel world,BlockPos origin,DungeonPlan plan,int wellY,java.util.function.IntConsumer onComplete,boolean badlands){
            this.badlands=badlands;this.materials=palette(plan.region);
            this.world=world;this.origin=origin;this.plan=plan;this.layers=layers(plan,wellY);this.onComplete=onComplete;reset();
        }
        void reset(){if(index>=layers.size())return;var b=layers.get(index).box;x=b.x0();y=b.y0();z=b.z0();}
        boolean step(){
            if(index>=layers.size())return false;
            var l=layers.get(index);var b=l.box;
            BlockState state=stateAt(l,x,y,z,materials,badlands);
            if(state!=null)world.setBlock(origin.offset(x,y,z),state,Block.UPDATE_CLIENTS);
            if(++x>b.x1()){x=b.x0();if(++z>b.z1()){z=b.z0();if(++y>b.y1()){index++;reset();}}}
            return true;
        }
    }
    // Package-private probe for headless regional regression tests.
    static BlockState sample(DungeonPlan.Box box,int pass,int x,int y,int z,boolean badlands){return stateAt(new Layer(box,pass),x,y,z,palette(badlands),badlands);}
    static BlockState sample(DungeonPlan.Box box,int pass,int x,int y,int z,String region){return stateAt(new Layer(box,pass),x,y,z,palette(region),region.equals("badlands"));}
    private static BlockState coal(){return BadlandsLights.GLOWING_COAL.get().defaultBlockState();}
    private static BlockState sun(){return BadlandsLights.SUN_HEART.get().defaultBlockState();}
    private static boolean arena(DungeonPlan.Kind k){return k==DungeonPlan.Kind.BOSS||k==DungeonPlan.Kind.DOUBLE||k==DungeonPlan.Kind.TRIAL;}
    private static BlockState stateAt(Layer l,int x,int y,int z,Palette materials,boolean badlands){
        var b=l.box;
            boolean border=x==b.x0()||x==b.x1()||z==b.z0()||z==b.z1();
            boolean interior=!border&&y>b.y0()&&y<b.y1();
            BlockState state=null;
            if(l.pass==0){
                // Regional lights are flush with floors and walls. Desert states are unchanged.
                if(y==b.y0())state=badlands&&b.kind()!=DungeonPlan.Kind.CORRIDOR&&Math.floorMod(x-b.x0(),6)==3&&Math.floorMod(z-b.z0(),6)==3?materials.mosaic:materials.floor;
                if(badlands&&y==b.y0()&&!border){
                    int dx=x-b.x0(),dz=z-b.z0(),width=b.x1()-b.x0(),depth=b.z1()-b.z0();
                    if(b.kind()==DungeonPlan.Kind.CORRIDOR){
                        boolean alongX=width>=depth;
                        if((alongX?dz==depth/2:dx==width/2)&&Math.floorMod(alongX?x:z,6)==0)state=coal();
                    }else if(Math.floorMod(dx,6)==1&&Math.floorMod(dz,6)==1)
                        state=arena(b.kind())?sun():coal();
                }
                else if(y==b.y1()||border&&y!=b.y0()){state=(y-b.y0())%5==0?materials.trim:materials.wall;
                    if(badlands&&border&&(y-b.y0())%5==2&&Math.floorMod(x*31+z*17+y*13,23)==0)state=materials.cracked;
                }
            }
            if(l.pass==1&&interior)state=Blocks.AIR.defaultBlockState();
            if(l.pass==2&&interior){
                int dx=x-b.x0(),dz=z-b.z0(),height=y-b.y0();
                int w=b.x1()-b.x0(),d=b.z1()-b.z0();
                boolean pillar=(dx==4||dx==w-4)&&(dz==4||dz==d-4);
                if(pillar&&height<=b.y1()-b.y0()-1&&b.kind()!=DungeonPlan.Kind.SECRET)state=height==1||y==b.y1()-1?(badlands?materials.accent:materials.trim):materials.column;
                if(l.legacy&&height==1&&b.kind()==DungeonPlan.Kind.FLOODED&&dx>=w/2-2&&dx<=w/2+2&&dz>=4&&dz<=d-4)state=Blocks.WATER.defaultBlockState();
                if(height==2&&((dx==3&&dz==3)||(dx==w-3&&dz==d-3)))state=badlands?BadlandsLights.FIRE_TORCH.get().defaultBlockState():Blocks.SOUL_LANTERN.defaultBlockState();
                if(height==1&&((dx==3&&dz==3)||(dx==w-3&&dz==d-3)))state=badlands?coal():materials.trim;
            }
            if(l.pass==3){
                // Sealed shaft; open the lower landing, and seal the upper boss gate.
                boolean lowerDoor=z==b.z1()&&x>b.x0()&&x<b.x1()&&y<b.y0()+3;
                if(b.floor()>0&&y==b.y1())state=materials.floor;
                else if(border&&!lowerDoor)state=badlands&&x==b.x1()&&z==(b.z0()+b.z1())/2&&Math.floorMod(y-b.y0(),5)==2?coal():materials.wall;
                else if(z==b.z0()+1&&x==b.x0()+2)state=ladder();
                else state=Blocks.AIR.defaultBlockState();
            }

        if(l.pass==4){
            int dx=x-b.x0(),dz=z-b.z0(),h=y-b.y0();
            boolean edge=dx==0||dx==4||dz==0||dz==4;
            if(h==0)state=badlands&&(dx==2&&dz==2||Math.abs(dx-2)==2&&dz==2)?coal():materials.floor;
            else if(h==1)state=edge?materials.trim:Blocks.WATER.defaultBlockState();
            else if(h==5)state=materials.floor;
            else if((dx==0||dx==4)&&(dz==0||dz==4))state=materials.column;
            else state=Blocks.AIR.defaultBlockState();
        }
        if(l.pass==5){
            boolean water=DungeonPlan.poolWater(b,x,z);
            boolean rim=!water&&(DungeonPlan.poolWater(b,x-1,z)||DungeonPlan.poolWater(b,x+1,z)||DungeonPlan.poolWater(b,x,z-1)||DungeonPlan.poolWater(b,x,z+1));
            if(water)state=y==b.y0()?(badlands&&Math.floorMod(x-b.x0(),5)==2&&Math.floorMod(z-b.z0(),5)==2?coal():materials.floor):Blocks.AIR.defaultBlockState();
            else if(rim)state=materials.column;
        }
        if(l.pass==7&&y>b.y0()&&DungeonPlan.poolWater(b,x,z)){
            state=Blocks.WATER.defaultBlockState();
        }
        if(l.pass==6){
            int u=DungeonPlan.stairU(b,x,z),v=DungeonPlan.stairV(b,x,z);
            int h=DungeonPlan.stairY(b,u);
            if(Math.abs(v)==2){if(y>=h-1&&y<=h+4)state=badlands&&y==h+1&&Math.floorMod(u,4)==2?coal():materials.wall;}
            else if(y==h-1)state=materials.floor;
            else if(y==h){
                if(u>=1&&u<=DungeonPlan.PITCH){
                    Direction facing=DungeonPlan.stairAlongX(b)?(DungeonPlan.stairSign(b)>0?Direction.EAST:Direction.WEST):(DungeonPlan.stairSign(b)>0?Direction.SOUTH:Direction.NORTH);
                    state=materials.stairs.setValue(BlockStateProperties.HORIZONTAL_FACING,facing);
                }else state=materials.floor;
            }else if(y==h+4)state=materials.trim;
            else if(y>h&&y<h+4)state=DungeonPlan.stairGate(b,x,y,z)?gateBars(b):Blocks.AIR.defaultBlockState();
        }
        return state;
    }
    private static BlockState gateBars(DungeonPlan.Box b){
        boolean alongX=DungeonPlan.stairAlongX(b);
        return Blocks.IRON_BARS.defaultBlockState().setValue(BlockStateProperties.NORTH,alongX).setValue(BlockStateProperties.SOUTH,alongX)
            .setValue(BlockStateProperties.EAST,!alongX).setValue(BlockStateProperties.WEST,!alongX);
    }
    static BlockState ladder(){return Blocks.LADDER.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING,Direction.SOUTH);}
    public static boolean start(ServerLevel world,BlockPos origin,DungeonPlan plan,int surface,java.util.function.IntConsumer onComplete){return start(world,origin,plan,surface,onComplete,false);}
    public static boolean start(ServerLevel world,BlockPos origin,DungeonPlan plan,int surface,java.util.function.IntConsumer onComplete,boolean badlands){
        if(JOBS.containsKey(world))return false;
        int wellY=Math.max(surface-origin.getY(),plan.top()+4);
        for(var layer:layers(plan,wellY)){var b=layer.box;
            if(!world.getWorldBorder().isWithinBounds(origin.offset(b.x0(),b.y0(),b.z0()))||
               !world.getWorldBorder().isWithinBounds(origin.offset(b.x1(),b.y1(),b.z1())))return false;
            if(origin.getY()+b.y0()<world.getMinBuildHeight()||origin.getY()+b.y1()>=world.getMaxBuildHeight())return false;
        }
        if(!DungeonRecords.get(world).reserve(origin,plan))return false;
        JOBS.put(world,new Job(world,origin,plan,wellY,onComplete,badlands));return true;
    }
    @SubscribeEvent public static void tick(ServerTickEvent.Post e){
        for(var it=JOBS.entrySet().iterator();it.hasNext();){
            var entry=it.next();if(entry.getKey().getServer()!=e.getServer())continue;
            Job job=entry.getValue();int n=0;while(n++<BUDGET&&job.step()){}
            if(job.index>=job.layers.size()){
                DungeonRecords records=DungeonRecords.get(job.world);
                records.complete(job.origin);
                it.remove();
                int spawned=records.spawnManualGuardians(job.world,job.origin);
                job.onComplete.accept(spawned);
            }
        }
    }
    @SubscribeEvent public static void stopped(ServerStoppedEvent e){JOBS.entrySet().removeIf(x->x.getKey().getServer()==e.getServer());}
    private DungeonBuild(){}
}
