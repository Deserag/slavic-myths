package org.slavicmyths.verify;
import java.nio.file.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.DisconnectedScreen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EquipmentSlot;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

@EventBusSubscriber(modid="slavicmyths",value=Dist.CLIENT)
public final class MultiplayerClientQa {
    private static int ticks;
    private static String reported="";
    private static boolean joined;
    @SubscribeEvent public static void tick(ClientTickEvent.Post e)throws Exception{
        String root=System.getProperty("slavicmyths.mpqa");if(root==null)return;
        var mc=Minecraft.getInstance();var dir=Path.of(root);
        mc.options.pauseOnLostFocus=false;mc.options.framerateLimit().set(20);mc.options.renderDistance().set(2);
        String name=mc.getUser().getName();
        if(mc.screen instanceof DisconnectedScreen&&joined){mc.stop();return;}
        if(name.equals("QaPlayerA")&&Files.exists(dir.resolve("disconnect-a"))){mc.stop();return;}
        if(mc.player==null||mc.level==null||mc.getSingleplayerServer()!=null)return;
        joined=true;if(++ticks%10!=0||!Files.exists(dir.resolve("phase.txt")))return;
        String phase=Files.readString(dir.resolve("phase.txt")).trim();
        if(phase.equals(reported)||!java.util.Set.of("initial","reconnect","restart").contains(phase))return;
        String peerName=name.equals("QaPlayerA")?"QaPlayerB":"QaPlayerA";
        var peer=mc.level.players().stream().filter(p->p.getGameProfile().getName().equals(peerName)).findFirst().orElse(null);
        if(peer==null||peer.getUUID().equals(mc.player.getUUID()))return;
        String own=BuiltInRegistries.ITEM.getKey(mc.player.getMainHandItem().getItem()).toString();
        String other=BuiltInRegistries.ITEM.getKey(peer.getMainHandItem().getItem()).toString();
        String helm=BuiltInRegistries.ITEM.getKey(mc.player.getItemBySlot(EquipmentSlot.HEAD).getItem()).toString();
        String expected=name.equals("QaPlayerA")?"slavicmyths:silver_sword":"slavicmyths:iron_spear";
        String expectedOther=name.equals("QaPlayerA")?"slavicmyths:iron_spear":"slavicmyths:silver_sword";
        if(!own.equals(expected)||!other.equals(expectedOther)||!helm.equals("slavicmyths:end_lord_helmet"))return;
        String row=mc.player.getUUID()+"|"+peer.getUUID()+"|"+own+"|"+other+"|"+helm;
        Path out=dir.resolve(phase+"-"+name+".txt"),tmp=dir.resolve(phase+"-"+name+".tmp");
        Files.writeString(tmp,row);Files.move(tmp,out,StandardCopyOption.REPLACE_EXISTING);
        reported=phase;System.out.println("MP_CLIENT_RECEIPT "+phase+" "+name+" "+row);
    }
}
