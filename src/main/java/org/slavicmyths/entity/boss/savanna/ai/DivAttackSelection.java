package org.slavicmyths.entity.boss.savanna.ai;
import java.util.function.IntToLongFunction;
import java.util.function.Supplier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.slavicmyths.entity.boss.savanna.Div;
import static org.slavicmyths.entity.boss.savanna.Div.*;
public final class DivAttackSelection {
 private DivAttackSelection(){}
 private static Vec3 flat(Vec3 v){return v.multiply(1,0,1).normalize();}
 public static int choose(Div owner,ServerLevel w,LivingEntity t,IntToLongFunction ready,Supplier<Vec3> front){double d=owner.distanceTo(t);int[] choices=d<=8?(owner.phase()==1?new int[]{TAIL,CLAW,DOUBLE,WING,CURSED_CLAW}:new int[]{TAIL,GRAB,CURSED_CLAW,DOUBLE,WING,CLAW}):(owner.phase()==1?new int[]{FEATHER,SCREAM,GAZE}:new int[]{DIVE,GROUND,FAN,GAZE,SCREAM,FEATHER});for(int a:choices){if(w.getGameTime()<ready.applyAsLong(a))continue;if(a==TAIL&&front.get().dot(flat(t.position().subtract(owner.position())))>-.2)continue;if(a==GRAB&&(!owner.onGround()||d>6))continue;if(a==DIVE&&(d<9||d>36))continue;if(d>44)continue;if(owner.hasLineOfSight(t))return a;}return IDLE;}
}
