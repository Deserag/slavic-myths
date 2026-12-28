package org.slavicmyths.chud;

import java.util.*;

/** Stable primary cells and a sparse, independent secondary slot. No game runtime required. */
public final class ChudSitePolicy {
    public static final int REGION_CHUNKS=256;
    public static final int SECONDARY_ANCHOR=176;
    public static final int PRIMARY=0, SECONDARY=1;
    public record Site(int x,int z) {}

    /** Original primary placement is intentionally unchanged for existing saves. */
    public static List<Site> candidates(int chunkX,int chunkZ,int originalX,int originalZ) {
        int x=Math.floorDiv(chunkX,REGION_CHUNKS)*REGION_CHUNKS,z=Math.floorDiv(chunkZ,REGION_CHUNKS)*REGION_CHUNKS;
        var sites=new LinkedHashSet<Site>();sites.add(new Site(originalX,originalZ));
        for(int dx:new int[]{0,47,95})for(int dz:new int[]{0,47,95})sites.add(new Site(x+dx,z+dz));
        return List.copyOf(sites);
    }

    /** Legacy starts occupy offsets 0..95. Only the far diagonal quadrant can own a second root. */
    public static int slot(int chunkX,int chunkZ){
        return Math.floorMod(chunkX,REGION_CHUNKS)>=128&&Math.floorMod(chunkZ,REGION_CHUNKS)>=128?SECONDARY:PRIMARY;
    }
    private static long regionSeed(long seed,int x,int z,long salt){
        return seed^((long)x*341873128712L)^((long)z*132897987541L)^salt;
    }
    public static boolean secondaryEnabled(long seed,int regionX,int regionZ){
        return new Random(regionSeed(seed,regionX,regionZ,0x434855445345434FL)).nextInt(3)==0;
    }
    public static boolean secondaryCityFirst(long seed,int regionX,int regionZ){
        return new Random(regionSeed(seed,regionX,regionZ,0x4348554454595045L)).nextBoolean();
    }
    public static List<Site> slotCandidates(long seed,int chunkX,int chunkZ,int originalX,int originalZ){
        if(slot(chunkX,chunkZ)==PRIMARY)return candidates(chunkX,chunkZ,originalX,originalZ);
        int rx=Math.floorDiv(chunkX,REGION_CHUNKS),rz=Math.floorDiv(chunkZ,REGION_CHUNKS);
        if(!secondaryEnabled(seed,rx,rz))return List.of();
        int x=rx*REGION_CHUNKS,z=rz*REGION_CHUNKS;
        var sites=new LinkedHashSet<Site>();sites.add(new Site(x+SECONDARY_ANCHOR,z+SECONDARY_ANCHOR));
        for(int dx:new int[]{174,176,178})for(int dz:new int[]{174,176,178})sites.add(new Site(x+dx,z+dz));
        return List.copyOf(sites);
    }
    public static List<Site> regionCandidates(long seed,int chunkX,int chunkZ,int originalX,int originalZ){
        int x=Math.floorDiv(chunkX,REGION_CHUNKS)*REGION_CHUNKS,z=Math.floorDiv(chunkZ,REGION_CHUNKS)*REGION_CHUNKS;
        var sites=new ArrayList<>(candidates(x,z,originalX,originalZ));
        sites.addAll(slotCandidates(seed,x+SECONDARY_ANCHOR,z+SECONDARY_ANCHOR,originalX,originalZ));
        return List.copyOf(sites);
    }
    private ChudSitePolicy() {}
}
