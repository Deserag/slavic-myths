package org.slavicmyths.client;
import com.mojang.blaze3d.vertex.*;
import com.mojang.math.Axis;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.renderer.entity.layers.*;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import org.slavicmyths.entity.boss.end.academy.*;
public final class MorStudentRenderer extends MobRenderer<MorStudent,PlayerModel<MorStudent>>{
    private static final ResourceLocation WHITE=id("magister_white.png");
    private static ResourceLocation id(String file){return ResourceLocation.fromNamespaceAndPath("slavicmyths","textures/entity/academy/"+file);}
    private static final ResourceLocation[][] SKINS={{id("student_zombie_m.png"),id("student_zombie_f.png")},{id("student_spirit_m.png"),id("student_spirit_f.png")},{id("student_spirit_m_ghost.png"),id("student_spirit_f_ghost.png")}};
    public MorStudentRenderer(EntityRendererProvider.Context c,boolean spirit){super(c,new StudentModel(c),spirit?0:.35F);addLayer(new Details(this));if(!spirit)addLayer(new ItemInHandLayer<>(this,c.getItemInHandRenderer()));}
    @Override public ResourceLocation getTextureLocation(MorStudent e){return SKINS[e.spirit()?(e.tangible()?1:2):0][e.female()?1:0];}
    @Override protected RenderType getRenderType(MorStudent e,boolean body,boolean translucent,boolean outline){if(e.spirit()&&body)return RenderType.entityTranslucent(getTextureLocation(e));return super.getRenderType(e,body,translucent,outline);}
    private static final class StudentModel extends PlayerModel<MorStudent>{
        StudentModel(EntityRendererProvider.Context c){super(c.bakeLayer(ModelLayers.PLAYER),false);}
        @Override public void setupAnim(MorStudent e,float limb,float amount,float time,float yaw,float pitch){
            super.setupAnim(e,limb,amount,time,yaw,pitch);leftLeg.visible=rightLeg.visible=leftPants.visible=rightPants.visible=!e.spirit();
            float t=time*.12F,attack=e.attack()==0?0:Mth.sin(Mth.clamp(e.attackAge()/30F,0,1)*Mth.PI);
            if(e.spirit()){rightArm.xRot=-.45F-attack*.95F;leftArm.xRot=-.35F-attack*.8F;rightArm.zRot=.18F+Mth.sin(t)*.07F;leftArm.zRot=-.18F-Mth.sin(t)*.07F;}
            else{rightArm.xRot=-.8F-attack*1.35F;leftArm.xRot=-.75F-attack*.2F;head.zRot=.05F;}
            rightSleeve.copyFrom(rightArm);leftSleeve.copyFrom(leftArm);
        }
    }
    private static final class Details extends RenderLayer<MorStudent,PlayerModel<MorStudent>>{
        private static final int[][] C={{-1,-1,-1},{1,-1,-1},{1,1,-1},{-1,1,-1},{-1,-1,1},{1,-1,1},{1,1,1},{-1,1,1}},F={{0,3,2,1},{4,5,6,7},{0,4,7,3},{1,2,6,5},{0,1,5,4},{3,7,6,2}},N={{0,0,-1},{0,0,1},{-1,0,0},{1,0,0},{0,-1,0},{0,1,0}};
        Details(MorStudentRenderer r){super(r);}
        private void box(PoseStack p,VertexConsumer v,float x,float y,float z,float w,float h,float d,int rgb,int a,int light){for(int i=0;i<6;i++)for(int k:F[i]){int[] c=C[k],n=N[i];v.addVertex(p.last().pose(),x+c[0]*w/2,y+c[1]*h/2,z+c[2]*d/2).setColor(rgb>>16&255,rgb>>8&255,rgb&255,a).setUv(.5F,.5F).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(p.last(),n[0],n[1],n[2]);}}
        private void seg(PoseStack p,VertexConsumer v,float x,float y,float z,float a,float b,float c,float width,int rgb,int alpha,int light){float dx=a-x,dy=b-y,dz=c-z,len=Mth.sqrt(dx*dx+dy*dy+dz*dz);if(len<.001F)return;p.pushPose();p.translate((x+a)/2,(y+b)/2,(z+c)/2);p.mulPose(new org.joml.Quaternionf().rotationTo(0,1,0,dx/len,dy/len,dz/len));box(p,v,0,0,0,width,len+.018F,width,rgb,alpha,light);p.popPose();}
        @Override public void render(PoseStack p,MultiBufferSource buffers,int light,MorStudent e,float limb,float amount,float partial,float time,float yaw,float pitch){if(e.isInvisible())return;
            int alpha=e.tangible()?255:90;var v=buffers.getBuffer(e.spirit()?RenderType.entityTranslucent(WHITE):RenderType.entityCutoutNoCull(WHITE));float t=(e.tickCount+partial)*.1F;
            if(e.spirit()){
                for(int j=0;j<5;j++){float x=(j-2)*.07F,y=.72F,z=0;for(int i=1;i<=16;i++){float k=i/16F,nx=(j-2)*.07F*(1-k)+.13F*Mth.sin(t+k*4+j*.4F)*k,ny=.72F+k*.66F,nz=.18F*k+.12F*Mth.cos(t+k*5)*k;float w=(.19F*(1-k)+.025F)*(j==2?1:.7F);seg(p,v,x,y,z,nx,ny,nz,w,i%3==0?0x9c5bd0:0x50306f,(int)(alpha*(1-.48F*k)),15728880);x=nx;y=ny;z=nz;}}
                for(int j=0;j<4;j++){float sign=j%2==0?1:-1,x=sign*.23F,y=.20F,z=.13F;for(int i=1;i<=9;i++){float k=i/9F,nx=x+sign*.043F,ny=.20F+k*.42F,nz=.13F+k*.22F+.05F*Mth.sin(t+k*5+j);seg(p,v,x,y,z,nx,ny,nz,.048F*(1-k*.6F),0x6f3a95,alpha,light);x=nx;y=ny;z=nz;}}
            }else{
                p.pushPose();getParentModel().rightArm.translateAndRotate(p);p.translate(0,.35,0);
                for(int j=0;j<4;j++){float x=0,y=0,z=0;for(int i=1;i<=9;i++){float k=i/9F,nx=-k*(.12F+j*.04F),ny=k*.24F+.065F*Mth.sin(k*4+j),nz=.085F*Mth.sin(k*5+t+j);seg(p,v,x,y,z,nx,ny,nz,.057F*(1-k*.65F),0x3f204c,255,light);if(i%3==0)box(p,v,nx,ny,nz,.035F,.025F,.035F,0xb64be0,255,15728880);x=nx;y=ny;z=nz;}}p.popPose();
            }
            p.pushPose();getParentModel().head.translateAndRotate(p);for(int j=0;j<2;j++)box(p,v,j==0?-.094F:.094F,-.218F,-.254F,.075F,.032F,.012F,0xd18cfa,alpha,15728880);p.popPose();
            p.pushPose();p.translate(0,.55,-.15);box(p,v,.15F,0,0,.17F,.21F,.065F,0x3b224a,alpha,light);box(p,v,.15F,0,-.038F,.04F,.065F,.016F,0xad8750,alpha,light);p.popPose();
        }
    }
    public static void register(EntityRenderersEvent.RegisterRenderers e){e.registerEntityRenderer(MorStudentContent.SPIRIT.get(),c->new MorStudentRenderer(c,true));e.registerEntityRenderer(MorStudentContent.ZOMBIE.get(),c->new MorStudentRenderer(c,false));}
}
