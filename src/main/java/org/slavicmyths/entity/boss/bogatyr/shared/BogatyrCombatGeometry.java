package org.slavicmyths.entity.boss.bogatyr.shared;

import java.util.function.Supplier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/** Shared primitive geometry. Native family facades retain Poloz-specific aim and clamping. */
public final class BogatyrCombatGeometry {
    private BogatyrCombatGeometry(){}
    public static Vec3 heading(float yaw){double a=Math.toRadians(yaw);return new Vec3(-Math.sin(a),0,Math.cos(a));}
    public static double edge(LivingEntity owner,LivingEntity target){return Math.sqrt(target.getBoundingBox().distanceToSqr(owner.position()))-owner.getBbWidth()/2;}
    public static boolean cone(Vec3 d,double edge,double reach,double degrees,double tolerance,Supplier<Vec3> heading){
        return edge<=reach&&(d.lengthSqr()<tolerance||d.normalize().dot(heading.get())>=Math.cos(Math.toRadians(degrees/2)));
    }
}
