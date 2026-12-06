package org.slavicmyths.content.runes;
import org.slavicmyths.content.runes.Runes;
import org.slavicmyths.rpg.*;

import java.util.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.core.particles.ParticleTypes;
import net.neoforged.bus.api.*;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.*;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.registry.*;
import org.slavicmyths.combat.*;
import org.slavicmyths.dungeon.TrialRewardRules;

@EventBusSubscriber(modid="slavicmyths")
public final class TrialRunes {
 public static final List<String> IDS=List.of("trial_health","trial_guard","trial_might","trial_recovery","trial_tempering","trial_vitality","trial_blood","trial_fire","trial_ice","trial_toxin","trial_mor","trial_focus","trial_laceration","trial_frostbite","trial_poison","trial_stagger","trial_thunder","trial_ignition","trial_mastery","trial_fortress","trial_steel","trial_echo","trial_titan","trial_bastion","trial_elements","trial_time","trial_doom","trial_immortal");
 private static final Set<String> ARMOR=Set.of("trial_health","trial_guard","trial_tempering","trial_vitality","trial_fortress","trial_steel","trial_titan","trial_bastion","trial_immortal");
 private static final Set<String> WEAPON=Set.of("sword","dagger","spear","heavy","whip","bow","staff");
 private static final Map<String,DeferredHolder<Item,Item>> ITEMS=new LinkedHashMap<>();
 private static final Rarity[] RARITIES={Rarity.COMMON,Rarity.UNCOMMON,Rarity.RARE,Rarity.EPIC};
 private static int rank(String id){int n=IDS.indexOf(id);return n<5?0:n<12?1:n<21?2:3;}
 public static void init(){for(String id:IDS)ITEMS.put(id,ModItems.ITEMS.register("rune_"+id,()->new Item(new Item.Properties().rarity(RARITIES[rank(id)]))));}
 public static boolean rune(String id){return IDS.contains(id);}
 public static boolean supports(ItemStack s,String id){return rune(id)&&(ARMOR.contains(id)?Runes.armor(s):WEAPON.contains(Runes.category(s)));}
 private static boolean has(ItemStack s,String id){return supports(s,id)&&Runes.has(s,id);}
 private static final EquipmentSlot[] SLOTS={EquipmentSlot.HEAD,EquipmentSlot.CHEST,EquipmentSlot.LEGS,EquipmentSlot.FEET,EquipmentSlot.MAINHAND};
 // Deterministic single legendary selection: armor slots, then held weapon, in stable ID order.
 private static String legendary(ServerPlayer p,ItemStack weapon){for(var slot:SLOTS)for(String id:IDS)if(rank(id)==3&&has(slot==EquipmentSlot.MAINHAND?weapon:p.getItemBySlot(slot),id))return id;return "";}
 private static boolean active(ServerPlayer p,ItemStack s,String id){return has(s,id)&&(rank(id)<3||legendary(p,s).equals(id));}
 private static boolean armor(ServerPlayer p,String id){for(var slot:SLOTS)if(slot!=EquipmentSlot.MAINHAND&&active(p,p.getItemBySlot(slot),id))return true;return false;}
 public static int cooldown(ServerPlayer p,ItemStack s,int ticks){double reduction=active(p,s,"trial_time")?.5:has(s,"trial_mastery")?.3:has(s,"trial_focus")?.2:has(s,"trial_recovery")?.1:0;return ticks<=0?ticks:Math.max(1,(int)Math.ceil(ticks*(1-reduction)));}
 public static List<ItemStack> rewards(TrialRewardRules.Key key,double luck,Random random){
  int[][] weights={{65,30,4,1},{30,50,17,3},{10,35,40,15}};
  int[] w=weights[key.ordinal()].clone();int shift=(int)Math.min(10,Math.max(0,luck)*2);w[0]-=shift;w[3]+=shift;
  if(random.nextDouble()>=new double[]{.35,.65,1}[key.ordinal()])return List.of();
  int roll=random.nextInt(100),tier=0;while(tier<3&&roll>=w[tier])roll-=w[tier++];
  int selected=tier;var pool=IDS.stream().filter(id->rank(id)==selected).toList();
  return List.of(new ItemStack(ITEMS.get(pool.get(random.nextInt(pool.size()))).get()));
 }
 /** Socket loot uses the same conditional rarity weights, reweighted over compatible trial runes. */
 public static String compatibleReward(ItemStack stack,TrialRewardRules.Key key,int slots,Random random){
  int[][] weights={{65,30,4,1},{30,50,17,3},{10,35,40,15}};
  List<String> candidates=IDS.stream().filter(id->Runes.installationReason(1,Runes.capacity(stack),slots,List.of(),id,Runes.compatible(stack,id)).isEmpty()).toList();
  int[] w=weights[key.ordinal()].clone();
  for(int i=0;i<w.length;i++){int tier=i;if(candidates.stream().noneMatch(id->rank(id)==tier))w[i]=0;}
  int total=Arrays.stream(w).sum();if(total==0)return null;
  int draw=random.nextInt(total),tier=0;while(tier<3&&draw>=w[tier])draw-=w[tier++];
  int selected=tier;var pool=candidates.stream().filter(id->rank(id)==selected).toList();
  return pool.get(random.nextInt(pool.size()));
 }
 private static boolean hostile(ServerPlayer p,LivingEntity t){return t!=p&&t.isAlive()&&!(t instanceof Player)&&p.level()==t.level()&&CombatTargeting.canAttack(p,t)&&CombatTargeting.isHostileTo(p,t)&&!CombatTargeting.sceneProtected(t)&&CombatTargeting.affiliation(t)==null;}
 private static boolean control(ServerPlayer p,LivingEntity t){return CombatTargeting.canControl(p,t)&&!CombatTargeting.controlResistant(t);}
 private static boolean eligible(ServerPlayer p){return p.isAlive()&&!p.isSpectator()&&!p.isCreative()&&!(p instanceof net.neoforged.neoforge.common.util.FakePlayer);}
 private static boolean primary(DamageSource s){return s.is(DamageTypes.PLAYER_ATTACK)||s.is(DamageTypeTags.IS_PROJECTILE)||s.getMsgId().endsWith("weapon_skill")||s.getMsgId().equals("kalin_sabre");}
 // Delayed arrows use the weapon captured at launch, never the current hand.
 private static ItemStack weapon(ServerPlayer p,DamageSource source){
  if(source.getDirectEntity() instanceof org.slavicmyths.combat.WeaponProjectile thrown)return thrown.getPickupItemStackOrigin();
  if(source.getDirectEntity() instanceof net.minecraft.world.entity.projectile.AbstractArrow arrow){
   var snapshot=org.slavicmyths.item.ItemState.snapshot(p.registryAccess(),arrow.getPersistentData().getCompound("SlavicBow"));
   return !snapshot.isEmpty()?snapshot:arrow.getWeaponItem()==null?ItemStack.EMPTY:arrow.getWeaponItem();
  }
  return p.getMainHandItem();
 }
 private record Origin(ServerPlayer owner,ItemStack weapon){}
 private static final String POISON_ORIGIN="TrialPoisonOrigin";
 private static void rememberPoison(LivingEntity target,ServerPlayer p,ItemStack weapon){
  var tag=new net.minecraft.nbt.CompoundTag();tag.putUUID("Owner",p.getUUID());tag.put("Weapon",weapon.saveOptional(p.registryAccess()));target.getPersistentData().put(POISON_ORIGIN,tag);
 }
 @SubscribeEvent public static void effect(MobEffectEvent.Added e){
  if(!e.getEffectInstance().getEffect().equals(MobEffects.POISON)||e.getEntity().level().isClientSide)return;
  if(e.getEffectSource() instanceof ServerPlayer p)rememberPoison(e.getEntity(),p,p.getMainHandItem());
  else e.getEntity().getPersistentData().remove(POISON_ORIGIN);
 }
 private static Origin origin(LivingEntity target,DamageSource source){
  if(source.is(net.neoforged.neoforge.common.NeoForgeMod.POISON_DAMAGE)&&target.hasEffect(MobEffects.POISON)){
   var tag=target.getPersistentData().getCompound(POISON_ORIGIN);
   if(tag.hasUUID("Owner")&&target.level() instanceof net.minecraft.server.level.ServerLevel level){
    var p=level.getServer().getPlayerList().getPlayer(tag.getUUID("Owner"));
    if(p!=null&&(source.getEntity()==null||source.getEntity()==p))return new Origin(p,org.slavicmyths.item.ItemState.snapshot(p.registryAccess(),tag.getCompound("Weapon")));
   }
  }
  return source.getEntity() instanceof ServerPlayer p?new Origin(p,weapon(p,source)):null;
 }
 private static boolean roll(ServerPlayer p,double chance){return p.getRandom().nextDouble()<chance;}
 private static String element(DamageSource s){if(s.is(net.neoforged.neoforge.common.NeoForgeMod.POISON_DAMAGE))return "toxin";String n=s.getMsgId();if(n.equals("cut")||n.equals("slavic_cut")||n.contains("bleed"))return "blood";if(n.contains("poison")||n.contains("venom"))return "toxin";if(n.contains("mor")&&!n.contains("morozko"))return "mor";if(s.is(DamageTypeTags.IS_FIRE)||n.contains("fire")||n.contains("burn")||n.contains("ember"))return "fire";if(n.contains("frost")||n.contains("morozko")||s.is(DamageTypes.FREEZE))return "ice";if(n.contains("lightning")||n.equals("trial_thunder"))return "thunder";return "";}
 @SubscribeEvent(priority=EventPriority.LOWEST) public static void damage(LivingDamageEvent.Pre e){
  var origin=origin(e.getEntity(),e.getSource());if(e.getNewDamage()<=0||origin==null)return;var p=origin.owner();
  if(!eligible(p)||!hostile(p,e.getEntity())||e.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY))return;
  var s=e.getSource();var w=origin.weapon();boolean direct=primary(s);String el=element(s);double mult=1;
  if(direct&&has(w,"trial_might"))mult+=.1;
  if(Set.of("fire","ice","thunder").contains(el)&&active(p,w,"trial_elements"))mult+=.5;
  else if(Set.of("blood","toxin","mor").contains(el)&&active(p,w,"trial_doom"))mult+=.75;
  else if(!el.isEmpty()&&Set.of("blood","toxin","mor","fire","ice").contains(el)&&has(w,"trial_"+el))mult+=.3;
  if(direct&&active(p,w,"trial_echo")&&roll(p,.15))mult*=2;
  e.setNewDamage((float)(e.getNewDamage()*mult));
 }
 @SubscribeEvent public static void hit(LivingDamageEvent.Post e){
  if(e.getNewDamage()<=0||!(e.getSource().getEntity() instanceof ServerPlayer p)||!eligible(p)||!primary(e.getSource())||!hostile(p,e.getEntity()))return;
  var t=e.getEntity();var w=weapon(p,e.getSource());
  if(has(w,"trial_laceration")&&roll(p,.25))RareBleedEffect.applyRune(p,t);
  if(has(w,"trial_frostbite")&&roll(p,.25)&&control(p,t))t.addEffect(new MobEffectInstance(ModEffects.AUKA_FROST,100,0),p);
  if(has(w,"trial_poison")&&roll(p,.25)&&t.addEffect(new MobEffectInstance(MobEffects.POISON,100,1),p))rememberPoison(t,p,w);
  if(has(w,"trial_stagger")&&roll(p,.15)&&control(p,t))t.addEffect(new MobEffectInstance(ModEffects.DISORIENTATION,40,0),p);
  if(has(w,"trial_ignition")&&roll(p,.25)){t.igniteForSeconds(6);t.addEffect(new MobEffectInstance(ModEffects.SOLAR_BURN,100,0),p);}
  if(has(w,"trial_thunder")&&roll(p,.20)){t.hurt(MythDamageSources.periodic("trial_thunder",p),6);p.serverLevel().sendParticles(ParticleTypes.ELECTRIC_SPARK,t.getX(),t.getY()+1,t.getZ(),20,.3,.5,.3,.1);}
 }
 private static ResourceLocation modifierId(String id){return ResourceLocation.fromNamespaceAndPath("slavicmyths","trial_"+id);}
 private static void mod(ServerPlayer p,net.minecraft.core.Holder<Attribute> attr,String key,double amount,AttributeModifier.Operation op){
  var a=p.getAttribute(attr);if(a==null)return;var id=modifierId(key);var old=a.getModifier(id);if(old!=null&&old.amount()==amount)return;if(old!=null)a.removeModifier(id);if(amount!=0)a.addTransientModifier(new AttributeModifier(id,amount,op));
 }
 @SubscribeEvent public static void tick(PlayerTickEvent.Post e){
  if(!(e.getEntity() instanceof ServerPlayer p))return;
  mod(p,Attributes.MAX_HEALTH,"flat_health",armor(p,"trial_health")?4:0,AttributeModifier.Operation.ADD_VALUE);
  mod(p,Attributes.MAX_HEALTH,"percent_health",armor(p,"trial_titan")?1:armor(p,"trial_fortress")?.3:armor(p,"trial_vitality")?.15:0,AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
  mod(p,Attributes.ARMOR,"flat_armor",armor(p,"trial_steel")?8:armor(p,"trial_guard")?2:0,AttributeModifier.Operation.ADD_VALUE);
  mod(p,Attributes.ARMOR,"percent_armor",armor(p,"trial_bastion")?1:0,AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
  mod(p,Attributes.ARMOR_TOUGHNESS,"toughness",armor(p,"trial_tempering")?2:0,AttributeModifier.Operation.ADD_VALUE);
  if(p.getHealth()>p.getMaxHealth())p.setHealth(p.getMaxHealth());
 }
 @SubscribeEvent(priority=EventPriority.LOWEST) public static void rescue(LivingDeathEvent e){
  if(!(e.getEntity() instanceof ServerPlayer p)||!armor(p,"trial_immortal")||e.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY))return;
  long now=p.serverLevel().getServer().overworld().getGameTime();var data=PathData.data(p);if(data.getLong("TrialImmortalUntil")>now)return;
  data.putLong("TrialImmortalUntil",now+6000);e.setCanceled(true);p.setHealth(p.getMaxHealth()*.3F);
 }
 private TrialRunes(){}
}
