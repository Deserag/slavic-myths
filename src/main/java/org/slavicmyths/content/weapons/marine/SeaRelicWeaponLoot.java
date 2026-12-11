package org.slavicmyths.content.weapons.marine;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import org.slavicmyths.marine.cursedship.boss.Helmsman;
import org.slavicmyths.entity.boss.marine.abyss.AbyssLord;

/** One independent first victory guarantee per boss and credited survival player. */
@EventBusSubscriber(modid="slavicmyths")
public final class SeaRelicWeaponLoot {
 private enum Pool {
  CAPTAIN(SeaRelicSpec.CAPTAIN_SABRE,SeaRelicSpec.DEAD_CREW_HOOK,60),
  NAVIGATOR(SeaRelicSpec.LOST_SOUL_HARPOON,SeaRelicSpec.LOST_SOUL_LANTERN,55),
  ABYSS(SeaRelicSpec.ABYSS_HAND,SeaRelicSpec.SUNKEN_SCEPTER,55);
  final SeaRelicSpec first,second;final int firstWeight;
  Pool(SeaRelicSpec first,SeaRelicSpec second,int firstWeight){this.first=first;this.second=second;this.firstWeight=firstWeight;}
  SeaRelicSpec choose(int roll){return roll<firstWeight?first:second;}
 }
 private static CompoundTag ledger(ServerPlayer p){
  var d=p.getPersistentData();if(!d.contains(Player.PERSISTED_NBT_TAG,10))d.put(Player.PERSISTED_NBT_TAG,new CompoundTag());
  var root=d.getCompound(Player.PERSISTED_NBT_TAG);if(!root.contains("SeaRelicFirstVictories",10))root.put("SeaRelicFirstVictories",new CompoundTag());
  return root.getCompound("SeaRelicFirstVictories");
 }
 @SubscribeEvent public static void drop(LivingDropsEvent event){
  var boss=event.getEntity();if(boss.level().isClientSide||boss.isAlive()||!boss.level().getGameRules().getBoolean(GameRules.RULE_DOMOBLOOT))return;
  if(!(event.getSource().getEntity() instanceof ServerPlayer p)||p.isCreative()||p.isSpectator()||p.level()!=boss.level())return;
  Pool pool=boss instanceof Helmsman h?(h.navigator()?Pool.NAVIGATOR:Pool.CAPTAIN):boss instanceof AbyssLord?Pool.ABYSS:null;
  if(pool==null)return;var state=ledger(p);boolean first=!state.getBoolean(pool.name());
  if(!first&&boss.getRandom().nextInt(100)>=30)return;
  var spec=pool.choose(boss.getRandom().nextInt(100));var item=new ItemEntity(boss.level(),boss.getX(),boss.getY()+.8,boss.getZ(),new ItemStack(SeaRelicWeapons.item(spec)));
  item.setDefaultPickUpDelay();event.getDrops().add(item);state.putBoolean(pool.name(),true);
 }
 private SeaRelicWeaponLoot(){}
}
