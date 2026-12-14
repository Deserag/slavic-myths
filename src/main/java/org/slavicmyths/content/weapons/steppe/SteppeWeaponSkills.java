package org.slavicmyths.content.weapons.steppe;
import org.slavicmyths.entity.boss.savanna.SkarapeyaPoison;
import org.slavicmyths.entity.boss.savanna.DivCurse;


import java.util.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.particles.*;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.projectile.*;
import net.minecraft.world.item.*;
import net.minecraft.world.phys.*;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.effect.*;
import net.minecraft.sounds.*;
import net.minecraft.network.chat.Component;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.living.*;
import org.slavicmyths.combat.*;
import org.slavicmyths.content.weapons.steppe.SteppeWeapons.Kind;
import org.slavicmyths.combat.WeaponInputHandler.Action;
@EventBusSubscriber(modid="slavicmyths")
public final class SteppeWeaponSkills {
 private static final String POISON=SteppeWeaponState.PROJECTILE_POISON_KEY, CURSE=SteppeWeaponState.PROJECTILE_CURSE_KEY;
 private static final SteppeActionQueue<ServerPlayer, ServerLevel, ItemStack> TASKS =
   new SteppeActionQueue<>(new SteppeActionQueue.Access<ServerPlayer, ServerLevel, ItemStack>() {
    @Override public boolean alive(ServerPlayer p) { return p.isAlive(); }
    @Override public ServerLevel world(ServerPlayer p) { return p.serverLevel(); }
    @Override public ItemStack held(ServerPlayer p) { return p.getMainHandItem(); }
    @Override public boolean empty(ItemStack stack) { return stack.isEmpty(); }
    @Override public long now(ServerPlayer p) { return p.serverLevel().getGameTime(); }
   });
 static String poisonName(int n){return SteppeWeaponState.poisonName(n);}
 private static boolean legal(ServerPlayer p,LivingEntity x,boolean area) {
   return x!=null&&x!=p&&x.isAlive()&&x.level()==p.level()&&CombatTargeting.canAttack(p,x,area?CombatTargeting.Context.AREA:CombatTargeting.Context.DIRECT)&&(!area||CombatTargeting.isEnemy(p,x,CombatTargeting.Context.ACQUIRE)||x==p.getLastHurtMob()||x==p.getLastHurtByMob())&&p.hasLineOfSight(x);
 }
 private static String key(Kind k,Action a){return k.definition.cooldownKey(a.spec());}
 private static boolean ready(ServerPlayer p,Kind k,Action a){return p.getPersistentData().getLong(key(k,a))<=p.server.overworld().getGameTime();}
 private static void commit(ServerPlayer p,ItemStack s,Kind k,Action a,int cd,int wear) {
   p.getPersistentData().putLong(key(k,a),p.server.overworld().getGameTime()+org.slavicmyths.content.armor.end.EndArmorEffects.weaponCooldown(p,cd));
   if(k==Kind.SKARAPEYA_BLADE&&wear>0) {
     SteppeWeapons.poison(s,SteppeWeapons.poison(s)+1);
   }
   if(wear>0&&!p.hasInfiniteMaterials())s.hurtAndBreak(wear,p,EquipmentSlot.MAINHAND);
   p.swing(InteractionHand.MAIN_HAND,true);
 }
 private static void syncHud(ServerPlayer p){
  ItemStack s=p.getMainHandItem();Kind k=SteppeWeapons.kind(s);if(k==null)return;
  var old=s.getOrDefault(net.minecraft.core.component.DataComponents.CUSTOM_DATA,net.minecraft.world.item.component.CustomData.EMPTY).copyTag();
  boolean changed=false;
  for(String key:k.definition.cooldownKeys()){
   long ready=p.getPersistentData().getLong(key);
   if(old.getLong(key)!=ready){old.putLong(key,ready);changed=true;}
  }
  if(changed)s.set(net.minecraft.core.component.DataComponents.CUSTOM_DATA,net.minecraft.world.item.component.CustomData.of(old));
 }
 private static void schedule(ServerPlayer p, ItemStack s, int delay, java.util.function.Consumer<ServerPlayer> action) {
  TASKS.schedule(p, s, delay, action);
 }

 @SubscribeEvent
 public static void tick(PlayerTickEvent.Post event) {
  if (!(event.getEntity() instanceof ServerPlayer player)) return;
  syncHud(player);
  TASKS.tick(player);
 }

 @SubscribeEvent
 public static void logout(PlayerEvent.PlayerLoggedOutEvent event) {
  if (event.getEntity() instanceof ServerPlayer player) TASKS.clear(player);
 }
 private static Vec3 end(ServerPlayer p,double range) {
   Vec3 from=p.getEyePosition(),to=from.add(p.getLookAngle().scale(range));
   var b=p.serverLevel().clip(new ClipContext(from,to,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,p));
   return b.getType()==HitResult.Type.MISS?to:b.getLocation();
 }
 private static LivingEntity aim(ServerPlayer p,double range) {
   Vec3 from=p.getEyePosition(),to=end(p,range);
   return p.serverLevel().getEntitiesOfClass(LivingEntity.class,new AABB(from,to).inflate(1),x->legal(p,x,false)&&x.getBoundingBox().inflate(.3).clip(from,to).isPresent()).stream().min(Comparator.comparingDouble(x->x.distanceToSqr(p))).orElse(null);
 }
 private static void line(ServerPlayer p,Vec3 start,Vec3 end,boolean cursed) {
   int n=Math.min(90,Math.max(1,(int)(start.distanceTo(end)*4)));
   for(int i=0;i<=n;i++) {
     var v=start.lerp(end,(double)i/n);
     p.serverLevel().sendParticles(cursed?ParticleTypes.WITCH:ParticleTypes.CRIT,v.x,v.y,v.z,1,.02,.02,.02,0);
   }
 }
 private static final DustParticleOptions GOLD=new DustParticleOptions(new org.joml.Vector3f(.97F,.66F,.19F),1.1F), PURPLE=new DustParticleOptions(new org.joml.Vector3f(.66F,.19F,.89F),1.2F), GREEN=new DustParticleOptions(new org.joml.Vector3f(.48F,.93F,.12F),1.0F);
 private static void ring(ServerPlayer p,Vec3 at,double r,boolean cursed) {
   for(int i=0;i<48;i++) {
     double a=i*Math.PI/24;
     double y=.18+.12*Math.sin(a*6);
     var particle=cursed?(i%2==0?PURPLE:GREEN):GOLD;
     p.serverLevel().sendParticles(particle,at.x+Math.cos(a)*r,at.y+y,at.z+Math.sin(a)*r,1,0,0,0,0);
     if(i%6==0)p.serverLevel().sendParticles(cursed?ParticleTypes.WITCH:ParticleTypes.CRIT,at.x+Math.cos(a)*r*.9,at.y+.35,at.z+Math.sin(a)*r*.9,2,.1,.1,.1,0);
   }
 }
 private static void arc(ServerPlayer p,double r,double angle,boolean cursed) {
   Vec3 f=p.getLookAngle().multiply(1,0,1).normalize();
   if(f.lengthSqr()<.001)return;
   double base=Math.atan2(f.z,f.x);
   for(int i=0;i<=36;i++) {
     double a=base+Math.toRadians(-angle+2*angle*i/36.0);
     for(int j=0;j<3;j++) {
       double q=r*(.75+j*.12);
       p.serverLevel().sendParticles(cursed?(j==1?GREEN:PURPLE):GOLD,p.getX()+Math.cos(a)*q,p.getY()+.65+j*.17,p.getZ()+Math.sin(a)*q,1,0,0,0,0);
     }
   }
 }
 private static void melody(ServerPlayer p,int phase) {
   for(int i=0;i<14;i++) {
     double a=i*Math.PI/7+phase*.28;
     double r=1.1+i*.11;
     double y=.6+i*.09;
     p.serverLevel().sendParticles(i%2==0?GREEN:PURPLE,p.getX()+Math.cos(a)*r,p.getY()+y,p.getZ()+Math.sin(a)*r,1,0,0,0,0);
     if(i%4==0)p.serverLevel().sendParticles(ParticleTypes.NOTE,p.getX()+Math.cos(a)*r,p.getY()+y+.2,p.getZ()+Math.sin(a)*r,0,i/14.0,0,0,1);
   }
 }

 private static void poison(ServerPlayer p,LivingEntity x,int mode) {
   if(!legal(p,x,false)||!CombatTargeting.canControl(p,x)||CombatTargeting.controlResistant(x))return;
   switch(mode) {
     case 0->x.addEffect(timed(MobEffects.POISON,SteppeAbilityTuning.WEAPON_POISON_POISON));
     case 1->x.addEffect(timed(MobEffects.WITHER,SteppeAbilityTuning.WEAPON_POISON_WITHER));
     case 2->x.addEffect(timed(MobEffects.MOVEMENT_SLOWDOWN,SteppeAbilityTuning.WEAPON_POISON_MOVEMENT_SLOWDOWN));
     case 3->x.addEffect(timed(MobEffects.WEAKNESS,SteppeAbilityTuning.WEAPON_POISON_WEAKNESS));
     case 4->x.addEffect(timed(MobEffects.BLINDNESS,SteppeAbilityTuning.WEAPON_POISON_BLINDNESS));
     case 5,6->SkarapeyaPoison.apply(x,mode);
   }
 }
 private static void curse(ServerPlayer p,LivingEntity x,boolean auto) {
   if(!legal(p,x,false))return;
   int n=DivCurse.add(x,p.getUUID());
   p.serverLevel().sendParticles(ParticleTypes.ENCHANT,x.getX(),x.getY()+x.getBbHeight()+.4,x.getZ(),n*4,.3,.2,.3,.05);
   if(auto&&n==SteppeAbilityTuning.DIV_STAFF_DOOM_MARKS)doom(p,x);
 }
 private static void doom(ServerPlayer p,LivingEntity x) {
   if(DivCurse.ownedActiveMarks(x,p.getUUID())<SteppeAbilityTuning.DIV_STAFF_DOOM_MARKS)return;
   DivCurse.clear(x);
   Vec3 at=x.position();
   ring(p,at,SteppeAbilityTuning.DIV_DOOM_RADIUS,true);
   schedule(p,null,SteppeAbilityTuning.DIV_DOOM_DELAY,owner-> {
     ring(owner,at,SteppeAbilityTuning.DIV_DOOM_RADIUS,true);
     line(owner,at.add(0,5,0),at,true);
     for(var t:owner.serverLevel().getEntitiesOfClass(LivingEntity.class,new AABB(at,at).inflate(SteppeAbilityTuning.DIV_DOOM_RADIUS),v->legal(owner,v,true)||v==x&&legal(owner,v,false)))if(t.position().distanceToSqr(at)<=SteppeAbilityTuning.DIV_DOOM_RADIUS_SQ)t.hurt(MythDamageSources.caused("steppe_weapon_skill",owner),SteppeAbilityTuning.DIV_DOOM_DAMAGE);
   });
 }
 private static void hit(ServerPlayer p,LivingEntity x,float damage,int venom,boolean mark,boolean auto) {
   if(!legal(p,x,false))return;
   if(x.hurt(MythDamageSources.caused("steppe_weapon_skill",p),damage)) {
     if(venom>=0)poison(p,x,venom);
     if(mark)curse(p,x,auto);
   }
 }
 private static void area(ServerPlayer p,Vec3 at,double r,double angle,float d,int venom,boolean mark) {
   Vec3 f=p.getLookAngle().multiply(1,0,1).normalize();
   for(var x:p.serverLevel().getEntitiesOfClass(LivingEntity.class,new AABB(at,at).inflate(r),t->legal(p,t,true)&&t.distanceToSqr(at)<=r*r)) {
     Vec3 delta=x.position().subtract(at).multiply(1,0,1).normalize();
     if(angle>=180||f.dot(delta)>=Math.cos(Math.toRadians(angle)))hit(p,x,d,venom,mark,true);
   }
   if(at.distanceToSqr(p.position())<.01&&angle<180)arc(p,r,angle,venom>=0||mark);
   else ring(p,at,r,venom>=0||mark);
 }
 private static void wave(ServerPlayer p,double range,float d,int venom,boolean mark,boolean auto,int pierce) {
   Vec3 from=p.getEyePosition(),to=end(p,range);
   line(p,from,to,venom>=0||mark);
   p.serverLevel().getEntitiesOfClass(LivingEntity.class,new AABB(from,to).inflate(1),x->legal(p,x,false)&&x.getBoundingBox().inflate(.35).clip(from,to).isPresent()).stream().sorted(Comparator.comparingDouble(x->x.distanceToSqr(p))).limit(pierce).forEach(x->hit(p,x,d,venom,mark,auto));
 }
 private static boolean dash(ServerPlayer p,LivingEntity target,double distance) {
   if(target==null)return false;
   Vec3 delta=target.position().subtract(p.position()).multiply(1,0,1);
   if(delta.length()<2)return true;
   Vec3 step=delta.normalize().scale(Math.min(distance,delta.length()-1.6));
   for(double f=1;f>.1;f-=.1) {
     Vec3 v=step.scale(f);
     if(p.serverLevel().noCollision(p,p.getBoundingBox().move(v))&&p.serverLevel().clip(new ClipContext(p.getEyePosition(),p.getEyePosition().add(v),ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,p)).getType()==HitResult.Type.MISS) {
       p.teleportTo(p.getX()+v.x,p.getY(),p.getZ()+v.z);
       return true;
     }
   }
   return false;
 }
 private static boolean returning(ServerPlayer p,ItemStack s,float dmg,float yaw) {
   var w=new WeaponProjectile(p.serverLevel(),p,s.copyWithCount(1),true,true);
   w.configurePairThrow(dmg);
   w.shootFromRotation(p,p.getXRot(),p.getYRot()+yaw,0,SteppeAbilityTuning.RETURNING_PROJECTILE_SPEED,0);
   return p.serverLevel().addFreshEntity(w);
 }
 private static ItemStack ammo(ServerPlayer p) {
   if(p.getOffhandItem().is(Items.ARROW))return p.getOffhandItem();
   for(var s:p.getInventory().items)if(s.is(Items.ARROW))return s;
   return ItemStack.EMPTY;
 }
 private static boolean shot(ServerPlayer p,ItemStack weapon,float damage,float yaw,int venom,boolean mark,int pierce,boolean free){
  ItemStack ammo=ammo(p);if(!free&&!p.hasInfiniteMaterials()&&ammo.isEmpty())return false;
  if(free){
   var needle=new WeaponProjectile(p.serverLevel(),p,new ItemStack(SteppeWeapons.NEEDLE_PROJECTILE.get()),true,true);
   needle.configureDesert(damage,0,false,0);needle.getPersistentData().putBoolean(SteppeWeaponState.NEEDLE_KEY,true);needle.getPersistentData().putInt(POISON,venom);needle.shootFromRotation(p,p.getXRot(),p.getYRot()+yaw,0,SteppeAbilityTuning.NEEDLE_PROJECTILE_SPEED,0);return p.serverLevel().addFreshEntity(needle);
  }
  var fired=weapon.copyWithCount(1);
  if(pierce>0)fired.enchant(p.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT).getOrThrow(net.minecraft.world.item.enchantment.Enchantments.PIERCING),pierce);
  var arrow=new Arrow(p.serverLevel(),p,new ItemStack(Items.ARROW),fired);float speed=SteppeWeapons.kind(weapon).bow()?SteppeAbilityTuning.SPECIAL_BOW_SPEED:SteppeAbilityTuning.SPECIAL_OTHER_PROJECTILE_SPEED;arrow.setBaseDamage(damage/speed);arrow.pickup=AbstractArrow.Pickup.DISALLOWED;
  arrow.getPersistentData().putBoolean(SteppeWeaponState.PROJECTILE_KEY,true);arrow.getPersistentData().putInt(POISON,venom);arrow.getPersistentData().putBoolean(CURSE,mark);arrow.shootFromRotation(p,p.getXRot(),p.getYRot()+yaw,0,speed,0);
  if(!p.serverLevel().addFreshEntity(arrow))return false;if(!free&&!p.hasInfiniteMaterials())ammo.shrink(1);return true;
 }
 @SubscribeEvent public static void preventFlightMelee(net.neoforged.neoforge.event.entity.player.AttackEntityEvent e) {
   if(e.getEntity() instanceof ServerPlayer p) {
     Kind k=SteppeWeapons.kind(p.getMainHandItem());
     if((k==Kind.POLKAN_SPEAR||k==Kind.STEPPE_SPEAR||k==Kind.SKARAPEYA_BLADE&&SteppeWeapons.split(p.getMainHandItem()))&&!WeaponProjectile.pairedInFlight(p).isEmpty())e.setCanceled(true);
   }
 }
 @SubscribeEvent public static void projectileDamage(LivingIncomingDamageEvent e) {
   if(e.getSource().getDirectEntity() instanceof Arrow a&&a.getPersistentData().getBoolean(SteppeWeaponState.PROJECTILE_KEY)&&(!(a.getOwner() instanceof ServerPlayer p)||!CombatTargeting.canAttack(p,e.getEntity(),CombatTargeting.Context.PROJECTILE)))e.setCanceled(true);
 }
 @SubscribeEvent public static void woundedBonus(LivingIncomingDamageEvent e) {
   if(e.getSource().getEntity() instanceof ServerPlayer p&&e.getSource().getDirectEntity()==p&&e.getSource().is(net.minecraft.world.damagesource.DamageTypes.PLAYER_ATTACK)&&SteppeWeapons.kind(p.getMainHandItem())==Kind.HYENA_KNUCKLES&&e.getEntity().getHealth()<e.getEntity().getMaxHealth()*SteppeAbilityTuning.HYENA_PASSIVE_THRESHOLD)e.setAmount(e.getAmount()*SteppeAbilityTuning.HYENA_PASSIVE_MULTIPLIER);
 }
 @SubscribeEvent public static void projectileHit(LivingDamageEvent.Post e) {
   if(e.getNewDamage()<=0||!(e.getSource().getEntity() instanceof ServerPlayer p))return;
   if(e.getSource().getDirectEntity() instanceof Arrow a&&a.getPersistentData().getBoolean(SteppeWeaponState.PROJECTILE_KEY)) {
     int v=a.getPersistentData().getInt(POISON);
     if(v>=0)poison(p,e.getEntity(),v);
     if(a.getPersistentData().getBoolean(CURSE))curse(p,e.getEntity(),true);
   } else if(e.getSource().getDirectEntity() instanceof WeaponProjectile a&&SteppeWeapons.kind(a.getItem())==Kind.SKARAPEYA_BLADE)poison(p,e.getEntity(),SteppeWeapons.poison(a.getItem()));
 }
 public static void needleHit(ServerPlayer p,LivingEntity t,int venom){poison(p,t,venom);}
 static void meleePassive(ServerPlayer p,LivingEntity t,ItemStack s,Kind k) {
   if(!legal(p,t,false))return;
   if(k==Kind.DIV_CLAWS)curse(p,t,true);
   if(k==Kind.SKARAPEYA_BLADE||k==Kind.SKARAPEYA_WHIP)poison(p,t,SteppeWeapons.poison(s));
   if(k==Kind.HYENA_KNUCKLES)bleed(p,t);
 }
 private static void bleed(ServerPlayer p,LivingEntity t) {
   if(t.getPersistentData().getLong("SteppeBleedUntil")>p.serverLevel().getGameTime())return;
   t.getPersistentData().putLong("SteppeBleedUntil",p.serverLevel().getGameTime()+SteppeAbilityTuning.HYENA_BLEED_DURATION);
   for(int i=1;i<=SteppeAbilityTuning.HYENA_BLEED_COUNT;i++)schedule(p,null,i*SteppeAbilityTuning.HYENA_BLEED_INTERVAL,x-> {
     if(legal(x,t,false)&&t.distanceToSqr(x)<=SteppeAbilityTuning.HYENA_BLEED_RANGE_SQ)t.hurt(MythDamageSources.periodic("steppe_weapon_skill",x),SteppeAbilityTuning.HYENA_BLEED_DAMAGE);
   });
 }
 private static void commit(ServerPlayer p, ItemStack s, Kind k, Action a, SteppeAbilityTuning.Cost cost) {
  commit(p,s,k,a,cost.ticks(),cost.wear());
 }
 private static void wave(ServerPlayer p, SteppeAbilityTuning.Wave wave, int venom, boolean mark, boolean auto) {
  wave(p,wave.range(),wave.damage(),venom,mark,auto,wave.pierce());
 }
 private static void area(ServerPlayer p, Vec3 at, SteppeAbilityTuning.Area area, int venom, boolean mark) {
  area(p,at,area.radius(),area.angle(),area.damage(),venom,mark);
 }
 private static MobEffectInstance timed(net.minecraft.core.Holder<MobEffect> effect, SteppeAbilityTuning.Effect timing) {
  return new MobEffectInstance(effect,timing.ticks(),timing.amplifier());
 }
 static void use(ServerPlayer p,ItemStack s,Kind k,Action a){
  if(!p.isAlive()||p.isSpectator()||p.getMainHandItem()!=s||SteppeWeapons.kind(s)!=k||((a==Action.SHIFT_LEFT_CLICK||a==Action.SHIFT_RIGHT_CLICK)!=p.isShiftKeyDown())||!ready(p,k,a))return;
  if((k.pair()||k==Kind.SKARAPEYA_BLADE)&&!p.getOffhandItem().isEmpty())return;
  if(a==Action.SHIFT_LEFT_CLICK&&(k==Kind.POLKAN_SPEAR||k==Kind.STEPPE_SPEAR||k==Kind.SKARAPEYA_BLADE&&SteppeWeapons.split(s))&&!WeaponProjectile.pairedInFlight(p).isEmpty())return;
  if(k==Kind.SKARAPEYA_NEEDLE&&a==Action.SHIFT_LEFT_CLICK&&!ready(p,k,Action.LEFT_CLICK))return;
  int venom=SteppeWeapons.poison(s);
  if(k==Kind.SKARAPEYA_BLADE&&a==Action.RIGHT_CLICK&&!SteppeWeapons.split(s)&&p.isShiftKeyDown())return;
  if (a==Action.SHIFT_RIGHT_CLICK&&(k==Kind.SKARAPEYA_GUSLI||k==Kind.SKARAPEYA_WHIP||k==Kind.SKARAPEYA_NEEDLE)) {
   switchPoison(p, s, k, a, venom);
   return;
  }
  if (k==Kind.SKARAPEYA_BLADE&&a==Action.SHIFT_RIGHT_CLICK) {
   switchBlade(p, s, k, a);
   return;
  }
  if (k==Kind.SKARAPEYA_NEEDLE&&a==Action.RIGHT_CLICK) {
   useNeedleThread(p, s, k, a, venom);
   return;
  }
  if (k==Kind.SKARAPEYA_NEEDLE) {
   useNeedleShot(p, s, k, a, venom);
   return;
  }
  if (k.bow()) {
   useBow(p, s, k, a);
   return;
  }
  if (k==Kind.POLKAN_SPEAR||k==Kind.STEPPE_SPEAR) {
   useSpear(p, s, k, a);
   return;
  }
  if (k==Kind.SKARAPEYA_GUSLI) {
   useGusli(p, s, k, a, venom);
   return;
  }
  if (k==Kind.DIV_STAFF) {
   useDivStaff(p, s, k, a);
   return;
  }
  if (k==Kind.SKARAPEYA_BLADE) {
   useBlade(p, s, k, a, venom);
   return;
  }
  if (k==Kind.SKARAPEYA_WHIP) {
   useWhip(p, s, k, a, venom);
   return;
  }
  if (k==Kind.DIV_CLAWS||k==Kind.JACKAL_DAGGERS||k==Kind.HYENA_KNUCKLES) {
   usePaired(p, s, k, a);
   return;
  }
  if (k==Kind.POLKAN_AXE&&a==Action.SHIFT_RIGHT_CLICK) {
   usePolkanCommand(p, s, k, a);
   return;
  }
  if (k==Kind.POLKAN_AXE&&a==Action.RIGHT_CLICK) {
   usePolkanDash(p, s, k, a);
   return;
  }
  useStandard(p, s, k, a);
 }

 private static void switchPoison(ServerPlayer p, ItemStack s, Kind k, Action a, int venom) {
  SteppeWeapons.poison(s,venom+1);
  p.displayClientMessage(Component.literal(poisonName(venom+1)),true);
  commit(p,s,k,a,SteppeAbilityTuning.POISON_SWITCH_COST);
  return;
 }

 private static void switchBlade(ServerPlayer p, ItemStack s, Kind k, Action a) {
  if(!WeaponProjectile.pairedInFlight(p).isEmpty())return;
  SteppeWeapons.mode(s,!SteppeWeapons.split(s));
  commit(p,s,k,a,SteppeAbilityTuning.BLADE_SWITCH_COST);
  return;
 }

 private static void useNeedleThread(ServerPlayer p, ItemStack s, Kind k, Action a, int venom) {
  if(p.containerMenu!=p.inventoryMenu||p.isUsingItem())return;
  if(!p.hasInfiniteMaterials()&&s.getMaxDamage()-s.getDamageValue()<SteppeAbilityTuning.NEEDLE_THREAD_COST.wear())return;
  wave(p,SteppeAbilityTuning.NEEDLE_THREAD_WAVE,venom,false,false);
  commit(p,s,k,a,SteppeAbilityTuning.NEEDLE_THREAD_COST);
  p.serverLevel().playSound(null,p.blockPosition(),SoundEvents.ARROW_SHOOT,SoundSource.PLAYERS,.6F,1.3F);
  return;
 }

 private static void useNeedleShot(ServerPlayer p, ItemStack s, Kind k, Action a, int venom) {
  if(a!=Action.LEFT_CLICK&&a!=Action.SHIFT_LEFT_CLICK)return;
  int n=a==Action.SHIFT_LEFT_CLICK?SteppeAbilityTuning.NEEDLE_FAN_COUNT:1,done=0;
  for(int i=0;i<n;i++) {
    if(!p.hasInfiniteMaterials()&&s.getMaxDamage()-s.getDamageValue()<=done)break;
    if(shot(p,s,SteppeAbilityTuning.NEEDLE_DAMAGE,(i-(n-1)*.5F)*SteppeAbilityTuning.NEEDLE_SPREAD,venom,false,0,true))done++;
  }
  if(done>0) {
    commit(p,s,k,a,n==1?SteppeAbilityTuning.NEEDLE_SINGLE_TICKS:SteppeAbilityTuning.NEEDLE_FAN_TICKS,done);
    p.getPersistentData().putLong(key(k,Action.LEFT_CLICK),p.server.overworld().getGameTime()+org.slavicmyths.content.armor.end.EndArmorEffects.weaponCooldown(p,SteppeAbilityTuning.NEEDLE_SINGLE_TICKS));
    p.serverLevel().playSound(null,p.blockPosition(),SoundEvents.ARROW_SHOOT,SoundSource.PLAYERS,.6F,1.5F);
  }
  return;
 }

 private static void useBow(ServerPlayer p, ItemStack s, Kind k, Action a) {
  boolean fan=a==Action.SHIFT_LEFT_CLICK;
  int n=fan?SteppeAbilityTuning.BOW_FAN_COUNT:1,done=0;
  for(int i=0;i<n;i++)if(shot(p,s,fan?(k==Kind.DIV_BOW?SteppeAbilityTuning.DIV_BOW_FAN_DAMAGE:SteppeAbilityTuning.POLKAN_BOW_FAN_DAMAGE):(k==Kind.DIV_BOW?SteppeAbilityTuning.DIV_BOW_PIERCE_DAMAGE:SteppeAbilityTuning.POLKAN_BOW_PIERCE_DAMAGE),(i-(n-1)*.5F)*SteppeAbilityTuning.BOW_FAN_SPREAD,-1,k==Kind.DIV_BOW,fan?0:SteppeAbilityTuning.BOW_PIERCE_LEVEL,false))done++;
  if(done>0)commit(p,s,k,a,fan?SteppeAbilityTuning.BOW_FAN_COST:SteppeAbilityTuning.BOW_PIERCE_COST);
  return;
 }

 private static void useSpear(ServerPlayer p, ItemStack s, Kind k, Action a) {
  if(a==Action.SHIFT_LEFT_CLICK) {
    area(p,p.position(),SteppeAbilityTuning.POLKAN_SWEEP_AREA,-1,false);
    commit(p,s,k,a,SteppeAbilityTuning.POLKAN_SWEEP_COST);
    return;
  }
  if(!WeaponProjectile.pairedInFlight(p).isEmpty()) {
    WeaponProjectile.pairedInFlight(p).forEach(WeaponProjectile::recallPair);
    return;
  }
  if(returning(p,s,k==Kind.POLKAN_SPEAR?SteppeAbilityTuning.POLKAN_SPEAR_DAMAGE:SteppeAbilityTuning.STEPPE_SPEAR_DAMAGE,0)) {
    commit(p,s,k,a,a==Action.SHIFT_RIGHT_CLICK?SteppeAbilityTuning.POLKAN_TRIPLE_COST:SteppeAbilityTuning.SPEAR_THROW_COST);
    if(a==Action.SHIFT_RIGHT_CLICK)for(int i=1;i<SteppeAbilityTuning.POLKAN_TRIPLE_COUNT;i++)schedule(p,s,i*SteppeAbilityTuning.POLKAN_TRIPLE_INTERVAL,x-> {
      if(returning(x,s,SteppeAbilityTuning.POLKAN_SPEAR_DAMAGE,0))x.swing(InteractionHand.MAIN_HAND,true);
    });
  }
  return;
 }

 private static void useGusli(ServerPlayer p, ItemStack s, Kind k, Action a, int venom) {
  if(a==Action.LEFT_CLICK) {
    wave(p,SteppeAbilityTuning.GUSLI_PRIMARY_WAVE,venom,false,true);
    commit(p,s,k,a,SteppeAbilityTuning.GUSLI_PRIMARY_COST);
  } else if(a==Action.RIGHT_CLICK) {
    commit(p,s,k,a,SteppeAbilityTuning.GUSLI_MELODY_COST);
    for(int i=0;i<SteppeAbilityTuning.GUSLI_MELODY_COUNT;i++) {
      int phase=i;
      schedule(p,s,i*SteppeAbilityTuning.GUSLI_MELODY_INTERVAL+1,x-> {
        melody(x,phase);
        x.swing(InteractionHand.MAIN_HAND,true);
        wave(x,SteppeAbilityTuning.GUSLI_MELODY_WAVE,venom,false,true);
      });
    }
  } else {
    var target=aim(p,SteppeAbilityTuning.GUSLI_ZONE_AIM);
    Vec3 at=target==null?p.position().add(p.getLookAngle().scale(SteppeAbilityTuning.GUSLI_ZONE_FALLBACK)):target.position();
    ring(p,at,SteppeAbilityTuning.GUSLI_ZONE_AREA.radius(),true);
    commit(p,s,k,a,SteppeAbilityTuning.GUSLI_ZONE_COST);
    for(int i=0;i<SteppeAbilityTuning.GUSLI_ZONE_COUNT;i++)schedule(p,s,SteppeAbilityTuning.GUSLI_ZONE_INTERVAL+i*SteppeAbilityTuning.GUSLI_ZONE_INTERVAL,x->area(x,at,SteppeAbilityTuning.GUSLI_ZONE_AREA,venom,false));
  }
  return;
 }

 private static void useDivStaff(ServerPlayer p, ItemStack s, Kind k, Action a) {
  if(a==Action.SHIFT_RIGHT_CLICK) {
    var t=aim(p,SteppeAbilityTuning.DIV_STAFF_DOOM_AIM);
    if(t!=null&&DivCurse.ownedActiveMarks(t,p.getUUID())==SteppeAbilityTuning.DIV_STAFF_DOOM_MARKS) {
      doom(p,t);
      commit(p,s,k,a,SteppeAbilityTuning.DIV_STAFF_DOOM_COST);
    }
  } else if(a==Action.SHIFT_LEFT_CLICK) {
    area(p,p.position(),SteppeAbilityTuning.DIV_STAFF_FAN_AREA,-1,true);
    commit(p,s,k,a,SteppeAbilityTuning.DIV_STAFF_FAN_COST);
  } else {
    wave(p,SteppeAbilityTuning.DIV_STAFF_MARK_WAVE,-1,true,false);
    commit(p,s,k,a,SteppeAbilityTuning.DIV_STAFF_MARK_COST);
  }
  return;
 }

 private static void useBlade(ServerPlayer p, ItemStack s, Kind k, Action a, int venom) {
  if(SteppeWeapons.split(s)) {
    if(a==Action.RIGHT_CLICK) {
      if(!WeaponProjectile.pairedInFlight(p).isEmpty()) {
        WeaponProjectile.pairedInFlight(p).forEach(WeaponProjectile::recallPair);
        return;
      }
      if(returning(p,s,SteppeAbilityTuning.BLADE_THROW_DAMAGE,-SteppeAbilityTuning.BLADE_THROW_SPREAD)) {
        returning(p,s,SteppeAbilityTuning.BLADE_THROW_DAMAGE,SteppeAbilityTuning.BLADE_THROW_SPREAD);
        commit(p,s,k,a,SteppeAbilityTuning.BLADE_THROW_COST);
      }
    } else {
      commit(p,s,k,a,SteppeAbilityTuning.BLADE_SERIES_COST);
      for(int i=0;i<SteppeAbilityTuning.BLADE_SERIES_COUNT;i++) {
        int hand=i;
        schedule(p,s,i*SteppeAbilityTuning.BLADE_SERIES_INTERVAL+1,x-> {
          x.swing(hand%2==0?InteractionHand.MAIN_HAND:InteractionHand.OFF_HAND,true);
          arc(x,4,65,true);
          var t=aim(x,SteppeAbilityTuning.BLADE_SERIES_AIM);
          if(t!=null)hit(x,t,SteppeAbilityTuning.BLADE_SERIES_DAMAGE,venom,false,true);
        });
      }
    }
  } else if(a==Action.RIGHT_CLICK) {
    wave(p,SteppeAbilityTuning.BLADE_WAVE,venom,false,true);
    commit(p,s,k,a,SteppeAbilityTuning.BLADE_WAVE_COST);
  } else {
    area(p,p.position(),SteppeAbilityTuning.BLADE_CIRCLE_AREA,venom,false);
    commit(p,s,k,a,SteppeAbilityTuning.BLADE_CIRCLE_COST);
  }
  return;
 }

 private static void useWhip(ServerPlayer p, ItemStack s, Kind k, Action a, int venom) {
  if(a==Action.RIGHT_CLICK)wave(p,SteppeAbilityTuning.WHIP_WAVE,venom,false,true);
  else area(p,p.position(),SteppeAbilityTuning.WHIP_CIRCLE_AREA,venom,false);
  commit(p,s,k,a,SteppeAbilityTuning.WHIP_ATTACK_COST);
  return;
 }

 private static void usePaired(ServerPlayer p, ItemStack s, Kind k, Action a) {
  LivingEntity t=aim(p,SteppeAbilityTuning.PAIR_AIM);
  if(t==null)return;
  if(a==Action.SHIFT_LEFT_CLICK) {
    if(t.distanceToSqr(p)>SteppeAbilityTuning.PAIR_SERIES_RANGE_SQ)return;
    commit(p,s,k,a,SteppeAbilityTuning.PAIR_SERIES_COST);
    int n=k==Kind.DIV_CLAWS?SteppeAbilityTuning.DIV_CLAWS_SERIES_COUNT:SteppeAbilityTuning.PAIR_SERIES_COUNT;
    for(int i=0;i<n;i++)schedule(p,s,1+i*SteppeAbilityTuning.PAIR_SERIES_INTERVAL,x-> {
      if(legal(x,t,false)&&t.distanceToSqr(x)<=SteppeAbilityTuning.PAIR_SERIES_RANGE_SQ) {
        x.swing(InteractionHand.MAIN_HAND,true);
        arc(x,2.5,50,k==Kind.DIV_CLAWS);
        hit(x,t,k==Kind.DIV_CLAWS?SteppeAbilityTuning.DIV_CLAWS_SERIES_DAMAGE:SteppeAbilityTuning.PAIR_SERIES_DAMAGE,-1,k==Kind.DIV_CLAWS,true);
        if(k==Kind.HYENA_KNUCKLES)bleed(x,t);
      }
    });
  } else if(a==Action.SHIFT_RIGHT_CLICK) {
    if(!p.onGround())return;
    commit(p,s,k,a,SteppeAbilityTuning.DIV_CLAWS_DIVE_COST);
    p.setDeltaMovement(p.getDeltaMovement().add(0,SteppeAbilityTuning.DIV_CLAWS_LIFT,0));
    p.hurtMarked=true;
    schedule(p,s,SteppeAbilityTuning.DIV_CLAWS_DIVE_DELAY,x-> {
      if(dash(x,t,SteppeAbilityTuning.DIV_CLAWS_DIVE_DISTANCE)) {
        area(x,t.position(),SteppeAbilityTuning.DIV_CLAWS_DIVE_AREA,-1,true);
        x.fallDistance=0;
      }
    });
  } else if(dash(p,t,SteppeAbilityTuning.PAIR_DASH_DISTANCE)) {
    hit(p,t,k==Kind.HYENA_KNUCKLES&&t.getHealth()<t.getMaxHealth()*.5?SteppeAbilityTuning.HYENA_WOUNDED_DAMAGE:k==Kind.DIV_CLAWS?SteppeAbilityTuning.DIV_CLAWS_DASH_DAMAGE:SteppeAbilityTuning.PAIR_DASH_DAMAGE,-1,k==Kind.DIV_CLAWS,true);
    if(k==Kind.HYENA_KNUCKLES)bleed(p,t);
    commit(p,s,k,a,SteppeAbilityTuning.PAIR_DASH_COST);
  }
  return;
 }

 private static void usePolkanCommand(ServerPlayer p, ItemStack s, Kind k, Action a) {
  if(p.containerMenu!=p.inventoryMenu||p.isUsingItem())return;
  p.addEffect(timed(MobEffects.DAMAGE_RESISTANCE,SteppeAbilityTuning.POLKAN_COMMAND_RESISTANCE));
  for(var target:p.serverLevel().getEntitiesOfClass(LivingEntity.class,p.getBoundingBox().inflate(SteppeAbilityTuning.POLKAN_COMMAND_RADIUS),t->legal(p,t,true)&&p.distanceToSqr(t)<=SteppeAbilityTuning.POLKAN_COMMAND_RADIUS_SQ)) {
    if(CombatTargeting.canControl(p,target)&&!CombatTargeting.controlResistant(target)) target.addEffect(timed(MobEffects.WEAKNESS,SteppeAbilityTuning.POLKAN_COMMAND_WEAKNESS),p);
  }
  ring(p,p.position(),SteppeAbilityTuning.POLKAN_COMMAND_RADIUS,false);
  p.serverLevel().playSound(null,p.blockPosition(),SoundEvents.IRON_GOLEM_ATTACK,SoundSource.PLAYERS,.7F,.8F);
  commit(p,s,k,a,SteppeAbilityTuning.POLKAN_COMMAND_COST);
  return;
 }

 private static void usePolkanDash(ServerPlayer p, ItemStack s, Kind k, Action a) {
  var t=aim(p,SteppeAbilityTuning.POLKAN_AXE_AIM);
  if(t==null||!dash(p,t,SteppeAbilityTuning.POLKAN_AXE_DASH))return;
  hit(p,t,SteppeAbilityTuning.POLKAN_AXE_DASH_DAMAGE,-1,false,true);
  commit(p,s,k,a,SteppeAbilityTuning.POLKAN_AXE_DASH_COST);
  return;
 }

 private static void useStandard(ServerPlayer p, ItemStack s, Kind k, Action a) {
  if(k==Kind.STEPPE_AXE) {
    var t=aim(p,SteppeAbilityTuning.STANDARD_AXE_AIM);
    if(t==null)return;
    hit(p,t,SteppeAbilityTuning.STANDARD_AXE_DAMAGE,-1,false,true);
  } else if(k==Kind.STEPPE_HALBERD&&a==Action.SHIFT_RIGHT_CLICK)wave(p,SteppeAbilityTuning.STANDARD_HALBERD_WAVE,-1,false,true);
  else area(p,p.position(),k==Kind.STEPPE_SWORD?SteppeAbilityTuning.STANDARD_SWORD_RADIUS:SteppeAbilityTuning.STANDARD_AREA_RADIUS,k==Kind.STEPPE_SWORD?SteppeAbilityTuning.STANDARD_SWORD_ANGLE:SteppeAbilityTuning.STANDARD_AREA_ANGLE,k==Kind.POLKAN_AXE?SteppeAbilityTuning.POLKAN_AXE_SWEEP_DAMAGE:k.damage+SteppeAbilityTuning.STANDARD_AREA_BONUS,-1,false);
  commit(p,s,k,a,SteppeAbilityTuning.STANDARD_ATTACK_COST);
 }
 private SteppeWeaponSkills(){}
}
