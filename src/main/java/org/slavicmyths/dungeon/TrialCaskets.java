package org.slavicmyths.dungeon;
import java.util.*;
import net.minecraft.server.level.*;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.*;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.alchemy.PotionContents;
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
  if(p.isSpectator()||p.isCreative()||p instanceof net.neoforged.neoforge.common.util.FakePlayer||!e.getItemStack().is(TrialKeys.item(tier))){p.displayClientMessage(Component.translatable("trial.casket.key"),true);return;}
  var records=DungeonRecords.get(w);String region=records.casketRegion(e.getPos(),tier);
  if(region==null||!TrialRegionalLoot.ready(region)){p.displayClientMessage(Component.translatable("trial.casket.unavailable"),true);return;}
  double luck=TrialRegionalLoot.rewardLuck(region,p.getAttributeValue(Attributes.LUCK));
  Random random=new Random(p.getRandom().nextLong());
  // Supplies are guaranteed. At most one regional accessory can be rolled.
  List<TrialRewardRules.Reward> rewards=accessory(tier,TrialRegionalLoot.registered(region),luck,random);
  // Prepare all independent pools before claiming the one-use block.
  List<ItemStack> drops=new ArrayList<>();
  for(var r:rewards)drops.add(new ItemStack(TrialRegionalLoot.item(r.id())));
  drops.addAll(runes(tier,luck,random));
  drops.addAll(extras(region,tier,luck,random));
  drops.addAll(TrialGearLoot.rewards(w,region,tier,random));
  if(!records.consumeCasket(w,e.getPos(),tier))return;
  e.getItemStack().shrink(1);
  for(var item:drops)Block.popResource(w,e.getPos(),item);
 }
 public static List<ItemStack> runes(TrialRewardRules.Key tier,double luck,Random random){
  return tier==TrialRewardRules.Key.LEGENDARY||random.nextBoolean()
      ?org.slavicmyths.content.runes.TrialRunes.rewards(tier,luck,random):List.of();
 }
 public static List<TrialRewardRules.Reward> accessory(TrialRewardRules.Key tier,List<TrialRewardRules.Reward> pool,double luck,Random random){
  int chance=switch(tier){case NORMAL->10;case UNCOMMON->25;case LEGENDARY->100;};
  if(random.nextInt(100)>=chance)return List.of();
  return TrialRewardRules.casket(tier,pool,luck,random).stream().limit(1).toList();
 }
 /** Independent small-loot pool, 1–3 / 2–4 / 3–5 stacks. */
 public static List<ItemStack> extras(String region,TrialRewardRules.Key tier,double luck,Random random){
  List<ItemStack> result=new ArrayList<>();
  int level=tier.ordinal(),rolls=1+level+random.nextInt(3);
  if(rolls<3+level&&random.nextDouble()<Math.min(.5,.05*Math.max(0,luck)))rolls++;
  int diamonds=new int[]{2,4,7}[level];
  for(int i=0;i<rolls;i++){
   int roll=random.nextInt(100);
   if(roll<18){
    var potions=List.of(Potions.HEALING,Potions.REGENERATION,Potions.FIRE_RESISTANCE,Potions.STRENGTH,Potions.SWIFTNESS,Potions.NIGHT_VISION,Potions.WATER_BREATHING,Potions.SLOW_FALLING);
    result.add(PotionContents.createItemStack(Items.POTION,potions.get(random.nextInt(potions.size()))));continue;
   }
   Item item;
   if(roll<40)item=List.of(Items.BREAD,Items.COOKED_BEEF,Items.COOKED_CHICKEN,Items.BAKED_POTATO,Items.COOKED_SALMON,Items.GOLDEN_CARROT).get(random.nextInt(6));
   else if(roll<53)item=Items.ARROW;
   else if(roll<65)item=List.of(Items.IRON_INGOT,Items.GOLD_INGOT,Items.COPPER_INGOT).get(random.nextInt(3));
   else if(roll<80)item=regionalMaterial(region,random);
   else if(roll<80+diamonds)item=Items.DIAMOND;
   else if(roll<90)item=Items.EMERALD;
   else if(roll<92)item=Items.GOLDEN_APPLE;
   else item=random.nextBoolean()?Items.TORCH:Items.EXPERIENCE_BOTTLE;
   int count=item==Items.ARROW||item==Items.TORCH?6+random.nextInt(7):
       item==Items.GOLDEN_APPLE||item==Items.DIAMOND?1:1+random.nextInt(3);
   result.add(new ItemStack(item,Math.min(count,item.getDefaultMaxStackSize())));
  }return List.copyOf(result);
 }
 private static Item regionalMaterial(String region,Random random){
  List<String> ids=switch(region){
   case "desert"->List.of("desert_chitin","solar_crystal","fiery_iron_ingot","fiery_gold_ingot");
   case "badlands"->List.of("agate","jasper","malachite","malachite_bronze_ingot","agate_gold_ingot","jasper_steel_ingot");
   case "winter"->List.of("winter_steel_ingot","silver_ingot");
   case "savanna"->List.of("steppe_ingot");
   default->List.of();
  };
  List<Item> pool=ids.stream().map(TrialRegionalLoot::item).filter(item->item!=Items.AIR).toList();
  return pool.isEmpty()?Items.IRON_INGOT:pool.get(random.nextInt(pool.size()));
 }
 private TrialCaskets(){}
}
