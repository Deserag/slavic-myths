package org.slavicmyths.client;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.MultiBufferSource;
import com.mojang.blaze3d.vertex.PoseStack;
import org.slavicmyths.client.fauna.NetherFaunaRenderer;
import org.slavicmyths.client.fauna.NetherFaunaModel.Species;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.Zombie;
import org.slavicmyths.entity.boss.nether.ritual.NetherRetainer;
/** Separate authored shadow/armored retainer atlases; never the default green zombie skin. */
public final class NetherRetainerRenderer extends ZombieRenderer {
 private final NetherFaunaRenderer<NetherRetainer> fauna;
 public NetherRetainerRenderer(EntityRendererProvider.Context context){super(context);fauna=new NetherFaunaRenderer<>(context,Species.RETAINER);}
 private static boolean equipped(Zombie e){if(!e.getMainHandItem().isEmpty()||!e.getOffhandItem().isEmpty())return true;for(var item:e.getArmorSlots())if(!item.isEmpty())return true;return false;}
 @Override public void render(Zombie e,float yaw,float partial,PoseStack pose,MultiBufferSource buffers,int light){
  // Ordinary owner-bound summons have no equipment. Preserve vanilla equipment layers for command-equipped summons.
  if(e instanceof NetherRetainer r&&!equipped(e)&&!e.isBaby())fauna.render(r,yaw,partial,pose,buffers,light);else super.render(e,yaw,partial,pose,buffers,light);
 }
 @Override public ResourceLocation getTextureLocation(Zombie entity){return ResourceLocation.fromNamespaceAndPath("slavicmyths","textures/entity/"+(entity instanceof NetherRetainer retainer&&retainer.shadow()?"morova_shadow":"trizna_retainer")+".png");}
 @Override protected RenderType getRenderType(Zombie entity,boolean visible,boolean translucent,boolean glowing){return RenderType.entityTranslucent(getTextureLocation(entity));}
}
