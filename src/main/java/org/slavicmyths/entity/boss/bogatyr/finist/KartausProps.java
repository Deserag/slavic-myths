package org.slavicmyths.entity.boss.bogatyr.finist;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.*;
import net.minecraft.world.phys.Vec3;
import org.slavicmyths.finist.FalconAction;
import org.slavicmyths.finist.FinistContent;
import org.slavicmyths.finist.KartausEncounter;

/** Authoritative anchor, curse deadline and guard plan; public membership sets remain native. */
final class KartausProps {
    private final KartausEntity boss;
    private final List<Vec3> guardPlan=new ArrayList<>();
    private UUID anchor;
    private long curseImmune;
    KartausProps(KartausEntity boss){this.boss=boss;}
    long curseImmune(){return curseImmune;}
    void clear(ServerLevel w){for(var id:new ArrayList<>(boss.banners)){var e=w.getEntity(id);if(e!=null)e.discard();}for(var id:new ArrayList<>(boss.guards)){var e=w.getEntity(id);if(e!=null)e.discard();}var a=anchor();if(a!=null)a.discard();anchor=null;boss.banners.clear();boss.guards.clear();}
 BannerEntity anchor(){return boss.level() instanceof ServerLevel w&&anchor!=null&&w.getEntity(anchor) instanceof BannerEntity a?a:null;}
 BannerEntity closestBanner(){return boss.level() instanceof ServerLevel w?boss.banners.stream().map(w::getEntity).filter(BannerEntity.class::isInstance).map(BannerEntity.class::cast).min(Comparator.comparingDouble(boss::distanceToSqr)).orElse(null):null;}
 float mitigation(){if(boss.action()==FalconAction.STAGGER)return 0;int n=0;if(boss.level() instanceof ServerLevel w)for(var id:boss.banners)if(w.getEntity(id) instanceof BannerEntity a&&a.isAlive()&&boss.distanceTo(a)<=11)n++;return Math.min(.4F,.1F+n*.15F);}
 void releaseCurse(boolean rescued){var a=anchor();if(a!=null)a.discard();anchor=null;var f=boss.hero();if(f!=null)f.clearCurse();curseImmune=boss.level().getGameTime()+180;if(boss.isAlive()){boss.begin(FalconAction.STAGGER,rescued?50:20);boss.cue("entity.falcon.chain_break");}}
 void propGone(BannerEntity a,boolean destroyed){if(a.anchor()){releaseCurse(destroyed);return;}boss.banners.remove(a.getUUID());boss.syncBanners();if(boss.banners.isEmpty()){boss.cooldown("banner",160);boss.begin(FalconAction.STAGGER,60);boss.cue("entity.kartaus.barrier_break");}}
 private Vec3 propSpot(boolean curse){if(!(boss.level() instanceof ServerLevel w))return null;for(int n=0;n<12;n++){double angle=(boss.getYRot()+n*30)*Math.PI/180;var at=KartausEncounter.ground(w,boss.position().add(Math.cos(angle)*(curse?5:7),0,Math.sin(angle)*(curse?5:7)),curse?.7:.85,curse?1:2);if(at==null||boss.center.distanceToSqr(at)>17*17||boss.getTarget()!=null&&at.distanceToSqr(boss.getTarget().position())<16)continue;boolean close=boss.banners.stream().map(w::getEntity).filter(Objects::nonNull).anyMatch(b->at.distanceToSqr(b.position())<25);if(!close)return at;}return null;}
 boolean plant(){if(!(boss.level() instanceof ServerLevel w)||boss.banners.size()>=(boss.phase==1?1:2))return false;var at=propSpot(false);if(at==null)return false;var a=FinistContent.BANNER.get().create(w);a.boss=boss.getUUID();a.encounter=boss.encounter;a.moveTo(at.x,at.y,at.z,boss.getYRot(),0);if(!w.addFreshEntity(a))return false;boss.banners.add(a.getUUID());boss.syncBanners();return true;}
 boolean bindFalcon(){var f=boss.hero();if(!(boss.level() instanceof ServerLevel w)||f==null||f.morphed()||f.recovering()||anchor()!=null||boss.level().getGameTime()<curseImmune||boss.phase<2)return false;var at=propSpot(true);if(at==null)return false;var a=FinistContent.ANCHOR.get().create(w);a.boss=boss.getUUID();a.encounter=boss.encounter;a.expiry=w.getGameTime()+240;a.moveTo(at.x,at.y,at.z,0,0);if(!w.addFreshEntity(a))return false;anchor=a.getUUID();f.curse(a);boss.cue("entity.falcon.chained");return true;}
 void planGuards(){guardPlan.clear();if(!(boss.level() instanceof ServerLevel w)||boss.getTarget()==null)return;int count=Math.min(3,boss.phase==1?2:3)-boss.guards.size();for(int n=0;n<12&&guardPlan.size()<count;n++){double a=n*Math.PI/6;var at=KartausEncounter.ground(w,boss.position().add(Math.cos(a)*9,0,Math.sin(a)*9),.7,2.5);if(at!=null&&at.distanceToSqr(boss.getTarget().position())>=25&&boss.center.distanceToSqr(at)<=24*24)guardPlan.add(at);}boss.syncGuardPlan(guardPlan);}
 boolean guardBanner(Mob m){if(!(boss.level() instanceof ServerLevel w))return false;for(var id:boss.banners)if(w.getEntity(id) instanceof BannerEntity a&&a.isAlive()&&m.distanceTo(a)<=11)return true;return false;}
 void summonGuards(){if(!(boss.level() instanceof ServerLevel w)||boss.getTarget()==null)return;if(guardPlan.isEmpty())planGuards();for(var at:new ArrayList<>(guardPlan)){if(boss.guards.size()>=Math.min(3,boss.phase==1?2:3)||!org.slavicmyths.skim.HeroCalls.safeSpot(w,at,.7,2.5))continue;var m=EntityType.WITHER_SKELETON.create(w);m.moveTo(at.x,at.y,at.z,0,0);m.setItemSlot(EquipmentSlot.MAINHAND,new ItemStack(Items.STONE_SWORD));m.setDropChance(EquipmentSlot.MAINHAND,0);m.setCanPickUpLoot(false);m.setPersistenceRequired();m.getPersistentData().putUUID("KartausBoss174",boss.getUUID());if(boss.encounter!=null)m.getPersistentData().putUUID("KartausEncounter174",boss.encounter);m.targetSelector.removeAllGoals(g->true);m.goalSelector.removeAllGoals(g->g instanceof net.minecraft.world.entity.ai.goal.RangedBowAttackGoal||g instanceof net.minecraft.world.entity.ai.goal.MeleeAttackGoal);m.goalSelector.addGoal(2,new net.minecraft.world.entity.ai.goal.MeleeAttackGoal(m,1.1,false){@Override protected int getAttackInterval(){return guardBanner(m)?18:20;}});m.setTarget(boss.getTarget());if(w.addFreshEntity(m))boss.guards.add(m.getUUID());}guardPlan.clear();}

}
