package org.slavicmyths.burningislands.client;

import com.google.gson.JsonParser;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.resources.ResourceLocation;
import org.slavicmyths.burningislands.MagmaCombat.Action;
import org.slavicmyths.client.MobMotion;
import org.slavicmyths.entity.boss.nether.islands.IslandsMob;

/** Exact square C/v0.3 geometry and atlas. One shared baked quad array per part. */
public final class VentGolemTitanModel extends EntityModel<IslandsMob> {
    public static final ResourceLocation ATLAS=ResourceLocation.fromNamespaceAndPath("slavicmyths","textures/entity/burning_islands/vent_golem_titan.png");
    private static final ResourceLocation RIG=ResourceLocation.fromNamespaceAndPath("slavicmyths","burning_islands_rigs/vent_golem_titan.json");
    private static final String[] NAMES={"torso","head","shoulder","upper","forearm","fist","thigh","shin","foot","cloth","belt","link","spike"};
    private static final int[] INSTANCES={1,1,2,2,2,2,2,2,2,1,1,6,2};
    private static final int TORSO=0,HEAD=1,SHOULDER=2,UPPER=3,FOREARM=4,FIST=5,THIGH=6,SHIN=7,FOOT=8,CLOTH=9,BELT=10,LINK=11,SPIKE=12;
    private static final float PI=(float)Math.PI;
    private final float[][] mesh=new float[NAMES.length][];
    private float step,charge,death,hurt,seconds;

    public VentGolemTitanModel(){
        try(var reader=Minecraft.getInstance().getResourceManager().openAsReader(RIG)){
            var root=JsonParser.parseReader(reader).getAsJsonObject();
            var data=root.getAsJsonObject("meshes");
            int triangles=0;
            for(int i=0;i<NAMES.length;i++){
                var faces=data.getAsJsonArray(NAMES[i]);
                float[] vertices=new float[faces.size()*24];int n=0;
                for(var entry:faces){
                    var face=entry.getAsJsonArray();
                    if(face.size()!=24)throw new IllegalStateException("Invalid vent golem quad "+NAMES[i]);
                    for(var value:face)vertices[n++]=value.getAsFloat();
                }
                mesh[i]=vertices;
                triangles+=faces.size()*2*INSTANCES[i];
            }
            if(triangles!=584)throw new IllegalStateException("Vent golem triangle budget: "+triangles);
        }catch(java.io.IOException ex){throw new IllegalStateException("Missing vent golem titan rig",ex);}
    }
    private static float unit(float x){return Math.max(0,Math.min(1,x));}
    private static float sin(float x){return (float)Math.sin(x);}
    private static float cos(float x){return (float)Math.cos(x);}

    @Override public void setupAnim(IslandsMob e,float walk,float amount,float age,float yaw,float pitch){
        float partial=unit(age-e.tickCount);
        seconds=age/20F;
        death=e.deathTime>0?unit((e.deathTime+partial)/20F):0;
        step=sin(walk*.8F)*unit(amount)*(1-death);
        charge=e.action()==Action.CLAWS&&death==0
            ?MobMotion.envelope(e.actionTime(partial),Action.CLAWS.release,Action.CLAWS.duration):0;
        hurt=e.hurtTime>0?sin((e.hurtTime-partial)*1.1F)*unit(e.hurtTime/10F):0;
    }

    private void draw(int part,PoseStack pose,VertexConsumer out,int light,int overlay,int color){
        float[] f=mesh[part];var p=pose.last();
        for(int i=0;i<f.length;i+=24){
            // Stable face-local light floor; no second, overlapping emissive mesh.
            // Orange pixel patterns are in the same texture as the stone.
            int floor=switch((int)f[i+3]){
                case 3,4,11 -> 12;
                case 5,6,7,12,13,14 -> 7;
                default -> 0;
            };
            int packed=floor==0?light:LightTexture.pack(Math.max(LightTexture.block(light),floor),LightTexture.sky(light));
            for(int j=i+4;j<i+24;j+=5){
                out.addVertex(p.pose(),f[j],f[j+1],f[j+2]).setColor(color).setUv(f[j+3],f[j+4])
                    .setOverlay(overlay).setLight(packed).setNormal(p,f[i],f[i+1],f[i+2]);
            }
        }
    }

    @Override public void renderToBuffer(PoseStack pose,VertexConsumer out,int light,int overlay,int color){
        pose.pushPose();
        // Undo LivingEntityRenderer's model-origin offset; approved coordinates are
        // 16 pixels/block, +Y up, +Z forward. Keep vanilla body yaw, visibility and tint.
        pose.translate(0,1.501F,0);
        pose.scale(1/16F,-1/16F,-1/16F);
        pose.translate(0,Math.abs(step)*.45F+death*5,death*11);
        pose.mulPose(Axis.ZP.rotation(hurt*.06F));
        pose.mulPose(Axis.XP.rotation(-death*1.42F));

        draw(TORSO,pose,out,light,overlay,color);
        pose.pushPose();pose.translate(0,20,0);draw(BELT,pose,out,light,overlay,color);pose.popPose();
        pose.pushPose();pose.translate(0,36.25F,-.25F);
        pose.mulPose(Axis.YP.rotation(sin(seconds*.8F)*.055F*(1-death)));
        draw(HEAD,pose,out,light,overlay,color);pose.popPose();
        pose.pushPose();pose.translate(0,19.5F,5.02F);
        pose.mulPose(Axis.XP.rotation(-.12F-Math.abs(step)*.22F+sin(seconds*2)*.018F));
        draw(CLOTH,pose,out,light,overlay,color);pose.popPose();

        for(int side=-1;side<=1;side+=2){
            pose.pushPose();pose.translate(side*10F,34.8F,0);
            pose.mulPose(Axis.ZP.rotation(side*.065F));
            pose.mulPose(Axis.XP.rotation(-step*side*.31F-charge*(side==1?1.18F:.38F)));
            draw(SHOULDER,pose,out,light,overlay,color);draw(UPPER,pose,out,light,overlay,color);
            pose.translate(0,-8.6F,0);
            pose.mulPose(Axis.XP.rotation(-charge*(side==1?.70F:.25F)-.05F));
            draw(FOREARM,pose,out,light,overlay,color);
            pose.translate(0,-9.55F,0);draw(FIST,pose,out,light,overlay,color);
            pose.popPose();

            pose.pushPose();pose.translate(side*7.9F,36.8F,-3.1F);
            pose.mulPose(Axis.ZP.rotation(side*-.08F));
            draw(SPIKE,pose,out,light,overlay,color);pose.popPose();

            float thigh=step*side*.30F,knee=Math.max(0,-step*side)*.32F;
            pose.pushPose();pose.translate(side*4.65F,20.1F,0);
            pose.mulPose(Axis.XP.rotation(thigh));draw(THIGH,pose,out,light,overlay,color);
            pose.translate(0,-8.55F,0);pose.mulPose(Axis.XP.rotation(knee));
            draw(SHIN,pose,out,light,overlay,color);pose.popPose();

            float ankleY=20.1F-8.55F*cos(thigh)-8.25F*cos(thigh+knee);
            float ankleZ=-8.55F*sin(thigh)-8.25F*sin(thigh+knee);
            pose.pushPose();pose.translate(side*4.65F,ankleY,ankleZ);
            pose.mulPose(Axis.XP.rotation(step*side*.055F));
            draw(FOOT,pose,out,light,overlay,color);pose.popPose();

            pose.pushPose();pose.translate(side*7F,33.2F,6.85F);
            pose.mulPose(Axis.XP.rotation(-.045F+sin(seconds*3+side)*.038F+step*.035F));
            for(int j=0;j<3;j++){
                pose.pushPose();pose.translate(0,-j*2.80F,0);
                pose.mulPose(Axis.YP.rotation(PI*.29F+(j%2==0?0:PI/2)));
                pose.scale(1,1.22F,1);draw(LINK,pose,out,light,overlay,color);pose.popPose();
            }
            pose.popPose();
        }
        pose.popPose();
    }
}
