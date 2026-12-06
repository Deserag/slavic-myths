package org.slavicmyths.entity.boss.badlands.ai;

import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import org.slavicmyths.entity.boss.badlands.GriffonBoss;
import org.slavicmyths.entity.boss.badlands.GriffonVulture;

/** Native target validation and collision-aware flight steering for neutral and boss-bound vultures. */
public final class GriffonVultureFlightAI {
    private GriffonVultureFlightAI() {}

    public static ServerPlayer enemy(ServerLevel w,GriffonVulture bird,UUID aggressor,UUID bossOwner,boolean dungeonFlock){
        var p=w.getServer().getPlayerList().getPlayer(aggressor);
        if(dungeonFlock&&(!(w.getEntity(bossOwner) instanceof GriffonBoss boss)||!boss.isAlive()||!org.slavicmyths.dungeon.DungeonGuardians.canTarget(boss,p)))return null;
        return p!=null&&p.level()==w&&p.isAlive()&&!p.isCreative()&&!p.isSpectator()&&bird.distanceToSqr(p)<96*96?p:null;
    }

    private static boolean clear(GriffonVulture bird,Vec3 v){return bird.level().noCollision(bird,bird.getBoundingBox().move(v));}

    /** Updates native velocity; null means the close-range damping path must not update yaw. */
    public static Vec3 steer(GriffonVulture bird,Vec3 destination,double speed){
        Vec3 direction=destination.subtract(bird.position());
        if(direction.lengthSqr()<.04){bird.setDeltaMovement(bird.getDeltaMovement().scale(.6));return null;}
        Vec3 v=bird.getDeltaMovement().scale(.55).add(direction.normalize().scale(speed*.45));
        if(!clear(bird,v)){Vec3 up=new Vec3(v.x*.25,.24,v.z*.25);v=clear(bird,up)?up:Vec3.ZERO;}
        bird.setDeltaMovement(v);
        return v;
    }
}
