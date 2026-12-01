package org.slavicmyths.badlands.light;
import net.minecraft.core.*;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.shapes.*;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.registry.*;
public final class BadlandsLights {
    public static final DeferredHolder<Block,Block> FIRE_TORCH=ModBlocks.BLOCKS.register("fire_torch",()->new FireTorch(torchProperties()));
    public static final DeferredHolder<Block,Block> WALL_FIRE_TORCH=ModBlocks.BLOCKS.register("wall_fire_torch",()->new FireWallTorch(torchProperties()));
    public static final DeferredHolder<Block,Block> GLOWING_COAL=ModBlocks.BLOCKS.register("glowing_coal_block",()->new Source(BlockBehaviour.Properties.of().strength(1.5F,6F).sound(SoundType.STONE).requiresCorrectToolForDrops().lightLevel(s->15)));
    public static final DeferredHolder<Block,Block> SUN_HEART=ModBlocks.BLOCKS.register("sun_heart",()->new Source(BlockBehaviour.Properties.of().strength(1.5F,6F).sound(SoundType.STONE).requiresCorrectToolForDrops().lightLevel(s->15)));
    public static final DeferredHolder<Block,Block> MALACHITE_LAMP=ModBlocks.BLOCKS.register("malachite_lamp",()->new Source(BlockBehaviour.Properties.of().strength(1.5F,6F).sound(SoundType.STONE).requiresCorrectToolForDrops().lightLevel(v->15)));
    public static final DeferredHolder<Block,Block> MALACHITE_LIGHT_TILE=ModBlocks.BLOCKS.register("malachite_light_tile",()->new Source(BlockBehaviour.Properties.of().strength(1.5F,6F).sound(SoundType.STONE).requiresCorrectToolForDrops().lightLevel(v->15)));
    public static final DeferredHolder<Block,Block> NODE=ModBlocks.BLOCKS.register("extended_light_node",()->new Node(BlockBehaviour.Properties.of().noCollission().noOcclusion().replaceable().noLootTable().pushReaction(PushReaction.DESTROY).lightLevel(s->15)));
    static {
        ModItems.ITEMS.register("fire_torch",()->new StandingAndWallBlockItem(FIRE_TORCH.get(),WALL_FIRE_TORCH.get(),new Item.Properties(),Direction.DOWN){
            @Override public Component getName(ItemStack s){return Component.translatableWithFallback(getDescriptionId(),"Огненный факел");}
        });
        item("glowing_coal_block",GLOWING_COAL,"Светящийся угольный блок");
        item("sun_heart",SUN_HEART,"Сердце солнца");
        item("malachite_lamp",MALACHITE_LAMP,"Малахитовый светильник");
        item("malachite_light_tile",MALACHITE_LIGHT_TILE,"Светящаяся малахитовая плитка");
    }
    private static void item(String id,DeferredHolder<Block,Block> block,String name){
        ModItems.ITEMS.register(id,()->new BlockItem(block.get(),new Item.Properties()){
            @Override public Component getName(ItemStack s){return Component.translatableWithFallback(getDescriptionId(),name);}
        });
    }
    private static BlockBehaviour.Properties torchProperties(){return BlockBehaviour.Properties.of().noCollission().instabreak().sound(SoundType.WOOD).pushReaction(PushReaction.DESTROY).lightLevel(s->15);}
    public static int reach(BlockState s){
        if(s.is(FIRE_TORCH.get())||s.is(WALL_FIRE_TORCH.get()))return 18;
        if(s.is(GLOWING_COAL.get()))return 24;
        if(s.is(SUN_HEART.get()))return 32;
        if(s.is(MALACHITE_LAMP.get()))return 24;
        if(s.is(MALACHITE_LIGHT_TILE.get()))return 18;
        return 0;
    }
    private static void changed(Level w,BlockPos p,BlockState old,BlockState next){
        if(w instanceof ServerLevel level&&old.getBlock()!=next.getBlock())ExtendedLightData.get(level).changed(p);
    }
    private static final class FireTorch extends TorchBlock {
        FireTorch(BlockBehaviour.Properties p){super(ParticleTypes.FLAME,p);}
        @Override protected void onPlace(BlockState s,Level w,BlockPos p,BlockState old,boolean moving){super.onPlace(s,w,p,old,moving);changed(w,p,old,s);}
        @Override protected void onRemove(BlockState s,Level w,BlockPos p,BlockState next,boolean moving){super.onRemove(s,w,p,next,moving);changed(w,p,s,next);}
    }
    private static final class FireWallTorch extends WallTorchBlock {
        FireWallTorch(BlockBehaviour.Properties p){super(ParticleTypes.FLAME,p);}
        @Override protected void onPlace(BlockState s,Level w,BlockPos p,BlockState old,boolean moving){super.onPlace(s,w,p,old,moving);changed(w,p,old,s);}
        @Override protected void onRemove(BlockState s,Level w,BlockPos p,BlockState next,boolean moving){super.onRemove(s,w,p,next,moving);changed(w,p,s,next);}
    }
    private static final class Source extends Block {
        Source(BlockBehaviour.Properties p){super(p);}
        @Override protected void onPlace(BlockState s,Level w,BlockPos p,BlockState old,boolean moving){super.onPlace(s,w,p,old,moving);changed(w,p,old,s);}
        @Override protected void onRemove(BlockState s,Level w,BlockPos p,BlockState next,boolean moving){super.onRemove(s,w,p,next,moving);changed(w,p,s,next);}
    }
    private static final class Node extends Block {
        Node(BlockBehaviour.Properties p){super(p);}
        @Override protected RenderShape getRenderShape(BlockState s){return RenderShape.INVISIBLE;}
        @Override protected VoxelShape getShape(BlockState s,BlockGetter w,BlockPos p,CollisionContext c){return Shapes.empty();}
    }
    public static void init(){}
    private BadlandsLights(){}
}
