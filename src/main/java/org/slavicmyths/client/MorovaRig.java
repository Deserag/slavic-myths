package org.slavicmyths.client;

import com.google.gson.JsonArray;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.resources.ResourceLocation;
import org.slavicmyths.entity.boss.nether.ritual.NetherSummonBoss;
import org.slavicmyths.netherboss.NetherBossCombat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Locale;

/** Original angular, articulated mourning bride. Local +Y is up and +Z is front. */
final class MorovaRig {
    static final ResourceLocation ATLAS=ResourceLocation.fromNamespaceAndPath("slavicmyths","textures/entity/morova_v2.png");
    private static final ResourceLocation RIG=ResourceLocation.fromNamespaceAndPath("slavicmyths","ritual_rigs/morova_v2.json");
    private static final int TRIANGLES=1876;
    private static final float DEG=(float)(Math.PI/180);
    private enum Role { NONE,ROOT,BODY,PENDANT,SKIRT,FOLD,HEAD,EYE,HAIR,CROWN,ARM,FORE,HAND,FINGER,RIBBON,TIP }
    private record Node(float[] mesh,float x,float y,float z,float rx,float ry,float rz,float sx,float sy,float sz,Role role,int side,int index,int[] children){}
    private final Node[] nodes;
    private final int root,eyeMaterial;
    private float age,move,look,lookPitch,hurt,death,windup,contact,recovery,transition;
    private int action,phase=1;

    MorovaRig(){
        try(var reader=Minecraft.getInstance().getResourceManager().openAsReader(RIG)){
            var data=JsonParser.parseReader(reader).getAsJsonObject();
            if(!"morova_v2".equals(data.get("id").getAsString()))throw new IllegalStateException("Morova rig ID");
            eyeMaterial=data.getAsJsonObject("materials").get("eyes").getAsInt();
            Map<String,float[]> meshes=new HashMap<>();
            for(var entry:data.getAsJsonObject("meshes").entrySet()){
                var quads=entry.getValue().getAsJsonArray();
                float[] vertices=new float[quads.size()*24];int n=0;
                for(var q:quads){
                    var face=q.getAsJsonArray();
                    if(face.size()!=24)throw new IllegalStateException("Invalid Morova quad");
                    for(var value:face){float v=value.getAsFloat();if(!Float.isFinite(v))throw new IllegalStateException("Non-finite Morova vertex");vertices[n++]=v;}
                    float material=vertices[n-21];
                    if(material<0||material>=16||(int)material!=material)throw new IllegalStateException("Invalid Morova material");
                }
                meshes.put(entry.getKey(),vertices);
            }
            var raw=data.getAsJsonArray("nodes");nodes=new Node[raw.size()];
            ArrayList<ArrayList<Integer>> children=new ArrayList<>(nodes.length);for(int i=0;i<nodes.length;i++)children.add(new ArrayList<>());
            int rootIndex=-1,triangles=0;
            for(int i=0;i<nodes.length;i++){
                int parent=raw.get(i).getAsJsonObject().get("parent").getAsInt();
                if(parent==-1){if(rootIndex!=-1)throw new IllegalStateException("Multiple Morova roots");rootIndex=i;}
                else if(parent>=0&&parent<i)children.get(parent).add(i);else throw new IllegalStateException("Invalid Morova parent");
            }
            if(rootIndex<0)throw new IllegalStateException("Missing Morova root");root=rootIndex;
            for(int i=0;i<nodes.length;i++){
                var n=raw.get(i).getAsJsonObject();float[] mesh=n.get("mesh").isJsonNull()?null:meshes.get(n.get("mesh").getAsString());
                if(!n.get("mesh").isJsonNull()&&mesh==null)throw new IllegalStateException("Missing Morova mesh");
                if(mesh!=null)triangles+=mesh.length/24*2;
                JsonArray p=n.getAsJsonArray("p"),r=n.getAsJsonArray("r"),s=n.getAsJsonArray("s");
                String role=n.get("role").getAsString();
                nodes[i]=new Node(mesh,f(p,0),f(p,1),f(p,2),f(r,0),f(r,1),f(r,2),f(s,0),f(s,1),f(s,2),
                    role.isEmpty()?Role.NONE:Role.valueOf(role.toUpperCase(Locale.ROOT)),n.get("side").getAsInt(),n.get("index").getAsInt(),
                    children.get(i).stream().mapToInt(Integer::intValue).toArray());
                if(nodes[i].sx<=0||nodes[i].sy<=0||nodes[i].sz<=0)throw new IllegalStateException("Invalid Morova scale");
            }
            if(triangles!=TRIANGLES||triangles!=data.get("triangles").getAsInt())throw new IllegalStateException("Morova triangle count "+triangles);
        }catch(java.io.IOException ex){throw new IllegalStateException("Missing Morova rig",ex);}
    }
    private static float f(JsonArray a,int i){return a.get(i).getAsFloat();}
    private static float unit(float x){return Math.max(0,Math.min(1,x));}
    private static float smooth(float x){x=unit(x);return x*x*(3-2*x);}
    private static float sin(float x){return (float)Math.sin(x);}

    void setupAnim(NetherSummonBoss e,float walk,float amount,float tickAge,float yaw,float pitch){
        float partial=unit(tickAge-e.tickCount);age=tickAge/20F;
        death=e.deathTime>0?smooth((e.deathTime+partial)/20F):0;
        move=Math.max(unit(amount),unit((float)e.getDeltaMovement().horizontalDistance()*4F))*(1-death);
        hurt=e.hurtTime>0?sin((e.hurtTime-partial)*1.1F)*unit(e.hurtTime/10F):0;
        look=-Math.clamp(yaw,-30F,30F)*DEG*(1-death);lookPitch=Math.clamp(pitch,-15F,15F)*DEG*(1-death);
        phase=e.phase();action=death>0?0:e.action();
        float frame=e.actionFrame()+partial,impact=action==NetherBossCombat.SPLIT?36F:30F;
        windup=action==0?0:smooth(frame/(impact-5F));
        contact=action==0?0:smooth((frame-impact+5F)/5F);
        recovery=action==0?0:1-smooth((frame-impact)/12F);
        if(e.transitionTicks()>0&&death==0)transition=sin((float)Math.PI*unit((40-e.transitionTicks()+partial)/40F));else transition=0;
    }

    private void draw(float[] mesh,PoseStack pose,VertexConsumer out,int light,int overlay,int color){
        var p=pose.last();
        for(int i=0;i<mesh.length;i+=24){
            int packed=(int)mesh[i+3]==eyeMaterial?LightTexture.pack(Math.max(phase>=3?15:phase==2?13:10,LightTexture.block(light)),LightTexture.sky(light)):light;
            for(int j=i+4;j<i+24;j+=5){
                out.addVertex(p.pose(),mesh[j],mesh[j+1],mesh[j+2]).setColor(color).setUv(mesh[j+3],mesh[j+4])
                    .setOverlay(overlay).setLight(packed).setNormal(p,mesh[i],mesh[i+1],mesh[i+2]);
            }
        }
    }
    private void renderNode(int index,PoseStack pose,VertexConsumer out,int light,int overlay,int color){
        Node n=nodes[index];float x=n.x,y=n.y,z=n.z,rx=n.rx,ry=n.ry,rz=n.rz;
        int i=n.index,side=n.side;float w=sin(age*2.35F-i*.65F),power=phase>=3?1.55F:phase==2?1.22F:1F;
        float hold=windup*recovery,hit=contact*recovery,active=1-death;
        switch(n.role){
            case ROOT -> {y+=.19F*sin(age*2.1F)*active-.8F*death;rz+=.045F*hurt+.48F*death;}
            case BODY -> {rx+=.035F*move+.015F*sin(age*2)*active+.06F*hurt;ry+=(action==NetherBossCombat.VEIL?.18F*hold-.32F*hit:0);rz+=.014F*sin(age*3)*power*active;}
            case HEAD -> {ry+=look;rx+=lookPitch+.10F*hold+.16F*death;}
            case SKIRT -> rx+=.025F*sin(age*1.7F)*active+.045F*move;
            case FOLD -> {rx+=.024F*w*power*active+.04F*move+.025F*transition;rz+=.012F*sin(age*2+i)*active;}
            case HAIR -> {rx+=.027F*w*power*active+.05F*move+.045F*hold;rz+=side*.025F*sin(age*2+i)*active;}
            case RIBBON -> {rx+=.065F*w*power*active+.13F*move+.12F*hold;rz+=side*(.04F*sin(age*2.5F+i)*active+.08F*transition);}
            case TIP -> {rx+=.09F*w*power*active+.11F*move+.06F*hit;rz+=side*.05F*sin(age*2.7F+i)*active;}
            case PENDANT -> rx+=.04F*w*active+.08F*hit;
            case ARM -> {
                rx+=.065F*sin(age*1.8F+side)*active;
                if(action==NetherBossCombat.BREATH){rx-=1.25F*hold;rz+=side*.18F*hold;}
                else if(action==NetherBossCombat.VEIL){rx-=(side>0?1.45F:.55F)*hold;rz+=side*(side>0?.4F+.65F*contact:.18F)*hold;ry-=side*.28F*hit;}
                else if(action==NetherBossCombat.PLAGUE_ZONES){rx-=1.5F*hold;rz+=side*.48F*hold;}
                else if(action==NetherBossCombat.SHADOWS||action==NetherBossCombat.COPIES){rx-=2.2F*hold;rz+=side*.26F*hold;}
                else if(action==NetherBossCombat.TRIPLE_WAVE){rx-=1.4F*hold;rz+=side*(.45F*hold+.52F*hit);}
                else if(action!=0)rx-=1.3F*hold;
                rz+=side*.57F*transition;rx-=.2F*transition;rx*=active;rz= n.rz+(rz-n.rz)*active;
            }
            case FORE -> rx-=.43F*hold+.14F*hit+.12F*transition;
            case HAND -> {rx+=.09F*w*active+.27F*hit;ry+=side*.13F*hold;}
            case FINGER -> {if(i<4)rx-=.12F*hold+.17F*hit;}
            default -> {}
        }
        pose.pushPose();pose.translate(x,y,z);
        if(rz!=0)pose.mulPose(Axis.ZP.rotation(rz));if(ry!=0)pose.mulPose(Axis.YP.rotation(ry));if(rx!=0)pose.mulPose(Axis.XP.rotation(rx));
        if(n.sx!=1||n.sy!=1||n.sz!=1)pose.scale(n.sx,n.sy,n.sz);
        if(n.mesh!=null)draw(n.mesh,pose,out,light,overlay,color);
        for(int child:n.children)renderNode(child,pose,out,light,overlay,color);
        pose.popPose();
    }
    void render(PoseStack pose,VertexConsumer out,int light,int overlay,int color){
        pose.pushPose();pose.translate(0,1.501F,0);pose.scale(1/16F,-1/16F,-1/16F);
        renderNode(root,pose,out,light,overlay,color);pose.popPose();
    }
}
