package org.slavicmyths.verify;
import java.nio.file.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.DisconnectedScreen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.component.CustomData;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.slavicmyths.combat.WeaponInputNetwork;

@EventBusSubscriber(modid="slavicmyths",value=Dist.CLIENT)
public final class SkillClientQa {
    private static String last="";
    private static boolean joined;
    @SubscribeEvent public static void tick(ClientTickEvent.Post e)throws Exception{
        String root=System.getProperty("slavicmyths.mpskills");if(root==null)return;
        var mc=Minecraft.getInstance();var dir=Path.of(root);
        mc.options.pauseOnLostFocus=false;mc.options.framerateLimit().set(20);mc.options.renderDistance().set(2);
        if(joined&&mc.screen instanceof DisconnectedScreen){mc.stop();return;}
        if(mc.player==null||mc.level==null||mc.getSingleplayerServer()!=null)return;
        joined=true;
        var req=dir.resolve("request.txt");if(!Files.isRegularFile(req))return;
        var a=Files.readString(req).trim().split("\\|",-1);
        if(a.length!=6||last.equals(a[0])||!mc.getUser().getName().equals(a[1]))return;
        var stack=mc.player.getMainHandItem();
        if(!BuiltInRegistries.ITEM.getKey(stack.getItem()).toString().equals(a[3]))return;
        if(mc.player.isShiftKeyDown()||Boolean.parseBoolean(a[4])!=(mc.screen instanceof AbstractContainerScreen<?>))return;
        long mirror=stack.getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag().getLong(a[5]);
        int action=Integer.parseInt(a[2]);
        if(action!=-100)PacketDistributor.sendToServer(new WeaponInputNetwork.Input(action));
        var peer=mc.level.players().stream().filter(p->!p.getUUID().equals(mc.player.getUUID())).findFirst().orElse(null);
        String row=a[0]+"|"+mc.player.getUUID()+"|"+mirror+"|"+(peer==null?"none":peer.getUUID());
        Path out=dir.resolve("ack-"+a[0]+".txt"),tmp=dir.resolve("ack-"+a[0]+".tmp");
        Files.writeString(tmp,row);Files.move(tmp,out,StandardCopyOption.REPLACE_EXISTING);last=a[0];
        System.out.println("MP_SKILL_CLIENT "+row+" action="+action);
    }
}
