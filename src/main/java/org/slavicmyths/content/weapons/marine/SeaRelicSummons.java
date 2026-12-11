package org.slavicmyths.content.weapons.marine;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.*;
import net.minecraft.world.phys.*;
import net.minecraft.world.effect.MobEffectInstance;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.*;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import org.slavicmyths.combat.*;
import org.slavicmyths.registry.ModEffects;

/** Temporary allied sailors; no vanilla autonomous attacks or summon loot. */
@EventBusSubscriber(modid="slavicmyths")
public final class SeaRelicSummons {
 public static final String OWNER="SeaRelicSummonOwner";
 private static final String UNTIL="SeaRelicSummonUntil",MOR="SeaRelicSummonMor",ATTACK="SeaRelicSummonAttack";
 public static boolean owned(Entity e){return e!=null&&e.getPersistentData().hasUUID(OWNER);}
 public static boolean spawn(ServerPlayer p,boolean mor,int count,int duration){
  var w=p.serverLevel();int existing=w.getEntitiesOfClass(Mob.class,p.getBoundingBox().inflate(64),e->owned(e)&&e.getPersistentData().getUUID(OWNER).equals(p.getUUID())).size();
  int made=0;for(int i=0;i<Math.min(count,Math.max(0,6-existing));i++){
   Mob mob=mor?org.slavicmyths.marine.forbiddencity.MorCityContent.DROWNED.get().create(w):org.slavicmyths.marine.cursedship.crew.CursedCrewContent.DROWNED.get().create(w);
   if(mob==null)continue;double a=i*Math.PI*2/count;Vec3 at=p.position().add(Math.cos(a)*2,0,Math.sin(a)*2);var pos=BlockPos.containing(at);mob.setPos(at);
   if(!w.hasChunkAt(pos)||!w.getWorldBorder().isWithinBounds(pos)||!w.noCollision(mob.getBoundingBox())){mob.discard();continue;}
   mob.setNoAi(true);mob.setPersistenceRequired();var hp=mob.getAttribute(Attributes.MAX_HEALTH);if(hp!=null)hp.setBaseValue(mor?50:35);mob.setHealth(mob.getMaxHealth());mob.setItemSlot(EquipmentSlot.MAINHAND,new ItemStack(Items.IRON_SWORD));
   var tag=mob.getPersistentData();tag.putUUID(OWNER,p.getUUID());tag.putLong(UNTIL,w.getGameTime()+duration);tag.putBoolean(MOR,mor);tag.putBoolean("ClassXpArtificial",true);
   if(w.addFreshEntity(mob))made++;else mob.discard();
  }return made>0;
 }
 @SubscribeEvent public static void tick(EntityTickEvent.Post event){
  if(!(event.getEntity() instanceof Mob mob)||!owned(mob)||!(mob.level() instanceof ServerLevel w))return;
  var d=mob.getPersistentData();ServerPlayer p=w.getServer().getPlayerList().getPlayer(d.getUUID(OWNER));
  if(p==null||!p.isAlive()||p.isSpectator()||p.level()!=w||w.getGameTime()>=d.getLong(UNTIL)||mob.distanceToSqr(p)>64*64){mob.discard();return;}
  mob.setRemainingFireTicks(0);mob.setNoAi(true);LivingEntity t=p.getLastHurtMob();
  if(t==null||!CombatTargeting.canAttack(p,t,CombatTargeting.Context.AREA)||mob.distanceToSqr(t)>24*24||!p.hasLineOfSight(t))
   t=w.getEntitiesOfClass(LivingEntity.class,mob.getBoundingBox().inflate(16),e->CombatTargeting.isHostileTo(p,e)&&p.hasLineOfSight(e)).stream().min(java.util.Comparator.comparingDouble(mob::distanceToSqr)).orElse(null);
  Vec3 dest=t==null?p.position():t.position(),delta=dest.subtract(mob.position());double dist=delta.length();
  if(dist>(t==null?2.5:2.1)){Vec3 step=delta.normalize().scale(.23);if(!mob.isInWaterOrBubble())step=new Vec3(step.x,0,step.z);mob.move(MoverType.SELF,step);mob.setYRot((float)(Math.atan2(-step.x,step.z)*180/Math.PI));}
  if(t!=null&&dist<=3&&mob.hasLineOfSight(t)&&w.getGameTime()>=d.getLong(ATTACK)){
   d.putLong(ATTACK,w.getGameTime()+25);mob.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
   if(t.hurt(MythDamageSources.periodic("reward_sweep",p),d.getBoolean(MOR)?12:9)&&d.getBoolean(MOR))t.addEffect(new MobEffectInstance(ModEffects.MOROVA_PLAGUE,60,0),p);
  }
 }
 @SubscribeEvent public static void drops(LivingDropsEvent e){if(owned(e.getEntity()))e.getDrops().clear();}
 @SubscribeEvent public static void experience(LivingExperienceDropEvent e){if(owned(e.getEntity()))e.setDroppedExperience(0);}
 @SubscribeEvent public static void incoming(LivingIncomingDamageEvent e){if(owned(e.getSource().getEntity())||owned(e.getSource().getDirectEntity()))e.setCanceled(true);}
 private SeaRelicSummons(){}
}
