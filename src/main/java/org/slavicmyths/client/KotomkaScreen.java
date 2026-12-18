package org.slavicmyths.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import org.slavicmyths.registry.ModItems;
import org.slavicmyths.travel.KotomkaItem;
import org.slavicmyths.travel.KotomkaMenu;

public final class KotomkaScreen extends AbstractContainerScreen<KotomkaMenu> {
    private static final ResourceLocation CHEST =
            ResourceLocation.withDefaultNamespace("textures/gui/container/generic_54.png");

    public KotomkaScreen(KotomkaMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 176;
        imageHeight = 166;
        inventoryLabelY = 72;
    }

    public static void colors(RegisterColorHandlersEvent.Item event) {
        event.register((stack, index) -> index == 0 ? 0xFF000000 | KotomkaItem.color(stack) : -1,
                ModItems.KOTOMKA.get());
    }

    @Override protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.blit(CHEST, leftPos, topPos, 0, 0, imageWidth, 71);
        graphics.blit(CHEST, leftPos, topPos + 71, 0, 126, imageWidth, 96);
    }

    @Override public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
    }
}
