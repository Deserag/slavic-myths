package org.slavicmyths.content.runes.poloz;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.entity.LivingEntity;
import org.slavicmyths.entity.boss.serpent.poloz.GreatPoloz;
import static org.slavicmyths.poloz.PolozRewardEvents.eligible;
import static org.slavicmyths.poloz.PolozRewardEvents.fissure;

/** Original rune proc after the unchanged primary whip hook; uses its existing live recursion guard. */
public final class PolozRuneProc {
public static void afterHit(net.minecraft.server.level.ServerPlayer p,net.minecraft.world.entity.LivingEntity target,net.minecraft.world.item.ItemStack s,long now,net.minecraft.nbt.CompoundTag data,java.util.Set<java.util.UUID> EFFECT){
  if(!org.slavicmyths.content.runes.AdvancedRunes.active(s,"earth_lord_iv"))return;
  // Only one accepted primary strike per tick, including multipart or broad attacks.
  if(data.getLong("PolozRuneHitAt")==now&&data.contains("PolozRuneHitAt"))return;data.putLong("PolozRuneHitAt",now);
  int count=(data.getInt("PolozRuneHits")+1)%4;data.putInt("PolozRuneHits",count);if(count!=0||now<data.getLong("PolozRuneReady"))return;data.putLong("PolozRuneReady",now+400);
  EFFECT.add(p.getUUID());try{Vec3 impact=target.position();if(target instanceof GreatPoloz boss){double distance=boss.getBoundingBox().distanceToSqr(p.getEyePosition());for(var part:boss.parts){double d=part.getBoundingBox().distanceToSqr(p.getEyePosition());if(d<distance){distance=d;impact=part.position();}}boss.rewardFissure(p,6);}fissure(p,impact);final Vec3 center=impact;int n=target instanceof GreatPoloz?1:0;for(var t:p.serverLevel().getEntitiesOfClass(LivingEntity.class,new AABB(impact,impact).inflate(2),t->eligible(p,t)&&!(t instanceof GreatPoloz)&&t.position().distanceToSqr(center)<=4)){if(n++>=4)break;t.invulnerableTime=0;t.hurt(p.damageSources().playerAttack(p),6);}}finally{EFFECT.remove(p.getUUID());}
}
 private PolozRuneProc() {}
}
