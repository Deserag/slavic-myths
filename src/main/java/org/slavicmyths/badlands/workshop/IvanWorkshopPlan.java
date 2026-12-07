package org.slavicmyths.badlands.workshop;

import java.io.*;
import java.util.Base64;
import java.util.HexFormat;
import java.util.zip.GZIPInputStream;
import java.security.MessageDigest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

public final class IvanWorkshopPlan {
    public static final int W=45,D=49,H=40;
    private static final String[] IDS={"minecraft:air","minecraft:deepslate_bricks","slavicmyths:terracotta_bricks","slavicmyths:cracked_terracotta_bricks","minecraft:smooth_sandstone","minecraft:red_terracotta","minecraft:orange_terracotta","minecraft:polished_deepslate","minecraft:cut_copper","minecraft:oxidized_cut_copper","minecraft:dark_oak_planks","minecraft:dark_oak_log","minecraft:iron_bars","minecraft:orange_stained_glass","minecraft:stone_bricks","minecraft:bricks","minecraft:magma_block","minecraft:blast_furnace","minecraft:decorated_pot","minecraft:barrel","minecraft:chain","slavicmyths:sun_heart","slavicmyths:glowing_coal_block","slavicmyths:fire_torch","minecraft:chest","minecraft:crafting_table","minecraft:yellow_terracotta","minecraft:polished_blackstone_bricks","minecraft:dark_oak_fence","minecraft:stone_brick_stairs","minecraft:deepslate_tile_stairs","minecraft:deepslate_tiles","minecraft:cracked_stone_bricks","minecraft:coal_block","minecraft:cut_copper_stairs","minecraft:polished_deepslate_wall","slavicmyths:wall_fire_torch"};
    private static final String DATA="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";
    private final byte[] cells;
    private final BlockState[] palette=new BlockState[IDS.length];
    public IvanWorkshopPlan(){
        try(var stream=new GZIPInputStream(new ByteArrayInputStream(Base64.getDecoder().decode(DATA)))){
            cells=stream.readAllBytes();
            if(cells.length!=W*D*H || !HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(cells)).equals("f540bb6b4e526f7798b097b97ff522c41d5830d641cea0edb81bb1adcd321c3c"))throw new IllegalStateException("Workshop prototype checksum mismatch");
        }catch(Exception e){throw new IllegalStateException("Invalid workshop prototype",e);}
        for(int i=0;i<IDS.length;i++){
            var key=ResourceLocation.parse(IDS[i]);
            if(!BuiltInRegistries.BLOCK.containsKey(key))throw new IllegalStateException("Missing workshop block: "+key);
            palette[i]=BuiltInRegistries.BLOCK.get(key).defaultBlockState();
        }
    }
    public int id(int x,int y,int z){return Byte.toUnsignedInt(cells[(x*D+z)*H+y]);}
    public BlockState state(int x,int y,int z){
        int id=id(x,y,z);
        var s=palette[id];
        if(s.hasProperty(BlockStateProperties.HORIZONTAL_FACING)){
            Direction d=switch(id){
                case 29 -> Direction.SOUTH;
                case 30 -> x<22?Direction.EAST:Direction.WEST;
                case 36 -> x<22?Direction.EAST:Direction.WEST;
                default -> Direction.NORTH;
            };
            s=s.setValue(BlockStateProperties.HORIZONTAL_FACING,d);
        }
        if(id==12||id==28){
            for(var d:Direction.Plane.HORIZONTAL){
                int nx=x+d.getStepX(),nz=z+d.getStepZ();
                boolean connected=nx>=0&&nx<W&&nz>=0&&nz<D&&id(nx,y,nz)!=0;
                var p=switch(d){case NORTH->BlockStateProperties.NORTH;case SOUTH->BlockStateProperties.SOUTH;case EAST->BlockStateProperties.EAST;case WEST->BlockStateProperties.WEST;default->throw new IllegalStateException();};
                if(s.hasProperty(p))s=s.setValue(p,connected);
            }
        }
        return s;
    }
}
