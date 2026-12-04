package org.slavicmyths.client;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import org.slavicmyths.accessories.ExchangeAccessoryMenu;
import org.slavicmyths.yaga.YagaServices;

public final class ExchangeAccessoryScreen extends AbstractContainerScreen<ExchangeAccessoryMenu>{
    private final List<Button> buy=new ArrayList<>();
    public ExchangeAccessoryScreen(ExchangeAccessoryMenu menu,Inventory inv,Component title){super(menu,inv,title);imageWidth=316;imageHeight=234;}
    @Override protected void init(){super.init();buy.clear();for(int i=0;i<menu.offers().size();i++){final int index=i;buy.add(addRenderableWidget(Button.builder(Component.translatable("exchange_accessories.buy"),b->minecraft.gameMode.handleInventoryButtonClick(menu.containerId,index)).bounds(leftPos+252,topPos+27+i*22,57,20).build()));}}
    @Override protected void containerTick(){super.containerTick();for(int i=0;i<buy.size();i++)buy.get(i).active=menu.allowed(i)&&YagaServices.has(minecraft.player.getInventory(),menu.offers().get(i).needs());}
    @Override protected void renderBg(GuiGraphics g,float delta,int x,int y){FolkUi.frame(g,leftPos,topPos,imageWidth,imageHeight);for(var slot:menu.slots)FolkUi.slot(g,leftPos+slot.x-1,topPos+slot.y-1,18,false);
        for(int i=0;i<menu.offers().size();i++){var offer=menu.offers().get(i);int row=topPos+29+i*22;g.renderItem(offer.output(),leftPos+13,row);FolkUi.text(g,font,offer.output().getHoverName(),leftPos+33,row+1,130,menu.allowed(i)?FolkUi.INK:FolkUi.RED,2);for(int j=0;j<offer.needs().length;j++){var s=offer.needs()[j].stack();int at=leftPos+170+j*25;g.renderItem(s,at,row);g.renderItemDecorations(font,s,at,row);}}
    }
    @Override protected void renderLabels(GuiGraphics g,int x,int y){g.drawString(font,title,12,8,FolkUi.GOLD,false);g.drawString(font,playerInventoryTitle,85,136,FolkUi.INK,false);}
    @Override public void render(GuiGraphics g,int x,int y,float delta){renderBackground(g,x,y,delta);super.render(g,x,y,delta);renderTooltip(g,x,y);
        for(int i=0;i<menu.offers().size();i++){var offer=menu.offers().get(i);int row=topPos+29+i*22;if(y<row||y>=row+18)continue;if(x>=leftPos+13&&x<leftPos+163){if(menu.allowed(i))g.renderTooltip(font,offer.output(),x,y);else g.renderTooltip(font,Component.translatable("exchange_accessories.gate."+offer.gate()),x,y);}
            for(int j=0;j<offer.needs().length;j++){int at=leftPos+170+j*25;if(x>=at&&x<at+18)g.renderTooltip(font,offer.needs()[j].stack(),x,y);}}
    }
}
