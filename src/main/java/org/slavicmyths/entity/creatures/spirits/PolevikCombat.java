package org.slavicmyths.entity.creatures.spirits;

import org.slavicmyths.entity.ai.AttackTimeline;
import net.minecraft.world.entity.ai.attributes.Attribute;
import java.util.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.nbt.*;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.effect.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.Level;
import org.slavicmyths.registry.ModItems;
import org.slavicmyths.entity.creatures.spirits.PolevikEntity.Behavior;

/** Native Polevik ability timeline and transient execution state. */
final class PolevikCombat {
    private final PolevikEntity spirit;
    private final AttackTimeline attack=new AttackTimeline();
    private boolean snare,hit;private net.minecraft.world.phys.Vec3 direction=net.minecraft.world.phys.Vec3.ZERO;
    PolevikCombat(PolevikEntity spirit){this.spirit=spirit;}
    AttackTimeline timeline(){return attack;}
    void tick(){
        if(spirit.getTarget()==null){attack.cancel();return;}
        if(Math.abs(spirit.getTarget().getY()-spirit.getY())>3){spirit.chase(.8);return;}
        if(attack.ready()){
            if(spirit.level().getGameTime()>=spirit.nextPower&&spirit.attackable(spirit.getTarget(),7)){snare=true;attack.start(16,1,20,30);spirit.nextPower=spirit.level().getGameTime()+240;spirit.setBehavior(Behavior.GRASS_SNARE);spirit.voice("power",.5F);}
            else if(spirit.attackable(spirit.getTarget(),8)){snare=false;attack.start(12,10,20,35);spirit.setBehavior(Behavior.DUST_DASH);spirit.voice("angry",.5F);hit=false;}
            else{spirit.chase(1);return;}
        }
        if(attack.phase()==AttackTimeline.Phase.TELEGRAPH){spirit.faceTarget();spirit.getNavigation().stop();spirit.particles(ParticleTypes.HAPPY_VILLAGER,2);}
        boolean opened=attack.tick();
        if(opened){direction=spirit.getTarget().position().subtract(spirit.position()).multiply(1,0,1).normalize();if(snare&&spirit.attackable(spirit.getTarget(),7)){spirit.getTarget().addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,40));spirit.particles(ParticleTypes.HAPPY_VILLAGER,12);}}
        if(attack.phase()==AttackTimeline.Phase.ACTIVE&&!snare){if(!spirit.horizontalCollision)spirit.setDeltaMovement(direction.scale(.6).add(0,spirit.getDeltaMovement().y,0));if(!hit&&spirit.strikeTarget(6,2.3,.5F))hit=true;}
        if(attack.phase()==AttackTimeline.Phase.RECOVERY){spirit.setBehavior(Behavior.RECOVERY);spirit.getNavigation().stop();spirit.setDeltaMovement(spirit.getDeltaMovement().multiply(.4,1,.4));}
    }
}
