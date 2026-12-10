package org.slavicmyths.ships.client;

import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.renderer.*;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.item.DyeColor;
import org.slavicmyths.ships.*;

/** Real vanilla banner atlas layers drawn on the shared sail surface. */
public final class ShipSailRenderer {
    // Material caches the first RenderType selected by any vanilla item renderer.
    // Choose our culled pass explicitly; sharing that cache makes banner layers
    // depend on whether a banner item was rendered before the world sail.
    private static VertexConsumer clothBuffer(Material material,MultiBufferSource buffers){
        return material.sprite().wrap(buffers.getBuffer(RenderType.entityCutout(material.atlasLocation())));
    }
    public static void render(ShipBuildConfiguration config,RegistryAccess access,PoseStack pose,MultiBufferSource buffers,int light,double phase,double pressure){
        render(config,access,pose,buffers,light,phase,pressure,false);
    }
    public static void render(ShipBuildConfiguration config,RegistryAccess access,PoseStack pose,MultiBufferSource buffers,int light,double phase,double pressure,boolean cursed){
        for(var panel:ShipSailPresentationGeometry.panels(config)){
            var look=config.sails().forMast(panel.mast());var layers=look.layers(access);
            pose.pushPose();pose.translate(0,0,panel.mastZ());
            surface(panel,look.type(),Sheets.BANNER_BASE,DyeColor.byId(look.color()),pose,buffers,light,phase,pressure,0,cursed);
            for(int i=0;i<layers.layers().size();i++){
                var layer=layers.layers().get(i);
                surface(panel,look.type(),Sheets.getBannerMaterial(layer.pattern()),layer.color(),pose,buffers,light,phase,pressure,i+1,cursed);
            }
            pose.popPose();
        }
        var plan=config.structure();
        for(var triangle:ShipSailRigGeometry.forPlan(plan).staysails()){
            int mast=0;double distance=Double.MAX_VALUE;
            for(int i=0;i<plan.mastPositions().size();i++){double d=Math.abs(plan.mastPositions().get(i)-triangle.a().z());if(d<distance){mast=i;distance=d;}}
            var look=config.sails().forMast(mast);var layers=look.layers(access);
            stay(triangle,Sheets.BANNER_BASE,DyeColor.byId(look.color()),pose,buffers,light,0);
            for(int i=0;i<layers.layers().size();i++){var layer=layers.layers().get(i);stay(triangle,Sheets.getBannerMaterial(layer.pattern()),layer.color(),pose,buffers,light,i+1);}
        }
    }
    private static void stay(ShipSailRigGeometry.Staysail sail,Material material,DyeColor color,PoseStack pose,MultiBufferSource buffers,int light,int layer){
        var out=clothBuffer(material,buffers);int rgb=color.getTextureDiffuseColor();
        for(int row=0;row<8;row++)for(int col=0;col<10;col++){
            double u0=col/10D,u1=(col+1)/10D,v0=row/8D,v1=(row+1)/8D;
            for(int side:new int[]{-1,1}){
                double dx=side*(layer+.25D)*.004D;
                double nx=(sail.c().y()-sail.b().y())*(sail.a().z()-sail.b().z())-(sail.c().z()-sail.b().z())*(sail.a().y()-sail.b().y());
                if(side*nx>0){stayVertex(out,pose,sail,u0,v0,dx,side,rgb,light);stayVertex(out,pose,sail,u1,v0,dx,side,rgb,light);stayVertex(out,pose,sail,u1,v1,dx,side,rgb,light);stayVertex(out,pose,sail,u0,v1,dx,side,rgb,light);}
                else{stayVertex(out,pose,sail,u0,v1,dx,side,rgb,light);stayVertex(out,pose,sail,u1,v1,dx,side,rgb,light);stayVertex(out,pose,sail,u1,v0,dx,side,rgb,light);stayVertex(out,pose,sail,u0,v0,dx,side,rgb,light);}
            }
        }
    }
    private static void stayVertex(VertexConsumer out,PoseStack pose,ShipSailRigGeometry.Staysail sail,double u,double v,double dx,int side,int color,int light){
        var bottom=sail.b().interpolate(sail.c(),u);var p=bottom.interpolate(sail.a(),v);
        out.addVertex(pose.last().pose(),(float)(p.x()+dx),(float)p.y(),(float)p.z()).setColor(color)
            .setUv((float)((1D+20D*u)/64D),(float)((41D-40D*v)/64D)).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose.last(),side,0,0);
    }
    private static void surface(ShipSailRigGeometry.Panel panel,int type,Material material,DyeColor color,PoseStack pose,MultiBufferSource buffers,int light,double phase,double pressure,int layer,boolean cursed){
        var out=clothBuffer(material,buffers);int rgb=color.getTextureDiffuseColor();
        for(int row=0;row<8;row++)for(int col=0;col<10;col++){
            if(cursed && ((row==0 && (col<=1 || col==4 || col>=8))
                    || (row==1 && (col==0 || col==9)) || (row==3 && col==2)
                    || (row>=4 && row<=5 && col==7)))continue;
            double u0=col/10D,u1=(col+1)/10D,v0=row/8D,v1=(row+1)/8D;boolean right=col>=5;
            var a=ShipSailPresentationGeometry.point(panel,type,u0,v0,phase,pressure,right);
            var b=ShipSailPresentationGeometry.point(panel,type,u1,v0,phase,pressure,right);
            var c=ShipSailPresentationGeometry.point(panel,type,u1,v1,phase,pressure,right);
            var d=ShipSailPresentationGeometry.point(panel,type,u0,v1,phase,pressure,right);
            for(int side:new int[]{-1,1}){
                double offset=side*(layer+.25D)*.004D;
                if(side>0){vertex(out,pose,a,u0,v0,offset,side,rgb,light);vertex(out,pose,b,u1,v0,offset,side,rgb,light);vertex(out,pose,c,u1,v1,offset,side,rgb,light);vertex(out,pose,d,u0,v1,offset,side,rgb,light);}
                else{vertex(out,pose,d,u0,v1,offset,side,rgb,light);vertex(out,pose,c,u1,v1,offset,side,rgb,light);vertex(out,pose,b,u1,v0,offset,side,rgb,light);vertex(out,pose,a,u0,v0,offset,side,rgb,light);}
            }
        }
    }
    private static void vertex(VertexConsumer out,PoseStack pose,ShipSailRigGeometry.Point p,double u,double v,double offset,int side,int color,int light){
        out.addVertex(pose.last().pose(),(float)p.x(),(float)p.y(),(float)(p.z()+offset))
            .setColor(color).setUv((float)((1D+20D*u)/64D),(float)((41D-40D*v)/64D))
            .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose.last(),0,0,side);
    }
    private ShipSailRenderer(){}
}
