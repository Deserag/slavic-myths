package org.slavicmyths.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.Random;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.slavicmyths.entity.creatures.water.BolotnikEntity;

/** Articulated bark plates, rooted shoulders and long fingers, baked once per renderer. */
public final class BolotnikRenderer extends MobRenderer<BolotnikEntity,BolotnikRenderer.Model> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("slavicmyths","textures/entity/bolotnik_v2.png");
    public BolotnikRenderer(EntityRendererProvider.Context context) {
        super(context,new Model(),0.68F);
        addLayer(new RenderLayer<BolotnikEntity,Model>(this) {
            @Override public void render(PoseStack pose, MultiBufferSource buffers, int light, BolotnikEntity e,
                    float walk, float amount, float partial, float age, float yaw, float pitch) {
                if (e.isInvisible()) return;
                getParentModel().renderEyes(pose,buffers.getBuffer(RenderType.eyes(TEXTURE)));
            }
        });
    }
    @Override public ResourceLocation getTextureLocation(BolotnikEntity e) { return TEXTURE; }

    public static final class Model extends EntityModel<BolotnikEntity> {
        private final FolkModelGeometry g = new FolkModelGeometry();
        private final Random random = new Random(94023L);
        private final ModelPart body, head, eyes;
        private final ModelPart[] arms = new ModelPart[2], forearms = new ModelPart[2], thighs = new ModelPart[2], shins = new ModelPart[2];
        private final ModelPart[][] fingers = new ModelPart[2][4];
        private int cuboids;

        private ModelPart joint(ModelPart parent,float x,float y,float z) {
            var p=g.part(128,128); p.setPos(x,y,z);
            if(parent!=null)g.attach(parent,p);
            return p;
        }
        private void box(ModelPart p,int u,int v,float x,float y,float z,float w,float h,float d) {
            g.box(p,u,v,x,y,z,w,h,d); cuboids++;
        }
        private float jitter(float max) { return (random.nextFloat()-.5F)*max; }
        // Segmented outer bark follows the silhouette rather than filling hidden interior voxels.
        private void bark(ModelPart p,float x,float y,float z,float w,float h,float d,int cols,int rows,int sides) {
            box(p,0,0,x,y,z,w,h,d);
            for(int face=0;face<sides;face++) {
                boolean front=face<2; float span=front?w:d;
                for(int i=0;i<cols;i++)for(int k=0;k<rows;k++) {
                    float sw=span/cols, sh=h/rows, t=0.32F+random.nextFloat()*.32F;
                    float a=i*sw+jitter(.20F), b=y+k*sh+jitter(.20F);
                    boolean moss=(k==0 && random.nextInt(3)==0) || random.nextInt(13)==0;
                    int u=moss?64:random.nextInt(4)==0?64:0, v=moss?0:u==64?32:48;
                    if(front)box(p,u,v,x+a,b,face==0?z-t:z+d-.08F,sw*.94F,sh*.96F,t+.10F);
                    else box(p,u,v,face==2?x-t:x+w-.08F,b,z+a,t+.10F,sh*.96F,sw*.94F);
                }
            }
        }
        private void moss(ModelPart p,float x,float y,float z,float w,float d,int count) {
            for(int i=0;i<count;i++) {
                float a=x+random.nextFloat()*w, b=z+random.nextFloat()*d;
                float size=.45F+random.nextFloat()*1.05F;
                box(p,64,0,a,y-jitter(.45F),b,size,.35F+random.nextFloat()*.55F,size);
                if(i%3==0)box(p,64,0,a,y+.15F,b,.48F,1.0F+random.nextFloat()*2.2F,.48F);
            }
        }
        public Model() {
            body=joint(null,0,17,0);
            bark(body,-6,-10,-4,12,10,8,6,6,4); // torso
            bark(body,-8,-14,-5,16,5,10,7,3,4); // shoulder hump
            bark(body,-5,-2,-3.5F,10,4,7,5,2,4);
            moss(body,-7.5F,-14.5F,-4.5F,14,9,65);
            head=joint(body,0,-12,-4);
            bark(head,-5,-6,-4,10,7,7,5,4,4);
            bark(head,-4,-1,-5,8,3,4,4,2,4);
            for(int side:new int[]{-1,1}) {
                float eye=side*2.35F;
                box(head,64,64,eye-1.6F,-4.2F,-4.8F,3.2F,1.9F,.8F);
                box(head,0,48,eye-1.9F,-4.9F,-5.0F,3.8F,.9F,1.2F);
                box(head,0,48,side<0?-5.7F:4.3F,-3.6F,-4.4F,1.4F,4.0F,1.9F);
            }
            box(head,0,48,-.8F,-3.6F,-5.8F,1.6F,2.4F,1.6F);
            box(head,64,64,-2.1F,-.65F,-5.1F,4.2F,.65F,.5F);
            eyes=joint(head,0,0,0);
            for(int side:new int[]{-1,1})box(eyes,96,0,side*2.35F-1.05F,-3.7F,-4.93F,2.1F,1.05F,.25F);
            moss(head,-4.8F,-6.5F,-3.8F,9,6.6F,24);
            for(int i=0;i<9;i++){
                float x=-4+i*.95F;
                box(head,64,0,x,-6.4F,-4.6F,.5F,1.2F+random.nextFloat()*3.5F,.5F);
            }
            for(int i=0;i<2;i++) {
                int side=i==0?-1:1;
                arms[i]=joint(body,side*7.0F,-11,0);
                bark(arms[i],-3,-2,-3,6,8,6,3,5,4);
                moss(arms[i],-3.1F,-2.5F,-3.1F,6,6,20);
                forearms[i]=joint(arms[i],0,6,0);
                bark(forearms[i],-2.7F,0,-2.7F,5.4F,8,5.4F,3,5,4);
                bark(forearms[i],-2.8F,7,-2.8F,5.6F,3,5.6F,3,2,4);
                for(int k=0;k<4;k++){
                    fingers[i][k]=joint(forearms[i],-2.1F+k*1.35F,9.0F,-1.7F);
                    bark(fingers[i][k],-.58F,0,-.55F,1.16F,2.8F,.95F,1,3,4);
                    box(fingers[i][k],0,48,-.5F,2.6F,-1.0F,1,1.45F,.9F);
                }
                box(forearms[i],0,48,side*2.2F-0.7F,7.5F,-3.6F,1.4F,3.0F,1.5F);
                thighs[i]=joint(body,side*3.4F,1,0);
                bark(thighs[i],-2.9F,0,-3.1F,5.8F,3.0F,6.2F,3,2,4);
                shins[i]=joint(thighs[i],0,3,0);
                bark(shins[i],-2.5F,0,-2.7F,5,4.0F,5.4F,3,3,4);
                bark(shins[i],-3,3,-4.2F,6,1.8F,7.2F,3,1,4);
                for(int k=0;k<3;k++)box(shins[i],0,48,-2.8F+k*1.9F,3.4F,-5.0F,1.7F,1.4F,2.7F);
                moss(shins[i],-2.5F,-.25F,-2.6F,5,5,8);
            }
            // Reed stems and shelf fungi on back, shoulders and ribs.
            for(int i=0;i<13;i++){
                float x=-6.6F+i*1.05F,z=2.4F+jitter(2.4F),h=2+random.nextFloat()*4;
                box(body,64,0,x,-14-h,z,.42F,h,.45F);
                if(i%3==0)box(body,64,32,x-.2F,-14-h-.9F,z-.15F,.8F,1.6F,.8F);
            }
            for(int i=0;i<12;i++){
                float x=(i%2==0?-1:1)*(5.6F+jitter(1)),y=-9+i*.65F,z=-2+jitter(4);
                box(body,96,32,x-1,y,z-1,2.0F,.5F,2.0F);
                box(body,64,32,x-.5F,y+.5F,z-.4F,1.0F,.6F,1.0F);
            }
            if(cuboids<1000)throw new IllegalStateException("Bolotnik detail regression: "+cuboids);
        }
        @Override public void setupAnim(BolotnikEntity e,float walk,float amount,float age,float yaw,float pitch) {
            body.xRot=.18F; body.y=17F+Mth.sin(walk*.55F)*amount*.35F;
            head.yRot=Mth.clamp(yaw*.017453F,-.6F,.6F);
            head.xRot=Mth.clamp(pitch*.017453F,-.3F,.3F)-.08F;
            float attack=Mth.sin(attackTime*(float)Math.PI);
            for(int i=0;i<2;i++){
                float phase=Mth.cos(walk*.55F+i*(float)Math.PI)*amount;
                thighs[i].xRot=phase*.58F;shins[i].xRot=Math.max(0,-phase)*.40F;
                arms[i].xRot=-.16F-phase*.42F-attack*(i==0?.65F:1.10F);
                arms[i].zRot=(i==0?1:-1)*.12F;
                forearms[i].xRot=-.12F-attack*.45F;
                for(int k=0;k<4;k++)fingers[i][k].xRot=.16F+attack*.44F+Mth.sin(age*.07F+k)*.05F;
            }
        }
        @Override public void renderToBuffer(PoseStack pose,VertexConsumer vertices,int light,int overlay,int color) {
            body.render(pose,vertices,light,overlay,color);
        }
        void renderEyes(PoseStack pose,VertexConsumer vertices) {
            pose.pushPose();
            body.translateAndRotate(pose);head.translateAndRotate(pose);
            eyes.render(pose,vertices,15728880,OverlayTexture.NO_OVERLAY,0xFFFFFFFF);
            pose.popPose();
        }
    }
}
