package org.slavicmyths.owl;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import org.slavicmyths.trophy.TrophyHeadBlock;
import org.slavicmyths.trophy.TrophyHeadDrops;
import org.slavicmyths.trophy.TrophyHeads;

@GameTestHolder("slavicmyths_marine_armor")
@PrefixGameTestTemplate(false)
public final class TrophyHeadRecoveryGameTests {
    private static void recover(GameTestHelper t,TrophyHeads.Kind kind,int cell,Direction direction){
        var world=t.getLevel();
        var block=(TrophyHeadBlock)TrophyHeads.BLOCKS.get(kind).get();
        var item=TrophyHeads.ITEMS.get(kind).get();
        BlockPos root=t.absolutePos(new BlockPos(5,2,5));
        var state=block.defaultBlockState().setValue(TrophyHeadBlock.FACING,direction);
        world.setBlock(root,state,3);
        block.setPlacedBy(world,root,state,null,new ItemStack(item));
        assertToolGate(t,state,kind.id);
        BlockPos target=kind==TrophyHeads.Kind.WINTER_OWL?TrophyHeadBlock.owlPos(root,direction,cell):
            kind==TrophyHeads.Kind.MOROVOY_RAVEN?root.relative(direction,cell):
            kind==TrophyHeads.Kind.MOROVOY_FIRE_ZMEY?root.relative(direction.getClockWise(),cell):root.above(cell);
        t.assertTrue(world.getBlockState(target).is(block),"Missing trophy cell: "+kind);
        var drops=Block.getDrops(state,world,root,world.getBlockEntity(root),null,ItemStack.EMPTY);
        t.assertTrue(drops.stream().filter(x->x.is(item)).mapToInt(ItemStack::getCount).sum()==1,"Anchor loot missing: "+kind);
        t.assertTrue(world.destroyBlock(target,true),"Cannot break trophy: "+kind);
        t.assertTrue(!world.getBlockState(root).is(block),"Root left behind: "+kind);
        if(kind==TrophyHeads.Kind.WINTER_OWL)for(int i=0;i<36;i++)t.assertTrue(!world.getBlockState(TrophyHeadBlock.owlPos(root,direction,i)).is(block),"Orphan owl cell "+i);
        var items=world.getEntitiesOfClass(ItemEntity.class,new AABB(root).inflate(5),e->e.getItem().is(item));
        t.assertTrue(items.stream().mapToInt(e->e.getItem().getCount()).sum()==1,"Expected exactly one recovered trophy: "+kind);
        ItemStack recovered=items.get(0).getItem().copy();
        for(var entity:items)entity.discard();

        // A recovered item must be placeable again, including all secondary cells.
        world.setBlock(root,state,3);
        block.setPlacedBy(world,root,state,null,recovered);
        t.assertTrue(world.getBlockState(root).is(block),"Recovered trophy cannot be placed: "+kind);
        t.assertTrue(world.getBlockState(target).is(block),"Recovered trophy lost a secondary cell: "+kind);
        t.assertTrue(world.destroyBlock(root,true),"Replaced trophy cannot be broken: "+kind);
        t.assertTrue(!world.getBlockState(target).is(block),"Replaced trophy left a secondary cell: "+kind);
        if(kind==TrophyHeads.Kind.WINTER_OWL)for(int i=0;i<36;i++)t.assertTrue(!world.getBlockState(TrophyHeadBlock.owlPos(root,direction,i)).is(block),"Replaced owl left cell "+i);
        var recoveredAgain=world.getEntitiesOfClass(ItemEntity.class,new AABB(root).inflate(5),e->e.getItem().is(item));
        t.assertTrue(recoveredAgain.stream().mapToInt(e->e.getItem().getCount()).sum()==1,"Repeated placement must return exactly one trophy: "+kind);
        for(var entity:recoveredAgain)entity.discard();
    }
    @GameTest(template="empty") public static void owlHeadNativeCellsRecover(GameTestHelper t){
        t.assertTrue(TrophyHeadDrops.kind("winter_owl",false,false)==TrophyHeads.Kind.WINTER_OWL,"Missing owl reward");
        t.assertTrue(TrophyHeadDrops.kind("winter_owl_spirit",false,false)==null,"Spirit must not drop boss trophy");
        for(Direction direction:new Direction[]{Direction.NORTH,Direction.EAST,Direction.SOUTH,Direction.WEST}){
            recover(t,TrophyHeads.Kind.WINTER_OWL,18,direction);
        }
        recover(t,TrophyHeads.Kind.WINTER_OWL,0,Direction.NORTH);t.succeed();
    }
    @GameTest(template="empty") public static void olderTrophiesRecover(GameTestHelper t){
        recover(t,TrophyHeads.Kind.NORTH_WOLVERINE,0,Direction.NORTH);
        recover(t,TrophyHeads.Kind.LIKHO,0,Direction.NORTH);
        recover(t,TrophyHeads.Kind.MOROVOY_RAVEN,1,Direction.NORTH);
        recover(t,TrophyHeads.Kind.MOROVOY_RAVEN,0,Direction.NORTH);
        recover(t,TrophyHeads.Kind.MOROVOY_FIRE_ZMEY,1,Direction.NORTH);
        recover(t,TrophyHeads.Kind.MOROVOY_FIRE_ZMEY,0,Direction.NORTH);
        t.succeed();
    }
    @GameTest(template="empty") public static void everySharedHeadHasAnchorLoot(GameTestHelper t){
        var world=t.getLevel();var root=t.absolutePos(new BlockPos(4,2,4));
        for(var kind:TrophyHeads.Kind.values()){
            var block=TrophyHeads.BLOCKS.get(kind).get();var item=TrophyHeads.ITEMS.get(kind).get();
            var state=block.defaultBlockState();world.setBlock(root,state,3);
            var items=Block.getDrops(state,world,root,world.getBlockEntity(root),null,ItemStack.EMPTY);
            t.assertTrue(items.stream().filter(x->x.is(item)).mapToInt(ItemStack::getCount).sum()==1,"Missing anchor loot: "+kind);
            assertToolGate(t,state,kind.id);
            world.removeBlock(root,false);
        }t.succeed();
    }
    @GameTest(template="empty") public static void independentTrophyAnchorLoot(GameTestHelper t){
        var world=t.getLevel();var root=t.absolutePos(new BlockPos(3,2,3));
        for(String id:java.util.List.of("poloz_head","zhelva_head","bauk_head","deep_sea_serpent_head","ocean_zmey_head","stratim_bird_head","tsar_pike_head")){
            var key=net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("slavicmyths",id);
            var block=net.minecraft.core.registries.BuiltInRegistries.BLOCK.get(key);
            t.assertTrue(block!=net.minecraft.world.level.block.Blocks.AIR,"Missing trophy registration: "+id);
            var state=block.defaultBlockState();world.setBlock(root,state,3);
            assertToolGate(t,state,id);
            var items=Block.getDrops(state,world,root,world.getBlockEntity(root),null,ItemStack.EMPTY);
            t.assertTrue(items.stream().filter(x->x.is(block.asItem())).mapToInt(ItemStack::getCount).sum()==1,"Missing loot: "+id);
            world.removeBlock(root,false);
        }t.succeed();
    }

    private static void assertToolGate(GameTestHelper t,net.minecraft.world.level.block.state.BlockState state,String id){
        t.assertTrue(state.requiresCorrectToolForDrops(),"Missing harvest requirement: "+id);
        for(var item:java.util.List.of(net.minecraft.world.item.Items.WOODEN_PICKAXE,net.minecraft.world.item.Items.STONE_PICKAXE,net.minecraft.world.item.Items.GOLDEN_PICKAXE))
            t.assertTrue(!new ItemStack(item).isCorrectToolForDrops(state),"Weak pickaxe accepted: "+id);
        for(var item:java.util.List.of(net.minecraft.world.item.Items.IRON_PICKAXE,net.minecraft.world.item.Items.DIAMOND_PICKAXE,net.minecraft.world.item.Items.NETHERITE_PICKAXE))
            t.assertTrue(new ItemStack(item).isCorrectToolForDrops(state),"Valid pickaxe rejected: "+id);
    }
    @GameTest(template="empty") public static void twinSecondaryCellRespectsHarvestTier(GameTestHelper t){
        var world=t.getLevel();var root=t.absolutePos(new BlockPos(4,2,4));
        var block=(TrophyHeadBlock)TrophyHeads.BLOCKS.get(TrophyHeads.Kind.MOROVOY_FIRE_ZMEY).get();
        var state=block.defaultBlockState();var item=block.asItem();
        for(var tool:java.util.List.of(net.minecraft.world.item.Items.AIR,net.minecraft.world.item.Items.WOODEN_PICKAXE,net.minecraft.world.item.Items.STONE_PICKAXE,net.minecraft.world.item.Items.GOLDEN_PICKAXE,net.minecraft.world.item.Items.IRON_PICKAXE,net.minecraft.world.item.Items.DIAMOND_PICKAXE,net.minecraft.world.item.Items.NETHERITE_PICKAXE)){
            var player=t.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
            player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND,new ItemStack(tool));
            world.setBlock(root,state,3);block.setPlacedBy(world,root,state,null,new ItemStack(item));
            var target=root.east();var secondary=world.getBlockState(target);
            boolean correct=player.hasCorrectToolForDrops(secondary);
            t.assertTrue(secondary.onDestroyedByPlayer(world,target,player,correct,world.getFluidState(target)),"Secondary cannot break");
            t.assertTrue(!world.getBlockState(root).is(block),"Anchor left behind");
            var drops=world.getEntitiesOfClass(ItemEntity.class,new AABB(root).inflate(4),e->e.getItem().is(item));
            t.assertTrue(drops.stream().mapToInt(e->e.getItem().getCount()).sum()==(correct?1:0),"Secondary tool bypass: "+tool);
            drops.forEach(ItemEntity::discard);
        }
        t.succeed();
    }
    @GameTest(template="empty") public static void marineHeadsUseSingleCell(GameTestHelper t){
        var world=t.getLevel();var root=t.absolutePos(new BlockPos(4,2,4));
        for(var block:java.util.List.of(org.slavicmyths.marine.OceanZmeyContent.HEAD.get(),org.slavicmyths.marine.DeepSeaSerpentContent.HEAD.get())){
            for(var face:Direction.Plane.HORIZONTAL){
                var state=block.defaultBlockState().setValue(net.minecraft.world.level.block.HorizontalDirectionalBlock.FACING,face);
                world.setBlock(root,state,3);block.setPlacedBy(world,root,state,null,new ItemStack(block.asItem()));
                for(var neighbor:Direction.Plane.HORIZONTAL)t.assertTrue(!world.getBlockState(root.relative(neighbor)).is(block),"Invisible marine cell");
                t.assertTrue(state.getShape(world,root).bounds().getXsize()<1&&state.getShape(world,root).bounds().getZsize()<1,"Oversized marine collision");
                world.removeBlock(root,false);
            }
        }
        t.succeed();
    }

    @GameTest(template="empty") public static void giantTrophyCollisionIsNotFullCube(GameTestHelper t){
        var world=t.getLevel();var root=t.absolutePos(new BlockPos(4,2,4));
        for(var face:Direction.Plane.HORIZONTAL){
            var owl=(TrophyHeadBlock)TrophyHeads.BLOCKS.get(TrophyHeads.Kind.WINTER_OWL).get();
            var state=owl.defaultBlockState().setValue(TrophyHeadBlock.FACING,face);
            world.setBlock(root,state,3);owl.setPlacedBy(world,root,state,null,new ItemStack(owl.asItem()));
            var horn=TrophyHeadBlock.owlPos(root,face,18);
            var shape=world.getBlockState(horn).getShape(world,horn);
            t.assertTrue(!shape.isEmpty()&&shape.toAabbs().stream().mapToDouble(b->b.getXsize()*b.getYsize()*b.getZsize()).sum()<.5,"Oversized owl horn collision: "+face);
            world.destroyBlock(root,false);
            var bird=org.slavicmyths.marine.StratimBirdContent.HEAD.get();
            var birdState=bird.defaultBlockState().setValue(net.minecraft.world.level.block.HorizontalDirectionalBlock.FACING,face);
            world.setBlock(root,birdState,3);bird.setPlacedBy(world,root,birdState,null,new ItemStack(bird.asItem()));
            t.assertTrue(!world.getBlockState(root.relative(face.getClockWise())).is(bird),"Unused bird side occupied");
            t.assertTrue(!world.getBlockState(root.relative(face).above()).is(bird),"Unused upper beak cell occupied");
            t.assertTrue(world.getBlockState(root.above()).is(bird),"Crest cell missing");
            world.destroyBlock(root,false);
            t.assertTrue(!world.getBlockState(root.above()).is(bird)&&!world.getBlockState(root.relative(face)).is(bird),"Orphan bird cell");
        }
        t.succeed();
    }

    @GameTest(template="empty") public static void baukShapesFollowFacing(GameTestHelper t){
        var world=t.getLevel();var root=t.absolutePos(new BlockPos(4,2,4));
        var bauk=org.slavicmyths.registry.ModBlocks.BAUK_HEAD.get();
        for(var face:Direction.Plane.HORIZONTAL){
            var state=bauk.defaultBlockState().setValue(net.minecraft.world.level.block.HorizontalDirectionalBlock.FACING,face);
            world.setBlock(root,state,3);bauk.setPlacedBy(world,root,state,null,new ItemStack(bauk.asItem()));
            var front=root.relative(face);
            for(var pos:java.util.List.of(root,front)){
                var shape=world.getBlockState(pos).getShape(world,pos);
                t.assertTrue(!shape.isEmpty()&&shape.toAabbs().stream().mapToDouble(b->b.getXsize()*b.getYsize()*b.getZsize()).sum()<.85,"Bauk retains full-cell collision");
            }
            world.destroyBlock(root,false);
            t.assertTrue(!world.getBlockState(front).is(bauk),"Orphan Bauk front cell");
        }
        t.succeed();
    }

    private static void breakWithTool(GameTestHelper t,BlockPos target,BlockPos root,Block block,net.minecraft.world.item.Item tool,boolean expected){
        var world=t.getLevel();var player=t.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
        var stack=new ItemStack(tool);player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND,stack);
        var state=world.getBlockState(target);var tile=world.getBlockEntity(target);
        boolean correct=player.hasCorrectToolForDrops(state);
        t.assertTrue(correct==expected,"Incorrect harvest gate: "+tool+" "+state);
        t.assertTrue(state.onDestroyedByPlayer(world,target,player,correct,world.getFluidState(target)),"Cannot destroy "+state);
        if(correct)state.getBlock().playerDestroy(world,player,target,state,tile,stack);
        t.assertTrue(!world.getBlockState(root).is(block),"Owner survives harvest: "+block);
        var drops=world.getEntitiesOfClass(ItemEntity.class,new AABB(root).inflate(4),e->e.getItem().is(block.asItem()));
        t.assertTrue(drops.stream().mapToInt(e->e.getItem().getCount()).sum()==(expected?1:0),"Unexpected trophy count: "+block+" "+tool);
        drops.forEach(ItemEntity::discard);
    }
    @GameTest(template="empty") public static void displayHeadToolAndCellMatrix(GameTestHelper t){
        var world=t.getLevel();var root=t.absolutePos(new BlockPos(4,2,4));
        for(var kind:org.slavicmyths.trophy.DisplayTrophies.Kind.values()){
            var block=(org.slavicmyths.trophy.DisplayTrophyBlock)org.slavicmyths.trophy.DisplayTrophies.BLOCKS.get(kind).get();
            for(var face:Direction.Plane.HORIZONTAL){
                var state=block.defaultBlockState().setValue(net.minecraft.world.level.block.HorizontalDirectionalBlock.FACING,face);
                assertToolGate(t,state,kind.id);
                for(var tool:java.util.List.of(net.minecraft.world.item.Items.STONE_PICKAXE,net.minecraft.world.item.Items.IRON_PICKAXE)){
                    world.setBlock(root,state,3);block.setPlacedBy(world,root,state,null,new ItemStack(block.asItem()));
                    var target=root;
                    for(int cell=0;cell<18;cell++)if(org.slavicmyths.trophy.DisplayTrophyBlock.valid(kind,cell)){
                        var pos=org.slavicmyths.trophy.DisplayTrophyBlock.pos(root,face,cell);
                        t.assertTrue(world.getBlockState(pos).is(block)&&!world.getBlockState(pos).getShape(world,pos).isEmpty(),"Empty display cell: "+kind+" "+cell);
                        target=pos;
                    }
                    breakWithTool(t,target,root,block,tool,tool==net.minecraft.world.item.Items.IRON_PICKAXE);
                    for(int cell=0;cell<18;cell++)if(org.slavicmyths.trophy.DisplayTrophyBlock.valid(kind,cell))
                        t.assertTrue(!world.getBlockState(org.slavicmyths.trophy.DisplayTrophyBlock.pos(root,face,cell)).is(block),"Orphan display cell: "+kind);
                }
            }
        }
        t.succeed();
    }
    @GameTest(template="empty") public static void nineMorUpperReserveHarvest(GameTestHelper t){
        var world=t.getLevel();var root=t.absolutePos(new BlockPos(4,2,4));
        var block=(TrophyHeadBlock)TrophyHeads.BLOCKS.get(TrophyHeads.Kind.NINE_MOR_SERPENT).get();
        var reserve=TrophyHeads.NINE_RESERVE.get();
        for(var face:Direction.Plane.HORIZONTAL){
            var state=block.defaultBlockState().setValue(TrophyHeadBlock.FACING,face);
            for(var tool:java.util.List.of(net.minecraft.world.item.Items.STONE_PICKAXE,net.minecraft.world.item.Items.IRON_PICKAXE)){
                world.setBlock(root,state,3);block.setPlacedBy(world,root,state,null,new ItemStack(block.asItem()));
                var target=root.above();
                var upper=world.getBlockState(target);
                t.assertTrue(upper.is(reserve)&&!upper.getShape(world,target).isEmpty(),"Nine-Mor upper collision missing");
                assertToolGate(t,upper,"nine_mor_reserve");
                breakWithTool(t,target,root,block,tool,tool==net.minecraft.world.item.Items.IRON_PICKAXE);
                for(var cell:TrophyHeadBlock.Cell.values())if(TrophyHeadBlock.nineCell(cell,face))
                    for(int y=0;y<TrophyHeads.NINE_HEIGHT;y++){
                        var remaining=world.getBlockState(root.offset(cell.dx,y,cell.dz));
                        t.assertTrue(!remaining.is(block)&&!remaining.is(reserve),"Orphan Nine-Mor cell: "+cell);
                    }
            }
        }
        t.succeed();
    }
}
