package org.slavicmyths.world.dimensions.end;

import java.util.Optional;
import java.util.SplittableRandom;
import org.slavicmyths.world.terrain.DeterministicNoise;

/** Planning cells are indexing only, never a mask which clears vanilla terrain. */
public final class EndRegionLayout {
    public static final int CELL_SIZE=1024, EDGE_BUFFER=128;
    public static final int CENTRAL_PROTECTION=768;
    public static final int ENTRY_RADIUS=1120, ENTRY_SLOTS=16, ENTRY_BOUND=216, ENTRY_MAX_ISLAND_RADIUS=200;
    // Keep entire ordinary archipelagos clear of the entry ring (maximum footprint 384).
    public static final int OUTER_CENTER_MIN=1750;
    private static final long REGION_SALT=0x6E144F94B23D1C75L;
    public enum Kind { VANILLA,SILENT_ISLANDS,OBSIDIAN_RIDGES,FORGOTTEN_LANDS,STAR_WASTELAND,CELESTIAL_GROVE,CELESTIAL_LAKES,CRIMSON_ARCHIPELAGO,DEEP_ISLANDS }
    private static final Kind[] CUSTOM={Kind.SILENT_ISLANDS,Kind.OBSIDIAN_RIDGES,Kind.FORGOTTEN_LANDS,Kind.STAR_WASTELAND,Kind.CELESTIAL_GROVE,Kind.CELESTIAL_LAKES,Kind.CRIMSON_ARCHIPELAGO,Kind.DEEP_ISLANDS};

    public record Region(long seed,int cellX,int cellZ,Kind kind,int entrySlot) {
        public Region(long seed,int cellX,int cellZ,Kind kind) {this(seed,cellX,cellZ,kind,-1);}
        public boolean entry() {return entrySlot>=0;}
        public int centerX() {return entry()?anchorX(entrySlot):cellX*CELL_SIZE+CELL_SIZE/2;}
        public int centerZ() {return entry()?anchorZ(entrySlot):cellZ*CELL_SIZE+CELL_SIZE/2;}
        public boolean contains(int x,int z) {
            if(protectedPoint(x,z)) return false;
            if(entry()) {
                long dx=(long)x-centerX(),dz=(long)z-centerZ();
                return dx*dx+dz*dz<=(long)ENTRY_BOUND*ENTRY_BOUND;
            }
            return Math.floorDiv(x,CELL_SIZE)==cellX&&Math.floorDiv(z,CELL_SIZE)==cellZ
                &&Math.floorMod(x,CELL_SIZE)>=EDGE_BUFFER&&Math.floorMod(x,CELL_SIZE)<CELL_SIZE-EDGE_BUFFER
                &&Math.floorMod(z,CELL_SIZE)>=EDGE_BUFFER&&Math.floorMod(z,CELL_SIZE)<CELL_SIZE-EDGE_BUFFER;
        }
        public long localSeed(long salt) {
            return seed^(cellX*341873128712L)^(cellZ*132897987541L)^salt^(entry()?0x3E971F2D04A5C6B9L*(entrySlot+1):0L);
        }
    }
    public static boolean protectedPoint(int x,int z) {
        return Math.hypot((double)x,(double)z)<=CENTRAL_PROTECTION;
    }
    public static int anchorX(int slot) {return (int)Math.round(ENTRY_RADIUS*Math.cos(2*Math.PI*slot/ENTRY_SLOTS));}
    public static int anchorZ(int slot) {return (int)Math.round(ENTRY_RADIUS*Math.sin(2*Math.PI*slot/ENTRY_SLOTS));}
    public static Region entryRegion(long seed,int slot) {
        if(slot<0||slot>=ENTRY_SLOTS) throw new IllegalArgumentException("Invalid entry slot");
        int shift=(int)Math.floorMod(seed^(seed>>>32),CUSTOM.length);
        return new Region(seed,Math.floorDiv(anchorX(slot),CELL_SIZE),Math.floorDiv(anchorZ(slot),CELL_SIZE),CUSTOM[(slot+shift)%CUSTOM.length],slot);
    }
    public static Kind reservedKind(long seed,int cx,int cz) {
        double x=(double)cx*CELL_SIZE+CELL_SIZE/2D,z=(double)cz*CELL_SIZE+CELL_SIZE/2D;
        if(Math.hypot(x,z)<OUTER_CENTER_MIN) return Kind.VANILLA;
        double sample=(DeterministicNoise.sample(seed^REGION_SALT,cx,cz,1)+1D)*0.5D;
        // Eight equally likely custom kinds (80% of eligible cells); retain native-only cells.
        int index=(int)(sample*10D);
        return index>=0&&index<CUSTOM.length?CUSTOM[index]:Kind.VANILLA;
    }
    public static Region region(long seed,int cx,int cz) {return new Region(seed,cx,cz,reservedKind(seed,cx,cz));}
    public static Optional<Region> customRegionAt(long seed,int x,int z) {
        double radial=Math.hypot((double)x,(double)z);
        if(radial<=CENTRAL_PROTECTION) return Optional.empty();
        if(Math.abs(radial-ENTRY_RADIUS)<=ENTRY_BOUND) {
            int slot=Math.floorMod((int)Math.round(Math.atan2(z,x)*ENTRY_SLOTS/(2*Math.PI)),ENTRY_SLOTS);
            var entry=entryRegion(seed,slot);
            if(entry.contains(x,z)) return Optional.of(entry);
        }
        var r=region(seed,Math.floorDiv(x,CELL_SIZE),Math.floorDiv(z,CELL_SIZE));
        return r.kind()!=Kind.VANILLA&&r.contains(x,z)?Optional.of(r):Optional.empty();
    }
    /** Chunk center is within 12 blocks of any column; entry bounds include this margin. */
    public static Optional<Region> chunkRegion(long seed,int x,int z) {return customRegionAt(seed,x+8,z+8);}
    public static SplittableRandom random(Region region,long salt) {return new SplittableRandom(region.localSeed(salt));}
    private EndRegionLayout() {}
}
