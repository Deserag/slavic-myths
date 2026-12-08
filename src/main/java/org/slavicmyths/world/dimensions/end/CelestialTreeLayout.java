package org.slavicmyths.world.dimensions.end;

import java.util.ArrayList;
import java.util.List;
import java.util.SplittableRandom;

/** Stateless tree geometry. Adjacent chunks independently see the same anchors and voxel masks. */
public final class CelestialTreeLayout {
    public static final int GRID=30;
    public static final int MAX_RADIUS=11;
    public enum Species { GIANT, WILLOW, SPIRE }
    public enum Part { NONE, LOG, BRANCH_X, BRANCH_Z, ROOT, LEAF, TENDRIL }
    public record Tree(int x,int y,int z,int height,int radius,Species species,long seed) {
        public Part partAt(int bx,int by,int bz) {
            int dx=bx-x,dz=bz-z,dy=by-y;
            int ax=Math.abs(dx),az=Math.abs(dz);
            if(ax>radius||az>radius||dy<0||dy>height+5) return Part.NONE;
            if(dy<=height && (species==Species.GIANT && dy<height/2 ? ax<=1&&az<=1 : dx==0&&dz==0))
                return Part.LOG;
            if(dy<=3 && ((az<=1&&ax<=5)||(ax<=1&&az<=5)) && dy<=Math.max(0,3-Math.max(ax,az)/2))
                return Part.ROOT;
            if(species!=Species.SPIRE && dy>=height-7 && dy<=height) {
                if(az==0&&ax<=radius-2&&(dy==height-7+ax/2 || ax>0&&ax%2==0&&dy==height-8+ax/2)) return Part.BRANCH_X;
                if(ax==0&&az<=radius-2&&(dy==height-7+az/2 || az>0&&az%2==0&&dy==height-8+az/2)) return Part.BRANCH_Z;
            }
            double d2=dx*dx+dz*dz;
            if(species==Species.SPIRE) {
                if(dy<height/3||dy>height+3) return Part.NONE;
                int layer=(dy-height/3)%4;
                double r=Math.max(1D,radius*(height+3D-dy)/(height+3D-height/3D)-(layer==3?1.5D:0D));
                return d2<=r*r?Part.LEAF:Part.NONE;
            }
            double h=(dy-height+1D)/(species==Species.GIANT?5D:3.5D);
            if(d2/(radius*(double)radius)+h*h<=1D) return Part.LEAF;
            if(species==Species.WILLOW && dy>=height-9 && dy<height-2 && d2>=radius*radius*0.57D && d2<=radius*radius*0.95D) {
                long hash=seed ^ (bx*341873128712L) ^ (bz*132897987541L);
                int length=2+Math.floorMod(hash,5);
                return dy>=height-3-length && Math.floorMod(hash>>>7,5)==0?Part.TENDRIL:Part.NONE;
            }
            return Part.NONE;
        }
    }

    public static List<Tree> forChunk(CelestialGroveProfile.Plan plan,int bx,int bz) {
        var trees=new ArrayList<Tree>();
        for(int gx=Math.floorDiv(bx-MAX_RADIUS-3,GRID);gx<=Math.floorDiv(bx+15+MAX_RADIUS+3,GRID);gx++) {
            for(int gz=Math.floorDiv(bz-MAX_RADIUS-3,GRID);gz<=Math.floorDiv(bz+15+MAX_RADIUS+3,GRID);gz++) {
                var t=anchor(plan,gx,gz);
                if(t!=null && t.x()+t.radius()>=bx && t.x()-t.radius()<=bx+15
                    && t.z()+t.radius()>=bz && t.z()-t.radius()<=bz+15) trees.add(t);
            }
        }
        return List.copyOf(trees);
    }
    public static Tree anchor(CelestialGroveProfile.Plan p,int gx,int gz) {
        long seed=p.region().localSeed(0x5EF7A92C3B18D4L) ^ (gx*341873128712L) ^ (gz*132897987541L);
        var r=new SplittableRandom(seed);
        int x=gx*GRID+GRID/2+r.nextInt(-3,4),z=gz*GRID+GRID/2+r.nextInt(-3,4);
        var col=p.columnAt(x,z).orElse(null);
        if(col==null) return null;
        int choice=r.nextInt(10);
        Species species=choice<3?Species.GIANT:choice<7?Species.WILLOW:Species.SPIRE;
        var result=createTree(x,col.topY()+1,z,species,r);
        int radius=result.radius();
        if(CelestialRootLayout.intersectsBridge(p,x,z,radius)) return null;
        if(!p.region().contains(x-radius,z-radius)||!p.region().contains(x+radius,z+radius)) return null;
        for(int[] d:new int[][]{{2,0},{-2,0},{0,2},{0,-2}}) {
            var c=p.columnAt(x+d[0],z+d[1]).orElse(null);
            if(c==null||Math.abs(c.topY()-col.topY())>2) return null;
        }
        return result;
    }

    public static Tree createTree(int x,int y,int z,Species species,SplittableRandom r) {
        int height=switch(species) {case GIANT->r.nextInt(18,31);case WILLOW->r.nextInt(12,21);case SPIRE->r.nextInt(10,19);};
        int radius=switch(species) {case GIANT->r.nextInt(9,12);case WILLOW->r.nextInt(7,10);case SPIRE->r.nextInt(4,7);};
        return new Tree(x,y,z,height,radius,species,r.nextLong());
    }
    private CelestialTreeLayout() {}
}
