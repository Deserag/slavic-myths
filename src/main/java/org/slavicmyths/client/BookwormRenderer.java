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
/** Rigid hierarchy port of the approved cuboid prototype. Grip and staff share the hand transform. */
public final class BookwormRenderer extends EntityRenderer<Bookworm>{
    private static final ResourceLocation RIG=id("academy/bookworm_rig.json"),ATLAS=id("textures/entity/academy/magister_materials.png");
    private static final int[][] CORNERS={{-1,-1,-1},{1,-1,-1},{1,1,-1},{-1,1,-1},{-1,-1,1},{1,-1,1},{1,1,1},{-1,1,1}};
    private static final int[][] FACES={{0,3,2,1},{4,5,6,7},{0,4,7,3},{1,2,6,5},{0,1,5,4},{3,7,6,2}};
    private static final int[][] NORMALS={{0,0,-1},{0,0,1},{-1,0,0},{1,0,0},{0,-1,0},{0,1,0}};
    private record Vertex(float x,float y,float z,float nx,float ny,float nz,float r,float g,float b,float u,float v,int min,int max,boolean glow){}
    private record Node(String name,int parent,Vector3f pivot,List<Vertex> vertices){}
    private final List<Node> nodes=new ArrayList<>();
    private final Map<String,Integer> ids=new LinkedHashMap<>();
    private static Vector3f vec(JsonArray a){return new Vector3f(a.get(0).getAsFloat(),a.get(1).getAsFloat(),a.get(2).getAsFloat());}
    private static float rad(float a){return a*Mth.DEG_TO_RAD;}
    private static float smooth(float x){x=Mth.clamp(x,0,1);return x*x*(3-2*x);}
    private static float key(float t,float a,float b,float c,float d){if(t<.58F)return Mth.lerp(smooth(t/.58F),a,b);if(t<.72F)return Mth.lerp(smooth((t-.58F)/.14F),b,c);return Mth.lerp(smooth((t-.72F)/.28F),c,d);}
    public BookwormRenderer(EntityRendererProvider.Context ctx){
        super(ctx);shadowRadius=.65F;
        JsonObject rig;
        try(var in=Minecraft.getInstance().getResourceManager().open(RIG);var reader=new InputStreamReader(in,StandardCharsets.UTF_8)){rig=JsonParser.parseReader(reader).getAsJsonObject();}
        catch(Exception ex){throw new IllegalStateException("Cannot read Bookworm geometry",ex);}
        for(var v:rig.getAsJsonArray("boxes")){String name=v.getAsJsonObject().get("group").getAsString();if(!ids.containsKey(name)){ids.put(name,nodes.size());nodes.add(new Node(name,-1,new Vector3f(),new ArrayList<>()));}}
        for(var v:rig.getAsJsonArray("boxes")){
            var b=v.getAsJsonObject();var c=vec(b.getAsJsonArray("c"));var s=vec(b.getAsJsonArray("s"));var r=vec(b.getAsJsonArray("r"));int color=Integer.parseInt(b.get("color").getAsString().substring(1),16);
            float red=(color>>16&255)/255F,green=(color>>8&255)/255F,blue=(color&255)/255F;
            boolean glow=b.get("glow").getAsBoolean();
            int tile=glow?0:color==0xAD8045||color==0xE3B66B||color==0x74502F?1:color==0xB99A91||color==0x896F78||color==0xC3B9CC||color==0x80778E||color==0xDDD3E1?2:color==0x34203D||color==0x48234F||color==0x201B2C?3:0;
            var m=new Matrix4f().translation(c).rotateZ(rad(r.z)).rotateY(rad(r.y)).rotateX(rad(r.x)).translate(-c.x,-c.y,-c.z);
            var out=nodes.get(ids.get(b.get("group").getAsString())).vertices();
            for(int f=0;f<6;f++){int[] n=NORMALS[f];var normal=m.transformDirection(new Vector3f(n[0],n[1],n[2]));float shade=f==4?.75F:f==5?1F:.92F;for(int ix=0;ix<4;ix++){int k=FACES[f][ix];
                int[] q=CORNERS[k];var p=m.transformPosition(new Vector3f(c.x+q[0]*s.x/2,c.y+q[1]*s.y/2,c.z+q[2]*s.z/2));
                out.add(new Vertex(p.x,p.y,p.z,normal.x,normal.y,normal.z,red*shade,green*shade,blue*shade,(tile%2*16+.5F+(ix==1||ix==2?15:0))/32F,(tile/2*16+.5F+(ix>=2?15:0))/32F,b.get("min").getAsInt(),b.get("max").getAsInt(),glow));}}
        }
    }
    private void draw(Node node,BookwormPose.Frame frame,int form,float charge,float alpha,PoseStack pose,com.mojang.blaze3d.vertex.VertexConsumer out,int light){
        Vec3Adapter a=new Vec3Adapter(frame);
        for(var v:node.vertices)if(form>=v.min&&form<=v.max){
            float boost=v.glow?1F+.3F*charge/100:1F;
            float x=a.ox+a.xx*v.x+a.yx*v.y+a.zx*v.z,y=a.oy+a.xy*v.x+a.yy*v.y+a.zy*v.z,z=a.oz+a.xz*v.x+a.yz*v.y+a.zz*v.z;
            float nx=a.xx*v.nx+a.yx*v.ny+a.zx*v.nz,ny=a.xy*v.nx+a.yy*v.ny+a.zy*v.nz,nz=a.xz*v.nx+a.yz*v.ny+a.zz*v.nz;
            out.addVertex(pose.last().pose(),x,y,z).setColor(Math.min(1,v.r*boost),Math.min(1,v.g*boost),Math.min(1,v.b*boost),alpha).setUv(v.u,v.v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(v.glow?15728880:light).setNormal(pose.last(),nx,ny,nz);
        }
    }
    private static final class Vec3Adapter {
        final float ox,oy,oz,xx,xy,xz,yx,yy,yz,zx,zy,zz;
        Vec3Adapter(BookwormPose.Frame f){ox=(float)f.o().x;oy=(float)f.o().y;oz=(float)f.o().z;xx=(float)f.x().x;xy=(float)f.x().y;xz=(float)f.x().z;yx=(float)f.y().x;yy=(float)f.y().y;yz=(float)f.y().z;zx=(float)f.z().x;zy=(float)f.z().y;zz=(float)f.z().z;}
    }
    @Override public void render(Bookworm e,float yaw,float partial,PoseStack pose,MultiBufferSource buffers,int light){
        if(!e.isInvisible()){var p=e.pose(partial);pose.pushPose();var origin=e.origin().subtract(e.position());pose.translate(origin.x,origin.y,origin.z);
            float alpha=1-smooth((e.deathTime+partial-80)/20F);
            var out=buffers.getBuffer(alpha<.999F?RenderType.entityTranslucent(ATLAS):RenderType.entityCutoutNoCull(ATLAS));
            for(var n:nodes){String name=n.name;BookwormPose.Frame f;int index;
                if(name.equals("head")){index=0;f=p.body()[0];}
                else if(name.equals("jaw")){index=0;f=p.jaw();}
                else if(name.startsWith("seg")){index=Integer.parseInt(name.substring(3))+1;f=p.body()[index];}
                else if(name.startsWith("leg")){int split=name.indexOf('_');int i=Integer.parseInt(name.substring(3,split));index=i+1;f=p.legs()[i][name.endsWith("_-1")?0:1];}
                else continue;
                if(e.exposed(index))draw(n,f,e.form(),e.charge(),alpha,pose,out,light);
            }
            pose.popPose();}
        super.render(e,yaw,partial,pose,buffers,light);
    }
    void book(ArchiveBook e,float partial,PoseStack pose,MultiBufferSource buffers,int light){
        pose.pushPose();pose.translate(0,.35,0);pose.mulPose(Axis.YP.rotationDegrees(-e.getYRot()));pose.mulPose(Axis.XP.rotationDegrees(e.mode()==ArchiveBook.TURRET?15:35));
        draw(nodes.get(ids.get("book0")),BookwormPose.identity(net.minecraft.world.phys.Vec3.ZERO),1,0,1,pose,buffers.getBuffer(RenderType.entityCutoutNoCull(ATLAS)),light);pose.popPose();
    }
    @Override public boolean shouldRender(Bookworm e,Frustum f,double x,double y,double z){return e.shouldRender(x,y,z)&&f.isVisible(e.getBoundingBox().inflate(36,80,36));}
    @Override public ResourceLocation getTextureLocation(Bookworm e){return ATLAS;}
    private static ResourceLocation id(String p){return ResourceLocation.fromNamespaceAndPath("slavicmyths",p);}
    public static void register(EntityRenderersEvent.RegisterRenderers e){e.registerEntityRenderer(BookwormContent.TYPE.get(),BookwormRenderer::new);e.registerEntityRenderer(BookwormContent.BOOK.get(),ArchiveBookRenderer::new);}
}
