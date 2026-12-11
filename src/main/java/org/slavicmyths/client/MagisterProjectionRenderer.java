package org.slavicmyths.client;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.resources.ResourceLocation;
import org.slavicmyths.entity.boss.end.academy.MagisterProjection;
public final class MagisterProjectionRenderer extends EntityRenderer<MagisterProjection>{
    private final MagisterRenderer geometry;
    public MagisterProjectionRenderer(EntityRendererProvider.Context c){super(c);geometry=new MagisterRenderer(c);shadowRadius=.2F;}
    @Override public void render(MagisterProjection e,float yaw,float partial,PoseStack pose,MultiBufferSource buffers,int light){if(!e.isInvisible())geometry.projection(e,partial,pose,buffers,light);super.render(e,yaw,partial,pose,buffers,light);}
    @Override public ResourceLocation getTextureLocation(MagisterProjection e){return ResourceLocation.fromNamespaceAndPath("slavicmyths","textures/entity/academy/magister_materials.png");}
}
