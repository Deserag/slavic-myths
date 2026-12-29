package org.slavicmyths.client;

import org.slavicmyths.entity.boss.winter.morozko.IceDouble;

import net.minecraft.client.*;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.*;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.*;
import net.neoforged.neoforge.network.PacketDistributor;
import org.slavicmyths.morozko.*;
@EventBusSubscriber(modid="slavicmyths",value=Dist.CLIENT)
public final class FrostClient {
 public static final KeyMapping MIRROR=new KeyMapping("key.slavicmyths.frost_mirror",77,"key.categories.slavicmyths.frost");
 public static final KeyMapping ROYAL_SWARM=new KeyMapping("key.slavicmyths.royal_swarm",78,"key.categories.slavicmyths.frost");
 public static final KeyMapping SHADOW=new KeyMapping("key.slavicmyths.elusive_shadow",org.lwjgl.glfw.GLFW.GLFW_KEY_UNKNOWN,"key.categories.slavicmyths.frost");
 public static final KeyMapping MOUNTAIN_HEART=new KeyMapping("key.slavicmyths.unbreakable_mountain_heart",org.lwjgl.glfw.GLFW.GLFW_KEY_UNKNOWN,"key.categories.slavicmyths.frost");
 private static CompoundTag view=new CompoundTag();private static long received;private static boolean streamed;private static int heartbeat;
 private static void send(int a){PacketDistributor.sendToServer(new FrostNetwork.Action(a));}
 @SubscribeEvent public static void streamSound(FrostNetwork.StreamReceived e){Minecraft.getInstance().getSoundManager().play(new FrostStreamSound(e.entity));}
 @SubscribeEvent public static void receive(FrostNetwork.Received e){view=e.view.tag().copy();var mc=Minecraft.getInstance();received=mc.level==null?0:mc.level.getGameTime();}
 @SubscribeEvent public static void tick(ClientTickEvent.Post e){var mc=Minecraft.getInstance();
  if(mc.player==null||!mc.player.isAlive()){if(!view.isEmpty())view=new CompoundTag();received=0;streamed=false;return;}
  if(mc.level!=null&&mc.level.getGameTime()-received>30)view.remove("Cold");
  boolean staff=mc.player!=null&&mc.player.getMainHandItem().is(FrostContent.STAFF.get());while(MIRROR.consumeClick())if(mc.player!=null&&mc.screen==null)send(3);while(ROYAL_SWARM.consumeClick())if(mc.player!=null&&mc.screen==null)send(6);while(SHADOW.consumeClick())if(mc.player!=null&&mc.screen==null)send(7);while(MOUNTAIN_HEART.consumeClick())if(mc.player!=null&&mc.screen==null)send(8);boolean stream=mc.player!=null&&mc.player.isUsingItem()&&mc.player.getUseItem().is(FrostContent.STAFF.get())&&mc.screen==null&&mc.options.keyUse.isDown();if(stream&&++heartbeat%3==0)send(4);if(streamed&&!stream)send(5);streamed=stream;}

 @SubscribeEvent public static void tooltip(net.neoforged.neoforge.event.entity.player.ItemTooltipEvent e){if(e.getItemStack().is(FrostContent.STAFF.get()))e.getToolTip().add(FrostContent.text("bindings",net.minecraft.network.chat.Component.literal("Shift + ЛКМ"),net.minecraft.network.chat.Component.literal("Shift + ПКМ")));}
 @SubscribeEvent public static void hud(RenderGuiEvent.Post e){var mc=Minecraft.getInstance();if(mc.player==null||mc.level==null||mc.screen!=null||mc.options.hideGui)return;var g=e.getGuiGraphics();int w=g.guiWidth(),h=g.guiHeight(),x=12,y=h-85;double cold=view.getDouble("Cold");long now=view.getLong("Now")+Math.max(0,mc.level.getGameTime()-received);if(cold>0){g.fill(x,y,x+102,y+14,0xAA142F4F);g.fill(x+1,y+11,x+1+(int)cold,y+13,0xFFC0EDFF);g.drawString(mc.font,FrostContent.text("cold",(int)cold),x+3,y+1,0xD4EFFF,false);int tier=FrostRules.tier(cold);if(tier>0){int color=((12+tier*7)<<24)|0xAEE8FF;g.fill(0,0,w,3,color);g.fill(0,0,3,h-60,color);g.fill(w-3,0,w,h-60,color);}}
 if(view.getBoolean("MirrorEquipped")&&!org.slavicmyths.content.accessories.FolkAccessoryItem.equipped(mc.player,FrostContent.MIRROR.get()).isEmpty()){g.renderItem(new ItemStack(FrostContent.MIRROR.get()),x,y-66);g.drawString(mc.font,FrostContent.text("mirror_cd",seconds(view.getLong("MirrorReady"),now)),x+20,y-62,0xBCE5FF,false);}}
 private static net.minecraft.network.chat.Component cooldown(long ready,long now){return ready>now?FrostContent.text("ability_cooldown",seconds(ready,now)):FrostContent.text("ability_ready");}

 private static long seconds(long until,long now){return Math.max(0,(until-now+19)/20);}
 @SubscribeEvent public static void logout(ClientPlayerNetworkEvent.LoggingOut e){view=new CompoundTag();received=0;streamed=false;}
  public static final class Registration {
  @SubscribeEvent public static void keys(RegisterKeyMappingsEvent e){e.register(MIRROR);e.register(ROYAL_SWARM);e.register(SHADOW);e.register(MOUNTAIN_HEART);}
  @SuppressWarnings("unchecked") @SubscribeEvent public static void renderers(EntityRenderersEvent.RegisterRenderers e){e.registerEntityRenderer(FrostContent.BOSS.get(),MorozkoRenderer::new);e.registerEntityRenderer(FrostContent.DOUBLE.get(),c->(EntityRenderer<IceDouble>)(Object)new MorozkoRenderer(c));e.registerEntityRenderer(FrostContent.MIRROR_ENTITY.get(),PlayerDoubleRenderer::new);e.registerEntityRenderer(FrostContent.SHARD.get(),FrostGeometryRenderer::new);e.registerEntityRenderer(FrostContent.HAZARD.get(),FrostGeometryRenderer::new);}
  @SubscribeEvent public static void models(ModelEvent.RegisterAdditional e){for(String name:new String[]{"morozko_staff","heart_of_eternal_cold"})for(String suffix:new String[]{"_icon","_held"})e.register(net.minecraft.client.resources.model.ModelResourceLocation.standalone(FrostContent.id("item/"+name+suffix)));}
  @SubscribeEvent public static void extension(net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent e){e.registerItem(new net.neoforged.neoforge.client.extensions.common.IClientItemExtensions(){private final Quest185ItemRenderer renderer=new Quest185ItemRenderer();@Override public net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer getCustomRenderer(){return renderer;}},FrostContent.STAFF.get(),FrostContent.HEART.get());}
 }
 public static long skillRemaining(String key){var mc=Minecraft.getInstance();if(mc.level==null)return 0;return Math.max(0,view.getLong(key)-(view.getLong("Now")+Math.max(0,mc.level.getGameTime()-received)));}
 private FrostClient(){}
}
