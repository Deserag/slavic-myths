package org.slavicmyths.entity.boss.badlands.ai;

import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.Heightmap;
import static org.slavicmyths.entity.boss.badlands.GriffonVulture.*;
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

    /** Entity-owned mutable and synchronized state, with no second copy of counters. */
    public interface State {
        int strikeAge(); void strikeAge(int value);
        int flightAge(); void flightAge(int value);
        int rest(); void rest(int value);
        int cooldown(); void cooldown(int value);
        void syncStrike(int value);
        void motion(int value);
        void steer(Vec3 destination,double speed);
        int randomInt(int bound);
    }

    /** Preserves native strike, pursuit, patrol and landing order. */
    public static void advance(GriffonVulture bird,ServerLevel w,ServerPlayer target,BlockPos home,boolean dungeonFlock,State state){
        if(state.strikeAge()>0){
            state.motion(STRIKE);state.syncStrike(state.strikeAge());
            if(target!=null&&state.strikeAge()==6&&bird.distanceToSqr(target)<6.25&&bird.hasLineOfSight(target))bird.doHurtTarget(target);
            if(target!=null)state.steer(target.position().add(0,.65,0),.32);
            state.strikeAge(state.strikeAge()+1);if(state.strikeAge()>14){state.strikeAge(0);state.syncStrike(0);state.cooldown(28+state.randomInt(25));state.motion(FLAP);}
            return;
        }
        if(target!=null){
            state.rest(0);state.flightAge(0);
            if(state.cooldown()==0&&bird.distanceToSqr(target)<5.5&&bird.hasLineOfSight(target)){state.strikeAge(1);state.syncStrike(1);state.motion(STRIKE);return;}
            if(state.cooldown()>0){state.motion(FLAP);double a=(bird.tickCount+bird.getId()*11)*.09;state.steer(target.position().add(Math.cos(a)*7,5,Math.sin(a)*7),.48);}
            else{state.motion(DIVE);state.steer(target.position().add(0,.75,0),.62);}
            return;
        }
        if(bird.motion()==REST&&bird.onGround()){int previous=state.rest();state.rest(previous-1);if(previous>0){bird.setDeltaMovement(bird.getDeltaMovement().multiply(.7,1,.7));return;}}
        double angle=w.getGameTime()*.018+(bird.getId()%6)*Math.PI/3;
        Vec3 anchor=Vec3.atCenterOf(home);
        double x=anchor.x+Math.cos(angle)*15,z=anchor.z+Math.sin(angle)*15;
        if(!w.hasChunkAt(BlockPos.containing(x,0,z)))return;
        BlockPos ground=dungeonFlock?BlockPos.containing(x,home.getY(),z):w.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,BlockPos.containing(x,0,z));
        state.flightAge(state.flightAge()+1);if(state.flightAge()>450+(bird.getId()%6)*22){
            double lx=anchor.x+Math.cos((bird.getId()%6)*Math.PI/3)*4,lz=anchor.z+Math.sin((bird.getId()%6)*Math.PI/3)*4;
            if(!w.hasChunkAt(BlockPos.containing(lx,0,lz)))return;
            BlockPos landing=dungeonFlock?BlockPos.containing(lx,home.getY(),lz):w.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,BlockPos.containing(lx,0,lz));
            state.motion(LAND);Vec3 at=Vec3.atBottomCenterOf(landing);
            if(bird.onGround()&&bird.distanceToSqr(at)<4){state.motion(REST);state.flightAge(0);state.rest(90+state.randomInt(120));return;}
            if(bird.position().distanceToSqr(at)<1.5){bird.setNoGravity(false);bird.setDeltaMovement(0,-.12,0);}
            else state.steer(at,.27);
            if(state.flightAge()>780){state.flightAge(0);state.motion(FLAP);}
        }else{
            state.motion(state.flightAge()<40||state.flightAge()%100<25?FLAP:GLIDE);
            state.steer(new Vec3(x,Math.min(w.getMaxBuildHeight()-4,Math.max(home.getY(),ground.getY())+(dungeonFlock?5:10)+(bird.getId()%3)*1.5),z),.38);
        }
    }
}
