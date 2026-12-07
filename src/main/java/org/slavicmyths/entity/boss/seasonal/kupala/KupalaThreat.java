package org.slavicmyths.entity.boss.seasonal.kupala;

import org.slavicmyths.entity.boss.shared.CreatureBossBar;
import org.slavicmyths.kupala.KupalaElements;
import org.slavicmyths.kupala.KupalaRules;


import java.util.*;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.slavicmyths.combat.*;
import static org.slavicmyths.kupala.KupalaRules.*;

import java.util.function.Predicate;
import java.util.function.Supplier;

/** Per-boss threat history, decay and target selection; not persisted. */
final class KupalaThreat {
 private final KupalaBoss owner;
 private final Predicate<Player> eligible;
 private final Supplier<List<Player>> candidates;
 private record Aggro(double score,long tick,long rangedTick){}
 private final Map<UUID,Aggro> aggro=new HashMap<>();
 KupalaThreat(KupalaBoss owner,Predicate<Player> eligible,Supplier<List<Player>> candidates){
  this.owner=owner;this.eligible=eligible;this.candidates=candidates;
 }
 void recordThreat(Player p,float damage,boolean ranged){
  if(!eligible.test(p))return;long now=owner.level().getGameTime();Aggro old=aggro.get(p.getUUID());double prev=old==null?0:decay(old.score,now-old.tick);
  aggro.put(p.getUUID(),new Aggro(threat(prev,damage,owner.distanceTo(p),ranged),now,ranged?now:old==null?-10000:old.rangedTick));
 }
 private double score(Player p,Player current,long now){Aggro a=aggro.get(p.getUUID());return priority(a==null?0:decay(a.score,now-a.tick),owner.distanceTo(p),p==current);}
 boolean rangedRecently(Player p){Aggro a=aggro.get(p.getUUID());return a!=null&&owner.level().getGameTime()-a.rangedTick<=120;}
 Player select(Player current){
  long now=owner.level().getGameTime();aggro.entrySet().removeIf(e->now-e.getValue().tick>600||decay(e.getValue().score,now-e.getValue().tick)<.1);
  return candidates.get().stream().max(Comparator.comparingDouble(p->score(p,current,now))).orElse(null);
 }
}
