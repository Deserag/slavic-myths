package org.slavicmyths.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import org.slavicmyths.entity.creatures.underground.CaveFolkloreMob;
import org.slavicmyths.entity.creatures.underground.Skarbnik;
import org.slavicmyths.entity.boss.underground.EncounterMob;
import org.slavicmyths.underground.UndergroundMobs;

/** Three separately authored silhouettes and native action poses; no client types in common classes. */
public final class CaveFolkloreClient {
    private CaveFolkloreClient(){}
    public static void register(EntityRenderersEvent.RegisterRenderers event){
        event.registerEntityRenderer(UndergroundMobs.SHUBIN.get(),c->new Renderer<>(c,0));
        event.registerEntityRenderer(UndergroundMobs.ZLYDEN.get(),c->new Renderer<>(c,1));
        event.registerEntityRenderer(UndergroundMobs.SKARBNIK.get(),c->new Renderer<>(c,2));
    }
    private static CubeListBuilder cube(int material,float x,float y,float z,float w,float h,float d){
        return CubeListBuilder.create().texOffs(material%4*64,material/4*64).addBox(x,y,z,w,h,d);
    }
    private static PartDefinition box(PartDefinition parent,String name,int mat,float x,float y,float z,float w,float h,float d){
        return parent.addOrReplaceChild(name,cube(mat,x,y,z,w,h,d),PartPose.ZERO);
    }
    public static ModelPart mesh(int kind){
        var mesh=new MeshDefinition();var root=mesh.getRoot();
        if(kind==0){
            var body=root.addOrReplaceChild("body",cube(1,-5,-12,-3,10,12,6),PartPose.offset(0,14,0));
            box(body,"fur_collar",2,-6,-12.8F,-4,12,4,8);
            box(body,"left_coat_tail",1,-5.5F,-1,-3.5F,5,6,7);box(body,"right_coat_tail",1,.5F,-1,-3.5F,5,5,7);
            box(body,"coat_seam",10,-.45F,-9,-3.3F,.9F,10,.5F);box(body,"belt",3,-5.1F,-2,-3.6F,10.2F,1.3F,7.2F);
            box(body,"buckle",6,-1,-2.2F,-4,2,1.6F,.6F);
            box(body,"humped_pack",2,-4,-10,3.2F,8,10,5);box(body,"pack_strap",10,2,-11,-3.5F,1.2F,12,1);
            var head=body.addOrReplaceChild("head",cube(0,-3.5F,-7,-4,7,7,7),PartPose.offset(0,-12,-.4F));
            box(head,"fur_hat",2,-4.5F,-8,-4.5F,9,3,9);box(head,"hat_brim",1,-4,-5.3F,-4.8F,8,1,1);
            box(head,"nose",0,-.8F,-3.8F,-5.5F,1.6F,2,1.6F);
            box(head,"beard_center",2,-1.5F,-1.5F,-4.6F,3,4,1.5F);box(head,"beard_left",2,-3,-1.4F,-4.3F,1.5F,2.7F,1.3F);box(head,"beard_right",2,1.5F,-1.4F,-4.3F,1.5F,2.2F,1.3F);
            box(head,"eye_left",9,-2.6F,-4.1F,-4.15F,1.3F,.8F,.25F);box(head,"eye_right",9,1.3F,-4.1F,-4.15F,1.3F,.8F,.25F);
            for(int side:new int[]{-1,1}){
                var arm=body.addOrReplaceChild(side<0?"right_arm":"left_arm",cube(1,-2,0,-2,4,8,4),PartPose.offset(side*6,-10,0));
                box(arm,"fur_cuff",2,-2.3F,6.5F,-2.3F,4.6F,2,4.6F);box(arm,"hand",0,-1.7F,8.5F,-2,3.4F,3,3.5F);
                if(side<0){var pick=arm.addOrReplaceChild("pickaxe",cube(10,-.55F,4,-3.6F,1.1F,13,1.1F),PartPose.rotation(-.2F,0,.2F));box(pick,"pick_head",4,-5.5F,3.5F,-4.2F,11,1.6F,2.3F);box(pick,"pick_point",5,-6.8F,4.2F,-3.8F,1.3F,2.2F,1.5F);}
                var leg=root.addOrReplaceChild(side<0?"right_leg":"left_leg",cube(3,-1.7F,0,-1.8F,3.4F,9,3.6F),PartPose.offset(side*2.7F,15,0));
                box(leg,"boot",1,-2.1F,6,-3.2F,4.2F,3,5.2F);box(leg,"boot_band",10,-2.2F,5.8F,-2.2F,4.4F,.8F,4.4F);
            }
        }else if(kind==1){
            var body=root.addOrReplaceChild("body",cube(3,-2.1F,-6,-1.7F,4.2F,6,3.4F),PartPose.offset(0,20,0));
            box(body,"rag_left",1,-3,-1,-2.3F,2.5F,3.5F,4.6F);box(body,"rag_right",1,.5F,-1,-2.2F,2.5F,2.4F,4.4F);
            box(body,"rag_patch",2,-1.8F,-4.5F,-2,2,2,.5F);box(body,"tied_cord",10,-2.3F,-1.3F,-2,4.6F,.7F,4);
            var head=body.addOrReplaceChild("head",cube(0,-3,-7,-3.2F,6,7,5.8F),PartPose.offset(0,-6,0));
            box(head,"left_ear",0,-4.8F,-4.8F,-.8F,1.8F,2.3F,1.6F);box(head,"right_ear",0,3,-4.5F,-.7F,2.2F,1.8F,1.4F);
            box(head,"knotted_cap",1,-3.3F,-7.5F,-3.4F,6.6F,2,6.2F);box(head,"cap_knot",10,2,-8.7F,0,2,1.4F,2);
            box(head,"nose",0,-.65F,-3.4F,-4.7F,1.3F,2,1.5F);box(head,"mouth",7,-1.7F,-1.1F,-3.45F,3.4F,.6F,.4F);
            box(head,"eye_left",9,-2.3F,-4,-3.4F,1.5F,1,.35F);box(head,"eye_right",9,.8F,-4,-3.4F,1.5F,1,.35F);
            for(int side:new int[]{-1,1}){
                var arm=body.addOrReplaceChild(side<0?"right_arm":"left_arm",cube(0,-.8F,0,-.8F,1.6F,7,1.6F),PartPose.offset(side*3,-5,.1F));
                box(arm,"rag_sleeve",1,-1.1F,0,-1.1F,2.2F,2.7F,2.2F);box(arm,"long_fingers",0,-1.1F,6.6F,-1.6F,2.2F,2.2F,1.1F);
                box(arm,"finger_gap_tip",5,-.35F,8,-1.7F,.7F,1,.8F);
                var leg=root.addOrReplaceChild(side<0?"right_leg":"left_leg",cube(0,-.9F,0,-1,1.8F,4,2),PartPose.offset(side*1.5F,20,0));
                box(leg,"bare_foot",0,-1.2F,2.8F,-2,2.4F,1.2F,3.2F);
            }
        }else{
            var body=root.addOrReplaceChild("body",cube(7,-6,-13,-4.5F,12,13,9),PartPose.offset(0,15,0));
            box(body,"ore_core",8,-2,-9,-4.9F,4,5,.65F);box(body,"core_frame",6,-2.7F,-9.6F,-4.7F,5.4F,.7F,.5F);
            var l=body.addOrReplaceChild("plate_left",cube(7,-5.7F,-.3F,-.9F,5.7F,8,1.3F),PartPose.offset(6,-11,-4.2F));
            var r=body.addOrReplaceChild("plate_right",cube(7,0,-.3F,-.9F,5.7F,8,1.3F),PartPose.offset(-6,-11,-4.2F));
            box(l,"vein",6,-2.7F,-.2F,-1.05F,.5F,6.8F,.3F);box(r,"vein",6,1.5F,.4F,-1.05F,.6F,5.5F,.3F);
            box(body,"belt_stones",4,-6.3F,-1.5F,-4.8F,12.6F,1.8F,9.6F);
            var head=body.addOrReplaceChild("head",cube(7,-3.5F,-6,-3.5F,7,6,7),PartPose.offset(0,-13,0));
            box(head,"crown_ridge",8,-2.5F,-7.5F,-1,5,1.5F,3);box(head,"heavy_brow",7,-4,-5.2F,-4.2F,8,1.4F,1.2F);
            box(head,"eye_left",9,-2.6F,-3.5F,-3.7F,1.6F,.65F,.3F);box(head,"eye_right",9,1,-3.5F,-3.7F,1.6F,.65F,.3F);
            box(head,"stone_beard",7,-2,-.4F,-3.8F,4,2,1.7F);box(head,"nose",7,-.8F,-3,-4.8F,1.6F,2,1.2F);
            for(int side:new int[]{-1,1}){
                var arm=body.addOrReplaceChild(side<0?"right_arm":"left_arm",cube(7,-2,0,-2.2F,4,9,4.4F),PartPose.offset(side*7,-11,0));
                box(arm,"stone_shoulder",7,-2.8F,-1.5F,-3,5.6F,4,6);box(arm,"ore_inlay",8,-2.9F,-.6F,-3.1F,1.3F,2,1.5F);
                box(arm,"square_fist",7,-2.4F,8,-2.7F,4.8F,3.4F,5.4F);
                var leg=root.addOrReplaceChild(side<0?"right_leg":"left_leg",cube(7,-2.3F,0,-2.5F,4.6F,9,5),PartPose.offset(side*3,15,0));
                box(leg,"stone_foot",7,-2.6F,6.8F,-4,5.2F,2.2F,7);box(leg,"knee_inlay",6,-1.6F,3,-2.7F,3.2F,.6F,.5F);
            }
            box(body,"lantern_hook",4,4,-3,-5.2F,.8F,5,.8F);box(body,"lantern_case",4,3.2F,1.5F,-6.5F,2.5F,3.8F,2.5F);box(body,"lantern_glass",9,3.6F,2,-6.7F,1.7F,2.5F,.3F);
        }
        return LayerDefinition.create(mesh,256,256).bakeRoot();
    }
    public static final class Model<T extends CaveFolkloreMob> extends EntityModel<T>{
        public final ModelPart root;private final ModelPart body,head,right,left,legR,legL;private final int kind;
        public Model(int kind){this.kind=kind;root=mesh(kind);body=root.getChild("body");head=body.getChild("head");right=body.getChild("right_arm");left=body.getChild("left_arm");legR=root.getChild("right_leg");legL=root.getChild("left_leg");}
        @Override public void setupAnim(T mob,float swing,float amount,float age,float yaw,float pitch){
            root.getAllParts().forEach(ModelPart::resetPose);head.yRot=(float)Math.toRadians(Math.clamp(yaw,-60,60));head.xRot=(float)Math.toRadians(Math.clamp(pitch,-30,30));
            float walk=(float)Math.cos(swing*(kind==1?.95:.55))*amount;legR.xRot=walk*(kind==1?1.1F:.65F);legL.xRot=-legR.xRot;right.xRot=-walk*.45F;left.xRot=walk*.45F;
            body.xRot=kind==0?.17F:kind==1?.12F:.04F;body.zRot=(float)Math.sin(age*.07F)*(kind==1?.06F:.012F);
            if(kind==2){float open=mob instanceof Skarbnik s&&s.exposed()?1:0;body.getChild("plate_left").yRot=-open*.9F;body.getChild("plate_right").yRot=open*.9F;}
            float t=mob.age(0);var action=mob.action();
            if(action==EncounterMob.Action.THROW){right.xRot=-1.9F;left.xRot=-.65F;head.xRot=.1F;if(t>=20){right.xRot=.3F;body.xRot=.4F;}}
            else if(action==EncounterMob.Action.HEAVY){float wind=Math.min(1,t/16);right.xRot=left.xRot=t<18?-2.4F*wind:.6F;body.xRot=t<18?-.12F:.4F;}
            else if(action==EncounterMob.Action.MELEE){right.xRot=t<14?-1.7F:.45F;body.yRot=(float)Math.sin(t*.15)*.15F;}
            else if(action==EncounterMob.Action.LUNGE){right.xRot=left.xRot=-1.4F;legR.xRot=.8F;legL.xRot=-.8F;body.xRot=t<8?.5F:.15F;}
            if(mob.hurtTime>0)body.zRot+=(float)Math.sin(mob.hurtTime*.5)*.1F;
        }
        @Override public void renderToBuffer(PoseStack pose,VertexConsumer consumer,int light,int overlay,int color){root.render(pose,consumer,light,overlay,color);}
    }
    private static final class Renderer<T extends CaveFolkloreMob> extends MobRenderer<T,Model<T>>{
        private final int kind;
        Renderer(EntityRendererProvider.Context context,int kind){super(context,new Model<>(kind),kind==1?.24F:kind==2?.55F:.4F);this.kind=kind;}
        @Override protected void scale(T mob,PoseStack pose,float partial){if(kind==1)pose.scale(.75F,.75F,.75F);}
        @Override public ResourceLocation getTextureLocation(T mob){return UndergroundMobs.id("textures/entity/cave_folklore/"+new String[]{"shubin","zlyden","skarbnik"}[kind]+".png");}
    }
}
