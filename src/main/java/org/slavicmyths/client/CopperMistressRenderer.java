package org.slavicmyths.client;

import org.slavicmyths.entity.boss.badlands.kingdom.CopperMistress;
import org.slavicmyths.entity.boss.badlands.kingdom.CopperTrialGolem;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.IronGolemModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.resources.ResourceLocation;
import org.slavicmyths.badlands.kingdom.*;
public final class CopperMistressRenderer extends MobRenderer<CopperMistress,CopperMistressModel>{
    private static final ResourceLocation TEXTURE=ResourceLocation.fromNamespaceAndPath("slavicmyths","textures/entity/badlands/copper_mistress.png");
    public CopperMistressRenderer(EntityRendererProvider.Context c){super(c,new CopperMistressModel(),.65F);}
    @Override public ResourceLocation getTextureLocation(CopperMistress e){return TEXTURE;}
    public static final class Golem extends MobRenderer<CopperTrialGolem,IronGolemModel<CopperTrialGolem>>{
        private static final ResourceLocation SKIN=ResourceLocation.fromNamespaceAndPath("slavicmyths","textures/entity/malachite_guard.png");
        public Golem(EntityRendererProvider.Context c){super(c,new IronGolemModel<>(c.bakeLayer(ModelLayers.IRON_GOLEM)),.38F);}
        @Override protected void scale(CopperTrialGolem e,PoseStack pose,float partial){pose.scale(.55F,.55F,.55F);}
        @Override public ResourceLocation getTextureLocation(CopperTrialGolem e){return SKIN;}
    }
}
