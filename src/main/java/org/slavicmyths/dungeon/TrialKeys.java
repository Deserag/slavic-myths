package org.slavicmyths.dungeon;
import java.util.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.*;
import net.minecraft.world.item.enchantment.*;
import net.minecraft.world.level.GameRules;
import net.neoforged.bus.api.*;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.registry.ModItems;
@EventBusSubscriber(modid="slavicmyths")
public final class TrialKeys {
 private static final Map<TrialRewardRules.Key,DeferredHolder<Item,Item>> ITEMS=new EnumMap<>(TrialRewardRules.Key.class);
 private static final String PAID="SlavicTrialKeyRollPaid";
 public static void init(){register(TrialRewardRules.Key.NORMAL,"trial_key",Rarity.COMMON);register(TrialRewardRules.Key.UNCOMMON,"uncommon_trial_key",Rarity.UNCOMMON);register(TrialRewardRules.Key.LEGENDARY,"legendary_trial_key",Rarity.EPIC);TrialCaskets.init();}
 private static void register(TrialRewardRules.Key key,String id,Rarity rank){
  ITEMS.put(key,ModItems.ITEMS.register(id,()->new Item(new Item.Properties().rarity(rank)){
   @Override public void appendHoverText(ItemStack s,TooltipContext c,List<net.minecraft.network.chat.Component> lines,TooltipFlag f){lines.add(net.minecraft.network.chat.Component.translatable(getDescriptionId()+".desc"));}
  }));
 }
 public static Item item(TrialRewardRules.Key key){return ITEMS.get(key).get();}
 @SubscribeEvent(priority=EventPriority.LOWEST) public static void drops(LivingDropsEvent e){
  if(!TrialRegionalLoot.ENABLED)return;
  if(e.isCanceled()||!(e.getEntity().level() instanceof ServerLevel w)||!w.getGameRules().getBoolean(GameRules.RULE_DOMOBLOOT))return;
  var p=org.slavicmyths.content.accessories.PeacefulAccessories.lootOwner(e.getEntity(),e.getSource(),e.isRecentlyHit());
  if(p==null||p.isCreative()||p.isSpectator()||p instanceof net.neoforged.neoforge.common.util.FakePlayer||p.level()!=w)return;
  var mob=e.getEntity();var tag=mob.getPersistentData();if(tag.getBoolean(PAID))return;
  var enemy=DungeonRecords.get(w).keyEnemy(mob);if(enemy==null)return;
  var enchant=w.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.LOOTING);
  int looting=EnchantmentHelper.getItemEnchantmentLevel(enchant,p.getMainHandItem());
  double luck=p.getAttributeValue(Attributes.LUCK);tag.putBoolean(PAID,true);
  for(var key:DungeonRecords.get(w).keyRewards(mob,TrialRewardRules.keys(enemy,looting,luck,new Random(p.getRandom().nextLong()))))e.getDrops().add(new ItemEntity(w,mob.getX(),mob.getY(),mob.getZ(),new ItemStack(item(key))));
 }
 private TrialKeys(){}
}
