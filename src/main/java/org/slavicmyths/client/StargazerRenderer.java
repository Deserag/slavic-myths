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
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.slavicmyths.entity.boss.end.stargazer.*;

/** Original accepted V2 rig. Bake static geometry once, interpolate the original exported keys. */
public final class StargazerRenderer extends EntityRenderer<Stargazer> {
    private static final ResourceLocation RIG=id("stargazer/rig.json"),ATLAS=id("textures/entity/stargazer.png");
    private static final int[][] CORNERS={{-1,-1,-1},{1,-1,-1},{1,1,-1},{-1,1,-1},{-1,-1,1},{1,-1,1},{1,1,1},{-1,1,1}};
    private static final int[][] FACES={{0,3,2,1},{4,5,6,7},{0,4,7,3},{1,2,6,5},{0,1,5,4},{3,7,6,2}};
    private static final int[][] NORMALS={{0,0,-1},{0,0,1},{-1,0,0},{1,0,0},{0,-1,0},{0,1,0}};
    private record Vertex(float x,float y,float z,float u,float v,float nx,float ny,float nz,boolean glow){}
    private record Node(String name,int parent,Vector3f pivot,Vector3f rest,List<Vertex> vertices){}
    private record Track(float[] time,Vector3f[] value){
        static Track read(JsonObject o){
            if(o==null)return null;
            var sorted=new TreeMap<Float,Vector3f>();
            for(var k:o.entrySet())sorted.put(Float.parseFloat(k.getKey()),vec(k.getValue().getAsJsonArray()));
            float[] times=new float[sorted.size()];Vector3f[] values=new Vector3f[times.length];int i=0;
            for(var k:sorted.entrySet()){times[i]=k.getKey();values[i++]=k.getValue();}
            return new Track(times,values);
        }
        void sample(float t,Vector3f dst){
            if(time.length==0){dst.zero();return;}
            int i=Arrays.binarySearch(time,t);
            if(i>=0){dst.set(value[i]);return;}
            i=-i-1;
            if(i<=0){dst.set(value[0]);return;}
            if(i>=time.length){dst.set(value[value.length-1]);return;}
            float f=(t-time[i-1])/(time[i]-time[i-1]);dst.set(value[i-1]).lerp(value[i],f);
        }
    }
    private record Clip(float length,Track[] rotations,Track[] translations){}
    private final Map<String,Integer> ids=new LinkedHashMap<>();
    private final List<Node> nodes=new ArrayList<>();
    private final Map<String,Clip> clips=new HashMap<>();
    private static final class Motion {
        Clip current,previous;
        float time,previousTime,changedAt,phaseAt=-1000;
        float mantleTurn,mantleFlow,motionAge=-1;
        int phase=-1;
        void select(Clip next,float t,float age){
            if(current!=next){previous=current;previousTime=time;current=next;changedAt=age;}
            time=t;
        }
    }
    private final Map<Stargazer,Motion> motion=new WeakHashMap<>();
    private final Matrix4f[] matrices;
    private final Vector3f point=new Vector3f(),normal=new Vector3f(),angle=new Vector3f(),offset=new Vector3f(),previousAngle=new Vector3f(),previousOffset=new Vector3f();

    public StargazerRenderer(EntityRendererProvider.Context context){
        super(context);shadowRadius=1.0F;
        JsonObject model;
        try(var stream=Minecraft.getInstance().getResourceManager().open(RIG);var reader=new InputStreamReader(stream,StandardCharsets.UTF_8)){
            model=JsonParser.parseReader(reader).getAsJsonObject();
        }catch(Exception e){throw new IllegalStateException("Cannot read accepted Stargazer V2 model",e);}
        for(var e:model.getAsJsonObject("bones").entrySet()){
            var b=e.getValue().getAsJsonObject();var parent=b.get("parent");
            int p=parent.isJsonNull()?-1:ids.get(parent.getAsString());
            ids.put(e.getKey(),nodes.size());nodes.add(new Node(e.getKey(),p,vec(b.getAsJsonArray("pivot")),vec(b.getAsJsonArray("rotation")),new ArrayList<>()));
        }
        var palette=new ArrayList<>(model.getAsJsonObject("colors").keySet());
        for(var entry:model.getAsJsonArray("cubes")){
            var b=entry.getAsJsonObject();String color=b.get("color").getAsString();int tile=palette.indexOf(color);
            if(tile<0)throw new IllegalStateException("Unknown V2 material "+color);
            var center=vec(b.getAsJsonArray("center"));var size=vec(b.getAsJsonArray("size"));var pivot=vec(b.getAsJsonArray("pivot"));var rotation=vec(b.getAsJsonArray("rotation"));
            var local=new Matrix4f().translation(pivot).rotateZ(rad(rotation.z)).rotateY(rad(rotation.y)).rotateX(rad(rotation.x)).translate(-pivot.x,-pivot.y,-pivot.z);
            boolean glow=color.equals("eye")||color.equals("gemlight");
            var out=nodes.get(ids.get(b.get("bone").getAsString())).vertices();
            float ux=tile%8*16+.5F,vy=tile/8*16+.5F;
            for(int f=0;f<6;f++){
                int[] face=FACES[f];var n=local.transformDirection(new Vector3f(NORMALS[f][0],NORMALS[f][1],NORMALS[f][2]));
                for(int k=0;k<4;k++){
                    var corner=CORNERS[face[k]];
                    var v=local.transformPosition(new Vector3f(center.x+corner[0]*size.x/2,center.y+corner[1]*size.y/2,center.z+corner[2]*size.z/2));
                    out.add(new Vertex(v.x,v.y,v.z,(ux+(k==1||k==2?15:0))/128F,(vy+(k>=2?15:0))/128F,n.x,n.y,n.z,glow));
                }
            }
        }
        for(String bone:List.of("mantle","mantle_fold_0","mantle_fold_1","mantle_fold_2","mantle_fold_3","sword","book"))
            if(!ids.containsKey(bone))throw new IllegalStateException("Missing Stargazer rig bone "+bone);
        for(var e:model.getAsJsonObject("animations").entrySet()){
            var clip=e.getValue().getAsJsonObject();Track[] r=new Track[nodes.size()],t=new Track[nodes.size()];
            for(var b:clip.getAsJsonObject("tracks").entrySet()){
                int i=ids.get(b.getKey());var v=b.getValue().getAsJsonObject();r[i]=Track.read(v.getAsJsonObject("rotation"));t[i]=Track.read(v.getAsJsonObject("position"));
            }
            clips.put(e.getKey(),new Clip(clip.get("length").getAsFloat(),r,t));
        }
        for(var skill:StarSkill.values())if(skill!=StarSkill.NONE){
            Clip clip=clips.get(skill.animationName());
            if(clip==null||Math.abs(clip.length-skill.duration/20F)>.0001F)throw new IllegalStateException("Missing/misaligned Stargazer clip "+skill);
        }
        for(String clip:List.of("idle","walk","hover","phase_change","death"))if(!clips.containsKey(clip))throw new IllegalStateException("Missing Stargazer clip "+clip);
        matrices=new Matrix4f[nodes.size()];for(int i=0;i<matrices.length;i++)matrices[i]=new Matrix4f();
    }
    private static Vector3f vec(JsonArray a){return new Vector3f(a.get(0).getAsFloat(),a.get(1).getAsFloat(),a.get(2).getAsFloat());}
    private static float rad(float d){return d*Mth.DEG_TO_RAD;}
    private static float smooth(float v){v=Mth.clamp(v,0,1);return v*v*(3-2*v);}
    private void animate(Stargazer e,float partial){
        StarSkill skill=e.skill();float age=e.tickCount+partial;Clip clip;float t;
        Motion state=motion.computeIfAbsent(e,k->new Motion());
        if(state.phase<0)state.phase=e.phase();
        else if(state.phase!=e.phase()){state.phase=e.phase();state.phaseAt=age;}
        if(!e.isAlive()||e.deathTime>0){clip=clips.get("death");t=Math.min(clip.length,(e.deathTime+partial)/20F);}
        else if(skill!=StarSkill.NONE){clip=clips.get(skill.animationName());t=Math.min(clip.length,(e.skillTick()+partial)/20F);}
        else if(age-state.phaseAt<30){clip=clips.get("phase_change");t=Math.min(clip.length,(age-state.phaseAt)/20F);}
        else if(e.isNoGravity()){clip=clips.get("hover");t=(age/20F)%clip.length;}
        else if(e.walkAnimation.speed(partial)>(state.current==clips.get("walk")?.04F:.08F)){
            clip=clips.get("walk");t=(e.walkAnimation.position(partial)*.8F/(2*Mth.PI)*clip.length)%clip.length;
        }else{clip=clips.get("idle");t=(age/20F)%clip.length;}
        state.select(clip,t,age);
        float blend=state.previous==null?1:smooth((age-state.changedAt)/4F);
        if(blend>=1)state.previous=null;
        float timeStep=Mth.clamp(age-state.motionAge,0F,2F);
        state.motionAge=age;
        float turn=Mth.clamp(Mth.wrapDegrees(e.yBodyRot-e.yBodyRotO)*.28F,-5F,5F);
        float damping=1F-(float)Math.pow(.72F,timeStep);
        state.mantleTurn=Mth.lerp(damping,state.mantleTurn,turn);
        float speed=Mth.clamp((float)Math.hypot(e.getX()-e.xo,e.getZ()-e.zo)*4F,0,1);
        state.mantleFlow=Mth.lerp(damping,state.mantleFlow,speed);
        // All pivots are in the same authored coordinates; the parent matrix is inherited exactly.
        for(int i=0;i<nodes.size();i++){
            Node n=nodes.get(i);angle.zero();offset.zero();
            if(clip.rotations[i]!=null)clip.rotations[i].sample(t,angle);
            if(clip.translations[i]!=null)clip.translations[i].sample(t,offset);
            if(state.previous!=null){
                previousAngle.zero();previousOffset.zero();
                if(state.previous.rotations[i]!=null)state.previous.rotations[i].sample(state.previousTime,previousAngle);
                if(state.previous.translations[i]!=null)state.previous.translations[i].sample(state.previousTime,previousOffset);
                angle.set(previousAngle.x+Mth.wrapDegrees(angle.x-previousAngle.x)*blend,
                    previousAngle.y+Mth.wrapDegrees(angle.y-previousAngle.y)*blend,
                    previousAngle.z+Mth.wrapDegrees(angle.z-previousAngle.z)*blend);
                offset.set(previousOffset.lerp(offset,blend));
            }
            angle.add(n.rest);
            if(n.name.startsWith("mantle_fold_")){
                int fold=n.name.charAt(n.name.length()-1)-'0';
                angle.y+=state.mantleTurn*(.10F+.14F*fold);
                // Small delayed cloth motion independent of clip transitions; no physics allocations.
                if(e.isAlive()){
                    angle.x-=state.mantleFlow*(.8F+.35F*fold);
                    angle.x+=Mth.sin(age*.075F-fold*.55F)*(.32F+fold*.12F);
                    angle.z+=Mth.sin(age*.055F-fold*.42F)*(.18F+fold*.12F);
                }
            }
            var m=matrices[i];if(n.parent<0)m.identity();else m.set(matrices[n.parent]);
            m.translate(n.pivot.x+offset.x,n.pivot.y+offset.y,n.pivot.z+offset.z)
                .rotateZ(rad(angle.z)).rotateY(rad(angle.y)).rotateX(rad(angle.x))
                .translate(-n.pivot.x,-n.pivot.y,-n.pivot.z);
        }
        // One independently dispatched planet, synchronized to its real server-space effect.
        float yaw=rad(180-Mth.rotLerp(partial,e.yBodyRotO,e.yBodyRot));float cos=Mth.cos(yaw),sin=Mth.sin(yaw);
        int[] tracks=e.satellites();
        for(int i=0;i+3<tracks.length;i+=4){
            int slot=tracks[i];if(slot<0||slot>=5)continue;int n=ids.get("satellite_"+(slot+1));var pivot=nodes.get(n).pivot;
            float x=tracks[i+1]/16F,y=tracks[i+2]/16F,z=tracks[i+3]/16F;
            matrices[n].identity().translate(x*cos-z*sin,y,x*sin+z*cos).rotateY(age*.09F).translate(-pivot.x,-pivot.y,-pivot.z);
        }
    }
    /** A coarse solid voxel sphere for flying meteor bodies; generated once and emits exposed faces only. */
    private static final List<Vertex> METEOR_MESH=meteorMesh();
    private static List<Vertex> meteorMesh(){
        List<Vertex> out=new ArrayList<>();
        for(int x=-3;x<=3;x++)for(int y=-3;y<=3;y++)for(int z=-3;z<=3;z++){
            if(x*x+y*y+z*z>12)continue;
            boolean vein=Math.floorMod(x*31+y*17+z*13,7)==0;
            // Original atlas palette: purple=0, deep=2, gem=12; use purple/gem material without extra textures.
            int tile=vein?12:2;float u=tile%8*16+.5F,v=tile/8*16+.5F;
            for(int f=0;f<6;f++){
                int[] n=NORMALS[f];int xx=x+n[0],yy=y+n[1],zz=z+n[2];
                if(xx*xx+yy*yy+zz*zz<=12)continue;
                int[] face=FACES[f];
                for(int k=0;k<4;k++){
                    var corner=CORNERS[face[k]];
                    out.add(new Vertex((x+corner[0]*.5F)/3.5F,(y+corner[1]*.5F)/3.5F,(z+corner[2]*.5F)/3.5F,
                        (u+(k==1||k==2?15:0))/128F,(v+(k>=2?15:0))/128F,n[0],n[1],n[2],vein));
                }
            }
        }
        return List.copyOf(out);
    }
    private void mesh(PoseStack pose,VertexConsumer out,int light,float tint,float alpha,boolean echo){
        for(int i=0;i<nodes.size();i++){
            if(echo&&(nodes.get(i).name.startsWith("satellite_")||nodes.get(i).name.equals("halo")))continue;
            Matrix4f m=matrices[i];
            for(var v:nodes.get(i).vertices){
                m.transformPosition(v.x,v.y,v.z,point);m.transformDirection(v.nx,v.ny,v.nz,normal);
                out.addVertex(pose.last().pose(),point.x,point.y,point.z).setColor(tint,tint,tint,alpha)
                    .setUv(v.u,v.v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(!echo&&v.glow?15728880:light)
                    .setNormal(pose.last(),normal.x,normal.y,normal.z);
            }
        }
    }
    @Override public void render(Stargazer e,float yaw,float partial,PoseStack pose,MultiBufferSource buffers,int light){
        if(!e.isInvisible()){
            animate(e,partial);pose.pushPose();
            pose.mulPose(Axis.YP.rotationDegrees(180-Mth.rotLerp(partial,e.yBodyRotO,e.yBodyRot)));
            float alpha=1-smooth((e.deathTime+partial-15)/5F);
            pose.scale(1/16F,1/16F,1/16F);
            var out=buffers.getBuffer(alpha<.999F?RenderType.entityTranslucent(ATLAS):RenderType.entityCutoutNoCull(ATLAS));
            mesh(pose,out,light,1,alpha,false);
            pose.popPose();
            // Echoes reuse the approved silhouette but never carry glowing satellites.
            int[] echoes=e.echoes();
            if(echoes.length>0){
                var ghost=buffers.getBuffer(RenderType.entityTranslucent(ATLAS));
                for(int i=0;i+2<echoes.length&&i<12;i+=3){
                    pose.pushPose();pose.translate(echoes[i]/256F,echoes[i+1]/256F,echoes[i+2]/256F);
                    pose.mulPose(Axis.YP.rotationDegrees(180-Mth.rotLerp(partial,e.yBodyRotO,e.yBodyRot)));
                    pose.scale(1/16F,1/16F,1/16F);mesh(pose,ghost,light,.4F,.42F,true);pose.popPose();
                }
            }
            int[] meteors=e.meteors();
            if(meteors.length>0){
                var meteor=buffers.getBuffer(RenderType.entityCutoutNoCull(ATLAS));
                for(int i=0;i+3<meteors.length&&i<24;i+=4){
                    pose.pushPose();pose.translate(meteors[i]/256F,meteors[i+1]/256F,meteors[i+2]/256F);
                    float radius=meteors[i+3]/256F;pose.scale(radius,radius,radius);
                    pose.mulPose(Axis.YP.rotationDegrees((e.tickCount+partial)*8));
                    pose.mulPose(Axis.XP.rotationDegrees((e.tickCount+partial)*5));
                    for(var v:METEOR_MESH)meteor.addVertex(pose.last().pose(),v.x,v.y,v.z).setColor(1F,1F,1F,1F)
                        .setUv(v.u,v.v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(v.glow?15728880:light).setNormal(pose.last(),v.nx,v.ny,v.nz);
                    pose.popPose();
                }
            }
        }
        super.render(e,yaw,partial,pose,buffers,light);
    }
    @Override public boolean shouldRender(Stargazer e,Frustum f,double x,double y,double z){
        return e.shouldRender(x,y,z)&&f.isVisible(e.getBoundingBox().inflate(e.skill()!=StarSkill.NONE?38:6,e.skill()!=StarSkill.NONE?32:8,e.skill()!=StarSkill.NONE?38:6));
    }
    @Override public ResourceLocation getTextureLocation(Stargazer e){return ATLAS;}
    private static ResourceLocation id(String path){return ResourceLocation.fromNamespaceAndPath("slavicmyths",path);}
    public static void register(EntityRenderersEvent.RegisterRenderers event){event.registerEntityRenderer(StargazerContent.TYPE.get(),StargazerRenderer::new);}
}
