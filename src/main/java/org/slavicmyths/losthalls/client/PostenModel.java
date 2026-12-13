package org.slavicmyths.losthalls.client;

import com.google.gson.JsonArray;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.resources.ResourceLocation;
import org.slavicmyths.entity.boss.nether.halls.PostenMob;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

/** Dedicated two-phase model. Local +Z points forward; all meshes share one opaque atlas. */
public final class PostenModel extends EntityModel<PostenMob> {
    public static final ResourceLocation ATLAS=ResourceLocation.fromNamespaceAndPath("slavicmyths","textures/entity/lost_halls/posten_v2.png");
    private static final ResourceLocation RIG=ResourceLocation.fromNamespaceAndPath("slavicmyths","lost_halls_rigs/posten_v2.json");
    private static final int TRIANGLES=1900;
    private static final float DEG=(float)(Math.PI/180);
    private enum Role { NONE,ROOT,BODY,HEAD,RING,MASK,SKIRT,RAG,TIP,MANTLE,SASH,ARM,FOREARM,HAND,FINGER,CHAIN,LANTERN }
    private record Node(float[] mesh,float x,float y,float z,float rx,float ry,float rz,float sx,float sy,float sz,Role role,int side,int index,int[] children){}
    private final Node[] nodes;
    private final int root;
    private final int[] lightFloor=new int[16];
    private int mask,cast;
    private float age,move,hurt,death,look,lookPitch,hold,hit,turn,transit;

    public PostenModel(){
        try(var reader=Minecraft.getInstance().getResourceManager().openAsReader(RIG)){
            var data=JsonParser.parseReader(reader).getAsJsonObject();
            if(!"posten_v2".equals(data.get("id").getAsString()))throw new IllegalStateException("Posten rig ID");
            var materials=data.getAsJsonObject("materials");
            for(String name:new String[]{"sorrow","anger","decay","silence"})lightFloor[materials.get(name).getAsInt()]=7;
            lightFloor[materials.get("light").getAsInt()]=14;
            Map<String,float[]> meshes=new HashMap<>();
            for(var entry:data.getAsJsonObject("meshes").entrySet()){
                var quads=entry.getValue().getAsJsonArray();
                float[] vertices=new float[quads.size()*24];int n=0;
                for(var q:quads){var face=q.getAsJsonArray();if(face.size()!=24)throw new IllegalStateException("Invalid Posten quad");for(var value:face){float v=value.getAsFloat();if(!Float.isFinite(v))throw new IllegalStateException("Non-finite Posten vertex");vertices[n++]=v;}int m=(int)vertices[n-21];if(m<0||m>=16||m!=vertices[n-21])throw new IllegalStateException("Posten material index");}
                meshes.put(entry.getKey(),vertices);
            }
            var raw=data.getAsJsonArray("nodes");nodes=new Node[raw.size()];
            ArrayList<ArrayList<Integer>> children=new ArrayList<>(nodes.length);for(int i=0;i<nodes.length;i++)children.add(new ArrayList<>());
            int rootIndex=-1,triangles=0;
            for(int i=0;i<nodes.length;i++){int parent=raw.get(i).getAsJsonObject().get("parent").getAsInt();if(parent==-1){if(rootIndex!=-1)throw new IllegalStateException("Multiple Posten roots");rootIndex=i;}else if(parent>=0&&parent<i)children.get(parent).add(i);else throw new IllegalStateException("Invalid Posten parent");}
            if(rootIndex<0)throw new IllegalStateException("Missing Posten root");root=rootIndex;
            for(int i=0;i<nodes.length;i++){
                var n=raw.get(i).getAsJsonObject();float[] mesh=n.get("mesh").isJsonNull()?null:meshes.get(n.get("mesh").getAsString());
                if(!n.get("mesh").isJsonNull()&&mesh==null)throw new IllegalStateException("Missing Posten mesh");if(mesh!=null)triangles+=mesh.length/24*2;
                JsonArray p=n.getAsJsonArray("p"),r=n.getAsJsonArray("r"),s=n.getAsJsonArray("s");String role=n.get("role").getAsString();
                nodes[i]=new Node(mesh,f(p,0),f(p,1),f(p,2),f(r,0),f(r,1),f(r,2),f(s,0),f(s,1),f(s,2),role.isEmpty()?Role.NONE:Role.valueOf(role.toUpperCase(java.util.Locale.ROOT)),n.get("side").getAsInt(),n.get("index").getAsInt(),children.get(i).stream().mapToInt(Integer::intValue).toArray());
                if(nodes[i].sx<=0||nodes[i].sy<=0||nodes[i].sz<=0)throw new IllegalStateException("Invalid Posten scale");
            }
            if(triangles!=TRIANGLES||triangles!=data.get("triangles").getAsInt())throw new IllegalStateException("Posten triangle budget: "+triangles);
        }catch(java.io.IOException ex){throw new IllegalStateException("Missing Posten rig",ex);}
    }
    private static float f(JsonArray a,int i){return a.get(i).getAsFloat();}
    private static float unit(float x){return Math.max(0,Math.min(1,x));}
    private static float smooth(float x){x=unit(x);return x*x*(3-2*x);}
    private static float sin(float x){return (float)Math.sin(x);}
    @Override public void setupAnim(PostenMob e,float walk,float amount,float tickAge,float yaw,float pitch){
        float partial=unit(tickAge-e.tickCount);age=tickAge/20F;
        mask=Math.floorMod(e.mask(),4);cast=e.cast();float time=cast==0?0:e.castTime(partial);
        death=cast==6?unit(time/80F):unit((e.deathTime>0?e.deathTime+partial:0)/20F);
        move=Math.max(unit(amount),unit((float)e.getDeltaMovement().horizontalDistance()*4F))*(1-death);
        hurt=e.hurtTime>0?sin((e.hurtTime-partial)*1.1F)*unit(e.hurtTime/10F):0;
        look=-Math.clamp(yaw,-15F,15F)*DEG*(1-death);lookPitch=Math.clamp(pitch,-7.5F,7.5F)*DEG*(1-death);
        boolean active=cast>=1&&cast<=4&&death==0;
        int release=mask==0?24:mask==1?20:28;
        float prep=active?smooth(time/release):0,rec=active?1-smooth((time-release)/20F):0;
        hold=prep*rec;hit=active?smooth((time-release+5F)/5F)*rec:0;
        // The clone field is not synchronized to the client; stage is.
        turn=e.stage()==0&&active?mask-1+smooth(time/12F):mask;
        transit=cast==5?Math.max(.05F,(float)Math.abs(Math.cos(time*Math.PI/32))):1F;
    }
    private void draw(float[] mesh,PoseStack pose,VertexConsumer out,int light,int overlay,int color){
        var p=pose.last();for(int i=0;i<mesh.length;i+=24){int floor=lightFloor[(int)mesh[i+3]],packed=floor==0?light:LightTexture.pack(Math.max(floor,LightTexture.block(light)),LightTexture.sky(light));for(int j=i+4;j<i+24;j+=5){out.addVertex(p.pose(),mesh[j],mesh[j+1],mesh[j+2]).setColor(color).setUv(mesh[j+3],mesh[j+4]).setOverlay(overlay).setLight(packed).setNormal(p,mesh[i],mesh[i+1],mesh[i+2]);}}
    }
    private void renderNode(int index,PoseStack pose,VertexConsumer out,int light,int overlay,int color){
        Node n=nodes[index];float x=n.x,y=n.y,z=n.z,rx=n.rx,ry=n.ry,rz=n.rz,sx=n.sx,sy=n.sy,sz=n.sz;
        int i=n.index,side=n.side;float w=sin(age*2.4F-i*.62F);
        switch(n.role){
            case ROOT -> {y+=.55F*sin(age*2)*(1-death)-death*8;rx+=.09F*move+.7F*death;rz+=.07F*hurt+.18F*death;sy*=transit;}
            case BODY -> rx-=.06F*hold;
            case HEAD -> {ry+=look;rx+=lookPitch-.08F*hold;}
            case RING -> ry-=turn*(float)Math.PI/2F;
            case MASK -> y+=.10F*death*sin(i*2F);
            case SKIRT -> rx+=.03F*sin(age*1.7F)+.05F*move;
            case RAG -> {rx+=.05F*w+.11F*move+.10F*hold;rz+=.035F*sin(age*2+i)+side*.07F*death;}
            case TIP -> {rx+=.075F*sin(age*2.4F-i*.62F-.7F)+.12F*move+.10F*hold;rz+=side*.12F*death;}
            case MANTLE -> rx+=.045F*w+.13F*move+.08F*hold;
            case SASH -> rx+=.055F*w-.04F*hit;
            case ARM -> {
                rx+=.035F*sin(age*2.2F+side)-.12F*move;float a=0,b=0;
                switch(mask){
                    case 0 -> {a=.92F*hold-.25F*hit;b=side*(.35F*hold+.42F*hit);}
                    case 1 -> {a=side==1?1.40F*hold-.15F*hit:.30F*hold;b=side*.16F*hold;}
                    case 2 -> {a=-.30F*hold+.45F*hit;b=side*.55F*hold;}
                    case 3 -> {a=1.28F*hold-.15F*hit;b=side*.17F*hold;}
                    default -> {}
                }
                rx-=a;rz+=b;
            }
            case FOREARM -> rx-=mask==1&&side==1?.60F*hold-.45F*hit:mask==3?.48F*hold-.32F*hit:.28F*hold;
            case HAND -> rx-=.12F*hit;
            case FINGER -> rx+=.12F*hold-.20F*hit;
            case CHAIN -> {rx+=.12F*sin(age*2.8F+side)+.18F*move+.18F*hit;rz+=side*.08F*sin(age*2.1F);}
            case LANTERN -> rx-=.09F*sin(age*2.8F+side-.5F);
            default -> {}
        }
        pose.pushPose();pose.translate(x,y,z);if(rz!=0)pose.mulPose(Axis.ZP.rotation(rz));if(ry!=0)pose.mulPose(Axis.YP.rotation(ry));if(rx!=0)pose.mulPose(Axis.XP.rotation(rx));if(sx!=1||sy!=1||sz!=1)pose.scale(sx,sy,sz);if(n.mesh!=null)draw(n.mesh,pose,out,light,overlay,color);for(int child:n.children)renderNode(child,pose,out,light,overlay,color);pose.popPose();
    }
    @Override public void renderToBuffer(PoseStack pose,VertexConsumer out,int light,int overlay,int color){pose.pushPose();pose.translate(0,1.501F,0);pose.scale(1/16F,-1/16F,-1/16F);renderNode(root,pose,out,light,overlay,color);pose.popPose();}
}
