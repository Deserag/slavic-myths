package org.slavicmyths.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import org.slavicmyths.entity.boss.badlands.GriffonVulture;

/** 16 units per block, forward -Z. Folded and extended wings share pivots. */
public final class GriffonVultureModel extends EntityModel<GriffonVulture>{
    private final FolkModelGeometry g=new FolkModelGeometry();
    private final ModelPart root=part(null,0,24,0),body=part(root,0,-8,0),neck=part(body,0,-3,-5),head=part(neck,0,-6,-1),jaw=part(head,0,1,-2),tail=part(body,0,1,6);
    private final ModelPart[] wings=new ModelPart[2],tips=new ModelPart[2],legs=new ModelPart[2];
    private ModelPart part(ModelPart parent,float x,float y,float z){ModelPart p=g.part(256,256);p.setPos(x,y,z);if(parent!=null)g.attach(parent,p);return p;}
    private void box(ModelPart p,int c,float x,float y,float z,float w,float h,float d){g.box(p,(c%4)*64,(c/4)*64,x,y,z,w,h,d);}
    public GriffonVultureModel(){
        box(body,0,-5,-4,-6,10,8,12);box(body,1,-4,-5,-4,8,2,9);box(body,2,-4,-2,-7,8,6,3);
        for(int i=0;i<5;i++)box(body,i%2==0?1:2,-3.8F+i*.15F,-2+i*.9F,-7.2F+i*.12F,7.6F-i*.3F,1.4F,1.1F);
        box(neck,3,-2,-6,-2,4,7,4);box(neck,4,-1.7F,-7,-2.2F,3.4F,3,3.8F);
        for(int i=0;i<12;i++){
            double a=i*Math.PI/6;ModelPart f=part(neck,(float)Math.cos(a)*3,-.4F,(float)Math.sin(a)*3);
            f.yRot=(float)(-a+Math.PI/2);f.xRot=-.35F;box(f,i%3==0?5:4,-.9F,-1,0,1.8F,3.8F,2);
        }
        box(head,4,-2.4F,-2.5F,-2.8F,4.8F,4.8F,5);box(head,3,-2.45F,-.6F,-3,4.9F,2.1F,2);
        box(head,6,-1.65F,-.9F,-5.7F,3.3F,2.4F,3);box(head,6,-1.25F,.8F,-6,2.5F,2,1.7F);box(jaw,7,-1.4F,0,-3.2F,2.8F,.9F,3.1F);
        for(int s:new int[]{-1,1}){
            box(head,7,s<0?-2.52F:2.30F,-1.25F,-2.1F,.22F,1.5F,1.6F);
            box(head,8,s<0?-2.56F:2.52F,-1.07F,-1.9F,.12F,1.02F,1.05F);
            box(head,7,s<0?-2.59F:2.64F,-.92F,-1.72F,.10F,.65F,.58F);
            box(head,4,s<0?-2.7F:1.55F,-2,-2.6F,1.15F,.8F,2.8F);
        }
        for(int i=0;i<2;i++){
            int s=i==0?-1:1;
            ModelPart wing=wings[i]=part(body,s*4.4F,-3.2F,-3);
            box(wing,0,s<0?-9:0,-1,-1,9,2.4F,7);
            for(int k=0;k<6;k++){
                float x=s*(.7F+k*1.35F);box(wing,k%2==0?1:2,x-(s<0?1.5F:0),-1.6F,.5F,1.6F,1.4F,5.5F);
                box(wing,9,x-(s<0?1.6F:0),.3F,4,1.65F,1.3F,5+k*.32F);
            }
            ModelPart tip=tips[i]=part(wing,s*8.6F,0,1.7F);
            box(tip,1,s<0?-5:0,-.8F,-.9F,5,1.9F,5);
            for(int k=0;k<7;k++){
                ModelPart f=part(tip,s*(.3F+k*.72F),0,1+k*.34F);f.yRot=s*(.15F+k*.13F);
                box(f,k%3==0?10:9,s<0?-1.35F:0,0,0,1.4F,.9F,6.6F+k*.35F);
                if(k<5)box(f,k%2==0?0:1,s<0?-1.2F:0,-.7F,0,1.25F,.7F,3.5F);
            }
            ModelPart leg=legs[i]=part(body,s*2.7F,3.2F,-.7F);
            box(leg,2,-1.7F,-.7F,-1.8F,3.4F,3.3F,3.4F);box(leg,11,-.85F,2,-.85F,1.7F,2.8F,1.7F);
            for(int k=0;k<3;k++){
                float xx=(k-1)*1.1F;box(leg,11,xx-.45F,3.8F,-2.8F,.9F,1,2.8F);
                box(leg,6,xx-.4F,4,-3.5F,.8F,.8F,1.1F);
            }
            box(leg,11,-.45F,3.8F,.5F,.9F,1,1.8F);box(leg,6,-.4F,4,2,.8F,.8F,.7F);
        }
        for(int k=0;k<7;k++){ModelPart f=part(tail,(k-3)*1.05F,0,0);f.yRot=(k-3)*.10F;box(f,k%2==0?9:10,-.65F,0,0,1.3F,1,6-Math.abs(k-3)*.5F);}
    }
    @Override public void setupAnim(GriffonVulture e,float walk,float amount,float age,float yaw,float pitch){
        int m=e.motion();boolean air=m!=GriffonVulture.REST;
        float attack=m==GriffonVulture.STRIKE?Mth.sin(Mth.clamp((e.strikeAge()+age-e.tickCount)/14F,0,1)*Mth.PI):0;
        body.xRot=m==GriffonVulture.DIVE?.35F:m==GriffonVulture.LAND?-.15F:air?-.06F:0;
        body.y=-8+(air?Mth.sin(age*.22F)*.15F:0);
        neck.xRot=attack*.42F;head.xRot=pitch*.012F+attack*.24F;head.yRot=yaw*.012F;jaw.xRot=attack*.52F;
        tail.xRot=air?-.12F:.25F;
        for(int i=0;i<2;i++){
            int s=i==0?-1:1;float wave=Mth.sin(age*.52F);
            wings[i].yRot=air?0:-s*1.02F;
            wings[i].zRot=air?s*(m==GriffonVulture.GLIDE?-.08F:m==GriffonVulture.DIVE?.32F:wave*.70F):s*1.15F;
            tips[i].yRot=air?0:-s*.22F;
            tips[i].zRot=air?s*(m==GriffonVulture.GLIDE?.08F:Mth.sin(age*.52F-.6F)*.40F):s*.22F;
            legs[i].xRot=air?(m==GriffonVulture.STRIKE?-.5F*attack:.80F):Mth.cos(walk*.8F+i*Mth.PI)*amount*.5F;
        }
    }
    @Override public void renderToBuffer(PoseStack pose,VertexConsumer out,int light,int overlay,int color){root.render(pose,out,light,overlay,color);}
}
