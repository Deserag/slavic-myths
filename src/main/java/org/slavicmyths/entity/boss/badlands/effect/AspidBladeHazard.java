package org.slavicmyths.entity.boss.badlands.effect;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import static org.slavicmyths.entity.boss.badlands.rules.AspidRules.Attack.BLADE_RAIN;

/** Runtime blade trajectory and collision ownership. Damage caps remain in Aspid's hit ledger. */
public final class AspidBladeHazard {
    private record Blade(Vec3 position,Vec3 velocity,int life){}
    private final List<Blade> blades=new ArrayList<>();
    @FunctionalInterface public interface Sparks {void apply(ServerLevel w,Vec3 position,int count);}
    @FunctionalInterface public interface Loaded {boolean test(ServerLevel w,AABB box);}
    @FunctionalInterface public interface SegmentSight {boolean test(ServerLevel w,Vec3 from,Vec3 to);}
    @FunctionalInterface public interface PlayerSight {boolean test(ServerLevel w,Vec3 from,ServerPlayer target);}
    @FunctionalInterface public interface Hit {void apply(ServerPlayer p,Vec3 from,float damage,float cap,double knockback);}
    public void clear(){blades.clear();}
    public void spawn(ServerLevel w,Vec3 from,Vec3 to,Sparks sparks){
        Vec3 direction=to.subtract(from);if(direction.lengthSqr()<.01||blades.size()>=24)return;
        blades.add(new Blade(from,direction.normalize().scale(1.5),24));sparks.apply(w,from,8);
    }
    public void tick(ServerLevel w,Loaded loaded,SegmentSight los,PlayerSight line,Function<ServerLevel,List<ServerPlayer>> players,Sparks sparks,Hit hit){
        for(int i=blades.size()-1;i>=0;i--){
            Blade b=blades.get(i);Vec3 end=b.position().add(b.velocity());
            if(!loaded.test(w,new AABB(b.position(),end).inflate(.3))||!los.test(w,b.position(),end)){blades.remove(i);continue;}
            sparks.apply(w,end,3);ServerPlayer nearest=null;double best=Double.POSITIVE_INFINITY;
            for(var p:players.apply(w)){
                var intercept=p.getBoundingBox().inflate(.25).clip(b.position(),end);
                if(intercept.isPresent()&&line.test(w,b.position(),p)){double d=intercept.get().distanceToSqr(b.position());if(d<best){best=d;nearest=p;}}
            }
            if(nearest!=null){hit.apply(nearest,b.position(),BLADE_RAIN.damage,BLADE_RAIN.cap,.25);blades.remove(i);}
            else if(b.life()<=1)blades.remove(i);else blades.set(i,new Blade(end,b.velocity(),b.life()-1));
        }
    }
}
