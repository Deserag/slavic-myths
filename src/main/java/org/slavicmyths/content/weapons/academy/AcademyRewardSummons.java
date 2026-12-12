package org.slavicmyths.content.weapons.academy;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.event.entity.living.*;
import org.slavicmyths.combat.CombatTargeting;
import org.slavicmyths.entity.boss.end.academy.*;

@EventBusSubscriber(modid="slavicmyths")
public final class AcademyRewardSummons {
 public static final String OWNER="AcademyRewardOwner";
 public static boolean owned(Entity e){return e!=null&&e.getPersistentData().hasUUID(OWNER);}
 public static boolean spawn(ServerPlayer p,AcademyRewardMode mode,int duration){
  var w=p.serverLevel();int existing=w.getEntitiesOfClass(Mob.class,p.getBoundingBox().inflate(64),e->owned(e)&&e.getPersistentData().getUUID(OWNER).equals(p.getUUID())).size();
  int made=0;for(int i=0;i<Math.min(3,Math.max(0,6-existing));i++){
   Mob m=switch(mode){case DREAM->DreamEaterContent.MIRROR.get().create(w);case ARCHIVE->BookwormContent.BOOK.get().create(w);case CREATOR->(i==2?MorStudentContent.ZOMBIE.get():MorStudentContent.SPIRIT.get()).create(w);default->null;};
   if(m==null)continue;double a=i*Math.PI*2/3;boolean fly=mode!=AcademyRewardMode.CREATOR||i!=2;Vec3 at=p.position().add(Math.cos(a)*2,fly?2:0,Math.sin(a)*2);m.setPos(at);
   if(!w.hasChunkAt(BlockPos.containing(at))||!w.getWorldBorder().isWithinBounds(BlockPos.containing(at))||!w.noCollision(m.getBoundingBox())){m.discard();continue;}
   m.setNoAi(true);m.setNoGravity(fly);m.setPersistenceRequired();var d=m.getPersistentData();d.putUUID(OWNER,p.getUUID());d.putString("AcademySummonMode",mode.name());d.putBoolean("AcademySummonFly",fly);d.putBoolean("ClassXpArtificial",true);d.putLong("AcademySummonEnd",w.getGameTime()+duration);
   if(w.addFreshEntity(m))made++;else m.discard();
  }return made>0;
 }
 public static void clearCreator(ServerPlayer p){for(var m:p.serverLevel().getEntitiesOfClass(Mob.class,p.getBoundingBox().inflate(64),x->owned(x)&&x.getPersistentData().getUUID(OWNER).equals(p.getUUID())&&x.getPersistentData().getString("AcademySummonMode").equals("CREATOR")))m.discard();}
 @SubscribeEvent public static void tick(EntityTickEvent.Post e){
  if(!(e.getEntity() instanceof Mob m)||!owned(m)||!(m.level() instanceof ServerLevel w))return;
  var d=m.getPersistentData();var p=w.getServer().getPlayerList().getPlayer(d.getUUID(OWNER));String mode=d.getString("AcademySummonMode");if(!mode.equals("DREAM")&&!mode.equals("ARCHIVE")&&!mode.equals("CREATOR")){m.discard();return;}
  if(p==null||!p.isAlive()||p.isSpectator()||p.level()!=w||w.getGameTime()>=d.getLong("AcademySummonEnd")||m.distanceToSqr(p)>4096||mode.equals("CREATOR")&&(!AcademyRewards.full(p)||AcademyRewardState.armor(p)!=AcademyRewardMode.CREATOR)){m.discard();return;}
  boolean fly=d.getBoolean("AcademySummonFly");m.setNoAi(true);m.setNoGravity(fly);m.setRemainingFireTicks(0);
  LivingEntity t=p.getLastHurtMob();if(t==null||!AcademyRewardCombat.enemy(p,t)||m.distanceToSqr(t)>576)t=w.getEntitiesOfClass(LivingEntity.class,m.getBoundingBox().inflate(18),x->AcademyRewardCombat.enemy(p,x)&&CombatTargeting.isHostileTo(p,x)).stream().min(java.util.Comparator.comparingDouble(m::distanceToSqr)).orElse(null);
  Vec3 dest=t==null?p.position().add(0,fly?2:0,0):t.getBoundingBox().getCenter(),delta=dest.subtract(m.position());double dist=delta.length();
  if(dist>(fly?5:2)){Vec3 step=delta.normalize().scale(.24);if(!fly)step=step.multiply(1,0,1);m.move(MoverType.SELF,step);m.setYRot((float)Math.toDegrees(Math.atan2(-step.x,step.z)));}else m.setDeltaMovement(Vec3.ZERO);
  if(t!=null&&dist<(fly?12:3)&&m.hasLineOfSight(t)&&w.getGameTime()>=d.getLong("AcademySummonAttack")){
   d.putLong("AcademySummonAttack",w.getGameTime()+30);m.swing(net.minecraft.world.InteractionHand.MAIN_HAND);AcademyRewardCombat.line(p,m.getBoundingBox().getCenter(),t.getBoundingBox().getCenter());
   if(AcademyRewardCombat.hit(p,t,mode.equals("ARCHIVE")?10:12,AcademyRewardMode.valueOf(mode))&&mode.equals("DREAM"))Drowsiness.accumulate(t);
  }
 }
 @SubscribeEvent public static void drops(LivingDropsEvent e){if(owned(e.getEntity()))e.getDrops().clear();}
 @SubscribeEvent public static void xp(LivingExperienceDropEvent e){if(owned(e.getEntity()))e.setDroppedExperience(0);}
 @SubscribeEvent public static void incoming(LivingIncomingDamageEvent e){if(owned(e.getSource().getEntity())||owned(e.getSource().getDirectEntity()))e.setCanceled(true);}
 private AcademyRewardSummons(){}
}
