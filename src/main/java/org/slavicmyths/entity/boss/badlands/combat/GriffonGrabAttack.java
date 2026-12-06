package org.slavicmyths.entity.boss.badlands.combat;

import java.util.UUID;
import java.util.function.BiFunction;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import org.slavicmyths.combat.CombatTargeting;
import org.slavicmyths.entity.boss.badlands.GriffonBoss;
import static org.slavicmyths.entity.boss.badlands.rules.GriffonBossRules.*;

/** Runtime grab victim, escape damage and collision-safe carry/release. */
public final class GriffonGrabAttack {
    private UUID grabbed;
    private float escape;
    private Vec3 actionOrigin;
    @FunctionalInterface public interface Fly {void apply(Vec3 v,double speed);}
    @FunctionalInterface public interface Hit {boolean apply(ServerPlayer p,int action,double knockback);}
    public boolean holding(){return grabbed!=null;}
    public void recordDamage(float damage){escape+=damage;}
    public void clear(){grabbed=null;}
    public void reset(){escape=0;grabbed=null;}
    public void advance(ServerLevel w,GriffonBoss boss,ServerPlayer p,int a,int n,Fly fly,Hit hit,BiFunction<ServerLevel,UUID,ServerPlayer> player,Predicate<ServerPlayer> hostile,Supplier<Vec3> forward,Runnable land){
                if(n<22)fly.apply(p.position().add(0,2.4,0),.8);
                if(n==contact(a)&&boss.distanceToSqr(p)<16&&boss.getY()-p.getY()>=1.8&&CombatTargeting.canControl(boss,p)&&hit.apply(p,a,.1)){grabbed=p.getUUID();actionOrigin=boss.position();}
                if(n>=22&&n<49&&grabbed!=null){
                    ServerPlayer victim=player.apply(w,grabbed);
                    if(!hostile.test(victim)||escape>=GRAB_ESCAPE){grabbed=null;land.run();return;}
                    fly.apply(actionOrigin.add(0,Math.min(8,w.getMaxBuildHeight()-6-actionOrigin.y),0),.42);
                    Vec3 at=boss.position().add(forward.get().scale(.6)).add(0,-1.2,0);
                    Vec3 delta=at.subtract(victim.position());
                    if(delta.lengthSqr()>16||!w.noCollision(victim,victim.getBoundingBox().expandTowards(delta))||!boss.hasLineOfSight(victim)){grabbed=null;land.run();return;}
                    victim.teleportTo(at.x,at.y,at.z);victim.setDeltaMovement(Vec3.ZERO);victim.fallDistance=0;
                }else if(n>=49){grabbed=null;land.run();}else if(n>22&&grabbed==null)land.run();
    }
}
