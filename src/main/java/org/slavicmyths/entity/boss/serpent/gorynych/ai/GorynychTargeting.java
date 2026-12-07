package org.slavicmyths.entity.boss.serpent.gorynych.ai;

import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import org.slavicmyths.entity.boss.serpent.gorynych.Gorynych;
import org.slavicmyths.gorynych.GorynychPlaces;

/** Candidate policy and one transient target cache. */
public final class GorynychTargeting {
 private List<LivingEntity> nearby=List.of();private int nearbyAt=-100;
 public static boolean candidate(Gorynych boss,CompoundTag layout,LivingEntity t){return t!=null&&t.isAlive()&&t!=boss&&t.level()==boss.level()&&GorynychPlaces.bounds(layout).contains(t.position())&&(org.slavicmyths.karachun.NightOwners.owner(t)!=null||layout.getBoolean("Standalone")&&org.slavicmyths.combat.BossRetaliation.recent(boss,t))&&(!(t instanceof ServerPlayer p)||!p.isSpectator()&&!p.isCreative()&&!p.hasDisconnected());}
 public List<LivingEntity> targets(Gorynych boss){if(boss.tickCount-nearbyAt>=10){nearby=boss.level().getEntitiesOfClass(LivingEntity.class,boss.getBoundingBox().inflate(48,30,48),boss::candidate);nearbyAt=boss.tickCount;}return nearby.stream().filter(boss::candidate).toList();}
}
