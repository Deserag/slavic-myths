package org.slavicmyths.entity.boss.mor.morovoy.ai;

import java.util.List;
import java.util.Comparator;
import java.util.function.Supplier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.slavicmyths.entity.boss.mor.morovoy.MorovoyFireZmey;

/** Zmey target eligibility and original local nearest-player selection. */
public final class ZmeyTargeting {
 private ZmeyTargeting(){}
 public static boolean canDamage(MorovoyFireZmey boss,LivingEntity target){return target!=boss&&target.isAlive()&&target.level()==boss.level()&&!(target instanceof MorovoyFireZmey)&&(!(target instanceof Player p)||!p.isCreative()&&!p.isSpectator())&&!boss.isAlliedTo(target)&&org.slavicmyths.combat.CombatTargeting.canAttack(boss,target,org.slavicmyths.combat.CombatTargeting.Context.ACQUIRE);}
 public static LivingEntity select(MorovoyFireZmey boss,Supplier<Vec3> anchor){List<ServerPlayer> list=((ServerLevel)boss.level()).getPlayers(p->boss.canDamage(p)&&p.distanceToSqr(anchor.get())<=90*90&&p.distanceToSqr(boss)<=82*82);if(!list.isEmpty())return list.stream().min(Comparator.comparingDouble(boss::distanceToSqr)).orElse(null);
  LivingEntity attacker=boss.getLastHurtByMob();
  return org.slavicmyths.mor.MorRetaliation.recentGolem(boss,attacker)&&attacker.distanceToSqr(anchor.get())<=90*90?attacker:null;
 }
}
