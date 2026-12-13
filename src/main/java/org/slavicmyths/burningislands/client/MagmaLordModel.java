package org.slavicmyths.burningislands.client;

import com.google.gson.JsonArray;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.resources.ResourceLocation;
import org.slavicmyths.entity.boss.nether.islands.IslandsMob;
import org.slavicmyths.burningislands.MagmaCombat.Action;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

/** Dedicated two-phase model. Local +Z points forward; all meshes share one opaque atlas. */
public final class MagmaLordModel extends EntityModel<IslandsMob> {
    public static final ResourceLocation ATLAS=ResourceLocation.fromNamespaceAndPath("slavicmyths","textures/entity/burning_islands/magma_lord_v2.png");
    private static final ResourceLocation RIG=ResourceLocation.fromNamespaceAndPath("slavicmyths","burning_islands_rigs/magma_lord_v2.json");
    private static final int TRIANGLES=1552;
    private static final float DEG=(float)(Math.PI/180);
    private enum Role { NONE,ROOT,BODY,HEAD,JAW,HORN,CORE,SHELL,RIB,ARM,FOREARM,HAND,TALON,BACKARM,BACKFORE,BACKHAND,LEG,KNEE,FOOT,SHARD,CREST }
    private record Node(float[] mesh,float x,float y,float z,float rx,float ry,float rz,float sx,float sy,float sz,Role role,int side,int index,int[] children){}
    private final Node[] nodes;
    private final int root;
    private final int[] lightFloor=new int[16];
    private Action action=Action.IDLE;
    private float age,move,hurt,death,look,lookPitch,hold,hit,phase,open,step;

    public MagmaLordModel(){
        try(var reader=Minecraft.getInstance().getResourceManager().openAsReader(RIG)){
            var data=JsonParser.parseReader(reader).getAsJsonObject();
            if(!"magma_lord_v2".equals(data.get("id").getAsString()))throw new IllegalStateException("MagmaLord rig ID");
            var materials=data.getAsJsonObject("materials");
            lightFloor[materials.get("face").getAsInt()]=7;
            lightFloor[materials.get("ember").getAsInt()]=13;
            lightFloor[materials.get("core").getAsInt()]=15;
            lightFloor[materials.get("heat").getAsInt()]=14;
            Map<String,float[]> meshes=new HashMap<>();
            for(var entry:data.getAsJsonObject("meshes").entrySet()){
                var quads=entry.getValue().getAsJsonArray();
                float[] vertices=new float[quads.size()*24];int n=0;
                for(var q:quads){var face=q.getAsJsonArray();if(face.size()!=24)throw new IllegalStateException("Invalid MagmaLord quad");for(var value:face){float v=value.getAsFloat();if(!Float.isFinite(v))throw new IllegalStateException("Non-finite MagmaLord vertex");vertices[n++]=v;}int m=(int)vertices[n-21];if(m<0||m>=16||m!=vertices[n-21])throw new IllegalStateException("MagmaLord material index");}
                meshes.put(entry.getKey(),vertices);
            }
            var raw=data.getAsJsonArray("nodes");nodes=new Node[raw.size()];
            ArrayList<ArrayList<Integer>> children=new ArrayList<>(nodes.length);for(int i=0;i<nodes.length;i++)children.add(new ArrayList<>());
            int rootIndex=-1,triangles=0;
            for(int i=0;i<nodes.length;i++){int parent=raw.get(i).getAsJsonObject().get("parent").getAsInt();if(parent==-1){if(rootIndex!=-1)throw new IllegalStateException("Multiple MagmaLord roots");rootIndex=i;}else if(parent>=0&&parent<i)children.get(parent).add(i);else throw new IllegalStateException("Invalid MagmaLord parent");}
            if(rootIndex<0)throw new IllegalStateException("Missing MagmaLord root");root=rootIndex;
            for(int i=0;i<nodes.length;i++){
                var n=raw.get(i).getAsJsonObject();float[] mesh=n.get("mesh").isJsonNull()?null:meshes.get(n.get("mesh").getAsString());
                if(!n.get("mesh").isJsonNull()&&mesh==null)throw new IllegalStateException("Missing MagmaLord mesh");if(mesh!=null)triangles+=mesh.length/24*2;
                JsonArray p=n.getAsJsonArray("p"),r=n.getAsJsonArray("r"),s=n.getAsJsonArray("s");String role=n.get("role").getAsString();
                nodes[i]=new Node(mesh,f(p,0),f(p,1),f(p,2),f(r,0),f(r,1),f(r,2),f(s,0),f(s,1),f(s,2),role.isEmpty()?Role.NONE:Role.valueOf(role.toUpperCase(java.util.Locale.ROOT)),n.get("side").getAsInt(),n.get("index").getAsInt(),children.get(i).stream().mapToInt(Integer::intValue).toArray());
                if(nodes[i].sx<=0||nodes[i].sy<=0||nodes[i].sz<=0)throw new IllegalStateException("Invalid MagmaLord scale");
            }
            if(triangles!=TRIANGLES||triangles!=data.get("triangles").getAsInt())throw new IllegalStateException("MagmaLord triangle budget: "+triangles);
        }catch(java.io.IOException ex){throw new IllegalStateException("Missing MagmaLord rig",ex);}
    }
    private static float f(JsonArray a,int i){return a.get(i).getAsFloat();}
    private static float unit(float x){return Math.max(0,Math.min(1,x));}
    private static float smooth(float x){x=unit(x);return x*x*(3-2*x);}
    private static float sin(float x){return (float)Math.sin(x);}
    @Override public void setupAnim(IslandsMob e,float walk,float amount,float tickAge,float yaw,float pitch){
        float partial=unit(tickAge-e.tickCount);age=tickAge/20F;death=e.deathTime>0?unit((e.deathTime+partial)/80F):0;
        move=Math.max(unit(amount),unit((float)e.getDeltaMovement().horizontalDistance()*4F))*(1-death);
        hurt=e.hurtTime>0?sin((e.hurtTime-partial)*1.1F)*unit(e.hurtTime/10F):0;
        look=-Math.clamp(yaw,-15F,15F)*DEG*(1-death);lookPitch=Math.clamp(pitch,-7.5F,7.5F)*DEG*(1-death);
        action=death>0?Action.IDLE:e.action();float time=action==Action.IDLE?0:e.actionTime(partial);
        int release=action.release,duration=action.duration;
        float prep=release==0?0:smooth(time/release),rec=release==0?0:1-smooth((time-release)/Math.max(1F,duration-release));
        hold=prep*rec;hit=release==0?0:smooth((time-release+5F)/5F)*rec;
        phase=action==Action.PHASE?prep:e.second()?1:0;
        open=Math.max(Math.max(.36F*phase,e.exposed()?1F:0F),Math.max(action==Action.PHASE?prep:0F,action==Action.RING?.8F*hold:0F));
        step=sin(walk*.64F)*move*(1-death);
    }
    private void draw(float[] mesh,PoseStack pose,VertexConsumer out,int light,int overlay,int color){
        var p=pose.last();for(int i=0;i<mesh.length;i+=24){int floor=lightFloor[(int)mesh[i+3]],packed=floor==0?light:LightTexture.pack(Math.max(floor,LightTexture.block(light)),LightTexture.sky(light));for(int j=i+4;j<i+24;j+=5){out.addVertex(p.pose(),mesh[j],mesh[j+1],mesh[j+2]).setColor(color).setUv(mesh[j+3],mesh[j+4]).setOverlay(overlay).setLight(packed).setNormal(p,mesh[i],mesh[i+1],mesh[i+2]);}}
    }
    private void renderNode(int index,PoseStack pose,VertexConsumer out,int light,int overlay,int color){
        Node n=nodes[index];float x=n.x,y=n.y,z=n.z,rx=n.rx,ry=n.ry,rz=n.rz,sx=n.sx,sy=n.sy,sz=n.sz;
        int i=n.index,side=n.side;float k=side*step;
        switch(n.role){
            case ROOT -> {y+=.65F*sin(age*2)*(1-death)+Math.abs(step)*.55F-death*5;rx+=.06F*move+.28F*death;rz+=.055F*hurt+.28F*death;}
            case BODY -> {rx+=.04F*move+(action==Action.FRACTURE?-.10F*hold+.22F*hit:0);ry+=.045F*step+(action==Action.CLAWS?-.15F*hold+.30F*hit:0);}
            case HEAD -> {ry+=look;rx+=lookPitch-.12F*hold+.07F*hit;}
            case JAW -> rx-=.12F*hold+((action==Action.WAKE||action==Action.WARN||action==Action.PHASE)?.42F*hold:0);
            case CORE -> {float scale=1+.03F*sin(age*3)+.09F*open;sx*=scale;sy*=scale;sz*=scale;}
            case SHELL -> {x+=side*4.9F*open;ry+=side*.55F*open;rz-=side*.16F*open;}
            case RIB -> {x+=side*.7F*phase;rz+=side*.08F*phase;}
            case ARM -> {
                rx-=k*.18F;float a=0,b=0,c=0;
                switch(action){
                    case CLAWS -> {a=.65F*hold-.3F*hit;b=side*(-.55F*hold+1F*hit);c=side*.32F*hold;}
                    case FRACTURE -> {a=1.65F*hold-1.42F*hit;c=side*.15F*hold;}
                    case PULL -> {a=1.05F*hold-.15F*hit;b=side*(-.30F*hold+.5F*hit);c=side*.22F*hold;}
                    case HANDS -> {a=.30F*hold;c=side*.18F*hold;}
                    case ERUPTION -> {a=.72F*hold;c=side*.72F*hold;}
                    case RING -> {a=.50F*hold;c=side*1.03F*hold;}
                    case WARN,WAKE,PHASE -> {a=.32F*hold;c=side*.74F*hold;}
                    default -> {}
                }
                rx-=a;ry+=b;rz+=c;
            }
            case FOREARM -> rx-=switch(action){case CLAWS->.65F*hold-.40F*hit;case FRACTURE->.62F*hold-.45F*hit;case PULL->.65F*hold+.28F*hit;default->.22F*hold;};
            case HAND -> rx-=.14F*hit;
            case TALON -> rx+=.13F*hold-.18F*hit;
            case BACKARM -> {
                rz+=side*(.08F*sin(age*2.1F)+.26F*phase);
                if(action==Action.HANDS){rx-=1.30F*hold-.10F*hit;ry+=side*.28F*hold;rz-=side*.52F*hit;}
                else if(action==Action.ERUPTION||action==Action.RING||action==Action.PHASE){rz+=side*.45F*hold;rx-=.42F*hold;}
            }
            case BACKFORE -> rx-=action==Action.HANDS?.78F*hold-.53F*hit:.16F*hold;
            case BACKHAND -> rx-=.12F*hit;
            case LEG -> {rx+=k*.30F;rz+=side*.04F*move;}
            case KNEE -> rx+=Math.max(0,-k)*.40F;
            case FOOT -> rx-=k*.16F;
            case SHARD -> {y+=.80F*sin(age*2.2F+i*.9F+side)+3.6F*death;x+=side*(1.9F*phase+3*death);z-=death*(i+1);ry+=.18F*sin(age*1.8F+i);rz+=side*.24F*death;}
            case CREST -> rx+=.10F*phase;
            default -> {}
        }
        pose.pushPose();pose.translate(x,y,z);if(rz!=0)pose.mulPose(Axis.ZP.rotation(rz));if(ry!=0)pose.mulPose(Axis.YP.rotation(ry));if(rx!=0)pose.mulPose(Axis.XP.rotation(rx));if(sx!=1||sy!=1||sz!=1)pose.scale(sx,sy,sz);if(n.mesh!=null)draw(n.mesh,pose,out,light,overlay,color);for(int child:n.children)renderNode(child,pose,out,light,overlay,color);pose.popPose();
    }
    @Override public void renderToBuffer(PoseStack pose,VertexConsumer out,int light,int overlay,int color){pose.pushPose();pose.translate(0,1.501F,0);pose.scale(1/16F,-1/16F,-1/16F);renderNode(root,pose,out,light,overlay,color);pose.popPose();}
}
