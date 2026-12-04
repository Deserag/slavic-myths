package org.slavicmyths.dungeon;
import java.util.*;
import net.minecraft.server.level.*;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.network.chat.Component;
import net.neoforged.bus.api.*;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.registry.ModBlocks;

@EventBusSubscriber(modid="slavicmyths")
public final class TrialCaskets {
 private static final Map<TrialRewardRules.Key,DeferredHolder<Block,Block>> BLOCKS=new EnumMap<>(TrialRewardRules.Key.class);
 public static void init(){for(var key:TrialRewardRules.Key.values()){
  String id="trial_casket_"+(key.ordinal()+1);
  BLOCKS.put(key,ModBlocks.BLOCKS.register(id,()->new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).strength(-1,3600000).pushReaction(PushReaction.BLOCK).noLootTable())));
 }}
 public static Block block(TrialRewardRules.Key key){return BLOCKS.get(key).get();}
 public static TrialRewardRules.Key tier(Block block){for(var key:TrialRewardRules.Key.values())if(block==block(key))return key;return null;}
 @SubscribeEvent(priority=EventPriority.HIGHEST) public static void open(PlayerInteractEvent.RightClickBlock e){
  if(!(e.getLevel() instanceof ServerLevel w)||!(e.getEntity() instanceof ServerPlayer p))return;
  var tier=tier(w.getBlockState(e.getPos()).getBlock());if(tier==null)return;
  e.setCanceled(true);e.setCancellationResult(InteractionResult.SUCCESS);
  if(p.isSpectator()||p.isCreative()||!e.getItemStack().is(TrialKeys.item(tier))){p.displayClientMessage(Component.translatable("trial.casket.key"),true);return;}
  var records=DungeonRecords.get(w);String region=records.casketRegion(e.getPos(),tier);
  if(region==null||!TrialRegionalLoot.ready(region)){p.displayClientMessage(Component.translatable("trial.casket.unavailable"),true);return;}
  double luck=p.getAttributeValue(Attributes.LUCK);
  Random random=new Random(p.getRandom().nextLong());
  var rewards=TrialRewardRules.casket(tier,TrialRegionalLoot.registered(region),luck,random);
  if(rewards.isEmpty()||!records.consumeCasket(w,e.getPos(),tier))return;
  e.getItemStack().shrink(1);
  for(var r:rewards)Block.popResource(w,e.getPos(),new ItemStack(TrialRegionalLoot.item(r.id())));
  for(var item:org.slavicmyths.rpg.TrialRunes.rewards(tier,luck,random))Block.popResource(w,e.getPos(),item);
  for(var item:extras(region,tier,luck,random))Block.popResource(w,e.getPos(),item);
 }
 /** Independent small-loot pool; runes will have a separate roll rather than replacing accessories. */
 public static List<ItemStack> extras(String region,TrialRewardRules.Key tier,double luck,Random random){
  List<ItemStack> result=new ArrayList<>();int rolls=random.nextInt(4+tier.ordinal())+(random.nextDouble()<Math.min(.5,.05*Math.max(0,luck))?1:0);
  for(int i=0;i<rolls;i++){
   int roll=random.nextInt(100);Item item=roll<30?Items.ARROW:roll<48?Items.IRON_INGOT:roll<60?Items.GOLD_INGOT:roll<68?Items.EMERALD:roll<73?Items.GOLDEN_APPLE:roll<88?TrialRegionalLoot.item(region.equals("desert")?"desert_chitin":"winter_steel_ingot"):TrialRegionalLoot.item(region.equals("desert")?"solar_crystal":"silver_ingot");
   if(item!=Items.AIR)result.add(new ItemStack(item,item==Items.ARROW?8+random.nextInt(17):item==Items.GOLDEN_APPLE?1:1+random.nextInt(3)));
  }return List.copyOf(result);
 }
 private TrialCaskets(){}
}
