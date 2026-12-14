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

public final class PrimordialMorRenderer extends EntityRenderer<PrimordialMor>{
    private static final ResourceLocation RIG=id("academy/primordial_mor_rig.json"),WHITE=id("textures/entity/academy/magister_white.png");
    private static final int[][] CORNERS={{-1,-1,-1},{1,-1,-1},{1,1,-1},{-1,1,-1},{-1,-1,1},{1,-1,1},{1,1,1},{-1,1,1}},FACES={{0,3,2,1},{4,5,6,7},{0,4,7,3},{1,2,6,5},{0,1,5,4},{3,7,6,2}},NORMALS={{0,0,-1},{0,0,1},{-1,0,0},{1,0,0},{0,-1,0},{0,1,0}};
    private record Vertex(float x,float y,float z,float nx,float ny,float nz,float r,float g,float b,float glow){}
    private record Node(String name,int parent,Vector3f pivot,List<Vertex> vertices){}
    private final List<List<Node>> forms=new ArrayList<>(1);
    // Scratch data is overwritten in hierarchy order on the render thread for every entity.
    private final Matrix4f[] matrices;
    private final PrimordialMorAnimation animation=new PrimordialMorAnimation();
    private final Vector3f translation=new Vector3f(),fragmentPoint=new Vector3f();
    private final Vector3f point=new Vector3f(), normal=new Vector3f(), rotation=new Vector3f();
    private final Matrix4f inverseJoint=new Matrix4f();
    private final Vector3f modelCamera=new Vector3f(),jointCamera=new Vector3f();
    private static float rad(float n){return n*Mth.DEG_TO_RAD;}
    private static float num(JsonArray a,int i){return a.get(i).getAsFloat();}
    private static Vector3f vec(JsonArray a){return new Vector3f(num(a,0),num(a,1),num(a,2));}
    public PrimordialMorRenderer(EntityRendererProvider.Context ctx){
        super(ctx);shadowRadius=3.0F;
        try(var in=Minecraft.getInstance().getResourceManager().open(RIG);var reader=new InputStreamReader(in,StandardCharsets.UTF_8)){
            var models=JsonParser.parseReader(reader).getAsJsonArray();
            if(models.size()!=1)throw new IllegalStateException("PrimordialMor forms");
            for(int f=0;f<1;f++){var model=models.get(f).getAsJsonObject();var nodes=new ArrayList<Node>();for(var g:model.getAsJsonArray("groups")){var n=g.getAsJsonObject();nodes.add(new Node(n.get("n").getAsString(),n.get("p").getAsInt(),vec(n.getAsJsonArray("o")),new ArrayList<>()));}
                for(var entry:model.getAsJsonArray("parts")){
                    var part=entry.getAsJsonObject();var out=nodes.get(part.get("group").getAsInt()).vertices;
                    for(var raw:part.getAsJsonArray("faces")){
                        var face=raw.getAsJsonArray();var a=new Vector3f(num(face,4),num(face,5),num(face,6));
                        var b=new Vector3f(num(face,7),num(face,8),num(face,9));
                        var c=new Vector3f(num(face,10),num(face,11),num(face,12));
                        var n=new Vector3f(b).sub(a).cross(new Vector3f(c).sub(a)).normalize();
                        float red=num(face,0),green=num(face,1),blue=num(face,2),glow=num(face,3);
                        for(int k=4;k<face.size();k+=3)out.add(new Vertex(num(face,k),num(face,k+1),num(face,k+2),n.x,n.y,n.z,red,green,blue,glow));
                    }
                }
                forms.add(nodes);
            }
        }catch(Exception e){throw new IllegalStateException("Cannot load approved PrimordialMor rig",e);}
        matrices=new Matrix4f[forms.getFirst().size()];
        Arrays.setAll(matrices,i -> new Matrix4f());
    }
    @Override public void render(PrimordialMor e,float yaw,float partial,PoseStack pose,MultiBufferSource buffers,int light){
        if(!e.isInvisible()){var nodes=forms.get(0);float t=e.tickCount+partial,tick=Mth.clamp(e.skillTick()+partial,0,e.skill().duration);
            float walk=e.walkAnimation.position(partial),amount=Mth.clamp(e.walkAnimation.speed(partial)*3.2F,0,1);
            if(e.skill()==PrimordialMorSkill.RUSH&&tick>=25&&tick<=48)amount=Math.max(amount,.85F);
            float sink=0F;
            var camera=Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
            modelCamera.set((float)(camera.x-Mth.lerp((double)partial,e.xo,e.getX())),
                (float)(camera.y-Mth.lerp((double)partial,e.yo,e.getY()))-sink,
                (float)(camera.z-Mth.lerp((double)partial,e.zo,e.getZ()))).rotateY(rad(yaw)).mul(16);
            pose.pushPose();pose.translate(0,sink,0);pose.mulPose(Axis.YP.rotationDegrees(-yaw));pose.scale(1F/16,1F/16,1F/16);
            var out=buffers.getBuffer(RenderType.entityCutout(WHITE));var p=point;float turn=Mth.clamp(Mth.wrapDegrees(e.yBodyRot-e.yBodyRotO),-12F,12F);float boost=1F+e.charge()*.002F;
            for(int j=0;j<nodes.size();j++){var n=nodes.get(j);animation.sample(n.name,e.skill(),tick,t,walk,amount,turn,rotation,translation);
                var m=matrices[j];
                if(n.parent>=0)m.set(matrices[n.parent]);else m.identity();
                m.translate(n.pivot.x+translation.x,n.pivot.y+translation.y,n.pivot.z+translation.z).rotateZ(rad(rotation.z)).rotateY(rad(rotation.y)).rotateX(rad(rotation.x)).translate(-n.pivot.x,-n.pivot.y,-n.pivot.z);
                if(e.skill()==PrimordialMorSkill.SPLIT){
                    int part=switch(n.name){case "head0"->0;case "head1"->1;case "head2"->2;case "leg0"->3;case "leg1"->4;case "tail0"->5;default->-1;};
                    if(part>=0){
                        double spread=Math.sin(Math.PI*Math.clamp((tick-25)/105D,0,1))*10,angle=part*Math.PI/3+tick*.012;
                        var local=new net.minecraft.world.phys.Vec3(Math.cos(angle)*spread,1.5+(part%2),Math.sin(angle)*spread).yRot(yaw*Mth.DEG_TO_RAD);
                        float blend=Mth.clamp((tick-25)/10F,0,1)*Mth.clamp((130-tick)/12F,0,1);blend=blend*blend*(3-2*blend);
                        m.transformPosition(n.pivot,fragmentPoint);
                        m.translateLocal(((float)local.x*16-fragmentPoint.x)*blend,((float)local.y*16-fragmentPoint.y)*blend,((float)local.z*16-fragmentPoint.z)*blend);
                    }
                }
            }
            // Ground the support points, including a lowered jaw/tail and the collapsed body. Detached
            // split fragments must retain their exact server orbit coordinates.
            float floor=Float.POSITIVE_INFINITY;
            for(int j=0;j<nodes.size();j++){
                var n=nodes.get(j);
                boolean contact=n.name.startsWith("paw")||n.name.equals("maw")||n.name.startsWith("tail")||e.skill()==PrimordialMorSkill.DEATH;
                if(!contact||e.skill()==PrimordialMorSkill.SPLIT&&(n.name.equals("paw0")||n.name.equals("paw1")||n.name.startsWith("tail")))continue;
                for(var v:n.vertices){matrices[j].transformPosition(point.set(v.x,v.y,v.z));floor=Math.min(floor,point.y);}
            }
            if(Float.isFinite(floor)){
                float offset=-floor;
                for(int j=0;j<nodes.size();j++){
                    if(e.skill()==PrimordialMorSkill.SPLIT){
                        int k=j;boolean detached=false;
                        while(k>=0){String n=nodes.get(k).name;if(n.equals("head0")||n.equals("head1")||n.equals("head2")||n.equals("leg0")||n.equals("leg1")||n.equals("tail0")){detached=true;break;}k=nodes.get(k).parent;}
                        if(detached){float blend=Mth.clamp((tick-25)/10F,0,1)*Mth.clamp((130-tick)/12F,0,1);matrices[j].m31(matrices[j].m31()+offset*(1-blend*blend*(3-2*blend)));continue;}
                    }
                    matrices[j].m31(matrices[j].m31()+offset);
                }
            }
            for(int j=0;j<nodes.size();j++){
                var n=nodes.get(j);var m=matrices[j];
                inverseJoint.set(m).invert().transformPosition(jointCamera.set(modelCamera));
                // Opaque quads: reject back faces before CPU transformation and submission.
                // This is NOT a visibility test for internal geometry; retain the depth test.
                for(int face=0;face<n.vertices.size();face+=4){
                    var first=n.vertices.get(face);
                    float side=(jointCamera.x-first.x)*first.nx+(jointCamera.y-first.y)*first.ny+(jointCamera.z-first.z)*first.nz;
                    if(side<-.002F)continue;
                    m.transformDirection(normal.set(first.nx,first.ny,first.nz)).normalize();
                    float k=first.glow>0?boost:1;
                    float red=Math.min(1,first.r*k),green=Math.min(1,first.g*k),blue=Math.min(1,first.b*k);
                    int packedLight=first.glow>0?15728880:light;
                    for(int corner=0;corner<4;corner++){
                        var v=n.vertices.get(face+corner);
                        m.transformPosition(p.set(v.x,v.y,v.z));
                        out.addVertex(pose.last().pose(),p.x,p.y,p.z).setColor(red,green,blue,1F).setUv(.5F,.5F).setOverlay(OverlayTexture.NO_OVERLAY).setLight(packedLight).setNormal(pose.last(),normal.x,normal.y,normal.z);
                    }
                }
            }pose.popPose();
        }super.render(e,yaw,partial,pose,buffers,light);
    }
    @Override public boolean shouldRender(PrimordialMor e,Frustum f,double x,double y,double z){return e.distanceToSqr(x,y,z)<144*144&&f.isVisible(e.skill()==PrimordialMorSkill.SPLIT?e.getBoundingBox().inflate(12,5,12):e.getBoundingBox().inflate(6.5,2,6.5));}
    @Override public ResourceLocation getTextureLocation(PrimordialMor e){return WHITE;}
    private static ResourceLocation id(String p){return ResourceLocation.fromNamespaceAndPath("slavicmyths",p);}
    public static void register(EntityRenderersEvent.RegisterRenderers e){e.registerEntityRenderer(PrimordialMorContent.TYPE.get(),PrimordialMorRenderer::new);}
}
