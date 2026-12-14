package org.slavicmyths.client;
import com.google.gson.*;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.slavicmyths.entity.boss.end.academy.*;
/** Rigid hierarchy port of the approved cuboid prototype. Grip and staff share the hand transform. */
public final class MagisterRenderer extends EntityRenderer<Magister>{
    private static final ResourceLocation RIG=id("academy/magister_rig.json"),ATLAS=id("textures/entity/academy/magister_materials.png");
    private static final int[][] CORNERS={{-1,-1,-1},{1,-1,-1},{1,1,-1},{-1,1,-1},{-1,-1,1},{1,-1,1},{1,1,1},{-1,1,1}};
    private static final int[][] FACES={{0,3,2,1},{4,5,6,7},{0,4,7,3},{1,2,6,5},{0,1,5,4},{3,7,6,2}};
    private static final int[][] NORMALS={{0,0,-1},{0,0,1},{-1,0,0},{1,0,0},{0,-1,0},{0,1,0}};
    private record Vertex(float x,float y,float z,float nx,float ny,float nz,float r,float g,float b,float u,float v,int min,int max,boolean glow){}
    private record Node(String name,int parent,Vector3f pivot,List<Vertex> vertices){}
    private final List<Node> nodes=new ArrayList<>();private final Matrix4f[] matrices;
    private record PhaseMotion(int phase,float start){}
    private final Map<Magister,PhaseMotion> phaseMotion=new WeakHashMap<>();
    private static Vector3f vec(JsonArray a){return new Vector3f(a.get(0).getAsFloat(),a.get(1).getAsFloat(),a.get(2).getAsFloat());}
    private static float rad(float a){return a*Mth.DEG_TO_RAD;}
    private static float smooth(float x){x=Mth.clamp(x,0,1);return x*x*(3-2*x);}
    private static float key(float t,float a,float b,float c,float d){if(t<.58F)return Mth.lerp(smooth(t/.58F),a,b);if(t<.72F)return Mth.lerp(smooth((t-.58F)/.14F),b,c);return Mth.lerp(smooth((t-.72F)/.28F),c,d);}
    public MagisterRenderer(EntityRendererProvider.Context ctx){
        super(ctx);shadowRadius=.65F;
        var ids=new LinkedHashMap<String,Integer>();JsonObject rig;
        try(var in=Minecraft.getInstance().getResourceManager().open(RIG);var reader=new InputStreamReader(in,StandardCharsets.UTF_8)){rig=JsonParser.parseReader(reader).getAsJsonObject();}
        catch(Exception ex){throw new IllegalStateException("Cannot read Magister geometry",ex);}
        for(var e:rig.getAsJsonObject("groups").entrySet()){var v=e.getValue().getAsJsonObject();var parent=v.get("parent");ids.put(e.getKey(),nodes.size());nodes.add(new Node(e.getKey(),parent.isJsonNull()?-1:ids.get(parent.getAsString()),vec(v.getAsJsonArray("pivot")),new ArrayList<>()));}
        for(var v:rig.getAsJsonArray("boxes")){
            var b=v.getAsJsonObject();var c=vec(b.getAsJsonArray("c"));var s=vec(b.getAsJsonArray("s"));var r=vec(b.getAsJsonArray("r"));int color=Integer.parseInt(b.get("color").getAsString(),16);
            float red=(color>>16&255)/255F,green=(color>>8&255)/255F,blue=(color&255)/255F;
            boolean glow=color==0xF3B1FF||color==0xEF315D||color==0xAE51EC;
            int tile=glow?0:color==0xAD8045||color==0xE3B66B||color==0x74502F?1:color==0xB99A91||color==0x896F78||color==0xC3B9CC||color==0x80778E||color==0xDDD3E1?2:color==0x34203D||color==0x48234F||color==0x201B2C?3:0;
            var m=new Matrix4f().translation(c).rotateZ(rad(r.z)).rotateY(rad(r.y)).rotateX(rad(r.x)).translate(-c.x,-c.y,-c.z);
            var out=nodes.get(ids.get(b.get("group").getAsString())).vertices();
            for(int f=0;f<6;f++){int[] n=NORMALS[f];var normal=m.transformDirection(new Vector3f(n[0],n[1],n[2]));float shade=f==4?.75F:f==5?1F:.92F;for(int ix=0;ix<4;ix++){int k=FACES[f][ix];
                int[] q=CORNERS[k];var p=m.transformPosition(new Vector3f(c.x+q[0]*s.x/2,c.y+q[1]*s.y/2,c.z+q[2]*s.z/2));
                out.add(new Vertex(p.x,p.y,p.z,normal.x,normal.y,normal.z,red*shade,green*shade,blue*shade,(tile%2*16+.5F+(ix==1||ix==2?15:0))/32F,(tile/2*16+.5F+(ix>=2?15:0))/32F,b.get("min").getAsInt(),b.get("max").getAsInt(),glow));}}
        }
        matrices=new Matrix4f[nodes.size()];for(int i=0;i<matrices.length;i++)matrices[i]=new Matrix4f();
    }
    private void animate(Magister e,float partial){
        float age=e.tickCount+partial,walk=e.walkAnimation.position(partial),settle=smooth(age/18F),speed=e.active()?e.walkAnimation.speed(partial)*settle:0F;var skill=e.skill();float t=skill==MagisterSkill.NONE?0:Mth.clamp((e.skillTick()+partial)/skill.duration,0,1);
        // Impact occurs at the authoritative windup tick, not an arbitrary renderer frame.
        float impact=skill==MagisterSkill.NONE?.5F:skill.windup/(float)skill.duration;
        float attack=skill==MagisterSkill.NONE?0:t<impact?smooth(t/impact):1-smooth((t-impact)/(1-impact));
        float strike=skill==MagisterSkill.NONE?0:t<impact*.72F?0:t<impact?smooth((t-impact*.72F)/(impact*.28F)):1-smooth((t-impact)/Math.max(.05F,1-impact));
        float elapsed=e.skillTick()+partial-skill.windup;
        if(skill==MagisterSkill.BEAM||skill==MagisterSkill.HALO||skill==MagisterSkill.BOLTS||skill==MagisterSkill.REWRITE||skill==MagisterSkill.LECTURE){
            float hold=1-smooth((t-.88F)/.12F);attack=Math.max(attack,smooth((elapsed+6)/6F)*hold);
            int interval=skill==MagisterSkill.BEAM?10:skill==MagisterSkill.REWRITE?20:skill==MagisterSkill.LECTURE?15:6;
            if(elapsed>=-3)strike=Math.max(0,1-Math.abs(elapsed-Math.round(elapsed/interval)*interval)/3F)*hold;
        }
        if(skill==MagisterSkill.RIFT){float release=elapsed-16;strike=smooth(1-Math.abs(release)/6F);}

        
        boolean physical=skill==MagisterSkill.TENDRILS||skill==MagisterSkill.TRAP||skill==MagisterSkill.LECTURE||skill==MagisterSkill.RIFT;
        float death=Mth.clamp((e.deathTime+partial)/20F,0,1);
        var motion=phaseMotion.get(e);if(motion==null){motion=new PhaseMotion(e.phase(),age-40);phaseMotion.put(e,motion);}else if(motion.phase!=e.phase()){motion=new PhaseMotion(e.phase(),age);phaseMotion.put(e,motion);}
        float change=Math.max(0,1-(age-motion.start)/30F),surge=Mth.sin(change*Mth.PI);
        for(int i=0;i<nodes.size();i++){
            Node n=nodes.get(i);String name=n.name;float x=0,y=0,z=0,dx=0,dy=0,dz=0;
            switch(name){
                case "root" -> {dy=e.phase()==3&&e.active()?Mth.sin(age*.11F)*1.3F*settle:Math.abs(Mth.sin(walk*.6F))*speed*.30F;z=death*72;dy-=death*2;dy+=surge*2;}
                case "body" -> {x=physical?-22*attack+42*strike:-7*attack+.35F*Mth.sin(age*.08F)*settle;y=physical?-24*attack+49*strike:9*attack;z=-7*attack+11*strike;dz=physical?3*strike:0;x-=surge*15;}
                case "head" -> {x=physical?-12*attack+9*strike:-6*attack;y=-7*attack;}
                case "armR" -> {x=skill==MagisterSkill.NONE?Mth.sin(walk*.6F)*12*speed:physical?-120*attack+65*strike:-65*attack;z=physical?-23*attack+24*strike:-12*attack;if(skill==MagisterSkill.BOLTS)x=-45*attack-35*strike;if(skill==MagisterSkill.SCHOOL){x=-130*attack;z=-30*attack;}if(skill==MagisterSkill.BEAM)x=-95*attack;if(skill==MagisterSkill.BOOKS||skill==MagisterSkill.REFLECTIONS){x=-45*attack;z=-58*attack;}if(skill==MagisterSkill.HALO){x=-75*attack;z=-40*attack;}z-=surge*28;z+=death*16;}
                case "armL" -> {x=skill==MagisterSkill.NONE?-Mth.sin(walk*.6F)*17*speed:physical?-56*attack+35*strike:-77*attack;z=18*attack+10*strike;if(skill==MagisterSkill.BOOKS||skill==MagisterSkill.REFLECTIONS||skill==MagisterSkill.HALO)z=58*attack;if(skill==MagisterSkill.BEAM){x=-92*attack;z=7*attack;}if(skill==MagisterSkill.REWRITE){x=-42*attack;z=55*attack;}z+=surge*28;z-=death*16;}
                case "handR" -> {
                    // Carry the staff forward of the forearm when idle. Retain the authored strike pose.
                    x=Mth.lerp(attack,48F,32F)+(physical?58*attack+42*strike:8*attack);
                    z=death*12;
                }
                case "legR" -> {x=Mth.sin(walk*.6F)*24*speed-15*strike;z=-8*attack;}
                case "legL" -> {x=-Mth.sin(walk*.6F)*24*speed+15*strike;z=8*attack;}
                case "halo" -> {y=Mth.sin(age*.04F)*5*settle;dy=Mth.sin(age*.09F)*.35F*settle+surge*2-death*8;}
                case "staff_shards" -> {y=age*2;dy=2*attack+surge*4-death*5;}
                case "core" -> {z=Mth.sin(age*.16F)*8;}
                default -> {
                    if(name.startsWith("robe")){int q=name.charAt(4)-'0';x=Mth.sin(age*.1F+q)*1.3F*settle+(q<2?-18:22)*strike+Mth.sin(walk*.6F+q)*speed*10;z=(q%2==0?-1:1)*(4*speed+17*attack);}
                    else if(name.startsWith("tendril")){int q=name.charAt(7)-'0',k=name.charAt(9)-'0';x=Mth.sin(age*.14F+q*.8F-k*.6F)*9+strike*(k==0?-34:12);y=Mth.cos(age*.12F+q-k)*8+attack*(q<3?18:-18);z=Mth.sin(age*.19F+q+k)*7+strike*(q<3?-12:12)+surge*(q<3?-18:18)+death*15;}
                    else if(name.startsWith("book")){int q=name.charAt(4)-'0';dy=Mth.sin(age*.10F+q*1.5F)*1.15F*settle+attack*4+surge*2-death*10;y=age*1.5F*settle+q*45;x=Mth.sin(age*.065F+q)*5*settle;dx=(q%2==0?-1:1)*strike*3;}
                    else if(name.startsWith("halo_3_")){float burst=skill==MagisterSkill.HALO?strike:0;dx=n.pivot.x*.18F*burst;dz=n.pivot.z*.18F*burst;}
                }
            }
            var m=matrices[i];if(n.parent<0)m.identity();else m.set(matrices[n.parent]);
            m.translate(n.pivot.x+dx,n.pivot.y+dy,n.pivot.z+dz).rotateZ(rad(z)).rotateY(rad(y)).rotateX(rad(x)).translate(-n.pivot.x,-n.pivot.y,-n.pivot.z);
        }
    }
    @Override public void render(Magister e,float yaw,float partial,PoseStack pose,MultiBufferSource buffers,int light){
        if(!e.isInvisible()){animate(e,partial);pose.pushPose();pose.mulPose(Axis.YP.rotationDegrees(-Mth.rotLerp(partial,e.yBodyRotO,e.yBodyRot)));pose.scale(1/16F,1/16F,1/16F);
            float alpha=1-smooth((e.deathTime+partial-14)/6F);var out=buffers.getBuffer(alpha<.999F?RenderType.entityTranslucent(ATLAS):RenderType.entityCutoutNoCull(ATLAS));var p=new Vector3f();var n=new Vector3f();
            for(int i=0;i<nodes.size();i++)for(var v:nodes.get(i).vertices)if(e.phase()>=v.min&&e.phase()<=v.max){matrices[i].transformPosition(v.x,v.y,v.z,p);matrices[i].transformDirection(v.nx,v.ny,v.nz,n);out.addVertex(pose.last().pose(),p.x,p.y,p.z).setColor(v.r,v.g,v.b,alpha).setUv(v.u,v.v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(v.glow?15728880:light).setNormal(pose.last(),n.x,n.y,n.z);}
            pose.popPose();}
        super.render(e,yaw,partial,pose,buffers,light);
    }
    void projection(MagisterProjection e,float partial,PoseStack pose,MultiBufferSource buffers,int light){
        pose.pushPose();pose.mulPose(Axis.YP.rotationDegrees(-Mth.rotLerp(partial,e.yBodyRotO,e.yBodyRot)));
        pose.scale(1/16F,1/16F,1/16F);
        var out=buffers.getBuffer(e.echo()?RenderType.entityTranslucent(ATLAS):RenderType.entityCutoutNoCull(ATLAS));
        if(!e.echo()){pose.translate(0,4,0);pose.mulPose(Axis.YP.rotationDegrees((e.tickCount+partial)*3));pose.translate(18,-34,-7);}
        for(var node:nodes){
            if(e.echo()?(node.name.startsWith("book")||node.name.startsWith("halo")||node.name.startsWith("tendril")||node.name.equals("core")):!node.name.equals("book0"))continue;
            for(var v:node.vertices)if(v.min<=1&&v.max>=1)out.addVertex(pose.last().pose(),v.x,v.y,v.z).setColor(e.echo()?v.r*.55F:v.r,e.echo()?v.g*.35F:v.g,e.echo()?Math.min(1,v.b+.25F):v.b,e.echo()?.48F:1F).setUv(v.u,v.v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(v.glow?15728880:light).setNormal(pose.last(),v.nx,v.ny,v.nz);
        }
        pose.popPose();
    }
    @Override public boolean shouldRender(Magister e,Frustum f,double x,double y,double z){return e.shouldRender(x,y,z)&&f.isVisible(e.getBoundingBox().inflate(5,6,5));}
    @Override public ResourceLocation getTextureLocation(Magister e){return ATLAS;}
    private static ResourceLocation id(String p){return ResourceLocation.fromNamespaceAndPath("slavicmyths",p);}
    public static void register(EntityRenderersEvent.RegisterRenderers e){e.registerEntityRenderer(MagisterContent.TYPE.get(),MagisterRenderer::new);e.registerEntityRenderer(MagisterContent.BOOK.get(),MagisterProjectionRenderer::new);e.registerEntityRenderer(MagisterContent.ECHO.get(),MagisterProjectionRenderer::new);}
}
