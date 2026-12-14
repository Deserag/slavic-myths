package org.slavicmyths.client;

import com.google.gson.*;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.joml.Vector3f;
import org.slavicmyths.entity.boss.end.academy.PrimordialMorSkill;

/** Client-only keyframes in server ticks. Sparse local offsets over breathing and gait. */
final class PrimordialMorAnimation {
    private static final float[] ZERO=new float[6];
    private record Frame(int tick,Map<String,float[]> nodes){}
    private final EnumMap<PrimordialMorSkill,Frame[]> tracks=new EnumMap<>(PrimordialMorSkill.class);
    PrimordialMorAnimation(){
        var id=ResourceLocation.fromNamespaceAndPath("slavicmyths","academy/primordial_mor_animations.json");
        try(var in=Minecraft.getInstance().getResourceManager().open(id);var reader=new InputStreamReader(in,StandardCharsets.UTF_8)){
            var root=JsonParser.parseReader(reader).getAsJsonObject().getAsJsonObject("tracks");
            for(var skill:PrimordialMorSkill.values()){
                if(skill==PrimordialMorSkill.IDLE)continue;
                var track=root.getAsJsonObject(skill.name());
                if(track.get("duration").getAsInt()!=skill.duration)throw new IllegalStateException("duration "+skill);
                var keys=track.getAsJsonArray("keys");Frame[] frames=new Frame[keys.size()];
                for(int i=0;i<frames.length;i++){
                    var k=keys.get(i).getAsJsonArray();var nodes=new java.util.HashMap<String,float[]>();
                    for(var e:k.get(1).getAsJsonObject().entrySet()){
                        var a=e.getValue().getAsJsonArray();float[] v=new float[6];for(int c=0;c<6;c++)v[c]=a.get(c).getAsFloat();nodes.put(e.getKey(),v);
                    }
                    frames[i]=new Frame(k.get(0).getAsInt(),Map.copyOf(nodes));
                }
                tracks.put(skill,frames);
            }
        }catch(Exception e){throw new IllegalStateException("Cannot load Primordial Mor animation",e);}
    }
    private static float smooth(float x){x=Mth.clamp(x,0,1);return x*x*(3-2*x);}
    private static int suffix(String n){int k=n.length();while(k>0&&Character.isDigit(n.charAt(k-1)))k--;return k==n.length()?0:Integer.parseInt(n.substring(k));}
    void sample(String n,PrimordialMorSkill skill,float tick,float age,float stride,float amount,float turn,Vector3f rot,Vector3f tr){
        int i=suffix(n);float dying=skill==PrimordialMorSkill.DEATH?smooth(tick/48F):0;
        float idle=1-dying,walk=amount*(skill==PrimordialMorSkill.IDLE||skill==PrimordialMorSkill.RUSH?1:0);
        float phase=stride*1.35F+(i%2==0?0:Mth.PI)+(i/2)*2.0943951F;
        float step=Mth.sin(phase),lift=Math.max(0,Mth.cos(phase));
        rot.zero();tr.zero();
        if(n.equals("root")){tr.y=(Mth.sin(age*.09F)*.42F+Math.abs(Mth.sin(stride*1.35F))*.65F*walk)*idle;}
        else if(n.equals("body"))rot.set(Mth.sin(age*.08F)*1.6F*idle,Mth.sin(stride*.7F)*2.8F*walk,Mth.sin(age*.055F)*1.4F*idle+Mth.sin(stride*1.35F)*2.2F*walk);
        else if(n.startsWith("head"))rot.set((-2+Mth.sin(age*.065F+i*1.8F)*4)*idle,Mth.sin(age*.052F+i*2.1F)*7*idle,Mth.sin(age*.09F+i)*3*idle);
        else if(n.startsWith("jaw"))rot.x=(3+Mth.sin(age*.095F+i*2)*2.5F)*idle;
        else if(n.equals("maw"))rot.x=(4+Mth.sin(age*.075F)*3.5F)*idle;
        else if(n.startsWith("leg")){rot.x=step*19*walk;rot.z=(i%2==0?-1:1)*lift*3*walk;}
        else if(n.startsWith("shin"))rot.x=-lift*24*walk;
        else if(n.startsWith("paw"))rot.x=-step*8*walk+lift*11*walk;
        else if(n.startsWith("tail")){rot.y=(Mth.sin(age*.085F-i*.5F)*(i==0?9:3.4F)+turn*(i==0?.45F:.09F))*idle;rot.x=Mth.sin(age*.065F-i*.4F)*(i==0?3:1.6F)*idle;}
        else if(n.equals("graftArm"))rot.set(Mth.sin(age*.085F)*8*idle,Mth.sin(age*.052F)*3*idle,Mth.cos(age*.065F)*5*idle);
        else if(n.startsWith("tendril")){int chain=n.charAt(7)-'0';float a=age*.12F+chain*.7F-i*.65F;rot.set(Mth.sin(a)*7*idle,Mth.cos(a)*5*idle,Mth.sin(a+.7F)*6*idle);}
        Frame[] frames=tracks.get(skill);if(frames==null)return;
        int k=0;while(k+1<frames.length-1&&tick>frames[k+1].tick)k++;
        var a=frames[k];var b=frames[k+1];float mix=smooth((tick-a.tick)/Math.max(1F,b.tick-a.tick));
        float[] x=a.nodes.getOrDefault(n,ZERO),y=b.nodes.getOrDefault(n,ZERO);
        rot.add(Mth.lerp(mix,x[0],y[0]),Mth.lerp(mix,x[1],y[1]),Mth.lerp(mix,x[2],y[2]));
        tr.add(Mth.lerp(mix,x[3],y[3]),Mth.lerp(mix,x[4],y[4]),Mth.lerp(mix,x[5],y[5]));
    }
}
