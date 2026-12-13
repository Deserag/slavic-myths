package org.slavicmyths.client.fauna;

import com.google.gson.JsonArray;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Mob;
import org.slavicmyths.client.MobMotion;
import org.slavicmyths.entity.boss.nether.cinder.CinderMob;
import org.slavicmyths.entity.boss.nether.cinder.rules.CinderActionRules;
import org.slavicmyths.entity.boss.nether.islands.IslandsMob;
import org.slavicmyths.burningislands.MagmaCombat;
import org.slavicmyths.entity.boss.nether.ritual.NetherRetainer;
import org.slavicmyths.entity.boss.nether.navya.NavyaMob;
import org.slavicmyths.losthalls.HallsMob;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

/** Independent rigs share the same allocation-free pose math and immutable mesh arrays.
 * Mesh vertices use 16 pixels/block, Y up, Z forward. Each repeated node references one mesh.
 * This is not hardware instancing: every visible node still submits its own vertices. */
public final class NetherFaunaModel<T extends Mob> extends EntityModel<T> {
    public enum Species {
        EKHOVIK("ekhovik",548,.72F),
        GRIBOSHMYG("griboshmyg",308,.36F),
        NAVKA("navka",488,.35F),
        CRAWLER("bone_crawler",592,.65F),
        GULOKRYL("gulokryl",236,.24F),
        SALAMANDER("heat_salamander",336,.55F),
        PEKELNIK("pekelnik",528,.55F),
        RETAINER("nether_retainer",336,.35F);
        final String id; final int triangles; final float shadow;
        Species(String id,int triangles,float shadow){this.id=id;this.triangles=triangles;this.shadow=shadow;}
    }
    private enum Role { NONE,ROOT,HEAD,NECK,JAW,LEG,KNEE,FOOT,CREST,RESONATOR,CAP,FUNGUS,SKIRT,HAIR,RAG,ARM,FOREARM,HAND,CHARGE,TAIL,WING,WINGTIP,EAR }
    private record Node(float[] mesh, float x,float y,float z,float rx,float ry,float rz,
                        float sx,float sy,float sz, Role role,int side,int index,int[] children){}
    private final Species species;
    private final ResourceLocation texture;
    private final Node[] nodes;
    private final int[] roots;
    private final int[] lightFloor=new int[16];
    private static final float PI=(float)Math.PI,DEG=PI/180F;
    private float age,walk,move,cast,wind,hurt,death,look,lookPitch;
    private int mode;
    private boolean sitting,gliding;

    public NetherFaunaModel(Species species){
        this.species=species;
        texture=ResourceLocation.fromNamespaceAndPath("slavicmyths","textures/entity/nether_fauna/"+species.id+".png");
        var rig=ResourceLocation.fromNamespaceAndPath("slavicmyths","nether_fauna_rigs/"+species.id+".json");
        try(var reader=Minecraft.getInstance().getResourceManager().openAsReader(rig)){
            var data=JsonParser.parseReader(reader).getAsJsonObject();
            if(!species.id.equals(data.get("id").getAsString()))throw new IllegalStateException("Fauna rig identity");
            var materials=data.getAsJsonObject("materials");
            for(var entry:data.getAsJsonArray("glow")){
                int m=materials.get(entry.getAsString()).getAsInt();
                if(m<0||m>=lightFloor.length)throw new IllegalStateException("Fauna material");
                lightFloor[m]=switch(entry.getAsString()){case "gem","tip","spore","sporeTop"->13;case "face","skull","head"->7;default->8;};
            }
            Map<String,float[]> meshes=new HashMap<>();
            for(var entry:data.getAsJsonObject("meshes").entrySet()){
                var quads=entry.getValue().getAsJsonArray();
                float[] vertices=new float[quads.size()*24];int n=0;
                for(var q:quads){
                    var face=q.getAsJsonArray();
                    if(face.size()!=24)throw new IllegalStateException("Invalid fauna quad");
                    for(var value:face){
                        float v=value.getAsFloat();
                        if(!Float.isFinite(v))throw new IllegalStateException("Non-finite fauna vertex");
                        vertices[n++]=v;
                    }
                    int m=(int)vertices[n-21];
                    if(m<0||m>=lightFloor.length)throw new IllegalStateException("Fauna material index");
                }
                meshes.put(entry.getKey(),vertices);
            }
            var jsonNodes=data.getAsJsonArray("nodes");
            nodes=new Node[jsonNodes.size()];
            ArrayList<ArrayList<Integer>> children=new ArrayList<>(nodes.length);
            ArrayList<Integer> rootList=new ArrayList<>();
            for(int i=0;i<nodes.length;i++)children.add(new ArrayList<>());
            for(int i=0;i<nodes.length;i++){
                int parent=jsonNodes.get(i).getAsJsonObject().get("parent").getAsInt();
                if(parent==-1)rootList.add(i);
                else if(parent>=0&&parent<i)children.get(parent).add(i);
                else throw new IllegalStateException("Invalid fauna hierarchy");
            }
            int triangles=0;
            for(int i=0;i<nodes.length;i++){
                var n=jsonNodes.get(i).getAsJsonObject();
                float[] mesh=n.get("mesh").isJsonNull()?null:meshes.get(n.get("mesh").getAsString());
                if(!n.get("mesh").isJsonNull()&&mesh==null)throw new IllegalStateException("Missing fauna mesh");
                if(mesh!=null)triangles+=mesh.length/24*2;
                JsonArray p=n.getAsJsonArray("p"),r=n.getAsJsonArray("r"),s=n.getAsJsonArray("s");
                String role=n.get("role").getAsString();
                nodes[i]=new Node(mesh,f(p,0),f(p,1),f(p,2),f(r,0),f(r,1),f(r,2),f(s,0),f(s,1),f(s,2),
                    role.isEmpty()?Role.NONE:Role.valueOf(role.toUpperCase(java.util.Locale.ROOT)),n.get("side").getAsInt(),n.get("index").getAsInt(),
                    children.get(i).stream().mapToInt(Integer::intValue).toArray());
            }
            roots=rootList.stream().mapToInt(Integer::intValue).toArray();
            if(roots.length!=1||triangles!=species.triangles||triangles>600||triangles!=data.get("triangles").getAsInt())
                throw new IllegalStateException("Fauna triangle budget "+species.id+": "+triangles);
        }catch(java.io.IOException ex){throw new IllegalStateException("Missing fauna rig "+species.id,ex);}
    }
    private static float f(JsonArray a,int i){return a.get(i).getAsFloat();}
    private static float sin(float x){return (float)Math.sin(x);}
    private static float unit(float x){return Math.max(0,Math.min(1,x));}
    public ResourceLocation texture(){return texture;}

    @Override public void setupAnim(T e,float walk,float amount,float tickAge,float yaw,float pitch){
        float partial=unit(tickAge-e.tickCount);
        this.walk=walk;
        age=tickAge/20F;
        death=e.deathTime>0?unit((e.deathTime+partial)/20F):0;
        move=unit(amount)*(1-death);
        hurt=e.hurtTime>0?sin((e.hurtTime-partial)*1.1F)*unit(e.hurtTime/10F):0;
        look=-Math.clamp(yaw,-15F,15F)*DEG*(1-death);
        lookPitch=Math.clamp(pitch,-7.5F,7.5F)*DEG*(1-death);
        mode=0;cast=0;wind=0;sitting=false;gliding=false;
        if(e instanceof HallsMob halls&&species==Species.GULOKRYL){
            sitting=halls.isOrderedToSit();
            gliding=!sitting&&!halls.onGround()&&halls.getDeltaMovement().horizontalDistanceSqr()>.025;
        }
        if(death>0)return;
        if(e instanceof HallsMob halls){
            if(halls.cast()!=0){
                mode=halls.cast();cast=halls.castTime(partial);
                wind=MobMotion.envelope(cast,16,30);
            }
            if(species==Species.GRIBOSHMYG&&halls.feedPulse()>0){
                mode=4;cast=12-halls.feedPulse()+partial;
                wind=sin(unit(cast/12F)*PI);
            }
        }else if(e instanceof CinderMob cinder&&cinder.action()!=CinderMob.Action.IDLE){
            var action=cinder.action();
            mode=switch(action){case CLAW->1;case COAL->2;default->0;};
            cast=cinder.actionTime(partial);
            wind=MobMotion.envelope(cast,CinderActionRules.windup(action),CinderActionRules.duration(action));
        }else if(e instanceof IslandsMob islands&&islands.action()!=MagmaCombat.Action.IDLE){
            var action=islands.action();
            mode=action==MagmaCombat.Action.WARN?4:1;
            cast=islands.actionTime(partial);
            wind=MobMotion.envelope(cast,action.release,action.duration);
        }else if(e instanceof NetherRetainer retainer){
            float swing=retainer.getAttackAnim(partial);
            if(swing>0){mode=1;cast=swing*10F;wind=MobMotion.envelope(cast,5,10);}
        }else if(e instanceof NavyaMob navya&&navya.action()!=NavyaMob.Action.IDLE){
            var action=navya.action();
            mode=switch(action){case MELEE->1;case SHOT->2;case DASH->3;default->0;};
            cast=navya.actionTime(partial);
            wind=MobMotion.envelope(cast,navya.windup(action),navya.duration(action));
        }
    }

    private void draw(float[] mesh,PoseStack pose,VertexConsumer out,int light,int overlay,int color){
        var p=pose.last();
        for(int i=0;i<mesh.length;i+=24){
            int floor=lightFloor[(int)mesh[i+3]];
            int packed=floor==0?light:LightTexture.pack(Math.max(floor,LightTexture.block(light)),LightTexture.sky(light));
            for(int j=i+4;j<i+24;j+=5){
                out.addVertex(p.pose(),mesh[j],mesh[j+1],mesh[j+2]).setColor(color)
                    .setUv(mesh[j+3],mesh[j+4]).setOverlay(overlay).setLight(packed)
                    .setNormal(p,mesh[i],mesh[i+1],mesh[i+2]);
            }
        }
    }

    private void renderNode(int index,PoseStack pose,VertexConsumer out,int light,int overlay,int color){
        Node n=nodes[index];
        float x=n.x,y=n.y,z=n.z,rx=n.rx,ry=n.ry,rz=n.rz,sx=n.sx,sy=n.sy,sz=n.sz;
        int side=n.side,i=n.index;
        float phase=walk*(species==Species.GRIBOSHMYG?1.2F:.7F)+((i+(side>0?1:0))%2)*PI;
        float step=sin(phase)*move,up=Math.max(0,-step);
        switch(n.role){
            case ROOT -> {
                y+=switch(species){case NAVKA->.55F*sin(age*2.1F);case GRIBOSHMYG->Math.abs(sin(walk*2.4F))*.3F*move;case GULOKRYL->sitting?0:.25F*sin(age*5F)*(1-death);case SALAMANDER,PEKELNIK,RETAINER->Math.abs(step)*.15F;default->.13F*sin(walk*1.4F)*move;};
                y-=death*(species==Species.NAVKA?5:2);rz+=.055F*hurt;
                rx+=(species==Species.EKHOVIK&&mode==3?.18F*wind:species==Species.SALAMANDER?-.09F*wind:0)+death*.48F;
            }
            case HEAD -> {
                ry+=look;
                rx+=lookPitch+(species==Species.EKHOVIK?-.12F*wind:species==Species.CRAWLER&&mode==2?-.20F*wind:0);
                if(species==Species.GRIBOSHMYG&&mode==4)rx+=.12F*wind;
                if(species==Species.SALAMANDER||species==Species.GULOKRYL)rx-=(species==Species.SALAMANDER?.12F:.18F)*wind;
            }
            case NECK -> rx+=.16F*wind;
            case JAW -> rx+=(species==Species.SALAMANDER?.52F:species==Species.CRAWLER?(mode==1?.62F:mode==2?.32F:0):mode==2?.53F:mode==4?.22F:.08F)*wind;
            case LEG -> {
                rx+=step*(species==Species.GRIBOSHMYG?.35F:species==Species.CRAWLER?.11F:species==Species.SALAMANDER?.24F:species==Species.PEKELNIK||species==Species.RETAINER?.36F:.26F);
                if(species==Species.CRAWLER){rz+=side*(-.15F*up+(i==0&&mode==1?.10F*wind:0));ry+=side*step*.13F;}
            }
            case KNEE -> {rx+=up*.27F;if(species==Species.CRAWLER)rz+=side*.12F*up;}
            case FOOT -> {rx-=step*.14F;if(species==Species.CRAWLER)rz+=side*.03F*up;}
            case CREST -> rx+=(species==Species.SALAMANDER?.025F*sin(age*4+i):.035F*sin(age*3+i))*wind;
            case RESONATOR -> rz+=side*.12F*wind;
            case CAP -> {rz+=.035F*sin(age*4)+.06F*move*sin(age*7);rx+=.12F*wind;}
            case FUNGUS -> rz+=side*.07F*sin(age*5+i)*move;
            case SKIRT -> rx+=.06F*sin(age*2.3F)+.09F*move;
            case HAIR -> {rx+=.045F*sin(age*2+i)+.08F*move;rz+=side*.035F*sin(age*1.9F+i);}
            case RAG -> {rx+=(species==Species.RETAINER?.07F:.06F)*sin(age*2.3F+i+side)+.10F*move;rz+=side*.03F*sin(age*2+i);}
            case ARM -> {
                if(species==Species.PEKELNIK||species==Species.RETAINER){rx-=step*.24F+(side==1?(mode==2?1.45F:1.15F):.48F)*wind;rz+=side*.10F*wind;}
                else {rx+=(side==1?(mode==2?-1.40F:mode==1?-1.16F:0):-.35F)*wind;rz+=side*.12F*wind;}
            }
            case FOREARM -> rx-=(species==Species.PEKELNIK||species==Species.RETAINER?(side==1?.55F:.24F):side==1&&mode==2?.55F:.20F)*wind;
            case HAND -> rx+=(species==Species.PEKELNIK||species==Species.RETAINER?-.12F:.08F)*wind;
            case CHARGE -> {
                if(mode!=2||cast<=0||cast>=20)return;
                float k=.20F+.80F*wind;sx*=k;sy*=k;sz*=k;
            }
            case TAIL -> {
                if(species==Species.SALAMANDER||species==Species.GULOKRYL){rx+=(species==Species.SALAMANDER?.18F:.10F)*sin(age*3-i*.8F)*(move+.12F);ry+=.16F*sin(walk*.7F-i*.8F)*move;}
                else ry+=.12F*sin(walk*.7F+i)*move;
            }
            case WING -> {rz+=side*(sitting?-1.05F:gliding?.08F:.54F*sin(age*8F)*(1-death));rx+=side*.12F*wind;}
            case WINGTIP -> rz+=side*(sitting?-.50F:gliding?.06F:.32F*sin(age*8F-.75F)*(1-death));
            case EAR -> rx+=.06F*sin(age*2.5F+side)*(1-death);
            default -> {}
        }
        pose.pushPose();pose.translate(x,y,z);
        if(rz!=0)pose.mulPose(Axis.ZP.rotation(rz));
        if(ry!=0)pose.mulPose(Axis.YP.rotation(ry));
        if(rx!=0)pose.mulPose(Axis.XP.rotation(rx));
        if(sx!=1||sy!=1||sz!=1)pose.scale(sx,sy,sz);
        if(n.mesh!=null)draw(n.mesh,pose,out,light,overlay,color);
        for(int child:n.children)renderNode(child,pose,out,light,overlay,color);
        pose.popPose();
    }

    @Override public void renderToBuffer(PoseStack pose,VertexConsumer out,int light,int overlay,int color){
        pose.pushPose();
        pose.translate(0,1.501F,0);
        pose.scale(1/16F,-1/16F,-1/16F);
        for(int root:roots)renderNode(root,pose,out,light,overlay,color);
        pose.popPose();
    }
}
