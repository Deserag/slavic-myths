package org.slavicmyths.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import org.slavicmyths.woodcarving.WoodcarvingMenu;

public final class WoodcarvingScreen extends AbstractContainerScreen<WoodcarvingMenu> {
    public WoodcarvingScreen(WoodcarvingMenu menu, Inventory inv, Component title) {
        super(menu,inv,title);
        imageWidth=176; imageHeight=178; inventoryLabelY=84;
    }
    private int optionX(int i) { return leftPos+49+(i%3)*25; }
    private int optionY(int i) { return topPos+28+(i/3)*25; }
    private int hoveredOption(double x,double y) {
        for (int i=0;i<6;i++) if (x>=optionX(i)&&x<optionX(i)+21&&y>=optionY(i)&&y<optionY(i)+21) return i;
        return -1;
    }
    @Override protected void renderBg(GuiGraphics g,float partial,int mouseX,int mouseY) {
        g.fill(leftPos,topPos,leftPos+176,topPos+178,0xff373737);
        g.fill(leftPos+1,topPos+1,leftPos+175,topPos+177,0xffc6c6c6);
        for (var slot:menu.slots) {
            int x=leftPos+slot.x,y=topPos+slot.y;
            g.fill(x-1,y-1,x+17,y+17,0xff555555);
            g.fill(x,y,x+16,y+16,0xff8b8b8b);
        }
        int hovered=hoveredOption(mouseX,mouseY);
        for (int i=0;i<6;i++) {
            int x=optionX(i),y=optionY(i);
            var stack=menu.preview(i);
            g.fill(x,y,x+21,y+21,0xff555555);
            g.fill(x+1,y+1,x+20,y+20,i==menu.selection()?0xffd5ab62:i==hovered&&!stack.isEmpty()?0xffdedede:0xffa4a4a4);
            if (!stack.isEmpty()) g.renderItem(stack,x+2,y+2);
        }
    }
    @Override public boolean mouseClicked(double x,double y,int button) {
        int option=hoveredOption(x,y);
        if (button==0 && option>=0 && !menu.preview(option).isEmpty() && minecraft.gameMode!=null) {
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId,option);
            return true;
        }
        return super.mouseClicked(x,y,button);
    }
    @Override public void render(GuiGraphics g,int x,int y,float partial) {
        super.render(g,x,y,partial);
        renderTooltip(g,x,y);
        int i=hoveredOption(x,y);
        if (i>=0 && !menu.preview(i).isEmpty()) g.renderTooltip(font,menu.preview(i),x,y);
    }
}
