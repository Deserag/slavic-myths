package org.slavicmyths.client;
import com.google.gson.*;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.slavicmyths.entity.boss.end.academy.*;

public final class DreamEaterRenderer extends EntityRenderer<DreamEater>{
    private static final ResourceLocation RIG=id("academy/dream_eater_rig.json"),WHITE=id("textures/entity/academy/magister_white.png");
    private static final int[][] CORNERS={{-1,-1,-1},{1,-1,-1},{1,1,-1},{-1,1,-1},{-1,-1,1},{1,-1,1},{1,1,1},{-1,1,1}},FACES={{0,3,2,1},{4,5,6,7},{0,4,7,3},{1,2,6,5},{0,1,5,4},{3,7,6,2}},NORMALS={{0,0,-1},{0,0,1},{-1,0,0},{1,0,0},{0,-1,0},{0,1,0}};
    private record Vertex(float x,float y,float z,float nx,float ny,float nz,float r,float g,float b,float glow){}
    private record Node(String name,int parent,int suffix,Vector3f pivot,List<Vertex> vertices){}
    private static int suffix(String n){int i=n.length(),end=i;while(i>0&&Character.isDigit(n.charAt(i-1)))i--;return i<end?Integer.parseInt(n.substring(i)):0;}
    private final List<List<Node>> forms=new ArrayList<>(3);
    private final Matrix4f[] matrices;
    private final Vector3f point=new Vector3f(),normal=new Vector3f(),rotation=new Vector3f();
    private final Matrix4f inverseJoint=new Matrix4f();
    private final Vector3f modelCamera=new Vector3f(),jointCamera=new Vector3f();
    private static float rad(float n){return n*Mth.DEG_TO_RAD;}
    private static float num(JsonArray a,int i){return a.get(i).getAsFloat();}
    private static Vector3f vec(JsonArray a){return new Vector3f(num(a,0),num(a,1),num(a,2));}
    public DreamEaterRenderer(EntityRendererProvider.Context ctx){
        super(ctx);shadowRadius=1.1F;
        try(var in=Minecraft.getInstance().getResourceManager().open(RIG);var reader=new InputStreamReader(in,StandardCharsets.UTF_8)){
            var models=JsonParser.parseReader(reader).getAsJsonArray();
            int[] counts={4986};if(models.size()!=1)throw new IllegalStateException("DreamEater forms");
            for(int f=0;f<1;f++){var model=models.get(f).getAsJsonObject();var nodes=new ArrayList<Node>();for(var g:model.getAsJsonArray("groups")){var n=g.getAsJsonObject();String name=n.get("n").getAsString();nodes.add(new Node(name,n.get("p").getAsInt(),suffix(name),vec(n.getAsJsonArray("o")),new ArrayList<>()));}
                var parts=model.getAsJsonArray("parts");if(parts.size()!=counts[f])throw new IllegalStateException("DreamEater rig count "+f);
                for(var entry:parts){var p=entry.getAsJsonArray();var out=nodes.get(p.get(0).getAsInt()).vertices;float x=num(p,1),y=num(p,2),z=num(p,3),w=num(p,4)/2,h=num(p,5)/2,d=num(p,6)/2,r=num(p,10),g=num(p,11),b=num(p,12),e=num(p,13);
                    Matrix4f m=new Matrix4f().rotateZ(rad(num(p,9))).rotateY(rad(num(p,8))).rotateX(rad(num(p,7)));
                    for(int i=0;i<6;i++){int[] n=NORMALS[i];Vector3f normal=m.transformDirection(new Vector3f(n[0],n[1],n[2]));float shade=i==4?.75F:i==5?1:.92F;for(int k:FACES[i]){int[] c=CORNERS[k];Vector3f v=m.transformPosition(new Vector3f(c[0]*w,c[1]*h,c[2]*d)).add(x,y,z);out.add(new Vertex(v.x,v.y,v.z,normal.x,normal.y,normal.z,r*shade,g*shade,b*shade,e));}}}
                forms.add(nodes);
            }
        }catch(Exception e){throw new IllegalStateException("Cannot load approved DreamEater rig",e);}
        matrices=new Matrix4f[forms.getFirst().size()];
        Arrays.setAll(matrices,i -> new Matrix4f());
    }
    private static Vector3f angles(Node node,DreamEater e,float ticks,float drift,float hit,float cast,float q,float age,Vector3f out){
        String n=node.name;int j=node.suffix;
        float t=ticks/20F,amp=1+(e.phase()-1)*.28F+(e.overload()>0?.5F:0),x=0,y=0,z=0;
        var s=e.skill();float ts=age/20F;
        switch(n){
            case "body"->{x=DreamEaterVisualPose.bodyPitch(ticks,drift,e.hurtTime);z=DreamEaterVisualPose.bodyRoll(ticks);}
            case "head"->{x=Mth.sin(t*.7F)*2F-e.getXRot()*.4F;
                y=Mth.sin(t*.6F)*3-Mth.clamp(Mth.wrapDegrees(e.getYHeadRot()-e.yBodyRot),-30F,30F);}
            case "halo"->{y=Mth.sin(t*.53F)*2;z=Mth.sin(t*.4F)*1.5F;}
            case "upperL"->{z=hit*7+Mth.sin(t*1.45F)*3;x=drift*5;}
            case "upperR"->{z=-hit*9+Mth.sin(t*1.48F+1.6F)*3;x=drift*4;}
            case "foreL"->{x=-hit*12+Mth.sin(t*1.3F+.6F)*4;y=drift*4;}
            case "foreR"->{x=-hit*10+Mth.sin(t*1.25F+1.4F)*4;y=-drift*4;}
            case "handL"->x=Mth.sin(t*1.6F)*2;
            case "handR"->x=Mth.sin(t*1.3F)*2;
            case "book"->{x=12+Mth.sin(t*.8F)*4;y=Mth.sin(t*.6F)*8;}
            case "charm"->z=Mth.sin(t*1.4F)*7;
            default->{
                if(n.startsWith("hair")||n.startsWith("backhair")){x=Mth.sin(t*1.2F+j*.45F)*2*amp;y=Mth.sin(t*.8F+j*.2F)*1.4F;}
                else if(n.startsWith("skirt")||n.startsWith("drape")||n.startsWith("hem")){x=DreamEaterVisualPose.clothPitch(ticks,j,drift,amp);z=DreamEaterVisualPose.clothRoll(ticks,j,amp);}
                else if(n.startsWith("sleeve")){x=Mth.sin(t*1.2F+j*.35F)*2.1F;z=Mth.sin(t*.9F+j*.42F)*1.8F;}
                else if(n.startsWith("ribbon")){x=Mth.sin(t*.9F+j)*5*amp;y=Mth.cos(t*.8F+j)*6*amp;z=Mth.sin(t*1.3F+j)*3*amp;}
                else if(n.startsWith("sigil"))y=Mth.sin(t*.8F+j)*3;
                else if(n.startsWith("eye"))y=Mth.sin(t*.6F+j)*.5F;
            }
        }
        float side=n.endsWith("L")?1:-1;
        switch(s){
            case BOOK -> {
                if(n.equals("upperL")){x-=cast*24;z+=cast*18;}
                if(n.equals("foreL")){x-=cast*42;y-=cast*14;}
                if(n.equals("handL"))z+=cast*12;
                if(n.equals("book")){x-=cast*26;y+=cast*18;}
                if(n.equals("upperR"))x+=cast*10;
                if(n.equals("head"))x+=cast*6;
            }
            case DARKNESS -> {
                if(n.equals("upperL")||n.equals("upperR")){x-=cast*38;z+=side*cast*38;}
                if(n.equals("foreL")||n.equals("foreR")){x-=cast*17;y-=side*cast*24;}
                if(n.equals("handL")||n.equals("handR"))z-=side*cast*22;
            }
            case SONG -> {
                if(n.equals("upperL")||n.equals("upperR")){x-=cast*22;z+=side*cast*13;}
                if(n.equals("foreL")||n.equals("foreR")){x-=cast*(42+5*Mth.sin(ts*4));y+=side*cast*18;}
                if(n.equals("head"))x-=cast*8;
                if(n.equals("halo"))z+=Mth.sin(ts*3)*6*cast;
            }
            case FEAR -> {
                if(n.equals("upperL")||n.equals("upperR")){x-=cast*58;z+=side*cast*29;}
                if(n.equals("foreL")||n.equals("foreR")){x-=cast*12;y-=side*cast*15;}
                if(n.equals("handL")||n.equals("handR"))z+=side*cast*18;
                if(n.equals("head"))x+=cast*8;
            }
            case MIRROR -> {
                if(n.equals("upperR")){x-=cast*23;z-=cast*40;}
                if(n.equals("foreR")){x-=cast*46;y+=cast*27;}
                if(n.equals("handR"))z-=cast*25;
                if(n.equals("charm")){y+=ts*14*cast;z+=Mth.sin(ts*5)*12*cast;}
                if(n.equals("upperL"))z+=cast*20;
            }
            case SHOTS -> {
                if(n.equals("upperR")){x-=cast*69;z-=cast*9;}
                if(n.equals("foreR")){x-=cast*10;y+=cast*10;}
                if(n.equals("handR"))x-=cast*15;
                if(n.equals("foreL"))x-=cast*22;
            }
            case NIGHTMARE -> {
                float second=DreamEaterVisualPose.smooth((age-30)/15F);
                if(n.equals("upperR")||n.equals("upperL")){x-=cast*Mth.lerp(second,26,54);z+=side*cast*Mth.lerp(second,36,13);}
                if(n.equals("foreR")||n.equals("foreL")){x-=cast*Mth.lerp(second,33,12);y+=side*cast*18;}
                if(n.equals("head"))x-=cast*7;
            }
            case THREADS -> {
                if(n.equals("upperR")||n.equals("upperL")){x-=cast*30;z+=side*cast*14;}
                if(n.equals("foreR")||n.equals("foreL")){x-=cast*(16+9*Mth.sin(ts*8+side));y+=side*cast*12;}
                if(n.equals("handR")||n.equals("handL"))z+=side*cast*15;
            }
            case RESONANCE -> {
                float second=DreamEaterVisualPose.smooth((age-64)/8F);
                if(n.equals("upperR")||n.equals("upperL")){x-=cast*Mth.lerp(second,20,50);z+=side*cast*Mth.lerp(second,42,18);}
                if(n.equals("foreR")||n.equals("foreL")){x-=cast*Mth.lerp(second,32,12);y+=side*cast*19;}
                if(n.equals("halo"))z+=Mth.sin(ts*5)*8*cast;
            }
            default -> {}
        }
        if(s==DreamEaterSkill.DEATH&&n.equals("body")){x=Math.min(22,ts*6);z=Math.min(12,ts*3);}
        return out.set(x,y,z);
    }
    @Override public void render(DreamEater e,float yaw,float partial,PoseStack pose,MultiBufferSource buffers,int light){
        if(!e.isInvisible()){var nodes=forms.get(0);float t=e.tickCount+partial,q=Mth.clamp((e.skillTick()+partial)/e.skill().duration,0,1),hit=e.skill()==DreamEaterSkill.IDLE?0:Mth.sin(q*Mth.PI);
            var skill=e.skill();
            float age=e.skillTick()+partial;
            float cast=DreamEaterVisualPose.cast(skill,age);
            float drift=DreamEaterVisualPose.drift(e.getX()-e.xo,e.getZ()-e.zo);
            float hover=DreamEaterVisualPose.hover(t)-(skill==DreamEaterSkill.DEATH?q*1.05F:0);
            var view=Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
            modelCamera.set((float)(view.x-Mth.lerp((double)partial,e.xo,e.getX())),
                (float)(view.y-Mth.lerp((double)partial,e.yo,e.getY()))-hover,
                (float)(view.z-Mth.lerp((double)partial,e.zo,e.getZ()))).rotateY(rad(yaw)).mul(16);
            pose.pushPose();pose.translate(0,hover,0);pose.mulPose(Axis.YP.rotationDegrees(-yaw));pose.scale(1F/16,1F/16,1F/16);
            var out=buffers.getBuffer(RenderType.entityCutout(WHITE));
            var transform=pose.last();
            float boost=e.overload()>0?1.18F:1F+e.charge()*.001F;
            for(int j=0;j<nodes.size();j++){
                var node=nodes.get(j);
                var a=angles(node,e,t,drift,hit,cast,q,age,rotation);
                var matrix=matrices[j];
                if(node.parent>=0)matrix.set(matrices[node.parent]);else matrix.identity();
                matrix.translate(node.pivot).rotateZ(rad(a.z)).rotateY(rad(a.y)).rotateX(rad(a.x))
                    .translate(-node.pivot.x,-node.pivot.y,-node.pivot.z);
                inverseJoint.set(matrix).invert().transformPosition(jointCamera.set(modelCamera));
                for(int face=0;face<node.vertices.size();face+=4){
                    var first=node.vertices.get(face);
                    // Skip the same opaque back faces that the cutout rasterizer would reject.
                    float side=(jointCamera.x-first.x)*first.nx+(jointCamera.y-first.y)*first.ny+(jointCamera.z-first.z)*first.nz;
                    if(side<-.002F)continue;
                    matrix.transformDirection(normal.set(first.nx,first.ny,first.nz));
                    float intensity=first.glow>0?boost:1F;
                    float red=Math.min(1F,first.r*intensity);
                    float green=Math.min(1F,first.g*intensity);
                    float blue=Math.min(1F,first.b*intensity);
                    int packedLight=first.glow>0?15728880:light;
                    for(int corner=0;corner<4;corner++){
                        var vertex=node.vertices.get(face+corner);
                        matrix.transformPosition(point.set(vertex.x,vertex.y,vertex.z));
                        out.addVertex(transform.pose(),point.x,point.y,point.z).setColor(red,green,blue,1F)
                            .setUv(.5F,.5F).setOverlay(OverlayTexture.NO_OVERLAY).setLight(packedLight)
                            .setNormal(transform,normal.x,normal.y,normal.z);
                    }
                }
            }pose.popPose();
        }super.render(e,yaw,partial,pose,buffers,light);
    }
    @Override public boolean shouldRender(DreamEater e,Frustum f,double x,double y,double z){return e.distanceToSqr(x,y,z)<144*144&&f.isVisible(e.getBoundingBox().inflate(5,2,6));}
    @Override public ResourceLocation getTextureLocation(DreamEater e){return WHITE;}
    private static ResourceLocation id(String p){return ResourceLocation.fromNamespaceAndPath("slavicmyths",p);}
    public static void register(EntityRenderersEvent.RegisterRenderers e){e.registerEntityRenderer(DreamEaterContent.TYPE.get(),DreamEaterRenderer::new);e.registerEntityRenderer(DreamEaterContent.MIRROR.get(),DreamMirrorRenderer::new);}
}
