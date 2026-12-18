package org.slavicmyths.client.screens.storage;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.neoforged.neoforge.client.event.ModelEvent;
import org.slavicmyths.systems.storage.ImprovedStorageTile;
import org.slavicmyths.systems.storage.StorageTier;

public final class ImprovedStorageRenderer implements BlockEntityRenderer<ImprovedStorageTile> {
    public ImprovedStorageRenderer(BlockEntityRendererProvider.Context context) {}
    private static ModelResourceLocation model(StorageTier tier, String part) {
        return ModelResourceLocation.standalone(ResourceLocation.fromNamespaceAndPath("slavicmyths", "block/" + tier.id + part));
    }
    public static void registerModels(ModelEvent.RegisterAdditional event) {
        for (StorageTier tier : StorageTier.values()) {
            event.register(model(tier, "_body"));
            event.register(model(tier, "_lid"));
        }
    }
    @Override public void render(ImprovedStorageTile tile, float partial, PoseStack pose,
                                 MultiBufferSource buffers, int light, int overlay) {
        Direction facing = tile.getBlockState().getValue(HorizontalDirectionalBlock.FACING);
        pose.pushPose();
        pose.translate(0.5, 0, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(facing == Direction.NORTH ? 0 : facing == Direction.EAST ? -90
                : facing == Direction.SOUTH ? 180 : 90));
        pose.translate(-0.5, 0, -0.5);
        // One atlas buffer and one light sample for the entire animation.
        VertexConsumer vertices = buffers.getBuffer(Sheets.cutoutBlockSheet());
        part(tile, "_body", pose, vertices, light, overlay);
        // The hinge is at the outer rear metal edge, not inside the lid.
        pose.translate(0.5, 11.0 / 16, 15.5 / 16);
        float progress = 1 - (float) Math.pow(1 - tile.lid(partial), 3);
        pose.mulPose(Axis.XP.rotationDegrees(progress * 90));
        pose.translate(-0.5, -11.0 / 16, -15.5 / 16);
        part(tile, "_lid", pose, vertices, light, overlay);
        pose.popPose();
    }
    private static void part(ImprovedStorageTile tile, String part, PoseStack pose,
                             VertexConsumer vertices, int light, int overlay) {
        Minecraft client = Minecraft.getInstance();
        client.getBlockRenderer().getModelRenderer().renderModel(pose.last(), vertices,
                tile.getBlockState(), client.getModelManager().getModel(model(tile.tier, part)), 1, 1, 1, light, overlay);
    }
}
