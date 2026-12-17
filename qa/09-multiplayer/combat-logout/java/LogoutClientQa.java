package org.slavicmyths.verify;
import java.nio.file.*;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.DisconnectedScreen;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import org.slavicmyths.entity.boss.end.academy.Magister;

@EventBusSubscriber(modid="slavicmyths",value=Dist.CLIENT)
public final class LogoutClientQa {
    private static String last="";
    private static boolean joined;
    @SubscribeEvent public static void tick(ClientTickEvent.Post e)throws Exception{
        String root=System.getProperty("slavicmyths.logoutqa");if(root==null)return;
        var mc=Minecraft.getInstance();var dir=Path.of(root);
        mc.options.pauseOnLostFocus=false;mc.options.framerateLimit().set(20);mc.options.renderDistance().set(2);
        if(joined&&mc.screen instanceof DisconnectedScreen){mc.stop();return;}
        if(mc.player==null||mc.level==null||mc.getSingleplayerServer()!=null)return;
        joined=true;String name=mc.getUser().getName();
        if(name.equals("QaPlayerA")&&Files.exists(dir.resolve("disconnect-a"))){mc.stop();return;}
        var req=dir.resolve("request.txt");if(!Files.isRegularFile(req))return;
        var a=Files.readString(req).trim().split("\\|",-1);
        if(a.length!=3||last.equals(a[0]))return;
        var entity=mc.level.getEntity(Integer.parseInt(a[1]));
        if(!(entity instanceof Magister boss)||!boss.isAlive()||!boss.getUUID().equals(UUID.fromString(a[2])))return;
        String row=a[0]+"|"+mc.player.getUUID()+"|"+boss.getUUID();
        Path out=dir.resolve("ack-"+a[0]+"-"+name+".txt"),tmp=dir.resolve("ack-"+a[0]+"-"+name+".tmp");
        Files.writeString(tmp,row);Files.move(tmp,out,StandardCopyOption.REPLACE_EXISTING);last=a[0];
    }
}
