package org.slavicmyths.client;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.resources.ResourceLocation;
import org.slavicmyths.entity.boss.end.academy.ArchiveBook;
public final class ArchiveBookRenderer extends EntityRenderer<ArchiveBook>{
    private final BookwormRenderer geometry;
    public ArchiveBookRenderer(EntityRendererProvider.Context c){super(c);geometry=new BookwormRenderer(c);shadowRadius=.15F;}
    @Override public void render(ArchiveBook e,float yaw,float partial,PoseStack pose,MultiBufferSource buffers,int light){if(!e.isInvisible())geometry.book(e,partial,pose,buffers,light);super.render(e,yaw,partial,pose,buffers,light);}
    @Override public ResourceLocation getTextureLocation(ArchiveBook e){return ResourceLocation.fromNamespaceAndPath("slavicmyths","textures/entity/academy/magister_materials.png");}
}
