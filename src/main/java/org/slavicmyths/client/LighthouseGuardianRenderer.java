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
import org.slavicmyths.entity.boss.end.lighthouse.*;

/**
 * Exact approved V2 cuboids, in model coordinates (16 units per block, positive Y up).
 * Bake local faces and UVs once per renderer. One atlas and one draw buffer per pass;
 * no per-cuboid draw calls or allocation of ModelParts during rendering.
 */
public final class LighthouseGuardianRenderer extends EntityRenderer<LighthouseGuardian> {
    private static final ResourceLocation GEOMETRY=id("lighthouse_guardian/geometry.json");
    private static final ResourceLocation ATLAS=id("textures/entity/lighthouse_guardian.png");
    private static final int[][] CORNERS={{-1,-1,-1},{1,-1,-1},{1,1,-1},{-1,1,-1},{-1,-1,1},{1,-1,1},{1,1,1},{-1,1,1}};
    private static final int[][] FACES={{0,3,2,1},{4,5,6,7},{0,4,7,3},{1,2,6,5},{0,1,5,4},{3,7,6,2}};
    private static final int[][] NORMALS={{0,0,-1},{0,0,1},{-1,0,0},{1,0,0},{0,-1,0},{0,1,0}};
    private static final String[] MATERIALS={"cloth","purple","dark","gold","ivory","bronze","armor","plate","black","glow","white","gem","light","void"};
    private record Vertex(float x,float y,float z,float u,float v,float nx,float ny,float nz,boolean glow){}
    private record Node(String name,int parent,Vector3f rest,List<Vertex> vertices){}
    private record Cloth(int node,String kind,int column,int link){}
    private static final class Motion {
        int tick=Integer.MIN_VALUE;
        float drive,turn;
        void sample(LighthouseGuardian e,float movement){
            if(tick==e.tickCount)return;tick=e.tickCount;
            drive+=.23F*(movement-drive);
            turn+=.20F*(Mth.clamp(Mth.wrapDegrees(e.yBodyRot-e.yBodyRotO)/18F,-1,1)-turn);
        }
    }
    private final Map<LighthouseGuardian,Motion> motion=new WeakHashMap<>();
    private final List<Node> nodes=new ArrayList<>();
    private final Map<String,Integer> ids=new LinkedHashMap<>();
    private final List<Cloth> cloth=new ArrayList<>();
    private final Matrix4f[] matrix;
    private final float[][] angles,offsets;
    private final Vector3f point=new Vector3f(),normal=new Vector3f();

    public LighthouseGuardianRenderer(EntityRendererProvider.Context context){
        super(context);shadowRadius=.85F;
        JsonObject model;
        try(var stream=Minecraft.getInstance().getResourceManager().open(GEOMETRY);
            var reader=new InputStreamReader(stream,StandardCharsets.UTF_8)){
            model=JsonParser.parseReader(reader).getAsJsonObject();
        }catch(Exception e){throw new IllegalStateException("Cannot read approved Lighthouse Guardian V2 geometry",e);}
        for(var e:model.getAsJsonObject("nodes").entrySet()){
            var pair=e.getValue().getAsJsonArray();var parent=pair.get(0);
            int p=parent.isJsonNull()?-1:ids.get(parent.getAsString());
            ids.put(e.getKey(),nodes.size());nodes.add(new Node(e.getKey(),p,vec(pair.get(1).getAsJsonArray()),new ArrayList<>()));
        }
        for(var entry:model.getAsJsonArray("cuboids")){
            var b=entry.getAsJsonObject();
            String material=b.get("material").getAsString();int tile=Arrays.asList(MATERIALS).indexOf(material);
            if(tile<0)throw new IllegalStateException("Unknown Guardian material "+material);
            Vector3f center=vec(b.getAsJsonArray("center")),size=vec(b.getAsJsonArray("size")),r=vec(b.getAsJsonArray("rotation"));
            var local=new Matrix4f().translation(center).rotateZ(rad(r.z)).rotateY(rad(r.y)).rotateX(rad(r.x));
            boolean glow=material.equals("glow")||material.equals("white")||material.equals("light");
            var out=nodes.get(ids.get(b.get("node").getAsString())).vertices();
            for(int f=0;f<6;f++){
                int[] face=FACES[f];var n=local.transformDirection(new Vector3f(NORMALS[f][0],NORMALS[f][1],NORMALS[f][2]));
                float[] extent={size.x,size.y,size.z};
                int ax=axis(face[0],face[1]),ay=axis(face[0],face[3]);
                float du=Math.clamp((int)(extent[ax]*1.7F),2,32)-1,dv=Math.clamp((int)(extent[ay]*1.7F),2,32)-1;
                float ux=tile%4*32+.5F,vy=tile/4*32+.5F;
                for(int k=0;k<4;k++){
                    var corner=CORNERS[face[k]];
                    var v=local.transformPosition(new Vector3f(corner[0]*size.x/2,corner[1]*size.y/2,corner[2]*size.z/2));
                    out.add(new Vertex(v.x,v.y,v.z,(ux+(k==1||k==2?du:0))/128F,(vy+(k>=2?dv:0))/128F,n.x,n.y,n.z,glow));
                }
            }
        }
        for(var item:model.getAsJsonArray("cloth_nodes")){
            var row=item.getAsJsonArray();cloth.add(new Cloth(ids.get(row.get(0).getAsString()),row.get(1).getAsString(),row.get(2).getAsInt(),row.get(3).getAsInt()));
        }
        if(nodes.size()!=86||cloth.size()!=64||model.getAsJsonArray("cuboids").size()!=1906)
            throw new IllegalStateException("Approved V2 rig was unexpectedly changed");
        matrix=new Matrix4f[nodes.size()];angles=new float[nodes.size()][3];offsets=new float[nodes.size()][3];
        for(int i=0;i<matrix.length;i++)matrix[i]=new Matrix4f();
    }
    private static int axis(int a,int b){for(int i=0;i<3;i++)if(CORNERS[a][i]!=CORNERS[b][i])return i;return 0;}
    private static Vector3f vec(JsonArray a){return new Vector3f(a.get(0).getAsFloat(),a.get(1).getAsFloat(),a.get(2).getAsFloat());}
    private static float rad(float d){return d*Mth.DEG_TO_RAD;}
    private static float sin(float a){return Mth.sin(a);}
    private static float smooth(float v){v=Mth.clamp(v,0,1);return v*v*(3-2*v);}
    private static float pulse(float t){float a=sin(t*Mth.PI);return a*a;}
    private static float gaussian(float t,float center,float width){float x=(t-center)/width;return (float)Math.exp(-x*x);}
    private void rot(String name,float x,float y,float z){set(angles[ids.get(name)],x,y,z);}
    private void off(String name,float x,float y,float z){set(offsets[ids.get(name)],x,y,z);}
    private static void set(float[] v,float x,float y,float z){v[0]=x;v[1]=y;v[2]=z;}

    private void animate(LighthouseGuardian e,float partial){
        for(int i=0;i<nodes.size();i++){Arrays.fill(angles[i],0);Arrays.fill(offsets[i],0);}
        float age=e.tickCount+partial;
        float cycle=age*.12F,walk=e.walkAnimation.position(partial)*.8F;
        float speed=Mth.clamp(e.walkAnimation.speed(partial)*3,0,1);
        boolean fly=e.flying();
        float dx=(float)(e.getX()-e.xo),dz=(float)(e.getZ()-e.zo);
        float speedActual=Mth.clamp((float)Math.hypot(dx,dz)*5,0,1);
        var motionState=motion.computeIfAbsent(e,k->new Motion());motionState.sample(e,Math.max(speed,speedActual));
        float drive=motionState.drive,turn=motionState.turn;
        rot("R",8,0,-8);rot("FR",-69,0,0);rot("L",2,0,9);rot("FL",-9,0,0);
        rot("head",1.5F*sin(cycle),Mth.clamp(Mth.wrapDegrees(e.yHeadRot-e.yBodyRot),-30,30),0);
        rot("halo",0,7*sin(cycle),0);off("halo",0,.7F*sin(cycle),0);
        float staffX=0,staffZ=0;
        for(int i=0;i<6;i++)rot("ring"+i,0,0,3*sin(cycle+i));
        for(int i=0;i<4;i++){off("gem"+i,0,1.5F*sin(cycle+i),0);rot("gem"+i,0,age*3,0);}
        if(drive>.04F&&!fly){
            off("root",0,1.1F*Math.abs(sin(walk))*drive,0);
            rot("legR",27*sin(walk)*drive,0,0);rot("legL",-27*sin(walk)*drive,0,0);
            rot("L",-24*sin(walk)*drive,0,9);rot("R",8+9*sin(walk)*drive,0,-8);
            rot("body",2*drive,4*sin(walk)*drive,0);staffX=3*sin(walk)*drive;staffZ=-2*drive;
        }
        if(fly){
            drive=Math.max(1.0F,drive+0.45F);
            off("root",0,1.0F+1.5F*sin(cycle),0);
            rot("legR",-12,0,-5);rot("legL",5,0,5);rot("R",0,0,-20);rot("FR",-70,0,0);
            rot("L",-35,0,30);rot("FL",-35,0,0);rot("halo",0,0,15*sin(cycle));staffX=-5;staffZ=-8;
        }
        GuardianSkill main=e.skill(false),halo=e.skill(true);
        if(main!=GuardianSkill.NONE){
            float t=Mth.clamp((e.skillTick(false)+partial)/main.duration,0,1),k=pulse(t);
            float impact=gaussian(t,main.windup/(float)main.duration,.11F);
            drive=Math.max(drive,k*1.4F);turn+=sin(t*2*Mth.PI)*k;
            if(main==GuardianSkill.STAFF_STRIKE||main==GuardianSkill.STAFF_SWEEP){
                float wide=main==GuardianSkill.STAFF_SWEEP?1.35F:1F;
                rot("body",5*impact,(-26*k+44*impact)*wide,0);
                rot("R",-30*k,0,-12-25*k);rot("FR",-69+30*impact,0,0);
                rot("L",-12*k,0,14);staffX=-15*k;staffZ=-12-55*impact*wide;
            }else{
                float aim=main==GuardianSkill.LIGHT_RAY||main==GuardianSkill.DARK_RAY?1F:.7F;
                rot("body",0,-18*k,0);rot("R",-35*k*aim,0,-8-18*k);
                rot("FR",-69+23*k,0,0);rot("L",-55*k,0,9+24*k);
                rot("FL",-9-38*k,0,0);staffX=-48*k*aim;staffZ=-8*k;
                if(main==GuardianSkill.LIGHT_WAVE||main==GuardianSkill.LIGHT_PILLARS){
                    rot("R",-75*k,0,-10);rot("FR",-69+43*k,0,0);staffX=-25*k+35*impact;
                }
                if(main==GuardianSkill.DARK_ORB||main==GuardianSkill.DARK_CHAINS){rot("L",-75*k,0,28*k+9);rot("FL",-45*k,0,0);}
                if(main.beacon()){rot("R",-100*k,0,-30*k);rot("FR",-30-20*k,0,0);rot("L",-85*k,0,45*k);staffX=-15*k;staffZ=-30*k;}
            }
        }
        if(halo!=GuardianSkill.NONE){
            float t=Mth.clamp((e.skillTick(true)+partial)/halo.duration,0,1),k=pulse(t);
            float active=Math.max(0,e.skillTick(true)+partial-halo.windup);
            drive=Math.max(drive,k*1.3F);
            switch(halo){
                case HALO_BLADES->{
                    rot("halo",0,0,32*k);
                    for(int i=0;i<6;i++){
                        float f=gaussian(active,i*9+5,4.0F);var rest=nodes.get(ids.get("ring"+i)).rest;
                        off("ring"+i,rest.x*f*.65F,rest.y*f*.65F,42*f);
                        rot("ring"+i,110*f,45*f,18*i*f);
                    }
                }
                case HALO_GUARD->{off("halo",0,-15*k,0);rot("halo",80*k,0,active*7*k);}
                case HALO_ECLIPSE,HALO_GRID,HALO_ULTIMATE->{
                    off("halo",0,halo==GuardianSkill.HALO_GRID?35*k:14*k,0);
                    rot("halo",halo==GuardianSkill.HALO_ULTIMATE?70*k:28*k,0,active*2*k);
                    for(int i=0;i<6;i++){
                        var r=nodes.get(ids.get("ring"+i)).rest;float spread=halo==GuardianSkill.HALO_GRID?1.6F:1.0F;
                        off("ring"+i,r.x*k*spread,r.y*k*spread,18*k);rot("ring"+i,45*k,25*k,i*14*k);
                    }
                }
                default->{}
            }
        }
        rot("cape",8+drive*10,turn*4,0);
        for(var c:cloth){
            int col=c.column,link=c.link;float wave=sin((drive>.1F&&!fly?walk:cycle)-link*.52F-col*.19F);
            float x,y,z;
            switch(c.kind){
                case "cape"->{x=link==0?5+5*drive+wave*2:3+4*drive+wave*(1.2F+2.2F*drive);
                    y=(turn*(1.1F+link*.35F)+wave*.8F)*drive;z=(col-2)*(link==0?1.8F:.30F)+wave*(.7F+drive*.9F);}
                case "front","back"->{float sign=c.kind.equals("front")?-1:1;
                    float stride=fly?drive*.65F:Math.abs(sin(walk-col*.9F))*drive;
                    x=sign*(link==0?18+stride*12:2+stride*3+wave*2);y=turn*1.1F;z=col*(link==0?6:.8F)+wave*.6F;}
                case "side"->{x=wave*(2+3*drive);y=turn*1.2F;z=col*(link==0?14+drive*5:2)+wave*.7F;}
                case "tabard"->{x=-(link==0?12+drive*9:2+drive*2)+wave*(1.3F+drive);y=turn*1.7F;z=wave*(.6F+drive);}
                default->{x=5+drive*4+wave*(2+drive);y=turn*2;z=col*(link==0?10:3)+wave*(1+drive);}
            }
            set(angles[c.node],x,y,z);
        }
        float death=Mth.clamp((e.deathTime+partial)/65F,0,1);
        if(death>0){
            float k=smooth((death-.08F)/.72F);
            off("root",0,1.5F*k,0);rot("root",-84*k,0,7*k);
            rot("head",24*k,0,0);rot("R",20*k,0,-8-25*k);rot("FR",-69*(1-k),0,0);
            rot("L",25*k,0,9+35*k);rot("legR",25*k,0,-8*k);rot("legL",-17*k,0,10*k);
            for(int i=0;i<6;i++){var r=nodes.get(ids.get("ring"+i)).rest;off("ring"+i,r.x*k*1.1F,r.y*k*.7F+10*k,-7*k);rot("ring"+i,k*100,k*45,i*k*24);}
            staffX=-18*k;staffZ=-78*k;
        }
        // Every node inherits its actual parent; no clothing panel is attached to world axes.
        for(int i=0;i<nodes.size();i++){
            Node n=nodes.get(i);if(n.name.equals("staff"))continue;
            var m=matrix[i];if(n.parent<0)m.identity();else m.set(matrix[n.parent]);
            float[] a=angles[i],o=offsets[i];
            m.translate(n.rest.x+o[0],n.rest.y+o[1],n.rest.z+o[2]).rotateZ(rad(a[2])).rotateY(rad(a[1])).rotateX(rad(a[0]));
        }
        // The independently posed staff is anchored to the transformed grip, not the shoulder.
        Vector3f grip=matrix[ids.get("FR")].transformPosition(new Vector3f(0,-11,2.8F));
        var staff=matrix[ids.get("staff")].identity().translate(grip).rotateZ(rad(staffZ)).rotateX(rad(staffX)).translate(0,-41,0);
        if(death>.22F){
            float release=smooth((death-.22F)/.55F);
            var fallen=new Matrix4f().translation(-16,3,3).rotateZ(rad(-12)).rotateX(rad(78)).translate(0,-42,0);
            staff.lerp(fallen,release);
        }
        // Server-synchronized independent ring segments. Position units are 1/256 block;
        // convert the world offset back to the guardian's model orientation.
        if(death==0){
            int[] tracks=e.haloPositions();
            float yaw=rad(Mth.rotLerp(partial,e.yBodyRotO,e.yBodyRot));
            float cos=Mth.cos(yaw),sin=Mth.sin(yaw);
            for(int i=0;i+3<tracks.length;i+=4){
                int segment=tracks[i];if(segment<0||segment>=6)continue;
                float x=tracks[i+1]/16F,y=tracks[i+2]/16F,z=tracks[i+3]/16F;
                var m=matrix[ids.get("ring"+segment)];
                m.identity().translate(x*cos+z*sin,y,-x*sin+z*cos);
                if(halo==GuardianSkill.HALO_BLADES)m.rotateZ(age*.8F).rotateY(age*.24F);
                else m.rotateY(yaw+segment*Mth.PI/3).rotateX(halo==GuardianSkill.HALO_GRID?Mth.HALF_PI:0);
            }
        }
    }
    @Override public void render(LighthouseGuardian e,float yaw,float partial,PoseStack pose,MultiBufferSource buffers,int light){
        if(!e.isInvisible()){
            animate(e,partial);
            float alpha=1-Mth.clamp((e.deathTime+partial-54)/11F,0,1);
            pose.pushPose();pose.mulPose(Axis.YP.rotationDegrees(-Mth.rotLerp(partial,e.yBodyRotO,e.yBodyRot)));
            pose.scale(1/16F,1/16F,1/16F);
            var out=buffers.getBuffer(alpha<.999F?RenderType.entityTranslucent(ATLAS):RenderType.entityCutoutNoCull(ATLAS));
            for(int i=0;i<nodes.size();i++){
                Matrix4f m=matrix[i];
                for(var v:nodes.get(i).vertices){
                    m.transformPosition(v.x,v.y,v.z,point);m.transformDirection(v.nx,v.ny,v.nz,normal);
                    float fade=v.glow&&e.deathTime>0?1-Mth.clamp((e.deathTime+partial)/55F,0,.8F):1F;
                    out.addVertex(pose.last().pose(),point.x,point.y,point.z).setColor(fade,fade,fade,alpha)
                        .setUv(v.u,v.v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(v.glow&&e.deathTime<55?15728880:light)
                        .setNormal(pose.last(),normal.x,normal.y,normal.z);
                }
            }
            pose.popPose();
        }
        super.render(e,yaw,partial,pose,buffers,light);
    }
    @Override public boolean shouldRender(LighthouseGuardian e,Frustum f,double x,double y,double z){
        return e.shouldRender(x,y,z)&&f.isVisible(e.getBoundingBox().inflate(e.haloPositions().length>0?42:4,e.haloPositions().length>0?15:3,e.haloPositions().length>0?42:4));
    }
    @Override public ResourceLocation getTextureLocation(LighthouseGuardian e){return ATLAS;}
    private static ResourceLocation id(String path){return ResourceLocation.fromNamespaceAndPath("slavicmyths",path);}
    public static void register(EntityRenderersEvent.RegisterRenderers event){event.registerEntityRenderer(GuardianContent.TYPE.get(),LighthouseGuardianRenderer::new);}
}
