package org.slavicmyths.client;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.*;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import org.slavicmyths.entity.boss.end.koschei.*;

/** Five articulated skeletal rigs; their equipment is attached to the animated hands. */
public final class KoscheiMinionRenderer extends MobRenderer<KoscheiMinion,HumanoidModel<KoscheiMinion>> {
    private static final ResourceLocation TEXTURE=ResourceLocation.withDefaultNamespace("textures/entity/skeleton/skeleton.png");
    private final HumanoidModel<KoscheiMinion>[] variants;
    private static ModelLayerLocation layer(int kind){return new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath("slavicmyths","koschei_minion_"+kind),"main");}
    @SuppressWarnings("unchecked")
    public KoscheiMinionRenderer(EntityRendererProvider.Context c){
        super(c,new HumanoidModel<>(c.bakeLayer(layer(0))),.5F);
        variants=(HumanoidModel<KoscheiMinion>[])new HumanoidModel<?>[5];
        for(int i=0;i<5;i++)variants[i]=new HumanoidModel<>(c.bakeLayer(layer(i)));
        addLayer(new ItemInHandLayer<>(this,c.getItemInHandRenderer()));
    }
    private static void box(PartDefinition p,String name,int u,int v,float x,float y,float z,float w,float h,float d){
        p.addOrReplaceChild(name,CubeListBuilder.create().texOffs(u,v).addBox(x,y,z,w,h,d),PartPose.ZERO);
    }
    private static LayerDefinition geometry(int k){
        MeshDefinition mesh=HumanoidModel.createMesh(CubeDeformation.NONE,0);
        PartDefinition root=mesh.getRoot();
        PartDefinition head=root.addOrReplaceChild("head",CubeListBuilder.create().texOffs(0,0).addBox(-4,-8,-4,8,7,8).texOffs(0,0).addBox(-3,-1,-3,6,1,6),PartPose.ZERO);
        root.addOrReplaceChild("hat",CubeListBuilder.create(),PartPose.ZERO);
        PartDefinition body=root.addOrReplaceChild("body",CubeListBuilder.create().texOffs(16,16).addBox(-1,0,-1,2,12,2).texOffs(16,16).addBox(-3,9,-2,6,3,4),PartPose.ZERO);
        for(int j=0;j<4;j++)box(body,"rib"+j,16,16,-3.5F,1+j*2,-2.5F,7,1,5);
        for(int s:new int[]{-1,1}){
            String side=s<0?"right":"left";
            PartDefinition arm=root.addOrReplaceChild(side+"_arm",CubeListBuilder.create().texOffs(40,16).addBox(-1,-2,-1,2,12,2),PartPose.offset(s*5,2,0));
            box(arm,"joint",40,16,-1.5F,3,-1.5F,3,2,3);
            box(arm,"fist",40,16,-1.5F,8,-1.5F,3,2,3);
            PartDefinition leg=root.addOrReplaceChild(side+"_leg",CubeListBuilder.create().texOffs(0,16).addBox(-1,0,-1,2,12,2),PartPose.offset(s*1.9F,12,0));
            box(leg,"knee",0,16,-1.5F,5,-1.5F,3,2,3);
            box(leg,"foot",0,16,-1.5F,10,-2.5F,3,2,4);
            if(k==1||k==3){
                box(arm,"pauldron",40,16,-2.5F,-2,-2.5F,5,4,5);
                box(leg,"greave",0,16,-2,7,-2,4,4,4);
            }
            if(k==2)box(arm,"bracer",40,16,-2,6,-2,4,3,4);
            if(k==4)box(arm,"sleeve",40,16,-2,2,-2,4,6,4);
        }
        switch(k){
            case 1 -> {box(head,"brow",0,0,-5,-8,-4.5F,10,2,9);box(body,"breastplate",16,16,-4,0,-3,8,5,6);}
            case 2 -> {box(head,"crest",0,0,-1,-10,-3,2,3,6);box(body,"belt",16,16,-4,8,-2.5F,8,2,5);}
            case 3 -> {box(head,"helmet",0,0,-4.5F,-9,-4.5F,9,3,9);box(body,"plate",16,16,-4,1,-3,8,7,6);}
            case 4 -> {box(head,"hood",0,0,-5,-10,-5,10,4,10);box(body,"mantle",16,16,-5,0,-3,10,3,6);box(body,"robe",16,16,-4,7,-2.5F,8,5,5);}
            default -> {}
        }
        return LayerDefinition.create(mesh,64,32);
    }
    @Override public void render(KoscheiMinion e,float yaw,float partial,com.mojang.blaze3d.vertex.PoseStack pose,net.minecraft.client.renderer.MultiBufferSource buffers,int light){
        model=variants[Math.clamp(e.kind(),0,4)];
        super.render(e,yaw,partial,pose,buffers,light);
    }
    @Override public ResourceLocation getTextureLocation(KoscheiMinion e){return TEXTURE;}
    public static void register(EntityRenderersEvent.RegisterRenderers e){e.registerEntityRenderer(KoscheiContent.MINION.get(),KoscheiMinionRenderer::new);}
    public static void layers(EntityRenderersEvent.RegisterLayerDefinitions e){for(int i=0;i<5;i++){int k=i;e.registerLayerDefinition(layer(k),()->geometry(k));}}
}
