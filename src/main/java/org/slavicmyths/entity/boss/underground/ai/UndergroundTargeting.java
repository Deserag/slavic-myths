package org.slavicmyths.entity.boss.underground.ai;

import java.util.function.*;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.slavicmyths.entity.boss.underground.EncounterMob;

/** Shared native-hunt admission, retaining lazy home and leash evaluation. */
public final class UndergroundTargeting {
 private UndergroundTargeting(){}
 public static boolean valid(EncounterMob mob,LivingEntity t,Supplier<BlockPos> home,IntSupplier leash){return t!=null&&org.slavicmyths.combat.CombatTargeting.canAttack(mob,t,org.slavicmyths.combat.CombatTargeting.Context.NATIVE_HUNT)&&t.isAlive()&&t.level()==mob.level()&&!(t instanceof Player p&&(p.isCreative()||p.isSpectator()))&&(home.get()==null||t.distanceToSqr(home.get().getCenter())<=leash.getAsInt()*leash.getAsInt());}
}
