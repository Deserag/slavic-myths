package org.slavicmyths.client;

import com.google.gson.*;
import java.util.*;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/** Compact shaped-recipe preview. Tags and alternatives remain explicit in the text below. */
final class TaleRecipePreview {
    record Layout(int width,int height,List<String> cells,String result){}
    private static String last="";
    private static Layout cached;
    static Layout parse(String raw){
        if(raw.equals(last))return cached;
        last=raw;cached=null;
        try{
            var json=JsonParser.parseString(raw).getAsJsonObject();
            if(!json.has("pattern")||!json.has("key")||!json.has("result"))return null;
            var pattern=json.getAsJsonArray("pattern");var key=json.getAsJsonObject("key");
            int h=pattern.size(),w=0;if(h<1||h>4)return null;
            for(var row:pattern)w=Math.max(w,row.getAsString().length());
            if(w<1||w>4)return null;
            var cells=new ArrayList<String>();
            for(var row:pattern){String line=row.getAsString();for(int col=0;col<w;col++){String symbol=col<line.length()?String.valueOf(line.charAt(col)):" ";cells.add(symbol.equals(" ")?"":item(key.get(symbol)));}}
            cached=new Layout(w,h,List.copyOf(cells),item(json.get("result")));return cached;
        }catch(RuntimeException failure){return null;}
    }
    private static String item(JsonElement element){
        if(element==null||element.isJsonNull())return "?";
        if(element.isJsonPrimitive())return element.getAsString();
        if(element.isJsonObject()){var o=element.getAsJsonObject();if(o.has("item"))return o.get("item").getAsString();if(o.has("id"))return o.get("id").getAsString();}
        return "?";
    }
    static void render(GuiGraphics g,Font font,Layout l,int x,int y,int width){
        if(width<90)return;
        int cell=18,gridWidth=l.width()*cell,gridHeight=l.height()*cell;
        int start=x+Math.max(0,(width-gridWidth-44)/2);
        for(int i=0;i<l.cells().size();i++)draw(g,font,l.cells().get(i),start+(i%l.width())*cell,y+(i/l.width())*cell);
        int middle=y+(gridHeight-cell)/2;
        g.drawString(font,"→",start+gridWidth+5,middle+5,FolkUi.INK,false);
        draw(g,font,l.result(),start+gridWidth+24,middle);
    }
    private static void draw(GuiGraphics g,Font font,String item,int x,int y){
        FolkUi.slot(g,x,y,18,false);
        if(item.isEmpty())return;
        ResourceLocation id=ResourceLocation.tryParse(item);
        if(id!=null&&BuiltInRegistries.ITEM.containsKey(id)){g.renderItem(new ItemStack(BuiltInRegistries.ITEM.get(id)),x+1,y+1);}
        else g.drawCenteredString(font,"?",x+9,y+5,0xfff3e2bf);
    }
    private TaleRecipePreview(){}
}
