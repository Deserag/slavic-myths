package org.slavicmyths.verify;
import java.nio.file.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.DisconnectedScreen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.slavicmyths.combat.WeaponInputNetwork;
@EventBusSubscriber(modid="slavicmyths",value=Dist.CLIENT)
public final class WeaponCoopClientQa {
    static String last="";static boolean joined;
    @SubscribeEvent public static void tick(ClientTickEvent.Post e)throws Exception{
        String root=System.getProperty("slavicmyths.mpweaponcoop");if(root==null)return;
        var mc=Minecraft.getInstance();var dir=Path.of(root);
        mc.options.pauseOnLostFocus=false;mc.options.framerateLimit().set(20);mc.options.renderDistance().set(2);
        if(joined&&(mc.screen instanceof DisconnectedScreen||Files.exists(dir.resolve("coop-result.txt")))){mc.stop();return;}
        if(mc.player==null||mc.level==null||mc.getSingleplayerServer()!=null)return;
        joined=true;var req=dir.resolve("request.txt");if(!Files.exists(req)||Files.exists(dir.resolve("reconnect-ready")))return;
        var a=Files.readString(req).trim().split("\\|",-1);
        if(a.length!=3||last.equals(a[0])||!mc.player.isAlive()||mc.player.isShiftKeyDown())return;
        if(!BuiltInRegistries.ITEM.getKey(mc.player.getMainHandItem().getItem()).toString().equals("slavicmyths:"+a[2]))return;
        if(a[1].equals("cast"))PacketDistributor.sendToServer(new WeaponInputNetwork.Input(1));
        String name=mc.getUser().getName();
        var out=dir.resolve("ack-"+a[0]+"-"+name+".txt");var tmp=out.resolveSibling(out.getFileName()+".tmp");
        Files.writeString(tmp,a[0]+"|"+mc.player.getUUID()+"|"+a[1]);Files.move(tmp,out,StandardCopyOption.REPLACE_EXISTING);last=a[0];
    }
}
