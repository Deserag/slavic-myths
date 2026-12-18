package org.slavicmyths.content.weapons.marine;
import net.minecraft.nbt.CompoundTag;
import org.slavicmyths.rewards.BossWeaponRewardRules;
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

/** Independent first victory guarantee and non-duplicate collection per boss and credited player. */
@EventBusSubscriber(modid="slavicmyths")
public final class SeaRelicWeaponLoot {
 private enum Pool {
  CAPTAIN(SeaRelicSpec.CAPTAIN_SABRE,SeaRelicSpec.DEAD_CREW_HOOK,60),
  NAVIGATOR(SeaRelicSpec.LOST_SOUL_HARPOON,SeaRelicSpec.LOST_SOUL_LANTERN,55),
  ABYSS(SeaRelicSpec.ABYSS_HAND,SeaRelicSpec.SUNKEN_SCEPTER,55);
  final SeaRelicSpec first,second;final int firstWeight;
  Pool(SeaRelicSpec first,SeaRelicSpec second,int firstWeight){this.first=first;this.second=second;this.firstWeight=firstWeight;}
  SeaRelicSpec choose(int choice){return choice==0?first:second;}
 }
 private static CompoundTag ledger(ServerPlayer p){
  var d=p.getPersistentData();if(!d.contains(Player.PERSISTED_NBT_TAG,10))d.put(Player.PERSISTED_NBT_TAG,new CompoundTag());
  var root=d.getCompound(Player.PERSISTED_NBT_TAG);if(!root.contains("SeaRelicFirstVictories",10))root.put("SeaRelicFirstVictories",new CompoundTag());
  return root.getCompound("SeaRelicFirstVictories");
 }
 @SubscribeEvent public static void drop(LivingDropsEvent event){
  var boss=event.getEntity();if(boss.level().isClientSide||boss.isAlive()||!boss.level().getGameRules().getBoolean(GameRules.RULE_DOMOBLOOT))return;
  ServerPlayer p=event.getSource().getEntity() instanceof ServerPlayer direct?direct:boss.getKillCredit() instanceof ServerPlayer credited?credited:null;
  if(p==null||!p.isAlive()||p.isCreative()||p.isSpectator()||p instanceof net.neoforged.neoforge.common.util.FakePlayer||p.level()!=boss.level())return;
  Pool pool=boss instanceof Helmsman h?(h.navigator()?Pool.NAVIGATOR:Pool.CAPTAIN):boss instanceof AbyssLord?Pool.ABYSS:null;
  if(pool==null)return;
  switch(pool){
   case CAPTAIN -> { material(event,"captain_soul",1,1); material(event,"cursed_steel",8,14); material(event,"spectral_chain_link",4,8); material(event,"captain_seal",1,1); }
   case NAVIGATOR -> { material(event,"navigator_soul",1,1); material(event,"spectral_pearl",6,10); material(event,"dead_sea_shard",8,12); material(event,"navigator_seal",1,1); }
   case ABYSS -> { material(event,"mor_abyss_core",1,1); material(event,"infected_tentacle",6,12); material(event,"mor_scale",12,20); material(event,"depth_pressure_crystal",4,8); material(event,"infected_prismarine",16,32); material(event,"sunken_kingdom_seal",1,1); }
  }
  var state=ledger(p);
  String maskKey=pool.name()+"IssuedMask";
  int mask=state.getInt(maskKey)&3;
  // Preserve the old first-victory flag: existing saves keep their repeat chance.
  if(!BossWeaponRewardRules.drops(state.getBoolean(pool.name())||mask!=0,30,boss.getRandom().nextInt(100)))return;
  int choice=BossWeaponRewardRules.chooseTwo(mask,pool.firstWeight,boss.getRandom().nextInt(100));
  var spec=pool.choose(choice);var item=new ItemEntity(boss.level(),boss.getX(),boss.getY()+.8,boss.getZ(),new ItemStack(SeaRelicWeapons.item(spec)));
  item.setDefaultPickUpDelay();event.getDrops().add(item);
  state.putBoolean(pool.name(),true);
  state.putInt(maskKey,BossWeaponRewardRules.record(mask,choice));
 }
 private static void material(LivingDropsEvent event,String id,int min,int max){
  var boss=event.getEntity();int count=min+boss.getRandom().nextInt(max-min+1);
  var drop=new ItemEntity(boss.level(),boss.getX(),boss.getY()+.8,boss.getZ(),new ItemStack(SeaRelicMaterials.item(id),count));
  drop.setDefaultPickUpDelay();event.getDrops().add(drop);
 }
 private SeaRelicWeaponLoot(){}
}
