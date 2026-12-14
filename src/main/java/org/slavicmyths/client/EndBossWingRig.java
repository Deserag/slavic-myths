package org.slavicmyths.client;

import com.google.gson.*;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/** Shared cached, closed chamfered wing meshes. Authoring coordinates are Y-up, +Z forward. */
final class EndBossWingRig {
    private static final float[][] PROFILE={{-.78F,-1},{.78F,-1},{1,-.78F},{1,.78F},{.78F,1},{-.78F,1},{-1,.78F},{-1,-.78F}};
    private record Vertex(Vector3f p, Vector3f n,int color,boolean glow){}
    private record Node(String name,int parent,Vector3f pivot,int phase,List<Vertex> vertices){}
    private final List<Node> nodes=new ArrayList<>();
    private final Matrix4f[] matrices;
    private static float v(JsonArray a,int i){return a.get(i).getAsFloat();}
    private static Vector3f vec(JsonArray a,int i){return new Vector3f(v(a,i),v(a,i+1),v(a,i+2));}
    EndBossWingRig(String kind){
        var id=ResourceLocation.fromNamespaceAndPath("slavicmyths","end_wing_rigs/"+kind+".json");
        try(var in=Minecraft.getInstance().getResourceManager().open(id);var reader=new InputStreamReader(in,StandardCharsets.UTF_8)){
            var root=JsonParser.parseReader(reader).getAsJsonObject();
            for(var entry:root.getAsJsonArray("nodes")){var n=entry.getAsJsonObject();nodes.add(new Node(n.get("n").getAsString(),n.get("p").getAsInt(),vec(n.getAsJsonArray("o"),0),n.get("phase").getAsInt(),new ArrayList<>()));}
            for(var entry:root.getAsJsonArray("beams")){var b=entry.getAsJsonArray();beam(nodes.get(b.get(0).getAsInt()).vertices,vec(b,1),vec(b,4),v(b,7),v(b,8),v(b,9),v(b,10),b.get(11).getAsInt(),b.get(12).getAsInt()!=0);}
        }catch(Exception ex){throw new IllegalStateException("Cannot load wing rig "+kind,ex);}
        matrices=new Matrix4f[nodes.size()];for(int i=0;i<matrices.length;i++)matrices[i]=new Matrix4f();
    }
    private static void face(List<Vertex> out,int c,boolean glow,Vector3f a,Vector3f b,Vector3f d,Vector3f e){
        Vector3f n=new Vector3f(b).sub(a).cross(new Vector3f(d).sub(a)).normalize();
        for(Vector3f p:new Vector3f[]{a,b,d,e})out.add(new Vertex(p,n,c,glow));
    }
    private static void beam(List<Vertex> out,Vector3f a,Vector3f b,float w0,float w1,float d0,float d1,int col,boolean glow){
        Vector3f axis=new Vector3f(b).sub(a).normalize(),u=(Math.abs(axis.z)<.85F?new Vector3f(0,0,1):new Vector3f(0,1,0)).cross(axis).normalize(),v=new Vector3f(axis).cross(u);
        Vector3f[] x=new Vector3f[8],y=new Vector3f[8];
        for(int i=0;i<8;i++){float[] p=PROFILE[i];x[i]=new Vector3f(a).fma(p[0]*w0*.5F,u).fma(p[1]*d0*.5F,v);y[i]=new Vector3f(b).fma(p[0]*w1*.5F,u).fma(p[1]*d1*.5F,v);}
        for(int i=1;i<7;i++){face(out,col,glow,x[0],x[i+1],x[i],x[i]);face(out,col,glow,y[0],y[i],y[i+1],y[i+1]);}
        for(int i=0;i<8;i++){int k=(i+1)%8;face(out,col,glow,x[i],x[k],y[k],y[i]);}
    }
    private static int suffix(String n){char c=n.charAt(n.length()-1);return Character.isDigit(c)?c-'0':0;}
    void render(PoseStack pose,VertexConsumer out,int light,float age,float cast,boolean sirin,int phase,float fold,float beat){
        float t=age/20F,open=sirin?(.78F+cast*.22F)*(1-fold):.45F+cast*.55F,flap=sirin?(Mth.sin(t*2.5F)*4.5F-22F*beat)*(1-fold):Mth.sin(t*1.5F)*5F-16F*beat;
        var point=new Vector3f();var normal=new Vector3f();
        for(int i=0;i<nodes.size();i++){var n=nodes.get(i);String s=n.name;int sign=s.contains("R")?-1:1,k=suffix(s);float x=0,y=0,z=0;
            if(sirin){
                if(s.startsWith("wing")){y=sign*(32*(1-open)+7);z=sign*(-8+10*open+flap);}
                else if(s.startsWith("elbow")){y=sign*(24*(1-open)+4);z=sign*(-5+flap*.55F);}
                else if(s.startsWith("wrist")){y=sign*(25*(1-open)+2);z=sign*(5+flap*.7F);}
                else if(s.startsWith("primary")){x=Mth.sin(t*2.5F-k*.36F)*2;z=sign*flap*.2F;}
                else if(s.startsWith("secondary"))z=sign*Mth.sin(t*2-k*.3F)*2;
                else if(s.startsWith("lower")||s.startsWith("phasefan")||s.startsWith("extra")){y=sign*(1-open)*12;z=sign*flap*.25F;}
            }else{
                if(s.startsWith("wing")){y=sign*(10+12*(1-open));z=sign*(flap-5*cast);}
                else if(s.startsWith("elbow")){y=sign*9*(1-open);z=sign*2.5F*Mth.sin(t*1.5F+.5F);}
                else if(s.startsWith("tip")){y=sign*9*(1-open);z=sign*3*Mth.sin(t*1.5F+1);}
            }
            var m=matrices[i];if(n.parent<0)m.identity();else m.set(matrices[n.parent]);
            m.translate(n.pivot).rotateZ(z*Mth.DEG_TO_RAD).rotateY(y*Mth.DEG_TO_RAD).rotateX(x*Mth.DEG_TO_RAD).translate(-n.pivot.x,-n.pivot.y,-n.pivot.z);
            if(phase<n.phase)continue;
            for(var v:n.vertices){m.transformPosition(v.p,point);m.transformDirection(v.n,normal);int c=v.color;
                out.addVertex(pose.last().pose(),point.x,point.y,point.z).setColor((c>>16)&255,(c>>8)&255,c&255,255).setUv(.5F,.5F).setOverlay(OverlayTexture.NO_OVERLAY).setLight(v.glow?15728880:light).setNormal(pose.last(),normal.x,normal.y,normal.z);}
        }
    }
}
