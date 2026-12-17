package org.slavicmyths.verify;
import java.nio.file.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.DisconnectedScreen;
import net.minecraft.world.effect.MobEffects;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

@EventBusSubscriber(modid="slavicmyths",value=Dist.CLIENT)
public final class LifecycleClientQa {
    private static String last="";
    private static boolean joined;
    @SubscribeEvent public static void tick(ClientTickEvent.Post e)throws Exception{
        String root=System.getProperty("slavicmyths.mplifecycle");if(root==null)return;
        var mc=Minecraft.getInstance();var dir=Path.of(root);
        mc.options.pauseOnLostFocus=false;mc.options.framerateLimit().set(20);mc.options.renderDistance().set(2);
        if(joined&&(mc.screen instanceof DisconnectedScreen||Files.isRegularFile(dir.resolve(Files.exists(dir.resolve("restart-mode"))?"restart-result.txt":"initial-result.txt")))){mc.stop();return;}
        if(mc.player==null||mc.level==null||mc.getSingleplayerServer()!=null)return;
        joined=true;String name=mc.getUser().getName();
        var req=dir.resolve("request.txt");if(!Files.isRegularFile(req))return;
        var a=Files.readString(req).trim().split("\\|",-1);
        if(a.length!=5||last.equals(a[0])||!(a[1].equals(name)||a[1].equals("both")))return;
        String dimension=name.equals("QaPlayerA")?a[2]:a[3];
        if(!mc.level.dimension().location().toString().equals(dimension))return;
        if(a[4].equals("respawn")){if(mc.player.isAlive())return;mc.player.respawn();}
        else if(!mc.player.isAlive())return;
        String row=a[0]+"|"+mc.player.getUUID()+"|"+dimension+"|"+a[4];
        Path out=dir.resolve("ack-"+a[0]+"-"+name+".txt"),tmp=dir.resolve("ack-"+a[0]+"-"+name+".tmp");
        Files.writeString(tmp,row);Files.move(tmp,out,StandardCopyOption.REPLACE_EXISTING);last=a[0];
    }
}
