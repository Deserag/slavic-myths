package org.slavicmyths.blackcinder.client;

import com.google.gson.JsonArray;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.resources.ResourceLocation;
import org.slavicmyths.entity.boss.nether.cinder.CinderMob;
import org.slavicmyths.entity.boss.nether.cinder.CinderMob.Action;
import org.slavicmyths.entity.boss.nether.cinder.rules.CinderActionRules;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

/** Dedicated two-phase model. Local +Z points forward; all meshes share one opaque atlas. */
public final class ZharenitsaModel extends EntityModel<CinderMob> {
    public static final ResourceLocation ATLAS=ResourceLocation.fromNamespaceAndPath("slavicmyths","textures/entity/cinder/zharenitsa_c.png");
    private static final ResourceLocation RIG=ResourceLocation.fromNamespaceAndPath("slavicmyths","cinder_rigs/zharenitsa_c.json");
    private static final int TRIANGLES=1664;
    private static final float DEG=(float)(Math.PI/180);
    private enum Role { NONE,ROOT,BODY,HEAD,HAIR,HAIRTIP,CROWN,SPIKE,DRESS,PANEL,TASSEL,MANTLE,SLEEVE,HEART,ARM,FOREARM,HAND }
    private record Node(float[] mesh,float x,float y,float z,float rx,float ry,float rz,float sx,float sy,float sz,Role role,int side,int index,int[] children){}
    private final Node[] nodes;
    private final int root;
    private final int[] lightFloor=new int[16];
    private Action action=Action.IDLE;
    private float age,move,hurt,death,look,lookPitch,hold,contact,active,phase;

    public ZharenitsaModel(){
        try(var reader=Minecraft.getInstance().getResourceManager().openAsReader(RIG)){
            var data=JsonParser.parseReader(reader).getAsJsonObject();
            if(!"zharenitsa_c".equals(data.get("id").getAsString()))throw new IllegalStateException("Zharenitsa rig ID");
            var materials=data.getAsJsonObject("materials");
            lightFloor[materials.get("face").getAsInt()]=7;
            lightFloor[materials.get("ember").getAsInt()]=12;
            lightFloor[materials.get("core").getAsInt()]=15;
            lightFloor[materials.get("fireTip").getAsInt()]=12;
            Map<String,float[]> meshes=new HashMap<>();
            for(var entry:data.getAsJsonObject("meshes").entrySet()){
                var quads=entry.getValue().getAsJsonArray();
                float[] vertices=new float[quads.size()*24];int n=0;
                for(var q:quads){var face=q.getAsJsonArray();if(face.size()!=24)throw new IllegalStateException("Invalid Zharenitsa quad");for(var value:face){float v=value.getAsFloat();if(!Float.isFinite(v))throw new IllegalStateException("Non-finite Zharenitsa vertex");vertices[n++]=v;}int m=(int)vertices[n-21];if(m<0||m>=16||m!=vertices[n-21])throw new IllegalStateException("Zharenitsa material index");}
                meshes.put(entry.getKey(),vertices);
            }
            var raw=data.getAsJsonArray("nodes");nodes=new Node[raw.size()];
            ArrayList<ArrayList<Integer>> children=new ArrayList<>(nodes.length);for(int i=0;i<nodes.length;i++)children.add(new ArrayList<>());
            int rootIndex=-1,triangles=0;
            for(int i=0;i<nodes.length;i++){int parent=raw.get(i).getAsJsonObject().get("parent").getAsInt();if(parent==-1){if(rootIndex!=-1)throw new IllegalStateException("Multiple Zharenitsa roots");rootIndex=i;}else if(parent>=0&&parent<i)children.get(parent).add(i);else throw new IllegalStateException("Invalid Zharenitsa parent");}
            if(rootIndex<0)throw new IllegalStateException("Missing Zharenitsa root");root=rootIndex;
            for(int i=0;i<nodes.length;i++){
                var n=raw.get(i).getAsJsonObject();float[] mesh=n.get("mesh").isJsonNull()?null:meshes.get(n.get("mesh").getAsString());
                if(!n.get("mesh").isJsonNull()&&mesh==null)throw new IllegalStateException("Missing Zharenitsa mesh");if(mesh!=null)triangles+=mesh.length/24*2;
                JsonArray p=n.getAsJsonArray("p"),r=n.getAsJsonArray("r"),s=n.getAsJsonArray("s");String role=n.get("role").getAsString();
                nodes[i]=new Node(mesh,f(p,0),f(p,1),f(p,2),f(r,0),f(r,1),f(r,2),f(s,0),f(s,1),f(s,2),role.isEmpty()?Role.NONE:Role.valueOf(role.toUpperCase(java.util.Locale.ROOT)),n.get("side").getAsInt(),n.get("index").getAsInt(),children.get(i).stream().mapToInt(Integer::intValue).toArray());
                if(nodes[i].sx<=0||nodes[i].sy<=0||nodes[i].sz<=0)throw new IllegalStateException("Invalid Zharenitsa scale");
            }
            if(triangles!=TRIANGLES||triangles!=data.get("triangles").getAsInt())throw new IllegalStateException("Zharenitsa triangle budget: "+triangles);
        }catch(java.io.IOException ex){throw new IllegalStateException("Missing Zharenitsa rig",ex);}
    }
    private static float f(JsonArray a,int i){return a.get(i).getAsFloat();}
    private static float unit(float x){return Math.max(0,Math.min(1,x));}
    private static float smooth(float x){x=unit(x);return x*x*(3-2*x);}
    private static float sin(float x){return (float)Math.sin(x);}
    @Override public void setupAnim(CinderMob e,float walk,float amount,float tickAge,float yaw,float pitch){
        float partial=unit(tickAge-e.tickCount);age=tickAge/20F;death=e.deathTime>0?unit((e.deathTime+partial)/20F):0;
        move=Math.max(unit(amount),unit((float)e.getDeltaMovement().horizontalDistance()*4F))*(1-death);hurt=e.hurtTime>0?sin((e.hurtTime-partial)*1.1F)*unit(e.hurtTime/10F):0;
        look=-Math.clamp(yaw,-15F,15F)*DEG*(1-death);lookPitch=Math.clamp(pitch,-7.5F,7.5F)*DEG*(1-death);
        action=death>0?Action.IDLE:e.action();float time=action==Action.IDLE?0:e.actionTime(partial);int release=CinderActionRules.windup(action),duration=CinderActionRules.duration(action);
        float prep=release==0?0:smooth(time/release),recover=release==0?0:1-smooth((time-release)/Math.max(1F,duration-release));
        hold=prep*recover;contact=release==0?0:smooth((time-release+6F)/6F)*recover;active=action==Action.VORTEX?prep*(1-smooth((time-release-52F)/18F)):hold;
        phase=action==Action.PHASE?prep:e.second()?1:0;
    }
    private void draw(float[] mesh,PoseStack pose,VertexConsumer out,int light,int overlay,int color){
        var p=pose.last();for(int i=0;i<mesh.length;i+=24){int floor=lightFloor[(int)mesh[i+3]],packed=floor==0?light:LightTexture.pack(Math.max(floor,LightTexture.block(light)),LightTexture.sky(light));for(int j=i+4;j<i+24;j+=5){out.addVertex(p.pose(),mesh[j],mesh[j+1],mesh[j+2]).setColor(color).setUv(mesh[j+3],mesh[j+4]).setOverlay(overlay).setLight(packed).setNormal(p,mesh[i],mesh[i+1],mesh[i+2]);}}
    }
    private void renderNode(int index,PoseStack pose,VertexConsumer out,int light,int overlay,int color){
        Node n=nodes[index];float x=n.x,y=n.y,z=n.z,rx=n.rx,ry=n.ry,rz=n.rz,sx=n.sx,sy=n.sy,sz=n.sz;int i=n.index,side=n.side;float wave=sin(age*2.7F-i*.78F);
        switch(n.role){
            case ROOT -> {y+=.6F*sin(age*2.2F)*(1-death)-death*7F;rx+=.09F*move+death*.55F;rz+=.055F*hurt+death*.19F;}
            case BODY -> {ry+=.05F*sin(age*1.25F)*move+(action==Action.SHIFT?.30F*hold:0);rx-=.07F*hold;}
            case HEAD -> {ry+=look;rx+=lookPitch-.09F*hold;}
            case HAIR -> {rx+=.065F*wave+.15F*move+.16F*active+.14F*phase;rz+=side*(.04F*sin(age*2.4F+i*.7F)+.13F*active+.10F*phase);}
            case HAIRTIP -> {rx+=.11F*sin(age*2.7F-i*.78F-.7F)+.22F*move+.20F*active+.14F*phase;rz+=side*.12F*phase;}
            case CROWN -> rz+=.018F*sin(age*1.9F);
            case SPIKE -> rz-=side*.09F*phase;
            case DRESS -> {rx+=-.035F*move+.04F*sin(age*1.7F);ry+=.045F*sin(age*1.8F)*move;}
            case PANEL,TASSEL -> {rx+=.045F*wave-.09F*move-.14F*active-.11F*phase;rz+=.03F*sin(age*2F+i);}
            case MANTLE -> rx+=.075F*wave-.18F*move-.20F*active-.13F*phase;
            case SLEEVE -> {rx+=.08F*wave-.15F*contact+.14F*move;rz+=side*.09F*active;}
            case HEART -> {float k=1+.14F*phase+.10F*(action==Action.PHASE?contact:0);sx*=k;sy*=k;sz*=k;}
            case ARM -> {
                rx+=.055F*sin(age*2.3F+side)-.12F*move;float a=0,b=0,c=0;
                switch(action){
                    case RING -> {a=1.0F*hold-.56F*contact;c=side*(.37F*hold+.87F*contact);}
                    case SPIKES -> {a=1.8F*hold-1.42F*contact;c=side*.20F*hold;}
                    case COAL -> {a=side==1?1.52F*hold-.18F*contact:.38F*hold;c=side*.13F*hold;b=side*.05F*hold;}
                    case VORTEX -> {a=.45F*active;c=side*1.05F*active;b=side*.18F*active;}
                    case SHIFT -> {a=.42F*hold;c=side*.62F*hold;}
                    case PHASE -> {a=.52F*hold;c=side*.88F*hold;}
                    default -> {}
                }
                rx-=a;ry+=b;rz+=c;
            }
            case FOREARM -> {float a=switch(action){case RING->.42F*hold-.30F*contact;case SPIKES->.58F*hold-.42F*contact;case COAL->side==1?.68F*hold-.52F*contact:.24F*hold;case VORTEX->.25F*active;case SHIFT,PHASE->.35F*hold;default->0;};rx-=a;}
            case HAND -> rx-=.15F*contact;
            default -> {}
        }
        pose.pushPose();pose.translate(x,y,z);if(rz!=0)pose.mulPose(Axis.ZP.rotation(rz));if(ry!=0)pose.mulPose(Axis.YP.rotation(ry));if(rx!=0)pose.mulPose(Axis.XP.rotation(rx));if(sx!=1||sy!=1||sz!=1)pose.scale(sx,sy,sz);if(n.mesh!=null)draw(n.mesh,pose,out,light,overlay,color);for(int child:n.children)renderNode(child,pose,out,light,overlay,color);pose.popPose();
    }
    @Override public void renderToBuffer(PoseStack pose,VertexConsumer out,int light,int overlay,int color){pose.pushPose();pose.translate(0,1.501F,0);pose.scale(1/16F,-1/16F,-1/16F);renderNode(root,pose,out,light,overlay,color);pose.popPose();}
}
