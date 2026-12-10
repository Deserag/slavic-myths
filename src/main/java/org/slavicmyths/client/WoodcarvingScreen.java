package org.slavicmyths.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import org.slavicmyths.woodcarving.Woodcarving;
import org.slavicmyths.woodcarving.WoodcarvingMenu;

import java.util.ArrayList;
import java.util.List;

public final class WoodcarvingScreen extends AbstractContainerScreen<WoodcarvingMenu> {
    private static final int COLS = 4, ROWS = 3, CELL = 18;
    private static final int GRID_X = 49, GRID_Y = 24, BAR_X = 123, BAR_HEIGHT = 54, THUMB = 15;
    private final List<Integer> options = new ArrayList<>();
    private ItemStack lastInput = ItemStack.EMPTY;
    private int firstRow;
    private boolean dragging;

    public WoodcarvingScreen(WoodcarvingMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
        imageWidth = 176;
        imageHeight = 178;
        inventoryLabelY = 84;
    }

    private void updateOptions() {
        ItemStack input = menu.getSlot(0).getItem();
        if (ItemStack.isSameItemSameComponents(input, lastInput)) return;
        lastInput = input.copy();
        options.clear();
        for (int i = 0; i < Woodcarving.PATTERNS.size(); i++) {
            if (!menu.preview(i).isEmpty()) options.add(i);
        }
        firstRow = 0;
        dragging = false;
    }

    private int maxRow() {
        return Math.max(0, (options.size() + COLS - 1) / COLS - ROWS);
    }

    private boolean inside(double x, double y, int sx, int sy, int w, int h) {
        return x >= sx && x < sx + w && y >= sy && y < sy + h;
    }

    private int hoveredOption(double x, double y) {
        if (!inside(x, y, leftPos + GRID_X, topPos + GRID_Y, COLS * CELL, ROWS * CELL)) return -1;
        int col = (int)(x - leftPos - GRID_X) / CELL;
        int row = (int)(y - topPos - GRID_Y) / CELL;
        int index = (firstRow + row) * COLS + col;
        return index < options.size() ? options.get(index) : -1;
    }

    private int thumbY() {
        return topPos + GRID_Y + (maxRow() == 0 ? 0 : Math.round(firstRow * (BAR_HEIGHT - THUMB) / (float)maxRow()));
    }

    private void scrollTo(double y) {
        double fraction = (y - topPos - GRID_Y - THUMB / 2.0) / (BAR_HEIGHT - THUMB);
        firstRow = Math.max(0, Math.min(maxRow(), (int)Math.round(fraction * maxRow())));
    }

    @Override protected void renderBg(GuiGraphics g, float partial, int mouseX, int mouseY) {
        updateOptions();
        g.fill(leftPos, topPos, leftPos + 176, topPos + 178, 0xff373737);
        g.fill(leftPos + 1, topPos + 1, leftPos + 175, topPos + 177, 0xffc6c6c6);
        for (var slot : menu.slots) {
            int x = leftPos + slot.x, y = topPos + slot.y;
            g.fill(x - 1, y - 1, x + 17, y + 17, 0xff555555);
            g.fill(x, y, x + 16, y + 16, 0xff8b8b8b);
        }
        int hovered = hoveredOption(mouseX, mouseY);
        for (int i = 0; i < COLS * ROWS; i++) {
            int index = firstRow * COLS + i;
            int x = leftPos + GRID_X + (i % COLS) * CELL;
            int y = topPos + GRID_Y + (i / COLS) * CELL;
            g.fill(x, y, x + CELL, y + CELL, 0xff555555);
            if (index >= options.size()) {
                g.fill(x + 1, y + 1, x + CELL - 1, y + CELL - 1, 0xff8b8b8b);
                continue;
            }
            int option = options.get(index);
            g.fill(x + 1, y + 1, x + CELL - 1, y + CELL - 1,
                    option == menu.selection() ? 0xffd5ab62 : option == hovered ? 0xffdedede : 0xffa4a4a4);
            g.renderItem(menu.preview(option), x + 1, y + 1);
        }
        int bx = leftPos + BAR_X, by = topPos + GRID_Y, ty = thumbY();
        g.fill(bx, by, bx + 12, by + BAR_HEIGHT, 0xff555555);
        g.fill(bx + 1, by + 1, bx + 11, by + BAR_HEIGHT - 1, 0xff8b8b8b);
        g.fill(bx + 1, ty, bx + 11, ty + THUMB, maxRow() > 0 ? 0xffdedede : 0xffa4a4a4);
        g.fill(bx + 2, ty + 1, bx + 10, ty + THUMB - 1, maxRow() > 0 ? 0xffc6c6c6 : 0xff999999);
    }

    @Override protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        g.drawString(font, title, titleLabelX, titleLabelY, 0x404040, false);
        g.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, 0x404040, false);
    }

    @Override public boolean mouseClicked(double x, double y, int button) {
        updateOptions();
        if (button == 0) {
            if (maxRow() > 0 && inside(x, y, leftPos + BAR_X, topPos + GRID_Y, 12, BAR_HEIGHT)) {
                dragging = true;
                if (y < thumbY() || y >= thumbY() + THUMB) scrollTo(y);
                return true;
            }
            int option = hoveredOption(x, y);
            if (option >= 0 && !menu.preview(option).isEmpty() && minecraft.gameMode != null) {
                minecraft.gameMode.handleInventoryButtonClick(menu.containerId, option);
                return true;
            }
        }
        return super.mouseClicked(x, y, button);
    }

    @Override public boolean mouseDragged(double x, double y, int button, double dx, double dy) {
        if (button == 0 && dragging) {
            scrollTo(y);
            return true;
        }
        return super.mouseDragged(x, y, button, dx, dy);
    }

    @Override public boolean mouseReleased(double x, double y, int button) {
        if (button == 0 && dragging) {
            dragging = false;
            return true;
        }
        return super.mouseReleased(x, y, button);
    }

    @Override public boolean mouseScrolled(double x, double y, double horizontal, double vertical) {
        updateOptions();
        if (maxRow() > 0 && inside(x, y, leftPos + GRID_X, topPos + GRID_Y, BAR_X + 12 - GRID_X, BAR_HEIGHT) && vertical != 0) {
            firstRow = Math.max(0, Math.min(maxRow(), firstRow + (vertical > 0 ? -1 : 1)));
            return true;
        }
        return super.mouseScrolled(x, y, horizontal, vertical);
    }

    @Override public void render(GuiGraphics g, int x, int y, float partial) {
        super.render(g, x, y, partial);
        renderTooltip(g, x, y);
        int i = hoveredOption(x, y);
        if (i >= 0 && !menu.preview(i).isEmpty()) g.renderTooltip(font, menu.preview(i), x, y);
    }
}
