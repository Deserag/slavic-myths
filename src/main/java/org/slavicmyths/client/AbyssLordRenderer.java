package org.slavicmyths.client;

import com.mojang.blaze3d.vertex.*;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.slavicmyths.entity.boss.marine.abyss.*;

/** Baked surface meshes, hierarchical transforms only at render time. */
public final class AbyssLordRenderer extends EntityRenderer<AbyssLord> {
    private static final ResourceLocation SURFACE=ResourceLocation.fromNamespaceAndPath("slavicmyths","textures/entity/mor/abyss_white.png");
    private final AbyssLordMesh torso=AbyssLordMesh.torso(),head=AbyssLordMesh.head(),lower=AbyssLordMesh.lower(),
        arm=AbyssLordMesh.upperArm(),fore=AbyssLordMesh.forearm(),trident=AbyssLordMesh.trident();
    private final AbyssLordMesh[] hair=new AbyssLordMesh[7],cloth=new AbyssLordMesh[8],segments=new AbyssLordMesh[8];
    public AbyssLordRenderer(EntityRendererProvider.Context context){
        super(context);shadowRadius=1.6F;
        for(int i=0;i<hair.length;i++)hair[i]=AbyssLordMesh.hair(i);
        for(int i=0;i<cloth.length;i++)cloth[i]=AbyssLordMesh.skirt(i);
        for(int i=0;i<segments.length;i++)segments[i]=AbyssLordMesh.tentacle(i);
    }
    private static float sin(double n){return (float)Math.sin(n);}
    @Override public ResourceLocation getTextureLocation(AbyssLord entity){return SURFACE;}
    @Override public boolean shouldRender(AbyssLord e,Frustum f,double x,double y,double z){
        return e.shouldRender(x,y,z)&&f.isVisible(e.getBoundingBox().inflate(9,5,9));
    }
    @Override public void render(AbyssLord e,float yaw,float partial,PoseStack pose,MultiBufferSource buffers,int light){
        if(e.isInvisible()){super.render(e,yaw,partial,pose,buffers,light);return;}
        float age=e.tickCount+partial,corrupt=(e.phase()-1)/3F;
        AbyssSkill s=e.skill();float t=e.skillTick()+partial;
        float wind=s==AbyssSkill.NONE?0:Math.clamp(t/Math.max(1,s.warn),0,1);
        float active=s==AbyssSkill.NONE?0:t<s.warn?0:t<s.warn+s.active?sin(Math.PI*Math.clamp((t-s.warn)/Math.max(1,s.active),0,1)):0;
        float recover=s==AbyssSkill.NONE?0:t>s.warn+s.active?Math.clamp(1-(t-s.warn-s.active)/24,0,1):1;
        float attack=(wind*.35F+active*.65F)*recover;
        boolean tridentAttack=s==AbyssSkill.SWEEP||s==AbyssSkill.TRIDENTS||s==AbyssSkill.FLOOR_WAVE||s==AbyssSkill.GRAB||s==AbyssSkill.EXECUTION||s==AbyssSkill.STORM;
        var out=buffers.getBuffer(RenderType.entityCutoutNoCull(SURFACE));
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(-Mth.rotLerp(partial,e.yBodyRotO,e.yBodyRot)));
        pose.translate(0,sin(age*.06)*.06,0);
        if(e.deathTime>0){float d=Math.min(1,(e.deathTime+partial)/55);pose.mulPose(Axis.ZP.rotationDegrees(d*82));pose.translate(0,-d*.7,0);}
        pose.scale(.125F,.125F,.125F);
        pose.pushPose();pose.mulPose(Axis.ZP.rotationDegrees(sin(age*.06)*1.5F+(tridentAttack?-attack*8:attack*4)));
        lower.render(pose,out,light,corrupt);torso.render(pose,out,light,corrupt);
        for(int i=0;i<cloth.length;i++){
            double a=i*Math.PI/4;pose.pushPose();pose.translate(Math.sin(a)*8,25,Math.cos(a)*5);
            pose.mulPose(Axis.YP.rotationDegrees(i*45F));
            pose.mulPose(Axis.XP.rotationDegrees(-8+sin(age*.085+i*.8)*7-attack*8));
            cloth[i].render(pose,out,light,corrupt);pose.popPose();
        }
        pose.pushPose();pose.translate(0,48,0);pose.mulPose(Axis.XP.rotationDegrees(-3-attack*6));
        head.render(pose,out,light,corrupt);
        for(int i=0;i<hair.length;i++){pose.pushPose();pose.translate((i-3)*1.5,8,-4);pose.mulPose(Axis.XP.rotationDegrees(-17+sin(age*.09-i*.6)*13));pose.mulPose(Axis.ZP.rotationDegrees((i-3)*7));hair[i].render(pose,out,light,corrupt);pose.popPose();}
        pose.popPose();
        // Surviving arm: shoulder, elbow and weapon move as one articulated chain.
        pose.pushPose();pose.translate(-15,46,0);pose.mulPose(Axis.ZP.rotationDegrees(-23-(tridentAttack?attack*50:0)));
        pose.mulPose(Axis.XP.rotationDegrees(-12-(tridentAttack?attack*65:sin(age*.07)*5)));
        arm.render(pose,out,light,corrupt);pose.translate(0,-14,0);pose.mulPose(Axis.XP.rotationDegrees(-37+(tridentAttack?active*60:0)));
        fore.render(pose,out,light,corrupt);pose.translate(0,-12,3);pose.mulPose(Axis.XP.rotationDegrees(48+(tridentAttack?active*28:0)));trident.render(pose,out,light,corrupt);pose.popPose();
        // Six independent chains, each with eight animated volumetric segments.
        for(int k=0;k<6;k++){
            pose.pushPose();pose.translate(11,31+k*2.7,k%2==0?1:-3);
            pose.mulPose(Axis.ZP.rotationDegrees(-65-(k-2.5F)*15));
            pose.mulPose(Axis.XP.rotationDegrees((k%3-1)*25));
            for(int j=0;j<segments.length;j++){
                float lash=(s.phase>=2?attack:0)*(22+corrupt*20);
                pose.mulPose(Axis.ZP.rotationDegrees(7+sin(age*.12-k*.8-j*.6)*(10+corrupt*5)+lash*sin(j*.65+k)));
                pose.mulPose(Axis.XP.rotationDegrees(sin(age*.085+j*.55+k)*9+active*10));
                segments[j].render(pose,out,light,corrupt);
                pose.translate(0,5,0);
            }
            pose.popPose();
        }
        pose.popPose();pose.popPose();super.render(e,yaw,partial,pose,buffers,light);
    }
}
