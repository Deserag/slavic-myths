package org.slavicmyths.entity.boss.marine.encounter;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.IntConsumer;
import java.util.function.Predicate;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.slavicmyths.entity.boss.marine.rules.PharaohkaRules;

/** Native summon search/spawn and current pulse; entity owns cooldown, owner and life state. */
public final class PharaohkaEncounter {
    private PharaohkaEncounter() {}

    public static <T extends Monster> void summon(Monster owner,RandomSource random,Class<T> type,
            Predicate<T> ally,IntConsumer cooldown,IntConsumer animate,
            Function<ServerLevel,T> create,Consumer<T> initialize) {
        if (!(owner.level() instanceof ServerLevel world)) return;
        List<T> allies=world.getEntitiesOfClass(type,
            owner.getBoundingBox().inflate(36), ally);
        cooldown.accept(150+random.nextInt(30));
        if (allies.size()>=4) return;
        animate.accept(PharaohkaRules.SUMMON);
        owner.playSound(SoundEvents.CONDUIT_ACTIVATE,.95F,.8F);
        world.sendParticles(ParticleTypes.BUBBLE,owner.getX(),owner.getY()+1.2,owner.getZ(),20,1.4,1.4,1.4,.04);
        int count=Math.min(2,4-allies.size());
        for (int i=0;i<count;i++) {
            T minion=create.apply(world);
            if (minion==null) continue;
            for (int attempt=0;attempt<12;attempt++) {
                double ox=(random.nextDouble()-.5)*9, oz=(random.nextDouble()-.5)*9;
                double oy=(random.nextDouble()-.5)*3;
                minion.setPos(owner.getX()+ox,owner.getY()+oy,owner.getZ()+oz);
                if (!world.hasChunkAt(minion.blockPosition()) ||
                    !world.getFluidState(minion.blockPosition()).is(FluidTags.WATER) ||
                    !world.noCollision(minion)) continue;
                initialize.accept(minion);
                if (world.addFreshEntity(minion)) {
                    minion.setTarget(owner.getTarget());
                    minion.setPersistenceRequired();
                    break;
                }
            }
        }
    }

    public static void currentPulse(Monster owner,Predicate<LivingEntity> inWater) {
        if (owner.tickCount%8==0 && owner.level() instanceof ServerLevel server)
            server.sendParticles(ParticleTypes.BUBBLE,owner.getX(),owner.getY()+1,owner.getZ(),12,1.6,1.3,1.6,.045);
        for (Player player:owner.level().getEntitiesOfClass(Player.class, owner.getBoundingBox().inflate(9),
                p->!p.isCreative()&&!p.isSpectator()&&inWater.test(p)&&owner.hasLineOfSight(p))) {
            Vec3 delta=owner.position().subtract(player.position());
            if (delta.lengthSqr()>.3) {
                player.setDeltaMovement(player.getDeltaMovement().add(delta.normalize().scale(.24)));
                player.hurtMarked=true;
            }
        }
    }
}
