package org.slavicmyths.entity.boss.nether.navya;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.Vec3;
import org.slavicmyths.navya.NavyaContent;
import org.slavicmyths.navya.NavyaContent.Kind;
import org.slavicmyths.navya.NavyaSounds;
import org.slavicmyths.entity.boss.nether.navya.NavyaMob.Action;

/** Authoritative transient cast clock, aim and native impact dispatch. */
final class NavyaAttackExecution {
    private final NavyaMob owner;
    private int actionAge;
    private Vec3 aim=Vec3.ZERO;
    NavyaAttackExecution(NavyaMob owner){this.owner=owner;}
    void begin(Action action){
        actionAge=0;
        if(owner.getTarget()!=null)aim=action==Action.THROW?owner.getTarget().getEyePosition():owner.getTarget().position();
    }
    void tick(){
        Action action=owner.action();actionAge++;
        if(actionAge==owner.windup(action))impact(action);
        if(actionAge>=owner.duration(action))owner.completeAttack();
    }
    private void impact(Action action) {
        if(!(owner.level() instanceof ServerLevel server) || !owner.isAlive())return;
        switch(action) {
            case MELEE -> {
                double range=owner.kind==Kind.GUARDIAN?6:owner.kind==Kind.CRAWLER?3.2:2.8;
                for(LivingEntity target:server.getEntitiesOfClass(LivingEntity.class,owner.getBoundingBox().inflate(range,1,range),e->owner.canAttack(e) && !owner.isAlliedTo(e))) {
                    Vec3 delta=target.position().subtract(owner.position());
                    if(owner.distanceTo(target)>range || !owner.hasLineOfSight(target) || delta.horizontalDistanceSqr()>0 && owner.getLookAngle().multiply(1,0,1).normalize().dot(delta.multiply(1,0,1).normalize())<.25)continue;
                    if(target.hurt(owner.damageSources().mobAttack(owner),(float)owner.getAttributeValue(Attributes.ATTACK_DAMAGE)))target.knockback(owner.kind==Kind.GUARDIAN?1:.3,-delta.x,-delta.z);
                }
                owner.playSound(NavyaSounds.get(NavyaContent.NAMES.get(owner.kind)+".strike"),.7F,1);
            }
            case SHOT,THROW -> {
                if(owner.getTarget()!=null && owner.getTarget().isAlive() && owner.hasLineOfSight(owner.getTarget())) {
                    var shot=new NavyaShot(NavyaContent.SHOT.get(),server);shot.setOwner(owner);
                    shot.mode(action==Action.THROW?2:owner.kind==Kind.NAVKA?0:1);
                    shot.setPos(owner.getX(),owner.getY()+(action==Action.THROW?3:owner.getEyeHeight()*.8),owner.getZ());
                    Vec3 direction=(action==Action.THROW?aim:owner.getTarget().getEyePosition()).subtract(shot.position());
                    shot.shoot(direction.x,direction.y,direction.z,action==Action.THROW?.8F:1.1F,1F);
                    server.addFreshEntity(shot);owner.playSound(NavyaSounds.get(action==Action.THROW?"trunk_throw":NavyaContent.NAMES.get(owner.kind)+".strike"),.7F,1);
                }
            }
            case ROOTS -> {
                int count=owner.kind==Kind.GUARDIAN?3:1;
                for(int i=0;i<count;i++) {
                    var p=BlockPos.containing(aim).offset(count==1?0:(i-1)*2,0,0);
                    for(int y=0;y<8;y++) {
                        var q=p.below(y);
                        if(!server.hasChunkAt(q))break;
                        if(server.getBlockState(q.below()).isFaceSturdy(server,q.below(),Direction.UP) && server.isEmptyBlock(q) && server.isEmptyBlock(q.above())) {
                            var roots=new NavyaRoots(NavyaContent.ROOTS.get(),server);roots.setPos(q.getX()+.5,q.getY(),q.getZ()+.5);roots.owner(owner.getUUID());server.addFreshEntity(roots);break;
                        }
                    }
                }
            }
            case DASH -> {
                Vec3 delta=aim.subtract(owner.position()).multiply(1,0,1).normalize().scale(.9);
                owner.setDeltaMovement(delta.x,.15,delta.z);owner.hurtMarked=true;
            }
            case SUMMON -> owner.summon(server);
            default -> { }
        }
    }
}
