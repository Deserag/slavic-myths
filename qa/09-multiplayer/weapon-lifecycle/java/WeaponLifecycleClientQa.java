package org.slavicmyths.verify;
import java.nio.file.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.DisconnectedScreen;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.component.CustomData;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import org.slavicmyths.content.runes.Runes;
@EventBusSubscriber(modid="slavicmyths",value=Dist.CLIENT)
public final class WeaponLifecycleClientQa {
    static String last="";static boolean joined;
    @SubscribeEvent public static void tick(ClientTickEvent.Post e)throws Exception{
        String root=System.getProperty("slavicmyths.mpweaponlife");if(root==null)return;
        var mc=Minecraft.getInstance();var dir=Path.of(root);
        mc.options.pauseOnLostFocus=false;mc.options.framerateLimit().set(20);mc.options.renderDistance().set(2);
        if(joined&&(mc.screen instanceof DisconnectedScreen||Files.exists(dir.resolve(Files.exists(dir.resolve("restart-mode"))?"restart-result.txt":"initial-result.txt")))){mc.stop();return;}
        if(mc.player==null||mc.level==null||mc.getSingleplayerServer()!=null)return;
        joined=true;String name=mc.getUser().getName();var req=dir.resolve("request.txt");if(!Files.exists(req))return;
        var a=Files.readString(req).trim().split("\\|",-1);
        if(a.length!=3||last.equals(a[0])||!(a[1].equals(name)||a[1].equals("both")))return;
        if(a[2].equals("respawn")){if(mc.player.isAlive())return;mc.player.respawn();}
        else{
            if(!mc.player.isAlive())return;
            var s=mc.player.getMainHandItem();boolean first=name.equals("QaPlayerA");
            if(!BuiltInRegistries.ITEM.getKey(s.getItem()).toString().equals(first?"slavicmyths:academy_arsenal_ring":"slavicmyths:end_primordial_bone")
                ||s.getDamageValue()!=(first?37:38)||Runes.slots(s)!=2||!Runes.list(s).equals(java.util.List.of(first?"rift_v":"stolen_soul_v")))return;
            var tag=s.getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag();
            if(first&&(tag.getString("AcademyMode").isEmpty()||tag.getString("AcademyMode").equals("DAGGER")))return;
        }
        var out=dir.resolve("ack-"+a[0]+"-"+name+".txt");var tmp=out.resolveSibling(out.getFileName()+".tmp");
        Files.writeString(tmp,a[0]+"|"+mc.player.getUUID()+"|"+a[2]);Files.move(tmp,out,StandardCopyOption.REPLACE_EXISTING);last=a[0];
        if(a[2].equals("disconnect"))mc.stop();
    }
}
