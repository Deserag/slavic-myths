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
/** Articulated Mentor rig with weapons attached to the corresponding hands. */
public final class MentorRenderer extends EntityRenderer<Mentor>{
    private static final ResourceLocation RIG=id("academy/mentor_rig.json"),ATLAS=id("textures/entity/academy/magister_materials.png"),WHITE=id("textures/entity/academy/magister_white.png");
    private static final int[][] CORNERS={{-1,-1,-1},{1,-1,-1},{1,1,-1},{-1,1,-1},{-1,-1,1},{1,-1,1},{1,1,1},{-1,1,1}};
    private static final int[][] FACES={{0,3,2,1},{4,5,6,7},{0,4,7,3},{1,2,6,5},{0,1,5,4},{3,7,6,2}};
    private static final int[][] NORMALS={{0,0,-1},{0,0,1},{-1,0,0},{1,0,0},{0,-1,0},{0,1,0}};
    private record Vertex(float x,float y,float z,float nx,float ny,float nz,float r,float g,float b,float u,float v,int min,int max,boolean glow,boolean solid){}
    private record Node(String name,int parent,Vector3f pivot,List<Vertex> vertices){}
    private final List<Node> nodes=new ArrayList<>();private final Matrix4f[] matrices;
    private JsonObject animation;private final Map<String,Integer> ids=new LinkedHashMap<>();
    private static Vector3f vec(JsonArray a){return new Vector3f(a.get(0).getAsFloat(),a.get(1).getAsFloat(),a.get(2).getAsFloat());}
    private static float rad(float a){return a*Mth.DEG_TO_RAD;}
    private static float smooth(float x){x=Mth.clamp(x,0,1);return x*x*(3-2*x);}
    private static float key(float t,float a,float b,float c,float d){if(t<.58F)return Mth.lerp(smooth(t/.58F),a,b);if(t<.72F)return Mth.lerp(smooth((t-.58F)/.14F),b,c);return Mth.lerp(smooth((t-.72F)/.28F),c,d);}
    public MentorRenderer(EntityRendererProvider.Context ctx){
        super(ctx);shadowRadius=.65F;
        JsonObject rig;
        try(var in=Minecraft.getInstance().getResourceManager().open(RIG);var reader=new InputStreamReader(in,StandardCharsets.UTF_8)){rig=JsonParser.parseReader(reader).getAsJsonObject();}
        catch(Exception ex){throw new IllegalStateException("Cannot read Mentor geometry",ex);}
        for(var e:rig.getAsJsonObject("groups").entrySet()){var v=e.getValue().getAsJsonObject();var parent=v.get("parent");ids.put(e.getKey(),nodes.size());nodes.add(new Node(e.getKey(),parent.isJsonNull()?-1:ids.get(parent.getAsString()),vec(v.getAsJsonArray("pivot")),new ArrayList<>()));}
        for(var v:rig.getAsJsonArray("boxes")){
            var b=v.getAsJsonObject();var c=vec(b.getAsJsonArray("c"));var s=vec(b.getAsJsonArray("s"));var r=vec(b.getAsJsonArray("r"));int color=Integer.parseInt(b.get("color").getAsString().substring(1),16);
            float red=(color>>16&255)/255F,green=(color>>8&255)/255F,blue=(color&255)/255F;
            boolean glow=b.get("glow").getAsBoolean();
            int tile=glow?0:color==0xAD8045||color==0xE3B66B||color==0x74502F?1:color==0xB99A91||color==0x896F78||color==0xC3B9CC||color==0x80778E||color==0xDDD3E1?2:color==0x34203D||color==0x48234F||color==0x201B2C?3:0;
            var m=new Matrix4f().translation(c).rotateZ(rad(r.z)).rotateY(rad(r.y)).rotateX(rad(r.x)).translate(-c.x,-c.y,-c.z);
            var out=nodes.get(ids.get(b.get("group").getAsString())).vertices();
            for(int f=0;f<6;f++){int[] n=NORMALS[f];var normal=m.transformDirection(new Vector3f(n[0],n[1],n[2]));float shade=f==4?.75F:f==5?1F:.92F;for(int ix=0;ix<4;ix++){int k=FACES[f][ix];
                int[] q=CORNERS[k];var p=m.transformPosition(new Vector3f(c.x+q[0]*s.x/2,c.y+q[1]*s.y/2,c.z+q[2]*s.z/2));
                out.add(new Vertex(p.x,p.y,p.z,normal.x,normal.y,normal.z,red*shade,green*shade,blue*shade,(tile%2*16+.5F+(ix==1||ix==2?15:0))/32F,(tile/2*16+.5F+(ix>=2?15:0))/32F,b.get("min").getAsInt(),b.get("max").getAsInt(),glow,false));}}
        }
        // Watertight hollow gauntlets and weapons exported from the accepted V4 preview.
        // Each face is authored once, with a fixed material and a white, unpatterned atlas.
        for(var raw:rig.getAsJsonArray("gripFaces")){
            var f=raw.getAsJsonObject();var points=f.getAsJsonArray("vertices");
            var rgb=vec(f.getAsJsonArray("color"));boolean glow=f.get("glow").getAsBoolean();
            var a=new Vector3f(points.get(0).getAsFloat(),points.get(1).getAsFloat(),points.get(2).getAsFloat());
            var b=new Vector3f(points.get(3).getAsFloat(),points.get(4).getAsFloat(),points.get(5).getAsFloat());
            var c=new Vector3f(points.get(6).getAsFloat(),points.get(7).getAsFloat(),points.get(8).getAsFloat());
            var n=new Vector3f(b).sub(a).cross(new Vector3f(c).sub(a)).normalize();
            var out=nodes.get(ids.get(f.get("group").getAsString())).vertices();
            for(int k=0;k<12;k+=3)out.add(new Vertex(points.get(k).getAsFloat(),points.get(k+1).getAsFloat(),points.get(k+2).getAsFloat(),n.x,n.y,n.z,rgb.x,rgb.y,rgb.z,.5F,.5F,1,4,glow,true));
        }
        try(var in=Minecraft.getInstance().getResourceManager().open(id("academy/mentor_animations.json"));var reader=new InputStreamReader(in,StandardCharsets.UTF_8)){animation=JsonParser.parseReader(reader).getAsJsonObject();}catch(Exception ex){throw new IllegalStateException("Cannot read Mentor animations",ex);}
        matrices=new Matrix4f[nodes.size()];for(int i=0;i<matrices.length;i++)matrices[i]=new Matrix4f();
    }
    private record Transform(Vector3f r,Vector3f tr){}
    private Transform value(JsonObject pose,String name){
        JsonObject v=pose.has(name)?pose.getAsJsonObject(name):animation.getAsJsonObject("base").getAsJsonObject(name);
        return v==null?new Transform(new Vector3f(),new Vector3f()):new Transform(vec(v.getAsJsonArray("r")),vec(v.getAsJsonArray("tr")));
    }
    private void animate(Mentor e,float partial){
        float age=(e.tickCount+partial)/20F,speed=e.walkAnimation.speed(partial),walk=e.walkAnimation.position(partial);
        float bodyYaw=Mth.rotLerp(partial,e.yBodyRotO,e.yBodyRot);
        float headYaw=Mth.rotLerp(partial,e.yHeadRotO,e.yHeadRot);
        float lookYaw=Mth.clamp(-Mth.wrapDegrees(headYaw-bodyYaw),-52F,52F);
        var skill=e.skill();String name=e.deathTime>0?"death":skill!=MentorSkill.NONE?skill.animation:speed>.045?"walk":"idle";
        var s=animation.getAsJsonObject("S").getAsJsonObject(name);
        float q=e.deathTime>0?Mth.clamp((e.deathTime+partial)/76F,0,1):skill==MentorSkill.NONE?0:Mth.clamp((e.skillTick()+partial)/skill.duration,0,1);
        JsonObject a=new JsonObject(),b=a;float t=0;
        if(!s.get("k").isJsonNull()){
            var k=s.getAsJsonArray("k");int i=1;while(i<k.size()-1&&q>k.get(i).getAsJsonArray().get(0).getAsFloat())i++;
            var u=k.get(i-1).getAsJsonArray();var v=k.get(i).getAsJsonArray();
            a=u.get(1).getAsJsonObject();b=v.get(1).getAsJsonObject();t=smooth((q-u.get(0).getAsFloat())/Math.max(.001F,v.get(0).getAsFloat()-u.get(0).getAsFloat()));
        }
        float intensity=name.equals("idle")?.15F:name.equals("walk")?.6F:1F,fall=name.equals("death")?q:0;
        for(int i=0;i<nodes.size();i++){
            Node n=nodes.get(i);String node=n.name;var l=value(a,node);var r=value(b,node);
            var rot=l.r.lerp(r.r,t);var tr=l.tr.lerp(r.tr,t);
            if(name.equals("idle")){
                if(node.equals("body"))rot.x=Mth.sin(age*2)*.7F;
                if(node.equals("upperR"))rot.x=Mth.sin(age*1.6F)*2;
                if(node.equals("upperL"))rot.x=Mth.sin(age*1.6F+1)*2;
            }
            if(name.equals("walk")){
                float w=Mth.sin(walk*.6F)*Math.min(1,speed*2);
                switch(node){
                    case "thighR"->rot.x=w*26;case "thighL"->rot.x=-w*26;case "shinR"->rot.x=Math.max(0,-w)*32;case "shinL"->rot.x=Math.max(0,w)*32;
                    case "upperR"->{rot.x=-w*14;rot.z=-12;}case "upperL"->{rot.x=w*14;rot.z=13;}
                    case "handR"->{rot.x=w*9;rot.z=-70;}case "handL"->{rot.x=-w*14;rot.z=-22;}case "root"->tr.y=Math.abs(w)*1.1F;
                }
            }
            if(node.equals("head") && e.deathTime==0){
                float weight=skill==MentorSkill.NONE?1F:.35F;
                rot.y+=lookYaw*weight;
                rot.x+=Mth.clamp(Mth.lerp(partial,e.xRotO,e.getXRot()),-24F,24F)*weight;
            }
            // Retarget the six arm joints to the approved carry pose. The original combat
            // keyframes remain authoritative away from the neutral entry/recovery windows.
            if(node.equals("handL"))rot.x+=27F;
            float carry=(name.equals("idle")||name.equals("walk"))?1F:1F-smooth(Math.min(q,name.equals("death")?1F:1F-q)/.10F);
            float stride=skill==MentorSkill.NONE?Mth.sin(walk*.6F)*smooth(speed*2F):0F;
            float breathe=skill==MentorSkill.NONE?Mth.sin(age*1.6F)*1.6F:0F;
            Vector3f rest=switch(node){
                case "upperR"->new Vector3f(-18-12*stride+breathe,0,-10);
                case "foreR"->new Vector3f(-12,0,0);
                case "handR"->new Vector3f(65,0,55);
                case "upperL"->new Vector3f(-15+12*stride-breathe,0,12);
                case "foreL"->new Vector3f(-9,0,0);
                case "handL"->new Vector3f(45,0,-35);
                default->null;
            };
            var joint=new org.joml.Quaternionf().rotationZ(rad(rot.z)).rotateY(rad(rot.y)).rotateX(rad(rot.x));
            if(node.equals("handR"))joint.rotateZ(Mth.PI); // V4 mace head is on +Y, not -Y.
            if(rest!=null)joint.slerp(new org.joml.Quaternionf().rotationZ(rad(rest.z)).rotateY(rad(rest.y)).rotateX(rad(rest.x)),carry);
            if(name.equals("whirl")&&node.equals("root")){float w=Mth.clamp((q-.14F)/.71F,0,1);rot.y=w*720;tr.z=Mth.sin(w*Mth.PI)*6;}
            if(node.startsWith("cape")){int k=node.charAt(4)-'0',z=node.length()>5?node.charAt(6)-'0':0;rot.set(Mth.sin(age*4-k*.38F-z*.9F)*(3+z*1.6F)+intensity*(z==0?-8:-4)+fall*10,Mth.sin(age*2+k)*1.5F,Mth.sin(age*3+k*.7F-z*.5F)*2.5F+(k-3)*(z==0?5:1.2F));}
            if(node.startsWith("chain")){int k=node.charAt(5)-'0';rot.set(Mth.sin(age*5-k*.6F)*(4+intensity*6),0,Mth.sin(age*3-k*.5F)*(4+intensity*3));}
            if(node.startsWith("tendril")){int k=node.charAt(7)-'0',z=node.charAt(9)-'0';float active=e.livingBlight()||name.equals("living")||name.equals("absolute")||name.equals("breath")||name.equals("morgrab")?1:0;int sign=k%2==0?-1:1;
                rot.set(Mth.sin(age*(3+active*2)+k*.8F-z*.7F)*(5+active*13),Mth.sin(age*2+k-z*.5F)*7+active*sign*(z==0?-18:10),Mth.sin(age*3+k*.5F-z*.6F)*(5+active*8)+fall*14);}
            var m=matrices[i];if(n.parent<0)m.identity();else m.set(matrices[n.parent]);
            // Cloth, head tracking and tendrils are evaluated below the arm retargeting block.
            m.translate(n.pivot.x+tr.x,n.pivot.y+tr.y,n.pivot.z+tr.z);
            if(rest!=null)m.rotate(joint);else m.rotateZ(rad(rot.z)).rotateY(rad(rot.y)).rotateX(rad(rot.x));
            m.translate(-n.pivot.x,-n.pivot.y,-n.pivot.z);
        }
        if(name.equals("throw")&&q>.43F&&q<.89F){
            float f=Mth.sin(Mth.PI*(q-.43F)/.46F);var m=matrices[ids.get("spear")];m.m31(m.m31()+14*f);m.m32(m.m32()+68*f);
        }
        boolean air=name.equals("titan")&&q>.26F&&q<.65F;
        if(!air){float low=Float.POSITIVE_INFINITY;var p=new Vector3f();for(String foot:new String[]{"footR","footL"}){int idx=ids.get(foot);for(var v:nodes.get(idx).vertices)if(v.min<=e.form()&&v.max>=e.form()){matrices[idx].transformPosition(v.x,v.y,v.z,p);low=Math.min(low,p.y);}}
            if(Float.isFinite(low))for(var m:matrices)m.m31(m.m31()-low);
        }
    }
    @Override public void render(Mentor e,float yaw,float partial,PoseStack pose,MultiBufferSource buffers,int light){
        if(!e.isInvisible()){animate(e,partial);pose.pushPose();pose.mulPose(Axis.YP.rotationDegrees(-Mth.rotLerp(partial,e.yBodyRotO,e.yBodyRot)));pose.scale(1/16F,1/16F,1/16F);
            float alpha=1-smooth((e.deathTime+partial-60)/16F);var p=new Vector3f();var n=new Vector3f();
            // Submit each material in a contiguous pass: switching render buffers for every vertex
            // can flush the shared buffer and disturb both transparency and depth ordering.
            for(boolean solid:new boolean[]{false,true}){
                var tex=solid?WHITE:ATLAS;
                var out=buffers.getBuffer(alpha<.999F?RenderType.entityTranslucent(tex):RenderType.entityCutoutNoCull(tex));
                for(int i=0;i<nodes.size();i++)for(var v:nodes.get(i).vertices)if(v.solid==solid&&e.form()>=v.min&&e.form()<=v.max){
                    matrices[i].transformPosition(v.x,v.y,v.z,p);matrices[i].transformDirection(v.nx,v.ny,v.nz,n);
                    float boost=v.glow&&!solid?1F+.35F*e.charge()/100F:1F;
                    out.addVertex(pose.last().pose(),p.x,p.y,p.z).setColor(Math.min(1,v.r*boost),Math.min(1,v.g*boost),Math.min(1,v.b*boost),alpha).setUv(v.u,v.v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(v.glow?15728880:light).setNormal(pose.last(),n.x,n.y,n.z);
                }
            }
            pose.popPose();}
        super.render(e,yaw,partial,pose,buffers,light);
    }
    @Override public boolean shouldRender(Mentor e,Frustum f,double x,double y,double z){return e.shouldRender(x,y,z)&&f.isVisible(e.getBoundingBox().inflate(7,7,7));}
    @Override public ResourceLocation getTextureLocation(Mentor e){return ATLAS;}
    private static ResourceLocation id(String p){return ResourceLocation.fromNamespaceAndPath("slavicmyths",p);}
    public static void register(EntityRenderersEvent.RegisterRenderers e){e.registerEntityRenderer(MentorContent.TYPE.get(),MentorRenderer::new);e.registerEntityRenderer(MentorContent.STUDENT.get(),MentorSupportRenderer::new);e.registerEntityRenderer(MentorContent.ROOT.get(),MentorSupportRenderer::new);e.registerEntityRenderer(MentorContent.CORE.get(),MentorSupportRenderer::new);}
}
