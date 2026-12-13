package org.slavicmyths.client;

import com.google.gson.JsonArray;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.resources.ResourceLocation;
import org.slavicmyths.entity.boss.nether.posad.PosadBoss;
import org.slavicmyths.entity.boss.nether.posad.PosadBoss.Move;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

/** Dedicated two-phase model. Local +Z points forward; all meshes share one opaque atlas. */
public final class MytarModel extends EntityModel<PosadBoss> {
    public static final ResourceLocation ATLAS=ResourceLocation.fromNamespaceAndPath("slavicmyths","textures/entity/posad/mytar_v2.png");
    private static final ResourceLocation RIG=ResourceLocation.fromNamespaceAndPath("slavicmyths","posad_rigs/mytar_v2.json");
    private static final int TRIANGLES=2116;
    private static final float DEG=(float)(Math.PI/180);
    private enum Role { NONE,ROOT,BODY,HEAD,ROBE,RAG,MANTLE,LAPEL,PURSE,ARM,FORE,HAND,FINGER,GRIP,CHAIN,LINK,CHAINEND,LEG,BOOT }
    private record Node(float[] mesh,float x,float y,float z,float rx,float ry,float rz,float sx,float sy,float sz,Role role,int side,int index,int[] children){}
    private final Node[] nodes;
    private final int root;
    private final int[] lightFloor=new int[16];
    private Move action=Move.IDLE;
    private float age,move,hurt,death,look,lookPitch,hold,hit,step,cast,coin,transition;
    private int count=3;

    public MytarModel(){
        try(var reader=Minecraft.getInstance().getResourceManager().openAsReader(RIG)){
            var data=JsonParser.parseReader(reader).getAsJsonObject();
            if(!"mytar_v2".equals(data.get("id").getAsString()))throw new IllegalStateException("Mytar rig ID");
            var materials=data.getAsJsonObject("materials");
            lightFloor[materials.get("eyes").getAsInt()]=10;
            Map<String,float[]> meshes=new HashMap<>();
            for(var entry:data.getAsJsonObject("meshes").entrySet()){
                var quads=entry.getValue().getAsJsonArray();
                float[] vertices=new float[quads.size()*24];int n=0;
                for(var q:quads){var face=q.getAsJsonArray();if(face.size()!=24)throw new IllegalStateException("Invalid Mytar quad");for(var value:face){float v=value.getAsFloat();if(!Float.isFinite(v))throw new IllegalStateException("Non-finite Mytar vertex");vertices[n++]=v;}int m=(int)vertices[n-21];if(m<0||m>=16||m!=vertices[n-21])throw new IllegalStateException("Mytar material index");}
                meshes.put(entry.getKey(),vertices);
            }
            var raw=data.getAsJsonArray("nodes");nodes=new Node[raw.size()];
            ArrayList<ArrayList<Integer>> children=new ArrayList<>(nodes.length);for(int i=0;i<nodes.length;i++)children.add(new ArrayList<>());
            int rootIndex=-1,triangles=0;
            for(int i=0;i<nodes.length;i++){int parent=raw.get(i).getAsJsonObject().get("parent").getAsInt();if(parent==-1){if(rootIndex!=-1)throw new IllegalStateException("Multiple Mytar roots");rootIndex=i;}else if(parent>=0&&parent<i)children.get(parent).add(i);else throw new IllegalStateException("Invalid Mytar parent");}
            if(rootIndex<0)throw new IllegalStateException("Missing Mytar root");root=rootIndex;
            for(int i=0;i<nodes.length;i++){
                var n=raw.get(i).getAsJsonObject();float[] mesh=n.get("mesh").isJsonNull()?null:meshes.get(n.get("mesh").getAsString());
                if(!n.get("mesh").isJsonNull()&&mesh==null)throw new IllegalStateException("Missing Mytar mesh");if(mesh!=null)triangles+=mesh.length/24*2;
                JsonArray p=n.getAsJsonArray("p"),r=n.getAsJsonArray("r"),s=n.getAsJsonArray("s");String role=n.get("role").getAsString();
                nodes[i]=new Node(mesh,f(p,0),f(p,1),f(p,2),f(r,0),f(r,1),f(r,2),f(s,0),f(s,1),f(s,2),role.isEmpty()?Role.NONE:Role.valueOf(role.toUpperCase(java.util.Locale.ROOT)),n.get("side").getAsInt(),n.get("index").getAsInt(),children.get(i).stream().mapToInt(Integer::intValue).toArray());
                if(nodes[i].sx<=0||nodes[i].sy<=0||nodes[i].sz<=0)throw new IllegalStateException("Invalid Mytar scale");
            }
            if(triangles!=TRIANGLES||triangles!=data.get("triangles").getAsInt())throw new IllegalStateException("Mytar triangle budget: "+triangles);
        }catch(java.io.IOException ex){throw new IllegalStateException("Missing Mytar rig",ex);}
    }
    private static float f(JsonArray a,int i){return a.get(i).getAsFloat();}
    private static float unit(float x){return Math.max(0,Math.min(1,x));}
    private static float smooth(float x){x=unit(x);return x*x*(3-2*x);}
    private static float sin(float x){return (float)Math.sin(x);}
    @Override public void setupAnim(PosadBoss e,float walk,float amount,float tickAge,float yaw,float pitch){
        float partial=unit(tickAge-e.tickCount);age=tickAge/20F;death=e.deathTime>0?smooth((e.deathTime+partial)/20F):0;
        move=Math.max(unit(amount),unit((float)e.getDeltaMovement().horizontalDistance()*4F))*(1-death);
        hurt=e.hurtTime>0?sin((e.hurtTime-partial)*1.1F)*unit(e.hurtTime/10F):0;
        look=-Math.clamp(yaw,-30F,30F)*DEG*(1-death);lookPitch=Math.clamp(pitch,-15F,15F)*DEG*(1-death);
        action=death>0?Move.IDLE:e.move();float rem=Math.max(0,e.actionRemaining()-partial);
        int duration=switch(action){case WINDUP_SICKLE->38;case WINDUP_CHAIN,WINDUP_COINS->40;case RECOVERY->35;default->0;};
        float t=duration-rem,release=action==Move.WINDUP_SICKLE?24:26;
        float prep=duration>0?smooth(t/release):0,rec=duration>0?1-smooth((t-release)/Math.max(1F,duration-release)):0;
        hold=prep*rec;hit=duration>0?smooth((t-release+5)/5)*rec:0;
        step=sin(walk*.67F)*move;
        cast=action==Move.WINDUP_CHAIN?Math.min(smooth((24-rem)/10),smooth(rem/8)):0;
        count=3+Math.round(21*cast);coin=0;
        if(action==Move.WINDUP_COINS){coin=Math.max(Math.max(0,1-Math.abs(rem-16)/4F),Math.max(Math.max(0,1-Math.abs(rem-8)/4F),Math.max(0,1-Math.abs(rem-1)/4F)));}
        transition=action==Move.RECOVERY&&e.phase()==2?sin((float)Math.PI*unit(t/35F)):0;
    }
    private void draw(float[] mesh,PoseStack pose,VertexConsumer out,int light,int overlay,int color){
        var p=pose.last();for(int i=0;i<mesh.length;i+=24){int floor=lightFloor[(int)mesh[i+3]],packed=floor==0?light:LightTexture.pack(Math.max(floor,LightTexture.block(light)),LightTexture.sky(light));for(int j=i+4;j<i+24;j+=5){out.addVertex(p.pose(),mesh[j],mesh[j+1],mesh[j+2]).setColor(color).setUv(mesh[j+3],mesh[j+4]).setOverlay(overlay).setLight(packed).setNormal(p,mesh[i],mesh[i+1],mesh[i+2]);}}
    }
    private void renderNode(int index,PoseStack pose,VertexConsumer out,int light,int overlay,int color){
        Node n=nodes[index];float x=n.x,y=n.y,z=n.z,rx=n.rx,ry=n.ry,rz=n.rz,sx=n.sx,sy=n.sy,sz=n.sz;
        int i=n.index,side=n.side;float w=sin(age*2.4F-i*.62F);
        switch(n.role){
            case ROOT -> {y+=.22F*sin(age*2)*(1-death)+Math.abs(step)*.32F-death*2;rz+=.055F*hurt+1.25F*death;}
            case BODY -> {rx+=.05F*move+(action==Move.WINDUP_SICKLE?-.13F*hold+.22F*hit:0);ry+=.05F*step+(action==Move.WINDUP_SICKLE?-.22F*hold+.48F*hit:0);}
            case HEAD -> {ry+=look;rx+=lookPitch-.09F*hold;}
            case ROBE -> rx+=.035F*sin(age*2)+.04F*move;
            case RAG -> {rx+=.045F*w+.065F*move+.05F*hold;rz+=.018F*sin(age*2+i);}
            case MANTLE -> rx+=.04F*w+.13F*move+.07F*hold;
            case LAPEL -> rx+=.04F*w;
            case PURSE -> rx+=.10F*sin(age*3+i)*(.3F+move)+.09F*hit;
            case ARM -> {
                rx-=side*step*.18F;
                if(action==Move.WINDUP_SICKLE&&side==1){rx+=.65F*hold-1.85F*hit;ry+=-.45F*hold+.85F*hit;rz+=.27F*hold;}
                if(action==Move.WINDUP_CHAIN&&side==-1){rx+=.45F*hold-1.6F*hit;rz-=.25F*hold*(1-cast);ry+=.32F*hold*sin(age*8)*(1-cast);}
                if(action==Move.WINDUP_COINS&&side==1){rx-=1.1F*hold+.30F*coin;rz+=.30F*hold;}
                rz+=side*.35F*transition;
            }
            case FORE -> rx-=action==Move.WINDUP_SICKLE&&side==1?.7F*hold-.3F*hit:action==Move.WINDUP_CHAIN&&side==-1?.45F*hold-.25F*hit:action==Move.WINDUP_COINS&&side==1?.65F*hold-.35F*coin:0;
            case HAND -> rx+=.10F*hit;
            case CHAIN -> {rx+=.12F*sin(age*3)*(1-cast)-.5F*cast;rz+=.16F*sin(age*2)*(1-cast);}
            case LINK -> {if(i>=count)return;}
            case CHAINEND -> y=-.78F-(count-1)*1.48F-.72F-3.32F;
            case LEG -> rx+=side*step*.26F;
            case BOOT -> rx-=side*step*.14F;
            default -> {}
        }
        pose.pushPose();pose.translate(x,y,z);if(rz!=0)pose.mulPose(Axis.ZP.rotation(rz));if(ry!=0)pose.mulPose(Axis.YP.rotation(ry));if(rx!=0)pose.mulPose(Axis.XP.rotation(rx));if(sx!=1||sy!=1||sz!=1)pose.scale(sx,sy,sz);if(n.mesh!=null)draw(n.mesh,pose,out,light,overlay,color);for(int child:n.children)renderNode(child,pose,out,light,overlay,color);pose.popPose();
    }
    @Override public void renderToBuffer(PoseStack pose,VertexConsumer out,int light,int overlay,int color){pose.pushPose();pose.translate(0,1.501F,0);pose.scale(1/16F,-1/16F,-1/16F);renderNode(root,pose,out,light,overlay,color);pose.popPose();}
}
