package org.slavicmyths.world.dimensions.end.mixin;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.slavicmyths.entity.boss.end.whale.WhaleCollision;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public abstract class WhaleCollisionMixin {
    @Inject(method="collectColliders",at=@At("RETURN"),cancellable=true)
    private static void slavicmyths$whaleSurface(Entity entity,Level level,List<VoxelShape> collisions,AABB query,CallbackInfoReturnable<List<VoxelShape>> ci){
        if(!(entity instanceof net.minecraft.world.entity.player.Player))return;
        List<VoxelShape> extra=new ArrayList<>();
        WhaleCollision.collect(entity,level,query,extra);
        if(!extra.isEmpty()){
            List<VoxelShape> combined=new ArrayList<>(ci.getReturnValue());
            combined.addAll(extra);ci.setReturnValue(combined);
        }
    }
}
