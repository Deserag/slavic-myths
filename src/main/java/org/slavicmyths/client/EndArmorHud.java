package org.slavicmyths.client;

import net.minecraft.client.Minecraft;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.component.CustomData;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import org.slavicmyths.content.armor.end.*;
import static org.slavicmyths.content.armor.end.EndArmorDefinition.*;
import static org.slavicmyths.content.armor.end.EndArmorState.*;

@EventBusSubscriber(modid="slavicmyths",value=Dist.CLIENT)
public final class EndArmorHud {
    private static Component text(String key,Object... values){return Component.translatable("armor.slavicmyths.end_drop."+key,values);}
    private static Component time(long ticks){
        long seconds=Math.max(0,(ticks+19)/20);
        return seconds==0?text("ready"):Component.literal(String.format(java.util.Locale.ROOT,"%d:%02d",seconds/60,seconds%60));
    }
    @SubscribeEvent public static void draw(RenderGuiEvent.Post event){
        var mc=Minecraft.getInstance();
        if(mc.player==null||mc.level==null||mc.screen!=null||mc.options.hideGui||mc.player.isSpectator()||mc.getCameraEntity()!=mc.player)return;
        var p=mc.player;var g=event.getGuiGraphics();
        int x=8,y=g.guiHeight()-100;
        if(EndArmor.worn(p,LORD,EquipmentSlot.HEAD)){
            var tag=p.getItemBySlot(EquipmentSlot.HEAD).getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag();
            float amount=tag.contains(SHIELD)?tag.getFloat(SHIELD):SHIELD_MAX;
            g.drawString(mc.font,text("shield",String.format(java.util.Locale.ROOT,"%.1f",amount)),x,y,0xD6B6FF,true);
            for(int i=0;i<6;i++){g.fill(x+i*15,y+11,x+i*15+13,y+15,0xB02A203B);int width=Math.round(13*Math.max(0,Math.min(1,(amount-2*i)/2)));if(width>0)g.fill(x+i*15,y+11,x+i*15+width,y+15,0xFFB084F4);}
            y-=22;
        }
        var tag=p.getItemBySlot(EquipmentSlot.CHEST).getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag();
        long clock=mc.level.getGameTime()+tag.getLong(CLOCK);
        if(EndArmor.worn(p,LORD,EquipmentSlot.CHEST)){g.drawString(mc.font,text("charge",tag.getInt(CHARGE)),x,y,0xD6B6FF,true);y-=12;}
        if(EndArmor.full(p,LORD)){g.drawString(mc.font,text("step",time(tag.getLong(STEP)-clock)),x,y,0xE2C9FF,true);}
        else if(EndArmor.full(p,WANDERER)){g.drawString(mc.font,text("rescue",time(tag.getLong(RESCUE)-clock)),x,y,0xD6B6FF,true);}
    }
    private EndArmorHud(){}
}
