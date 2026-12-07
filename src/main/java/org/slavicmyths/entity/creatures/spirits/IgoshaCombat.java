package org.slavicmyths.entity.creatures.spirits;

import org.slavicmyths.entity.ai.AttackTimeline;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.effect.*;
import net.minecraft.world.*;
import net.minecraft.sounds.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.Direction;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.*;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.Level;
import org.slavicmyths.registry.ModItems;
import org.slavicmyths.entity.creatures.spirits.IgoshaEntity.Behavior;

/** Native Igosha ability timeline and transient execution state. */
final class IgoshaCombat {
    private final IgoshaEntity spirit;
    private final AttackTimeline attack=new AttackTimeline();
    private int vanished;
    IgoshaCombat(IgoshaEntity spirit){this.spirit=spirit;}
    AttackTimeline timeline(){return attack;}
    void resetAfterLoad(){attack.cancel();vanished=0;spirit.setInvisible(false);}
    void tick(){
        if(vanished>0){if(--vanished==0)spirit.setInvisible(false);return;}
        if(spirit.getTarget()==null||spirit.departing()){attack.cancel();return;}
        if(attack.ready()){
            if(spirit.attackable(spirit.getTarget(),2.2)){attack.start(12,1,24,40);spirit.setBehavior(Behavior.NUISANCE_HIT);spirit.voice("power",.35F);}
            else{spirit.setBehavior(Behavior.FEINT_APPROACH);spirit.chase(1.3);return;}
        }
        if(attack.phase()==AttackTimeline.Phase.TELEGRAPH){spirit.faceTarget();spirit.getNavigation().stop();}
        if(attack.tick()){spirit.strikeTarget(4,2.2,0);spirit.particles(ParticleTypes.POOF,8);spirit.setInvisible(true);vanished=12;spirit.setBehavior(Behavior.VANISH);
            var away=spirit.position().subtract(spirit.getTarget().position()).multiply(1,0,1).normalize();
            for(int i=0;i<6;i++){var p=spirit.blockPosition().offset((int)(away.x*(4+i)),0,(int)(away.z*(4+i)));if(spirit.level().hasChunkAt(p)&&spirit.level().getFluidState(p).isEmpty()&&spirit.level().getBlockState(p.below()).isSolid()&&spirit.randomTeleport(p.getX()+.5,p.getY(),p.getZ()+.5,true))break;}
        }
        if(attack.phase()==AttackTimeline.Phase.RECOVERY){spirit.setBehavior(Behavior.FLEE);var away=spirit.position().subtract(spirit.getTarget().position()).multiply(1,0,1).normalize();if(spirit.tickCount%8==0)spirit.getNavigation().moveTo(spirit.getX()+away.x*6,spirit.getY(),spirit.getZ()+away.z*6,1.3);}
        if(attack.phase()==AttackTimeline.Phase.COOLDOWN)spirit.setBehavior(Behavior.COOLDOWN);
    }
}
