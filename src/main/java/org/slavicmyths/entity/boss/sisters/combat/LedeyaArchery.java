package org.slavicmyths.entity.boss.sisters.combat;

import java.util.*;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.*;
import org.slavicmyths.entity.boss.sisters.LedeyaBoss;

/** Authored arrow construction, rain placement and transient signal-arrow ownership. */
public final class LedeyaArchery {
    private final java.util.ArrayList<Arrow> signals = new java.util.ArrayList<>(3);
    public boolean hasSignals(){return !signals.isEmpty();}
    public static Arrow arrow(LedeyaBoss boss,Vec3 origin,double damage,boolean tipped){
        ItemStack stack = new ItemStack(tipped ? Items.TIPPED_ARROW : Items.ARROW);
        if (tipped) {
            MobEffectInstance effect = switch (boss.getRandom().nextInt(4)) {
                case 0 -> new MobEffectInstance(MobEffects.POISON, 90);
                case 1 -> new MobEffectInstance(MobEffects.WITHER, 65);
                case 2 -> new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 90, 1);
                default -> new MobEffectInstance(MobEffects.DIG_SLOWDOWN, 70, 1);
            };
            stack.set(DataComponents.POTION_CONTENTS, new PotionContents(
                Optional.empty(), Optional.empty(), List.of(effect)));
        }
        Arrow arrow = new Arrow(boss.level(), boss, stack, new ItemStack(Items.BOW));
        arrow.setPos(origin.x, origin.y, origin.z);
        arrow.pickup = AbstractArrow.Pickup.DISALLOWED;
        arrow.setBaseDamage(damage);
        return arrow;
    }
    public static void fireAt(LedeyaBoss boss,LivingEntity target,boolean rapid){
        Vec3 origin = boss.position().add(0, 3.55, 0);
        Vec3 aim = target.getEyePosition().subtract(origin);
        double lift = aim.horizontalDistance() * .11;
        Arrow arrow = arrow(boss,origin, rapid ? 1.4 : 2.6, true);
        arrow.shoot(aim.x, aim.y + lift, aim.z, rapid ? 2.1F : 2.4F, rapid ? 3F : .7F);
        if (boss.level().addFreshEntity(arrow)) boss.playSound(SoundEvents.ARROW_SHOOT, 1F, rapid ? 1.22F : .9F);
    }
    public static boolean clearColumn(LedeyaBoss boss,Vec3 bottom,Vec3 top){
        return boss.level().hasChunkAt(BlockPos.containing(top))
            && boss.level().clip(new ClipContext(bottom, top, ClipContext.Block.COLLIDER,
                ClipContext.Fluid.NONE, boss)).getType() == HitResult.Type.MISS;
    }
    public static void warnRain(ServerLevel world,Vec3 rainCenter){
        for (int i = 0; i < 12; i++) {
            double angle = i * Math.PI / 6;
            world.sendParticles(ParticleTypes.SNOWFLAKE, rainCenter.x + 2.3 * Math.cos(angle),
                rainCenter.y + .1, rainCenter.z + 2.3 * Math.sin(angle), 1, 0, 0, 0, 0);
        }
    }
    public static void releaseRain(LedeyaBoss boss,ServerLevel world,Supplier<Vec3> center,Supplier<SoundSource> soundSource){
        for (int i = 0; i < 9; i++) {
            double angle = i * Math.PI / 4;
            double radius = i == 8 ? 0 : 1.75;
            Vec3 floor = center.get().add(radius * Math.cos(angle), 0, radius * Math.sin(angle));
            Vec3 origin = floor.add(0, 8, 0);
            if (!clearColumn(boss,floor, origin)) continue;
            Arrow arrow = arrow(boss,origin, 1.9, true);
            arrow.shoot(0, -1, 0, 1.25F, 0);
            world.addFreshEntity(arrow);
        }
        world.playSound(null, BlockPos.containing(center.get()), SoundEvents.ARROW_SHOOT, soundSource.get(), 1F, .78F);
    }
    public void clearSignals(){
        signals.forEach(Arrow::discard);
        signals.clear();
    }
    public void fireSignals(LedeyaBoss boss,ServerLevel world,Vec3 origin){
                    for (int i = -1; i <= 1; i++) {
                        Arrow signal = arrow(boss,origin, 0, false);
                        signal.shoot(i * .13, 1, 0, 1.15F, 0);
                        if (world.addFreshEntity(signal)) signals.add(signal);
                    }
    }
}
