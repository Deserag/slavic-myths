package org.slavicmyths.ships.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

/** Accessible native widgets drawn as paper tabs, recipe cards and small controls. */
final class ShipyardWidgets {
    static Builder builder(Component label, Button.OnPress press) { return new Builder(label,press); }
    static final class Builder {
        final Component label; final Button.OnPress press;
        int x,y,w,h,style; boolean selected;
        net.minecraft.world.item.ItemStack icon=net.minecraft.world.item.ItemStack.EMPTY;
        Builder(Component label,Button.OnPress press){this.label=label;this.press=press;}
        Builder bounds(int x,int y,int w,int h){this.x=x;this.y=y;this.w=w;this.h=h;return this;}
        Builder style(int style){this.style=style;return this;}
        Builder selected(boolean selected){this.selected=selected;return this;}
        Builder icon(net.minecraft.world.item.ItemStack icon){this.icon=icon;return this;}
        Button build(){return new Control(x,y,w,h,label,press,style,selected,icon);}
    }
    private static final class Control extends Button {
        final int style; final boolean selected; final net.minecraft.world.item.ItemStack icon;
        Control(int x,int y,int w,int h,Component text,OnPress press,int style,boolean selected,net.minecraft.world.item.ItemStack icon){
            super(x,y,w,h,text,press,DEFAULT_NARRATION);this.style=style;this.selected=selected;this.icon=icon;
            setTooltip(net.minecraft.client.gui.components.Tooltip.create(text));
        }
        @Override protected void renderWidget(GuiGraphics g,int mx,int my,float partial){
            int x=getX(),y=getY(),w=getWidth(),h=getHeight();
            boolean hover=isHoveredOrFocused();
            int border=selected?0xffbd9251:0xff7c6447;
            int fill=selected?0xffefdfb9:hover&&active?0xffe6d3aa:0xffd5c29d;
            if(style==3||style==5){fill=active?(hover?0xff476970:0xff38545a):0xff706b5b;border=0xff20363a;}
            if(!active && !selected)fill=0xffc7bea9;
            g.fill(x,y,x+w,y+h,border);g.fill(x+1,y+1,x+w-1,y+h-1,fill);
            g.fill(x+2,y+2,x+w-2,y+3,selected?0xffffedc6:0xffeadbbd);
            if(selected) { g.fill(x+2,y+3,x+4,y+h-3,0xff9b733b); }
            var font=Minecraft.getInstance().font;
            if(style==7){
                g.renderItem(icon,x+7,y+3);
            }else if(style==6){
                g.renderItem(icon,x+5,y+4);
                g.drawString(font,font.plainSubstrByWidth(getMessage().getString(),w-31),x+27,y+(h-8)/2,0xff493b2c,false);
            }else if(style>=10 && style<20){
                // A compact blueprint silhouette instead of a text-only button.
                int ox=x+8,oy=y+h/2;
                g.fill(ox,oy+3,ox+29,oy+5,0xff52676a);
                g.fill(ox+4,oy+5,ox+25,oy+8,0xff52676a);
                int count=Math.min(4,style-9);
                for(int mast=0;mast<count;mast++) {
                    int px=ox+4+mast*24/count;
                    g.fill(px,oy-9,px+1,oy+3,0xff52676a);
                    g.fill(px+1,oy-7,px+Math.max(3,18/count),oy+1,0xffa4ada3);
                }
                String text=font.plainSubstrByWidth(getMessage().getString(),w-49);
                g.drawString(font,text,x+43,y+8,0xff493b2c,false);
                g.drawString(font,"Чертёж корпуса",x+43,y+20,0xff77674f,false);
            }else{
                if(style>=20){
                    int ix=x+12,iy=y+7,ink=0xff586965;
                    if(style==20){
                        g.fill(ix,iy+8,ix+17,iy+10,ink);g.fill(ix+3,iy+10,ix+14,iy+12,ink);
                        g.fill(ix+7,iy-2,ix+8,iy+8,ink);g.fill(ix+9,iy,ix+14,iy+6,ink);
                    }else if(style==21){
                        g.fill(ix+7,iy-1,ix+9,iy+11,ink);g.fill(ix+2,iy+4,ix+14,iy+6,ink);
                        g.fill(ix+3,iy+10,ix+13,iy+12,ink);g.fill(ix+1,iy+8,ix+4,iy+11,ink);g.fill(ix+12,iy+8,ix+15,iy+11,ink);
                    }else{
                        g.fill(ix+2,iy-1,ix+4,iy+13,ink);g.fill(ix+4,iy,ix+14,iy+8,ink);
                        g.fill(ix+5,iy+8,ix+8,iy+10,ink);g.fill(ix+11,iy+8,ix+14,iy+10,ink);
                    }
                }
                String text=font.plainSubstrByWidth(getMessage().getString(),w-10);
                g.drawString(font,text,x+(w-font.width(text))/2,y+(h-8)/2,
                    style==3||style==5?0xfff0e2c6:active||selected?0xff493b2c:0xff817764,false);
            }
        }
    }
    private ShipyardWidgets(){}
}
