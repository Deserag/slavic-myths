package org.slavicmyths.client;

import java.util.*;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.texture.OverlayTexture;

/** Solid voxel sculpture: a cell is 1/8 block. Only exposed faces are baked.
 * No per-cuboid outlines, no intersecting coplanar faces within a part.
 * The palette is the texture: each surface pixel is a shaded material, not a wireframe. */
final class AbyssLordMesh {
    static final int TEAL=0x327e83,DARK=0x184851,SKIN=0x678e83,BONE=0xb9b9a2,ALGAE=0x557c38,
        MOR=0x302339,RED=0xef263f,CORAL=0xa84362,CLOTH=0x246871,IRON=0x748e98,GOLD=0x9c9770,
        HOLE=0x121c25;
    private static final int[][] N={{-1,0,0},{1,0,0},{0,-1,0},{0,1,0},{0,0,-1},{0,0,1}};
    private static final int[][][] F={
        {{0,0,0},{0,0,1},{0,1,1},{0,1,0}},{{1,0,1},{1,0,0},{1,1,0},{1,1,1}},
        {{0,0,1},{0,0,0},{1,0,0},{1,0,1}},{{0,1,0},{0,1,1},{1,1,1},{1,1,0}},
        {{1,0,0},{0,0,0},{0,1,0},{1,1,0}},{{0,0,1},{1,0,1},{1,1,1},{0,1,1}}
    };
    record Cell(int x,int y,int z){Cell plus(int[] n){return new Cell(x+n[0],y+n[1],z+n[2]);}}
    record Face(Cell c,int dir,int color,boolean glow){}
    final List<Face> faces;
    private AbyssLordMesh(Map<Cell,Integer> cells){
        var result=new ArrayList<Face>();
        for(var e:cells.entrySet()){
            var c=e.getKey();int rgb=e.getValue();
            for(int i=0;i<6;i++)if(!cells.containsKey(c.plus(N[i])))result.add(new Face(c,i,shade(rgb,c,i),rgb==RED));
        }
        faces=List.copyOf(result);
    }
    private static int shade(int rgb,Cell c,int dir){
        if(rgb==RED)return rgb;
        int h=c.x*73856093^c.y*19349663^c.z*83492791;h^=h>>>13;
        float variation=.88F+Math.floorMod(h,25)*.01F;
        float f=variation*(dir==3?1.12F:dir==2?.70F:dir<2?.92F:1F);
        return (Math.min(255,(int)((rgb>>16&255)*f))<<16)|(Math.min(255,(int)((rgb>>8&255)*f))<<8)|Math.min(255,(int)((rgb&255)*f));
    }
    void render(PoseStack pose,VertexConsumer out,int light,float corruption){
        for(Face f:faces){
            int rgb=f.color;boolean glow=f.glow;
            // Phase tint is limited to already infected materials; skin remains legible.
            float r=(rgb>>16&255)/255F,g=(rgb>>8&255)/255F,b=(rgb&255)/255F;
            if(glow)r=Math.min(1,r+corruption*.12F);
            Cell c=f.c;int[] normal=N[f.dir];
            for(int[] p:F[f.dir]){
                out.addVertex(pose.last().pose(),c.x+p[0],c.y+p[1],c.z+p[2]).setColor(r,g,b,1)
                    .setUv(.5F,.5F).setOverlay(OverlayTexture.NO_OVERLAY).setLight(glow?15728880:light)
                    .setNormal(pose.last(),normal[0],normal[1],normal[2]);
            }
        }
    }
    static final class Builder{
        final Map<Cell,Integer> cells=new HashMap<>();
        Builder put(int x,int y,int z,int rgb){cells.put(new Cell(x,y,z),rgb);return this;}
        Builder cut(int x,int y,int z){cells.remove(new Cell(x,y,z));return this;}
        Builder box(int x0,int y0,int z0,int x1,int y1,int z1,int rgb){
            for(int x=x0;x<=x1;x++)for(int y=y0;y<=y1;y++)for(int z=z0;z<=z1;z++)put(x,y,z,rgb);return this;
        }
        Builder ellipsoid(double cx,double cy,double cz,double rx,double ry,double rz,int rgb){
            for(int x=(int)Math.floor(cx-rx);x<=cx+rx;x++)for(int y=(int)Math.floor(cy-ry);y<=cy+ry;y++)for(int z=(int)Math.floor(cz-rz);z<=cz+rz;z++){
                double dx=(x+.5-cx)/rx,dy=(y+.5-cy)/ry,dz=(z+.5-cz)/rz;
                if(dx*dx+dy*dy+dz*dz<=1)put(x,y,z,rgb);
            }return this;
        }
        Builder line(double x,double y,double z,double ex,double ey,double ez,double radius,int rgb){
            int steps=Math.max(1,(int)Math.ceil(Math.sqrt((ex-x)*(ex-x)+(ey-y)*(ey-y)+(ez-z)*(ez-z))*2));
            for(int i=0;i<=steps;i++){double t=i/(double)steps;ellipsoid(x+(ex-x)*t,y+(ey-y)*t,z+(ez-z)*t,radius,radius,radius,rgb);}return this;
        }
        Builder shell(int cx,int cy,int cz,int size){
            for(int i=-size;i<=size;i++){int height=size+1-Math.abs(i)/2;line(cx,cy,cz,cx+i,cy+height,cz+1,1.1,BONE);}
            return this;
        }
        Builder coral(int x,int y,int z,int h){
            line(x,y,z,x,y+h,z,.9,CORAL);
            line(x,y+h/3,z,x-3,y+h-1,z+1,.8,CORAL);
            line(x,y+h/2,z,x+3,y+h+1,z-1,.8,CORAL);return this;
        }
        AbyssLordMesh bake(){return new AbyssLordMesh(cells);}
    }
    static AbyssLordMesh torso(){
        var b=new Builder();
        // Broad chest and narrow waist: actual open ribs on the drowned side.
        b.ellipsoid(0,39,0,14,13,7.5,DARK);
        b.ellipsoid(0,29,0,9,7,5.5,TEAL);
        for(var c:List.copyOf(b.cells.keySet())){
            if(c.x<0){if(c.z>=2&&c.y>=31&&c.y<=45&&c.x>=-11&&c.x<=-2)b.cells.remove(c);else b.cells.put(c,SKIN);}
            else b.cells.put(c,MOR);
        }
        // Rib cavity opens through the visible front surface, not a painted hole.
        for(int i=0;i<5;i++){
            int y=32+i*3;
            b.line(-1,y,5,-10,y+1,4,1.2,BONE);
            b.line(-10,y+1,4,-12,y+2,1,1.1,BONE);
        }
        b.line(-1,30,4,-1,46,5,1.3,BONE);
        b.ellipsoid(8,41,3,7,10,5.5,MOR);
        for(int i=0;i<5;i++){int y=31+i*3;b.line(3+i%2,y,7,7+i%3,y+2,7,.65,RED);}
        b.ellipsoid(-13,46,0,7,4,7,DARK);b.ellipsoid(-13,48,1,6,2.5,6,IRON);
        b.shell(-13,47,5,4);b.coral(-17,49,-2,7);b.coral(9,49,-3,6);
        for(int i=0;i<7;i++)b.line(-18+i*2,47,5,-18+i*2,40-i%4,6,.7,ALGAE);
        b.ellipsoid(0,26,0,10,2.8,6,IRON);b.shell(-3,25,5,3);
        for(int i=0;i<7;i++){double a=i*.45;b.ellipsoid(-7+i*2,22+(int)(Math.abs(i-3)*.65),6,.7,1,.7,GOLD);}
        return b.bake();
    }
    static AbyssLordMesh head(){
        var b=new Builder();
        b.box(-5,0,-5,5,9,5,SKIN);
        b.box(0,0,-5,5,9,5,MOR);
        // Uneven missing cheek and dark eye sockets.
        for(int x=-5;x<=-2;x++)for(int y=1;y<=4;y++)for(int z=3;z<=5;z++)b.cut(x,y,z);
        b.box(-4,5,5,-2,6,5,HOLE);b.box(2,5,5,4,6,5,HOLE);
        b.box(-4,5,6,-3,5,6,RED);b.box(3,5,6,4,5,6,RED);
        b.box(-1,3,5,0,4,6,TEAL);b.box(-3,1,5,2,1,5,HOLE);
        b.box(-5,9,-5,5,10,5,IRON);
        for(int i=-5;i<=5;i+=2){int h=3+Math.abs(i)%3;b.box(i,10,4,i,10+h,5,BONE);b.box(i,10,-5,i,10+h,-4,IRON);}
        b.ellipsoid(0,11,5,1.4,1.8,1.1,RED);
        b.coral(-5,10,-3,4);b.coral(5,10,-3,5);
        // A substantial layered beard and side locks, not line markings.
        for(int i=-4;i<=4;i+=2){
            int length=5+Math.floorMod(i,3);
            b.line(i,2,5,i,-length,7,1.25,i>0?MOR:TEAL);
            b.line(i,-length,7,i+(i>0?1:-1),-length-2,6,.8,i>0?MOR:DARK);
        }
        return b.bake();
    }
    static AbyssLordMesh hair(int strand){
        var b=new Builder();int x=(strand-3)*2;
        b.line(0,0,0,x*.20,-6,-2,1.5,strand>=4?MOR:TEAL);
        b.line(x*.20,-6,-2,x*.35,-12,-4,1.1,strand>=4?MOR:DARK);
        b.line(x*.35,-12,-4,x*.45,-17,-5,.7,strand>=4?CORAL:ALGAE);
        return b.bake();
    }
    static AbyssLordMesh upperArm(){
        var b=new Builder();b.ellipsoid(0,-6,0,4.7,9,4.3,SKIN);
        b.ellipsoid(0,-2,0,5.1,3.2,5,IRON);b.shell(0,-1,4,3);
        b.line(-2,-4,3,-2,-12,3,1.1,ALGAE);return b.bake();
    }
    static AbyssLordMesh forearm(){
        var b=new Builder();b.ellipsoid(0,-5,0,3.5,7.5,3.4,SKIN);
        b.ellipsoid(0,-1,0,4,2,4,IRON);b.ellipsoid(0,-9,0,4,2,3.8,IRON);
        b.ellipsoid(0,-12,0,3.5,3.8,3.2,TEAL);
        for(int i=-2;i<=2;i++)b.box(i,-15,2,i,-10,3,SKIN);
        return b.bake();
    }
    static AbyssLordMesh trident(){
        var b=new Builder();b.box(-1,-30,-1,1,31,1,IRON);
        b.box(0,-30,1,0,31,1,DARK);
        for(int y=-25;y<25;y+=9){b.box(-2,y,-2,2,y+2,2,TEAL);b.line(-2,y+2,1,1,y+5,2,.75,ALGAE);}
        b.line(0,28,0,-7,34,0,1.7,IRON);b.line(0,28,0,7,34,0,1.7,IRON);
        for(int x:new int[]{-7,0,7}){b.box(x-1,33,-1,x+1,x==0?47:43,1,IRON);b.line(x,39,0,x,45+(x==0?5:0),0,.8,BONE);b.box(x,34,1,x,40,1,RED);}
        b.ellipsoid(0,32,1,2.3,3,1.7,RED);return b.bake();
    }
    static AbyssLordMesh skirt(int panel){
        var b=new Builder();int rgb=panel<4?CLOTH:MOR;
        // Tapered layered drapery, broad silhouette and jagged hem, all actual thickness.
        for(int y=0;y>=-24;y--){
            double t=-y/24D;int w=3+(int)(t*3),z=(int)(t*t*5);
            for(int x=-w;x<=w;x++){int hem=20+Math.floorMod(panel*7+x*3,5);if(-y>hem)continue;
                int color=panel<4?(x==-w||x==w?TEAL:rgb):(x==0&&y%6<3?CORAL:rgb);
                b.box(x,y,z,x,y,z+1,color);
            }
        }
        b.box(-4,-2,0,4,0,1,IRON);return b.bake();
    }
    static AbyssLordMesh lower(){
        var b=new Builder();b.ellipsoid(0,15,0,7,13,5,DARK);
        b.ellipsoid(0,8,-2,6,7,4,MOR);return b.bake();
    }
    static AbyssLordMesh tentacle(int segment){
        var b=new Builder();double r=Math.max(1.05,3.3-segment*.30);
        for(int y=-1;y<=5;y++)b.ellipsoid(0,y+.5,0,r,1.05,r,MOR);
        // Discrete raised suction cups and irregular glowing nodules on each segment.
        if(segment<7){
            int z=(int)Math.floor(r);
            b.ellipsoid(0,2,z,Math.max(1,r*.48),1.25,.95,CORAL);
            b.ellipsoid(0,2,z+.65,.7,.7,.55,HOLE);
            b.put((int)Math.floor(-r*.65),1,z-1,RED);
            b.put((int)Math.floor(r*.65),4,z-1,RED);
        }return b.bake();
    }
}
