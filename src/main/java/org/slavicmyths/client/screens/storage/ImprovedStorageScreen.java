package org.slavicmyths.client.screens.storage;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.neoforge.network.PacketDistributor;
import org.slavicmyths.systems.storage.StorageMenu;
import org.slavicmyths.systems.storage.StorageNetwork;

public final class ImprovedStorageScreen extends AbstractContainerScreen<StorageMenu> {
    private EditBox search;
    private Button filterButton;
    private Button blacklistButton;

    public ImprovedStorageScreen(StorageMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 232;
        imageHeight = 226;
        inventoryLabelY = 134;
    }
    @Override protected void init() {
        super.init();
        String old = search == null ? "" : search.getValue();
        search = new EditBox(font, leftPos + 8, topPos + 22, 160, 16, Component.translatable("storage.slavicmyths.search"));
        search.setMaxLength(96);
        search.setValue(old);
        search.setHint(Component.translatable("storage.slavicmyths.search"));
        search.setResponder(value -> {
            menu.search(value);
            PacketDistributor.sendToServer(new StorageNetwork.Search(menu.containerId, value));
        });
        addRenderableWidget(search);
        button("previous", 0, 7);
        button("next", 1, 29);
        button("sort", 2, 51);
        button("sort_mode", 3, 73);
        button("deposit", 5, 95);
        button("matching", 6, 117);
        button("refill", 7, 139);
        button("hotbar", 4, 161);
        button("automatic", 8, 183);
        filterButton = addRenderableWidget(Button.builder(Component.literal("F"), button -> action(9))
                .bounds(leftPos + 176, topPos + 205, 24, 16)
                .tooltip(Tooltip.create(Component.translatable("storage.slavicmyths.filter.tip"))).build());
        blacklistButton = addRenderableWidget(Button.builder(Component.literal("!"), button -> action(10))
                .bounds(leftPos + 201, topPos + 205, 24, 16)
                .tooltip(Tooltip.create(Component.translatable("storage.slavicmyths.blacklist.tip"))).build());
    }
    @Override protected void containerTick() {
        super.containerTick();
        filterButton.setMessage(Component.literal("F" + menu.filterCount));
        blacklistButton.setMessage(Component.literal(menu.blacklist ? "−" : "+"));
    }
    private void action(int id) {
        if (minecraft != null && minecraft.gameMode != null)
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, id);
    }
    private void button(String label, int action, int y) {
        Component text = Component.translatable("storage.slavicmyths." + label);
        addRenderableWidget(Button.builder(text, button -> {
            if (minecraft != null && minecraft.gameMode != null)
                minecraft.gameMode.handleInventoryButtonClick(menu.containerId, action);
        }).bounds(leftPos + 176, topPos + y, 49, 20).tooltip(Tooltip.create(
                Component.translatable("storage.slavicmyths." + label + ".tip"))).build());
    }
    @Override protected void renderBg(GuiGraphics graphics, float partial, int mouseX, int mouseY) {
        graphics.fill(leftPos, topPos, leftPos + imageWidth, topPos + imageHeight, 0xff493d30);
        graphics.fill(leftPos + 3, topPos + 3, leftPos + imageWidth - 3, topPos + imageHeight - 3, 0xffc6b995);
        for (var slot : menu.slots) {
            if (!slot.isActive()) continue;
            int x = leftPos + slot.x, y = topPos + slot.y;
            graphics.fill(x - 1, y - 1, x + 17, y + 17, 0xff5d503e);
            graphics.fill(x, y, x + 16, y + 16, 0xff94856b);
            if (slot.index < menu.tier.slots && menu.isPinned(slot.index))
                graphics.fill(x, y, x + 16, y + 2, 0xffffce58);
        }
    }
    @Override protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, font.plainSubstrByWidth(title.getString(), 162), 8, 7, 0xff33291f, false);
        graphics.drawString(font, (menu.page + 1) + "/" + menu.tier.pages() + "   "
                + menu.occupied() + "/" + menu.tier.slots, 8, 42, 0xff33291f, false);
        graphics.drawString(font, Component.translatable("storage.slavicmyths.mode." + menu.sortMode), 8, 114, 0xff33291f, false);
        graphics.drawString(font, (menu.includeHotbar ? "+" : "−") + " "
                + Component.translatable("storage.slavicmyths.hotbar").getString() + " / "
                + (menu.autoSort ? "+" : "−") + " " + Component.translatable("storage.slavicmyths.automatic").getString(),
                8, 124, 0xff33291f, false);
        graphics.drawString(font, playerInventoryTitle, 8, inventoryLabelY, 0xff33291f, false);
    }
    @Override public void render(GuiGraphics graphics, int mouseX, int mouseY, float partial) {
        super.render(graphics, mouseX, mouseY, partial);
        for (var slot : menu.slots) {
            if (slot.index < menu.tier.slots && slot.isActive() && slot.hasItem() && !menu.matches(slot.index))
                graphics.fill(leftPos + slot.x, topPos + slot.y, leftPos + slot.x + 16, topPos + slot.y + 16, 0x99000000);
        }
        renderTooltip(graphics, mouseX, mouseY);
    }
    @Override public boolean mouseClicked(double x, double y, int button) {
        if (button == 2 && hoveredSlot != null && hoveredSlot.index < menu.tier.slots
                && hoveredSlot.isActive() && minecraft != null && minecraft.gameMode != null) {
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, 100 + hoveredSlot.index);
            return true;
        }
        return super.mouseClicked(x, y, button);
    }
    @Override public boolean keyPressed(int key, int scan, int modifiers) {
        if (search.isFocused() && key != 256) return search.keyPressed(key, scan, modifiers);
        return super.keyPressed(key, scan, modifiers);
    }
}
