package org.slavicmyths.entity.boss.nether.navya;

import net.minecraft.core.BlockPos;
import org.slavicmyths.entity.boss.nether.navya.NavyaMob.Action;

/** Native idle flight admission; retains existing loaded air check and RNG order. */
final class NavyaMovement {
    private NavyaMovement(){}
    static void idleFlight(NavyaMob owner){
        if(owner.flying()) { owner.setNoGravity(true);if(owner.action()==Action.IDLE && owner.getTarget()==null && owner.tickCount%60==0) {
            var pos=owner.position().add(owner.getRandom().nextDouble()*8-4,owner.getRandom().nextDouble()*4-2,owner.getRandom().nextDouble()*8-4);
            if(owner.level().hasChunkAt(BlockPos.containing(pos)) && owner.level().getBlockState(BlockPos.containing(pos)).isAir())owner.getMoveControl().setWantedPosition(pos.x,pos.y,pos.z,.55);
        }}
    }
}
