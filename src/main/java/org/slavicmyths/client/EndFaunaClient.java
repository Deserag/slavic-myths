package org.slavicmyths.client;

import com.google.gson.*;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import org.slavicmyths.entity.creatures.end.*;

public final class EndFaunaClient {
    private static ResourceLocation id(String path){return ResourceLocation.fromNamespaceAndPath("slavicmyths",path);}
    public static void renderers(EntityRenderersEvent.RegisterRenderers event){
        for(var kind:EndFaunaSpecies.values())event.registerEntityRenderer(EndFaunaContent.type(kind),ctx->new Renderer(ctx,kind));
    }
    private static final class Renderer extends MobRenderer<EndFlyingCreature,Model>{
        private final EndFaunaSpecies kind;
        Renderer(EntityRendererProvider.Context ctx,EndFaunaSpecies kind){
            super(ctx,new Model(kind),kind==EndFaunaSpecies.SKY_WHALE?5F:kind==EndFaunaSpecies.VOID_TURTLE?3F:.35F);
            this.kind=kind;addLayer(new Glow(this,kind));
        }
        @Override public ResourceLocation getTextureLocation(EndFlyingCreature e){return id("textures/entity/end_fauna/"+kind.id+".png");}
        @Override protected void scale(EndFlyingCreature e,PoseStack pose,float partial){float s=model.scale;pose.scale(s,s,s);}
        @Override public boolean shouldRender(EndFlyingCreature e,Frustum f,double x,double y,double z){
            return e.shouldRender(x,y,z)&&f.isVisible(e.getBoundingBox().inflate(kind.length*.5));
        }
    }
    private static final class Glow extends RenderLayer<EndFlyingCreature,Model>{
        private final ResourceLocation texture;
        Glow(RenderLayerParent<EndFlyingCreature,Model> p,EndFaunaSpecies kind){super(p);texture=id("textures/entity/end_fauna/"+kind.id+"_emissive.png");}
        @Override public void render(PoseStack pose,MultiBufferSource buffers,int light,EndFlyingCreature e,float walk,float amount,float partial,float age,float yaw,float pitch){
            if(!e.isInvisible())getParentModel().renderToBuffer(pose,buffers.getBuffer(RenderType.eyes(texture)),15728880,OverlayTexture.NO_OVERLAY,0xffffffff);
        }
    }
    private static final class Model extends EntityModel<EndFlyingCreature>{
        private final Map<String,ModelPart> parts=new LinkedHashMap<>();
        private final Map<String,float[]> rest=new LinkedHashMap<>();
        private final EndFaunaSpecies kind;
        private final float scale;
        Model(EndFaunaSpecies kind){
            super(kind==EndFaunaSpecies.VOID_SPIRIT?RenderType::entityTranslucent:RenderType::entityCutoutNoCull);
            this.kind=kind;
            JsonObject spec;
            try(var in=Minecraft.getInstance().getResourceManager().open(id("end_fauna/"+kind.id+".json"));
                var reader=new InputStreamReader(in,StandardCharsets.UTF_8)){
                spec=JsonParser.parseReader(reader).getAsJsonObject();
            }catch(Exception ex){throw new IllegalStateException("Missing authored End fauna model "+kind.id,ex);}
            scale=spec.get("scale").getAsFloat();
            int w=spec.get("width").getAsInt(),h=spec.get("height").getAsInt();
            var geometry=new FolkModelGeometry();
            for(var item:spec.getAsJsonArray("parts")){
                var p=item.getAsJsonObject();String name=p.get("name").getAsString();
                var pos=p.getAsJsonArray("pos");var rot=p.getAsJsonArray("rot");
                var part=geometry.part(w,h);
                float[] r={pos.get(0).getAsFloat(),pos.get(1).getAsFloat(),pos.get(2).getAsFloat(),rot.get(0).getAsFloat(),rot.get(1).getAsFloat(),rot.get(2).getAsFloat()};
                rest.put(name,r);parts.put(name,part);
                FolkModelGeometry.pose(part,r[0],r[1],r[2],r[3],r[4],r[5]);
                if(!p.get("parent").isJsonNull())geometry.attach(parts.get(p.get("parent").getAsString()),part);
                for(var b:p.getAsJsonArray("boxes")){
                    var box=b.getAsJsonObject();var a=box.getAsJsonArray("box");var uv=box.getAsJsonArray("uv");
                    geometry.box(part,uv.get(0).getAsInt(),uv.get(1).getAsInt(),a.get(0).getAsFloat(),a.get(1).getAsFloat(),a.get(2).getAsFloat(),a.get(3).getAsFloat(),a.get(4).getAsFloat(),a.get(5).getAsFloat());
                }
            }
        }
        private void roll(String name,float angle){var p=parts.get(name);if(p!=null)p.zRot+=angle;}
        private void yaw(String name,float angle){var p=parts.get(name);if(p!=null)p.yRot+=angle;}
        private void pitch(String name,float angle){var p=parts.get(name);if(p!=null)p.xRot+=angle;}
        @Override public void setupAnim(EndFlyingCreature e,float walk,float amount,float age,float yaw,float pitch){
            rest.forEach((name,r)->FolkModelGeometry.pose(parts.get(name),r[0],r[1],r[2],r[3],r[4],r[5]));
            if(kind==EndFaunaSpecies.SILVERWING&&e.perched()){
                yaw("left",1.24F);yaw("right",-1.24F);
                roll("left",-.1F);roll("right",.1F);
                pitch("head",(float)Math.sin(age*.07)*.04F);
                yaw("head",Math.clamp(yaw,-30,30)*.017F);
                return;
            }
            if(kind.ground()){
                float stride=(float)Math.cos(walk*.6662)*Math.min(amount,1)*.65F;
                pitch("leg0",stride);pitch("leg1",-stride);pitch("leg2",-stride);pitch("leg3",stride);
                yaw("head",Math.clamp(yaw,-30,30)*.017F);
                if(kind==EndFaunaSpecies.FORGOTTEN_WANDERER){pitch("left_arm",-stride*.8F);pitch("right_arm",stride*.8F);}
                return;
            }
            if(kind==EndFaunaSpecies.AZURE_FISH||kind==EndFaunaSpecies.VOID_ANGLER){
                yaw("tail0",(float)Math.sin(age*.35)*.45F);yaw("tail1",(float)Math.sin(age*.35-.5)*.4F);
                roll("left",(float)Math.sin(age*.23)*.2F);roll("right",-(float)Math.sin(age*.23)*.2F);
                if(kind==EndFaunaSpecies.VOID_ANGLER){pitch("lure",(float)Math.sin(age*.12)*.15F);pitch("jaw",e.strikeRemaining()>0?.45F:0);}
                return;
            }
            if(kind==EndFaunaSpecies.CRIMSON_POLLINATOR){
                float buzz=(float)Math.sin(age*1.6)*1.1F;
                roll("left",buzz);roll("right",-buzz);roll("left_rear",buzz*.8F);roll("right_rear",-buzz*.8F);
                parts.get("body").y+=(float)Math.sin(age*.18)*.4F;return;
            }
            if(kind==EndFaunaSpecies.VOID_SPIRIT){
                parts.get("body").y+=(float)Math.sin(age*.12)*.8F;
                for(int i=0;i<4;i++){pitch("tendril"+i,(float)Math.sin(age*.19+i)*.3F);roll("tendril"+i,(float)Math.cos(age*.14+i)*.18F);}
                return;
            }
            if(kind==EndFaunaSpecies.SKY_WHALE){
                float wave=(float)Math.sin(age*.045);
                roll("left",wave*.22F);roll("right",-wave*.22F);
                pitch("tail0",wave*.16F);pitch("tail1",(float)Math.sin(age*.045-.65)*.24F);
                pitch("body",(float)Math.clamp(-e.getDeltaMovement().y*.5,-.1,.1));
                return;
            }
            float t=age,flap=(float)Math.sin(t*(kind==EndFaunaSpecies.SILVERWING?.55:kind==EndFaunaSpecies.VOID_TURTLE?.07:.18));
            parts.get("body").y+=(float)Math.sin(t*.09)*.3F;
            float amplitude=kind==EndFaunaSpecies.SILVERWING?.85F:kind==EndFaunaSpecies.VOID_TURTLE?.20F:.40F;
            if(kind!=EndFaunaSpecies.AIR_SERPENT){
                roll("left",flap*amplitude);roll("right",-flap*amplitude);
                float tip=(float)Math.sin(t*(kind==EndFaunaSpecies.SILVERWING?.55:kind==EndFaunaSpecies.VOID_TURTLE?.07:.18)-.45);
                roll("left_tip",tip*amplitude*.6F);roll("right_tip",-tip*amplitude*.6F);
                roll("left_rear",-flap*.12F);roll("right_rear",flap*.12F);
                roll("left_rear_tip",-tip*.08F);roll("right_rear_tip",tip*.08F);
                pitch("left_leg",-.6F);pitch("right_leg",-.6F);
                if(kind==EndFaunaSpecies.VOID_RAY&&e.strikeRemaining()>0) pitch("head",.25F*(float)Math.sin((10-e.strikeRemaining())*Math.PI/10));
            }else{
                float strike=e.strikeRemaining()>0?(float)Math.sin((10-e.strikeRemaining())*Math.PI/10):0;
                pitch("jaw",.75F*strike);pitch("head",-.18F*strike);
                roll("left",flap*.13F);roll("right",-flap*.13F);
            }
            for(int i=0;i<8;i++){
                yaw("tail"+i,(float)Math.sin(t*.16-i*.55)*(kind==EndFaunaSpecies.AIR_SERPENT?.18F:.10F));
                pitch("tail"+i,(float)Math.sin(t*.12-i*.48)*.06F);
                roll("tail"+i+"_left",flap*.12F);roll("tail"+i+"_right",-flap*.12F);
            }
            yaw("head",Math.clamp(yaw,-20,20)*.012F);
            pitch("body",(float)Math.clamp(-e.getDeltaMovement().y*.65,-.25,.25));
            if(e.hurtTime>0)roll("head",(float)Math.sin(e.hurtTime*.8)*.11F);
        }
        @Override public void renderToBuffer(PoseStack pose,VertexConsumer out,int light,int overlay,int color){parts.get("root").render(pose,out,light,overlay,color);}
    }
    private EndFaunaClient(){}
}
