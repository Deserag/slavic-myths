package org.slavicmyths.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import org.slavicmyths.woodcarving.Woodcarving;
import org.slavicmyths.woodcarving.WoodcarvingMenu;

public final class WoodcarvingScreen extends AbstractContainerScreen<WoodcarvingMenu> {
    private static final int PAGE_SIZE=6;
    private static final int PAGE_COUNT=(Woodcarving.PATTERNS.size()+PAGE_SIZE-1)/PAGE_SIZE;
    private int page;
    public WoodcarvingScreen(WoodcarvingMenu menu, Inventory inv, Component title) {
        super(menu,inv,title);
        imageWidth=176; imageHeight=178; inventoryLabelY=84;
    }
    private int optionX(int i) { return leftPos+49+(i%3)*25; }
    private int optionY(int i) { return topPos+25+(i/3)*25; }
    private int hoveredOption(double x,double y) {
        for (int i=0;i<PAGE_SIZE;i++)
            if (inside(x,y,optionX(i),optionY(i),21,21)) {
                int index=page*PAGE_SIZE+i;
                return index<Woodcarving.PATTERNS.size()?index:-1;
            }
        return -1;
    }
    private boolean inside(double x,double y,int sx,int sy,int width,int height) {
        return x>=sx&&x<sx+width&&y>=sy&&y<sy+height;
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
        for (int i=0;i<PAGE_SIZE;i++) {
            int index=page*PAGE_SIZE+i;
            if(index>=Woodcarving.PATTERNS.size()) break;
            int x=optionX(i),y=optionY(i);
            var stack=menu.preview(index);
            g.fill(x,y,x+21,y+21,0xff555555);
            g.fill(x+1,y+1,x+20,y+20,index==menu.selection()?0xffd5ab62:index==hovered&&!stack.isEmpty()?0xffdedede:0xffa4a4a4);
            if (!stack.isEmpty()) g.renderItem(stack,x+2,y+2);
        }
        int y=topPos+72;
        arrow(g,leftPos+49,y,"<",page>0);
        arrow(g,leftPos+108,y,">",page+1<PAGE_COUNT);
        g.drawCenteredString(font,Component.literal((page+1)+"/"+PAGE_COUNT),leftPos+86,y+1,0xff404040);
    }
    private void arrow(GuiGraphics g,int x,int y,String symbol,boolean active) {
        g.fill(x,y,x+15,y+11,0xff555555);
        g.fill(x+1,y+1,x+14,y+10,active?0xffdedede:0xffa4a4a4);
        g.drawCenteredString(font,Component.literal(symbol),x+7,y+1,0xff404040);
    }
    @Override public boolean mouseClicked(double x,double y,int button) {
        if(button==0) {
            if(inside(x,y,leftPos+49,topPos+72,15,11)&&page>0) {page--;return true;}
            if(inside(x,y,leftPos+108,topPos+72,15,11)&&page+1<PAGE_COUNT) {page++;return true;}
        }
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
