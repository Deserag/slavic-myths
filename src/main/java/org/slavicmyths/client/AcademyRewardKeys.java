package org.slavicmyths.client;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;
import org.slavicmyths.combat.WeaponInputNetwork;
import org.slavicmyths.content.weapons.academy.*;
public final class AcademyRewardKeys {
 public static final KeyMapping SWITCH=new KeyMapping("key.slavicmyths.academy_switch",InputConstants.Type.KEYSYM,GLFW.GLFW_KEY_V,"key.categories.slavicmyths");
 @EventBusSubscriber(modid="slavicmyths",value=Dist.CLIENT,bus=EventBusSubscriber.Bus.MOD)
 public static final class Registration {@SubscribeEvent public static void register(RegisterKeyMappingsEvent e){e.register(SWITCH);}}
 @EventBusSubscriber(modid="slavicmyths",value=Dist.CLIENT)
 public static final class Input {@SubscribeEvent public static void tick(ClientTickEvent.Post e){
  var mc=Minecraft.getInstance();while(SWITCH.consumeClick())if(mc.player!=null&&mc.screen==null&&mc.player.isAlive()&&!mc.player.isSpectator()&&(AcademyRewards.spec(mc.player.getMainHandItem())==AcademyWeaponSpec.RING||AcademyRewards.full(mc.player)))PacketDistributor.sendToServer(new WeaponInputNetwork.Input(4));
 }}
 private AcademyRewardKeys(){}
}
