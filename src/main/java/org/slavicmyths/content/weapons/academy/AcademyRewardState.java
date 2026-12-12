package org.slavicmyths.content.weapons.academy;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.effect.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import org.slavicmyths.registry.ModEffects;

@EventBusSubscriber(modid="slavicmyths")
public final class AcademyRewardState {
 static final String RING_SWITCH="AcademyRingSwitch",ARMOR_SWITCH="AcademyArmorSwitch";
 static final EquipmentSlot[] SLOTS={EquipmentSlot.HEAD,EquipmentSlot.CHEST,EquipmentSlot.LEGS,EquipmentSlot.FEET};
 public static long now(ServerPlayer p){return p.getServer().overworld().getGameTime();}
 public static CompoundTag ledger(ServerPlayer p){
  var d=p.getPersistentData();if(!d.contains(Player.PERSISTED_NBT_TAG,10))d.put(Player.PERSISTED_NBT_TAG,new CompoundTag());
  var root=d.getCompound(Player.PERSISTED_NBT_TAG);if(!root.contains("AcademyRewards",10))root.put("AcademyRewards",new CompoundTag());return root.getCompound("AcademyRewards");
 }
 static AcademyRewardMode armor(ServerPlayer p){return ledger(p).getBoolean("Devourer")?AcademyRewardMode.DEVOURER:AcademyRewardMode.CREATOR;}
 static AcademyRewardMode ring(ServerPlayer p){return AcademyRewardMode.RING_MODES.get(Math.floorMod(ledger(p).getInt("Ring"),6));}
 public static AcademyRewardMode active(ServerPlayer p){
  var spec=AcademyRewards.spec(p.getMainHandItem());if(spec!=null)return spec==AcademyWeaponSpec.RING?ring(p):spec.initial;
  return p.getMainHandItem().isEmpty()&&p.getOffhandItem().isEmpty()&&AcademyRewards.full(p)?armor(p):null;
 }
 static void sync(ServerPlayer p,ItemStack stack,AcademyRewardMode mode){
  var t=stack.getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag();var before=t.copy();
  t.putString(AcademyRewards.MODE,mode.name());
  for(var skill:mode.skills())t.putLong(skill.key(),ledger(p).getLong(skill.key()));
  t.putLong(RING_SWITCH,ledger(p).getLong(RING_SWITCH));t.putLong(ARMOR_SWITCH,ledger(p).getLong(ARMOR_SWITCH));
  if(!t.equals(before))stack.set(DataComponents.CUSTOM_DATA,CustomData.of(t));
 }
 public static void switchMode(ServerPlayer p){
  if(!p.isAlive()||p.isSpectator()||p.containerMenu!=p.inventoryMenu||p.isUsingItem()||p.hasEffect(org.slavicmyths.entity.boss.end.chernorizets.ChernorizetsContent.SILENCE))return;
  var d=ledger(p);long n=now(p);
  if(AcademyRewards.spec(p.getMainHandItem())==AcademyWeaponSpec.RING){
   if(d.getLong(RING_SWITCH)>n)return;var m=AcademyRewardMode.nextRing(ring(p),p.getRandom().nextInt(5));
   p.displayClientMessage(net.minecraft.network.chat.Component.translatable("message.slavicmyths.academy.form."+m.name().toLowerCase(java.util.Locale.ROOT)),true);d.putInt("Ring",AcademyRewardMode.RING_MODES.indexOf(m));d.putLong(RING_SWITCH,n+AcademyRewardMode.RING_SWITCH_TICKS);sync(p,p.getMainHandItem(),m);
  }else if(AcademyRewards.full(p)){
   if(d.getLong(ARMOR_SWITCH)>n)return;d.putBoolean("Devourer",!d.getBoolean("Devourer"));d.putLong(ARMOR_SWITCH,n+AcademyRewardMode.ARMOR_SWITCH_TICKS);
   p.displayClientMessage(net.minecraft.network.chat.Component.translatable("message.slavicmyths.academy.form."+armor(p).name().toLowerCase(java.util.Locale.ROOT)),true);
   for(var slot:SLOTS)sync(p,p.getItemBySlot(slot),armor(p));
   if(armor(p)==AcademyRewardMode.DEVOURER){AcademyRewardSummons.clearCreator(p);flight(p,false);}
  }
 }
 private static void attribute(ServerPlayer p,net.minecraft.core.Holder<Attribute> type,String name,double value){
  var a=p.getAttribute(type);if(a==null)return;var id=ResourceLocation.fromNamespaceAndPath("slavicmyths","academy_set_"+name);
  var old=a.getModifier(id);if(old!=null&&old.amount()==value)return;
  a.removeModifier(id);if(value!=0)a.addTransientModifier(new AttributeModifier(id,value,AttributeModifier.Operation.ADD_VALUE));
 }
 private static void flight(ServerPlayer p,boolean allowed){
  var d=p.getPersistentData();var a=p.getAbilities();if(p.isCreative()||p.isSpectator()){d.remove("AcademyFlightGranted");return;}
  if(allowed&&!a.mayfly){d.putBoolean("AcademyFlightGranted",true);a.mayfly=true;p.onUpdateAbilities();}
  if(!allowed&&d.getBoolean("AcademyFlightGranted")){d.remove("AcademyFlightGranted");a.mayfly=false;a.flying=false;p.fallDistance=0;p.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING,200,0,false,false));p.onUpdateAbilities();}
 }
 @SubscribeEvent public static void tick(PlayerTickEvent.Post e){
  if(!(e.getEntity() instanceof ServerPlayer p))return;
  boolean full=p.isAlive()&&AcademyRewards.full(p),dev=full&&armor(p)==AcademyRewardMode.DEVOURER;
  attribute(p,Attributes.MAX_HEALTH,"health",full?(dev?40:20):0);
  attribute(p,Attributes.ARMOR,"armor",dev?8:0);
  attribute(p,Attributes.ARMOR_TOUGHNESS,"toughness",dev?6:0);
  attribute(p,Attributes.KNOCKBACK_RESISTANCE,"knockback",dev?.6:0);
  if(p.getHealth()>p.getMaxHealth())p.setHealth(p.getMaxHealth());
  flight(p,full&&!dev);
  if(full){p.removeEffect(ModEffects.VOID_BLIGHT);p.removeEffect(ModEffects.MOROVA_PLAGUE);if(dev&&p.tickCount%60==0)p.heal(2);}
  if(p.tickCount%5==0){
   var spec=AcademyRewards.spec(p.getMainHandItem());if(spec!=null)sync(p,p.getMainHandItem(),spec==AcademyWeaponSpec.RING?ring(p):spec.initial);
   if(full)for(var slot:SLOTS)sync(p,p.getItemBySlot(slot),armor(p));
  }
 }
 @SubscribeEvent public static void damage(LivingDamageEvent.Pre e){if(e.getEntity() instanceof ServerPlayer p&&AcademyRewards.full(p)&&armor(p)==AcademyRewardMode.DEVOURER&&!e.getSource().is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY))e.setNewDamage(e.getNewDamage()*.8F);}
 private AcademyRewardState(){}
}
