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
    private static float smooth(float x){x=Mth.clamp(x,0,1);return x*x*(3-2*x);}
    private static float pulse(float t,int... hits){float p=0;for(int hit:hits)p=Math.max(p,smooth(1-Math.abs(t-hit)/5F));return p;}
    private static float impact(VoidArchitectSkill s,float t){return switch(s){
        case DAGGER_COMBO->pulse(t,12,19,26,33);case BACKSTAB->pulse(t,23);case DAGGER_THROW->pulse(t,16,24);
        case SWORD_SWEEP->pulse(t,16,28);case SWORD_WAVE,AXE_THROW,HAMMER_WAVE->pulse(t,20);case PARRY->pulse(t,32);
        case HAMMER_LIFT,AXE_SPIN,AXE_BREAK,SPEAR_THROW->pulse(t,22);case HAMMER_CRUSH->pulse(t,28);
        case SPEAR_RUSH->smooth((t-8)/4F)*smooth((29-t)/4F);case SPEAR_THRUST->pulse(t,15,25,35);
        case STAFF_BEAM->pulse(t,18,30,42,54);case STAFF_RIFT->pulse(t,34);case STAFF_TRAP->pulse(t,40);
        case TENTACLES->pulse(t,32);case HOMING->pulse(t,16,24,32);case WINGS->pulse(t,25);
        case ARSENAL->pulse(t,24,32,40,48,56,64,72,80);case MOR_STORM->pulse(t,32,48,64,80,96);case COLLAPSE->pulse(t,80);default->0;};}
    private static final class DirectorModel extends PlayerModel<VoidArchitect>{
        DirectorModel(EntityRendererProvider.Context c){super(c.bakeLayer(ModelLayers.PLAYER),false);}
        @Override public void setupAnim(VoidArchitect e,float limb,float amount,float time,float yaw,float pitch){
            super.setupAnim(e,limb,amount,time,yaw,pitch);
            var s=e.skill();float tick=e.skillTick()+time-e.tickCount,q=Mth.clamp(tick/s.duration,0,1);
            float h=smooth(tick/8F)*smooth((s.duration-tick)/7F),hit=impact(s,tick);
            if(s==VoidArchitectSkill.SWITCH){rightArm.xRot=-.55F*h;leftArm.xRot=-.55F*h;rightArm.zRot=.30F*h;leftArm.zRot=-.30F*h;}
            else if(s.attack()){
                switch(s){
                    case DAGGER_COMBO->{rightArm.xRot=-.65F*h-1.3F*pulse(tick,12,19);leftArm.xRot=-.65F*h-1.3F*pulse(tick,26,33);body.yRot=.22F*(pulse(tick,12,26)-pulse(tick,19,33));}
                    case BACKSTAB,DAGGER_THROW->{rightArm.xRot=-1.3F*h-.65F*hit;leftArm.xRot=-.5F*h-.9F*pulse(tick,24);body.yRot=.3F*hit;}
                    case SWORD_SWEEP,SWORD_WAVE->{rightArm.xRot=-.85F*h-.65F*hit;rightArm.zRot=.7F*h-.75F*hit;body.yRot=-.55F*h+.95F*hit;}
                    case PARRY->{rightArm.xRot=-1.05F*h-.85F*hit;rightArm.zRot=.85F*h;leftArm.xRot=-.65F*h;body.yRot=.2F*hit;}
                    case HAMMER_LIFT,HAMMER_CRUSH,HAMMER_WAVE->{rightArm.xRot=-2.6F*h+1.65F*hit;leftArm.xRot=-1.1F*h;body.xRot=-.17F*h+.38F*hit;}
                    case AXE_SPIN,AXE_BREAK,AXE_THROW->{rightArm.xRot=-1.65F*h-.25F*hit;rightArm.zRot=.75F*h-.95F*hit;body.yRot=-.4F*h+.8F*hit;}
                    case SPEAR_RUSH,SPEAR_THRUST,SPEAR_THROW->{rightArm.xRot=-.7F*h-1.25F*hit;leftArm.xRot=-.55F*h;body.xRot=.20F*h+.18F*hit;}
                    case STAFF_BEAM,STAFF_RIFT,STAFF_TRAP->{rightArm.xRot=-1.5F*h-.2F*hit;leftArm.xRot=-.7F*h;leftArm.zRot=-.45F*h;body.xRot=-.08F*h;}
                    case TENTACLES->{rightArm.xRot=-1.15F*h-.65F*hit;rightArm.zRot=.75F*h;leftArm.xRot=-.2F*h;}
                    case HOMING->{rightArm.xRot=-1.05F*h-.65F*hit;leftArm.xRot=-.9F*h-.35F*hit;}
                    case WINGS->{rightArm.zRot=.95F*h;leftArm.zRot=-.95F*h;body.xRot=-.20F*h+.2F*hit;}
                    case ARSENAL->{rightArm.xRot=-1.3F*h-.3F*hit;leftArm.xRot=-1.3F*h;rightArm.zRot=.65F*h;leftArm.zRot=-.65F*h;}
                    case MOR_STORM->{rightArm.xRot=-1.7F*h;leftArm.xRot=-1.7F*h-.3F*hit;rightArm.zRot=.40F*h;leftArm.zRot=-.40F*h;body.xRot=-.16F*h+.2F*hit;}
                    case COLLAPSE->{rightArm.xRot=-1.9F*h+.85F*hit;leftArm.xRot=-1.9F*h+.85F*hit;rightArm.zRot=.25F*h;leftArm.zRot=-.25F*h;body.xRot=.35F*hit;}
                    default->{}
                }
            }
            if(s.attack()){
                var torso=EndBossPoseAttachment.torso(body);
                EndBossPoseAttachment.attach(torso,rightArm,-5,2,0);
                EndBossPoseAttachment.attach(torso,leftArm,5,2,0);
                EndBossPoseAttachment.attach(torso,rightLeg,-1.9F,12,0);
                EndBossPoseAttachment.attach(torso,leftLeg,1.9F,12,0);
            }
            jacket.copyFrom(body);rightSleeve.copyFrom(rightArm);leftSleeve.copyFrom(leftArm);
            rightPants.copyFrom(rightLeg);leftPants.copyFrom(leftLeg);
        }
    }
    private static final class ArsenalLayer extends RenderLayer<VoidArchitect,PlayerModel<VoidArchitect>> {
        private static final int[][] C={{-1,-1,-1},{1,-1,-1},{1,1,-1},{-1,1,-1},{-1,-1,1},{1,-1,1},{1,1,1},{-1,1,1}},F={{0,3,2,1},{4,5,6,7},{0,4,7,3},{1,2,6,5},{0,1,5,4},{3,7,6,2}},N={{0,0,-1},{0,0,1},{-1,0,0},{1,0,0},{0,-1,0},{0,1,0}};
        private static final int BLACK=0x211329,MOR=0x48205b,GLOW=0xad39df,EDGE=0x765086,GOLD=0xaf8a51;
        private final EndBossWingRig wings=new EndBossWingRig("architect");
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
            // Eight distinct physical weapons have permanent phase slots. The active set leaves its slots
            // empty, not compressed; returning or switching weapons interpolate from those exact slots.
            for(int i=0;i<6;i++){
                boolean switching=e.skill()==VoidArchitectSkill.SWITCH;
                if(!switching&&i==e.stance())continue;
                float mix=switching?(i==e.stance()?q:i==e.previousStance()?1-q:0):0;
                mix=mix*mix*(3-2*mix);
                int slot=i==0?0:i==5?6:i+1;
                renderOrbitWeapon(p,v,e,i,false,slot,partial,mix,light);
                if(i==0||i==5)renderOrbitWeapon(p,v,e,i,true,slot+1,partial,mix,light);
            }
            if(e.skill()!=VoidArchitectSkill.SWITCH){var m=getParentModel();p.pushPose();m.rightArm.translateAndRotate(p);p.translate(0,.65,-.10);p.mulPose(Axis.XP.rotationDegrees(-85));if(!flying(e,e.stance(),false))weapon(p,v,e.stance(),false,light);p.popPose();if(e.stance()==0||e.stance()==5){p.pushPose();m.leftArm.translateAndRotate(p);p.translate(0,.65,-.10);p.mulPose(Axis.XP.rotationDegrees(-85));if(!flying(e,e.stance(),true))weapon(p,v,e.stance(),true,light);p.popPose();}}
            p.pushPose();getParentModel().body.translateAndRotate(p);p.translate(0,1.5F,0);p.scale(1F/16,-1F/16,-1F/16);
            float wingCast=e.skill()==VoidArchitectSkill.WINGS?Mth.sin(Mth.clamp((e.skillTick()+partial)/e.skill().duration,0F,1F)*Mth.PI):0F;
            wings.render(p,v,light,t,wingCast,false,1,0,impact(e.skill(),e.skillTick()+partial)*(e.skill()==VoidArchitectSkill.WINGS?1F:.2F));
            p.popPose();
            // Tendrils branch from the corrupted forearm; anchored to its animation.
            p.pushPose();getParentModel().rightArm.translateAndRotate(p);p.translate(0,.42,0);
            for(int j=0;j<5;j++){float x=0,y=0,z=0;for(int i=1;i<=16;i++){float k=i/16F,nx=-k*(.35F+j*.105F)+.07F*Mth.sin(t*.10F+i*.4F+j),ny=k*(.55F+j*.12F)+.18F*Mth.sin(k*4+j),nz=.22F*Mth.sin(k*5+t*.07F+j);float thick=.10F*(1-k)+.025F;segment(p,v,x,y,z,nx,ny,nz,thick,BLACK,light);if(i%3==0)box(p,v,nx,ny,nz,thick*.65F,thick*.65F,thick*.65F,GLOW,15728880);x=nx;y=ny;z=nz;}}
            p.popPose();
        }

        private void renderOrbitWeapon(PoseStack pose,VertexConsumer out,VoidArchitect e,int type,boolean left,int slot,float partial,float mix,int light){
            double angle=((e.level().getGameTime()+partial)*.0275D+slot*Math.PI/4D)%(Math.PI*2D);
            float x=(float)Math.cos(angle)*2.4375F,y=1.5F-(29F+(float)Math.sin(angle)*22F)/16F,z=1.5F;
            float dockAngle=(float)Math.toDegrees(angle)-90F;
            if(flying(e,type,left))return;
            var dockRotation=new org.joml.Quaternionf().rotationZ(dockAngle*Mth.DEG_TO_RAD);
            var position=new org.joml.Vector3f(x,y,z);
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

    }
    public static void register(EntityRenderersEvent.RegisterRenderers e){e.registerEntityRenderer(VoidArchitectContent.TYPE.get(),VoidArchitectRenderer::new);}
}
