package org.slavicmyths.znakharstvo.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import org.slavicmyths.znakharstvo.*;

public final class ZnakharScreen extends AbstractContainerScreen<ZnakharMenu> {
    private Button craft,category;
    public ZnakharScreen(ZnakharMenu menu, Inventory inv, Component title) { super(menu,inv,title); imageWidth=248;imageHeight=234;inventoryLabelX=43;inventoryLabelY=139; }
    public static void register(RegisterMenuScreensEvent event) { event.register(ZnakharContent.MENU.get(), ZnakharScreen::new); }
    private Component tr(String id,String fallback){return Component.translatableWithFallback("screen.slavicmyths.znakhar."+id,fallback);}
    @Override protected void init(){
        super.init();
        addRenderableWidget(Button.builder(Component.literal("<"),b->minecraft.gameMode.handleInventoryButtonClick(menu.containerId,1)).bounds(leftPos+9,topPos+103,20,18).build());
        addRenderableWidget(Button.builder(Component.literal(">"),b->minecraft.gameMode.handleInventoryButtonClick(menu.containerId,2)).bounds(leftPos+219,topPos+103,20,18).build());
        category=addRenderableWidget(Button.builder(Component.literal("Заготовки"),b->minecraft.gameMode.handleInventoryButtonClick(menu.containerId,3)).bounds(leftPos+9,topPos+82,136,18).build());
        craft=addRenderableWidget(Button.builder(tr("craft","Приготовить"),b->minecraft.gameMode.handleInventoryButtonClick(menu.containerId,0)).bounds(leftPos+157,topPos+82,82,18).build());
    }
    private void label(GuiGraphics g,String id,String name,int x,int y){g.drawString(font,tr(id,name),leftPos+x,topPos+y,0xff3e3025,false);}
    @Override protected void renderBg(GuiGraphics g,float partial,int mouseX,int mouseY){
        g.fill(leftPos,topPos,leftPos+248,topPos+234,0xff4b3629);
        g.fill(leftPos+3,topPos+3,leftPos+245,topPos+231,0xffd7c4a0);
        g.fill(leftPos+6,topPos+6,leftPos+242,topPos+22,0xff65513b);
        g.drawCenteredString(font,title,leftPos+124,topPos+10,0xfff3e7c8);
        label(g,"catalysts","Катализаторы",9,28);label(g,"ingredients","Сырьё",90,28);label(g,"result","Результат",160,44);
        for(var slot:menu.slots){int x=leftPos+slot.x,y=topPos+slot.y;g.fill(x-1,y-1,x+17,y+17,0xff675440);g.fill(x,y,x+16,y+16,0xffad9a79);}
        g.fill(leftPos+8,topPos+103,leftPos+240,topPos+137,0xffe6d6b3);
        var r=menu.recipe();var output=r.result();
        String name=r.id().equals("berry_extract")?"Ягодный экстракт (3 любые ягоды)":output.getHoverName().getString();
        g.drawCenteredString(font,font.plainSubstrByWidth(name,188),leftPos+124,topPos+104,0xff3e3025);
        int x=leftPos+33,y=topPos+118;
        for(var part:r.input()){var s=part.stack();g.renderItem(s,x,y);g.renderItemDecorations(font,s,x,y);x+=18;}
        for(var part:r.catalysts()){var s=part.stack();g.fill(x-1,y-1,x+17,y+17,switch(part.mode()){case KEEP->0xffa77e3d;case CONSUME->0xffa65e49;case DAMAGE->0xff678692;});g.renderItem(s,x,y);g.renderItemDecorations(font,s,x,y);x+=18;}
        g.renderItem(output,leftPos+200,y);g.renderItemDecorations(font,output,leftPos+200,y);
        category.setMessage(Component.literal(ZnakharRecipes.CATEGORIES.get(ZnakharRecipes.category(r))));
        String station=ZnakharRecipes.station(r);
        craft.setMessage(station.isEmpty()?tr("craft","Приготовить"):Component.literal(station));
        craft.active=menu.ready();
    }
    @Override protected void renderLabels(GuiGraphics g,int x,int y){g.drawString(font,playerInventoryTitle,inventoryLabelX,inventoryLabelY,0xff3e3025,false);}
    @Override public void render(GuiGraphics g,int x,int y,float t){super.render(g,x,y,t);renderTooltip(g,x,y);}
}
