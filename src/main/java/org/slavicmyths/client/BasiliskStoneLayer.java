package org.slavicmyths.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import org.slavicmyths.registry.ModEffects;

/** Server effect amplifier is the replicated visual stage; never read unsynced player NBT. */
public final class BasiliskStoneLayer extends RenderLayer<AbstractClientPlayer,PlayerModel<AbstractClientPlayer>> {
 private static final ResourceLocation STONE=ResourceLocation.withDefaultNamespace("textures/block/stone.png");
 private final PlayerModel<AbstractClientPlayer> shell;
 private BasiliskStoneLayer(PlayerRenderer r,boolean slim){
  super(r);shell=new PlayerModel<>(LayerDefinition.create(PlayerModel.createMesh(new CubeDeformation(.14F),slim),64,64).bakeRoot(),slim);
 }
 public static void layers(EntityRenderersEvent.AddLayers e){
  for(PlayerSkin.Model skin:e.getSkins()){PlayerRenderer r=e.getSkin(skin);if(r!=null)r.addLayer(new BasiliskStoneLayer(r,skin==PlayerSkin.Model.SLIM));}
 }
 @Override public void render(PoseStack pose,MultiBufferSource buffers,int light,AbstractClientPlayer player,float swing,float amount,float partial,float age,float yaw,float pitch){
  if(player.isInvisible())return;
  var effect=player.getEffect(ModEffects.BASILISK_STONE);if(effect==null)return;int stage=effect.getAmplifier();
  getParentModel().copyPropertiesTo(shell);
  var out=buffers.getBuffer(RenderType.entityCutoutNoCull(STONE));int overlay=OverlayTexture.NO_OVERLAY,color=0xffbebeb9;
  shell.leftLeg.render(pose,out,light,overlay,color);shell.rightLeg.render(pose,out,light,overlay,color);
  if(stage>=1)shell.body.render(pose,out,light,overlay,color);
  if(stage>=2){shell.leftArm.render(pose,out,light,overlay,color);shell.rightArm.render(pose,out,light,overlay,color);}
  if(stage>=3)shell.head.render(pose,out,light,overlay,color);
 }
}
