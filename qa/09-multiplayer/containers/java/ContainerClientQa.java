package org.slavicmyths.verify;
import java.nio.file.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.DisconnectedScreen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.ChestMenu;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import org.slavicmyths.hunt.PouchMenu;
import org.slavicmyths.travel.KotomkaMenu;

@EventBusSubscriber(modid="slavicmyths",value=Dist.CLIENT)
public final class ContainerClientQa {
    private static String last="";
    private static boolean joined;
    @SubscribeEvent public static void tick(ClientTickEvent.Post e)throws Exception{
        String root=System.getProperty("slavicmyths.mpcontainers");if(root==null)return;
        var mc=Minecraft.getInstance();var dir=Path.of(root);
        mc.options.pauseOnLostFocus=false;mc.options.framerateLimit().set(20);mc.options.renderDistance().set(2);
        if(joined&&mc.screen instanceof DisconnectedScreen){mc.stop();return;}
        if(mc.player==null||mc.level==null||mc.gameMode==null||mc.getSingleplayerServer()!=null)return;
        joined=true;String name=mc.getUser().getName();
        if(name.equals("QaPlayerA")&&Files.exists(dir.resolve("disconnect-a"))){mc.stop();return;}
        var req=dir.resolve("request.txt");if(!Files.isRegularFile(req))return;
        var a=Files.readString(req).trim().split("\\|",-1);
        if(a.length!=7||last.equals(a[0])||!(a[1].equals(name)||a[1].equals("both")))return;
        var menu=mc.player.containerMenu;
        boolean pouch=menu instanceof PouchMenu,chest=menu instanceof ChestMenu,kotomka=menu instanceof KotomkaMenu;
        if(!(mc.screen instanceof AbstractContainerScreen<?>)||!(a[2].equals("pouch")?pouch:a[2].equals("kotomka")?kotomka:chest))return;
        int id=Integer.parseInt(name.equals("QaPlayerA")?a[3]:a[4]);
        if(menu.containerId!=id)return;
        String action=a[5];int slot=Integer.parseInt(a[6]);
        if(action.equals("close"))mc.player.closeContainer();
        else if(action.equals("quick"))mc.gameMode.handleInventoryMouseClick(id,slot,0,ClickType.QUICK_MOVE,mc.player);
        else if(action.equals("swap"))mc.gameMode.handleInventoryMouseClick(id,slot,0,ClickType.SWAP,mc.player);
        else if(action.equals("swap_offhand"))mc.gameMode.handleInventoryMouseClick(id,slot,40,ClickType.SWAP,mc.player);
        else if(!action.equals("observe"))throw new IllegalStateException("unknown action "+action);
        String row=a[0]+"|"+mc.player.getUUID()+"|"+id+"|"+action+"|"+slot;
        Path out=dir.resolve("ack-"+a[0]+"-"+name+".txt"),tmp=dir.resolve("ack-"+a[0]+"-"+name+".tmp");
        Files.writeString(tmp,row);Files.move(tmp,out,StandardCopyOption.REPLACE_EXISTING);last=a[0];
        System.out.println("MP_CONTAINER_CLIENT "+row);
    }
}
