package org.slavicmyths.entity.boss.seasonal.ai;

import java.util.List;
import java.util.UUID;
import java.util.function.Predicate;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import org.slavicmyths.combat.CombatTargeting;
import net.minecraft.world.phys.Vec3;

/** Shared player admission, native queries and UUID resolution; arena policy remains species-owned. */
public final class SeasonalTargeting {
    private SeasonalTargeting() {}

    public static boolean base(Monster owner,Player p){
        return p.isAlive()&&!p.isCreative()&&!p.isSpectator()&&CombatTargeting.canAttack(owner,p,CombatTargeting.Context.AREA);
    }
    public static Player resolve(Monster owner,UUID id,Predicate<Player> eligible){
        return id!=null&&owner.level() instanceof ServerLevel w&&w.getEntity(id) instanceof Player p&&eligible.test(p)?p:null;
    }
    public static List<Player> nearby(Monster owner,double range,Predicate<Player> eligible){
        return owner.level().getEntitiesOfClass(Player.class,owner.getBoundingBox().inflate(range),eligible);
    }
    private static double horizontal(Vec3 a,Vec3 b){return Math.hypot(a.x-b.x,a.z-b.z);}
    public static List<Player> maslenitsaPlayers(Monster owner,double r,double maxRange,Predicate<Player> eligible){
        return owner.level().getEntitiesOfClass(Player.class,owner.getBoundingBox().inflate(r,48,r),
            p->eligible.test(p)&&horizontal(owner.position(),p.position())<=r
                &&owner.distanceToSqr(p)<=maxRange*maxRange);
    }
}
