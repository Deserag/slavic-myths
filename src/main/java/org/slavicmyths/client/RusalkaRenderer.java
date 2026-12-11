package org.slavicmyths.client;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.resources.ResourceLocation;
import org.slavicmyths.entity.creatures.water.RusalkaEntity;
public final class RusalkaRenderer extends MobRenderer<RusalkaEntity,RusalkaModel> {
 private static final ResourceLocation TEXTURE=ResourceLocation.fromNamespaceAndPath("slavicmyths","textures/entity/rusalka.png");
 public RusalkaRenderer(EntityRendererProvider.Context context){this(context,false);}
 public RusalkaRenderer(EntityRendererProvider.Context context,boolean mor){super(context,new RusalkaModel(mor),.35F);}
 public ResourceLocation getTextureLocation(RusalkaEntity entity){if(entity instanceof org.slavicmyths.entity.creatures.water.MorRusalkaEntity infected)return ResourceLocation.fromNamespaceAndPath("slavicmyths","textures/entity/mor/mor_rusalka_"+infected.morph().ordinal()+".png");return TEXTURE;}
}
