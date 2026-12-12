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

public final class ArchalchemistRenderer extends EntityRenderer<Archalchemist>{
    private static final ResourceLocation RIG=id("academy/archalchemist_rig.json"),WHITE=id("textures/entity/academy/magister_white.png");
    private static final int[][] CORNERS={{-1,-1,-1},{1,-1,-1},{1,1,-1},{-1,1,-1},{-1,-1,1},{1,-1,1},{1,1,1},{-1,1,1}},FACES={{0,3,2,1},{4,5,6,7},{0,4,7,3},{1,2,6,5},{0,1,5,4},{3,7,6,2}},NORMALS={{0,0,-1},{0,0,1},{-1,0,0},{1,0,0},{0,-1,0},{0,1,0}};
    private record Vertex(float x,float y,float z,float nx,float ny,float nz,float r,float g,float b,float glow){}
    private record Node(String name,int parent,Vector3f pivot,List<Vertex> vertices){}
    private final List<List<Node>> forms=new ArrayList<>(3);
    private static float rad(float n){return n*Mth.DEG_TO_RAD;}
    private static float num(JsonArray a,int i){return a.get(i).getAsFloat();}
    private static Vector3f vec(JsonArray a){return new Vector3f(num(a,0),num(a,1),num(a,2));}
    public ArchalchemistRenderer(EntityRendererProvider.Context ctx){
        super(ctx);shadowRadius=1.1F;
        try(var in=Minecraft.getInstance().getResourceManager().open(RIG);var reader=new InputStreamReader(in,StandardCharsets.UTF_8)){
            var models=JsonParser.parseReader(reader).getAsJsonArray();
            int[] counts={1662,2091,2910};if(models.size()!=3)throw new IllegalStateException("Archalchemist forms");
            for(int f=0;f<3;f++){var model=models.get(f).getAsJsonObject();var nodes=new ArrayList<Node>();for(var g:model.getAsJsonArray("groups")){var n=g.getAsJsonObject();nodes.add(new Node(n.get("n").getAsString(),n.get("p").getAsInt(),vec(n.getAsJsonArray("o")),new ArrayList<>()));}
                var parts=model.getAsJsonArray("parts");if(parts.size()!=counts[f])throw new IllegalStateException("Archalchemist rig count "+f);
                for(var entry:parts){var p=entry.getAsJsonArray();var out=nodes.get(p.get(0).getAsInt()).vertices;float x=num(p,1),y=num(p,2),z=num(p,3),w=num(p,4)/2,h=num(p,5)/2,d=num(p,6)/2,r=num(p,10),g=num(p,11),b=num(p,12),e=num(p,13);
                    Matrix4f m=new Matrix4f().rotateZ(rad(num(p,9))).rotateY(rad(num(p,8))).rotateX(rad(num(p,7)));
                    for(int i=0;i<6;i++){int[] n=NORMALS[i];Vector3f normal=m.transformDirection(new Vector3f(n[0],n[1],n[2]));float shade=i==4?.75F:i==5?1:.92F;for(int k:FACES[i]){int[] c=CORNERS[k];Vector3f v=m.transformPosition(new Vector3f(c[0]*w,c[1]*h,c[2]*d)).add(x,y,z);out.add(new Vertex(v.x,v.y,v.z,normal.x,normal.y,normal.z,r*shade,g*shade,b*shade,e));}}}
                forms.add(nodes);
            }
        }catch(Exception e){throw new IllegalStateException("Cannot load approved Archalchemist rig",e);}
    }
    private static Vector3f angles(String n,Archalchemist e,float t,float walk,float hit,float swing,float q){
        var s=e.skill();float breath=Mth.sin(t*.10F),phase=e.phase();float x=0,y=0,z=0;
        switch(n){
            case "root"->{if(s==ArchalchemistSkill.DEATH)z=Math.min(75,q*100);if(s==ArchalchemistSkill.TRANSFORM)z=Mth.sin(t*1.4F)*3;}
            case "body"->{x=breath*.8F;z=Mth.sin(t*.065F)*.8F;if(s==ArchalchemistSkill.TRANSFORM){x+=Mth.sin(t*1.5F)*3;z+=Mth.sin(t*1.1F)*4;}if(s==ArchalchemistSkill.JUMP||s==ArchalchemistSkill.SMASH)x-=hit*15;if(s==ArchalchemistSkill.RUSH||s==ArchalchemistSkill.CHASE)x+=10;}
            case "head"->{x=breath;y=Mth.sin(t*.045F)*3;if(s==ArchalchemistSkill.BITE||s==ArchalchemistSkill.GRAB)x-=hit*14;if(s==ArchalchemistSkill.TRANSFORM)x-=hit*18;}
            case "leftUpper"->{x=-6+walk*.35F;z=8;if(s.flask()||s==ArchalchemistSkill.THROW)x-=hit*60;if(s==ArchalchemistSkill.SLASH||s==ArchalchemistSkill.FRENZY){x-=swing*55;z-=swing*30;}if(s==ArchalchemistSkill.GRAB)x-=hit*48;}
            case "rightUpper"->{x=4-walk*.35F;z=-9;if(s==ArchalchemistSkill.GLOVE||s==ArchalchemistSkill.SUMMON){x-=hit*35;z-=hit*27;}if(s==ArchalchemistSkill.SLASH||s==ArchalchemistSkill.FRENZY||s==ArchalchemistSkill.UPPERCUT){x-=swing*54;z+=swing*30;}}
            case "leftFore"->{x=-4;if(s.flask()||s==ArchalchemistSkill.THROW)x-=hit*30;}
            case "rightFore"->{x=-8;if(s==ArchalchemistSkill.GLOVE||s==ArchalchemistSkill.SUMMON)x-=hit*28;}
            case "leftLeg"->x=walk;
            case "rightLeg"->x=-walk;
            case "coatL"->{x=-walk*.2F;z=1.6F+breath*1.5F;}
            case "coatR"->{x=walk*.2F;z=-1.6F-breath*1.5F;}
            case "coatBack"->x=breath*2-4;
            case "jaw"->{x=5+Mth.sin(t*.09F)*3;if(s==ArchalchemistSkill.BITE||s==ArchalchemistSkill.GRAB)x+=hit*26;}
            default->{if(n.startsWith("tail")){int j=Integer.parseInt(n.substring(4));y=Mth.sin(t*.1F-j*.5F)*2;if(s==ArchalchemistSkill.TAIL)y+=Mth.sin(q*6.28F-j*.2F)*12*hit;}
                else if(n.startsWith("front")||n.startsWith("rear")){float sign=n.startsWith("frontL")||n.startsWith("rearR")?1:-1;float w=walk*sign;x=n.endsWith("Upper")?w:-Math.max(0,w*.6F);if(n.startsWith("front")){if(s==ArchalchemistSkill.CLAW||s==ArchalchemistSkill.FRENZY||s==ArchalchemistSkill.UPPERCUT){float a=n.startsWith("frontR")?swing:Math.max(0,-Mth.sin(q*12.56F));x+=n.endsWith("Upper")?-45*a:25*a;}if(s==ArchalchemistSkill.SMASH||s==ArchalchemistSkill.JUMP)x+=n.endsWith("Upper")?-40*hit:25*hit;}}}
        }
        return new Vector3f(x,y,z);
    }
    @Override public void render(Archalchemist e,float yaw,float partial,PoseStack pose,MultiBufferSource buffers,int light){
        if(!e.isInvisible()){var nodes=forms.get(Math.clamp(e.phase(),1,3)-1);float t=e.tickCount+partial,q=Mth.clamp((e.skillTick()+partial)/e.skill().duration,0,1),hit=e.skill()==ArchalchemistSkill.IDLE?0:Mth.sin(q*Mth.PI),swing=e.skill()==ArchalchemistSkill.FRENZY?Math.abs(Mth.sin(q*4*Mth.PI)):hit;
            float walk=Mth.sin(t*.55F)*Math.min(32F,(float)Math.hypot(e.getX()-e.xo,e.getZ()-e.zo)*175F+1.5F);
            pose.pushPose();if(e.skill()==ArchalchemistSkill.DEATH)pose.translate(0,q*.45,0);pose.mulPose(Axis.YP.rotationDegrees(-yaw));pose.scale(1F/16,1F/16,1F/16);
            var out=buffers.getBuffer(RenderType.entityCutoutNoCull(WHITE));var mats=new Matrix4f[nodes.size()];
            Vector3f p=new Vector3f(),normal=new Vector3f();float boost=e.overload()>0?1.18F:1F+e.charge()*.001F;
            for(int j=0;j<nodes.size();j++){var n=nodes.get(j);var a=angles(n.name,e,t,walk,hit,swing,q);var m=new Matrix4f().translation(n.pivot).rotateZ(rad(a.z)).rotateY(rad(a.y)).rotateX(rad(a.x)).translate(-n.pivot.x,-n.pivot.y,-n.pivot.z);if(n.parent>=0)m=new Matrix4f(mats[n.parent]).mul(m);mats[j]=m;
                for(var v:n.vertices){m.transformPosition(p.set(v.x,v.y,v.z));m.transformDirection(normal.set(v.nx,v.ny,v.nz));float k=v.glow>0?boost:1;
                    out.addVertex(pose.last().pose(),p.x,p.y,p.z).setColor(Math.min(1,v.r*k),Math.min(1,v.g*k),Math.min(1,v.b*k),1F).setUv(.5F,.5F).setOverlay(OverlayTexture.NO_OVERLAY).setLight(v.glow>0?15728880:light).setNormal(pose.last(),normal.x,normal.y,normal.z);}
            }pose.popPose();
        }super.render(e,yaw,partial,pose,buffers,light);
    }
    @Override public boolean shouldRender(Archalchemist e,Frustum f,double x,double y,double z){return x*x+y*y+z*z<144*144&&f.isVisible(e.getBoundingBox().inflate(5,2,6));}
    @Override public ResourceLocation getTextureLocation(Archalchemist e){return WHITE;}
    private static ResourceLocation id(String p){return ResourceLocation.fromNamespaceAndPath("slavicmyths",p);}
    public static void register(EntityRenderersEvent.RegisterRenderers e){e.registerEntityRenderer(ArchalchemistContent.TYPE.get(),ArchalchemistRenderer::new);}
}
