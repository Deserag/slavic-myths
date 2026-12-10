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
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Quaternionf;
import org.slavicmyths.marine.cursedship.boss.*;

/** Render the authored cuboid rig, with independent bones and synchronized combat state. */
public final class HelmsmanRenderer extends EntityRenderer<Helmsman> {
    private static final int[][] CORNERS={{-1,-1,-1},{1,-1,-1},{1,1,-1},{-1,1,-1},{-1,-1,1},{1,-1,1},{1,1,1},{-1,1,1}};
    private static final int[][] FACES={{0,3,2,1},{4,5,6,7},{0,4,7,3},{1,2,6,5},{0,1,5,4},{3,7,6,2}};
    private static final int[][] NORMALS={{0,0,-1},{0,0,1},{-1,0,0},{1,0,0},{0,-1,0},{0,1,0}};
    private record Vertex(float x,float y,float z,float u,float v,float nx,float ny,float nz,boolean glow){}
    private record Node(String name,int parent,Vector3f pivot,Vector3f rest,List<Vertex> vertices){}
    private final List<Node> nodes=new ArrayList<>();
    private final Matrix4f[] matrices;
    private final Map<String,Integer> ids=new HashMap<>();
    private final ResourceLocation texture;
    private final Vector3f point=new Vector3f(),normal=new Vector3f();
    private final boolean female;
    public HelmsmanRenderer(EntityRendererProvider.Context context,boolean female){
        super(context);this.female=female;shadowRadius=.42F;
        String name=female?"navigator":"captain";texture=id("cursed_helmsmen/"+name+".png");
        JsonObject model;
        try(var stream=Minecraft.getInstance().getResourceManager().open(id("cursed_helmsmen/"+name+".json"));var reader=new InputStreamReader(stream,StandardCharsets.UTF_8)){
            model=JsonParser.parseReader(reader).getAsJsonObject();
        }catch(Exception e){throw new IllegalStateException("Cannot load authored helmsman rig "+name,e);}
        for(var e:model.getAsJsonObject("bones").entrySet()){
            var bone=e.getValue().getAsJsonObject();var parent=bone.get("parent");
            int p=parent.isJsonNull()?-1:ids.get(parent.getAsString());
            ids.put(e.getKey(),nodes.size());nodes.add(new Node(e.getKey(),p,vec(bone.getAsJsonArray("pivot")),vec(bone.getAsJsonArray("rotation")),new ArrayList<>()));
        }
        var palette=new ArrayList<>(model.getAsJsonObject("colors").keySet());
        for(var entry:model.getAsJsonArray("cubes")){
            var b=entry.getAsJsonObject();String color=b.get("color").getAsString();int tile=palette.indexOf(color);
            if(tile<0)throw new IllegalStateException("Missing helmsman palette "+color);
            var center=vec(b.getAsJsonArray("center"));var size=vec(b.getAsJsonArray("size"));var pivot=vec(b.getAsJsonArray("pivot"));var rotation=vec(b.getAsJsonArray("rotation"));
            var local=new Matrix4f().translation(pivot).rotateZ(rad(rotation.z)).rotateY(rad(rotation.y)).rotateX(rad(rotation.x)).translate(-pivot.x,-pivot.y,-pivot.z);
            boolean glow=color.equals("eye")||color.equals("glow");
            var out=nodes.get(ids.get(b.get("bone").getAsString())).vertices();
            float ux=tile%8*16+.5F,vy=tile/8*16+.5F;
            for(int f=0;f<6;f++){
                var n=local.transformDirection(new Vector3f(NORMALS[f][0],NORMALS[f][1],NORMALS[f][2]));
                for(int k=0;k<4;k++){
                    var corner=CORNERS[FACES[f][k]];
                    var v=local.transformPosition(new Vector3f(center.x+corner[0]*size.x/2,center.y+corner[1]*size.y/2,center.z+corner[2]*size.z/2));
                    out.add(new Vertex(v.x,v.y,v.z,(ux+(k==1||k==2?15:0))/128F,(vy+(k>=2?15:0))/128F,n.x,n.y,n.z,glow));
                }
            }
        }
        matrices=new Matrix4f[nodes.size()];for(int i=0;i<matrices.length;i++)matrices[i]=new Matrix4f();
    }
    private static Vector3f vec(JsonArray a){return new Vector3f(a.get(0).getAsFloat(),a.get(1).getAsFloat(),a.get(2).getAsFloat());}
    private static float rad(float d){return d*Mth.DEG_TO_RAD;}
    private void animate(Helmsman e,float partial){
        float time=e.tickCount+partial, walk=e.walkAnimation.position(partial),speed=Math.min(1,e.walkAnimation.speed(partial)*3);
        float cast=(e.skillTick()+partial)/e.skill().duration;
        float pulse=(float)Math.sin(Math.PI*Mth.clamp(cast,0,1));
        for(int i=0;i<nodes.size();i++){
            Node n=nodes.get(i);String name=n.name;var a=new Vector3f(n.rest);
            if(name.equals("R_thigh"))a.x+=Mth.cos(walk*.8F)*35*speed;
            if(name.equals("L_thigh"))a.x-=Mth.cos(walk*.8F)*35*speed;
            if(name.equals("R_arm")){a.x-=Mth.cos(walk*.8F)*18*speed;a.z-=8;}
            if(name.equals("L_arm")){a.x+=Mth.cos(walk*.8F)*18*speed;a.z+=8;}
            if(name.startsWith("hair_")||name.startsWith("flowing_lock")||name.startsWith("temple_")||name.startsWith("frontlock"))a.x+=Mth.sin(time*.12F+i*.2F)*2;
            if(name.startsWith("coat_")||name.startsWith("front_coat_"))a.x+=Mth.sin(time*.12F+i*.2F)*(2+speed*3);
            if(name.equals("head")){a.y+=Mth.clamp(Mth.wrapDegrees(e.getYHeadRot()-e.yBodyRot),-45,45);a.x+=e.getXRot()*.4F;}
            if(name.equals("lantern"))a.z+=Mth.sin(time*.13F)*6;
            if(name.equals("R_arm")||name.equals("L_arm")){
                boolean right=name.equals("R_arm");
                switch(e.skill()){
                    case PARRY,COUNTER -> {a.x-=70*pulse;a.z+=(right?40:-40)*pulse;}
                    case COMBO,VENGEANCE -> {a.x-=Mth.sin(cast*(e.skill()==HelmsmanSkill.COMBO?8:10)*Mth.PI)*65*pulse;a.z+=(right?35:-25)*pulse;}
                    case SWEEP,DASH,BREAK_GUARD,BOARDING -> {a.x-=100*pulse;a.z+=(right?-40:25)*pulse;}
                    case HARPOON,HOOK,TRAP -> {if(right)a.x-=125*pulse;}
                    case VOLLEY,SOULS,VORTEX,RAIN,WARD,DEAD_SEA,SKY,LAMENT,ORDER,CREW,OATH,CHAIN,ENRAGE -> {a.x-=65*pulse;a.z+=(right?-25:25)*pulse;}
                    default -> {}
                }
            }
            if(name.equals("R_forearm")||name.equals("L_forearm")){
                if(e.skill()==HelmsmanSkill.PARRY||e.skill()==HelmsmanSkill.COUNTER)a.x-=45*pulse;
                else if(e.skill()!=HelmsmanSkill.NONE)a.x-=25*pulse;
            }
            if(name.equals("root")&&e.deathTime>0)a.z+=Math.min(90,(e.deathTime+partial)*4.5F);
            if(name.equals("harpoon")){a.x-=25;a.z+=25;}
            var m=matrices[i];if(n.parent<0)m.identity();else m.set(matrices[n.parent]);
            m.translate(n.pivot.x,n.pivot.y,n.pivot.z).rotateZ(rad(a.z)).rotateY(rad(a.y)).rotateX(rad(a.x)).translate(-n.pivot.x,-n.pivot.y,-n.pivot.z);
        }
    }
    private void emit(PoseStack pose,VertexConsumer out,Node node,Matrix4f m,int light){
        for(var v:node.vertices){
            m.transformPosition(v.x,v.y,v.z,point);m.transformDirection(v.nx,v.ny,v.nz,normal);
            out.addVertex(pose.last().pose(),point.x,point.y,point.z).setColor(1F,1F,1F,1F)
                .setUv(v.u,v.v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(v.glow?15728880:light)
                .setNormal(pose.last(),normal.x,normal.y,normal.z);
        }
    }
    @Override public void render(Helmsman e,float yaw,float partial,PoseStack pose,MultiBufferSource buffers,int light){
        if(!e.isInvisible()){
            animate(e,partial);int[] flight=e.harpoon();var out=buffers.getBuffer(RenderType.entityCutoutNoCull(texture));
            pose.pushPose();pose.mulPose(Axis.YP.rotationDegrees(180-Mth.rotLerp(partial,e.yBodyRotO,e.yBodyRot)));pose.scale(1/16F,1/16F,1/16F);
            for(int i=0;i<nodes.size();i++)if(!(flight.length==6&&nodes.get(i).name.equals("harpoon")))emit(pose,out,nodes.get(i),matrices[i],light);
            pose.popPose();
            if(female&&flight.length==6){
                Node n=nodes.get(ids.get("harpoon"));Vector3f d=new Vector3f(flight[3],flight[4],flight[5]);
                if(d.lengthSquared()>.01F){
                    pose.pushPose();pose.translate(flight[0]/256F,flight[1]/256F,flight[2]/256F);pose.scale(1/16F,1/16F,1/16F);
                    Matrix4f m=new Matrix4f().rotate(new Quaternionf().rotationTo(new Vector3f(0,1,0),d.normalize())).translate(-n.pivot.x,-n.pivot.y,-n.pivot.z);
                    emit(pose,out,n,m,light);pose.popPose();
                }
            }
        }
        super.render(e,yaw,partial,pose,buffers,light);
    }
    @Override public ResourceLocation getTextureLocation(Helmsman e){return texture;}
    private static ResourceLocation id(String path){return ResourceLocation.fromNamespaceAndPath("slavicmyths",path);}
    public static void register(EntityRenderersEvent.RegisterRenderers e){
        e.registerEntityRenderer(HelmsmenContent.CAPTAIN.get(),c->new HelmsmanRenderer(c,false));
        e.registerEntityRenderer(HelmsmenContent.NAVIGATOR.get(),c->new HelmsmanRenderer(c,true));
    }
}
