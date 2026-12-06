package org.slavicmyths.client;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.EntityHitResult;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.slavicmyths.entity.boss.badlands.network.BasiliskNetwork;
import org.slavicmyths.registry.ModEffects;

@EventBusSubscriber(modid="slavicmyths",value=Dist.CLIENT)
public final class BasiliskRescueClient {
 @SubscribeEvent public static void tick(ClientTickEvent.Post event){
  var mc=Minecraft.getInstance();
  if(mc.player==null||mc.screen!=null||mc.player.tickCount%4!=0||!mc.options.keyUse.isDown())return;
  if(mc.hitResult instanceof EntityHitResult hit&&hit.getEntity() instanceof Player p&&p!=mc.player){
   var effect=p.getEffect(ModEffects.BASILISK_STONE);
   if(effect!=null&&effect.getAmplifier()>=3)PacketDistributor.sendToServer(new BasiliskNetwork.Rescue(p.getId()));
  }
 }
 private BasiliskRescueClient(){}
}
