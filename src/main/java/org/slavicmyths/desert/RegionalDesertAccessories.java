package org.slavicmyths.desert;

import org.slavicmyths.content.weapons.desert.HalaSolarStaffItem;

import org.slavicmyths.content.weapons.desert.DesertWeaponTargeting;
import java.util.*;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.*;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.*;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.*;
import net.neoforged.bus.api.*;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.*;
import net.neoforged.neoforge.event.tick.*;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.combat.*;
import org.slavicmyths.item.FolkAccessoryItem;
import org.slavicmyths.registry.*;
import org.slavicmyths.rpg.PathData;
import org.slavicmyths.rpg.classes.ClassControl;

@EventBusSubscriber(modid="slavicmyths")
public final class RegionalDesertAccessories {
 public record Spec(String id,String slot,Rarity rarity){}
 public static final List<Spec> SPECS=List.of(
  new Spec("desert_traveler_headband","head",Rarity.UNCOMMON),
  new Spec("dune_belt","belt",Rarity.UNCOMMON),
  new Spec("chitin_necklace","necklace",Rarity.UNCOMMON),
  new Spec("scorching_sand_charm","charm",Rarity.UNCOMMON),
  new Spec("venom_blood_ring","ring",Rarity.UNCOMMON),
  new Spec("scorpion_sting_ring","ring",Rarity.RARE),
  new Spec("serpent_venom_necklace","necklace",Rarity.RARE),
  new Spec("solar_eye_headband","head",Rarity.RARE),
  new Spec("ant_queen_charm","charm",Rarity.RARE),
  new Spec("sandstorm_belt","belt",Rarity.RARE),
  new Spec("solar_burn_necklace","necklace",Rarity.RARE),
  new Spec("venom_lord_crown","head",Rarity.EPIC),
  new Spec("infected_wound_ring","ring",Rarity.EPIC),
  new Spec("scorching_sun_necklace","necklace",Rarity.EPIC),
  new Spec("sand_king_diadem","head",Rarity.EPIC),
  new Spec("royal_swarm_charm","charm",Rarity.EPIC));
 private static final Map<String,DeferredHolder<Item,Item>> ITEMS=new LinkedHashMap<>();
 private static final String P="RegionalDesert",POISON=P+"Poison",FIRE=P+"Fire",TOX=P+"Toxicity",WOUND=P+"Wound",BURN=P+"Burn";
 private static final Set<String> BLEED=Set.of("cut","rare_bleeding","wolf_cut");
 private static final Set<String> VENOM=Set.of("poison","indrik_poison","skarapeya_poison","skarapeya_black_blood","desert_poison");
 private static final Set<String> EXTRA=Set.of("desert_infected_wound","desert_sun_burn","desert_sand_vortex");
 private static final Set<String> FIRE_SKILL=Set.of("solar_magic","lamya_fire","fire_serpent","fire_wave","kupala_fire","mor_fire","ember_projectile","nether_fire");
 private static final Map<String,List<String>> TROPHIES=Map.of("indrik_zmey",List.of("serpent_venom_necklace"),"ant_queen",List.of("ant_queen_charm","royal_swarm_charm"),"sand_king",List.of("scorpion_sting_ring","sand_king_diadem"));
 public static void init(){for(var spec:SPECS)ITEMS.put(spec.id(),ModItems.ITEMS.register(spec.id(),()->new FolkAccessoryItem(new Item.Properties().rarity(spec.rarity()),spec.slot())));}
 public static Item item(String id){return ITEMS.get(id).get();}
 public static boolean wears(LivingEntity e,String id){return e!=null&&e.isAlive()&&!e.isSpectator()&&!FolkAccessoryItem.equipped(e,item(id)).isEmpty();}
 private static boolean eligible(ServerPlayer p){return p!=null&&p.isAlive()&&!p.isSpectator()&&!p.isCreative()&&!(p instanceof net.neoforged.neoforge.common.util.FakePlayer);}
 private static boolean valid(ServerPlayer p,LivingEntity t){return eligible(p)&&p!=t&&t.isAlive()&&p.level()==t.level()&&CombatTargeting.canAttack(p,t)&&!CombatTargeting.sceneProtected(t);}
 private static boolean hostile(ServerPlayer p,LivingEntity t){return valid(p,t)&&CombatTargeting.isHostileTo(p,t);}
 private static long now(LivingEntity e){return e.level().getGameTime();}
 private static long clock(ServerPlayer p){return p.server.overworld().getGameTime();}
 private static boolean ready(ServerPlayer p,String k){return PathData.data(p).getLong(P+k)<=clock(p);}
 private static void cd(ServerPlayer p,String k,int ticks){PathData.data(p).putLong(P+k,clock(p)+ticks);}
 private static String type(DamageSource s){return s.typeHolder().unwrapKey().map(k->k.location().getPath()).orElse(s.getMsgId());}
 private static boolean direct(DamageSource s){return s.getEntity()!=null&&s.getDirectEntity()!=null&&!EXTRA.contains(type(s))&&!BLEED.contains(type(s))&&!VENOM.contains(type(s))&&!s.is(DamageTypeTags.BYPASSES_INVULNERABILITY)&&!Set.of("on_fire","thorns","rune_echo","rune_execute","reward_reflection","winter_frostbite","solar_burn").contains(type(s));}
 private static boolean poisonEffect(Holder<MobEffect> e){return e==MobEffects.POISON||e.is(ModEffects.SKARAPEYA_BLOOD.getKey())||e.is(ModEffects.SKARAPEYA_STONE.getKey());}
 private static boolean poisoned(LivingEntity t){return t.hasEffect(MobEffects.POISON)||t.hasEffect(ModEffects.SKARAPEYA_BLOOD)||t.hasEffect(ModEffects.SKARAPEYA_STONE);}
 private static boolean bleeding(LivingEntity t){return t.hasEffect(ModEffects.CUT)||t.hasEffect(ModEffects.RARE_BLEED)||t.hasEffect(ModEffects.WOLF_CUT);}
 private static boolean poisonDamage(LivingEntity t,DamageSource s){return VENOM.contains(type(s))||s.is(DamageTypes.MAGIC)&&s.getEntity()==null&&t.hasEffect(MobEffects.POISON)&&!t.hasEffect(ModEffects.MOROVA_PLAGUE);}
 private static void track(LivingEntity t,String key,ServerPlayer p,long duration){var n=t.getPersistentData();n.putUUID(key,p.getUUID());n.putLong(key+"Until",now(t)+duration);}
 private static ServerPlayer owner(LivingEntity t,String key){
  var n=t.getPersistentData();if(!(t.level() instanceof ServerLevel w)||!n.hasUUID(key)||now(t)>=n.getLong(key+"Until"))return null;
  var p=w.getServer().getPlayerList().getPlayer(n.getUUID(key));if(p==null&&w.getEntity(n.getUUID(key)) instanceof ServerPlayer local)p=local;return valid(p,t)?p:null;
 }
 public static float poisonMultiplier(ServerPlayer p,LivingEntity t){float factor=1;
  if(wears(p,"venom_blood_ring"))factor*=1.3F;
  if(wears(p,"scorpion_sting_ring")){factor*=1.25F;if(poisoned(t)&&bleeding(t))factor*=1.3F;}
  if(wears(p,"serpent_venom_necklace"))factor*=1.35F;
  if(wears(p,"venom_lord_crown")&&owner(t,TOX)==p)factor*=1+.15F*Math.clamp(t.getPersistentData().getInt(TOX+"Stacks"),0,5);
  return factor;
 }
 private static float bleedMultiplier(ServerPlayer p,LivingEntity t){return wears(p,"scorpion_sting_ring")?1.25F*(poisoned(t)&&bleeding(t)?1.3F:1):1;}
 public static boolean slowImmune(LivingEntity t,Holder<MobEffect> effect){return wears(t,"desert_traveler_headband")&&effect==MobEffects.MOVEMENT_SLOWDOWN&&!effect.is(ClassControl.PROTECTED);}
 @SubscribeEvent(priority=EventPriority.HIGH) public static void effect(MobEffectEvent.Added e){
  var t=e.getEntity();var instance=e.getEffectInstance();if(t.level().isClientSide||instance==null||instance.isInfiniteDuration()||!poisonEffect(instance.getEffect())||instance.getEffect().is(ClassControl.PROTECTED))return;
  Entity source=e.getEffectSource();if(source instanceof Projectile shot)source=shot.getOwner();
  if(source instanceof AntMinionEntity ant&&ant.playerBound()&&t.level() instanceof ServerLevel w)source=w.getEntity(ant.ownerId());
  if(source instanceof ServerPlayer p&&valid(p,t)&&wears(p,"serpent_venom_necklace"))instance.duration=Math.max(1,(int)Math.ceil(instance.getDuration()*1.5));
  if(wears(t,"chitin_necklace"))instance.duration=Math.max(1,(int)Math.ceil(instance.getDuration()*.7));
  var old=e.getOldEffectInstance();if(old!=null&&(old.getAmplifier()>instance.getAmplifier()||old.getAmplifier()==instance.getAmplifier()&&old.getDuration()>=instance.getDuration()))return;
  var n=t.getPersistentData();n.remove(POISON);n.remove(POISON+"Until");
  if(source instanceof ServerPlayer p&&valid(p,t)){
   track(t,POISON,p,instance.getDuration());
   if(wears(p,"venom_lord_crown")){int count=owner(t,TOX)==p?n.getInt(TOX+"Stacks"):0;n.putInt(TOX+"Stacks",Math.min(5,count+1));track(t,TOX,p,200);}
  }
 }
 public static double solarRadius(ServerPlayer p,double radius){return wears(p,"scorching_sun_necklace")?radius*1.3:radius;}
 public static float solarSkill(ServerPlayer p,float damage){float n=wears(p,"scorching_sun_necklace")?damage*1.35F:damage;return wears(p,"solar_eye_headband")&&p.level().isDay()&&p.level().canSeeSky(p.blockPosition())?n*1.25F:n;}
 public static boolean sandSurface(LivingEntity p){
  var s=p.level().getBlockState(p.blockPosition().below());var id=BuiltInRegistries.BLOCK.getKey(s.getBlock());String name=id.getPath();
  return s.is(net.minecraft.tags.BlockTags.SAND)||s.is(Blocks.SOUL_SAND)||s.is(Blocks.SOUL_SOIL)||name.contains("sandstone")||id.getNamespace().equals("slavicmyths")&&(name.contains("sand")&&!name.contains("stairs")&&!name.contains("slab"));
 }
 private static void speed(ServerPlayer p,double amount){var a=p.getAttribute(Attributes.MOVEMENT_SPEED);if(a==null)return;var k=ResourceLocation.fromNamespaceAndPath("slavicmyths","dune_belt_speed");var old=a.getModifier(k);if(old!=null&&old.amount()==amount)return;a.removeModifier(k);if(amount!=0)a.addTransientModifier(new AttributeModifier(k,amount,AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));}
 private static boolean fireAccessory(ServerPlayer p){return wears(p,"scorching_sand_charm")||wears(p,"solar_burn_necklace")||wears(p,"scorching_sun_necklace");}
 public static void ignite(ServerPlayer p,LivingEntity t,int ticks){
  if(!valid(p,t)||t.fireImmune()||t.hasEffect(MobEffects.FIRE_RESISTANCE))return;
  boolean already=t.isOnFire()&&owner(t,FIRE)!=null;int duration=(int)Math.ceil(ticks*(wears(p,"solar_burn_necklace")?1.5:1)*(wears(p,"scorching_sun_necklace")?1.5:1));
  t.setRemainingFireTicks(Math.max(t.getRemainingFireTicks(),duration));if(!fireAccessory(p))return;track(t,FIRE,p,t.getRemainingFireTicks());
  if(already&&wears(p,"scorching_sun_necklace")&&ready(p,"SunBurn")){cd(p,"SunBurn",300);track(t,BURN,p,101);t.getPersistentData().putLong(BURN+"Next",now(t)+20);}
 }
 @SubscribeEvent public static void incoming(LivingIncomingDamageEvent e){
  var t=e.getEntity();var s=e.getSource();if(t.level().isClientSide||e.getAmount()<=0||s.is(DamageTypeTags.BYPASSES_INVULNERABILITY))return;float n=e.getAmount();
  if(poisonDamage(t,s)){
   if(wears(t,"chitin_necklace"))n*=.7F;
   ServerPlayer p=s.getEntity() instanceof ServerPlayer from&&valid(from,t)?from:owner(t,POISON);
   if(p!=null)n*=poisonMultiplier(p,t);
   if(s.is(DamageTypes.MAGIC)&&s.getEntity()==null&&t.hasEffect(MobEffects.POISON))n=Math.min(n,Math.max(0,t.getHealth()-1));
  }
  if(BLEED.contains(type(s))&&s.getEntity() instanceof ServerPlayer p&&valid(p,t))n*=bleedMultiplier(p,t);
  if(s.is(DamageTypes.ON_FIRE)){var p=owner(t,FIRE);if(p!=null){if(wears(p,"scorching_sand_charm"))n*=1.25F;if(wears(p,"solar_burn_necklace"))n*=1.4F;}}
  if(s.getEntity() instanceof ServerPlayer p&&valid(p,t)&&direct(s)){
   if(wears(p,"solar_burn_necklace")&&t.isOnFire())n*=1.15F;
   if(FIRE_SKILL.contains(type(s)))n=solarSkill(p,n);
   else if(!(p.getMainHandItem().getItem() instanceof HalaSolarStaffItem)&&wears(p,"solar_eye_headband")&&p.level().isDay()&&p.level().canSeeSky(p.blockPosition())&&org.slavicmyths.accessories.EarlyAccessories.magic(s))n*=1.25F;
  }
  e.setAmount(n);
 }
 private record Vortex(ServerLevel world,UUID owner,Vec3 center,long until,long next){}
 private static final Map<UUID,Vortex> VORTICES=new HashMap<>();
 @SubscribeEvent public static void hit(LivingDamageEvent.Post e){
  var t=e.getEntity();var s=e.getSource();if(e.getNewDamage()<=0||t.level().isClientSide||!direct(s))return;
  if(s.getEntity() instanceof ServerPlayer p&&valid(p,t)){
   if(fireAccessory(p)&&!t.fireImmune()&&!t.hasEffect(MobEffects.FIRE_RESISTANCE)){
    if(s.getDirectEntity() instanceof net.minecraft.world.entity.projectile.AbstractArrow arrow&&arrow.isOnFire())ignite(p,t,100);
    else if(s.getDirectEntity()==p&&s.is(DamageTypes.PLAYER_ATTACK)){
     var enchant=p.registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT).getHolderOrThrow(net.minecraft.world.item.enchantment.Enchantments.FIRE_ASPECT);
     int level=net.minecraft.world.item.enchantment.EnchantmentHelper.getItemEnchantmentLevel(enchant,p.getMainHandItem());if(level>0)ignite(p,t,80*level);
    }
   }
   if(wears(p,"infected_wound_ring")&&poisoned(t)&&bleeding(t)&&ready(p,"Wound")){cd(p,"Wound",400);track(t,WOUND,p,101);t.getPersistentData().putLong(WOUND+"Next",now(t)+20);}
   if(wears(p,"sand_king_diadem")&&ready(p,"Vortex")){var n=PathData.data(p);int count=n.getInt(P+"Hits")+1;n.putInt(P+"Hits",count%5);if(count>=5){cd(p,"Vortex",500);VORTICES.put(p.getUUID(),new Vortex(p.serverLevel(),p.getUUID(),t.position(),now(p)+81,now(p)+20));}}
  }
  if(t instanceof ServerPlayer p&&s.getEntity() instanceof LivingEntity a&&hostile(p,a)&&wears(p,"sandstorm_belt")&&ready(p,"Storm")&&p.getRandom().nextFloat()<.2F){
   cd(p,"Storm",500);for(var enemy:p.serverLevel().getEntitiesOfClass(LivingEntity.class,p.getBoundingBox().inflate(4),x->hostile(p,x)&&x.distanceToSqr(p)<=16&&CombatTargeting.canControl(p,x)&&!CombatTargeting.controlResistant(x))){enemy.addEffect(new MobEffectInstance(MobEffects.BLINDNESS,100),p);enemy.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,100),p);}p.serverLevel().sendParticles(net.minecraft.core.particles.ParticleTypes.POOF,p.getX(),p.getY()+.5,p.getZ(),40,2,.8,2,.04);
  }
 }
 @SubscribeEvent public static void heal(LivingHealEvent e){if(owner(e.getEntity(),WOUND)!=null)e.setAmount(e.getAmount()*.5F);}
 @SubscribeEvent public static void dots(EntityTickEvent.Post e){
  if(!(e.getEntity() instanceof LivingEntity t)||!(t.level() instanceof ServerLevel w))return;var n=t.getPersistentData();
  for(String key:List.of(WOUND,BURN)){if(!n.hasUUID(key))continue;var p=owner(t,key);if(p==null){n.remove(key);n.remove(key+"Until");n.remove(key+"Next");continue;}if(now(t)>=n.getLong(key+"Next")){n.putLong(key+"Next",now(t)+20);if(!key.equals(BURN)||!t.fireImmune()&&!t.hasEffect(MobEffects.FIRE_RESISTANCE))t.hurt(MythDamageSources.periodic(key.equals(WOUND)?"desert_infected_wound":"desert_sun_burn",p),key.equals(WOUND)?8:5);}}
  if(n.hasUUID(FIRE)&&!t.isOnFire()){n.remove(FIRE);n.remove(FIRE+"Until");}
 }
 @SubscribeEvent public static void tick(PlayerTickEvent.Post e){
  if(!(e.getEntity() instanceof ServerPlayer p))return;
  speed(p,wears(p,"dune_belt")&&sandSurface(p)?.3:0);
  if(slowImmune(p,MobEffects.MOVEMENT_SLOWDOWN))p.removeEffect(MobEffects.MOVEMENT_SLOWDOWN);
  var v=VORTICES.get(p.getUUID());if(v==null)return;if(!eligible(p)||p.level()!=v.world||now(p)>=v.until){VORTICES.remove(p.getUUID());return;}
  if(now(p)%5==0){for(var t:v.world.getEntitiesOfClass(LivingEntity.class,new AABB(v.center,v.center).inflate(5),x->hostile(p,x)&&x.position().distanceToSqr(v.center)<=25)){if(CombatTargeting.canControl(p,t)&&!CombatTargeting.controlResistant(t)){Vec3 d=v.center.subtract(t.position()).multiply(1,0,1);if(d.lengthSqr()>.1){d=d.normalize();t.push(d.x*.32,.04,d.z*.32);}}}v.world.sendParticles(net.minecraft.core.particles.ParticleTypes.POOF,v.center.x,v.center.y+.4,v.center.z,24,2,.3,2,.03);}
  if(now(p)>=v.next){for(var t:v.world.getEntitiesOfClass(LivingEntity.class,new AABB(v.center,v.center).inflate(5),x->hostile(p,x)&&x.position().distanceToSqr(v.center)<=25))t.hurt(MythDamageSources.periodic("desert_sand_vortex",p),6);VORTICES.put(p.getUUID(),new Vortex(v.world,v.owner,v.center,v.until,now(p)+20));}
 }
 private static int summon(ServerPlayer p,boolean royal,LivingEntity target){
  int count=royal?7:2,spawned=0;
  for(int i=0;i<count;i++){boolean flying=royal&&(i==4||i==5);var ant=(flying?AntContent.FLYING:AntContent.WORKER).get().create(p.serverLevel());if(ant==null)continue;double a=i*Math.PI*2/count;Vec3 at=p.position().add(Math.cos(a)*2,0,Math.sin(a)*2);ant.setPos(at);if(!p.serverLevel().noCollision(ant))continue;ant.bindAccessory(p,i,royal?800:500,royal&&i==6?60:30,royal&&i==6?12:8);if(target!=null)ant.command(target);if(p.serverLevel().addFreshEntity(ant))spawned++;}
  return spawned;
 }
 public static void royalSwarm(ServerPlayer p){if(eligible(p)&&wears(p,"royal_swarm_charm")&&ready(p,"Swarm")&&summon(p,true,DesertWeaponTargeting.trace(p,24).target())>0)cd(p,"Swarm",3600);}
 @SubscribeEvent(priority=EventPriority.LOWEST) public static void kill(LivingDeathEvent e){
  if(e.isCanceled()||!(e.getSource().getEntity() instanceof ServerPlayer p)||!eligible(p)||(!(e.getEntity() instanceof net.minecraft.world.entity.monster.Enemy)&&!CombatTargeting.isHostileTo(p,e.getEntity()))||CombatTargeting.affiliation(e.getEntity())!=null||CombatTargeting.sceneProtected(e.getEntity())||!wears(p,"ant_queen_charm")||!ready(p,"Ants")||p.getRandom().nextFloat()>=.3F)return;
  if(summon(p,false,null)>0)cd(p,"Ants",900);
 }
 @SubscribeEvent(priority=EventPriority.LOWEST) public static void drops(LivingDropsEvent e){
  if(e.isCanceled()||!(e.getSource().getEntity() instanceof ServerPlayer p)||!eligible(p)||!p.level().getGameRules().getBoolean(GameRules.RULE_DOMOBLOOT))return;var t=e.getEntity();var id=BuiltInRegistries.ENTITY_TYPE.getKey(t.getType());if(!id.getNamespace().equals("slavicmyths")||CombatTargeting.affiliation(t)!=null)return;
  for(String reward:TROPHIES.getOrDefault(id.getPath(),List.of()))e.getDrops().add(new ItemEntity(t.level(),t.getX(),t.getY(),t.getZ(),new ItemStack(item(reward))));
 }
 private RegionalDesertAccessories(){}
}
