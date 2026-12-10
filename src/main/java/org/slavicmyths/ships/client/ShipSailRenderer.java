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
        if(cursed && ShipSailRigGeometry.isFrigate(config.structure())){
            // Four large, continuous square sails instead of short narrow strips.
            // Their edges use the actual horizontal yards at Y=21 and Y=39.
            var plan=config.structure();
            for(int i=0;i<plan.mastPositions().size();i++){
                boolean central=i==1||i==2;
                int tier=plan.sailTiers().get(i);
                double z=plan.mastPositions().get(i);
                double span=(central?8D:6D)+tier-1D;
                var panel=new ShipSailRigGeometry.Panel(i,tier,z,22D,39D,span);
                pose.pushPose();pose.translate(0,0,z);
                cursedSurface(panel,i==1,pose,buffers,light,phase,pressure);
                if(central && tier==3){
                    var top=new ShipSailRigGeometry.Panel(i,tier,z,40D,45D,span-3D);
                    cursedSurface(top,false,pose,buffers,light,phase,pressure);
                }
                pose.popPose();
            }
            return;
        }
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
    private static final String[] SKULL={
        "    ######    ",
        "   ########   ",
        "  ##########  ",
        "  ##  ##  ##  ",
        "  ##  ##  ##  ",
        "   ###  ###   ",
        "    ######    ",
        "    # # ##    ",
        "              ",
        " ##        ## ",
        "  ###    ###  ",
        "    ######    ",
        "  ###    ###  ",
        " ##        ## "
    };
    private static void cursedSurface(ShipSailRigGeometry.Panel panel,boolean emblem,PoseStack pose,
            MultiBufferSource buffers,int light,double phase,double pressure){
        var out=clothBuffer(Sheets.BANNER_BASE,buffers);
        final int columns=24,rows=24;
        for(int row=0;row<rows;row++)for(int col=0;col<columns;col++){
            int top=rows-1-row;
            int edge=Math.min(col,columns-1-col);
            int hash=Math.floorMod(col*17+row*13+panel.mast()*11,11);
            // Bottom shreds remain attached above; asymmetric perforations outside the emblem.
            if(row<((col*7+panel.mast()*3)%5)
                    || (edge<=1 && row<11 && hash<6)
                    || (col>=2&&col<=3&&row>=13&&row<=16)
                    || (col>=20&&col<=21&&row>=8&&row<=12))continue;
            boolean skull=emblem&&top>=4&&top<18&&col>=5&&col<19
                    &&SKULL[top-4].charAt(col-5)=='#';
            int rgb=(skull?DyeColor.LIGHT_GRAY:hash==0?DyeColor.BLACK:hash<=2?DyeColor.CYAN:DyeColor.GRAY).getTextureDiffuseColor();
            double u0=col/(double)columns,u1=(col+1D)/columns,v0=row/(double)rows,v1=(row+1D)/rows;
            var a=ShipSailPresentationGeometry.point(panel,0,u0,v0,phase,pressure,false);
            var b=ShipSailPresentationGeometry.point(panel,0,u1,v0,phase,pressure,false);
            var c=ShipSailPresentationGeometry.point(panel,0,u1,v1,phase,pressure,false);
            var d=ShipSailPresentationGeometry.point(panel,0,u0,v1,phase,pressure,false);
            for(int side:new int[]{-1,1}){
                double offset=side*.002D;
                if(side>0){vertex(out,pose,a,u0,v0,offset,side,rgb,light);vertex(out,pose,b,u1,v0,offset,side,rgb,light);vertex(out,pose,c,u1,v1,offset,side,rgb,light);vertex(out,pose,d,u0,v1,offset,side,rgb,light);}
                else{vertex(out,pose,d,u0,v1,offset,side,rgb,light);vertex(out,pose,c,u1,v1,offset,side,rgb,light);vertex(out,pose,b,u1,v0,offset,side,rgb,light);vertex(out,pose,a,u0,v0,offset,side,rgb,light);}
            }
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
