package org.slavicmyths.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.FogType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import org.slavicmyths.world.biomes.OverworldBiomeCatalog;
import org.slavicmyths.world.regions.deadbog.DeadBogContent;

/** Local presentation only. Vanilla weather and status-effect fog remain authoritative. */
@EventBusSubscriber(modid = "slavicmyths", value = Dist.CLIENT)
public final class DeadBogAtmosphereClient {
    private static final float CLEAR_DAY = 40.0F, DARK_NIGHT = 27.0F, RAIN = 22.0F;
    private static float strength, previousStrength;
    private static ClientLevel lastLevel;

    @SubscribeEvent public static void tick(ClientTickEvent.Post event) {
        var mc = Minecraft.getInstance();
        var level = mc.level;
        if (level != lastLevel) {
            reset();
            lastLevel = level;
        }
        if (level == null || mc.player == null || !level.dimension().equals(Level.OVERWORLD)) {
            reset();
            return;
        }
        if (mc.isPaused()) return;
        var camera = mc.gameRenderer.getMainCamera();
        var pos = camera.getBlockPosition();
        boolean inBog = level.hasChunkAt(pos) && level.getBiome(pos).is(OverworldBiomeCatalog.DEAD_BOG);
        // Strongest near the swamp waterline, fades smoothly above the canopy.
        double y = camera.getPosition().y;
        float altitude = Mth.clamp((float)((86.0 - y) / 18.0), 0.0F, 1.0F);
        float target = inBog && y >= 48.0 ? altitude : 0.0F;
        previousStrength = strength;
        strength += Mth.clamp(target - strength, -0.05F, 0.05F);
        if (!inBog || target < 0.15F || mc.player.tickCount % 5 != 0) return;
        // At most eight particles per second, all within loaded chunks near the local player.
        for (int i = 0; i < 2; i++) {
            double x = mc.player.getX() + (level.random.nextDouble() - 0.5) * 22;
            double z = mc.player.getZ() + (level.random.nextDouble() - 0.5) * 22;
            var column = BlockPos.containing(x, mc.player.getY(), z);
            if (!level.hasChunkAt(column)) continue;
            int ground = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, column.getX(), column.getZ());
            var p = BlockPos.containing(x, ground, z);
            if (Math.abs(ground - mc.player.getY()) > 7 || !level.getBiome(p).is(OverworldBiomeCatalog.DEAD_BOG)
                    || !level.getBlockState(p).isAir()) continue;
            var particle = level.random.nextInt(4) == 0 ? ParticleTypes.MYCELIUM : ParticleTypes.ASH;
            level.addParticle(particle, x, ground + 0.2 + level.random.nextDouble() * 1.1, z, 0.0, 0.0, 0.0);
        }
    }

    @SubscribeEvent public static void fog(ViewportEvent.RenderFog event) {
        var level = Minecraft.getInstance().level;
        if (level == null || level != lastLevel || !level.dimension().equals(Level.OVERWORLD)
                || event.getMode() != FogRenderer.FogMode.FOG_TERRAIN || event.getType() != FogType.NONE
                || event.isCanceled()) return;
        if (event.getCamera().getEntity() instanceof LivingEntity living
                && (living.hasEffect(MobEffects.BLINDNESS) || living.hasEffect(MobEffects.DARKNESS))) return;
        float amount = Mth.lerp(Mth.clamp((float)event.getPartialTick(), 0.0F, 1.0F), previousStrength, strength);
        var pos = event.getCamera().getBlockPosition();
        boolean buried = level.hasChunkAt(pos) && level.getBlockState(pos).is(DeadBogContent.get("deadbog_mire"));
        if (!buried && amount <= 0.001F) return;
        float normalFar = event.getFarPlaneDistance();
        float normalNear = event.getNearPlaneDistance();
        float weatherFar = Mth.lerp(level.getRainLevel(1.0F), level.isNight() ? DARK_NIGHT : CLEAR_DAY, RAIN);
        float far = buried ? Math.min(normalFar, 3.5F) : Mth.lerp(amount, normalFar, Math.min(normalFar, weatherFar));
        if (far <= 0.0F || far >= normalFar) return;
        float nearTarget = Math.min(normalNear, far * 0.12F);
        float near = buried ? Math.min(0.0F, normalNear) : Math.min(far * 0.9F, Mth.lerp(amount, normalNear, nearTarget));
        event.setNearPlaneDistance(near);
        event.setFarPlaneDistance(far);
        event.setCanceled(true);
    }

    @SubscribeEvent public static void logout(ClientPlayerNetworkEvent.LoggingOut event) {
        reset();
        lastLevel = null;
    }

    private static void reset() { strength = previousStrength = 0.0F; }
    private DeadBogAtmosphereClient() {}
}
