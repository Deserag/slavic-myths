package org.slavicmyths.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.DrownedModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.renderer.entity.layers.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.Drowned;
import net.minecraft.world.entity.monster.Zombie;
import org.slavicmyths.marine.forbiddencity.MorDrownedSkeleton;

/** Native vanilla rigs, separate corrupted base and outer textures. */
public final class MorCityGuardRenderers {
    private static ResourceLocation texture(String name){return ResourceLocation.fromNamespaceAndPath("slavicmyths","textures/entity/mor/"+name+".png");}
    public static final class DrownedGuard extends DrownedRenderer {
        public DrownedGuard(EntityRendererProvider.Context context){
            super(context);
            layers.removeIf(layer->layer instanceof DrownedOuterLayer<?>);
            addLayer(new RenderLayer<Drowned,DrownedModel<Drowned>>(this){
                private final DrownedModel<Drowned> outer=new DrownedModel<>(context.bakeLayer(ModelLayers.DROWNED_OUTER_LAYER));
                @Override public void render(PoseStack pose,MultiBufferSource out,int light,Drowned mob,float limb,float amount,float partial,float age,float yaw,float pitch){
                    coloredCutoutModelCopyLayerRender(getParentModel(),outer,texture("drowned_guard_outer"),pose,out,light,mob,limb,amount,age,yaw,pitch,partial,0xffffffff);
                }
            });
        }
        @Override public ResourceLocation getTextureLocation(Zombie mob){return texture("drowned_guard");}
    }
    public static final class SkeletonGuard extends SkeletonRenderer<MorDrownedSkeleton>{
        public SkeletonGuard(EntityRendererProvider.Context context){super(context);}
        @Override public ResourceLocation getTextureLocation(MorDrownedSkeleton mob){return texture("drowned_skeleton_guard");}
    }
    private MorCityGuardRenderers(){}
}
