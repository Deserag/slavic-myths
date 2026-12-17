package org.slavicmyths.verify;
import java.nio.file.*;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.DisconnectedScreen;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.slavicmyths.ships.*;

@EventBusSubscriber(modid="slavicmyths",value=Dist.CLIENT)
public final class SeaClientQa {
    private static String last="";
    private static int activeTicks,traceTicks;
    private static boolean joined;
    @SubscribeEvent public static void tick(ClientTickEvent.Post e)throws Exception{
        String root=System.getProperty("slavicmyths.seaqa");if(root==null)return;
        var mc=Minecraft.getInstance();var dir=Path.of(root);
        mc.options.pauseOnLostFocus=false;mc.options.renderDistance().set(3);mc.options.framerateLimit().set(20);
        if(joined&&mc.screen instanceof DisconnectedScreen){System.out.println("SEA_CLIENT_DISCONNECTED stage="+last+" screen="+mc.screen.getTitle().getString());mc.options.keyUp.setDown(false);mc.stop();return;}
        if(joined&&Files.isRegularFile(dir.resolve(Files.exists(dir.resolve("restart-mode"))?"restart-result.txt":"initial-result.txt"))){mc.options.keyUp.setDown(false);mc.stop();return;}
        if(mc.player==null||mc.level==null||mc.getSingleplayerServer()!=null)return;
        joined=true;String name=mc.getUser().getName();
        var req=dir.resolve("request.txt");if(!Files.isRegularFile(req))return;
        var a=Files.readString(req).trim().split("\\|",-1);
        if(a.length!=4)return;
        boolean captain=name.equals("QaPlayerA"),forward=a[3].equals("forward")&&captain;
        mc.options.keyUp.setDown(forward);
        var entity=mc.level.getEntity(Integer.parseInt(a[1]));
        if(!(entity instanceof FirstShipEntity ship)||!ship.getUUID().equals(UUID.fromString(a[2])))return;
        if(!captain&&++traceTicks%10==0){var local=FirstShipHull.toLocal(mc.player.getX(),mc.player.getZ(),ship.getX(),ship.getZ(),ship.shipYaw());System.out.println("SEA_CLIENT_POSE stage="+a[0]+" world="+mc.player.position()+" local="+local+" relativeY="+(mc.player.getY()-ship.getY())+" ship="+ship.position()+" frame="+ship.clientPoseFrame()+" moving="+ship.isMoving()+" onGround="+mc.player.onGround()+" speed="+ship.visualMotionSpeed());}
        if(last.equals(a[0]))return;
        if(a[3].equals("deny")&&!captain)PacketDistributor.sendToServer(new FirstShipNetwork.Command(ship.getId(),FirstShipNetwork.FORWARD));
        if(forward){if(mc.player.getVehicle()!=ship)return;if(++activeTicks<60)return;}
        String row=a[0]+"|"+mc.player.getUUID()+"|"+ship.getUUID()+"|"+a[3]+"|"+(mc.player.getVehicle()==ship);
        Path out=dir.resolve("ack-"+a[0]+"-"+name+".txt"),tmp=dir.resolve("ack-"+a[0]+"-"+name+".tmp");
        Files.writeString(tmp,row);Files.move(tmp,out,StandardCopyOption.REPLACE_EXISTING);last=a[0];activeTicks=0;
        System.out.println("SEA_CLIENT "+row);
    }
}
