package org.slavicmyths.content.weapons.marine;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.*;
import net.minecraft.server.level.*;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.*;
import net.minecraft.sounds.SoundEvents;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.*;
import net.neoforged.neoforge.event.entity.player.*;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import org.slavicmyths.combat.*;
import org.slavicmyths.registry.ModEffects;

/** Server-owned spell flights, bounded zones, pressure and independent cooldowns. */
@EventBusSubscriber(modid="slavicmyths")
public final class SeaRelicSkills {
 private static final Map<ServerPlayer,State> ACTIVE=new WeakHashMap<>();
 private static final class State {
  final ServerLevel level;
  final List<Bolt> bolts=new ArrayList<>();
  final List<Zone> zones=new ArrayList<>();
  final Map<UUID,Pressure> pressure=new HashMap<>();
  long guardUntil;
  State(ServerLevel level){this.level=level;}
 }
 private static final class Bolt {
  Vec3 position,velocity;final UUID target;final float damage;final int pressure;int delay,life=40;
  Bolt(Vec3 position,Vec3 velocity,UUID target,float damage,int pressure,int delay){this.position=position;this.velocity=velocity;this.target=target;this.damage=damage;this.pressure=pressure;this.delay=delay;}
 }
 private enum Kind {VORTEX,LAMENT,OATH,TENTACLES,HEART,BEAM,STORM,WAVE,UPRISING,DASH}
 private static final class Zone {
  final Kind kind;final Vec3 center;final int interval,total;final float radius,damage;final int pressure;final Set<UUID> hits=new HashSet<>();int age;
  Zone(Kind kind,Vec3 center,int interval,int total,float radius,float damage,int pressure){this.kind=kind;this.center=center;this.interval=interval;this.total=total;this.radius=radius;this.damage=damage;this.pressure=pressure;}
 }
 private record Pressure(int amount,long lastHit){}
 private static long now(ServerPlayer p){return p.level().getGameTime();}
 private static State state(ServerPlayer p){State s=ACTIVE.get(p);if(s==null||s.level!=p.serverLevel()){s=new State(p.serverLevel());ACTIVE.put(p,s);}return s;}
 private static net.minecraft.nbt.CompoundTag ledger(ServerPlayer p){
  var root=p.getPersistentData();if(!root.contains(Player.PERSISTED_NBT_TAG,10))root.put(Player.PERSISTED_NBT_TAG,new net.minecraft.nbt.CompoundTag());
  var persisted=root.getCompound(Player.PERSISTED_NBT_TAG);if(!persisted.contains("SeaRelicCooldowns",10))persisted.put("SeaRelicCooldowns",new net.minecraft.nbt.CompoundTag());return persisted.getCompound("SeaRelicCooldowns");
 }
 private static boolean legal(ServerPlayer p,LivingEntity t){return CombatTargeting.canAttack(p,t,CombatTargeting.Context.AREA);}
 private static boolean visible(ServerPlayer p,Vec3 a,Vec3 b){return p.serverLevel().clip(new ClipContext(a,b,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,p)).getType()==HitResult.Type.MISS;}
 private static List<LivingEntity> around(ServerPlayer p,Vec3 center,double radius){
  return p.serverLevel().getEntitiesOfClass(LivingEntity.class,new AABB(center,center).inflate(radius),t->legal(p,t)&&org.slavicmyths.morozko.FrostWorld.bboxDistance(center,t.getBoundingBox())<=radius*radius&&visible(p,center,t.getBoundingBox().getCenter())).stream().sorted(Comparator.comparingDouble(t->t.distanceToSqr(center))).limit(24).toList();
 }
 private static Vec3 trace(ServerPlayer p,double range){Vec3 a=p.getEyePosition(),b=a.add(p.getLookAngle().scale(range));var h=p.serverLevel().clip(new ClipContext(a,b,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,p));return h.getType()==HitResult.Type.MISS?b:h.getLocation().add(p.getLookAngle().scale(-.25));}
 private static Vec3 mark(ServerPlayer p,double range){var t=MarineWeaponAbilities.aim(p,range);return t==null?trace(p,range):t.getBoundingBox().getCenter();}
 private static boolean hit(ServerPlayer p,LivingEntity t,float damage,int pressure){if(!legal(p,t)||!t.hurt(MythDamageSources.caused("reward_sweep",p),damage))return false;p.setLastHurtMob(t);if(pressure>0)applyPressure(p,t,pressure);return true;}
 public static int pressure(ServerPlayer p,LivingEntity t){var q=state(p).pressure.get(t.getUUID());return q==null||now(p)-q.lastHit()>160?0:q.amount();}
 public static void applyPressure(ServerPlayer p,LivingEntity t,int amount){
  if(amount<=0||!legal(p,t))return;var s=state(p);if(s.pressure.size()>=128&&!s.pressure.containsKey(t.getUUID()))return;
  int n=Math.min(100,pressure(p,t)+amount);boolean resistant=CombatTargeting.controlResistant(t);
  if(!resistant&&n>=20)t.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,60,n>=40?1:0),p);
  if(!resistant&&n>=60)t.addEffect(new MobEffectInstance(MobEffects.WEAKNESS,60,0),p);
  if(n>=100){s.pressure.remove(t.getUUID());t.hurt(MythDamageSources.periodic("reward_sweep",p),t instanceof Player?12F:resistant?20F:40F);particles(p,t.getBoundingBox().getCenter(),true,24);}
  else s.pressure.put(t.getUUID(),new Pressure(n,now(p)));
 }
 private static void pull(ServerPlayer p,LivingEntity t,Vec3 center,double force){if(!CombatTargeting.canControl(p,t)||CombatTargeting.controlResistant(t))return;Vec3 d=center.subtract(t.getBoundingBox().getCenter());if(d.lengthSqr()<.16)return;t.setDeltaMovement(t.getDeltaMovement().scale(.45).add(d.normalize().scale(force)));t.hurtMarked=true;}
 private static void particles(ServerPlayer p,Vec3 v,boolean mor,int count){
  if(mor)p.serverLevel().sendParticles(new DustParticleOptions(new org.joml.Vector3f(.9F,.045F,.13F),1),v.x,v.y,v.z,count,.18,.18,.18,.025);
  else p.serverLevel().sendParticles(ParticleTypes.SOUL_FIRE_FLAME,v.x,v.y,v.z,count,.18,.18,.18,.025);
 }
 private static void line(ServerPlayer p,Vec3 a,Vec3 b,boolean mor){int steps=Math.min(32,Math.max(1,(int)a.distanceTo(b)*2));for(int i=0;i<=steps;i++)particles(p,a.lerp(b,i/(double)steps),mor,1);}
 private static void ring(ServerPlayer p,Vec3 center,double radius,boolean mor){for(int i=0;i<24;i++){double a=i*Math.PI/12;particles(p,center.add(Math.cos(a)*radius,.12,Math.sin(a)*radius),mor,1);}}
 private static void arc(ServerPlayer p,double range,float damage,int pressure){for(var t:around(p,p.getEyePosition(),range))if(p.getLookAngle().dot(t.getBoundingBox().getCenter().subtract(p.getEyePosition()).normalize())>.25){hit(p,t,damage,pressure);particles(p,t.getBoundingBox().getCenter(),pressure>0,8);}}
 private static boolean dash(ServerPlayer p,double length,float damage,boolean ghost){
  Vec3 start=p.position(),direction=p.getLookAngle().normalize();if(direction.lengthSqr()<.01)return false;Vec3 end=start;Set<UUID> victims=new HashSet<>();
  for(double d=.5;d<=length;d+=.5){Vec3 candidate=start.add(direction.scale(d));var pos=BlockPos.containing(candidate);
   if(!p.serverLevel().hasChunkAt(pos)||!p.serverLevel().getWorldBorder().isWithinBounds(pos)||!p.serverLevel().noCollision(p.getBoundingBox().move(candidate.subtract(start))))break;
   end=candidate;if(damage>0)for(var t:around(p,candidate.add(0,.8,0),1.7))if(victims.add(t.getUUID()))hit(p,t,damage,0);
  }
  if(end.distanceToSqr(start)<.04)return false;p.teleportTo(end.x,end.y,end.z);p.setDeltaMovement(Vec3.ZERO);p.hurtMarked=true;line(p,start.add(0,1,0),end.add(0,1,0),false);
  if(ghost)p.playSound(SoundEvents.ENDERMAN_TELEPORT,.6F,1.3F);return true;
 }
 private static boolean zone(ServerPlayer p,Kind kind,Vec3 at,int interval,int duration,float radius,float damage,int pressure){var s=state(p);if(s.zones.size()>=6||!p.serverLevel().hasChunkAt(BlockPos.containing(at)))return false;s.zones.add(new Zone(kind,at,interval,duration,radius,damage,pressure));return true;}
 private static boolean bolt(ServerPlayer p,float damage,int pressure,LivingEntity target,int delay,double yaw){var s=state(p);if(s.bolts.size()>=20)return false;Vec3 direction=p.getLookAngle().yRot((float)yaw).normalize().scale(1.4);s.bolts.add(new Bolt(p.getEyePosition().add(direction.scale(.25)),direction,target==null?null:target.getUUID(),damage,pressure,delay));return true;}
 private static boolean throwHarpoon(ServerPlayer p,ItemStack held){
  if(!WeaponProjectile.pairedInFlight(p).isEmpty())return false;boolean creative=p.hasInfiniteMaterials();ItemStack carried=held.copyWithCount(1);
  if(!creative)carried.hurtAndBreak(1,p,EquipmentSlot.MAINHAND);if(carried.isEmpty())return false;
  WeaponProjectile shot=new WeaponProjectile(p.serverLevel(),p,carried,false,creative);shot.configureSeaRelicThrow(38,creative);shot.shootFromRotation(p,p.getXRot(),p.getYRot(),0,2.4F,.5F);
  if(!p.serverLevel().addFreshEntity(shot))return false;if(!creative)held.shrink(1);return true;
 }
 private static boolean volley(ServerPlayer p,ItemStack held){int made=0;for(int i=-2;i<=2;i++){WeaponProjectile shot=new WeaponProjectile(p.serverLevel(),p,held.copyWithCount(1),false,true);shot.configureSeaRelicVolley(14);shot.shootFromRotation(p,p.getXRot(),p.getYRot()+i*9F,0,2.3F,.1F);if(p.serverLevel().addFreshEntity(shot))made++;}return made>0;}
 public static void cast(ServerPlayer p,ItemStack held,SeaRelicSpec spec,WeaponInputHandler.Action action){
  var a=SeaRelicAbility.find(spec,action.spec());if(a==null||held!=p.getMainHandItem()||!p.isAlive()||p.isSpectator()||p.isUsingItem()||p.containerMenu!=p.inventoryMenu)return;
  if(action.shifted()!=p.isShiftKeyDown()||ledger(p).getLong(a.key())>now(p))return;
  if((spec==SeaRelicSpec.FALLEN_OATH||spec==SeaRelicSpec.DEPTH_DEVOURER)&&!p.getOffhandItem().isEmpty())return;
  if(held.isDamageableItem()&&!p.hasInfiniteMaterials()&&held.getMaxDamage()-held.getDamageValue()<=1)return;
  var s=state(p);Vec3 center=p.position().add(0,.8,0);
  boolean ok=switch(a){
   case PARRY->{s.guardUntil=now(p)+24;particles(p,p.getEyePosition(),false,8);yield true;}
   case BOARDING->dash(p,9,42,false);
   case LAST_ORDER->SeaRelicSummons.spawn(p,false,3,300);
   case CHAIN->{var t=MarineWeaponAbilities.aim(p,24);if(t==null)yield false;line(p,p.getEyePosition(),t.getBoundingBox().getCenter(),false);hit(p,t,20,0);pull(p,t,p.position().add(0,1,0),1.5);yield true;}
   case CHAIN_SWEEP->{for(var t:around(p,center,5)){hit(p,t,36,0);particles(p,t.getBoundingBox().getCenter(),false,5);}ring(p,center,5,false);yield true;}
   case GRAPPLE->{Vec3 end=trace(p,24);var t=MarineWeaponAbilities.aim(p,24);if(t!=null&&(t.getBbHeight()>2||CombatTargeting.controlResistant(t)))end=t.getBoundingBox().getCenter();else if(end.distanceToSqr(p.getEyePosition().add(p.getLookAngle().scale(24)))<.02)yield false;Vec3 v=end.subtract(p.getEyePosition());if(v.lengthSqr()<1)yield false;line(p,p.getEyePosition(),end,false);p.setDeltaMovement(v.normalize().scale(1.65));p.hurtMarked=true;yield true;}
   case HARPOON_THROW->throwHarpoon(p,held);
   case HARPOON_VOLLEY->volley(p,held);
   case HARPOON_VORTEX->zone(p,Kind.VORTEX,mark(p,24),5,100,6,0,0);
   case SOUL_SHOT->bolt(p,25,0,null,0,0);
   case SOUL_VOLLEY->{var targets=around(p,p.getEyePosition(),25).stream().filter(t->p.hasLineOfSight(t)&&p.getLookAngle().dot(t.getBoundingBox().getCenter().subtract(p.getEyePosition()).normalize())>.15).toList();if(targets.isEmpty())yield false;boolean any=false;for(int i=0;i<3;i++)any|=bolt(p,16,0,targets.get(i%targets.size()),i*5,(i-1)*.18);yield any;}
   case SOUL_STEP->dash(p,10,0,true);
   case LAMENT->zone(p,Kind.LAMENT,center,20,100,9,12,0);
   case CROSS_CUT->{arc(p,5,50,0);ring(p,center,4,false);yield true;}
   case SPECTRAL_DASH->{if(s.zones.size()>=6||!dash(p,8,24,true))yield false;yield zone(p,Kind.DASH,p.position().add(0,1,0),10,20,4,24,0);}
   case DEAD_SEA_OATH->zone(p,Kind.OATH,mark(p,18),5,90,7,0,0);
   case TENTACLE_GRAB->{var t=MarineWeaponAbilities.aim(p,12);if(t==null)yield false;hit(p,t,28,18);pull(p,t,center,1.2);line(p,p.getEyePosition(),t.getBoundingBox().getCenter(),true);yield true;}
   case TENTACLE_ERUPTION->zone(p,Kind.TENTACLES,mark(p,14),12,36,4,24,12);
   case ABYSS_HEART->zone(p,Kind.HEART,mark(p,18),5,120,8,10,9);
   case MOR_BOLT->bolt(p,32,8,null,0,0);
   case ABYSS_BEAM->zone(p,Kind.BEAM,center,10,40,28,16,8);
   case MOR_SUMMON->SeaRelicSummons.spawn(p,true,3,400);
   case MOR_STORM->zone(p,Kind.STORM,mark(p,24),20,160,12,14,9);
   case FLOOR_WAVE->zone(p,Kind.WAVE,center,4,24,10,40,12);
   case DEPTH_EXECUTION->{var t=MarineWeaponAbilities.aim(p,6);if(t==null)yield false;int n=pressure(p,t);boolean h=hit(p,t,46+Math.min(t instanceof Player?20:50,n*.5F),0);if(h)s.pressure.remove(t.getUUID());yield h;}
   case ABYSS_UPRISING->zone(p,Kind.UPRISING,mark(p,12),20,80,9,24,12);
  };
  if(!ok)return;ledger(p).putLong(a.key(),now(p)+org.slavicmyths.content.armor.end.EndArmorEffects.weaponCooldown(p,a.cooldown));
  if(!held.isEmpty()){if(a!=SeaRelicAbility.HARPOON_THROW&&!p.hasInfiniteMaterials())held.hurtAndBreak(action==WeaponInputHandler.Action.LEFT_CLICK?1:2,p,EquipmentSlot.MAINHAND);sync(p,held,spec);}
  p.swing(InteractionHand.MAIN_HAND,true);if(spec==SeaRelicSpec.FALLEN_OATH)p.swing(InteractionHand.OFF_HAND,true);
  p.playSound(a==SeaRelicAbility.HARPOON_THROW?SoundEvents.TRIDENT_THROW.value():SoundEvents.SOUL_ESCAPE.value(),.65F,1F);
 }
 private static void sync(ServerPlayer p,ItemStack held,SeaRelicSpec spec){
  if(held.isEmpty())return;var tag=held.getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag();boolean changed=false;
  for(var a:SeaRelicAbility.forWeapon(spec)){long value=ledger(p).getLong(a.key());if(tag.getLong(a.key())!=value){tag.putLong(a.key(),value);changed=true;}}
  if(changed)held.set(DataComponents.CUSTOM_DATA,CustomData.of(tag));
 }
 @SubscribeEvent public static void melee(LivingDamageEvent.Post event){
  if(event.getNewDamage()<=0||!event.getSource().is(DamageTypes.PLAYER_ATTACK)||!(event.getSource().getDirectEntity() instanceof ServerPlayer p))return;
  var spec=SeaRelicWeapons.spec(p.getMainHandItem());if(spec==SeaRelicSpec.ABYSS_HAND||spec==SeaRelicSpec.DEPTH_DEVOURER)applyPressure(p,event.getEntity(),spec==SeaRelicSpec.ABYSS_HAND?10:8);
 }
 @SubscribeEvent public static void parry(LivingIncomingDamageEvent event){
  if(!(event.getEntity() instanceof ServerPlayer p)||SeaRelicWeapons.spec(p.getMainHandItem())!=SeaRelicSpec.CAPTAIN_SABRE||event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)||event.getSource().is(DamageTypeTags.IS_EXPLOSION))return;
  var s=ACTIVE.get(p);if(s==null||s.level!=p.serverLevel()||s.guardUntil<=now(p)||!(event.getSource().getEntity() instanceof LivingEntity attacker)||!legal(p,attacker))return;
  Vec3 source=event.getSource().getSourcePosition();if(source==null||p.getLookAngle().dot(source.subtract(p.getEyePosition()).normalize())<.2)return;
  s.guardUntil=0;event.setCanceled(true);if(p.distanceToSqr(attacker)<36&&p.hasLineOfSight(attacker))hit(p,attacker,48,0);p.playSound(SoundEvents.SHIELD_BLOCK,1,.8F);
 }
 @SubscribeEvent public static void tick(PlayerTickEvent.Post event){
  if(!(event.getEntity() instanceof ServerPlayer p))return;if(!p.isAlive()||p.isSpectator()){ACTIVE.remove(p);return;}
  var spec=SeaRelicWeapons.spec(p.getMainHandItem());if(spec!=null&&p.tickCount%5==0)sync(p,p.getMainHandItem(),spec);
  State s=ACTIVE.get(p);if(s==null)return;if(s.level!=p.serverLevel()){ACTIVE.remove(p);return;}
  for(Iterator<Bolt> it=s.bolts.iterator();it.hasNext();){var b=it.next();if(!tickBolt(p,b))it.remove();}
  for(Iterator<Zone> it=s.zones.iterator();it.hasNext();){var z=it.next();if(!tickZone(p,z))it.remove();}
  if(p.tickCount%20==0){var iterator=s.pressure.entrySet().iterator();while(iterator.hasNext()){var e=iterator.next();var q=e.getValue();var entity=s.level.getEntity(e.getKey());if(!(entity instanceof LivingEntity t)||!t.isAlive()||now(p)-q.lastHit()>160){iterator.remove();continue;}if(q.amount()>=80&&p.tickCount%40==0&&legal(p,t))t.hurt(MythDamageSources.periodic("reward_sweep",p),t instanceof Player?1:2);if(now(p)-q.lastHit()>80)e.setValue(new Pressure(Math.max(0,q.amount()-5),q.lastHit()));}}
 }
 private static boolean tickBolt(ServerPlayer p,Bolt b){
  if(b.delay-->0)return true;if(--b.life<=0)return false;
  if(b.target!=null&&p.serverLevel().getEntity(b.target) instanceof LivingEntity t&&legal(p,t)){Vec3 d=t.getBoundingBox().getCenter().subtract(b.position).normalize().scale(1.4);b.velocity=b.velocity.lerp(d,.28).normalize().scale(1.4);}
  Vec3 next=b.position.add(b.velocity);if(!p.serverLevel().hasChunkAt(BlockPos.containing(next)))return false;
  var wall=p.serverLevel().clip(new ClipContext(b.position,next,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,p));Vec3 end=wall.getLocation();LivingEntity target=null;double nearest=b.position.distanceToSqr(end)+.001;
  for(var t:p.serverLevel().getEntitiesOfClass(LivingEntity.class,new AABB(b.position,end).inflate(.35),x->legal(p,x))){var crossing=t.getBoundingBox().inflate(.2).clip(b.position,end);if(crossing.isPresent()&&b.position.distanceToSqr(crossing.get())<nearest){nearest=b.position.distanceToSqr(crossing.get());target=t;}}
  line(p,b.position,end,b.pressure>0);if(target!=null){hit(p,target,b.damage,b.pressure);particles(p,target.getBoundingBox().getCenter(),b.pressure>0,10);return false;}
  if(wall.getType()!=HitResult.Type.MISS)return false;b.position=next;return true;
 }
 private static boolean tickZone(ServerPlayer p,Zone z){
  int age=z.age++;if(age>=z.total)return false;if(age%z.interval!=0)return true;
  Vec3 center=z.kind==Kind.LAMENT||z.kind==Kind.BEAM||z.kind==Kind.DASH?p.position().add(0,.8,0):z.center;boolean mor=z.pressure>0;
  if(!p.serverLevel().hasChunkAt(BlockPos.containing(center))||p.position().distanceToSqr(center)>64*64)return false;
  if(z.kind==Kind.BEAM){Vec3 end=trace(p,z.radius);line(p,p.getEyePosition(),end,true);var t=MarineWeaponAbilities.aim(p,z.radius);if(t!=null)hit(p,t,z.damage,z.pressure);return true;}
  if(z.kind==Kind.WAVE){double outer=z.radius*(age+z.interval)/(double)z.total;ring(p,center,outer,true);for(var t:around(p,center,outer))if(z.hits.add(t.getUUID()))hit(p,t,z.damage,z.pressure);return true;}
  ring(p,center,z.radius,mor);boolean vortex=z.kind==Kind.VORTEX||z.kind==Kind.OATH||z.kind==Kind.HEART;
  for(var t:around(p,center,z.radius)){
   if(vortex)pull(p,t,center,.26);
   if(z.kind==Kind.OATH&&(age==70||age==85)){hit(p,t,32,0);line(p,center.add(age==70?-4:4,1,0),t.getBoundingBox().getCenter(),false);}
   if(z.damage>0&&(z.kind!=Kind.HEART||age%20==0)){
    if(hit(p,t,z.damage,z.pressure)&&(z.kind==Kind.HEART||z.kind==Kind.STORM))t.addEffect(new MobEffectInstance(ModEffects.MOROVA_PLAGUE,80,0),p);
    if(z.kind==Kind.TENTACLES||z.kind==Kind.UPRISING)for(int i=0;i<8;i++){double f=i/7D;particles(p,t.position().add(Math.sin(f*2)*f,3*f,Math.cos(f*2)*f),true,2);}
   }
  }return true;
 }
 @SubscribeEvent public static void logout(PlayerEvent.PlayerLoggedOutEvent e){if(e.getEntity() instanceof ServerPlayer p)ACTIVE.remove(p);}
 @SubscribeEvent public static void dimension(PlayerEvent.PlayerChangedDimensionEvent e){if(e.getEntity() instanceof ServerPlayer p)ACTIVE.remove(p);}
 private SeaRelicSkills(){}
}
