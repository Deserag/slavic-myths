package org.slavicmyths.client.screens.storage;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.neoforged.neoforge.network.PacketDistributor;
import org.slavicmyths.systems.storage.StorageMenu;
import org.slavicmyths.systems.storage.StorageNetwork;
import org.slavicmyths.systems.storage.StorageTier;
import org.lwjgl.glfw.GLFW;

/** Compact inventory: scroll over the chest to change pages, Z to sort, one deposit button. */
public final class ImprovedStorageScreen extends AbstractContainerScreen<StorageMenu> {
    private Button routingButton;
    private Button overviewButton;
    private Button depositButton;
    private EditBox search;
    private EditBox amount;
    public ImprovedStorageScreen(StorageMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth=176;imageHeight=226;inventoryLabelY=134;
    }
    @Override protected void init(){
        super.init();
        boolean warehouse = menu.tier == StorageTier.WAREHOUSE;
        depositButton = addRenderableWidget(Button.builder(Component.translatable("storage.slavicmyths.deposit"),
                b -> action(menu.overview ? 13 : 5))
            .bounds(leftPos+8,topPos+22,warehouse ? 79 : 160,17).build());
        if (warehouse) {
            String previousSearch = search == null ? "" : search.getValue();
            String previousAmount = amount == null ? "" : amount.getValue();
            overviewButton = addRenderableWidget(Button.builder(
                Component.translatable("storage.slavicmyths.warehouse.overview"), b -> action(12))
                .bounds(leftPos+89,topPos+22,79,17).build());
            search = addRenderableWidget(new EditBox(font, leftPos + 45, topPos + 40, 123, 13,
                    Component.translatable("storage.slavicmyths.warehouse.search")));
            search.setMaxLength(96);
            search.setValue(previousSearch);
            search.setHint(Component.translatable("storage.slavicmyths.warehouse.search"));
            search.setResponder(value -> {
                if (menu.overview) PacketDistributor.sendToServer(new StorageNetwork.Search(menu.containerId, value));
            });
            amount = addRenderableWidget(new EditBox(font, leftPos + 8, topPos + 112, 52, 16,
                    Component.translatable("storage.slavicmyths.warehouse.amount")));
            amount.setHint(Component.translatable("storage.slavicmyths.warehouse.amount"));
            amount.setTooltip(Tooltip.create(Component.translatable("storage.slavicmyths.warehouse.controls")));
            amount.setMaxLength(4);
            amount.setFilter(value -> value.chars().allMatch(c -> c >= '0' && c <= '9'));
            amount.setValue(previousAmount);
        }
        if (menu.tier.routingRadius() > 0)
            routingButton = addRenderableWidget(Button.builder(routingLabel(), b -> action(11))
                    .bounds(leftPos + 60, topPos + 112, 108, 16).build());
    }
    private Component routingLabel() {
        return Component.translatable(menu.routing ? "storage.slavicmyths.routing.on"
                : "storage.slavicmyths.routing.off", menu.tier.routingRadius());
    }
    private void action(int id){
        if(minecraft!=null&&minecraft.gameMode!=null)minecraft.gameMode.handleInventoryButtonClick(menu.containerId,id);
    }
    @Override protected void renderBg(GuiGraphics g,float partial,int mouseX,int mouseY){
        g.fill(leftPos,topPos,leftPos+imageWidth,topPos+imageHeight,0xff493d30);
        g.fill(leftPos+3,topPos+3,leftPos+imageWidth-3,topPos+imageHeight-3,0xffc6b995);
        for(var slot:menu.slots){
            if(!slot.isActive())continue;
            int x=leftPos+slot.x,y=topPos+slot.y;
            g.fill(x-1,y-1,x+17,y+17,0xff5d503e);
            g.fill(x,y,x+16,y+16,0xff94856b);
            if(slot.index<menu.tier.slots&&menu.isPinned(slot.index))g.fill(x,y,x+16,y+2,0xffffce58);
        }
    }
    @Override protected void renderLabels(GuiGraphics g,int mx,int my){
        g.drawString(font,font.plainSubstrByWidth(title.getString(),160),8,7,0xff33291f,false);
        String page = menu.overview ? (menu.overviewPage+1)+"/"+menu.overviewPages
                : (menu.page+1)+"/"+menu.tier.pages()+"   "+menu.occupied()+"/"+menu.tier.slots;
        g.drawString(font,page,8,42,0xff33291f,false);
        if (menu.overview) {
            g.drawString(font,Component.translatable("storage.slavicmyths.warehouse.take"),64,116,0xff33291f,false);
        } else g.drawString(font,"↕  ·  Z",8,114,0xff33291f,false);
        g.drawString(font,playerInventoryTitle,8,inventoryLabelY,0xff33291f,false);
    }
    @Override public void render(GuiGraphics g,int mx,int my,float partial){
        if (routingButton != null) {
            routingButton.setMessage(routingLabel());
            routingButton.active = !menu.overview;
        }
        if (overviewButton != null) {
            search.visible = menu.overview;
            amount.visible = menu.overview;
            if (!menu.overview) {
                search.setFocused(false);
                amount.setFocused(false);
                search.setValue("");
                amount.setValue("");
            }
            overviewButton.setMessage(Component.translatable(menu.overview ? "storage.slavicmyths.warehouse.input"
                    : "storage.slavicmyths.warehouse.overview"));
            depositButton.setMessage(Component.translatable(menu.overview ? "storage.slavicmyths.warehouse.refresh"
                    : "storage.slavicmyths.deposit"));
        }
        super.render(g,mx,my,partial);renderTooltip(g,mx,my);
    }
    @Override public boolean mouseScrolled(double x,double y,double dx,double dy){
        if(dy!=0&&(menu.overview ? menu.overviewPages : menu.tier.pages())>1&&x>=leftPos&&x<leftPos+imageWidth&&y>=topPos+40&&y<topPos+110&&menu.getCarried().isEmpty()){
            action(dy>0?0:1);return true;
        }
        return super.mouseScrolled(x,y,dx,dy);
    }
    @Override public boolean keyPressed(int key,int scan,int mods){
        if (menu.overview && key != GLFW.GLFW_KEY_ESCAPE) {
            if (search.isFocused()) return search.keyPressed(key,scan,mods) || key != GLFW.GLFW_KEY_TAB;
            if (amount.isFocused()) return amount.keyPressed(key,scan,mods) || key != GLFW.GLFW_KEY_TAB;
        }
        if(!menu.overview&&key==GLFW.GLFW_KEY_Z&&menu.getCarried().isEmpty()){action(2);return true;}
        return super.keyPressed(key,scan,mods);
    }
    @Override protected void slotClicked(Slot slot, int slotId, int button, ClickType type) {
        int index = slotId - menu.tier.slots - 36;
        if (menu.overview && index >= 0 && index < StorageMenu.PAGE_SIZE) {
            if (slot != null && slot.hasItem() && menu.getCarried().isEmpty() && type == ClickType.PICKUP
                    && (button == 0 || button == 1)) {
                int count = amount.getValue().isEmpty() ? -button : Integer.parseInt(amount.getValue());
                if (amount.getValue().isEmpty() || count >= 1 && count <= 4096) {
                    PacketDistributor.sendToServer(new StorageNetwork.Withdraw(menu.containerId, index,
                            count, menu.stockRevision()));
                }
            }
            return;
        }
        super.slotClicked(slot,slotId,button,type);
    }
    // Preserve the ability to unpin a pre-existing pinned stack without adding another button.
    @Override public boolean mouseClicked(double x,double y,int button){
        if(button==2&&hoveredSlot!=null&&hoveredSlot.index<menu.tier.slots&&hoveredSlot.isActive()&&menu.isPinned(hoveredSlot.index)){
            action(100+hoveredSlot.index);return true;
        }
        return super.mouseClicked(x,y,button);
    }
}
