package org.slavicmyths.client;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.resources.ResourceLocation;
import org.slavicmyths.entity.creatures.spirits.PoludnitsaEntity;
public final class PoludnitsaRenderer extends MobRenderer<PoludnitsaEntity,PoludnitsaModel> {
 private final PoludnitsaModel normal=new PoludnitsaModel(),blighted=new PoludnitsaModel(true);
 @Override public void render(PoludnitsaEntity e,float yaw,float partial,com.mojang.blaze3d.vertex.PoseStack p,net.minecraft.client.renderer.MultiBufferSource out,int light){model=MorVisual.shown(e)?blighted:normal;super.render(e,yaw,partial,p,out,light);}

 public PoludnitsaRenderer(net.minecraft.client.renderer.entity.EntityRendererProvider.Context m){super(m,new PoludnitsaModel(),.4F);}
 @Override public ResourceLocation getTextureLocation(PoludnitsaEntity e){if(MorVisual.shown(e))return MorVisual.texture(e,"poludnitsa");return ResourceLocation.fromNamespaceAndPath("slavicmyths","textures/entity/"+(e.form()>10?"poludnitsa_revealed.png":"poludnitsa.png"));}
 @Override protected void scale(PoludnitsaEntity e,com.mojang.blaze3d.vertex.PoseStack p,float partial){shadowRadius=.3F+.08F*e.form()/20F;}
}
