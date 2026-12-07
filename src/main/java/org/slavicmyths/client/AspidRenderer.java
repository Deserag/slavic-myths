package org.slavicmyths.client;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.resources.ResourceLocation;
import org.slavicmyths.entity.boss.badlands.Aspid;
public final class AspidRenderer extends MobRenderer<Aspid,AspidModel>{
    private static final ResourceLocation TEXTURE=ResourceLocation.fromNamespaceAndPath("slavicmyths","textures/entity/badlands/aspid.png");
    public AspidRenderer(EntityRendererProvider.Context c){super(c,new AspidModel(),1.5F);}
    @Override public ResourceLocation getTextureLocation(Aspid e){return TEXTURE;}
}
