package org.slavicmyths.world.regions.deadbog;

import java.util.*;
import org.slavicmyths.world.vegetation.LeafConnectivity;

/** Deterministic voxel geometry only: no world, registry, entity or chunk access. */
public final class DeadBogTreePlan {
    public enum Kind { DEAD, WILLOW, ANCIENT, FALLEN }
    public record Cell(int x, int y, int z) {
        Cell offset(int dx, int dy, int dz) { return new Cell(x + dx, y + dy, z + dz); }
    }
    private static final int[][] NEIGHBORS = {{1,0,0},{-1,0,0},{0,1,0},{0,-1,0},{0,0,1},{0,0,-1}};
    private static final int[][] DIRECTIONS = {{1,0},{-1,0},{0,1},{0,-1},{1,1},{-1,1},{1,-1},{-1,-1}};
    public static final int MAX_CELLS = 4800;
    public final Kind kind;
    public final int height;
    /** Axis ordinal X=0, Y=1, Z=2. */
    public final Map<Cell,Integer> logs = new LinkedHashMap<>();
    public final Map<Cell,Integer> leaves = new LinkedHashMap<>();
    public final Set<Cell> roots = new LinkedHashSet<>();

    public DeadBogTreePlan(Kind kind, long seed) {
        this.kind = kind;
        Random r = new Random(seed);
        height = switch (kind) {
            case DEAD -> 4 + r.nextInt(5);
            case WILLOW -> 8 + r.nextInt(8);
            case ANCIENT -> 18 + r.nextInt(13);
            case FALLEN -> 5 + r.nextInt(8);
        };
        if (kind == Kind.FALLEN) {
            int[] d = DIRECTIONS[r.nextInt(4)];
            for (int i = 0; i < height; i++)
                logs.put(new Cell(i*d[0], 0, i*d[1]), d[0] != 0 ? 0 : 2);
            return;
        }
        int crown = kind == Kind.DEAD ? height - 1 : height - 2;
        int x = 0, z = 0, dx = r.nextBoolean() ? 1 : -1, dz = r.nextBoolean() ? 1 : -1;
        List<Cell> spine = new ArrayList<>();
        for (int y = 0; y <= crown; y++) {
            logs.put(new Cell(x,y,z), 1);
            if (y > 2 && y < crown && y % (kind == Kind.ANCIENT ? 5 : 3) == 0) {
                if (r.nextBoolean()) { x += dx; logs.put(new Cell(x,y,z), 0); }
                else { z += dz; logs.put(new Cell(x,y,z), 2); }
            }
            spine.add(new Cell(x,y,z));
            int width = kind == Kind.ANCIENT && y < height * .62 ? 1 : 0;
            if (width > 0) {
                for (int ax = -1; ax <= 1; ax++) for (int az = -1; az <= 1; az++)
                    if (Math.abs(ax)+Math.abs(az) <= (y < 6 ? 2 : 1))
                        logs.putIfAbsent(new Cell(x+ax,y,z+az), 1);
            }
        }
        int rootCount = kind == Kind.ANCIENT ? 8 : 4;
        for (int i = 0; i < rootCount; i++) {
            int[] d = DIRECTIONS[i];
            int length = kind == Kind.ANCIENT ? 4+r.nextInt(4) : 2+r.nextInt(3);
            int rx = 0, rz = 0;
            for (int step = 0; step < length; step++) {
                if (d[0] != 0) { rx += d[0]; root(new Cell(rx,0,rz), 0); }
                if (d[1] != 0) { rz += d[1]; root(new Cell(rx,0,rz), 2); }
                if (step > 0 && step % 2 == 0) root(new Cell(rx,-1,rz), 1);
            }
        }
        int branches = kind == Kind.ANCIENT ? 8 : 4;
        for (int i = 0; i < branches; i++) {
            int startY = Math.max(2, crown - 2 - r.nextInt(kind == Kind.ANCIENT ? 7 : 3));
            Cell p = spine.get(startY);
            int[] d = DIRECTIONS[i];
            int length = kind == Kind.ANCIENT ? 5+r.nextInt(4) : 2+r.nextInt(3);
            for (int step = 0; step < length; step++) {
                if (d[0] != 0) { p = p.offset(d[0],0,0); logs.putIfAbsent(p,0); }
                if (d[1] != 0) { p = p.offset(0,0,d[1]); logs.putIfAbsent(p,2); }
                if (p.y < crown && (step % 2 == 0 || step == length-1)) {
                    p = p.offset(0,1,0); logs.putIfAbsent(p,1);
                }
            }
            if (kind != Kind.DEAD) cloud(p, kind == Kind.ANCIENT ? 4 : 3, 1, r);
        }
        if (kind != Kind.DEAD) {
            cloud(spine.get(crown), kind == Kind.ANCIENT ? 4 : 3, 1, r);
            leaves.keySet().removeAll(logs.keySet());
            LeafConnectivity.retainSupported(logs.keySet(), leaves, NEIGHBORS, Cell::offset);
        }
        if (logs.size() + leaves.size() > MAX_CELLS) throw new IllegalStateException("Dead Bog tree cell budget");
    }

    private void root(Cell c, int axis) { roots.add(c); logs.putIfAbsent(c, axis); }
    private void cloud(Cell p, int radius, int ry, Random r) {
        for (int x=-radius; x<=radius; x++) for (int y=-ry; y<=ry; y++) for (int z=-radius; z<=radius; z++)
            if (x*x+z*z <= radius*radius+1 && p.y+y < height && r.nextInt(12) != 0)
                leaves.put(p.offset(x,y,z),7);
    }
}
