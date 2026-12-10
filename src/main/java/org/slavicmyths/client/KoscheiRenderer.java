package org.slavicmyths.client;

import com.google.gson.*;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import org.joml.Matrix3f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.slavicmyths.entity.boss.end.koschei.*;

/** Rigid meshes and key poses exported directly from the accepted Python source.
 * +Z is the model's forward direction. Bake all cuboid faces once.
 */
public final class KoscheiRenderer extends EntityRenderer<Koschei> {
    private static final ResourceLocation RIG=id("koschei/rig.json"),ATLAS=id("koschei/surface.png");
    private static final int[][] CORNERS={{-1,-1,-1},{1,-1,-1},{1,1,-1},{-1,1,-1},{-1,-1,1},{1,-1,1},{1,1,1},{-1,1,1}};
    private static final int[][] FACES={{0,3,2,1},{4,5,6,7},{0,4,7,3},{1,2,6,5},{0,1,5,4},{3,7,6,2}};
    private static final int[][] NORMALS={{0,0,-1},{0,0,1},{-1,0,0},{1,0,0},{0,-1,0},{0,1,0}};
    private record Vertex(float x,float y,float z,float u,float v,float nx,float ny,float nz,int r,int g,int b,boolean glow){}
    private record Transform(int part,Vector3f position,Quaternionf rotation){}
    private final int chainPart,axePart,fistPart;
    private final List<List<Vertex>> parts=new ArrayList<>();
    private final List<Map<String,List<List<Transform>>>> phases=new ArrayList<>();
    private final Vector3f point=new Vector3f(),normal=new Vector3f(),offset=new Vector3f();
    private final Quaternionf rotation=new Quaternionf();
    private static ResourceLocation id(String s){return ResourceLocation.fromNamespaceAndPath("slavicmyths",s);}
    private static float f(JsonArray a,int i){return a.get(i).getAsFloat();}
    private static Matrix3f matrix(JsonArray a,int i){return new Matrix3f(f(a,i),f(a,i+3),f(a,i+6),f(a,i+1),f(a,i+4),f(a,i+7),f(a,i+2),f(a,i+5),f(a,i+8));}
    public KoscheiRenderer(EntityRendererProvider.Context context){
        super(context);shadowRadius=.53F;
        JsonObject model;
        try(var stream=Minecraft.getInstance().getResourceManager().open(RIG);var reader=new InputStreamReader(stream,StandardCharsets.UTF_8)){
            model=JsonParser.parseReader(reader).getAsJsonObject();
        }catch(Exception e){throw new IllegalStateException("Cannot read exported Koschei rig",e);}
        if(model.get("version").getAsInt()!=2)throw new IllegalStateException("Koschei rig version");
        chainPart=model.get("chainPart").getAsInt();axePart=model.get("axePart").getAsInt();fistPart=model.get("fistPart").getAsInt();
        for(var part:model.getAsJsonArray("parts")){
            List<Vertex> mesh=new ArrayList<>();
            for(var item:part.getAsJsonArray()){
                JsonArray c=item.getAsJsonArray();var mat=matrix(c,9);int red=c.get(6).getAsInt(),green=c.get(7).getAsInt(),blue=c.get(8).getAsInt();
                boolean glow=red>210&&green<95;
                for(int face=0;face<6;face++){
                    int[] n=NORMALS[face];var norm=mat.transform(new Vector3f(n[0],n[1],n[2]));
                    for(int i=0;i<4;i++){int[] corner=CORNERS[FACES[face][i]];var p=mat.transform(new Vector3f(corner[0]*f(c,3)/2,corner[1]*f(c,4)/2,corner[2]*f(c,5)/2)).add(f(c,0),f(c,1),f(c,2));
                        mesh.add(new Vertex(p.x,p.y,p.z,i==1||i==2?.96875F:.03125F,i>=2?.96875F:.03125F,norm.x,norm.y,norm.z,red,green,blue,glow));}
                }
            }
            parts.add(List.copyOf(mesh));
        }
        for(var phase:model.getAsJsonArray("phases")){
            Map<String,List<List<Transform>>> clips=new HashMap<>();
            for(var e:phase.getAsJsonObject().entrySet()){
                List<List<Transform>> frames=new ArrayList<>();
                for(var frame:e.getValue().getAsJsonArray()){
                    List<Transform> transforms=new ArrayList<>();
                    for(var item:frame.getAsJsonArray()){var a=item.getAsJsonArray();int n=a.get(0).getAsInt();
                        if(n<0||n>=parts.size())throw new IllegalStateException("Koschei part index");
                        transforms.add(new Transform(n,new Vector3f(f(a,1),f(a,2),f(a,3)),new Quaternionf().setFromNormalized(matrix(a,4)).normalize()));}
                    frames.add(List.copyOf(transforms));
                }
                clips.put(e.getKey(),List.copyOf(frames));
            }
            for(String name:List.of("idle","walk","attack","special","punch","chain_ready"))if(!clips.containsKey(name)||clips.get(name).size()!=41)throw new IllegalStateException("Koschei clip "+name);
            for(var skill:KoscheiSkill.values())if(skill.phase==phases.size()+1){String name=skill.name().toLowerCase(Locale.ROOT);if(!clips.containsKey(name)||clips.get(name).size()!=41)throw new IllegalStateException("Missing Koschei skill clip "+name);}
            phases.add(Map.copyOf(clips));
        }
        if(phases.size()!=4)throw new IllegalStateException("Koschei phase count");
    }
    private void emit(PoseStack pose,VertexConsumer out,int light,Transform a,Transform b,float t,float alpha){
        offset.set(a.position);rotation.set(a.rotation);
        if(b!=null&&a.part==b.part){offset.lerp(b.position,t);rotation.slerp(b.rotation,t);}
        for(var v:parts.get(a.part)){
            rotation.transform(point.set(v.x,v.y,v.z)).add(offset);rotation.transform(normal.set(v.nx,v.ny,v.nz));
            out.addVertex(pose.last().pose(),point.x,point.y,point.z).setColor(v.r/255F,v.g/255F,v.b/255F,alpha)
                .setUv(v.u,v.v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(v.glow?15728880:light).setNormal(pose.last(),normal.x,normal.y,normal.z);
        }
    }
    @Override public void render(Koschei e,float yaw,float partial,PoseStack pose,MultiBufferSource buffers,int light){
        if(!e.isInvisible()){
            int p=Math.clamp(e.phase(),1,4)-1;String clip;float t;
            if(e.phase()==5||!e.isAlive()){clip="punch";t=0;}
            else if(e.skill()!=KoscheiSkill.NONE){clip=e.skill().name().toLowerCase(Locale.ROOT);t=Mth.clamp((e.skillTick()+partial)/e.skill().duration,0,1);}
            else if(e.getDeltaMovement().horizontalDistanceSqr()>.002){clip="walk";t=((e.tickCount+partial)/20F)%1;}
            else{clip="idle";t=((e.tickCount+partial)/40F)%1;}
            var frames=phases.get(p).get(clip);float sample=t*(frames.size()-1);
            int i=Math.min(frames.size()-1,(int)sample);var left=frames.get(i);var right=frames.get(Math.min(i+1,frames.size()-1));
            pose.pushPose();pose.mulPose(Axis.YP.rotationDegrees(-Mth.rotLerp(partial,e.yBodyRotO,e.yBodyRot)));
            if(e.phase()==5)pose.scale(1,.86F,1);
            if(e.deathTime>0)pose.mulPose(Axis.ZP.rotationDegrees(Math.min(90,(e.deathTime+partial)*4)));
            pose.scale(1/16F,1/16F,1/16F);
            var out=buffers.getBuffer(RenderType.entityCutoutNoCull(ATLAS));
            int[] axe=e.axePosition();boolean thrown=p==2&&axe.length==3;
            Transform chainAxe=null,hand=null;
            for(int j=0;j<left.size();j++){
                var node=left.get(j);var next=j<right.size()?right.get(j):null;
                if(thrown&&node.part==fistPart){if(hand==null||node.position.x>hand.position.x)hand=node;}
                if(thrown&&node.part==axePart){chainAxe=node;continue;}
                if(thrown&&node.part==chainPart)continue;
                emit(pose,out,light,node,next,sample-i,1);
            }
            if(thrown&&chainAxe!=null&&hand!=null){
                float angle=Mth.rotLerp(partial,e.yBodyRotO,e.yBodyRot)*Mth.DEG_TO_RAD;
                var worldOffset=new Vector3f(axe[0]/16F,axe[1]/16F,axe[2]/16F);
                new Quaternionf().rotationY(angle).transform(worldOffset);
                var spin=new Quaternionf(chainAxe.rotation).rotateY((e.skillTick()+partial)*.26F);
                emit(pose,out,light,new Transform(axePart,worldOffset,spin),null,0,1);
                var end=spin.transform(new Vector3f(0,-7.1F,0)).add(worldOffset);
                drawChain(pose,out,light,new Vector3f(hand.position).add(0,-.2F,1.2F),end);
            }
            pose.popPose();
        }
        super.render(e,yaw,partial,pose,buffers,light);
    }
    private void drawChain(PoseStack pose,VertexConsumer out,int light,Vector3f from,Vector3f to){
        Vector3f delta=new Vector3f(to).sub(from);int links=Math.clamp((int)(delta.length()/.85F),3,320);
        for(int i=0;i<links;i++){
            float t=(i+.5F)/links;var pos=new Vector3f(from).lerp(to,t);pos.y-=(float)Math.sin(t*Math.PI)*Math.min(5,delta.length()*.04F);
            var axis=new Vector3f(delta).normalize();var q=new Quaternionf().rotationTo(new Vector3f(0,-1,0),axis).rotateY(i%2==0?0:(float)Math.PI/2);
            emit(pose,out,light,new Transform(chainPart,pos,q),null,0,1);
        }
    }
    @Override public boolean shouldRender(Koschei e,Frustum f,double x,double y,double z){return e.shouldRender(x,y,z)&&f.isVisible(e.getBoundingBox().inflate(e.axePosition().length==3?18:4,6,e.axePosition().length==3?18:4));}
    @Override public ResourceLocation getTextureLocation(Koschei e){return ATLAS;}
    public static void register(EntityRenderersEvent.RegisterRenderers event){event.registerEntityRenderer(KoscheiContent.TYPE.get(),KoscheiRenderer::new);}
}
