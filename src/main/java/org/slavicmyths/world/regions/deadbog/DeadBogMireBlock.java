package org.slavicmyths.world.regions.deadbog;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

/** Local contact physics; no persistent entity state, no global tick scans. */
public final class DeadBogMireBlock extends Block {
    static final double WALK_DRAG = 0.48, SPRINT_DRAG = 0.26, ESCAPE_DRAG = 0.68;
    static final double ESCAPE_LIFT = 0.20, WALK_SINK = -0.035, SPRINT_SINK = -0.075;

    public DeadBogMireBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (!(entity instanceof LivingEntity living) || !living.isAlive()) return;
        if (living instanceof Player player && (player.isCreative() || player.isSpectator() || player.getAbilities().flying)) return;
        if (living.isPassenger()) return;
        // Only the feet column applies motion; overlapping blocks cannot multiply the drag.
        if (!pos.equals(BlockPos.containing(living.getX(), living.getY() + 0.01, living.getZ()))) return;

        boolean escape = living.isShiftKeyDown();
        boolean sprint = !escape && living.isSprinting();
        double drag = escape ? ESCAPE_DRAG : sprint ? SPRINT_DRAG : WALK_DRAG;
        var motion = living.getDeltaMovement();
        double vertical = escape ? Math.max(motion.y, ESCAPE_LIFT)
            : Math.max(-0.15, Math.min(motion.y, sprint ? SPRINT_SINK : WALK_SINK));
        living.setDeltaMovement(motion.x * drag, vertical, motion.z * drag);
        living.fallDistance = 0.0F;

        if (level instanceof ServerLevel server) {
            BlockPos eyes = BlockPos.containing(living.getX(), living.getEyeY(), living.getZ());
            if (living.tickCount % 40 == 0 && level.getBlockState(eyes).is(this)) {
                living.hurt(level.damageSources().inWall(), 1.0F);
            }
            if (living.tickCount % 10 == 0 && (escape || motion.horizontalDistanceSqr() > 0.0025)) {
                server.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, state),
                    living.getX(), Math.min(pos.getY() + 0.92, living.getY() + 0.3), living.getZ(),
                    3, 0.24, 0.12, 0.24, 0.025);
            }
        }
    }
}
