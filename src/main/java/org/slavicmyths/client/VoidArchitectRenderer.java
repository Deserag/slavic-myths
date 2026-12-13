package org.slavicmyths.client;
import com.mojang.blaze3d.vertex.*;
import com.mojang.math.Axis;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import org.slavicmyths.entity.boss.end.academy.*;
public final class VoidArchitectRenderer extends MobRenderer<VoidArchitect,PlayerModel<VoidArchitect>> {
    private static final ResourceLocation SKIN=id("textures/entity/academy/void_architect.png"),WHITE=id("textures/entity/academy/magister_white.png");
    private final ArsenalLayer arsenal;
    public VoidArchitectRenderer(EntityRendererProvider.Context c){super(c,new DirectorModel(c),.5F);arsenal=new ArsenalLayer(this);addLayer(arsenal);}
    @Override public ResourceLocation getTextureLocation(VoidArchitect e){return SKIN;}
    @Override public boolean shouldRender(VoidArchitect e,Frustum f,double x,double y,double z){return x*x+y*y+z*z<144*144&&f.isVisible(e.getBoundingBox().inflate(5,4,5));}
    @Override public void render(VoidArchitect e,float yaw,float partial,PoseStack p,MultiBufferSource buffers,int light){
        super.render(e,yaw,partial,p,buffers,light);
        var data=e.flight().getList("Weapons",10);if(data.isEmpty()||e.isInvisible())return;
        var v=buffers.getBuffer(RenderType.entityCutoutNoCull(WHITE));var layer=arsenal;
        double x=Mth.lerp((double)partial,e.xo,e.getX()),y=Mth.lerp((double)partial,e.yo,e.getY()),z=Mth.lerp((double)partial,e.zo,e.getZ());
        for(int i=0;i<data.size();i++){var tag=data.getCompound(i);float vx=(float)tag.getDouble("VX"),vy=(float)tag.getDouble("VY"),vz=(float)tag.getDouble("VZ");p.pushPose();p.translate(tag.getDouble("X")-x+vx*partial,tag.getDouble("Y")-y+vy*partial,tag.getDouble("Z")-z+vz*partial);
            float len=Mth.sqrt(vx*vx+vy*vy+vz*vz);if(len>.001F)p.mulPose(new org.joml.Quaternionf().rotationTo(0,-1,0,vx/len,vy/len,vz/len));layer.weapon(p,v,tag.getInt("Weapon"),tag.getBoolean("Left"),light);p.popPose();}
    }
    private static ResourceLocation id(String p){return ResourceLocation.fromNamespaceAndPath("slavicmyths",p);}
    private static final class DirectorModel extends PlayerModel<VoidArchitect>{
        DirectorModel(EntityRendererProvider.Context c){super(c.bakeLayer(ModelLayers.PLAYER),false);}
        @Override public void setupAnim(VoidArchitect e,float limb,float amount,float time,float yaw,float pitch){
            super.setupAnim(e,limb,amount,time,yaw,pitch);
            var s=e.skill();float q=Mth.clamp((e.skillTick()+time-e.tickCount)/s.duration,0,1),h=Mth.sin(q*Mth.PI);
            if(s==VoidArchitectSkill.SWITCH){rightArm.xRot=-.55F*h;leftArm.xRot=-.55F*h;rightArm.zRot=.30F*h;leftArm.zRot=-.30F*h;}
            else if(s.attack()){rightArm.xRot=-.45F-h*(e.stance()==2?2F:1.45F);rightArm.zRot=h*.32F;leftArm.xRot=e.stance()==0||e.stance()==5?-.6F-h:.1F;leftArm.zRot=-.22F*h;
                if(s==VoidArchitectSkill.PARRY){rightArm.xRot=-1.05F;rightArm.zRot=.85F;leftArm.xRot=-.65F;}
                if(s==VoidArchitectSkill.DAGGER_COMBO||s==VoidArchitectSkill.SPEAR_THRUST){rightArm.xRot=-.7F-.8F*Mth.sin(q*8*Mth.PI);leftArm.xRot=-.7F+.8F*Mth.sin(q*8*Mth.PI);}
                if(s.major()){rightArm.xRot=-1.55F;leftArm.xRot=-1.55F;rightArm.zRot=.48F;leftArm.zRot=-.48F;}
            }
            rightSleeve.copyFrom(rightArm);leftSleeve.copyFrom(leftArm);
        }
    }
    private static final class ArsenalLayer extends RenderLayer<VoidArchitect,PlayerModel<VoidArchitect>> {
        private static final int[][] C={{-1,-1,-1},{1,-1,-1},{1,1,-1},{-1,1,-1},{-1,-1,1},{1,-1,1},{1,1,1},{-1,1,1}},F={{0,3,2,1},{4,5,6,7},{0,4,7,3},{1,2,6,5},{0,1,5,4},{3,7,6,2}},N={{0,0,-1},{0,0,1},{-1,0,0},{1,0,0},{0,-1,0},{0,1,0}};
        private static final int BLACK=0x211329,MOR=0x48205b,GLOW=0xad39df,EDGE=0x765086,GOLD=0xaf8a51;
        ArsenalLayer(VoidArchitectRenderer r){super(r);}
        private void box(PoseStack p,VertexConsumer v,float x,float y,float z,float w,float h,float d,int color,int light){
            for(int i=0;i<6;i++)for(int k:F[i]){int[] c=C[k],n=N[i];v.addVertex(p.last().pose(),x+c[0]*w/2,y+c[1]*h/2,z+c[2]*d/2).setColor((color>>16)&255,(color>>8)&255,color&255,255).setUv(.5F,.5F).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(p.last(),n[0],n[1],n[2]);}
        }
        private void segment(PoseStack p,VertexConsumer v,float x,float y,float z,float tx,float ty,float tz,float thick,int color,int light){
            float dx=tx-x,dy=ty-y,dz=tz-z,len=Mth.sqrt(dx*dx+dy*dy+dz*dz);if(len<.001F)return;
            p.pushPose();p.translate((x+tx)/2,(y+ty)/2,(z+tz)/2);
            p.mulPose(new org.joml.Quaternionf().rotationTo(0,1,0,dx/len,dy/len,dz/len));
            box(p,v,0,0,0,thick,len+.015F,thick,color,light);p.popPose();
        }
        private void weapon(PoseStack p,VertexConsumer v,int type,boolean left,int light){
            if(type==5&&left){box(p,v,0,0,0,.39F,.45F,.13F,BLACK,light);box(p,v,0,0,-.015F,.32F,.38F,.13F,0xb6a5a2,light);box(p,v,0,0,-.084F,.38F,.44F,.035F,MOR,light);box(p,v,0,0,-.11F,.12F,.15F,.02F,GLOW,15728880);return;}
            float shaft=type==0?.23F:type==4?1.18F:type==5?1.25F:.62F;
            box(p,v,0,-shaft*.28F,0,.085F,shaft,.085F,BLACK,light);box(p,v,0,.12F,0,.12F,.08F,.12F,GOLD,light);
            switch(type){
                case 0,1->{float len=type==0?.42F:1.02F,y=-shaft*.48F;box(p,v,0,y,0,.30F,.07F,.10F,GOLD,light);for(int i=0;i<12;i++){float k=i/12F;box(p,v,0,y-len*k-.035F,0,(type==0?.13F:.19F)*(1-.68F*k),len/12+.025F,.07F,EDGE,light);box(p,v,0,y-len*k-.035F,-.041F,.033F,len/12+.025F,.02F,GLOW,15728880);}}
                case 2->{box(p,v,0,-.61F,0,.58F,.27F,.28F,BLACK,light);for(int sign:new int[]{-1,1}){box(p,v,sign*.25F,-.61F,0,.12F,.33F,.32F,EDGE,light);box(p,v,sign*.17F,-.61F,-.15F,.055F,.21F,.025F,GLOW,15728880);}}
                case 3->{box(p,v,.15F,-.59F,0,.33F,.31F,.10F,BLACK,light);for(int i=0;i<7;i++)box(p,v,.30F+i*.018F,-.72F+i*.045F,0,.09F,.075F,.10F,EDGE,light);box(p,v,-.13F,-.59F,0,.17F,.13F,.13F,GOLD,light);}
                case 4->{for(int i=0;i<10;i++){float k=i/10F;box(p,v,0,-.88F-k*.38F,0,.22F*(1-k*.85F),.055F,.10F,EDGE,light);box(p,v,0,-.88F-k*.38F,-.06F,.035F,.055F,.02F,GLOW,15728880);}}
                case 5->{for(int i=0;i<16;i++){double a=i*Math.PI/8;box(p,v,(float)Math.cos(a)*.18F,-.86F+(float)Math.sin(a)*.18F,0,.075F,.075F,.10F,GOLD,light);}box(p,v,0,-.86F,0,.17F,.17F,.17F,GLOW,15728880);}
            }
        }
        private void set(PoseStack p,VertexConsumer v,int type,int light){if(type==0||type==5){p.pushPose();p.translate(-.14,0,0);weapon(p,v,type,false,light);p.popPose();p.pushPose();p.translate(.14,0,0);weapon(p,v,type,true,light);p.popPose();}else weapon(p,v,type,false,light);}
        private boolean flying(VoidArchitect e,int type,boolean left){var data=e.flight().getList("Weapons",10);for(int i=0;i<data.size();i++){var t=data.getCompound(i);if(t.getInt("Weapon")==type&&t.getBoolean("Left")==left)return true;}return false;}
        @Override public void render(PoseStack p,MultiBufferSource buffers,int light,VoidArchitect e,float limb,float amount,float partial,float time,float yaw,float pitch){
            if(e.isInvisible())return;var v=buffers.getBuffer(RenderType.entityCutoutNoCull(WHITE));float t=(e.level().getGameTime()%100000+partial),q=e.skill()==VoidArchitectSkill.SWITCH?Mth.clamp((e.skillTick()+partial)/40F,0,1):1;
            renderSeal(p,v,light,t);
            // Dock the arsenal behind the shoulders, leaving the central silhouette open.
            for(int i=0;i<6;i++){
                int side=i<3?-1:1, slot=i%3;
                float x=side*(.66F+slot*.38F),y=.08F+slot*.37F+.045F*Mth.sin(t*.05F+i),z=.53F+slot*.15F;
                p.pushPose();p.translate(x,y,z);
                box(p,v,0,0,.02F,.16F,.28F,.12F,BLACK,light);
                box(p,v,0,-.03F,-.055F,.042F,.15F,.02F,MOR,light);
                p.popPose();
                boolean switching=e.skill()==VoidArchitectSkill.SWITCH;
                if(!switching&&i==e.stance())continue;
                float mix=switching?(i==e.stance()?q:i==e.previousStance()?1-q:0):0;
                mix=mix*mix*(3-2*mix);
                renderDockedWeapon(p,v,e,i,false,x,y,z,side*(24+slot*9),mix,light);
                if(i==0||i==5)renderDockedWeapon(p,v,e,i,true,x,y,z,side*(24+slot*9),mix,light);
            }
            if(e.skill()!=VoidArchitectSkill.SWITCH){var m=getParentModel();p.pushPose();m.rightArm.translateAndRotate(p);p.translate(0,.65,-.10);p.mulPose(Axis.XP.rotationDegrees(-85));if(!flying(e,e.stance(),false))weapon(p,v,e.stance(),false,light);p.popPose();if(e.stance()==0||e.stance()==5){p.pushPose();m.leftArm.translateAndRotate(p);p.translate(0,.65,-.10);p.mulPose(Axis.XP.rotationDegrees(-85));if(!flying(e,e.stance(),true))weapon(p,v,e.stance(),true,light);p.popPose();}}
            for(int side:new int[]{-1,1})renderWing(p,v,light,side,t,e.skill()==VoidArchitectSkill.WINGS);
            // Tendrils branch from the corrupted forearm; anchored to its animation.
            p.pushPose();getParentModel().rightArm.translateAndRotate(p);p.translate(0,.42,0);
            for(int j=0;j<5;j++){float x=0,y=0,z=0;for(int i=1;i<=16;i++){float k=i/16F,nx=-k*(.35F+j*.105F)+.07F*Mth.sin(t*.10F+i*.4F+j),ny=k*(.55F+j*.12F)+.18F*Mth.sin(k*4+j),nz=.22F*Mth.sin(k*5+t*.07F+j);float thick=.10F*(1-k)+.025F;segment(p,v,x,y,z,nx,ny,nz,thick,BLACK,light);if(i%3==0)box(p,v,nx,ny,nz,thick*.65F,thick*.65F,thick*.65F,GLOW,15728880);x=nx;y=ny;z=nz;}}
            p.popPose();
        }

        private void renderDockedWeapon(PoseStack pose,VertexConsumer out,VoidArchitect e,int type,boolean left,float x,float y,float z,float dockAngle,float mix,int light){
            if(flying(e,type,left))return;
            var dockRotation=new org.joml.Quaternionf().rotationZ(dockAngle*Mth.DEG_TO_RAD);
            var position=new org.joml.Vector3f(x,y,z);
            if(type==0||type==5)position.add(dockRotation.transform(new org.joml.Vector3f((left?.14F:-.14F)*.68F,0,0)));
            if(mix>0){
                // Derive the target from the same animated hand transform used for held weapons.
                var handPose=new PoseStack();
                var arm=left?getParentModel().leftArm:getParentModel().rightArm;
                arm.translateAndRotate(handPose);
                handPose.translate(0,.65,-.10);
                handPose.mulPose(Axis.XP.rotationDegrees(-85));
                var hand=handPose.last().pose();
                position.lerp(hand.getTranslation(new org.joml.Vector3f()),mix);
                dockRotation.slerp(new org.joml.Quaternionf().setFromUnnormalized(hand),mix);
            }
            float size=Mth.lerp(mix,.68F,1F);
            pose.pushPose();pose.translate(position.x,position.y,position.z);
            pose.mulPose(dockRotation);pose.scale(size,size,size);
            weapon(pose,out,type,left,light);pose.popPose();
        }

        private void renderSeal(PoseStack pose,VertexConsumer out,int light,float age){
            pose.pushPose();
            pose.translate(0,-.52F,1.45F);
            pose.mulPose(Axis.ZP.rotationDegrees(age*.38F));
            int segments=28;
            for(int i=0;i<segments;i++){
                float a=i*Mth.TWO_PI/segments,b=((i+1)%segments)*Mth.TWO_PI/segments;
                sealFace(pose,out,light,GOLD,b,a,1.19F,1.08F,-.06F,-.06F,0,0,-1);
                sealFace(pose,out,light,EDGE,a,b,1.19F,1.08F,.06F,.06F,0,0,1);
                float mid=(i+.5F)*Mth.TWO_PI/segments;
                sealFace(pose,out,light,BLACK,a,b,1.19F,1.19F,-.06F,.06F,Mth.cos(mid),Mth.sin(mid),0);
                sealFace(pose,out,light,MOR,b,a,1.08F,1.08F,-.06F,.06F,-Mth.cos(mid),-Mth.sin(mid),0);
                if(i%7==0){
                    pose.pushPose();
                    pose.translate(Mth.cos(a)*1.135F,Mth.sin(a)*1.135F,0);
                    pose.mulPose(Axis.ZP.rotation(a+Mth.PI*.25F));
                    box(pose,out,0,0,0,.19F,.19F,.17F,GLOW,15728880);
                    pose.popPose();
                }
            }
            pose.popPose();
        }

        private void sealFace(PoseStack pose,VertexConsumer out,int light,int color,float a,float b,float outer,float inner,float front,float back,float nx,float ny,float nz){
            sealVertex(pose,out,light,color,a,outer,front,nx,ny,nz);
            sealVertex(pose,out,light,color,b,outer,front,nx,ny,nz);
            sealVertex(pose,out,light,color,b,inner,back,nx,ny,nz);
            sealVertex(pose,out,light,color,a,inner,back,nx,ny,nz);
        }

        private void sealVertex(PoseStack pose,VertexConsumer out,int light,int color,float angle,float radius,float z,float nx,float ny,float nz){
            out.addVertex(pose.last().pose(),Mth.cos(angle)*radius,Mth.sin(angle)*radius,z)
                .setColor((color>>16)&255,(color>>8)&255,color&255,255)
                .setUv(.5F,.5F).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light)
                .setNormal(pose.last(),nx,ny,nz);
        }

        private void renderWing(PoseStack pose,VertexConsumer out,int light,int side,float age,boolean striking){
            pose.pushPose();
            pose.translate(side*.20F,.35F,.18F);
            pose.mulPose(Axis.YP.rotationDegrees(side*((striking?10:29)+Mth.sin(age*.055F)*4)));
            segment(pose,out,0,0,0,side*.54F,-.46F,.14F,.19F,BLACK,light);
            segment(pose,out,side*.54F,-.46F,.14F,side*1.18F,-.85F,.28F,.16F,BLACK,light);
            segment(pose,out,side*1.18F,-.85F,.28F,side*1.73F,-1.03F,.32F,.09F,EDGE,light);
            for(int i=0;i<5;i++){
                float root=side*(.30F+i*.23F),top=-.26F-i*.13F,depth=.10F+i*.043F;
                float elbow=side*(.44F+i*.29F),bottom=.19F+i*.10F;
                float tip=elbow+side*.24F;
                segment(pose,out,root,top,depth,elbow,bottom,depth+.12F,.13F-i*.013F,BLACK,light);
                segment(pose,out,elbow,bottom,depth+.12F,tip,bottom+.32F,depth+.20F,.065F,EDGE,light);
                segment(pose,out,root,top+.11F,depth-.08F,elbow,bottom-.08F,depth+.04F,.022F,MOR,light);
            }
            pose.popPose();
        }
    }
    public static void register(EntityRenderersEvent.RegisterRenderers e){e.registerEntityRenderer(VoidArchitectContent.TYPE.get(),VoidArchitectRenderer::new);}
}
