package org.slavicmyths.client;

import org.slavicmyths.entity.boss.serpent.gorynych.BreathCloud;
import org.slavicmyths.entity.boss.serpent.gorynych.BreathShot;

import org.slavicmyths.gorynych.*;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.world.entity.Entity;
import com.mojang.blaze3d.vertex.*;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.api.distmarker.Dist;
public final class GorynychClient {
 @SubscribeEvent public static void renderers(net.neoforged.neoforge.client.event.EntityRenderersEvent.RegisterRenderers e){e.registerEntityRenderer(GorynychContent.BOSS.get(),GorynychRenderer::new);e.registerEntityRenderer(GorynychContent.CLOUD.get(),Effects::new);e.registerEntityRenderer(GorynychContent.SHOT.get(),Effects::new);}
 @SubscribeEvent public static void extensions(net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent e){e.registerItem(new DragonArmor(),GorynychContent.ARMOR.values().stream().map(h->h.get()).toArray(net.minecraft.world.item.Item[]::new));}
 @SubscribeEvent public static void setup(net.neoforged.fml.event.lifecycle.FMLClientSetupEvent e){e.enqueueWork(()->{for(String name:new String[]{"serpent_crossbow","three_breath_crossbow"}){var item=GorynychContent.item(name);net.minecraft.client.renderer.item.ItemProperties.register(item,net.minecraft.resources.ResourceLocation.withDefaultNamespace("pulling"),(s,w,l,seed)->l!=null&&l.isUsingItem()&&l.getUseItem()==s&&!net.minecraft.world.item.CrossbowItem.isCharged(s)?1:0);net.minecraft.client.renderer.item.ItemProperties.register(item,net.minecraft.resources.ResourceLocation.withDefaultNamespace("pull"),(s,w,l,seed)->l==null||!l.isUsingItem()||l.getUseItem()!=s||net.minecraft.world.item.CrossbowItem.isCharged(s)?0:net.minecraft.util.Mth.clamp((float)(s.getUseDuration(l)-l.getUseItemRemainingTicks())/Math.max(1,net.minecraft.world.item.CrossbowItem.getChargeDuration(s,l)),0,1));net.minecraft.client.renderer.item.ItemProperties.register(item,net.minecraft.resources.ResourceLocation.withDefaultNamespace("charged"),(s,w,l,seed)->net.minecraft.world.item.CrossbowItem.isCharged(s)?1:0);net.minecraft.client.renderer.item.ItemProperties.register(item,net.minecraft.resources.ResourceLocation.withDefaultNamespace("firework"),(s,w,l,seed)->s.getOrDefault(net.minecraft.core.component.DataComponents.CHARGED_PROJECTILES,net.minecraft.world.item.component.ChargedProjectiles.EMPTY).contains(net.minecraft.world.item.Items.FIREWORK_ROCKET)?1:0);}});}
 public static final class Effects<T extends Entity> extends EntityRenderer<T>{public Effects(EntityRendererProvider.Context c){super(c);}@Override public net.minecraft.resources.ResourceLocation getTextureLocation(T e){return GorynychContent.id("textures/entity/gorynych_effect.png");}@Override public void render(T e,float yaw,float partial,PoseStack pose,MultiBufferSource buffers,int light){int type=e instanceof BreathCloud c?c.type():e instanceof BreathShot s?s.type():0;var out=buffers.getBuffer(RenderType.entityTranslucent(getTextureLocation(e)));int color=type==0?0x557721CC:type==1?0x66F26518:0x558FCBE5;if(e instanceof BreathCloud){for(int i=0;i<12;i++){double a=i*Math.PI/6+e.tickCount*.02;GuardianClient.cube(pose,out,Math.cos(a)*2.7-.2,.08+Math.sin(a*2)*.08,Math.sin(a)*2.7-.2,.4,type==2?.7:.18,.4,color);}}else GuardianClient.cube(pose,out,-.3,0,-.3,.6,.6,.6,color);super.render(e,yaw,partial,pose,buffers,light);}}
 private GorynychClient(){}
}
