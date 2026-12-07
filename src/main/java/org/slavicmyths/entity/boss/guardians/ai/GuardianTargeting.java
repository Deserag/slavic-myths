package org.slavicmyths.entity.boss.guardians.ai;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import org.slavicmyths.entity.boss.guardians.GuardianEntity;
import org.slavicmyths.karachun.NightOwners;

/** Shared target eligibility; retaliation precedence is intentionally retained. */
public final class GuardianTargeting {
 private GuardianTargeting(){}
 public static boolean candidate(GuardianEntity guardian,LivingEntity e){if(e==null||!e.isAlive()||e==guardian||e.level()!=guardian.level()||org.slavicmyths.combat.CreatureSafety.protectedPlayer(e)||!guardian.arena().contains(e.position()))return false;if(org.slavicmyths.combat.BossRetaliation.recent(guardian,e))return true;if(NightOwners.owner(e)==null)return false;if(e instanceof ServerPlayer p)return !p.isCreative()&&!p.isSpectator()&&!p.hasDisconnected();return org.slavicmyths.bogatyr.HeroThreats.availableHero(e)||e instanceof org.slavicmyths.entity.boss.winter.morozko.PlayerDouble||e instanceof org.slavicmyths.quest185.WolfSupport||e instanceof net.minecraft.world.entity.TamableAnimal||e instanceof org.slavicmyths.entity.boss.winter.karachun.NightRaven r&&r.allied();}
}
