package org.slavicmyths.client.screens.storage;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import org.slavicmyths.systems.storage.StorageMenu;
import org.lwjgl.glfw.GLFW;

/** Compact inventory: scroll over the chest to change pages, Z to sort, one deposit button. */
public final class ImprovedStorageScreen extends AbstractContainerScreen<StorageMenu> {
    public ImprovedStorageScreen(StorageMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth=176;imageHeight=226;inventoryLabelY=134;
    }
    @Override protected void init(){
        super.init();
        addRenderableWidget(Button.builder(Component.translatable("storage.slavicmyths.deposit"), b->action(5))
            .bounds(leftPos+8,topPos+22,160,17).build());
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
        g.drawString(font,(menu.page+1)+"/"+menu.tier.pages()+"   "+menu.occupied()+"/"+menu.tier.slots,8,42,0xff33291f,false);
        g.drawString(font,"↕  ·  Z",8,114,0xff33291f,false);
        g.drawString(font,playerInventoryTitle,8,inventoryLabelY,0xff33291f,false);
    }
    @Override public void render(GuiGraphics g,int mx,int my,float partial){super.render(g,mx,my,partial);renderTooltip(g,mx,my);}
    @Override public boolean mouseScrolled(double x,double y,double dx,double dy){
        if(dy!=0&&menu.tier.pages()>1&&x>=leftPos&&x<leftPos+imageWidth&&y>=topPos+40&&y<topPos+110&&menu.getCarried().isEmpty()){
            action(dy>0?0:1);return true;
        }
        return super.mouseScrolled(x,y,dx,dy);
    }
    @Override public boolean keyPressed(int key,int scan,int mods){
        if(key==GLFW.GLFW_KEY_Z&&menu.getCarried().isEmpty()){action(2);return true;}
        return super.keyPressed(key,scan,mods);
    }
    // Preserve the ability to unpin a pre-existing pinned stack without adding another button.
    @Override public boolean mouseClicked(double x,double y,int button){
        if(button==2&&hoveredSlot!=null&&hoveredSlot.index<menu.tier.slots&&hoveredSlot.isActive()&&menu.isPinned(hoveredSlot.index)){
            action(100+hoveredSlot.index);return true;
        }
        return super.mouseClicked(x,y,button);
    }
}
