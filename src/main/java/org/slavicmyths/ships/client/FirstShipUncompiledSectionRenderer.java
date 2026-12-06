package org.slavicmyths.ships.client;

import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.slavicmyths.ships.FirstShipEntity;

/** A tall moving hull can be visible while its origin section is outside the view. */
@EventBusSubscriber(modid = "slavicmyths", value = Dist.CLIENT)
public final class FirstShipUncompiledSectionRenderer {
    @SubscribeEvent
    public static void render(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES) return;
        var mc = Minecraft.getInstance();
        if (mc.level == null) return;
        var camera = event.getCamera().getPosition();
        var dispatcher = mc.getEntityRenderDispatcher();
        var buffers = mc.renderBuffers().bufferSource();
        float partial = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        boolean rendered = false;
        for (var entity : mc.level.entitiesForRendering()) {
            if (!(entity instanceof FirstShipEntity ship) || ship.isRemoved()
                    || !ship.isNativeHull() || !ship.isMoving()
                    || entity == event.getCamera().getEntity()
                    || mc.level.isOutsideBuildHeight(ship.blockPosition())
                    || event.getLevelRenderer().isSectionCompiled(ship.blockPosition())
                    || !dispatcher.shouldRender(ship, event.getFrustum(), camera.x, camera.y, camera.z)) continue;
            // LevelRenderer skips exactly this case before invoking the entity renderer.
            // Reuse its interpolation, lighting and renderer; compiled sections keep
            // the normal path and are never drawn twice.
            dispatcher.render(ship,
                    Mth.lerp(partial, ship.xOld, ship.getX()) - camera.x,
                    Mth.lerp(partial, ship.yOld, ship.getY()) - camera.y,
                    Mth.lerp(partial, ship.zOld, ship.getZ()) - camera.z,
                    Mth.lerp(partial, ship.yRotO, ship.getYRot()), partial,
                    event.getPoseStack(), buffers, dispatcher.getPackedLightCoords(ship, partial));
            rendered = true;
        }
        if (rendered) buffers.endBatch();
    }
}
