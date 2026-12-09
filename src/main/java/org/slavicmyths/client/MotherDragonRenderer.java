package org.slavicmyths.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import org.slavicmyths.entity.boss.end.dragonmother.*;
import org.slavicmyths.entity.boss.end.dragonmother.MotherDragonRules.Skill;
import java.util.ArrayList;
import java.util.List;

/** Two authored rigs; phase armor is attached to the same animated bones, not floating overlays. */
public final class MotherDragonRenderer extends MobRenderer<MotherDragon,MotherDragonRenderer.Model> {
    private static final ResourceLocation TEXTURE=ResourceLocation.fromNamespaceAndPath("slavicmyths","textures/entity/end/mother_of_dragons.png");
    private static final ResourceLocation GLOW=ResourceLocation.fromNamespaceAndPath("slavicmyths","textures/entity/end/mother_of_dragons_glow.png");
    public MotherDragonRenderer(EntityRendererProvider.Context c){
        super(c,new Model(),.85F);
        addLayer(new EyesLayer<MotherDragon,Model>(this){@Override public RenderType renderType(){return RenderType.eyes(GLOW);}});
    }
    public static void register(EntityRenderersEvent.RegisterRenderers e){e.registerEntityRenderer(MotherDragonContent.TYPE.get(),MotherDragonRenderer::new);}
    @Override public ResourceLocation getTextureLocation(MotherDragon e){return TEXTURE;}
    @Override public boolean shouldRender(MotherDragon e,Frustum f,double x,double y,double z){
        return e.shouldRender(x,y,z)&&f.isVisible(e.getBoundingBox().inflate(e.dragon()?17:1));
    }
    @Override protected void scale(MotherDragon e,PoseStack pose,float partial){
        shadowRadius=e.dragon()?4.5F:.85F;
        float age=e.age()+partial,factor=1;
        if(e.skill()==Skill.TRANSFORM)factor=e.dragon()?Mth.lerp(Mth.clamp((age-30)/25,0,1),.13F,1):Mth.lerp(Mth.clamp(age/30,0,1),1,.13F);
        else if(e.skill()==Skill.YIELD)factor=e.dragon()?Mth.lerp(Mth.clamp(age/30,0,1),1,.13F):Mth.lerp(Mth.clamp((age-30)/25,0,1),.13F,1);
        // MobRenderer scales around the entity origin, keeping both silhouettes on the ground.
        pose.scale(factor,factor,factor);
    }
    public static final class Model extends EntityModel<MotherDragon>{
        private static final int DARK=0,SCALE=1,PURPLE=2,MEMBRANE=3,BONE=4,IVORY=5,SHADOW=6,CRYSTAL=7,SKIN=8,HAIR=9,HAIR_LIGHT=10,DRESS=11,FOLD=12,EYE=13,GOLD=14,BLACK=15;
        private final FolkModelGeometry g=new FolkModelGeometry();
        private final ModelPart human,dragon,hBody,hHead,hHair,hSkirt,axe,hammer,body,neck,head,jaw;
        private final ModelPart[] arms=new ModelPart[2],humanLegs=new ModelPart[2],legs=new ModelPart[4],shins=new ModelPart[4],wings=new ModelPart[6],wingTips=new ModelPart[6];
        private final ModelPart[][] tails=new ModelPart[2][6];
        private final List<ModelPart> armorIII=new ArrayList<>(),armorIV=new ArrayList<>();
        private int cubes,dragonCubes;
        private ModelPart part(ModelPart parent,float x,float y,float z){var p=g.part(512,512);if(parent!=null)g.attach(parent,p);p.setPos(x,y,z);return p;}
        private void box(ModelPart p,int color,float x,float y,float z,float w,float h,float d){g.box(p,color%4*128,color/4*128,x,y,z,w,h,d);cubes++;}
        private ModelPart armor(ModelPart parent,List<ModelPart> tier,float x,float y,float z){var p=part(parent,x,y,z);tier.add(p);return p;}
        private void crest(ModelPart parent,float x,float y,float z,float roll,float size){
            var horn=part(parent,x,y,z);horn.zRot=roll;
            box(horn,BONE,-size/2,-size*1.25F,-size/2,size,size*1.25F,size);
            box(horn,IVORY,-size*.35F,-size*2,-size*.35F,size*.7F,size*.85F,size*.7F);
            box(horn,IVORY,-size*.18F,-size*2.7F,-size*.2F,size*.36F,size*.75F,size*.4F);
        }
        Model(){
            human=part(null,0,24,0);hBody=part(human,0,-23,0);
            // Player-derived proportions, articulated sleeves, fitted bodice and layered floor-length gown.
            box(hBody,DRESS,-6.5F,-17,-4,13,17,8);
            box(hBody,FOLD,-5.5F,-8,-4.4F,11,8,8.8F);
            box(hBody,DRESS,-6,-16,-7,12,8,4);
            box(hBody,FOLD,-5.8F,-14.5F,-9,11.6F,5.8F,4.2F);
            box(hBody,DRESS,-5,-9,-6.8F,10,2.7F,3.8F);
            box(hBody,SKIN,-3,-18,-5.2F,6,2.5F,2.2F);
            box(hBody,BONE,-6.7F,-2,-4.7F,13.4F,2,9.4F);
            box(hBody,CRYSTAL,-1.5F,-13,-9.6F,3,3,1);
            for(int s:new int[]{-1,1}){
                box(hBody,GOLD,s<0?-5.7F:4.7F,-16,-7.2F,1,7,1);
                box(hBody,IVORY,s<0?-6.5F:5.5F,-8,-6.7F,1,5,1.2F);
            }
            hHead=part(hBody,0,-18,0);box(hHead,SKIN,-6.5F,-13,-6.5F,13,13,13);
            box(hHead,HAIR,-7,-14,-7,14,2,14);
            box(hHead,HAIR,-7.5F,-13,-4,2,13,11);box(hHead,HAIR,5.5F,-13,-4,2,13,11);
            for(int i=0;i<5;i++)box(hHead,i%2==0?HAIR:HAIR_LIGHT,-6.8F+i*2.7F,-13,-7,2.7F,2.5F+(i%3)*.65F,1);
            for(int s:new int[]{-1,1}){
                float x=s<0?-5.2F:1.5F;
                box(hHead,IVORY,x,-7.2F,-6.58F,3.7F,1.8F,.12F);
                box(hHead,EYE,x+1,-7.2F,-6.75F,1.6F,1.8F,.18F);
                box(hHead,SHADOW,x,-7.9F,-6.72F,3.7F,.6F,.2F);
            }
            box(hHead,SHADOW,-1.1F,-3,-6.58F,2.2F,.5F,.15F);
            box(hHead,BONE,-7.4F,-13.7F,-7.4F,14.8F,2,14.8F);
            for(int i=0;i<5;i++)box(hHead,IVORY,-6.5F+i*2.8F,-16-(i==2?2:0),-7.5F,1.5F,3+(i==2?2:0),1.5F);
            box(hHead,CRYSTAL,-1.2F,-15.5F,-8,2.4F,3,1.2F);
            hHair=part(hHead,0,0,0);box(hHair,HAIR,-7,-12,5,14,18,4);
            for(int i=0;i<7;i++)box(hHair,i%2==0?HAIR_LIGHT:HAIR,-7.4F+i*2.1F,-3,7,2.5F,18+(i%3)*3,3);
            for(int i=0;i<2;i++){
                int s=i==0?-1:1;
                box(hHair,HAIR_LIGHT,s<0?-8:5.4F,-8,-5,2.6F,22,3);
                arms[i]=part(hBody,s*8,-16,0);
                box(arms[i],DRESS,-2.5F,0,-2.5F,5,11,5);box(arms[i],FOLD,-2.8F,9,-2.8F,5.6F,8,5.6F);
                box(arms[i],BONE,-3,0,-3,6,2,6);box(arms[i],GOLD,-2.9F,15,-3,5.8F,2,6);
                box(arms[i],SKIN,-2,17,-2,4,3,4);
                humanLegs[i]=part(human,s*3,-23,0);box(humanLegs[i],BLACK,-2.6F,0,-2.8F,5.2F,23,5.6F);
                box(humanLegs[i],BONE,-2.7F,20,-3,5.4F,2,6);
            }
            hSkirt=part(human,0,-23,0);
            for(int i=0;i<5;i++){
                float w=6+i*.9F,d=4+i*.5F;
                box(hSkirt,DRESS,-w,i*4,0,2*w,4.3F,d);
                for(int s:new int[]{-1,1}){
                    box(hSkirt,FOLD,s<0?-w:w-2.8F,i*4,-d,2.8F,4.3F,2*d);
                    box(hSkirt,GOLD,s<0?-w+.5F:w-1.1F,i*4,-d-.1F,.6F,4.3F,.8F);
                }
            }
            box(hSkirt,BONE,-10.7F,21,-6.5F,21.4F,1.3F,13);
            axe=part(arms[0],0,18,0);box(axe,DARK,-.85F,-23,-.85F,1.7F,43,1.7F);
            box(axe,BONE,-9,-26,-2.5F,18,9,5);box(axe,IVORY,-12,-28,-1.5F,5,13,3);
            box(axe,IVORY,7,-28,-1.5F,5,13,3);box(axe,CRYSTAL,-2,-24,-3,4,5,6);
            hammer=part(arms[0],0,18,0);box(hammer,DARK,-1,-22,-1,2,42,2);
            box(hammer,BONE,-10,-29,-5,20,10,10);box(hammer,SCALE,-7,-30,-5.5F,14,12,11);
            box(hammer,IVORY,-11,-30,-6,4,12,12);box(hammer,IVORY,7,-30,-6,4,12,12);
            box(hammer,CRYSTAL,-2.5F,-27,-6.5F,5,5,2);
            int start=cubes;
            dragon=part(null,0,24,0);body=part(dragon,0,-16,0);
            box(body,DARK,-9,-7,-15,18,15,30);box(body,SCALE,-11,-4,-10,22,12,19);
            box(body,PURPLE,-7,5,-12,14,5,25);
            box(body,DARK,-8,-5,12,16,12,10);
            for(int i=0;i<6;i++)box(body,SCALE,-7,-8,-13+i*5,14,2.5F,4);
            for(int i=0;i<5;i++)box(body,BONE,-1.3F,-11,-12+i*6,2.6F,4,3);
            for(int s:new int[]{-1,1}){
                for(int i=0;i<4;i++){var rib=part(body,s*(8+i*.25F),1,-12+i*6);rib.zRot=s*.35F;box(rib,BONE,-1,-4,-1.5F,2,9,3);}
                var extra=armor(body,armorIII,s*10,-3,-7);box(extra,IVORY,-2,-3,-4,4,7,8);box(extra,BONE,-2.8F,-4,-2,5.6F,3,4);
                var heavy=armor(body,armorIV,s*10,1,8);box(heavy,BONE,-2,-4,-5,4,8,10);box(heavy,IVORY,-2.5F,-3,-3,5,6,5);
            }
            neck=part(body,0,-3,-13);
            box(neck,DARK,-5,-13,-8,10,14,10);box(neck,SCALE,-4,-17,-8,8,7,8);
            box(neck,BONE,-4,-13,-9,8,5,2);box(neck,IVORY,-3.5F,-7,-9.5F,7,5,2);
            box(neck,BONE,-3,-2,-9,6,4,2);
            var collar=armor(neck,armorIII,0,-9,0);box(collar,IVORY,-5.5F,-3,-9.5F,11,3,11);box(collar,BONE,-5.5F,3,-9.5F,11,2,11);
            head=part(neck,0,-15,-5);
            box(head,SCALE,-6,-6,-7,12,11,13);box(head,DARK,-5,-2,-15,10,5,10);
            box(head,BONE,-5,-3,-15.5F,10,2,10.5F);box(head,BONE,-6.4F,-7,-7,12.8F,2,12);
            for(int s:new int[]{-1,1}){
                box(head,IVORY,s<0?-6.5F:5.5F,-4,-9,1,5,7);
                box(head,EYE,s<0?-6.6F:6.1F,-3.5F,-8,.5F,2,3.5F);
                crest(head,s*4,-6,0,s*.48F,2.5F);
                crest(head,s*6,-4,3,s*.95F,2.2F);
                box(head,BONE,s<0?-7:5,-1,2,2,3,5);
            }
            box(head,CRYSTAL,-1.4F,-7.5F,-7.2F,2.8F,3,2);
            jaw=part(head,0,3,-4);box(jaw,DARK,-4.8F,0,-11,9.6F,3.5F,12);
            box(jaw,BONE,-4.9F,2,-11,9.8F,1.5F,12);
            for(int s:new int[]{-1,1})for(int i=0;i<3;i++)box(jaw,IVORY,s<0?-4.6F:3.3F,-1.6F,-9+i*3,1.3F,2,1.4F);
            for(int i=0;i<4;i++){
                int s=i%2==0?-1:1;float z=i<2?-10:11;
                legs[i]=part(body,s*8,3,z);box(legs[i],DARK,-3.7F,-1,-3.8F,7.4F,8,7.6F);
                box(legs[i],SCALE,-4,0,-3,8,5,6);box(legs[i],BONE,-3.8F,2,-4.2F,7.6F,3,2);
                shins[i]=part(legs[i],0,7,0);box(shins[i],SCALE,-2.7F,0,-2.7F,5.4F,6,5.4F);
                box(shins[i],DARK,-3.8F,4,-5,7.6F,2,8);
                for(int k=0;k<3;k++)box(shins[i],IVORY,-3.4F+k*2.4F,4.5F,-6,1.8F,1.5F,2.5F);
                var guard=armor(shins[i],armorIV,0,1,0);box(guard,BONE,-3.4F,-1,-3.6F,6.8F,5,2);box(guard,IVORY,-2.4F,0,-4,4.8F,2,1);
            }
            for(int s=0;s<2;s++){
                ModelPart previous=body;int sign=s==0?-1:1;
                for(int i=0;i<6;i++){
                    float w=6.4F-i*.8F;
                    var tail=part(previous,i==0?sign*5:0,0,i==0?17:8);tails[s][i]=tail;previous=tail;
                    box(tail,DARK,-w/2,-w/2,0,w,w,9);box(tail,SCALE,-w*.44F,-w*.53F,1,w*.88F,1.3F,6);
                    box(tail,BONE,-.8F,-w*.5F-2,2,1.6F,2.3F,3);
                    if(i==2||i==4){var cuff=armor(tail,armorIV,0,0,0);box(cuff,IVORY,-w*.65F,-w*.5F,3,w*1.3F,w,2);}
                }
                var tip=tails[s][5];box(tip,CRYSTAL,-1.5F,-1.5F,8,3,3,5);
                for(int k=0;k<2;k++)box(tip,BONE,k==0?-3:1.5F,-1,7,1.5F,2,6);
            }
            for(int i=0;i<6;i++){
                int pair=i/2,sign=i%2==0?-1:1;
                float length=pair==0?32:pair==1?29:25,tipLength=pair==0?27:pair==1?23:19;
                var wing=part(body,sign*8,-5+pair*2,-9+pair*7);wings[i]=wing;
                box(wing,BONE,sign<0?-length:0,-1.3F,-1,length,2.6F,3);
                // Stepped membrane panels with a scalloped trailing edge.
                for(int k=0;k<4;k++){
                    float a=length*k/4,b=length/4+0.2F,d=18-k*2.7F;
                    box(wing,k%2==0?MEMBRANE:PURPLE,sign<0?-a-b:a,0,1,b,.24F,d);
                }
                for(int k=1;k<=3;k++)box(wing,SHADOW,sign<0?-length*k/4-1:length*k/4,0,2,1,.6F,16-k*3);
                var tip=part(wing,sign*length,0,0);wingTips[i]=tip;
                box(tip,IVORY,sign<0?-tipLength:0,-.8F,-.5F,tipLength,1.6F,2);
                for(int k=0;k<3;k++){float a=tipLength*k/3,b=tipLength/3+.15F;box(tip,MEMBRANE,sign<0?-a-b:a,0,1,b,.23F,10-k*2.7F);}
                box(tip,CRYSTAL,sign<0?-tipLength-1:tipLength-1,-1.2F,-.8F,2,2.4F,2.5F);
                var shoulder=armor(wing,armorIII,0,0,0);box(shoulder,BONE,sign<0?-7:0,-2,-2,7,4,5);
                var brace=armor(wing,armorIV,sign*length*.55F,0,0);box(brace,IVORY,-2,-1.8F,-1.8F,4,3.6F,4);
            }
            dragonCubes=cubes-start;
            if(dragonCubes*12>3000)throw new IllegalStateException("Mother dragon triangle budget: "+dragonCubes*12);
        }
        private boolean dragonForm;
        private static float strike(float age,float frame,float radius){return Mth.clamp(1-Math.abs(age-frame)/radius,0,1);}
        @Override public void setupAnim(MotherDragon e,float walk,float amount,float age,float yaw,float pitch){
            dragonForm=e.dragon();float t=e.age(),gait=Mth.cos(walk*.65F)*Math.min(amount,1);
            float pulse=switch(e.skill()){
                case AXE->strike(t,18,16);case HAMMER->strike(t,25,20);case COMBO->Math.max(strike(t,18,15),strike(t,40,15));
                case BITE,JAWS->strike(t,20,17);case BREATH->Math.max(strike(t,25,18),strike(t,42,12));
                default->Mth.sin(Mth.clamp(t/35F,0,1)*Mth.PI);
            };
            if(!dragonForm){
                hHead.yRot=Mth.clamp(yaw,-30,30)*Mth.DEG_TO_RAD;hHead.xRot=pitch*Mth.DEG_TO_RAD*.5F;
                hHair.xRot=.04F*Mth.sin(age*.12F);hSkirt.xRot=.04F*gait;
                for(int i=0;i<2;i++){int s=i==0?-1:1;arms[i].xRot=s*gait*.55F;arms[i].zRot=-s*.12F;arms[i].yRot=0;humanLegs[i].xRot=-s*gait*.45F;}
                axe.visible=e.skill()==Skill.AXE||e.skill()==Skill.COMBO&&t<30;
                hammer.visible=e.skill()==Skill.HAMMER||e.skill()==Skill.COMBO&&t>=30;
                if(axe.visible||hammer.visible){for(int i=0;i<2;i++){arms[i].xRot=-1.1F-1.3F*pulse;arms[i].yRot=i==0?.45F:-.45F;}axe.xRot=hammer.xRot=.7F;}
                else if(e.skill()!=Skill.IDLE){arms[0].xRot=-1.35F;arms[1].xRot=-1.35F;arms[0].zRot=.45F;arms[1].zRot=-.45F;}
                if(e.passed())hHead.xRot=.12F;
                return;
            }
            for(var p:armorIII)p.visible=e.phase()>=3;for(var p:armorIV)p.visible=e.phase()>=4;
            boolean air=e.flying();body.xRot=air?Mth.clamp((float)-e.getDeltaMovement().y*.5F,-.3F,.3F):.03F*Mth.sin(age*.15F);
            neck.xRot=-.05F+.06F*Mth.sin(age*.13F);head.yRot=Mth.clamp(yaw,-35,35)*Mth.DEG_TO_RAD;head.xRot=Mth.clamp(pitch,-30,30)*Mth.DEG_TO_RAD;
            jaw.xRot=.05F+.04F*Mth.sin(age*.18F);
            if(e.skill()==Skill.BITE||e.skill()==Skill.JAWS||e.skill()==Skill.BREATH){jaw.xRot=.8F*pulse;neck.xRot=.25F*pulse;}
            for(int i=0;i<4;i++){legs[i].xRot=air?.36F:gait*(i==0||i==3?1:-1)*.45F;shins[i].xRot=air?-.6F:0;}
            for(int i=0;i<6;i++){
                int pair=i/2,sign=i%2==0?-1:1;float beat=Mth.cos(age*.24F-pair*.8F);
                wings[i].zRot=sign*(air?-.12F+.46F*beat:.35F+pair*.22F);
                wings[i].yRot=sign*(air?.12F+pair*.13F:.7F+pair*.18F);
                wingTips[i].zRot=sign*(air?.28F*Mth.cos(age*.24F-pair*.8F-.6F):.35F);
                wingTips[i].yRot=sign*(air?.08F:.65F);
                if(e.skill()==Skill.WINGS)wings[i].zRot=sign*(.1F-.95F*Mth.sin(Mth.clamp((t-pair*4)/30,0,1)*Mth.PI));
            }
            for(int i=0;i<2;i++)for(int j=0;j<6;j++){
                float s=i==0?-1:1;tails[i][j].yRot=(j==0?s*.22F:0)+.10F*Mth.sin(age*.14F-j*.45F+i*1.4F);
                tails[i][j].xRot=.04F*Mth.cos(age*.17F-j*.3F);
                if(e.skill()==Skill.TAILS)tails[i][j].yRot+=s*.55F*Mth.sin(Mth.clamp((t-i*16)/25,0,1)*Mth.PI);
            }
        }
        @Override public void renderToBuffer(PoseStack pose,VertexConsumer out,int light,int overlay,int color){
            if(!dragonForm){human.render(pose,out,light,overlay,color);return;}
            pose.pushPose();pose.translate(0,1.5,0);pose.scale(4,2.8F,4);pose.translate(0,-1.5,0);
            dragon.render(pose,out,light,overlay,color);pose.popPose();
        }
    }
}
