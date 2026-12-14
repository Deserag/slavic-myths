package org.slavicmyths.burningislands.client;

import com.google.gson.JsonParser;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix3f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.slavicmyths.burningislands.MagmaCombat.Action;
import org.slavicmyths.entity.boss.nether.islands.IslandsMob;

/** Approved B/low rig: eight shared immutable quad meshes; 296 quads / 592 triangles per crab.
 * Positive Y is up, positive Z is forward; coordinates are the approved HTML model's pixels. */
public final class SlagCrabRenderer extends EntityRenderer<IslandsMob> {
    private static final ResourceLocation ATLAS=ResourceLocation.fromNamespaceAndPath("slavicmyths","textures/entity/burning_islands/slag_crab_low.png");
    private static final ResourceLocation RIG=ResourceLocation.fromNamespaceAndPath("slavicmyths","burning_islands_rigs/slag_crab_low.json");
    private static final float SCALE=.86F/16F, PI=(float)Math.PI;
    private static final int BODY=0,UPPER=1,MIDDLE=2,FOOT=3,ARM=4,PALM=5,JAW_UP=6,JAW_DOWN=7;
    private static final String[] NAMES={"body","upper","middle","foot","clawArm","palm","jawUpper","jawLower"};
    private static final int[] INSTANCES={1,8,8,8,4,2,2,2};
    private final float[][] mesh=new float[8][];
    private final Vector3f axisX=new Vector3f(),axisY=new Vector3f(),axisZ=new Vector3f();
    private final Matrix3f basis=new Matrix3f();
    private final Quaternionf rotation=new Quaternionf();

    public SlagCrabRenderer(EntityRendererProvider.Context context){
        super(context); shadowRadius=.6F;
        // The entity renderer is shared by all crabs and recreated on resource reload.
        try(var reader=Minecraft.getInstance().getResourceManager().openAsReader(RIG)){
            var root=JsonParser.parseReader(reader).getAsJsonObject();
            var data=root.getAsJsonObject("meshes");
            int triangles=0;
            for(int i=0;i<NAMES.length;i++){
                var faces=data.getAsJsonArray(NAMES[i]);
                float[] vertices=new float[faces.size()*24]; int n=0;
                for(var entry:faces){var face=entry.getAsJsonArray();if(face.size()!=24)throw new IllegalStateException("Invalid slag crab quad");for(var value:face)vertices[n++]=value.getAsFloat();}
                mesh[i]=vertices; triangles+=faces.size()*2*INSTANCES[i];
            }
            if(triangles!=592)throw new IllegalStateException("Slag crab triangle budget: "+triangles);
        }catch(java.io.IOException ex){throw new IllegalStateException("Missing slag crab low rig",ex);}
    }
    @Override public ResourceLocation getTextureLocation(IslandsMob e){return ATLAS;}
    @Override public boolean shouldRender(IslandsMob e,Frustum frustum,double x,double y,double z){
        // Front claws may extend past the unchanged 2 x 1 gameplay hitbox.
        return super.shouldRender(e,frustum,x,y,z)||(e.shouldRender(x,y,z)&&frustum.isVisible(e.getBoundingBox().inflate(.35,.15,.45)));
    }
    private static float sin(float v){return (float)Math.sin(v);}
    private static float cos(float v){return (float)Math.cos(v);}
    private static float unit(float v){return Math.max(0,Math.min(1,v));}
    private static float smooth(float v){v=unit(v);return v*v*(3-2*v);}

    private void draw(int part,PoseStack pose,VertexConsumer out,int light,int overlay){
        float[] f=mesh[part]; var p=pose.last();
        for(int i=0;i<f.length;i+=24){
            int packed=f[i+3]>.5F?LightTexture.FULL_BRIGHT:light;
            for(int j=i+4;j<i+24;j+=5){
                out.addVertex(p.pose(),f[j],f[j+1],f[j+2]).setColor(0xffffffff).setUv(f[j+3],f[j+4]).setOverlay(overlay).setLight(packed).setNormal(p,f[i],f[i+1],f[i+2]);
            }
        }
    }
    private void segment(int part,PoseStack pose,VertexConsumer out,int light,int overlay,float ax,float ay,float az,float bx,float by,float bz){
        axisZ.set(bx-ax,by-ay,bz-az);float len=axisZ.length();if(len<.0001F)return;
        axisZ.div(len);axisX.set(axisZ.z,0,-axisZ.x);
        if(axisX.lengthSquared()<.0001F)axisX.set(1,0,0);else axisX.normalize();
        axisY.set(axisZ).cross(axisX);
        basis.set(axisX,axisY,axisZ);
        rotation.setFromNormalized(basis);
        // Slight penetration at joints; never a coplanar decorative overlay.
        float overlap=.10F;
        pose.pushPose();
        pose.translate(ax-axisZ.x*overlap,ay-axisZ.y*overlap,az-axisZ.z*overlap);
        pose.mulPose(rotation);pose.scale(1,1,len+2*overlap);
        draw(part,pose,out,light,overlay);pose.popPose();
    }
    @Override public void render(IslandsMob e,float yaw,float partial,PoseStack pose,MultiBufferSource buffers,int light){
        if(!e.isInvisible()){
            float age=e.tickCount+partial,t=age/20F;
            float walk=e.walkAnimation.position(partial),amount=unit(e.walkAnimation.speed(partial));
            float death=unit((e.deathTime>0?e.deathTime+partial:0)/20F);
            float hurt=e.hurtTime>0?sin((e.hurtTime-partial)*1.1F)*.045F:0;
            Action action=e.action();float frame=e.actionTime(partial);
            boolean attack=action==Action.CLAWS,warn=action==Action.WARN;
            float charge=(attack||warn)?smooth(frame/Math.max(1,action.release)):0;
            float release=(attack||warn)?1-smooth((frame-action.release)/Math.max(1,action.duration-action.release)):0;
            float gesture=charge*release;
            // Close at the server's actual hit frame, then recover.
            float snap=attack?Math.max(0,1-Math.abs(frame-action.release)/5F):0;
            float bob=sin(t*2.2F)*.10F*(1-amount)+sin(walk*2)*.24F*amount;
            int overlay=e.hurtTime>0||e.deathTime>0?OverlayTexture.pack(0,OverlayTexture.v(true)):OverlayTexture.NO_OVERLAY;
            var out=buffers.getBuffer(RenderType.entityCutoutNoCull(ATLAS));
            pose.pushPose();
            pose.mulPose(Axis.YP.rotationDegrees(-yaw));
            pose.translate(0,(bob-death*2.4F)/16F,-.8F/16F);
            pose.mulPose(Axis.ZP.rotation(death*.25F+hurt));
            pose.mulPose(Axis.XP.rotation(death*.09F));
            pose.scale(SCALE,SCALE,SCALE);
            draw(BODY,pose,out,light,overlay);
            for(int side=-1;side<=1;side+=2){
                for(int i=0;i<4;i++){
                    float z=5.1F-i*3.75F,phase=walk+i*PI*.72F+(side<0?PI:0);
                    float swing=amount*sin(phase)*1.25F*(1-death),lift=amount*Math.max(0,cos(phase))*1.15F*(1-death);
                    float ax=side*(7.1F-(i==3?.5F:0)),ay=7.35F,az=z;
                    float bx=side*(10.65F+(i==1||i==2?.55F:0)),by=8.5F,bz=z+(1.5F-i)*.60F+swing*.45F;
                    float cx=side*(13.95F+(i==1||i==2?.35F:0)),cy=4.55F,cz=z+swing+(1.5F-i)*1.15F;
                    float dx=side*(15.05F+(i==1||i==2?.4F:0)),dy=.45F+lift,dz=z+swing+(1.5F-i)*1.8F;
                    segment(UPPER,pose,out,light,overlay,ax,ay,az,bx,by,bz);
                    segment(MIDDLE,pose,out,light,overlay,bx,by,bz,cx,cy,cz);
                    segment(FOOT,pose,out,light,overlay,cx,cy,cz,dx,dy,dz);
                }
                float reach=attack?gesture*1.6F:0;
                float bx=side*10.4F,by=6,bz=7.8F+reach*.6F,cx=side*9.1F,cy=4.65F,cz=10.5F+reach;
                segment(ARM,pose,out,light,overlay,side*7.1F,6.3F,5.6F,bx,by,bz);
                segment(ARM,pose,out,light,overlay,bx,by,bz,cx,cy,cz);
                float open=death>0?.30F:.66F+sin(t*2.1F+side)*.06F+gesture*.23F-snap*.65F;
                pose.pushPose();pose.translate(cx,cy,cz);pose.mulPose(Axis.YP.rotation(-side*.23F));
                pose.pushPose();pose.scale(1.15F,1,1);draw(PALM,pose,out,light,overlay);pose.popPose();
                pose.pushPose();pose.translate(0,1.12F,2.66F);pose.mulPose(Axis.XP.rotation(-open*.48F));pose.scale(1.15F,1,1);draw(JAW_UP,pose,out,light,overlay);pose.popPose();
                pose.pushPose();pose.translate(0,-1.12F,2.66F);pose.mulPose(Axis.XP.rotation(open*.72F));pose.scale(1.15F,1,1);draw(JAW_DOWN,pose,out,light,overlay);pose.popPose();
                pose.popPose();
            }
            pose.popPose();
        }
        super.render(e,yaw,partial,pose,buffers,light);
    }
}
