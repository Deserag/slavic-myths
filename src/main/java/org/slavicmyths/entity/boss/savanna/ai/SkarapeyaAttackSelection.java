package org.slavicmyths.entity.boss.savanna.ai;
import java.util.function.IntSupplier;
import java.util.function.IntToLongFunction;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.slavicmyths.entity.boss.savanna.Skarapeya;
import static org.slavicmyths.savanna.SkarapeyaRules.*;
public final class SkarapeyaAttackSelection {
 private SkarapeyaAttackSelection(){}
 private static double horizontal(Vec3 a,Vec3 b){return Math.hypot(a.x-b.x,a.z-b.z);}
 public static int choose(Skarapeya owner,LivingEntity t,IntToLongFunction ready,IntSupplier sequence,Runnable advance){double d=horizontal(owner.position(),t.position());int[] options=owner.phase()==1?(d<8?new int[]{GRAB,COIL,TAIL,RING,BITE}:new int[]{CHARGE,SPIT}):owner.phase()==3?new int[]{HOROVOD,DOUBLE,PULSE,GROUND,RAIN,GAZE,BLOOD}:d<7?new int[]{SLASH,SPIN,DUAL,THROW}:new int[]{BLADE_WAVE,THROW,HOROVOD,DOUBLE,PULSE,GROUND,RAIN,GAZE,BLOOD};if(owner.phase()==3&&ready.applyAsLong(ULTIMATE)<=owner.level().getGameTime())return ULTIMATE;for(int i=0;i<options.length;i++){int a=options[Math.floorMod(sequence.getAsInt()+i,options.length)];if(ready.applyAsLong(a)<=owner.level().getGameTime()){advance.run();return a;}}return IDLE;}
}
