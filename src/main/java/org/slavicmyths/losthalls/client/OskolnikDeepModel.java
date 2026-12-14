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

/** Deep Shardling C: 11 reusable closed meshes, 296 quads / 592 triangles. */
public final class OskolnikDeepModel extends EntityModel<HallsMob> {
    public static final ResourceLocation ATLAS=ResourceLocation.fromNamespaceAndPath("slavicmyths","textures/entity/lost_halls/oskolnik_deep.png");
    private static final ResourceLocation RIG=ResourceLocation.fromNamespaceAndPath("slavicmyths","lost_halls_rigs/oskolnik_deep.json");
    private static final String[] NAMES={"torso","hips","head","shoulder","upper","forearm","hand","thigh","shin","foot","crystal"};
    private static final int[] INSTANCES={1,1,1,2,2,2,2,2,2,2,11};
    private static final int TORSO=0,HIPS=1,HEAD=2,SHOULDER=3,UPPER=4,FOREARM=5,HAND=6,THIGH=7,SHIN=8,FOOT=9,CRYSTAL=10;
    private static final float PI=(float)Math.PI,DEG=PI/180F;
    private final float[][] meshes=new float[NAMES.length][];
    private float age,move,step,wind,recoil,hurt,death,look,lookPitch;

    public OskolnikDeepModel(){
        try(var reader=Minecraft.getInstance().getResourceManager().openAsReader(RIG)){
            var data=JsonParser.parseReader(reader).getAsJsonObject().getAsJsonObject("meshes");
            int triangles=0;
            for(int i=0;i<NAMES.length;i++){
                var faces=data.getAsJsonArray(NAMES[i]);
                float[] vertices=new float[faces.size()*24];int n=0;
                for(var entry:faces){
                    var face=entry.getAsJsonArray();
                    if(face.size()!=24)throw new IllegalStateException("Invalid Oskolnik quad "+NAMES[i]);
                    for(var value:face)vertices[n++]=value.getAsFloat();
                }
                meshes[i]=vertices;
                triangles+=faces.size()*2*INSTANCES[i];
            }
            if(triangles!=592)throw new IllegalStateException("Oskolnik triangle budget: "+triangles);
        }catch(java.io.IOException ex){throw new IllegalStateException("Missing Oskolnik deep rig",ex);}
    }
    private static float unit(float x){return Math.max(0,Math.min(1,x));}
    private static float sin(float x){return (float)Math.sin(x);}
    private static float cos(float x){return (float)Math.cos(x);}

    @Override public void setupAnim(HallsMob e,float walk,float amount,float tickAge,float yaw,float pitch){
        float partial=unit(tickAge-e.tickCount);
        age=tickAge/20F;
        death=e.deathTime>0?unit((e.deathTime+partial)/20F):0;
        move=unit(amount)*(1-death);
        step=sin(walk*.65F)*move;
        float cast=e.cast()==0||death>0?0:e.castTime(partial);
        wind=MobMotion.envelope(cast,16,30);
        recoil=cast>=16&&cast<24?sin((cast-16)*PI/8F):0;
        hurt=e.hurtTime>0?sin((e.hurtTime-partial)*1.1F)*unit(e.hurtTime/10F):0;
        look=-Math.clamp(yaw,-25F,25F)*DEG*(1-death);
        lookPitch=Math.clamp(pitch,-10F,10F)*DEG*(1-death);
    }
    private void draw(int part,PoseStack pose,VertexConsumer out,int light,int overlay,int color){
        float[] f=meshes[part];var p=pose.last();
        for(int i=0;i<f.length;i+=24){
            int mat=(int)f[i+3];
            // Static material illumination. No second coplanar emissive pass.
            int floor=switch(mat){case 4,7,8->15;case 3,5,10,11->7;default->0;};
            int packed=floor==15?LightTexture.FULL_BRIGHT:floor==0?light:
                LightTexture.pack(Math.max(floor,LightTexture.block(light)),LightTexture.sky(light));
            for(int j=i+4;j<i+24;j+=5){
                out.addVertex(p.pose(),f[j],f[j+1],f[j+2]).setColor(color)
                    .setUv(f[j+3],f[j+4]).setOverlay(overlay).setLight(packed)
                    .setNormal(p,f[i],f[i+1],f[i+2]);
            }
        }
    }
    private void crystal(PoseStack pose,VertexConsumer out,int light,int overlay,int color,
                         float x,float y,float z,float width,float height,float depth,float rx,float rz){
        pose.pushPose();pose.translate(x,y,z);
        pose.mulPose(Axis.ZP.rotation(rz));pose.mulPose(Axis.XP.rotation(rx));
        pose.scale(width,height,depth);
        draw(CRYSTAL,pose,out,light,overlay,color);pose.popPose();
    }
    @Override public void renderToBuffer(PoseStack pose,VertexConsumer out,int light,int overlay,int color){
        pose.pushPose();
        // Cancel vanilla model origin, retaining standard living-entity yaw.
        // Authored at 16 pixels per block, positive Y up and Z forward.
        pose.translate(0,1.501F,0);
        pose.scale(1/16F,-1/16F,-1/16F);
        pose.translate(0,.15F*sin(age*2F)*(1-death)-death*4F,death*5F);
        pose.mulPose(Axis.ZP.rotation(hurt*.035F));
        pose.mulPose(Axis.XP.rotation(.04F*move-.06F*wind+.09F*recoil-.85F*death));

        pose.pushPose();pose.translate(0,18.3F,0);draw(TORSO,pose,out,light,overlay,color);pose.popPose();
        pose.pushPose();pose.translate(0,17.3F,0);draw(HIPS,pose,out,light,overlay,color);pose.popPose();
        pose.pushPose();pose.translate(0,31.9F,1.1F);
        pose.mulPose(Axis.YP.rotation(look));pose.mulPose(Axis.XP.rotation(lookPitch));
        draw(HEAD,pose,out,light,overlay,color);pose.popPose();
        crystal(pose,out,light,overlay,color,.2F,26.8F,5.5F,2.05F,6.3F,1.8F,.15F,PI-.13F);

        for(int side=-1;side<=1;side+=2){
            pose.pushPose();pose.translate(side*10.15F,30.5F,0);
            pose.mulPose(Axis.ZP.rotation(side*(.12F+wind*.10F)));
            pose.mulPose(Axis.XP.rotation(.055F+step*side*.22F-wind*(side==1?1.22F:.97F)+recoil*.16F));
            draw(SHOULDER,pose,out,light,overlay,color);draw(UPPER,pose,out,light,overlay,color);
            crystal(pose,out,light,overlay,color,side*1.6F,1.8F,-2.3F,2.2F,side==1?10.3F:8.7F,2F,-.22F,-side*.31F);
            crystal(pose,out,light,overlay,color,side*3.1F,.2F,-.4F,1.35F,5.2F,1.25F,-.11F,-side*.67F);

            pose.translate(0,-7.6F,0);pose.mulPose(Axis.XP.rotation(-.08F-wind*.36F));
            draw(FOREARM,pose,out,light,overlay,color);
            pose.pushPose();pose.translate(0,-8.8F,0);draw(HAND,pose,out,light,overlay,color);pose.popPose();
            crystal(pose,out,light,overlay,color,side*3.3F,-4.6F,.6F,1.8F,8.3F,1.7F,-.19F,-side*.22F);
            crystal(pose,out,light,overlay,color,side*2.35F,-8.4F,2.3F,1.25F,4.9F,1.1F,.15F,PI-side*.25F);
            pose.popPose();

            float thigh=step*side*.29F,knee=Math.max(0,-step*side)*.32F;
            pose.pushPose();pose.translate(side*4.5F,15.9F,0);
            pose.mulPose(Axis.XP.rotation(thigh));draw(THIGH,pose,out,light,overlay,color);
            pose.translate(0,-6.5F,0);pose.mulPose(Axis.XP.rotation(knee));draw(SHIN,pose,out,light,overlay,color);
            crystal(pose,out,light,overlay,color,side*2.65F,-2.3F,3.5F,1.1F,4F,1F,.22F,-side*.30F);
            pose.popPose();
            float ankleY=15.9F-6.5F*cos(thigh)-6.1F*cos(thigh+knee);
            float ankleZ=-6.5F*sin(thigh)-6.1F*sin(thigh+knee);
            pose.pushPose();pose.translate(side*4.5F,ankleY,ankleZ);draw(FOOT,pose,out,light,overlay,color);pose.popPose();
        }
        pose.popPose();
    }
}
