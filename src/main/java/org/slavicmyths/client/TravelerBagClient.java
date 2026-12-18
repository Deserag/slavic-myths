package org.slavicmyths.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.model.*;
import net.minecraft.client.model.geom.*;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.*;
import net.neoforged.neoforge.network.PacketDistributor;
import org.slavicmyths.systems.storage.traveler.*;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.client.*;

@EventBusSubscriber(modid="slavicmyths", value=Dist.CLIENT)
public final class TravelerBagClient {
    private static final KeyMapping OPEN = new KeyMapping("key.slavicmyths.traveler_bag", 66, "key.categories.slavicmyths");
    public static void keys(RegisterKeyMappingsEvent event) { event.register(OPEN); }
    public static void screens(RegisterMenuScreensEvent event) { event.register(TravelerBagMenu.TYPE.get(), BagScreen::new); }
    public static void colors(RegisterColorHandlersEvent.Item event) {
        event.register((stack, index) -> index == 0 ? TravelerBag.color(stack) : -1, TravelerBag.ITEM.get());
    }
    public static void setup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> CuriosRendererRegistry.register(TravelerBag.ITEM.get(), BagRenderer::new));
    }
    @SubscribeEvent public static void tick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        while (OPEN.consumeClick()) if (mc.player != null && mc.screen == null && mc.player.getVehicle() == null)
            PacketDistributor.sendToServer(new TravelerBagNetwork());
    }

    public static final class BagScreen extends AbstractContainerScreen<TravelerBagMenu> {
        private static final ResourceLocation CHEST = ResourceLocation.withDefaultNamespace("textures/gui/container/generic_54.png");
        public BagScreen(TravelerBagMenu menu, Inventory inv, Component title) {
            super(menu, inv, title);
            imageHeight = 166; inventoryLabelY = 72;
        }
        @Override protected void renderBg(GuiGraphics graphics, float partial, int x, int y) {
            graphics.blit(CHEST, leftPos, topPos, 0, 0, imageWidth, 71);
            graphics.blit(CHEST, leftPos, topPos + 71, 0, 125, imageWidth, 95);
        }
        @Override public void render(GuiGraphics graphics, int x, int y, float partial) {
            super.render(graphics, x, y, partial);
            renderTooltip(graphics, x, y);
        }
    }

    public static final class BagRenderer implements ICurioRenderer {
        private static final ResourceLocation TEX = ResourceLocation.fromNamespaceAndPath("slavicmyths", "textures/models/traveler_bag.png");
        private final HumanoidModel<LivingEntity> model = create();
        private static void piece(PartDefinition body, String name, int u, int v, float x, float y, float z, float w, float h, float depth) {
            body.addOrReplaceChild(name, CubeListBuilder.create().texOffs(u, v).addBox(x,y,z,w,h,depth), PartPose.ZERO);
        }
        private static HumanoidModel<LivingEntity> create() {
            var mesh = HumanoidModel.createMesh(CubeDeformation.NONE, 0);
            var body = mesh.getRoot().addOrReplaceChild("body", CubeListBuilder.create(), PartPose.ZERO);
            piece(body,"cloth",0,0,-4,2,3.4F,8,9,5);
            piece(body,"gathered",0,16,-3,0.5F,4.2F,6,2,3);
            piece(body,"mouth",0,24,-2.5F,-.6F,4.7F,5,1.3F,2);
            piece(body,"cord",32,0,-3,.9F,4,6,.7F,3.4F);
            piece(body,"knot",32,12,-.6F,1.3F,7.5F,1.2F,1.5F,.7F);
            piece(body,"seam",32,20,-3.6F,9.5F,8.35F,7.2F,.5F,.25F);
            for (int side : new int[]{-1,1}) {
                float x = side < 0 ? -3.2F : 2.0F;
                piece(body,"shoulder"+side,32,28,x,-.45F,-3.2F,1.2F,1,7.1F);
                piece(body,"strap"+side,32,38,x,.3F,-3.5F,1.2F,9,.7F);
                piece(body,"backstrap"+side,32,50,x,2,3.2F,1.2F,8,.6F);
            }
            return new HumanoidModel<>(LayerDefinition.create(mesh,64,64).bakeRoot());
        }
        @Override public <T extends LivingEntity,M extends EntityModel<T>> void render(ItemStack stack, SlotContext context, PoseStack pose,
                RenderLayerParent<T,M> parent, MultiBufferSource buffer, int light, float walk, float amount, float partial, float age, float yaw, float pitch) {
            if (context.entity().isInvisible()) return;
            ICurioRenderer.followBodyRotations(context.entity(), model);
            pose.pushPose();
            model.body.translateAndRotate(pose);
            var consumer = buffer.getBuffer(RenderType.entityCutoutNoCull(TEX));
            for (String part : new String[]{"cloth","gathered","mouth"})
                model.body.getChild(part).render(pose, consumer, light, OverlayTexture.NO_OVERLAY, TravelerBag.color(stack));
            for (String part : new String[]{"cord","knot","seam","shoulder-1","shoulder1","strap-1","strap1","backstrap-1","backstrap1"})
                model.body.getChild(part).render(pose, consumer, light, OverlayTexture.NO_OVERLAY);
            pose.popPose();
        }
    }
    private TravelerBagClient() {}
}
