package org.slavicmyths.entity.boss.bogatyr.kalin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/** Transient native lance path and collision; preserves closest-hit and block clipping order. */
final class KalinLanceExecution {
    private final KalinEntity boss;
    private Vec3 lancePos,lanceDir;
    private int lanceLife;
    KalinLanceExecution(KalinEntity boss){this.boss=boss;}
    void clear(){lanceLife=0;}
 void launch(ServerLevel w,LivingEntity committed){if(!boss.enemy(committed)||!boss.hasLineOfSight(committed))return;lancePos=boss.getEyePosition().add(boss.heading().scale(.8));lanceDir=committed.getBoundingBox().getCenter().subtract(lancePos).normalize();lanceLife=24;boss.sound("kalin_sabre_light");}
 void tick(ServerLevel w){if(lanceLife<=0||lancePos==null)return;Vec3 a=lancePos,b=a.add(lanceDir.scale(1.6));if(!w.hasChunkAt(net.minecraft.core.BlockPos.containing(b))||w.clip(new net.minecraft.world.level.ClipContext(a,b,net.minecraft.world.level.ClipContext.Block.COLLIDER,net.minecraft.world.level.ClipContext.Fluid.NONE,boss)).getType()!=net.minecraft.world.phys.HitResult.Type.MISS){lanceLife=0;return;}
 LivingEntity hit=null;double nearest=Double.MAX_VALUE;for(var e:boss.targets()){var box=e.getBoundingBox().inflate(.25);var point=box.clip(a,b);if(box.contains(a)||point.isPresent()){double d=box.contains(a)?0:point.get().distanceToSqr(a);if(d<nearest){nearest=d;hit=e;}}}
 for(int i=0;i<6;i++){Vec3 q=a.lerp(b,i/5.0);w.sendParticles(net.minecraft.core.particles.ParticleTypes.CRIT,q.x,q.y,q.z,1,0,0,0,0);}
 if(hit!=null){hit.hurt(boss.source("charge"),KalinEntity.diamondRaw(14));lanceLife=0;return;}lancePos=b;lanceLife--;}
}
