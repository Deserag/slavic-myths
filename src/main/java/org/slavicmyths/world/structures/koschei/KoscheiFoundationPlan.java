package org.slavicmyths.world.structures.koschei;

/** Four independent local cut/fill footprints. Pure geometry, no block access. */
public final class KoscheiFoundationPlan {
    public static final int MARGIN=8, MAX_DELTA=12, MAX_COVER=8, MAX_WATER=2;
    public static final int RADIUS=KoscheiCastlePlan.TOWER_CENTER+18+MARGIN;
    public static final int MAX_CHANGES=220_000;

    /** Distance from the closest chamfered tower base, not from a rectangular whole-castle plot. */
    public static int distance(int x,int z){
        int a=Math.abs(Math.abs(x)-KoscheiCastlePlan.TOWER_CENTER);
        int b=Math.abs(Math.abs(z)-KoscheiCastlePlan.TOWER_CENTER);
        int tower=Math.max(0,Math.max(Math.max(a-16,b-16),(a+b-28+1)/2));
        int outward=Math.abs(z)-KoscheiCastlePlan.TOWER_CENTER;
        int entry=Math.max(0,Math.max(a-4,Math.max(14-outward,outward-18)));
        return Math.min(tower,entry);
    }

    /** At the outer margin, preserve original terrain; under a tower, match the foundation plane. */
    public static int target(int ground,int base,int distance){
        if(distance<0)throw new IllegalArgumentException("Negative distance");
        if(distance>=MARGIN)return ground;
        int delta=base-ground;
        if(Math.abs(delta)>MAX_DELTA)throw new IllegalArgumentException("Terrain height difference exceeds budget");
        return ground+delta*(MARGIN-distance)/MARGIN;
    }
    private KoscheiFoundationPlan(){}
}
