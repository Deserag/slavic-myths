package org.slavicmyths.marine.cursedship;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.SlabType;
import org.slavicmyths.ships.*;

/** Deterministic encounter-only flagship palette, shared by renderer and physics. */
public final class CursedShipHull {
    private static final ShipBuildConfiguration CONFIG = ShipBuildConfiguration.initial(ShipSectionPlan.ShipClass.LARGEST)
            .resize(0,0).withDecks(1).withSail(0,2).withSail(1,3).withSail(2,3).withSail(3,2)
            .withWood("minecraft:dark_oak_planks")
            .withSails(new ShipSailAppearance(DyeColor.GRAY.getId(),0,List.of()));

    private static final BlockState WOOD=Blocks.DARK_OAK_PLANKS.defaultBlockState();
    private static final BlockState LOG=Blocks.STRIPPED_DARK_OAK_LOG.defaultBlockState();
    private static final BlockState STONE=Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState();
    private static final BlockState CRACKED=Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS.defaultBlockState();
    private static final BlockState BONE=Blocks.BONE_BLOCK.defaultBlockState();
    private static final BlockState SOUL=Blocks.SOUL_LANTERN.defaultBlockState();
    private static final BlockState DARK=Blocks.DARK_PRISMARINE.defaultBlockState();
    private static final BlockState CHAIN=Blocks.CHAIN.defaultBlockState();
    private static final BlockState HANGING=SOUL.setValue(LanternBlock.HANGING,true);
    public static ShipBuildConfiguration configuration(){return CONFIG;}
    private static volatile Map<BlockPos,BlockState> prepared;
    /** Immutable encounter blueprint; each moving vessel still receives its own mutable copy. */
    public static Map<BlockPos,BlockState> preparedPalette(){
        var result=prepared;if(result!=null)return result;
        synchronized(CursedShipHull.class){
            if(prepared==null)prepared=java.util.Collections.unmodifiableMap(decorate(CONFIG,ShipModularBlockHull.localMotionPalette(CONFIG,new net.minecraft.nbt.ListTag())));
            return prepared;
        }
    }

    public static Map<BlockPos,BlockState> decorate(ShipBuildConfiguration config,Map<BlockPos,BlockState> source){
        var out=new LinkedHashMap<>(source);
        if(config.shipClass()!=ShipSectionPlan.ShipClass.LARGEST)return out;
        var plan=config.structure();
        var layout=ShipHullVoxelLayout.generate(plan);
        int end=config.length()/2,rear=-end+4;
        for(var e:source.entrySet()){
            BlockPos p=e.getKey();BlockState s=e.getValue();
            int x=p.getX(),y=p.getY(),z=p.getZ(),beam=ShipHullVoxelLayout.halfBeam(plan,z);
            var part=layout.get(new ShipHullVoxelLayout.Cell(x,y,z));
            if(s.getBlock() instanceof LanternBlock)out.put(p,SOUL.setValue(LanternBlock.HANGING,s.getValue(LanternBlock.HANGING)));
            else if(s.getBlock() instanceof FenceBlock)out.put(p,WOOD);
            else if(s.is(Blocks.GLASS))out.put(p,Blocks.CYAN_STAINED_GLASS.defaultBlockState());
            else if(s.getBlock() instanceof DoorBlock)out.remove(p);
            else if(part==ShipHullVoxelLayout.Part.HULL && beam>0 && Math.abs(x)>=beam-1 && y>=2 && y<=11){
                if(y<=3)out.put(p,Math.floorMod(x+z*3+y,7)==0?STONE:DARK);
                else if(y==5||y==9||y==11)out.put(p,Math.floorMod(z,7)==0?CRACKED:STONE);
                else if(Math.floorMod(z,7)==0)out.put(p,LOG);
            }else if(part==ShipHullVoxelLayout.Part.MAST && (y==12||y==15||y==19||y==24))
                out.put(p,STONE);
            else if(part==ShipHullVoxelLayout.Part.CABIN_WALL && (y==12||y==15))
                out.put(p,STONE);
            else if(part==ShipHullVoxelLayout.Part.TRIM)out.put(p,STONE);
        }

        // Repeating blackstone pilasters, bone ribs and soul lanterns along the outside.
        for(int z=-end+9;z<=end-10;z++){
            int beam=ShipHullVoxelLayout.halfBeam(plan,z);
            if(beam<5)continue;
            for(int sign:new int[]{-1,1}){
                int x=sign*beam;
                boolean boarding=Math.abs(z)==8;
                // Solid low bulwarks instead of disconnected fences, with a
                // continuous dark rim and a deliberately uneven upper edge.
                if(!boarding && source.containsKey(new BlockPos(x,11,z))){
                    put(out,x,12,z,Math.floorMod(z,7)==0?STONE:WOOD);
                }
                if(Math.floorMod(z,7)==0 && !boarding){
                    for(int y=4;y<=11;y++)if(source.containsKey(new BlockPos(x,y,z)))
                        put(out,x+sign,y,z,y==5||y==9||y==11?STONE:LOG);
                    if(source.containsKey(new BlockPos(x,11,z))){
                        put(out,x,12,z,STONE);
                        put(out,x,13,z,SOUL);
                    }
                    if(Math.floorMod(z,14)==0){
                        // Side-facing skull relief, three blocks across, bolted
                        // to the bulwark. Dark sockets use real blackstone.
                        for(int dz=-1;dz<=1;dz++)if(source.containsKey(new BlockPos(x,11,z+dz))){
                            put(out,x+sign,12,z+dz,BONE);
                            out.put(new BlockPos(x+sign,11,z+dz),dz==0?BONE:Blocks.BLACKSTONE.defaultBlockState());
                        }
                        out.put(new BlockPos(x+sign,10,z),BONE);
                    }
                    // Stepped ivory ribs lean outward at the bottom, flush at the top.
                    if(source.containsKey(new BlockPos(x,3,z))){
                        // Replace the outer rib trim, not the structural shell.
                        out.put(new BlockPos(x+sign,3,z),BONE);
                        out.put(new BlockPos(x+sign,4,z),BONE);
                        out.put(new BlockPos(x+sign,5,z),BONE);
                        out.put(new BlockPos(x+sign,6,z),BONE);
                        put(out,x+2*sign,3,z,BONE);
                        put(out,x+2*sign,4,z,BONE);
                    }
                }
                if(Math.floorMod(z,9)==3&&!boarding){
                    var vine=Blocks.VINE.defaultBlockState().setValue(sign>0?VineBlock.WEST:VineBlock.EAST,true);
                    for(int y=4;y<=8;y++)if(source.containsKey(new BlockPos(x,y,z)))put(out,x+sign,y,z,vine);
                }
                if(boarding){
                    // Outside ladder has a real backing and unobstructed upper landing.
                    for(int y=1;y<=11;y++){
                        BlockPos backing=new BlockPos(x,y,z);
                        if(!out.containsKey(backing))out.put(backing,WOOD);
                        out.put(new BlockPos(x+sign,y,z),Blocks.LADDER.defaultBlockState()
                                .setValue(LadderBlock.FACING,sign>0?Direction.EAST:Direction.WEST));
                    }
                    for(int lane=0;lane<=1;lane++)
                        for(int y=12;y<=13;y++)out.remove(new BlockPos(x-sign*lane,y,z));
                }
            }
        }

        // Block-built skull figurehead mounted on the existing rising stem.
        // Five-wide face: eyes, nose, jaw and separated teeth.
        String[] face={" BBB ","BBBBB","BLBLB","BBBBB"," BDB "," B B "};
        int faceZ=end+15;
        for(int row=0;row<face.length;row++)for(int col=0;col<5;col++){
            char ch=face[row].charAt(col);int x=col-2,y=21-row;
            if(ch==' ')continue;
            out.put(new BlockPos(x,y,faceZ),ch=='L'?SOUL:ch=='D'?Blocks.BLACKSTONE.defaultBlockState():BONE);
            if(ch=='B')put(out,x,y,faceZ-1,BONE);
        }
        for(int sign:new int[]{-1,1})for(int i=0;i<5;i++){
            int z=end+10-i,y=15-i/2;
            put(out,sign*(2+i/2),y,z,BONE);
            put(out,sign*(2+i/2),y-1,z,BONE);
        }
        // The figurehead is visible from broadside as well as from ahead.
        // Each profile is only one voxel thick and attached to the stem.
        for(int sign:new int[]{-1,1}){
            int x=sign*2;
            String[] profile={" BBB ","BBBBB","BLBBB","BBDBB"," B B "};
            for(int row=0;row<profile.length;row++)for(int col=0;col<5;col++){
                char ch=profile[row].charAt(col);
                if(ch!=' ')out.put(new BlockPos(x,20-row,end+11+col),
                        ch=='L'?SOUL:ch=='D'?Blocks.BLACKSTONE.defaultBlockState():BONE);
            }
        }
        // Crown the stern with an actual supported low stone parapet. Avoid
        // both staircase exit columns on the starboard approach.
        for(int z=rear;z<=rear+15;z++){
            int beam=ShipHullVoxelLayout.halfBeam(plan,z);
            for(int x:new int[]{-beam,beam})
                if(source.containsKey(new BlockPos(x,16,z))&&!(x>0&&z>=rear+13))
                    put(out,x,17,z,STONE);
        }
        for(int x=-5;x<=5;x++)if(source.containsKey(new BlockPos(x,16,rear)))
            put(out,x,17,rear,STONE);
        int tip=end+18;
        if(source.containsKey(new BlockPos(0,13,tip))){
            put(out,0,12,tip,CHAIN);put(out,0,11,tip,CHAIN);put(out,0,10,tip,HANGING);
        }
        // Masts use the same four stations as the frigate rig. Strong collar,
        // solid crow's nest, lanterns at both yard tips and short black pennants.
        for(int i=0;i<plan.mastPositions().size();i++){
            int z=plan.mastPositions().get(i),tier=plan.sailTiers().get(i);
            boolean central=i==1||i==2;
            int span=(central?8:6)+tier-1,head=Math.min(46,(central?43:40)+(tier-1)*2);
            for(int x=-2;x<=2;x++)for(int dz=-2;dz<=2;dz++)
                if(Math.abs(x)==2||Math.abs(dz)==2)put(out,x,head-2,z+dz,STONE);
            for(int x=-1;x<=1;x++)for(int dz=-1;dz<=1;dz++)put(out,x,head-2,z+dz,WOOD);
            for(int x:new int[]{-2,2})put(out,x,head-1,z,SOUL);
            put(out,0,head+1,z,LOG);
            put(out,0,head+2,z,Blocks.BLACK_WOOL.defaultBlockState());
            for(int j=1;j<=3;j++)put(out,0,head+2,z-j,Blocks.BLACK_WOOL.defaultBlockState());
            put(out,0,head+1,z-1,Blocks.GRAY_WOOL.defaultBlockState());
            for(int side:new int[]{-1,1}){
                put(out,side*span,38,z,CHAIN);put(out,side*span,37,z,HANGING);
            }
        }

        furnish(out,layout,end,rear);
        return out;
    }

    private static void furnish(Map<BlockPos,BlockState> out,Map<ShipHullVoxelLayout.Cell,ShipHullVoxelLayout.Part> layout,int end,int rear){
        // Keep the entire port stair lane and a broad central combat corridor open.
        // Upper weather deck: cargo stacks and low workstations at the edges.
        for(int z=-end+19;z<=end-13;z+=9){
            prop(out,layout,6,12,z,Blocks.BARREL.defaultBlockState());
            prop(out,layout,-6,12,z,Blocks.CHEST.defaultBlockState());
            if(clear(out,layout,7,12,z+1))put(out,7,12,z+1,Blocks.CRAFTING_TABLE.defaultBlockState());
        }
        // Captain's cabin, on the weather deck under the existing quarterdeck roof.
        table(out,layout,2,12,rear+7);
        chair(out,layout,2,12,rear+9,Direction.NORTH);
        prop(out,layout,3,12,rear+5,Blocks.BOOKSHELF.defaultBlockState());
        prop(out,layout,3,12,rear+6,Blocks.BOOKSHELF.defaultBlockState());
        prop(out,layout,3,12,rear+11,Blocks.CHEST.defaultBlockState());
        for(int x=0;x<=2;x++)for(int z=rear+5;z<=rear+6;z++)
            prop(out,layout,x,12,z,Blocks.RED_CARPET.defaultBlockState());
        // Raised stern command area, no additions in the wheel or stair landing.
        prop(out,layout,3,17,rear+9,Blocks.BARREL.defaultBlockState());
        prop(out,layout,4,17,rear+9,SOUL);

        // Enclosed gun deck: sleeping quarters aft, dining and storage midship.
        for(int z=-end+13;z<=-end+25;z+=4){
            bed(out,layout,5,7,z);
            prop(out,layout,7,7,z,Blocks.BARREL.defaultBlockState());
            prop(out,layout,-6,7,z,Blocks.CHEST.defaultBlockState());
        }
        for(int z=-8;z<=8;z+=8){
            table(out,layout,5,7,z);
            chair(out,layout,5,7,z-2,Direction.SOUTH);
            chair(out,layout,5,7,z+2,Direction.NORTH);
            prop(out,layout,-6,7,z,Blocks.BARREL.defaultBlockState());
        }
        // Forward shrine: bone arch framing a soul-lit blackstone altar.
        int shrine=end-15;
        if(clear(out,layout,0,7,shrine)){
            put(out,0,7,shrine,STONE);put(out,0,8,shrine,SOUL);
            for(int side:new int[]{-1,1}){
                if(clear(out,layout,side*3,7,shrine)){
                    put(out,side*3,7,shrine,BONE);put(out,side*3,8,shrine,BONE);
                    put(out,side*2,9,shrine,BONE);
                    put(out,side,9,shrine,BONE);
                }
            }
        }
        // Hold: stacked supplies, crafting bench and an open longitudinal aisle.
        for(int z=-end+12;z<=end-13;z+=6){
            for(int x:new int[]{-4,4}){
                if(clear(out,layout,x,2,z)){
                    put(out,x,2,z,Blocks.BARREL.defaultBlockState());
                    put(out,x,3,z,Blocks.BARREL.defaultBlockState());
                }
            }
            prop(out,layout,3,2,z+2,Blocks.CHEST.defaultBlockState());
        }
        prop(out,layout,4,2,2,Blocks.CRAFTING_TABLE.defaultBlockState());
    }

    private static boolean clear(Map<BlockPos,BlockState> out,Map<ShipHullVoxelLayout.Cell,ShipHullVoxelLayout.Part> layout,int x,int y,int z){
        var floor=layout.get(new ShipHullVoxelLayout.Cell(x,y-1,z));
        if(floor!=ShipHullVoxelLayout.Part.DECK&&floor!=ShipHullVoxelLayout.Part.BRIDGE&&floor!=ShipHullVoxelLayout.Part.HULL)return false;
        for(int dx=-1;dx<=1;dx++)for(int dz=-1;dz<=1;dz++)for(int dy=-1;dy<=2;dy++)
            if(layout.get(new ShipHullVoxelLayout.Cell(x+dx,y+dy,z+dz))==ShipHullVoxelLayout.Part.STAIR)return false;
        return !out.containsKey(new BlockPos(x,y,z))&&!out.containsKey(new BlockPos(x,y+1,z));
    }
    private static void prop(Map<BlockPos,BlockState> out,Map<ShipHullVoxelLayout.Cell,ShipHullVoxelLayout.Part> layout,int x,int y,int z,BlockState state){
        if(clear(out,layout,x,y,z))put(out,x,y,z,state);
    }
    private static void chair(Map<BlockPos,BlockState> out,Map<ShipHullVoxelLayout.Cell,ShipHullVoxelLayout.Part> layout,int x,int y,int z,Direction dir){
        prop(out,layout,x,y,z,Blocks.DARK_OAK_STAIRS.defaultBlockState().setValue(StairBlock.FACING,dir));
    }
    private static void table(Map<BlockPos,BlockState> out,Map<ShipHullVoxelLayout.Cell,ShipHullVoxelLayout.Part> layout,int x,int y,int z){
        if(!clear(out,layout,x,y,z)||!clear(out,layout,x,y,z+1))return;
        put(out,x,y,z,Blocks.DARK_OAK_FENCE.defaultBlockState());
        put(out,x,y,z+1,Blocks.DARK_OAK_FENCE.defaultBlockState());
        put(out,x,y+1,z,Blocks.DARK_OAK_SLAB.defaultBlockState().setValue(SlabBlock.TYPE,SlabType.BOTTOM));
        put(out,x,y+1,z+1,Blocks.DARK_OAK_SLAB.defaultBlockState().setValue(SlabBlock.TYPE,SlabType.BOTTOM));
    }
    private static void bed(Map<BlockPos,BlockState> out,Map<ShipHullVoxelLayout.Cell,ShipHullVoxelLayout.Part> layout,int x,int y,int z){
        if(!clear(out,layout,x,y,z)||!clear(out,layout,x,y,z+1))return;
        var state=Blocks.CYAN_BED.defaultBlockState().setValue(BedBlock.FACING,Direction.SOUTH);
        put(out,x,y,z,state.setValue(BedBlock.PART,BedPart.FOOT));
        put(out,x,y,z+1,state.setValue(BedBlock.PART,BedPart.HEAD));
    }
    private static void put(Map<BlockPos,BlockState> out,int x,int y,int z,BlockState state){out.putIfAbsent(new BlockPos(x,y,z),state);}
    private CursedShipHull(){}
}
