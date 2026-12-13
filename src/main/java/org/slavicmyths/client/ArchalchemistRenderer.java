package org.slavicmyths.client;
import com.google.gson.*;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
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
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.slavicmyths.entity.boss.end.academy.*;

public final class ArchalchemistRenderer extends EntityRenderer<Archalchemist>{
    private static final ArchalchemistSkill[] FLASKS={ArchalchemistSkill.POISON,ArchalchemistSkill.MOR,ArchalchemistSkill.SLOW,
        ArchalchemistSkill.BLAST,ArchalchemistSkill.HEAL,ArchalchemistSkill.STRENGTH,ArchalchemistSkill.THROW};
    private static final int[] FLASK_COLORS={0x8dd338,0xbc4edb,0x68c3de,0xff6538,0xf78ab5,0xba362d,0x765076};
    private static final ResourceLocation RIG=id("academy/archalchemist_rig.json"),WHITE=id("textures/entity/academy/magister_white.png");
    private static final int[][] CORNERS={{-1,-1,-1},{1,-1,-1},{1,1,-1},{-1,1,-1},{-1,-1,1},{1,-1,1},{1,1,1},{-1,1,1}},FACES={{0,3,2,1},{4,5,6,7},{0,4,7,3},{1,2,6,5},{0,1,5,4},{3,7,6,2}},NORMALS={{0,0,-1},{0,0,1},{-1,0,0},{1,0,0},{0,-1,0},{0,1,0}};
    private record Vertex(float x,float y,float z,float nx,float ny,float nz,float r,float g,float b,float glow){}
    private record Node(String name,int parent,Vector3f pivot,List<Vertex> vertices){}
    private final List<List<Node>> forms=new ArrayList<>(3);
    private final Matrix4f[][] matrices=new Matrix4f[3][];
    private final Vector3f point=new Vector3f(),normal=new Vector3f(),rotation=new Vector3f(),load=new Vector3f();
    private final Quaternionf jointRotation=new Quaternionf(),aimRotation=new Quaternionf(),localAim=new Quaternionf();
    private static float rad(float n){return n*Mth.DEG_TO_RAD;}
    private static float num(JsonArray a,int i){return a.get(i).getAsFloat();}
    private static Vector3f vec(JsonArray a){return new Vector3f(num(a,0),num(a,1),num(a,2));}
    public ArchalchemistRenderer(EntityRendererProvider.Context ctx){
        super(ctx);shadowRadius=1.1F;
        try(var in=Minecraft.getInstance().getResourceManager().open(RIG);var reader=new InputStreamReader(in,StandardCharsets.UTF_8)){
            var models=JsonParser.parseReader(reader).getAsJsonArray();
            int[] counts={1578, 2072, 2910};if(models.size()!=3)throw new IllegalStateException("Archalchemist forms");
            for(int f=0;f<3;f++){var model=models.get(f).getAsJsonObject();var nodes=new ArrayList<Node>();for(var g:model.getAsJsonArray("groups")){var n=g.getAsJsonObject();nodes.add(new Node(n.get("n").getAsString(),n.get("p").getAsInt(),vec(n.getAsJsonArray("o")),new ArrayList<>()));}
                var parts=model.getAsJsonArray("parts");if(parts.size()!=counts[f])throw new IllegalStateException("Archalchemist rig count "+f);
                for(var entry:parts){var p=entry.getAsJsonArray();var out=nodes.get(p.get(0).getAsInt()).vertices;float x=num(p,1),y=num(p,2),z=num(p,3),w=num(p,4)/2,h=num(p,5)/2,d=num(p,6)/2,r=num(p,10),g=num(p,11),b=num(p,12),e=num(p,13);
                    Matrix4f m=new Matrix4f().rotateZ(rad(num(p,9))).rotateY(rad(num(p,8))).rotateX(rad(num(p,7)));
                    for(int i=0;i<6;i++){int[] n=NORMALS[i];Vector3f normal=m.transformDirection(new Vector3f(n[0],n[1],n[2]));float shade=i==4?.75F:i==5?1:.92F;for(int k:FACES[i]){int[] c=CORNERS[k];Vector3f v=m.transformPosition(new Vector3f(c[0]*w,c[1]*h,c[2]*d)).add(x,y,z);out.add(new Vertex(v.x,v.y,v.z,normal.x,normal.y,normal.z,r*shade,g*shade,b*shade,e));}}}
                forms.add(nodes);
                matrices[f]=new Matrix4f[nodes.size()];
                Arrays.setAll(matrices[f],ignored -> new Matrix4f());
            }
        }catch(Exception e){throw new IllegalStateException("Cannot load approved Archalchemist rig",e);}
    }
    private static Vector3f angles(String n,Archalchemist e,float t,float walk,float lateral,float hit,float swing,float q,float aim,Vector3f out){
        var s=e.skill();float breath=Mth.sin(t*.10F),phase=e.phase();float x=0,y=0,z=0;
        switch(n){
            case "root"->{if(s==ArchalchemistSkill.DEATH)z=Math.min(75,q*100);if(s==ArchalchemistSkill.TRANSFORM)z=Mth.sin(t*1.4F)*3;}
            case "body"->{x=breath*.8F;z=Mth.sin(t*.065F)*.8F;if(s==ArchalchemistSkill.TRANSFORM){x+=Mth.sin(t*1.5F)*3;z+=Mth.sin(t*1.1F)*4;}if(s==ArchalchemistSkill.JUMP||s==ArchalchemistSkill.SMASH)x-=hit*15;if(s==ArchalchemistSkill.RUSH||s==ArchalchemistSkill.CHASE)x+=10;}
            case "head"->{x=breath;y=Mth.sin(t*.045F)*3;if(s==ArchalchemistSkill.BITE||s==ArchalchemistSkill.GRAB)x-=hit*14;if(s==ArchalchemistSkill.TRANSFORM)x-=hit*18;}
            case "leftUpper"->{x=-6+walk*.35F;z=8;if(s.flask()||s==ArchalchemistSkill.THROW){x=Mth.lerp(aim,x,ArchalchemistMuzzle.UPPER_PITCH);z=Mth.lerp(aim,z,0);}if(s==ArchalchemistSkill.SLASH||s==ArchalchemistSkill.FRENZY){x-=swing*55;z-=swing*30;}if(s==ArchalchemistSkill.GRAB)x-=hit*48;}
            case "rightUpper"->{x=4-walk*.35F;z=-9;if(s==ArchalchemistSkill.GLOVE||s==ArchalchemistSkill.SUMMON){x-=hit*35;z-=hit*27;}if(s==ArchalchemistSkill.SLASH||s==ArchalchemistSkill.FRENZY||s==ArchalchemistSkill.UPPERCUT){x-=swing*54;z+=swing*30;}}
            case "leftFore"->{x=-4;if(s.flask()||s==ArchalchemistSkill.THROW)x=Mth.lerp(aim,x,-10-e.barrelPitch()+e.barrelKick()*8);}
            case "rightFore"->{x=-8;if(s==ArchalchemistSkill.GLOVE||s==ArchalchemistSkill.SUMMON)x-=hit*28;}
            case "leftLeg"->{x=walk;z=lateral;}
            case "rightLeg"->{x=-walk;z=-lateral;}
            case "coatL"->{x=-walk*.2F;z=1.6F+breath*1.5F;}
            case "coatR"->{x=walk*.2F;z=-1.6F-breath*1.5F;}
            case "coatBack"->x=breath*2-4;
            case "jaw"->{x=5+Mth.sin(t*.09F)*3;if(s==ArchalchemistSkill.BITE||s==ArchalchemistSkill.GRAB)x+=hit*26;}
            default->{if(n.startsWith("tail")){int j=Integer.parseInt(n.substring(4));y=Mth.sin(t*.1F-j*.5F)*2;if(s==ArchalchemistSkill.TAIL)y+=Mth.sin(q*6.28F-j*.2F)*12*hit;}
                else if(n.startsWith("front")||n.startsWith("rear")){float sign=n.startsWith("frontL")||n.startsWith("rearR")?1:-1;float w=walk*sign;x=n.endsWith("Upper")?w:-Math.max(0,w*.6F);if(n.startsWith("front")){if(s==ArchalchemistSkill.CLAW||s==ArchalchemistSkill.FRENZY||s==ArchalchemistSkill.UPPERCUT){float a=n.startsWith("frontR")?swing:Math.max(0,-Mth.sin(q*12.56F));x+=n.endsWith("Upper")?-45*a:25*a;}if(s==ArchalchemistSkill.SMASH||s==ArchalchemistSkill.JUMP)x+=n.endsWith("Upper")?-40*hit:25*hit;}}}
        }
        if(n.equals("body")){x*=1-aim;z*=1-aim;}
        return out.set(x,y,z);
    }
    @Override public void render(Archalchemist e,float yaw,float partial,PoseStack pose,MultiBufferSource buffers,int light){
        if(!e.isInvisible()){var nodes=forms.get(Math.clamp(e.phase(),1,3)-1);float t=e.tickCount+partial,q=Mth.clamp((e.skillTick()+partial)/e.skill().duration,0,1),hit=e.skill()==ArchalchemistSkill.IDLE?0:Mth.sin(q*Mth.PI),swing=e.skill()==ArchalchemistSkill.FRENZY?Math.abs(Mth.sin(q*4*Mth.PI)):hit;
            float step=e.walkAnimation.speed(partial);
            float walk=Mth.sin(e.walkAnimation.position(partial)*.8F)*Math.min(28F,step*38F);
            var skill=e.skill();
            float transfer=Mth.clamp(Math.min((e.skillTick()+partial)/14F,(skill.duration-e.skillTick()-partial)/12F),0,1);
            transfer=transfer*transfer*(3-2*transfer);
            if(!skill.flask()&&skill!=ArchalchemistSkill.THROW)transfer=0;
            double vx=e.getX()-e.xo,vz=e.getZ()-e.zo;
            float lateral=0;
            if(vx*vx+vz*vz>.0009){
                float direction=(float)Math.toDegrees(Math.atan2(-vx,vz));
                float separation=Mth.wrapDegrees(direction-yaw);
                boolean aimingAtTarget=skill==ArchalchemistSkill.RETREAT||(skill==ArchalchemistSkill.IDLE&&e.phase()<3&&Math.abs(separation)>100);
                if(!aimingAtTarget&&(skill==ArchalchemistSkill.IDLE||skill==ArchalchemistSkill.CHASE||skill==ArchalchemistSkill.RUSH))
                    yaw+=Mth.clamp(separation,-85F,85F);
                float stride=rad(Mth.wrapDegrees(direction-yaw));
                lateral=walk*Mth.sin(stride)*.65F;
                walk*=Mth.cos(stride);
            }
            pose.pushPose();if(e.skill()==ArchalchemistSkill.DEATH)pose.translate(0,q*.45,0);pose.mulPose(Axis.YP.rotationDegrees(-yaw));pose.scale(1F/16,1F/16,1F/16);
            var out=buffers.getBuffer(RenderType.entityCutoutNoCull(WHITE));var mats=matrices[Math.clamp(e.phase(),1,3)-1];
            Vector3f p=point;float boost=e.overload()>0?1.18F:1F+e.charge()*.001F;
            aimRotation.rotationY(rad(yaw-e.barrelBearing())).rotateX(rad(-90-e.barrelPitch()));
            for(int j=0;j<nodes.size();j++){
                var n=nodes.get(j);var a=angles(n.name,e,t,walk,lateral,hit,swing,q,transfer,rotation);
                jointRotation.rotationZ(rad(a.z)).rotateY(rad(a.y)).rotateX(rad(a.x));
                if(n.name.equals("leftFore")&&transfer>0&&n.parent>=0){
                    localAim.setFromUnnormalized(mats[n.parent]).invert().mul(aimRotation);
                    jointRotation.slerp(localAim,transfer);
                    float kick=Mth.sin(Mth.PI*Mth.clamp((e.skillTick()+partial-18F)/6F,0,1))*5F;
                    jointRotation.rotateX(rad(kick*transfer));
                }
                var m=mats[j];
                if(n.parent>=0)m.set(mats[n.parent]);else m.identity();
                m.translate(n.pivot).rotate(jointRotation).translate(-n.pivot.x,-n.pivot.y,-n.pivot.z);
                for(var v:n.vertices){m.transformPosition(p.set(v.x,v.y,v.z));m.transformDirection(normal.set(v.nx,v.ny,v.nz));float k=v.glow>0?boost:1;
                    out.addVertex(pose.last().pose(),p.x,p.y,p.z).setColor(Math.min(1,v.r*k),Math.min(1,v.g*k),Math.min(1,v.b*k),1F).setUv(.5F,.5F).setOverlay(OverlayTexture.NO_OVERLAY).setLight(v.glow>0?15728880:light).setNormal(pose.last(),normal.x,normal.y,normal.z);}
            }
            if(skill!=ArchalchemistSkill.DEATH||q<.75F){
                renderSeal(pose,out,light,t,e.phase());
                if(e.phase()<3)renderArsenal(e,pose,out,nodes,mats,t,transfer,light);
            }
            pose.popPose();
        }super.render(e,yaw,partial,pose,buffers,light);
    }
    private static void box(PoseStack pose,VertexConsumer out,float x,float y,float z,float w,float h,float d,int color,int light){
        for(int face=0;face<FACES.length;face++)for(int k:FACES[face]){
            int[] c=CORNERS[k],n=NORMALS[face];
            out.addVertex(pose.last().pose(),x+c[0]*w*.5F,y+c[1]*h*.5F,z+c[2]*d*.5F)
                .setColor(color>>16&255,color>>8&255,color&255,255).setUv(.5F,.5F)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose.last(),n[0],n[1],n[2]);
        }
    }

    private static void renderSeal(PoseStack pose,VertexConsumer out,int light,float tick,int phase){
        pose.pushPose();
        pose.translate(0,phase==3?36:39,-43);
        pose.mulPose(Axis.ZP.rotationDegrees(tick*.44F));
        float radius=phase==3?28F:24F;
        for(int i=0;i<32;i++){
            float a=i*Mth.TWO_PI/32;
            pose.pushPose();
            pose.translate(radius*Mth.cos(a),radius*Mth.sin(a),0);
            pose.mulPose(Axis.ZP.rotation(a));
            box(pose,out,0,0,0,2.4F,radius*.21F,2.2F,0x541724,light);
            if(i%4==0){
                box(pose,out,0,0,1.35F,1.1F,4.7F,.8F,0xa74342,0xD000D0);
                box(pose,out,-1.7F,1.1F,1.4F,4.4F,.9F,.8F,0x763041,light);
                box(pose,out,-4.25F,-.85F,1.4F,.8F,3.8F,.8F,0xb64c40,0xD000D0);
            }
            pose.popPose();
        }
        pose.popPose();
    }

    private void renderArsenal(Archalchemist e,PoseStack pose,VertexConsumer out,List<Node> nodes,Matrix4f[] matrices,float tick,float transfer,int light){
        int fore=-1;
        for(int j=0;j<nodes.size();j++)if(nodes.get(j).name.equals("leftFore")){fore=j;break;}
        if(fore<0)return;
        var pivot=nodes.get(fore).pivot;
        float size=ArchalchemistMuzzle.scale(e.phase()),reach=ArchalchemistMuzzle.length(e.phase());
        // Both the forearm and the launcher use the SAME joint matrix. No free-floating muzzle.
        matrices[fore].transformPosition(load.set(pivot.x,pivot.y-8F*size,pivot.z));
        pose.pushPose();
        matrices[fore].transformPosition(point.set(pivot.x,pivot.y-reach,pivot.z));
        pose.translate(point.x,point.y,point.z);
        pose.mulPose(jointRotation.setFromUnnormalized(matrices[fore]));
        pose.scale(size,size,size);
        box(pose,out,0,7.65F,0,5.6F,6.6F,5.5F,0x392c39,light);
        box(pose,out,0,4.25F,0,3.6F,6.8F,3.7F,0x73544d,light);
        box(pose,out,0,.75F,0,4.3F,1.25F,4.3F,0x231e27,light);
        box(pose,out,0,.08F,0,2.4F,.16F,2.4F,0x100c16,light);
        pose.popPose();
        for(int i=0;i<FLASKS.length;i++){
            float angle=tick*.022F+i*Mth.TWO_PI/FLASKS.length;
            float radius=27F*size;
            float mix=e.skill()==FLASKS[i]?transfer:0;
            float x=Mth.lerp(mix,radius*Mth.cos(angle),load.x);
            float y=Mth.lerp(mix,31*size+4*Mth.sin(angle*2),load.y);
            float z=Mth.lerp(mix,radius*Mth.sin(angle)*.76F,load.z);
            pose.pushPose();
            pose.translate(x,y,z);
            if(i==6){
                // Phase II uses a metal dart rather than a fictitious seventh potion.
                pose.mulPose(Axis.YP.rotation(angle));
                box(pose,out,0,0,0,.85F,5.4F,.85F,0x756b76,light);
                box(pose,out,0,2.1F,0,1.6F,1.5F,1.6F,0xb6a7a5,light);
                box(pose,out,0,-2.1F,0,2.2F,.8F,1.1F,0x765076,light);
            }else{
                float w=i==3?3.8F:i==2?2.1F:3.1F, h=i==2?5.5F:i==3?3.5F:4.3F;
                box(pose,out,0,0,0,w,h,w,FLASK_COLORS[i],light);
                box(pose,out,0,h*.5F+.4F,0,1.45F,.8F,1.45F,0x897260,light);
                box(pose,out,0,-h*.5F+.35F,0,w+.18F,.7F,w+.18F,0x3c303d,light);
                box(pose,out,0,0,-w*.5F-.055F,w*.56F,1.15F,.10F,0xc0ad9b,light);
            }
            pose.popPose();
        }
    }

    @Override public boolean shouldRender(Archalchemist e,Frustum f,double x,double y,double z){return e.distanceToSqr(x,y,z)<144*144&&f.isVisible(e.getBoundingBox().inflate(5,2,6));}
    @Override public ResourceLocation getTextureLocation(Archalchemist e){return WHITE;}
    private static ResourceLocation id(String p){return ResourceLocation.fromNamespaceAndPath("slavicmyths",p);}
    public static void register(EntityRenderersEvent.RegisterRenderers e){e.registerEntityRenderer(ArchalchemistContent.TYPE.get(),ArchalchemistRenderer::new);}
}
