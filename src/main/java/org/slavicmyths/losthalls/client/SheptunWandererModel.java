package org.slavicmyths.losthalls.client;

import com.google.gson.JsonParser;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.resources.ResourceLocation;
import org.slavicmyths.client.MobMotion;
import org.slavicmyths.losthalls.HallsMob;

/** B: Ruin Wanderer. Twelve reusable meshes, one atlas, no overlapping glow layer. */
public final class SheptunWandererModel extends EntityModel<HallsMob> {
    public static final ResourceLocation ATLAS=ResourceLocation.fromNamespaceAndPath("slavicmyths","textures/entity/lost_halls/sheptun_wanderer.png");
    private static final ResourceLocation RIG=ResourceLocation.fromNamespaceAndPath("slavicmyths","lost_halls_rigs/sheptun_wanderer.json");
    private static final String[] NAMES={"torso","hood","collar","robe","shoulder","upper","forearm","hand","frontTail","sideTail","backTail","sleeveTail"};
    private static final int[] INSTANCES={1,1,1,1,2,2,2,2,1,2,2,2};
    private static final int TORSO=0,HOOD=1,COLLAR=2,ROBE=3,SHOULDER=4,UPPER=5,FOREARM=6,HAND=7,FRONT=8,SIDE=9,BACK=10,SLEEVE=11;
    private static final float DEG=(float)Math.PI/180F;
    private final float[][] mesh=new float[NAMES.length][];
    private float age,move,step,wind,recoil,hurt,death,look,lookPitch;
    private int variant;

    public SheptunWandererModel(){
        try(var reader=Minecraft.getInstance().getResourceManager().openAsReader(RIG)){
            var data=JsonParser.parseReader(reader).getAsJsonObject().getAsJsonObject("meshes");
            int triangles=0;
            for(int i=0;i<NAMES.length;i++){
                var faces=data.getAsJsonArray(NAMES[i]);
                float[] vertices=new float[faces.size()*24];int n=0;
                for(var entry:faces){
                    var face=entry.getAsJsonArray();
                    if(face.size()!=24)throw new IllegalStateException("Invalid Sheptun quad "+NAMES[i]);
                    for(var value:face)vertices[n++]=value.getAsFloat();
                }
                mesh[i]=vertices;
                triangles+=faces.size()*2*INSTANCES[i];
            }
            if(triangles!=532)throw new IllegalStateException("Sheptun triangle budget: "+triangles);
        }catch(java.io.IOException ex){throw new IllegalStateException("Missing Sheptun wanderer rig",ex);}
    }

    private static float unit(float x){return Math.max(0,Math.min(1,x));}
    private static float sin(float x){return (float)Math.sin(x);}

    @Override public void setupAnim(HallsMob e,float walk,float amount,float tickAge,float yaw,float pitch){
        float partial=unit(tickAge-e.tickCount);
        age=tickAge/20F;
        variant=Math.floorMod(e.variant(),4);
        death=e.deathTime>0?unit((e.deathTime+partial)/20F):0;
        move=unit(amount)*(1-death);
        step=sin(walk*.65F)*move;
        float cast=e.cast()==0||death>0?0:e.castTime(partial);
        wind=MobMotion.envelope(cast,16,30);
        recoil=cast>=16&&cast<24?sin((cast-16)*(float)Math.PI/8F):0;
        hurt=e.hurtTime>0?sin((e.hurtTime-partial)*1.1F)*unit(e.hurtTime/10F):0;
        look=-Math.clamp(yaw,-25F,25F)*DEG*(1-death);
        lookPitch=Math.clamp(pitch,-10F,10F)*DEG*(1-death);
    }

    private void draw(int part,PoseStack pose,VertexConsumer out,int light,int overlay,int color){
        float[] f=mesh[part];var p=pose.last();
        for(int i=0;i<f.length;i+=24){
            int mat=(int)f[i+3];
            // Variant is a fixed synced value, not time-dependent colour or material.
            // Eye, rune and hem tiles share the atlas; the stone-dark cloth never changes.
            float dv=mat>=16?variant/8F:0;
            int packed=mat==16?LightTexture.FULL_BRIGHT:mat==17||mat==18
                ?LightTexture.pack(Math.max(6,LightTexture.block(light)),LightTexture.sky(light)):light;
            for(int j=i+4;j<i+24;j+=5){
                out.addVertex(p.pose(),f[j],f[j+1],f[j+2]).setColor(color)
                    .setUv(f[j+3],f[j+4]+dv).setOverlay(overlay).setLight(packed)
                    .setNormal(p,f[i],f[i+1],f[i+2]);
            }
        }
    }

    @Override public void renderToBuffer(PoseStack pose,VertexConsumer out,int light,int overlay,int color){
        pose.pushPose();
        // LivingEntityRenderer uses the vanilla inverted model origin. This rig is
        // authored in 16 pixels/block, Y up, Z forward, with its foot point at zero.
        pose.translate(0,1.501F,0);
        pose.scale(1/16F,-1/16F,-1/16F);
        pose.translate(0,.27F*sin(age*2F)*(1-death)-death*5F,0);
        pose.mulPose(Axis.ZP.rotation(.04F*hurt));
        pose.mulPose(Axis.XP.rotation(.075F*move-.08F*wind+.12F*recoil+.45F*death));

        pose.pushPose();pose.translate(0,15.2F,0);draw(TORSO,pose,out,light,overlay,color);pose.popPose();
        pose.pushPose();pose.translate(0,15.9F,-.15F);draw(ROBE,pose,out,light,overlay,color);pose.popPose();
        pose.pushPose();pose.translate(0,27F,.05F);
        pose.mulPose(Axis.YP.rotation(sin(age*.8F)*.055F+look));
        pose.mulPose(Axis.XP.rotation(lookPitch));
        pose.mulPose(Axis.ZP.rotation(sin(age*1.1F)*.025F));
        draw(HOOD,pose,out,light,overlay,color);pose.popPose();
        pose.pushPose();pose.translate(0,27F,0);draw(COLLAR,pose,out,light,overlay,color);pose.popPose();

        pose.pushPose();pose.translate(0,16.75F,3.73F);
        pose.mulPose(Axis.XP.rotation(-.035F+sin(age*2.1F)*.035F+move*.12F));
        draw(FRONT,pose,out,light,overlay,color);pose.popPose();

        for(int side=-1;side<=1;side+=2){
            pose.pushPose();pose.translate(side*3.43F,15.9F,2.65F);
            pose.mulPose(Axis.ZP.rotation(side*.12F));
            pose.mulPose(Axis.YP.rotation(side*.55F));
            pose.mulPose(Axis.XP.rotation(.05F+sin(age*2.2F+side)*.05F+move*.13F));
            draw(SIDE,pose,out,light,overlay,color);pose.popPose();

            pose.pushPose();pose.translate(side*2.45F,16.6F,-3.42F);
            pose.mulPose(Axis.ZP.rotation(-side*.11F));
            pose.mulPose(Axis.YP.rotation(side*.15F));
            pose.mulPose(Axis.XP.rotation(.08F+sin(age*2F+side)*.05F-move*.22F));
            draw(BACK,pose,out,light,overlay,color);pose.popPose();

            // Shared arm mesh, local elbow and wrist hinges. Both arms move, the
            // dominant hand reaches forward at the existing projectile release tick.
            pose.pushPose();pose.translate(side*6.45F,28.1F,0);
            pose.mulPose(Axis.ZP.rotation(side*(.13F+.1F*wind+sin(age*1.8F+side)*.025F)));
            pose.mulPose(Axis.XP.rotation(.06F+step*side*.16F-(side==1?1.31F:.48F)*wind+.28F*recoil));
            draw(SHOULDER,pose,out,light,overlay,color);draw(UPPER,pose,out,light,overlay,color);
            pose.translate(0,-8.1F,0);
            pose.mulPose(Axis.XP.rotation(.12F-wind*(side==1?.44F:.20F)));
            draw(FOREARM,pose,out,light,overlay,color);

            pose.pushPose();pose.translate(0,-8.25F,0);
            pose.mulPose(Axis.XP.rotation(.06F-wind*.18F));
            draw(HAND,pose,out,light,overlay,color);pose.popPose();

            pose.pushPose();pose.translate(side*1.25F,-6.2F,-1.15F);
            pose.mulPose(Axis.ZP.rotation(side*.12F));
            pose.mulPose(Axis.XP.rotation(-.08F+sin(age*2.4F+side)*.07F));
            draw(SLEEVE,pose,out,light,overlay,color);pose.popPose();
            pose.popPose();
        }
        pose.popPose();
    }
}
