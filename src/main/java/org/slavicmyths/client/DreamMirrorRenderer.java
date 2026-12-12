package org.slavicmyths.client;
import com.mojang.blaze3d.vertex.*;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import org.slavicmyths.entity.boss.end.academy.DreamMirror;
public final class DreamMirrorRenderer extends EntityRenderer<DreamMirror>{
    private static final ResourceLocation WHITE=ResourceLocation.fromNamespaceAndPath("slavicmyths","textures/entity/academy/magister_white.png");
    private static final int[][] C={{-1,-1,-1},{1,-1,-1},{1,1,-1},{-1,1,-1},{-1,-1,1},{1,-1,1},{1,1,1},{-1,1,1}},F={{0,3,2,1},{4,5,6,7},{0,4,7,3},{1,2,6,5},{0,1,5,4},{3,7,6,2}},N={{0,0,-1},{0,0,1},{-1,0,0},{1,0,0},{0,-1,0},{0,1,0}};
    public DreamMirrorRenderer(EntityRendererProvider.Context c){super(c);shadowRadius=0;}
    private void cube(PoseStack p,VertexConsumer v,float x,float y,float z,float w,float h,float d,float r,float g,float b,int light){
        for(int i=0;i<6;i++)for(int k:F[i]){int[] c=C[k],n=N[i];v.addVertex(p.last().pose(),x+c[0]*w/2,y+c[1]*h/2,z+c[2]*d/2).setColor(r,g,b,1F).setUv(.5F,.5F).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(p.last(),n[0],n[1],n[2]);}
    }
    @Override public void render(DreamMirror e,float yaw,float partial,PoseStack p,MultiBufferSource buffers,int light){if(!e.isInvisible()){p.pushPose();p.translate(0,.95,0);p.mulPose(Axis.YP.rotationDegrees(-yaw));var v=buffers.getBuffer(RenderType.entityCutoutNoCull(WHITE));
        if(e.mode()==2){
            cube(p,v,0,-.05F,0,.50F,1.05F,.32F,.12F,.07F,.23F,light);
            cube(p,v,0,.56F,.02F,.43F,.44F,.38F,.20F,.12F,.32F,light);
            for(int sign:new int[]{-1,1}){
                cube(p,v,sign*.11F,.60F,.22F,.11F,.055F,.05F,.91F,.62F,1F,15728880);
                for(int j=0;j<7;j++){p.pushPose();p.translate(sign*(.29+j*.065),.22-j*.10,0);p.mulPose(Axis.ZP.rotationDegrees(sign*(30+j*5)));cube(p,v,0,0,0,.18F,.55F,.19F,.17F,.09F,.31F,light);p.popPose();}
            }
            for(int j=0;j<9;j++){double a=j*Math.PI*2/9+e.tickCount*.04;cube(p,v,(float)Math.cos(a)*.23F,-.58F-(j%3)*.10F,(float)Math.sin(a)*.16F,.14F,.36F,.14F,.25F,.12F,.42F,light);}
            p.popPose();super.render(e,yaw,partial,p,buffers,light);return;
        }
        for(int j=-8;j<=8;j++){float x=j*.073F,h=(float)(1.48*Math.sqrt(Math.max(.04,1-j*j/81D)));cube(p,v,x,0,0,.083F,h,.07F,e.mode()==2?.20F:.30F,.12F,e.flash()>0?.90F:.48F,15728880);}
        for(int i=0;i<48;i++){double a=i*Math.PI/24;float x=(float)Math.cos(a)*.67F,y=(float)Math.sin(a)*.85F;p.pushPose();p.translate(x,y,0);p.mulPose(Axis.ZP.rotationDegrees((float)Math.toDegrees(a)+90));cube(p,v,0,0,0,.15F,.12F,.15F,.75F,.56F,.32F,light);p.popPose();}
        for(int i=0;i<8;i++){double a=i*Math.PI/4;cube(p,v,(float)Math.cos(a)*.7F,(float)Math.sin(a)*.89F,.08F,.13F,.13F,.10F,.85F,.57F,1F,15728880);}
        if(e.mode()==2){for(int i=0;i<4;i++){cube(p,v,(i-1.5F)*.19F,.1F,.07F,.13F,.05F,.06F,.94F,.65F,1F,15728880);}}p.popPose();}super.render(e,yaw,partial,p,buffers,light);}
    @Override public ResourceLocation getTextureLocation(DreamMirror e){return WHITE;}
}
