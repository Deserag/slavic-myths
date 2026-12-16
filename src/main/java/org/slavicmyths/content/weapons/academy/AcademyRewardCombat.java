package org.slavicmyths.content.weapons.academy;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.*;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.*;
import net.minecraft.world.level.ClipContext;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import org.slavicmyths.combat.*;
import org.slavicmyths.combat.WeaponInputHandler.Action;
import org.slavicmyths.entity.boss.end.academy.Drowsiness;
import org.slavicmyths.registry.ModEffects;
import org.slavicmyths.rpg.classes.ClassControl;

@EventBusSubscriber(modid="slavicmyths")
public final class AcademyRewardCombat {
 private record Pulse(ServerLevel world,AcademyRewardMode mode,Vec3 center,UUID target,int count,int interval,long next,float damage,double radius,int control,boolean follow){}
 private static final Map<ServerPlayer,List<Pulse>> PULSES=new WeakHashMap<>();
 private static final String GUARD="AcademyGuard",RAGE="AcademyRage";
 public static boolean enemy(ServerPlayer p,LivingEntity t){return t!=p&&t.isAlive()&&!t.isSpectator()&&CombatTargeting.canAttack(p,t,CombatTargeting.Context.AREA)&&p.hasLineOfSight(t);}
 public static boolean hit(ServerPlayer p,LivingEntity t,float damage){return hit(p,t,damage,AcademyRewardState.active(p));}
 public static boolean hit(ServerPlayer p,LivingEntity t,float damage,AcademyRewardMode mode){
  if(!enemy(p,t))return false;
  float multiplier=AcademyMor.damageMultiplier(p,t);
  if(AcademyRewardState.ledger(p).getLong(RAGE)>AcademyRewardState.now(p)&&AcademyRewardState.active(p)==AcademyRewardMode.MENTOR)multiplier*=1.35F;
  boolean magic=mode==AcademyRewardMode.DREAM||mode==AcademyRewardMode.REALITY||mode==AcademyRewardMode.ARCHIVE||mode==AcademyRewardMode.ALCHEMY||mode==AcademyRewardMode.STAFF||mode==AcademyRewardMode.CREATOR;
  if(!t.hurt(magic?p.damageSources().indirectMagic(p,p):MythDamageSources.caused("reward_sweep",p),damage*multiplier))return false;
  p.setLastHurtMob(t);AcademyMor.infect(p,t);return true;
 }
 static LivingEntity aim(ServerPlayer p,double range){
  Vec3 a=p.getEyePosition(),z=a.add(p.getLookAngle().scale(range));var end=p.serverLevel().clip(new ClipContext(a,z,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,p)).getLocation();double best=a.distanceToSqr(end);LivingEntity target=null;
  for(var t:p.serverLevel().getEntitiesOfClass(LivingEntity.class,new AABB(a,end).inflate(1),e->enemy(p,e))){var h=t.getBoundingBox().inflate(.35).clip(a,end);if(h.isPresent()&&a.distanceToSqr(h.get())<=best){best=a.distanceToSqr(h.get());target=t;}}return target;
 }
 private static List<LivingEntity> around(ServerPlayer p,Vec3 at,double r){return p.serverLevel().getEntitiesOfClass(LivingEntity.class,new AABB(at,at).inflate(r),t->enemy(p,t)&&org.slavicmyths.morozko.FrostWorld.bboxDistance(at,t.getBoundingBox())<=r*r).stream().sorted(Comparator.comparingDouble(t->t.distanceToSqr(at))).limit(24).toList();}
 public static void line(ServerPlayer p,Vec3 a,Vec3 b){for(int i=0;i<=24;i++){Vec3 v=a.lerp(b,i/24D);p.serverLevel().sendParticles(ParticleTypes.WITCH,v.x,v.y,v.z,1,.04,.04,.04,0);}}
 private static void ring(ServerPlayer p,Vec3 at,double r){for(int i=0;i<24;i++){double a=i*Math.PI/12;p.serverLevel().sendParticles(ParticleTypes.WITCH,at.x+Math.cos(a)*r,at.y+.1,at.z+Math.sin(a)*r,1,.1,.1,.1,0);}}
 private static Vec3 mark(ServerPlayer p,double range){var t=aim(p,range);if(t!=null)return t.getBoundingBox().getCenter();Vec3 a=p.getEyePosition(),z=a.add(p.getLookAngle().scale(range));return p.serverLevel().clip(new ClipContext(a,z,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,p)).getLocation();}
 static boolean control(ServerPlayer p,LivingEntity t){return CombatTargeting.canControl(p,t)&&!CombatTargeting.controlResistant(t);}
 private static void cc(ServerPlayer p,LivingEntity t,int kind,Vec3 at){
  if(kind==0||!control(p,t))return;
  switch(kind){case 1->ClassControl.apply(t,60,false);case 2->{t.setDeltaMovement(t.getDeltaMovement().add(0,.65,0));t.hurtMarked=true;}case 3->{t.addEffect(new MobEffectInstance(MobEffects.WEAKNESS,100,1),p);t.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,100,1),p);}case 4->{Vec3 d=at.subtract(t.position()).normalize().scale(.7);t.setDeltaMovement(d);t.hurtMarked=true;}case 5->Drowsiness.accumulate(t);}
 }
 private static boolean shot(ServerPlayer p,int range,float damage,int kind){var t=aim(p,range);if(t==null)return false;line(p,p.getEyePosition(),t.getBoundingBox().getCenter());if(hit(p,t,damage))cc(p,t,kind,p.position());return true;}
 static boolean area(ServerPlayer p,Vec3 at,double r,float damage,int kind,boolean cone){
  boolean ok=false;for(var t:around(p,at,r)){if(cone&&p.getLookAngle().dot(t.getBoundingBox().getCenter().subtract(p.getEyePosition()).normalize())<.2)continue;if(hit(p,t,damage)){cc(p,t,kind,at);ok=true;}}
  ring(p,at,r);return ok;
 }
 private static boolean pulse(ServerPlayer p,AcademyRewardMode mode,Vec3 at,LivingEntity t,int n,int interval,float damage,double r,int kind,boolean follow){
  var list=PULSES.computeIfAbsent(p,k->new ArrayList<>());if(list.size()>=8)return false;list.add(new Pulse(p.serverLevel(),mode,at,t==null?null:t.getUUID(),n,interval,AcademyRewardState.now(p)+1,damage,r,kind,follow));return true;
 }
 private static boolean targetPulse(ServerPlayer p,AcademyRewardMode mode,double range,int n,int interval,float damage,int kind){var t=aim(p,range);return t!=null&&pulse(p,mode,t.getBoundingBox().getCenter(),t,n,interval,damage,0,kind,false);}
 private static boolean dash(ServerPlayer p,float damage){Vec3 start=p.position(),end=start,dir=p.getLookAngle().multiply(1,0,1).normalize();if(dir.lengthSqr()<.01)return false;
  for(double d=.5;d<=8;d+=.5){Vec3 at=start.add(dir.scale(d));var pos=BlockPos.containing(at);if(!p.serverLevel().hasChunkAt(pos)||!p.serverLevel().getWorldBorder().isWithinBounds(pos)||!p.serverLevel().noCollision(p.getBoundingBox().move(at.subtract(start))))break;end=at;}
  if(end.distanceToSqr(start)<.25)return false;p.teleportTo(end.x,end.y,end.z);line(p,start.add(0,1,0),end.add(0,1,0));area(p,end.add(0,1,0),3,damage,0,false);return true;
 }
 private static boolean launch(ServerPlayer p,AcademyRewardMode m,AcademyRewardProjectiles.Kind kind,float damage,int range,int count,boolean homing){return AcademyRewardProjectiles.launch(p,m,kind,damage,range,count,homing);}
 private static boolean tentacles(ServerPlayer p,AcademyRewardMode mode,float damage){
  var list=PULSES.computeIfAbsent(p,k->new ArrayList<>());int n=0;for(var t:around(p,p.position().add(0,1,0),8)){if(list.size()>=8||n>=6)break;Vec3 at=t.position();if(!p.serverLevel().hasChunkAt(BlockPos.containing(at)))continue;ring(p,at,1.3);list.add(new Pulse(p.serverLevel(),mode,at,null,1,1,AcademyRewardState.now(p)+12,damage,1.8,1,false));n++;}return n>0;
 }
 private static boolean execute(ServerPlayer p,AcademyRewardMode m,int slot){
  float d=m.skill(slot).damage();Vec3 at=p.position().add(0,.8,0);
  return switch(m){
   case DREAM->switch(slot){case 0->launch(p,m,AcademyRewardProjectiles.Kind.DREAM,d,32,1,false);case 1->AcademyRewardSummons.spawn(p,m,240);case 2->area(p,at,12,d,5,false);default->{var t=aim(p,32);if(t==null)yield false;var s=t.getEffect(ModEffects.DROWSINESS);boolean asleep=s!=null&&s.getAmplifier()>=2;boolean ok=hit(p,t,asleep||CombatTargeting.controlResistant(t)?60:d);if(ok&&asleep)p.heal(10);yield ok;}};
   case REALITY->switch(slot){case 0->launch(p,m,AcademyRewardProjectiles.Kind.RUNE,d,36,1,false);case 1->area(p,mark(p,24),5,d,1,false);case 2->targetPulse(p,m,32,3,12,d,6);default->pulse(p,m,mark(p,32),null,2,20,d/2,6,0,false);};
   case MENTOR->switch(slot){case 0->{boolean landed=area(p,p.getEyePosition(),4,d,0,true);if(landed&&AcademyRewardState.ledger(p).getLong(RAGE)>AcademyRewardState.now(p))for(var t:around(p,at,5))if(CombatTargeting.isHostileTo(p,t))AcademyMor.infect(p,t);yield landed;}case 1->area(p,at,7,d,2,false);case 2->{AcademyRewardState.ledger(p).putLong(GUARD,AcademyRewardState.now(p)+30);yield true;}default->{AcademyRewardState.ledger(p).putLong(RAGE,AcademyRewardState.now(p)+240);yield true;}};
   case ARCHIVE->switch(slot){case 0->launch(p,m,AcademyRewardProjectiles.Kind.QUILL,d,36,1,false);case 1->AcademyRewardSummons.spawn(p,m,400);case 2->area(p,mark(p,24),4,d,1,false);default->pulse(p,m,mark(p,26),null,8,10,d,10,0,false);};
   case ALCHEMY->switch(slot){case 0->launch(p,m,AcademyRewardProjectiles.Kind.FLASK,d,30,1,false);case 1->pulse(p,m,mark(p,24),null,10,20,d,6,3,false);case 2->targetPulse(p,m,24,6,10,d,7);default->{boolean ok=false;for(var t:around(p,mark(p,25),7)){int count=(int)t.getActiveEffects().stream().filter(e->e.getEffect().value().getCategory()==MobEffectCategory.HARMFUL).count();ok|=hit(p,t,Math.min(80,d+15*count));}yield ok;}};
   case DAGGER->switch(slot){case 0->targetPulse(p,m,4,2,10,d,0);case 1->false;case 2->dash(p,d);default->launch(p,m,AcademyRewardProjectiles.Kind.DAGGER,d,25,5,false);};
   case SWORD->switch(slot){case 0->area(p,p.getEyePosition(),5,d,0,true);case 1->false;case 2->launch(p,m,AcademyRewardProjectiles.Kind.WAVE,d,28,1,false);default->{AcademyRewardState.ledger(p).putLong(GUARD,AcademyRewardState.now(p)+30);yield true;}};
   case HAMMER->switch(slot){case 0->area(p,p.getEyePosition(),5,d,0,true);case 1->false;case 2->area(p,at,5,d,3,false);default->area(p,mark(p,18),7,d,2,false);};
   case AXE->switch(slot){case 0->area(p,p.getEyePosition(),5,d,0,true);case 1->false;case 2->{var t=aim(p,5);if(t==null)yield false;if(t instanceof net.minecraft.world.entity.player.Player v&&v.isBlocking()){v.getCooldowns().addCooldown(net.minecraft.world.item.Items.SHIELD,80);v.stopUsingItem();}AcademyRewardDebuffs.sunder(t);yield hit(p,t,d);}default->launch(p,m,AcademyRewardProjectiles.Kind.AXE,d,30,1,false);};
   case SPEAR->switch(slot){case 0->shot(p,7,d,0);case 1->false;case 2->targetPulse(p,m,8,3,10,d,0);default->launch(p,m,AcademyRewardProjectiles.Kind.SPEAR,d,40,1,false);};
   case STAFF->switch(slot){case 0->launch(p,m,AcademyRewardProjectiles.Kind.MOR,d,36,1,false);case 1->false;case 2->area(p,mark(p,32),6,d,0,false);default->pulse(p,m,mark(p,28),null,5,15,d,5,1,false);};
   case CREATOR->switch(slot){case 0->launch(p,m,AcademyRewardProjectiles.Kind.MOR,d,40,1,false);case 1->AcademyRewardSummons.spawn(p,m,700);case 2->targetPulse(p,m,36,6,10,d,0);default->launch(p,m,AcademyRewardProjectiles.Kind.HOMING,d,40,8,true);};
   case DEVOURER->switch(slot){case 0->area(p,p.getEyePosition(),5,d,0,true);case 1->tentacles(p,m,d);case 2->{var t=aim(p,6);if(t==null)yield false;boolean ok=hit(p,t,d);if(ok){cc(p,t,4,at);p.heal(12);}yield ok;}default->pulse(p,m,at,null,8,20,d,8,0,false);};
  };
 }
 public static void cast(ServerPlayer p,Action action){
  if(!p.isAlive()||p.isSpectator()||p.isUsingItem()||p.containerMenu!=p.inventoryMenu||p.isShiftKeyDown()!=action.shifted())return;
  var sleepy=p.getEffect(ModEffects.DROWSINESS);if(sleepy!=null&&sleepy.getAmplifier()>=2||p.hasEffect(org.slavicmyths.entity.boss.end.chernorizets.ChernorizetsContent.SILENCE))return;
  var mode=AcademyRewardState.active(p);if(mode==null)return;if(AcademyRewardMode.RING_MODES.contains(mode)&&action==Action.RIGHT_CLICK){AcademyRewardState.switchMode(p);p.swing(InteractionHand.MAIN_HAND,true);return;}if(AcademyRewards.armorMode(mode)&&action==Action.SHIFT_RIGHT_CLICK){AcademyRewardState.switchArmor(p);return;}int slot=action.ordinal();var skill=mode.skill(slot);var ledger=AcademyRewardState.ledger(p);long now=AcademyRewardState.now(p);
  if(ledger.getLong(skill.key())>now){if(mode==AcademyRewardMode.DREAM&&slot==1)p.displayClientMessage(net.minecraft.network.chat.Component.translatableWithFallback("message.slavicmyths.academy.mirror_cooldown","Зеркала: перезарядка %s с",(ledger.getLong(skill.key())-now+19)/20),true);return;}
  ItemStack held=p.getMainHandItem();if(!held.isEmpty()&&held.isDamageableItem()&&!p.hasInfiniteMaterials()&&held.getDamageValue()>=held.getMaxDamage()-1)return;
  // A valid basic attack also animates when it misses; the damage/cooldown rules remain unchanged.
  InteractionHand animation=InteractionHand.MAIN_HAND;
  if(mode==AcademyRewardMode.MENTOR&&p.getOffhandItem().isEmpty()&&slot==0){boolean off=ledger.getBoolean("NextOffPunch");ledger.putBoolean("NextOffPunch",!off);if(off)animation=InteractionHand.OFF_HAND;}
  if(slot==0)p.swing(animation,true);
  if(!execute(p,mode,slot)){if(mode==AcademyRewardMode.DREAM&&slot==1)p.displayClientMessage(net.minecraft.network.chat.Component.translatableWithFallback("message.slavicmyths.academy.mirror_unavailable","Не удалось призвать зеркала: нет свободного места или достигнут лимит."),true);return;}
  if(slot!=0)p.swing(InteractionHand.MAIN_HAND,true);org.slavicmyths.content.runes.end.EndRuneEffects.skillUsed(p,held,action);int cd=skill.cooldownTicks();if(mode==AcademyRewardMode.MENTOR&&slot==0&&ledger.getLong(RAGE)>now)cd=(int)Math.ceil(cd/1.2);
  ledger.putLong(skill.key(),now+(!held.isEmpty()?org.slavicmyths.content.armor.end.EndArmorEffects.weaponCooldown(p,cd):cd));
  if(!held.isEmpty()){if(held.isDamageableItem()&&!p.hasInfiniteMaterials())held.hurtAndBreak(1,p,EquipmentSlot.MAINHAND);if(!held.isEmpty())AcademyRewardState.sync(p,held,mode);}
  else AcademyRewardState.sync(p,p.getItemBySlot(EquipmentSlot.CHEST),mode);
 }
 @SubscribeEvent public static void tick(PlayerTickEvent.Post e){
  if(!(e.getEntity() instanceof ServerPlayer p))return;var list=PULSES.get(p);if(list==null)return;
  var next=new ArrayList<Pulse>();long now=AcademyRewardState.now(p);for(var q:list){if(!p.isAlive()||p.serverLevel()!=q.world||AcademyRewardState.active(p)!=q.mode)continue;
   if(now<q.next){if(q.target!=null&&now%3==0&&p.serverLevel().getEntity(q.target) instanceof LivingEntity t&&enemy(p,t)&&q.control!=6)line(p,p.getEyePosition(),t.getBoundingBox().getCenter());next.add(q);continue;}Vec3 at=q.follow?p.position().add(0,.8,0):q.center;if(at.distanceToSqr(p.position())>2500||!p.serverLevel().hasChunkAt(BlockPos.containing(at)))continue;
   if(q.target!=null){if(!(p.serverLevel().getEntity(q.target) instanceof LivingEntity t)||!enemy(p,t)||t.distanceToSqr(p)>2500)continue;line(p,p.getEyePosition(),t.getBoundingBox().getCenter());if(hit(p,t,q.damage,q.mode)){if(q.control==6){if(q.count==3){t.setRemainingFireTicks(Math.max(t.getRemainingFireTicks(),60));p.serverLevel().sendParticles(ParticleTypes.FLAME,t.getX(),t.getEyeY(),t.getZ(),16,.3,.5,.3,.04);}else if(q.count==2){if(control(p,t))t.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,100,1),p);p.serverLevel().sendParticles(ParticleTypes.SNOWFLAKE,t.getX(),t.getEyeY(),t.getZ(),16,.4,.4,.4,.04);}else p.serverLevel().sendParticles(ParticleTypes.ELECTRIC_SPARK,t.getX(),t.getEyeY(),t.getZ(),16,.4,.4,.4,.04);}else if(q.control==7){AcademyRewardDebuffs.sunder(t);p.serverLevel().sendParticles(ParticleTypes.ITEM_SLIME,t.getX(),t.getEyeY(),t.getZ(),10,.3,.3,.3,.02);}else cc(p,t,q.control,at);}}else{if(q.mode==AcademyRewardMode.DEVOURER&&q.control==1)for(int i=0;i<18;i++){double a=i*.7,r=.5+Math.sin(i*.32)*.3;Vec3 pos=at.add(Math.cos(a)*r,i*.13,Math.sin(a)*r);p.serverLevel().sendParticles(ParticleTypes.DRAGON_BREATH,pos.x,pos.y,pos.z,3,.12,.1,.12,0);}area(p,at,q.radius,q.damage,q.control,false);}
   if(q.count>1)next.add(new Pulse(q.world,q.mode,q.center,q.target,q.count-1,q.interval,now+q.interval,q.damage,q.radius,q.control,q.follow));
  }if(next.isEmpty())PULSES.remove(p);else PULSES.put(p,next);
 }
 @SubscribeEvent public static void guard(LivingIncomingDamageEvent e){
  if(!(e.getEntity() instanceof ServerPlayer p)||!(e.getSource().getEntity() instanceof LivingEntity t)||!enemy(p,t)||e.getSource().is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY))return;
  var m=AcademyRewardState.active(p);if(m!=AcademyRewardMode.SWORD&&m!=AcademyRewardMode.MENTOR)return;var d=AcademyRewardState.ledger(p);if(d.getLong(GUARD)<=AcademyRewardState.now(p))return;d.remove(GUARD);e.setCanceled(true);hit(p,t,m==AcademyRewardMode.MENTOR?55:50);
 }
 @SubscribeEvent public static void nativeAttack(net.neoforged.neoforge.event.entity.player.AttackEntityEvent e){if(e.getEntity() instanceof ServerPlayer p&&AcademyRewardState.active(p)!=null)e.setCanceled(true);}
 private AcademyRewardCombat(){}
}
