package org.slavicmyths.marine.cursedship.crew;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Skeleton;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

/** Vanilla-style two-stage conversion, independent of ships and saved on the original skeleton. */
@EventBusSubscriber(modid="slavicmyths")
public final class SkeletonDrowning {
    private static final String WATER="SlavicSkeletonWaterTicks", CONVERT="SlavicSkeletonConvertTicks";
    @SubscribeEvent public static void tick(EntityTickEvent.Post event){
        if(!(event.getEntity() instanceof Skeleton skeleton)||skeleton.getType()!=EntityType.SKELETON
                ||!(skeleton.level() instanceof ServerLevel world)||!skeleton.isAlive()||skeleton.isNoAi())return;
        var data=skeleton.getPersistentData();
        if(data.contains(CONVERT)){
            int left=data.getInt(CONVERT)-1;
            if(left>0){data.putInt(CONVERT,left);if(left%20==0)world.sendParticles(ParticleTypes.BUBBLE,skeleton.getX(),skeleton.getY(0.7),skeleton.getZ(),3,.2,.3,.2,.01);return;}
            float health=skeleton.getHealth();
            var drowned=skeleton.convertTo(CursedCrewContent.SKELETON.get(),true);
            if(drowned!=null){drowned.setHealth(Math.min(health,drowned.getMaxHealth()));drowned.playSound(SoundEvents.ZOMBIE_CONVERTED_TO_DROWNED,1F,1F);}
            else data.remove(CONVERT);
            return;
        }
        if(!skeleton.isEyeInFluid(FluidTags.WATER)){if(data.contains(WATER))data.remove(WATER);return;}
        int wet=data.getInt(WATER)+1;
        if(wet>=600){data.remove(WATER);data.putInt(CONVERT,300);}
        else data.putInt(WATER,wet);
    }
    private SkeletonDrowning(){}
}
