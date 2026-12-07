package org.slavicmyths.content.runes.gorynych;
import java.util.Set;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import org.slavicmyths.entity.boss.serpent.gorynych.BreathCloud;
import org.slavicmyths.gorynych.FlameVfx;
import org.slavicmyths.entity.boss.serpent.gorynych.Gorynych;
import org.slavicmyths.gorynych.GorynychContent;
import org.slavicmyths.gorynych.GorynychLedger;
import org.slavicmyths.gorynych.StormCrossbow;

/** Dragon rune execution; encounter entities, VFX and original event facade retain their contracts. */
public final class GorynychRuneEffects {
private static final ThreadLocal<Boolean> SECONDARY=ThreadLocal.withInitial(()->false);
public static boolean supports(ItemStack s,String id){String category=org.slavicmyths.content.runes.Runes.category(s);return switch(id){case "mor_breath"->Set.of("sword","dagger","spear","heavy","staff","whip").contains(category);case "dragon_flame"->Set.of("sword","dagger","spear","heavy","whip").contains(category);case "storm_strike"->category.equals("bow");default->false;};}
public static void hit(LivingDamageEvent.Post e){if(e.getEntity().level().isClientSide||e.getNewDamage()<=0||SECONDARY.get()||e.getSource().getDirectEntity()==null)return;var from=e.getSource().getEntity();if(!(from instanceof LivingEntity owner)||!BreathCloud.allowed(owner,e.getEntity()))return;ItemStack weapon=owner.getMainHandItem();boolean ranged=e.getSource().getDirectEntity() instanceof Projectile;if(e.getSource().getDirectEntity() instanceof AbstractArrow arrow&&arrow.getWeaponItem()!=null)weapon=arrow.getWeaponItem();var n=GorynychLedger.part(owner instanceof ServerPlayer p?org.slavicmyths.rpg.PathData.data(p):owner.getPersistentData(),"GorynychRuneCounters");for(String rune:GorynychContent.RUNES){if(!supports(weapon,rune)||!org.slavicmyths.content.runes.Runes.has(weapon,rune)||(rune.equals("storm_strike")?!ranged:ranged&&!org.slavicmyths.content.runes.Runes.category(weapon).equals("staff")))continue;int threshold=rune.equals("mor_breath")?5:4;int count=n.getInt(rune)+1;n.putInt(rune,count%threshold);if(count%threshold==0)burst(owner,e.getEntity().position(),rune.equals("mor_breath")?0:rune.equals("dragon_flame")?1:2,rune.equals("mor_breath")?2:3,e.getEntity());}}
public static void impact(net.neoforged.neoforge.event.entity.ProjectileImpactEvent e){var shot=e.getProjectile();int mode=shot.getPersistentData().getInt("GorynychSpecial");if(mode<1||mode>3||!(shot.getOwner() instanceof LivingEntity owner)||owner.level().isClientSide)return;if(mode==3&&shot instanceof AbstractArrow&&e.getRayTraceResult() instanceof EntityHitResult)return;shot.getPersistentData().remove("GorynychSpecial");if(mode==3)StormCrossbow.burst(owner,e.getRayTraceResult().getLocation());else burst(owner,e.getRayTraceResult().getLocation(),mode-1,3);}
public static void burst(LivingEntity owner,Vec3 at,int type,double radius){burst(owner,at,type,radius,null);}
private static void burst(LivingEntity owner,Vec3 at,int type,double radius,LivingEntity excluded){if(!(owner.level() instanceof ServerLevel w))return;SECONDARY.set(true);try{if(type==0){var cloud=GorynychContent.CLOUD.get().create(w);if(cloud!=null){cloud.configure(owner,0,at,3);w.addFreshEntity(cloud);}return;}for(var target:w.getEntitiesOfClass(LivingEntity.class,new AABB(at.subtract(radius,radius,radius),at.add(radius,radius,radius)),t->t!=excluded&&BreathCloud.allowed(owner,t)&&t.position().distanceToSqr(at)<=radius*radius)){if(w.clip(new net.minecraft.world.level.ClipContext(at.add(0,.5,0),target.getEyePosition(),net.minecraft.world.level.ClipContext.Block.COLLIDER,net.minecraft.world.level.ClipContext.Fluid.NONE,owner)).getType()!=HitResult.Type.MISS)continue;if(type==1){target.hurt(org.slavicmyths.combat.MythDamageSources.periodic("gorynych_fire",owner),5);target.igniteForSeconds(2);}else{var delta=target.position().subtract(at).normalize().scale(.65);target.setDeltaMovement(target.getDeltaMovement().add(delta.x,.2,delta.z));target.hurtMarked=true;if(target instanceof Mob mob&&!(mob instanceof Gorynych)){mob.getNavigation().stop();mob.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,20,2));}}}if(type==1)FlameVfx.play(w,at,radius);else w.sendParticles(BreathCloud.particle(type),at.x,at.y+.3,at.z,36,radius,.4,radius,.04);}finally{SECONDARY.set(false);}}
 private GorynychRuneEffects() {}
}
