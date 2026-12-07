package org.slavicmyths.badlands.kingdom;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.server.level.ServerLevel;
import org.slavicmyths.badlands.BadlandsBlocks;
import org.slavicmyths.badlands.light.BadlandsLights;
import org.slavicmyths.badlands.mine.MountainMineBlocks;

import static org.slavicmyths.badlands.kingdom.MalachitePlan.*;

/** Same approved geometry and functional furnishing pass in natural and manual placement. */
public final class MalachiteBuild {
    private static final int FLAGS=Block.UPDATE_CLIENTS|Block.UPDATE_KNOWN_SHAPE;
    private final MalachitePlan plan=MalachitePlan.get();
    private final BlockState[] palette;
    private final Map<Integer,BlockState> additions=new HashMap<>();
    private static final int[][] STAIRS={{89,25,8,18},{112,49,18,29},{85,72,29,40},{94,90,40,52}};
    private static final BlockState stone=Blocks.STONE_BRICKS.defaultBlockState();
    private static final BlockState air=Blocks.AIR.defaultBlockState();
    private static BlockState mod(String name){return BadlandsBlocks.get(name).defaultBlockState();}
    private static BlockState stair(Direction facing){return Blocks.STONE_BRICK_STAIRS.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING,facing);}
    private static BlockState bed(boolean head){return Blocks.GREEN_BED.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING,Direction.SOUTH).setValue(BlockStateProperties.BED_PART,head?BedPart.HEAD:BedPart.FOOT);}
    public MalachiteBuild(){
        palette=new BlockState[]{air,Blocks.RED_TERRACOTTA.defaultBlockState(),Blocks.ORANGE_TERRACOTTA.defaultBlockState(),Blocks.YELLOW_TERRACOTTA.defaultBlockState(),Blocks.WHITE_TERRACOTTA.defaultBlockState(),Blocks.BROWN_TERRACOTTA.defaultBlockState(),Blocks.TERRACOTTA.defaultBlockState(),stone,Blocks.STONE.defaultBlockState(),mod("polished_malachite"),mod("malachite_block"),Blocks.WAXED_OXIDIZED_CUT_COPPER.defaultBlockState(),Blocks.WAXED_COPPER_BLOCK.defaultBlockState(),Blocks.WAXED_CUT_COPPER.defaultBlockState(),Blocks.SMOOTH_SANDSTONE.defaultBlockState(),Blocks.STRIPPED_DARK_OAK_LOG.defaultBlockState(),Blocks.DARK_OAK_PLANKS.defaultBlockState(),Blocks.LANTERN.defaultBlockState(),Blocks.LIME_STAINED_GLASS.defaultBlockState(),Blocks.POLISHED_DEEPSLATE.defaultBlockState(),Blocks.DARK_PRISMARINE.defaultBlockState(),Blocks.ORANGE_STAINED_GLASS.defaultBlockState(),Blocks.DARK_OAK_PLANKS.defaultBlockState(),bed(false),Blocks.DARK_OAK_LOG.defaultBlockState(),stone};
        furnishings();
        lighting();
    }
    private void replace(int x,int z,int y,BlockState state){
        if(x>=0&&x<W&&z>=0&&z<D&&y>=0&&y<H)additions.put(key(x,z,y),state);
    }
    private void empty(int x,int z,int y,BlockState state){
        if(plan.id(x,z,y)==0&&!additions.containsKey(key(x,z,y)))replace(x,z,y,state);
    }
    private void furniture(int x,int z,int y,Block b){if(plan.standable(x,z,y))empty(x,z,y,b.defaultBlockState());}
    private void light(int x,int z,int y){
        if(plan.standable(x,z,y)&&plan.id(x,z,y+2)==0){
            empty(x,z,y,BadlandsLights.GLOWING_COAL.get().defaultBlockState());
            empty(x,z,y+1,BadlandsLights.FIRE_TORCH.get().defaultBlockState());
        }
    }
    private void chandelier(int x,int z,int y,int roof){
        if(plan.id(x,z,roof)==0)return;
        for(int h=y;h<roof;h++)if(plan.id(x,z,h)!=0)return;
        empty(x,z,y,Blocks.LANTERN.defaultBlockState().setValue(BlockStateProperties.HANGING,true));
        for(int h=y+1;h<roof;h++)empty(x,z,h,Blocks.CHAIN.defaultBlockState());
    }
    private void bedPair(int x,int z,int y){
        if(plan.standable(x,z,y)&&plan.standable(x,z+1,y)){
            empty(x,z,y,bed(false));empty(x,z+1,y,bed(true));
        }
    }
    private void shelf(int x,int z,int y,int length){
        for(int i=0;i<length;i++)if(plan.standable(x+i,z,y)){
            empty(x+i,z,y,Blocks.BOOKSHELF.defaultBlockState());
            empty(x+i,z,y+1,Blocks.BOOKSHELF.defaultBlockState());
        }
    }
    private void table(int x,int z,int y,int length){
        for(int i=0;i<length;i++){
            furniture(x+i,z,y,Blocks.DARK_OAK_PLANKS);
            if(plan.standable(x+i,z-1,y))empty(x+i,z-1,y,Blocks.DARK_OAK_STAIRS.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING,Direction.NORTH));
            if(plan.standable(x+i,z+1,y))empty(x+i,z+1,y,Blocks.DARK_OAK_STAIRS.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING,Direction.SOUTH));
        }
    }
    private void furnishings(){
        // The approved array has 23 one-block gaps below the front buttress/pillar bases.
        // Close just those gaps without changing the approved exterior or excavation geometry.
        for(int x=0;x<W;x++)for(int z=0;z<D;z++)if(plan.id(x,z,0)==0&&plan.id(x,z,1)!=0)replace(x,z,0,stone);
        // Convert the solid voxel treads into actual stairs on all interior flights and mine ramps.
        for(int[] f:new int[][]{{43,78,116,1,12},{54,72,127,1,10},{63,118,137,-1,10}})
            for(int i=0;i<f[4]-1;i++)for(int x=f[1];x<f[1]+3;x++){
                int z=f[2]+f[3]*i,y=f[0]+i-1;
                if(plan.id(x,z,y)==7)replace(x,z,y,stair(f[3]>0?Direction.SOUTH:Direction.NORTH));
            }
        for(int i=1;i<20;i++)for(int x=89;x<94;x++)if(plan.id(x,133-i,42-i)==7)replace(x,133-i,42-i,stair(Direction.SOUTH));
        for(int i=1;i<17;i++)for(int x=97;x<102;x++)if(plan.id(x,112+i,21-i)==7)replace(x,112+i,21-i,stair(Direction.NORTH));
        for(int cx:new int[]{50,132})for(int i=1;i<8;i++)for(int z=5;z<9;z++){
            int sign=cx==50?1:-1,x=cx+sign*(12-i),y=8-i;
            if(plan.id(x,z,y)==7)replace(x,z,y,stair(sign>0?Direction.EAST:Direction.WEST));
        }
        // All 31 suspended lantern placeholders receive a real chain up to the nearest solid roof.
        for(int x=0;x<W;x++)for(int z=0;z<D;z++)for(int y=1;y<=plan.top(x,z);y++)if(plan.id(x,z,y)==17&&plan.id(x,z,y-1)==0){
            int roof=y+1;while(roof<H&&plan.id(x,z,roof)==0)roof++;
            if(roof<H&&roof-y<=8)for(int h=y+1;h<roof;h++)empty(x,z,h,Blocks.CHAIN.defaultBlockState());
        }
        Block[] jobs={Blocks.STONECUTTER,Blocks.BARREL,Blocks.LECTERN,Blocks.SMITHING_TABLE,Blocks.STONECUTTER,Blocks.BREWING_STAND,Blocks.BARREL,Blocks.GRINDSTONE,Blocks.CARTOGRAPHY_TABLE,Blocks.LOOM};
        for(int i=0;i<HOMES.size();i++){
            Home h=HOMES.get(i);int x=h.x(),z=h.z(),y=h.y()+2,mid=x+h.width()/2;
            for(int off:new int[]{-1,0})for(int half=0;half<2;half++){
                var door=Blocks.DARK_OAK_DOOR.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING,Direction.NORTH)
                    .setValue(BlockStateProperties.DOOR_HINGE,off==-1?DoorHingeSide.LEFT:DoorHingeSide.RIGHT)
                    .setValue(BlockStateProperties.DOUBLE_BLOCK_HALF,half==0?DoubleBlockHalf.LOWER:DoubleBlockHalf.UPPER);
                empty(mid+off,z,y+half,door);
            }
            furniture(x+2,z+3,y,jobs[i]);furniture(x+3,z+3,y,Blocks.CHEST);
            furniture(x+h.width()-3,z+4,y,Blocks.CRAFTING_TABLE);
            light(x+2,z+6,y);light(x+h.width()-3,z+7,y);
        }
        int[][] shops={{30,43,18,17},{51,44,18,15},{150,43,18,14},{31,65,29,15},{108,65,29,15},{131,65,29,15}};
        Block[] machines={Blocks.BLAST_FURNACE,Blocks.SMITHING_TABLE,Blocks.BLAST_FURNACE,Blocks.STONECUTTER,Blocks.SMITHING_TABLE,Blocks.STONECUTTER};
        for(int i=0;i<shops.length;i++){
            int[] a=shops[i];int x=a[0],z=a[1],y=a[2]+2;
            furniture(x+2,z+5,y,machines[i]);furniture(x+a[3]-3,z+5,y,i%3==0?Blocks.ANVIL:Blocks.CRAFTING_TABLE);
            furniture(x+a[3]-3,z+7,y,Blocks.BARREL);light(x+2,z+8,y);
        }
        for(int[] s:new int[][]{{23,20,10},{145,20,10},{148,68,31}})
            for(int x=s[0]+2;x<s[0]+10;x+=2)furniture(x,s[1]+4,s[2],Blocks.BARREL);
        // Market meeting POI and walkable courtyard. No crops or custom plants.
        furniture(100,15,9,Blocks.BELL);furniture(34,14,10,Blocks.BARREL);
        furniture(52,14,10,Blocks.BARREL);furniture(69,14,10,Blocks.BARREL);
        for(int[] p:new int[][]{{100,32,9},{45,38,19},{75,39,19},{126,39,19},{151,39,19},{39,62,30},{72,62,30},{103,62,30},{145,62,30},{46,85,41},{63,85,41},{124,85,41},{145,85,41},{62,145,53},{130,145,53},{70,104,53},{124,104,53}})light(p[0],p[1],p[2]);
        // Palace rear wings already have longitudinal room partitions. Add transverse walls
        // with openings, keeping the approved central hall and every stair route clear.
        for(int y:new int[]{54,63,72})for(int[] span:new int[][]{{63,78,68},{115,130,124}})
            for(int x=span[0];x<span[1];x++)for(int h=0;h<7;h++)
                if(!(x>=span[2]&&x<span[2]+2&&h<3))empty(x,122,y+h,mod("polished_malachite"));
        // Ground floor: kitchen, dining room, reception and guard room.
        for(int x=64;x<=76;x+=3)furniture(x,141,54,x%2==0?Blocks.BARREL:Blocks.SMOKER);
        furniture(65,136,54,Blocks.FURNACE);furniture(65,137,54,Blocks.CRAFTING_TABLE);
        table(118,135,54,8);table(65,119,54,3);furniture(125,119,54,Blocks.BARREL);
        furniture(126,117,54,Blocks.GRINDSTONE);
        // Second floor: library, throne and mineral gallery. Keep central aisle open.
        shelf(64,141,63,12);shelf(64,126,63,5);furniture(69,136,63,Blocks.LECTERN);
        for(int x=118;x<=128;x+=3){
            furniture(x,141,63,Blocks.CHISELED_STONE_BRICKS);
            empty(x,141,64,mod(x%2==0?"malachite_block":"jasper_block"));
            furniture(x,125,63,Blocks.CHISELED_STONE_BRICKS);
            empty(x,125,64,mod("agate_block"));
        }
        for(int x=92;x<=100;x++)for(int z=139;z<=142;z++)if(plan.standable(x,z,63))empty(x,z,63,mod("polished_malachite"));
        empty(96,141,64,Blocks.DARK_OAK_STAIRS.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING,Direction.SOUTH));
        empty(96,142,64,mod("malachite_block"));empty(96,142,65,mod("malachite_block"));
        for(int z=119;z<139;z++)if(plan.standable(96,z,63))empty(96,z,63,Blocks.GREEN_CARPET.defaultBlockState());
        // Third floor: furnished guest and private rooms.
        for(int x:new int[]{65,69,116,124})bedPair(x,138,72);
        for(int x:new int[]{65,75,116,128})furniture(x,126,72,Blocks.BARREL);
        shelf(84,142,72,7);shelf(102,142,72,7);table(87,135,72,5);
        // Low chandeliers, not isolated floating sources, in all three palace stories.
        for(int y:new int[]{54,63,72}){
            int roof=y==72?79:y+8;
            for(int x:new int[]{67,86,96,106,125})for(int z:new int[]{119,132,140})chandelier(x,z,roof-2,roof);
        }
        // Basement store rooms and treasury: no changes to the route to the arena.
        for(int x:new int[]{79,82,106,109,112})for(int z:new int[]{116,123,136})furniture(x,z,43,Blocks.BARREL);
        for(int x:new int[]{82,85,108,111})chandelier(x,126,48,51);
        furniture(113,138,43,Blocks.CHEST);furniture(115,138,43,Blocks.CHEST);
        // Mine chains: supported timber, actual rails, storage, ore faces and lamps.
        for(int cx:new int[]{50,132}){
            for(int z=12;z<35;z+=7)for(int x:new int[]{cx-4,cx+4}){
                for(int y=1;y<6;y++)empty(x,z,y,Blocks.DARK_OAK_LOG.defaultBlockState());
                empty(x,z,6,Blocks.DARK_OAK_LOG.defaultBlockState());
                light(x+(x<cx?1:-1),z+1,1);
            }
            for(int z=44;z<64;z+=7)light(cx+1,z,1);
            for(int x:new int[]{cx-7,cx+7})for(int z:new int[]{31,39,67,73}){
                furniture(x,z,1,Blocks.BARREL);light(x,z+1,1);
            }
            furniture(cx+5,37,1,Blocks.CRAFTING_TABLE);
            for(int z=12;z<35;z++)if(plan.id(cx,z,1)==0&&plan.id(cx,z,0)!=0)empty(cx,z,1,Blocks.RAIL.defaultBlockState().setValue(BlockStateProperties.RAIL_SHAPE,RailShape.NORTH_SOUTH));
            for(int z=45;z<64;z++)if(plan.id(cx,z,1)==0&&plan.id(cx,z,0)!=0)empty(cx,z,1,Blocks.RAIL.defaultBlockState().setValue(BlockStateProperties.RAIL_SHAPE,RailShape.NORTH_SOUTH));
            for(int z=65;z<=75;z+=2)for(int side:new int[]{-1,1}){
                int x=cx+(side<0?-11:11);
                for(int y=2;y<=4;y++)if(plan.id(x,z,y)>0)replace(x,z,y,MountainMineBlocks.get(y==2?"malachite_ore":y==3?"jasper_ore":"agate_ore").defaultBlockState());
            }
        }
        // Empty future boss arena. Low-profile lighting around the ring, no boss or reward.
        for(int x=72;x<=120;x+=8)for(int z:new int[]{99,133})light(x,z,5);
        for(int z=108;z<=124;z+=8)for(int x:new int[]{72,120})light(x,z,5);
    }
    // Flush luminous inlays are solid walking surfaces; never replace furniture or rails.
    private void floorLight(int x,int z,int feet,BlockState source,int... allowed){
        if(!plan.standable(x,z,feet))return;
        int k=key(x,z,feet-1),id=plan.id(x,z,feet-1);
        if(additions.containsKey(k))return;
        for(int v:allowed)if(id==v){
            replace(x,z,feet-1,source);return;
        }
    }
    private void grid(int x0,int x1,int z0,int z1,int feet,int spacing,BlockState source,int... allowed){
        for(int x=x0;x<=x1;x+=spacing)for(int z=z0;z<=z1;z+=spacing)floorLight(x,z,feet,source,allowed);
    }
    private void stairEdge(int x,int z,int y){
        if(plan.id(x,z,y)==7&&plan.id(x,z,y+1)==0&&plan.id(x,z,y+2)==0)
            replace(x,z,y,BadlandsLights.GLOWING_COAL.get().defaultBlockState());
    }
    private void lighting(){
        BlockState sun=BadlandsLights.SUN_HEART.get().defaultBlockState();
        BlockState coal=BadlandsLights.GLOWING_COAL.get().defaultBlockState();
        // Strongest existing light for large palace halls and the entire future arena.
        for(int y:new int[]{54,63,72})grid(61,131,108,144,y,6,sun,7,14,16);
        grid(77,119,111,141,43,6,coal,7,14,16);
        grid(66,126,90,144,5,6,sun,7,9,10,14,19);
        // Both long descending flights. The middle three stairs remain intact.
        for(int i=1;i<20;i+=4){stairEdge(89,133-i,42-i);stairEdge(93,133-i,42-i);}
        for(int i=1;i<17;i+=4){stairEdge(97,112+i,21-i);stairEdge(101,112+i,21-i);}
        grid(88,103,109,134,23,4,coal,7,14,16);
        grid(88,104,126,138,43,4,coal,7,14,16);
        // Adjacent wall lamps on interior flights, without modifying stair treads.
        for(int[] f:new int[][]{{43,78,116,1,12},{54,72,127,1,10},{63,118,137,-1,10}})
            for(int i=1;i<f[4]-1;i+=3)for(int x:new int[]{f[1]-1,f[1]+3}){
                int z=f[2]+f[3]*i,y=f[0]+i;
                int id=plan.id(x,z,y),inner=x<f[1]?x+1:x-1;
                if((id>=1&&id<=8||id==14||id==16)&&plan.id(inner,z,y)==0&&!additions.containsKey(key(x,z,y)))
                    replace(x,z,y,coal);
            }
        for(int cx:new int[]{50,132})grid(cx-10,cx+10,12,76,1,5,coal,7,8,19);
        for(Home h:HOMES)grid(h.x()+2,h.x()+h.width()-3,h.z()+2,h.z()+10,h.y()+2,4,coal,7,14,16);
        for(int[] a:new int[][]{{30,43,18,17},{51,44,18,15},{150,43,18,14},{31,65,29,15},{108,65,29,15},{131,65,29,15}})
            grid(a[0]+2,a[0]+a[3]-3,a[1]+2,a[1]+10,a[2]+2,4,coal,7,14,16);
    }
    public BlockState state(int x,int z,int y){
        if(y<0||y>=H)return air;
        var extra=additions.get(key(x,z,y));if(extra!=null)return extra;
        int id=plan.id(x,z,y);
        if(id==17)return palette[17].setValue(BlockStateProperties.HANGING,plan.id(x,z,y-1)==0);
        if(id==23){
            for(Home h:HOMES)if(x>=h.x()&&x<h.x()+h.width()&&z>=h.z()&&z<h.z()+12)return (x==h.x()+2||x==h.x()+5)?bed(z==h.z()+9):Blocks.DARK_OAK_PLANKS.defaultBlockState();
        }
        if(id==22&&(x==50||x==132)&&y==1)return Blocks.RAIL.defaultBlockState().setValue(BlockStateProperties.RAIL_SHAPE,RailShape.NORTH_SOUTH);
        if(id==25){
            for(int[] s:STAIRS)if(x>=s[0]&&x<s[0]+7&&z>=s[1]&&z<s[1]+s[3]-s[2]&&y==s[2]+z-s[1])return stair(Direction.SOUTH);
            // Flat landings and individual entrance steps keep full walking surfaces.
            return stone;
        }
        return palette[id];
    }
    static BoundingBox bounds(BlockPos o,int min,int max){return new BoundingBox(o.getX()-RING,min,o.getZ()-RING,o.getX()+W+RING-1,max,o.getZ()+D+RING-1);}
    private void write(WorldGenLevel w,BlockPos.MutableBlockPos p,BlockState next){
        BlockState old=w.getBlockState(p);
        if(old.equals(next)||old.is(Blocks.BEDROCK)||old.hasBlockEntity())return;
        w.setBlock(p,next,FLAGS);
    }
    void column(WorldGenLevel w,BlockPos o,int x,int z,int minY,int maxY){
        int dist=plan.distance(x,z);if(dist>=RING)return;
        int wx=o.getX()+x,wz=o.getZ()+z,base=o.getY();
        int lo=Math.max(w.getMinBuildHeight()+1,minY),hi=Math.min(w.getMaxBuildHeight()-1,maxY);
        var pos=new BlockPos.MutableBlockPos();
        int surface=w.getHeight(w instanceof ServerLevel?Heightmap.Types.MOTION_BLOCKING_NO_LEAVES:Heightmap.Types.WORLD_SURFACE_WG,wx,wz);
        if(dist>0){
            double t=dist/(double)RING,taper=t*t*(3-2*t);
            int desired=(int)Math.round((base+plan.edgeHeight(x,z))*(1-taper)+surface*taper);
            if(desired>surface)for(int y=Math.max(lo,surface);y<desired&&y<=hi;y++)
                write(w,pos.set(wx,y,wz),palette[(y-base&3)==0?1:2]);
            else for(int y=Math.max(lo,desired);y<surface&&y<=hi;y++)write(w,pos.set(wx,y,wz),air);
            return;
        }
        // A continuous foundation to the first actual solid terrain, including any local ravine.
        for(int y=base-1;y>=lo;y--){
            pos.set(wx,y,wz);
            if(w.getBlockState(pos).isSolidRender(w,pos))break;
            write(w,pos,palette[(base-y)%5==0?7:2]);
        }
        int ceiling=Math.min(hi,Math.max(base+H-1,surface-1));
        for(int y=Math.max(lo,base);y<=ceiling;y++)write(w,pos.set(wx,y,wz),state(x,z,y-base));
    }
    void render(WorldGenLevel w,BlockPos o,BoundingBox clip){
        for(int x=Math.max(-RING,clip.minX()-o.getX());x<=Math.min(W+RING-1,clip.maxX()-o.getX());x++)
            for(int z=Math.max(-RING,clip.minZ()-o.getZ());z<=Math.min(D+RING-1,clip.maxZ()-o.getZ());z++)
                column(w,o,x,z,clip.minY(),clip.maxY());
    }
}
