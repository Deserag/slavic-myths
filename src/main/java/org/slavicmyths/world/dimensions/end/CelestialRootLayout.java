package org.slavicmyths.world.dimensions.end;

import java.util.ArrayList;
import java.util.List;

/** Region-local natural root spans, with bounded gaps and one-block walking steps. */
public final class CelestialRootLayout {
    public record Step(int x,int y,int z) {}
    public record Bridge(boolean alongX,List<Step> steps) {
        public Bridge { steps=List.copyOf(steps); }
    }

    public static List<Bridge> bridges(CelestialGroveProfile.Plan plan) {
        var result=new ArrayList<Bridge>();
        var main=plan.islands().getFirst();
        for(int i=1;i<plan.islands().size()&&result.size()<2;i++) {
            var other=plan.islands().get(i);
            var line=new ArrayList<Step>();
            int x=main.x(),z=main.z(),dx=Math.abs(other.x()-x),dz=Math.abs(other.z()-z);
            int sx=Integer.signum(other.x()-x),sz=Integer.signum(other.z()-z);
            int ix=0,iz=0;
            line.add(new Step(x,0,z));
            while(ix<dx||iz<dz) {
                if(iz==dz||ix<dx&&(2L*ix+1)*dz<=(2L*iz+1)*dx) {x+=sx;ix++;}
                else {z+=sz;iz++;}
                line.add(new Step(x,0,z));
            }
            int a=0;
            while(a+1<line.size()&&column(plan,line.get(a+1))!=null) a++;
            int b=line.size()-1;
            while(b>0&&column(plan,line.get(b-1))!=null) b--;
            if(b-a<12||b-a>130||a<4||b+4>=line.size()) continue;
            boolean clear=true;
            for(int j=a+1;j<b;j++) if(column(plan,line.get(j))!=null) {clear=false;break;}
            if(!clear) continue;
            a-=3;b+=3;
            int y0=column(plan,line.get(a)).topY()+1,y1=column(plan,line.get(b)).topY()+1;
            if(Math.abs(y0-y1)>Math.min(38,(b-a)/2)) continue;
            var steps=new ArrayList<Step>();
            int prev=y0;
            for(int j=a;j<=b;j++) {
                double t=(j-a)/(double)(b-a);
                int y=(int)Math.round(y0+(y1-y0)*t-5D*4D*t*(1D-t));
                var p=line.get(j);
                var land=column(plan,p);
                if(land!=null) y=Math.max(y,land.topY()+1);
                if(Math.abs(y-prev)>1||!plan.region().contains(p.x()-1,p.z()-1)||!plan.region().contains(p.x()+1,p.z()+1)) {clear=false;break;}
                steps.add(new Step(p.x(),y,p.z()));prev=y;
            }
            if(clear) result.add(new Bridge(dx>=dz,steps));
        }
        return List.copyOf(result);
    }

    /** Keep full crown footprints away from bridge decks and their approaches. */
    public static boolean intersectsBridge(CelestialGroveProfile.Plan plan,int x,int z,int radius) {
        for(var bridge:plan.bridges()) {
            for(var step:bridge.steps()) {
                if(Math.abs((long)x-step.x())<=radius+2L&&Math.abs((long)z-step.z())<=radius+2L) return true;
            }
        }
        return false;
    }

    private static CelestialGroveProfile.Column column(CelestialGroveProfile.Plan plan,Step p) {
        return plan.columnAt(p.x(),p.z()).orElse(null);
    }

    public static int rootLength(long seed,int x,int z) {
        int gx=Math.floorDiv(x,13),gz=Math.floorDiv(z,13);
        long hash=seed ^ (gx*341873128712L) ^ (gz*132897987541L);
        hash=(hash^(hash>>>30))*0xbf58476d1ce4e5b9L;
        hash=(hash^(hash>>>27))*0x94d049bb133111ebL;
        hash^=hash>>>31;
        if(Math.floorMod(hash,4)!=0) return 0;
        int dx=Math.abs(Math.floorMod(x,13)-6),dz=Math.abs(Math.floorMod(z,13)-6);
        if(dx>1||dz>1) return 0;
        return Math.max(0,9+Math.floorMod(hash>>>8,13)-5*(dx+dz));
    }
    private CelestialRootLayout() {}
}
