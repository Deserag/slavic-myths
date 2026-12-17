package org.slavicmyths.hellqa;

import com.mojang.authlib.GameProfile;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.core.registries.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.*;
import net.minecraft.world.*;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.*;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.gametest.*;
import org.slavicmyths.industry.ChudTools;
import org.slavicmyths.content.runes.tools.ToolRuneRuntime;

@GameTestHolder("slavicmyths_hellqa")
@PrefixGameTestTemplate(false)
public final class ResourceGameplayQA {
    private record Ore(String block,String drop,int min,int max){}
    private static final List<Ore> ORES=List.of(
        new Ore("perunite_ore","perunite",1,1),
        new Ore("sulfur_ore","sulfur",1,3),
        new Ore("deepslate_sulfur_ore","sulfur",1,3),
        new Ore("alatyrite_ore","raw_alatyrite",1,1),
        new Ore("livingstone_ore","raw_livingstone",1,2),
        new Ore("malachite_ore","malachite",1,3),
        new Ore("jasper_ore","jasper",1,3),
        new Ore("agate_ore","agate",1,3),
        new Ore("infernal_ore","raw_infernal_shard",1,1));
    private static ResourceLocation id(String key){return ResourceLocation.fromNamespaceAndPath("slavicmyths",key);}
    private static Block block(String key){
        if(!BuiltInRegistries.BLOCK.containsKey(id(key)))throw new AssertionError("Missing block "+key);
        return BuiltInRegistries.BLOCK.get(id(key));
    }
    private static Item item(String key){
        if(!BuiltInRegistries.ITEM.containsKey(id(key)))throw new AssertionError("Missing item "+key);
        return BuiltInRegistries.ITEM.get(id(key));
    }
    private static int drops(GameTestHelper t,Block block,ItemStack tool,Item expected){
        var loot=Block.getDrops(block.defaultBlockState(),t.getLevel(),t.absolutePos(new BlockPos(1,2,1)),null,null,tool);
        t.assertTrue(!loot.isEmpty()&&loot.stream().allMatch(s->s.is(expected)),"Unexpected loot "+BuiltInRegistries.BLOCK.getKey(block)+" "+loot);
        return loot.stream().mapToInt(ItemStack::getCount).sum();
    }
    @GameTest(template="empty")
    public static void ordinaryOreDropRanges(GameTestHelper t){
        for(var ore:ORES){
            var tool=new ItemStack(Items.NETHERITE_PICKAXE);
            int min=99,max=0;
            for(int i=0;i<128;i++){int n=drops(t,block(ore.block),tool,item(ore.drop));min=Math.min(min,n);max=Math.max(max,n);t.assertTrue(n>=ore.min&&n<=ore.max,"Base loot range "+ore.block+" "+n);}
            t.assertTrue(min==ore.min&&max==ore.max,"Expected base range not observed "+ore.block+" "+min+".."+max);
            System.out.println("RESOURCE_QA base "+ore.block+" range="+min+".."+max);
        }
        t.succeed();
    }
    @GameTest(template="empty")
    public static void fortuneThreeIncreasesOreYield(GameTestHelper t){
        var lookup=t.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
        var fortune=lookup.getOrThrow(Enchantments.FORTUNE);
        var tool=new ItemStack(Items.NETHERITE_PICKAXE);var enchanted=tool.copy();enchanted.enchant(fortune,3);
        for(var ore:ORES){
            var block=block(ore.block);var expected=item(ore.drop);int plain=0,boosted=0,max=0;
            for(int i=0;i<256;i++){
                plain+=drops(t,block,tool,expected);
                int n=drops(t,block,enchanted,expected);boosted+=n;max=Math.max(max,n);
                t.assertTrue(n>=ore.min&&n<=ore.max*4,"Fortune range "+ore.block+" "+n);
            }
            t.assertTrue(boosted>plain*1.35&&max>ore.max,"Fortune did not materially increase output "+ore.block+" "+plain+" / "+boosted);
            System.out.println("RESOURCE_QA fortune "+ore.block+" baseline="+plain+" boosted="+boosted+" samples=256");
        }
        t.succeed();
    }
    @GameTest(template="empty")
    public static void silkTouchDropsExactlyOneOreBlock(GameTestHelper t){
        var tool=new ItemStack(Items.NETHERITE_PICKAXE);
        tool.enchant(t.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.SILK_TOUCH),1);
        for(var ore:ORES)for(int i=0;i<16;i++){
            var block=block(ore.block);
            t.assertTrue(drops(t,block,tool,block.asItem())==1,"Silk touch duplicate "+ore.block);
        }
        t.succeed();
    }
    @GameTest(template="empty")
    public static void silverOreDoesNotMultiplyWithFortune(GameTestHelper t){
        var tool=new ItemStack(Items.NETHERITE_PICKAXE);
        var fortune=tool.copy();fortune.enchant(t.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.FORTUNE),3);
        var ore=block("silver_ore");
        for(int i=0;i<128;i++)t.assertTrue(drops(t,ore,tool,ore.asItem())==1&&drops(t,ore,fortune,ore.asItem())==1,"Silver block duplicated");
        t.succeed();
    }
    @GameTest(template="empty")
    public static void silverNuggetRoundTripConservesResources(GameTestHelper t){
        var w=t.getLevel();
        var compact=(CraftingRecipe)w.getRecipeManager().byKey(id("silver_ingot")).orElseThrow().value();
        var expand=(CraftingRecipe)w.getRecipeManager().byKey(id("silver_nugget")).orElseThrow().value();
        var ingot=item("silver_ingot");var nugget=item("silver_nugget");
        var one=CraftingInput.of(1,1,List.of(new ItemStack(ingot)));
        t.assertTrue(expand.matches(one,w),"Single ingot not accepted");
        var nine=expand.assemble(one,w.registryAccess());t.assertTrue(nine.is(nugget)&&nine.getCount()==9,"Ingot expands to incorrect count");
        var grid=new ArrayList<ItemStack>();for(int i=0;i<9;i++)grid.add(new ItemStack(nugget));
        var full=CraftingInput.of(3,3,grid);
        t.assertTrue(compact.matches(full,w),"Nine nuggets not accepted");
        var out=compact.assemble(full,w.registryAccess());t.assertTrue(out.is(ingot)&&out.getCount()==1,"Conversion gain/loss");
        grid.set(8,ItemStack.EMPTY);
        t.assertTrue(!compact.matches(CraftingInput.of(3,3,grid),w),"Eight nuggets accepted");
        t.assertTrue(!compact.matches(CraftingInput.of(1,1,List.of(new ItemStack(nugget,9))),w),"Single slot incorrectly matched shaped recipe");
        t.succeed();
    }
    private static final class TestConnection extends net.minecraft.network.Connection {
        private final io.netty.channel.embedded.EmbeddedChannel channel=new io.netty.channel.embedded.EmbeddedChannel();
        TestConnection(){super(net.minecraft.network.protocol.PacketFlow.SERVERBOUND);}
        @Override public io.netty.channel.Channel channel(){return channel;}
    }
    private static final class TestListener extends net.minecraft.server.network.ServerGamePacketListenerImpl {
        TestListener(ServerPlayer p){super(p.getServer(),new TestConnection(),p,net.minecraft.server.network.CommonListenerCookie.createInitial(p.getGameProfile(),false));}
        @Override public void send(net.minecraft.network.protocol.Packet<?> packet){}
        @Override public void send(net.minecraft.network.protocol.Packet<?> packet,net.minecraft.network.PacketSendListener listener){}
    }
    private static ServerPlayer player(GameTestHelper t){
        var w=t.getLevel();var p=new ServerPlayer(w.getServer(),w,new GameProfile(UUID.randomUUID(),"ResourceQA"),ClientInformation.createDefault());
        p.connection=new TestListener(p);p.setGameMode(GameType.SURVIVAL);p.moveTo(t.absoluteVec(new Vec3(3,3,3)));
        p.setNoGravity(true);w.addNewPlayer(p);return p;
    }
    @GameTest(template="empty",batch="area_pick_wall",timeoutTicks=100)
    public static void actualPickaxeWall(GameTestHelper t){area(t,false,Direction.SOUTH);}
    @GameTest(template="empty",batch="area_pick_floor",timeoutTicks=100)
    public static void actualPickaxeFloor(GameTestHelper t){area(t,false,Direction.UP);}
    @GameTest(template="empty",batch="area_shovel_wall",timeoutTicks=100)
    public static void actualShovelWall(GameTestHelper t){area(t,true,Direction.EAST);}
    @GameTest(template="empty",batch="area_shovel_floor",timeoutTicks=100)
    public static void actualShovelFloor(GameTestHelper t){area(t,true,Direction.UP);}
    private static void area(GameTestHelper t,boolean shovel,Direction face){
        var w=t.getLevel();var p=player(t);var center=t.absolutePos(new BlockPos(4,6,4));
        var material=(shovel?Blocks.DIRT:Blocks.STONE).defaultBlockState();
        var layer=new ArrayList<BlockPos>();var behind=new ArrayList<BlockPos>();
        try{
            for(int x=-3;x<=3;x++)for(int y=-3;y<=3;y++)for(int z=-3;z<=3;z++)w.setBlock(center.offset(x,y,z),Blocks.AIR.defaultBlockState(),2);
            for(int a=-1;a<=1;a++)for(int b=-1;b<=1;b++){
                var pos=switch(face.getAxis()){case X->center.offset(0,a,b);case Y->center.offset(a,0,b);case Z->center.offset(a,b,0);};
                layer.add(pos);behind.add(pos.relative(face.getOpposite()));
                w.setBlock(pos,material,3);w.setBlock(pos.relative(face.getOpposite()),material,3);
            }
            var outside=switch(face.getAxis()){case X->center.offset(0,0,2);case Y->center.offset(2,0,0);case Z->center.offset(2,0,0);};
            w.setBlock(outside,material,3);
            var tool=new ItemStack(shovel?ChudTools.SHOVEL.get():ChudTools.MULTI_PICK.get());
            p.getInventory().clearContent();p.setItemInHand(InteractionHand.MAIN_HAND,tool);p.setShiftKeyDown(false);
            p.moveTo(center.getX()+.5+face.getStepX()*3,center.getY()+.5+face.getStepY()*3-p.getEyeHeight(),center.getZ()+.5+face.getStepZ()*3);
            var aim=Vec3.atCenterOf(center).subtract(p.getEyePosition());
            p.setYRot((float)Math.toDegrees(Math.atan2(-aim.x,aim.z)));p.setXRot((float)-Math.toDegrees(Math.atan2(aim.y,Math.hypot(aim.x,aim.z))));p.setYHeadRot(p.getYRot());
            var hit=(BlockHitResult)p.pick(p.blockInteractionRange(),1,false);
            t.assertTrue(hit.getType()==HitResult.Type.BLOCK&&hit.getBlockPos().equals(center)&&hit.getDirection()==face,"Server ray did not hit intended face");
            net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.LeftClickBlock(p,center,face,net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.LeftClickBlock.Action.START));
            t.assertTrue(p.gameMode.destroyBlock(center),"Native central break failed");
            for(int tick=1;tick<=10;tick++)t.runAfterDelay(tick,()->ToolRuneRuntime.tick(p));
            t.runAfterDelay(12,()->{
                try{
                    t.assertTrue(layer.stream().allMatch(pos->w.getBlockState(pos).isAir()),"Not all nine blocks removed");
                    t.assertTrue(behind.stream().allMatch(pos->w.getBlockState(pos).equals(material))&&w.getBlockState(outside).equals(material),"Broken second layer or outside block");
                    t.assertTrue(tool.getDamageValue()==9,"Wrong durability: "+tool.getDamageValue());
                    var expected=shovel?Items.DIRT:Items.COBBLESTONE;
                    var dropped=w.getEntitiesOfClass(ItemEntity.class,new AABB(center).inflate(6),e->e.getItem().is(expected));
                    int count=dropped.stream().mapToInt(e->e.getItem().getCount()).sum()+p.getInventory().countItem(expected);
                    t.assertTrue(count==9,"Resource drops lost or duplicated: "+count);
                    dropped.forEach(Entity::discard);
                    System.out.println("RESOURCE_QA actual_3x3 shovel="+shovel+" face="+face+" blocks=9 damage=9 drops="+count);
                    t.succeed();
                }finally{ToolRuneRuntime.clear(p);w.removePlayerImmediately(p,Entity.RemovalReason.DISCARDED);}
            });
        }catch(RuntimeException|Error e){ToolRuneRuntime.clear(p);w.removePlayerImmediately(p,Entity.RemovalReason.DISCARDED);throw e;}
    }
}
