package org.slavicmyths.worldgen;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import org.slavicmyths.world.structures.SiteFootprint;
import org.slavicmyths.world.structures.TemplateSiteCatalog;

/** Exact old loop order and full-chunk clip bounds, including negative block coordinates. */
public final class SiteFootprintSmoke {
    private static List<Integer> coords(BoundingBox b) {
        return List.of(b.minX(),b.minY(),b.minZ(),b.maxX(),b.maxY(),b.maxZ());
    }

    public static void main(String[] args) {
        long checks = 0;
        Random r = new Random(772211L);
        for (int i=0;i<512;i++) {
            int x = r.nextInt(1024)-512, z = r.nextInt(1024)-512;
            int y = r.nextInt(128)-64;
            var box = new BoundingBox(x,y,z,x+r.nextInt(128),y+r.nextInt(96),z+r.nextInt(128));
            List<ChunkPos> expected = new ArrayList<>(), actual = new ArrayList<>();
            for (int cx=box.minX()>>4;cx<=box.maxX()>>4;cx++)
                for (int cz=box.minZ()>>4;cz<=box.maxZ()>>4;cz++) expected.add(new ChunkPos(cx,cz));
            SiteFootprint.appendChunks(box,actual);
            if (!expected.equals(actual)) throw new AssertionError("Chunk order");
            checks += actual.size();
            for (int step : new int[]{2,4}) {
                int firstY = y+r.nextInt(12);
                List<BoundingBox> clips = new ArrayList<>();
                SiteFootprint.appendClips(box,firstY,step,clips);
                int index = 0;
                for (ChunkPos cp : expected) {
                    for (int yy=firstY;yy<=box.maxY();yy+=step) {
                        var old = new BoundingBox(cp.x*16,yy,cp.z*16,cp.x*16+15,
                                Math.min(yy+step-1,box.maxY()),cp.z*16+15);
                        if (!coords(old).equals(coords(clips.get(index++))))
                            throw new AssertionError("Clip order or extent");
                        if (!coords(old).equals(coords(SiteFootprint.clip(cp,yy,Math.min(yy+step-1,box.maxY())))))
                            throw new AssertionError("Single clip");
                        checks += 2;
                    }
                }
                if (index != clips.size()) throw new AssertionError("Clip count");
            }
        }
        String[][] sites = {{"barracks","military/barracks"},{"swamp_hut","swamp/v097_abandoned_0"},
                {"abandoned_settlement","swamp/v097_cluster_0"},{"bog_causeway","swamp/v097_boardwalk_0"},
                {"flooded_shrine","swamp/v097_shrine_0"},{"fishing_camp","swamp/v097_fisher_0"},
                {"underwater_ruins","swamp/ruin_0"},{"swamp_watchtower","swamp/v097_watchtower_0"}};
        if (TemplateSiteCatalog.values().length != sites.length) throw new AssertionError("Site count");
        for (var pair : sites) {
            var spec = TemplateSiteCatalog.find(pair[0]);
            if (spec == null || !pair[1].equals(spec.templatePath())
                    || spec.requiresBiome() != !pair[0].equals("barracks")
                    || spec.swampPiece() != !pair[0].equals("barracks")
                    || spec.underwater() != pair[0].equals("underwater_ruins"))
                throw new AssertionError(pair[0]);
            if (!Files.isRegularFile(Path.of("src/main/resources/data/slavicmyths/structure",pair[1]+".nbt")))
                throw new AssertionError("Missing template " + pair[1]);
            checks += 5;
        }
        if (TemplateSiteCatalog.find("swamp_remnants") != null || TemplateSiteCatalog.find("unknown") != null)
            throw new AssertionError("Manual template availability changed");
        System.out.println("PASS footprint/template parity: " + checks + " assertions");
    }
}
