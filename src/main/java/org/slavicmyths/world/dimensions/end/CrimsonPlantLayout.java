package org.slavicmyths.world.dimensions.end;

import java.util.ArrayList;
import java.util.List;
import org.slavicmyths.world.terrain.DeterministicNoise;

/** One jittered anchor per 28x28 grid cell. Pure geometry; chunk writes are separate. */
public final class CrimsonPlantLayout {
    public static final int GRID=28, MAX_RADIUS=8;
    private static final long SALT=0x6B48DFA130C927E5L;
    public enum Kind { BLOOM, CORAL }
    public enum Part { STEM, PETAL, HEART, CORAL }
    public record Plant(int x,int y,int z,int height,int radius,Kind kind,int rotation) {
        public Part partAt(int bx,int by,int bz) {
            int dx=bx-x,dz=bz-z,dy=by-y;
            if(dy<0||dy>height+3||Math.abs(dx)>radius||Math.abs(dz)>radius) return null;
            if(kind==Kind.BLOOM) {
                if(dy<=height && Math.abs(dx)<=1 && Math.abs(dz)<=1) return Part.STEM;
                double r=Math.hypot(dx,dz);
                if(r<=2&&dy==height+1) return Part.HEART;
                double angle=Math.atan2(dz,dx)+rotation*Math.PI/2;
                double edge=radius*(0.78+0.22*Math.cos(5*angle));
                if(r>edge||r<1.6) return null;
                int petalY=height+(int)Math.round(2*r/radius);
                if(dy==petalY||dy==petalY-1) return Part.PETAL;
                return null;
            }
            if(dx==0&&dz==0&&dy<=height) return Part.CORAL;
            int a=rotation%2==0?dx:dz,b=rotation%2==0?dz:dx;
            int branch=Math.abs(a);
            if(b==0&&branch>=1&&branch<=radius-1 && dy>=height/3+branch/2 && dy<=height/3+branch/2+2) return Part.CORAL;
            if(a==0&&Math.abs(b)>=1&&Math.abs(b)<=radius-2 && dy>=height/2+Math.abs(b)/2&&dy<=height/2+Math.abs(b)/2+1) return Part.CORAL;
            if(b==0&&branch==radius-1&&dy>=height/3+branch/2&&dy<=height-1) return Part.CORAL;
            return null;
        }
    }
    public static Plant anchor(CrimsonArchipelagoProfile.Plan plan,int gx,int gz) {
        long seed=plan.region().seed()^SALT;
        int x=gx*GRID+GRID/2+(int)Math.round(3*DeterministicNoise.sample(seed,gx,gz,1));
        int z=gz*GRID+GRID/2+(int)Math.round(3*DeterministicNoise.sample(seed+1,gx,gz,1));
        var col=plan.columnAt(x,z).orElse(null);
        if(col==null) return null;
        double n=DeterministicNoise.sample(seed+2,gx,gz,1);
        if(n< -0.5D) return null;
        Kind kind=n>0.05D?Kind.BLOOM:Kind.CORAL;
        int radius=kind==Kind.BLOOM?6+Math.floorMod(gx+gz,3):3+Math.floorMod(gx+gz,3);
        int height=kind==Kind.BLOOM?12+Math.floorMod(gx*3+gz,9):6+Math.floorMod(gx+gz*3,5);
        // Keep the entire footprint within solid island territory and the central stem above ground.
        for(int dx=-radius;dx<=radius;dx++) for(int dz=-radius;dz<=radius;dz++) {
            var c=plan.columnAt(x+dx,z+dz).orElse(null);
            if(c==null || Math.abs(c.topY()-col.topY())>6) return null;
            if(Math.abs(dx)<=1&&Math.abs(dz)<=1 && c.topY()<col.topY()-1) return null;
        }
        return new Plant(x,col.topY()+1,z,height,radius,kind,Math.floorMod(gx-gz,4));
    }
    public static List<Plant> forChunk(CrimsonArchipelagoProfile.Plan plan,int x,int z) {
        var plants=new ArrayList<Plant>();
        for(int gx=Math.floorDiv(x-MAX_RADIUS,GRID);gx<=Math.floorDiv(x+15+MAX_RADIUS,GRID);gx++)
            for(int gz=Math.floorDiv(z-MAX_RADIUS,GRID);gz<=Math.floorDiv(z+15+MAX_RADIUS,GRID);gz++) {
                var p=anchor(plan,gx,gz);
                if(p!=null&&p.x()+p.radius()>=x&&p.x()-p.radius()<=x+15&&p.z()+p.radius()>=z&&p.z()-p.radius()<=z+15) plants.add(p);
            }
        return List.copyOf(plants);
    }
    private CrimsonPlantLayout() {}
}
