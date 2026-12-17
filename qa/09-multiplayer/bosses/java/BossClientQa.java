package org.slavicmyths.verify;

import java.nio.file.*;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.DisconnectedScreen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import org.slavicmyths.entity.boss.end.academy.Magister;
import org.slavicmyths.entity.boss.end.koschei.Koschei;

@EventBusSubscriber(modid="slavicmyths",value=Dist.CLIENT)
public final class BossClientQa {
    private static String last="";
    private static boolean joined;
    private static int waitTicks;
    private static void waiting(String stage,String reason){if(++waitTicks%100==0)System.out.println("MP_BOSS_WAIT stage="+stage+" reason="+reason);}
    @SubscribeEvent public static void tick(ClientTickEvent.Post e)throws Exception{
        String root=System.getProperty("slavicmyths.mpbosses");if(root==null)return;
        var mc=Minecraft.getInstance();var dir=Path.of(root);
        mc.options.pauseOnLostFocus=false;mc.options.framerateLimit().set(20);mc.options.renderDistance().set(2);
        if(joined&&mc.screen instanceof DisconnectedScreen){mc.stop();return;}
        if(mc.player==null||mc.level==null||mc.gameMode==null||mc.getSingleplayerServer()!=null)return;
        joined=true;
        var req=dir.resolve("request.txt");if(!Files.isRegularFile(req))return;
        var a=Files.readString(req).trim().split("\\|",-1);
        String name=mc.getUser().getName();
        if(a.length!=6||last.equals(a[0])||!(a[1].equals(name)||a[1].equals("both")))return;
        var peer=mc.level.players().stream().filter(p->!p.getUUID().equals(mc.player.getUUID())).findFirst().orElse(null);
        if(peer==null){waiting(a[0],"peer absent");return;}
        var entity=mc.level.getEntity(Integer.parseInt(a[2]));
        if(!(entity instanceof LivingEntity boss)||!boss.getUUID().equals(UUID.fromString(a[3]))||!boss.isAlive()){waiting(a[0],"expected id="+a[2]+" uuid="+a[3]+" actual="+(entity==null?"null":entity.getType()+" uuid="+entity.getUUID()+" alive="+entity.isAlive()+" pos="+entity.position())+" player="+mc.player.position()+" dimension="+mc.level.dimension().location()+" nearby="+mc.level.getEntitiesOfClass(Magister.class,mc.player.getBoundingBox().inflate(32)).stream().map(m->m.getId()+"/"+m.getUUID()+"/"+m.getHealth()+"/"+m.position()).toList());return;}
        int phase=boss instanceof Magister m?m.phase():boss instanceof Koschei k?k.phase():-1;
        if(phase!=Integer.parseInt(a[4])){waiting(a[0],"phase="+phase+" expected="+a[4]);return;}
        String item=BuiltInRegistries.ITEM.getKey(mc.player.getMainHandItem().getItem()).toString();
        if(!a[5].equals("observe")){
            if(!item.equals(a[5])||mc.player.distanceTo(boss)>3||mc.player.getAttackStrengthScale(0)<.99F){waiting(a[0],"item="+item+" distance="+mc.player.distanceTo(boss)+" cooldown="+mc.player.getAttackStrengthScale(0));return;}
            mc.gameMode.attack(mc.player,boss);mc.player.swing(InteractionHand.MAIN_HAND);
        }
        String row=a[0]+"|"+mc.player.getUUID()+"|"+peer.getUUID()+"|"+boss.getUUID()+"|"+phase+"|"+a[5];
        Path out=dir.resolve("ack-"+a[0]+"-"+name+".txt"),tmp=dir.resolve("ack-"+a[0]+"-"+name+".tmp");
        Files.writeString(tmp,row);Files.move(tmp,out,StandardCopyOption.REPLACE_EXISTING);last=a[0];waitTicks=0;
        System.out.println("MP_BOSS_CLIENT "+row);
    }
}
