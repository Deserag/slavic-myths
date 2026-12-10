package org.slavicmyths.client;

import com.google.gson.*;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import org.slavicmyths.entity.boss.end.whale.*;

public final class GreatSkyWhaleRenderer extends MobRenderer<GreatSkyWhale,GreatSkyWhaleRenderer.Model> {
    private static ResourceLocation id(String p){return ResourceLocation.fromNamespaceAndPath("slavicmyths",p);}
    private static final ResourceLocation BODY=id("textures/entity/end_fauna/great_sky_whale.png");
    private static final ResourceLocation GLOW=id("textures/entity/end_fauna/great_sky_whale_emissive.png");
    private static final ResourceLocation CRYSTAL=id("textures/entity/end_fauna/great_sky_whale_crystals.png");
    private static final ResourceLocation CRYSTAL_GLOW=id("textures/entity/end_fauna/great_sky_whale_crystals_emissive.png");
    public static void register(EntityRenderersEvent.RegisterRenderers e){e.registerEntityRenderer(WhaleContent.TYPE.get(),GreatSkyWhaleRenderer::new);}
    public GreatSkyWhaleRenderer(EntityRendererProvider.Context ctx){
        super(ctx,new Model(),0);
        addLayer(new RenderLayer<GreatSkyWhale,Model>(this){
            @Override public void render(PoseStack pose,MultiBufferSource out,int light,GreatSkyWhale e,float walk,float amount,float partial,float age,float yaw,float pitch){
                if(e.isInvisible())return;
                getParentModel().renderToBuffer(pose,out.getBuffer(RenderType.eyes(GLOW)),15728880,OverlayTexture.NO_OVERLAY,0xffffffff);
                getParentModel().crystals(pose,out.getBuffer(RenderType.entityCutoutNoCull(CRYSTAL)),light,OverlayTexture.NO_OVERLAY);
                getParentModel().crystals(pose,out.getBuffer(RenderType.eyes(CRYSTAL_GLOW)),15728880,OverlayTexture.NO_OVERLAY);
            }
        });
    }
    @Override public ResourceLocation getTextureLocation(GreatSkyWhale e){return BODY;}
    @Override protected void scale(GreatSkyWhale e,PoseStack pose,float partial){pose.scale(32,32,32);}
    @Override public boolean shouldRender(GreatSkyWhale e,Frustum f,double x,double y,double z){return f.isVisible(e.getBoundingBox().inflate(75));}

    public static final class Model extends EntityModel<GreatSkyWhale>{
        private final Map<String,ModelPart> body=new LinkedHashMap<>(),crystal=new LinkedHashMap<>();
        private final Map<String,float[]> rest=new LinkedHashMap<>();
        private final FolkModelGeometry geo=new FolkModelGeometry(),crystalGeo=new FolkModelGeometry();
        Model(){
            super(RenderType::entityCutoutNoCull);
            JsonObject spec;
            try(var in=Minecraft.getInstance().getResourceManager().open(id("end_fauna/sky_whale.json"));
                var reader=new InputStreamReader(in,StandardCharsets.UTF_8)){
                spec=JsonParser.parseReader(reader).getAsJsonObject();
            }catch(Exception e){throw new IllegalStateException("Missing sky whale geometry",e);}
            int w=spec.get("width").getAsInt(),h=spec.get("height").getAsInt();
            for(var item:spec.getAsJsonArray("parts")){
                var p=item.getAsJsonObject();String name=p.get("name").getAsString();
                var pos=p.getAsJsonArray("pos");var rot=p.getAsJsonArray("rot");
                var a=geo.part(w,h);var b=crystalGeo.part(64,64);
                body.put(name,a);crystal.put(name,b);
                rest.put(name,new float[]{pos.get(0).getAsFloat(),pos.get(1).getAsFloat(),pos.get(2).getAsFloat(),rot.get(0).getAsFloat(),rot.get(1).getAsFloat(),rot.get(2).getAsFloat()});
                if(!p.get("parent").isJsonNull()){
                    String parent=p.get("parent").getAsString();geo.attach(body.get(parent),a);crystalGeo.attach(crystal.get(parent),b);
                }
                for(var entry:p.getAsJsonArray("boxes")){
                    var box=entry.getAsJsonObject();var d=box.getAsJsonArray("box");var uv=box.getAsJsonArray("uv");
                    geo.box(a,uv.get(0).getAsInt(),uv.get(1).getAsInt(),d.get(0).getAsFloat(),d.get(1).getAsFloat(),d.get(2).getAsFloat(),d.get(3).getAsFloat(),d.get(4).getAsFloat(),d.get(5).getAsFloat());
                }
            }
            Random random=new Random(573);
            // Dense crystals on shoulders, flanks, tail and fins. Keep the centre of the back walkable.
            for(int side:new int[]{-1,1}){
                for(int i=0;i<36;i++){
                    float x=side*(7.8F+random.nextFloat()*1.7F),z=-20+random.nextFloat()*31;
                    cluster("body",x,-8.7F,z,.35F+random.nextFloat()*1.15F,1.1F+random.nextFloat()*3.5F,side*.12F,random);
                }
                for(int i=0;i<23;i++){
                    float z=-17+random.nextFloat()*27;
                    cluster("body",side*9.7F,-6+random.nextFloat()*9,z,.35F+random.nextFloat()*.85F,.9F+random.nextFloat()*2.2F,side*1.35F,random);
                }
                String fin=side<0?"left":"right";
                for(int i=0;i<20;i++)cluster(fin,side*(3+random.nextFloat()*12),-.1F,5.9F+random.nextFloat()*1.5F,.35F+random.nextFloat()*.65F,.7F+random.nextFloat()*1.6F,side*.18F,random);
                for(int i=0;i<12;i++){
                    cluster("tail0",side*(4+random.nextFloat()*1.5F),-4.9F,random.nextFloat()*10,.35F+random.nextFloat()*.8F,.9F+random.nextFloat()*2.3F,side*.25F,random);
                    cluster("tail1",side*(4+random.nextFloat()*8),-1.1F,8+random.nextFloat()*3,.35F+random.nextFloat()*.7F,.8F+random.nextFloat()*1.8F,side*.25F,random);
                }
            }
            for(int i=0;i<22;i++)cluster("body",-6+random.nextFloat()*12,-5.1F,-21.5F+random.nextFloat()*3,.4F+random.nextFloat(),1.5F+random.nextFloat()*3.4F,0,random);
        }
        private void cluster(String parent,float x,float y,float z,float width,float height,float roll,Random r){
            crystalShard(parent,x,y,z,width,height,roll,r);
            for(int i=0;i<2;i++)crystalShard(parent,x+(r.nextFloat()-.5F)*width*2,y,z+(r.nextFloat()-.5F)*width*2,width*.48F,height*.48F,roll+(r.nextFloat()-.5F)*.7F,r);
        }
        private void crystalShard(String parent,float x,float y,float z,float w,float h,float roll,Random r){
            ModelPart shard=crystalGeo.part(64,64);
            FolkModelGeometry.pose(shard,x,y,z,(r.nextFloat()-.5F)*.35F,r.nextFloat()*6.28F,roll);
            crystalGeo.attach(crystal.get(parent),shard);
            crystalGeo.box(shard,0,0,-w/2,-h*.72F,-w/2,w,h*.72F,w);
            crystalGeo.box(shard,8,8,-w*.38F,-h*.9F,-w*.38F,w*.76F,h*.18F,w*.76F);
            crystalGeo.box(shard,16,16,-w*.19F,-h,-w*.19F,w*.38F,h*.1F,w*.38F);
        }
        private void pose(String name,float pitch,float roll){
            for(var map:List.of(body,crystal)){var p=map.get(name);p.xRot+=pitch;p.zRot+=roll;}
        }
        @Override public void setupAnim(GreatSkyWhale e,float walk,float amount,float age,float yaw,float pitch){
            rest.forEach((name,r)->{for(var map:List.of(body,crystal))FolkModelGeometry.pose(map.get(name),r[0],r[1],r[2],r[3],r[4],r[5]);});
            float wave=(float)Math.sin(age*.035F);float strike=(float)Math.sin(Math.PI*Math.min(1,e.skillAge()/(float)Math.max(1,e.skill().duration)));
            var s=e.skill();
            pose("left",0,wave*.12F+(s==WhaleRules.Skill.LEFT_FIN?strike*.65F:0));
            pose("right",0,-wave*.12F-(s==WhaleRules.Skill.RIGHT_FIN?strike*.65F:0));
            pose("tail0",wave*.12F+(s==WhaleRules.Skill.TAIL?strike*.45F:0),0);
            pose("tail1",(float)Math.sin(age*.035F-.65F)*.18F+(s==WhaleRules.Skill.TAIL?strike*.6F:0),0);
            if(s==WhaleRules.Skill.ROLL)pose("body",0,strike*1.45F);
            if(s==WhaleRules.Skill.BREACH)pose("body",strike*(e.skillAge()<55?.28F:-.28F),0);
        }
        @Override public void renderToBuffer(PoseStack pose,VertexConsumer out,int light,int overlay,int color){body.get("root").render(pose,out,light,overlay,color);}
        void crystals(PoseStack pose,VertexConsumer out,int light,int overlay){crystal.get("root").render(pose,out,light,overlay,0xffffffff);}
    }
}
