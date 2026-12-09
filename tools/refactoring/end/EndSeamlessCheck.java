package org.slavicmyths.world.dimensions.end;

import java.util.EnumMap;

public final class EndSeamlessCheck {
    private static long checks;
    private static void require(boolean value,String message) {checks++;if(!value) throw new AssertionError(message);}
    public static void main(String[] args) {
        long entryIslands=0,columns=0,nativeVoxels=0,customVoxels=0,eligible=0,custom=0;
        double worstGatewayDistance=0;
        for(long seed:new long[]{0,1,-1,42,987654321L,Long.MIN_VALUE,Long.MAX_VALUE}) {
            var kinds=new EnumMap<EndRegionLayout.Kind,Integer>(EndRegionLayout.Kind.class);
            var plans=new EndTerrainProfile[EndRegionLayout.ENTRY_SLOTS];
            for(int slot=0;slot<plans.length;slot++) {
                var r=EndRegionLayout.entryRegion(seed,slot);
                var p=EndTerrainPlans.create(r);plans[slot]=p;entryIslands++;
                require(p.equals(EndTerrainPlans.create(r)),"entry determinism");
                require(p.columnAt(r.centerX(),r.centerZ()).isPresent(),"entry center");
                kinds.merge(r.kind(),1,Integer::sum);
                for(int other=0;other<slot;other++) {
                    var q=plans[other].region();
                    require(Math.hypot(r.centerX()-q.centerX(),r.centerZ()-q.centerZ())>2*EndRegionLayout.ENTRY_BOUND,"separate ring ownership");
                }
                for(int x=r.centerX()-216;x<=r.centerX()+216;x+=4) for(int z=r.centerZ()-216;z<=r.centerZ()+216;z+=4) {
                    var c=p.columnAt(x,z).orElse(null);
                    if(c==null) {
                        require(!EndTerrainPlans.hasBiome(p,x,z),"empty footprint keeps native biome");
                        for(int y=0;y<128;y+=16) {
                            require(EndTerrainMerge.action(null,y)==EndTerrainMerge.Action.KEEP_NATIVE,"void preserves vanilla");
                            nativeVoxels++;
                        }
                        continue;
                    }
                    columns++;
                    require(!EndRegionLayout.protectedPoint(x,z),"central protection");
                    require(EndRegionLayout.customRegionAt(seed,x,z).orElseThrow().equals(r),"column owner");
                    require(EndRegionLayout.chunkRegion(seed,x&~15,z&~15).orElseThrow().equals(r),"chunk owner matches column");
                    require(EndTerrainPlans.hasBiome(p,x,z),"custom biome on footprint");
                    for(int y=0;y<128;y+=4) {
                        var action=EndTerrainMerge.action(c,y);
                        if(action==EndTerrainMerge.Action.KEEP_NATIVE) nativeVoxels++;
                        else customVoxels++;
                        if(y<c.bottomY()||y>EndTerrainMerge.highest(c))
                            require(action==EndTerrainMerge.Action.KEEP_NATIVE,"native above/below envelope");
                        if(c.solid(y)) require(action==EndTerrainMerge.Action.CUSTOM_SOLID,"solid overlay");
                        if(action==EndTerrainMerge.Action.CARVE_INTERIOR)
                            require(y>=c.bottomY()&&y<=c.topY()&&!c.solid(y),"only explicit cavity may carve");
                    }
                }
            }
            require(kinds.size()==8&&kinds.values().stream().allMatch(v->v==2),"two entries of every biome");
            for(int bearing=0;bearing<360;bearing++) {
                double a=Math.toRadians(bearing);
                int x=(int)Math.round(1024*Math.cos(a)),z=(int)Math.round(1024*Math.sin(a));
                int slot=Math.floorMod((int)Math.round(bearing*plans.length/360D),plans.length);
                var p=plans[slot];var r=p.region();
                double distance=Math.hypot(r.centerX()-x,r.centerZ()-z);
                boolean found=false;
                for(int step=0;step<=Math.ceil(distance);step+=2) {
                    double t=Math.min(1D,step/Math.max(1D,distance));
                    int sx=(int)Math.round(x+(r.centerX()-x)*t),sz=(int)Math.round(z+(r.centerZ()-z)*t);
                    if(p.columnAt(sx,sz).isPresent()) {
                        worstGatewayDistance=Math.max(worstGatewayDistance,Math.hypot(sx-x,sz-z));
                        found=true;break;
                    }
                }
                require(found&&worstGatewayDistance<=200D,"near nominal gateway");
            }
            for(int x=-768;x<=768;x+=32) for(int z=-768;z<=768;z+=32)
                if(EndRegionLayout.protectedPoint(x,z)) require(EndRegionLayout.customRegionAt(seed,x,z).isEmpty(),"central island untouched");
            for(int cx=-20;cx<=20;cx++) for(int cz=-20;cz<=20;cz++) {
                var r=EndRegionLayout.region(seed,cx,cz);
                if(Math.hypot(r.centerX(),r.centerZ())<EndRegionLayout.OUTER_CENTER_MIN) continue;
                eligible++;
                if(r.kind()!=EndRegionLayout.Kind.VANILLA) custom++;
            }
        }
        double density=custom/(double)eligible;
        require(density>0.77&&density<0.83,"outer custom cell frequency");
        require(nativeVoxels>0&&customVoxels>0,"merge coverage");
        System.out.printf("PASS checks=%d entryIslands=%d sampledColumns=%d keepNativeSamples=%d customSamples=%d worstNominalGatewayDistance=%.1f outerCustomCells=%.3f%n",checks,entryIslands,columns,nativeVoxels,customVoxels,worstGatewayDistance,density);
    }
}
