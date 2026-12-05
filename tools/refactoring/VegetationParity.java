package org.slavicmyths.refactoring;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.Random;
import org.slavicmyths.wood.TreeShape;
import org.slavicmyths.swamp.SwampTreeShape;
import org.slavicmyths.navya.NavyaTreePlan;
import org.slavicmyths.blackcinder.CinderTreePlan;

/** Compares ordered plan cells, axes, leaf distances, hanging foliage and caller RNG state. */
public final class VegetationParity {
    private static final MessageDigest DIGEST = digest();
    private static MessageDigest digest() {
        try {
            return MessageDigest.getInstance("SHA-256");
        } catch (java.security.NoSuchAlgorithmException e) {
            throw new AssertionError(e);
        }
    }
    private static void add(Object value) {
        DIGEST.update((String.valueOf(value) + "\n").getBytes(StandardCharsets.UTF_8));
    }
    private static void cell(String kind, int x, int y, int z, Object value) {
        add(kind + ":" + x + ":" + y + ":" + z + ":" + value);
    }
    private static void woodland(TreeShape s) {
        add(s.variant);
        s.logs.forEach((c,a)->cell("log",c.x,c.y,c.z,a));
        s.leaves.forEach((c,d)->cell("leaf",c.x,c.y,c.z,d));
        s.hanging.forEach(c->cell("hang",c.x,c.y,c.z,0));
    }
    public static void main(String[] args) {
        int cases = 0;
        for (long i = 0; i < 128; i++) {
            long seed = i % 2 == 0 ? i * 982451653L : -i * 341873128712L;
            for (String kind : new String[]{"linden","rowan","willow","pine","ice_pine",
                    "frost_willow","date_palm","tamarisk","baobab","marula"}) {
                add("wood/" + kind + "/" + seed);
                Random r = new Random(seed);
                woodland(new TreeShape(kind,r));
                add(r.nextLong());
                cases++;
            }
            add("giant/" + seed);
            Random r = new Random(seed);
            woodland(TreeShape.giantPine(r::nextInt));
            add(r.nextLong());
            cases++;
            for (String kind : new String[]{"willow","oak","pine","dead"}) {
                add("swamp/" + kind + "/" + seed);
                var s = new SwampTreeShape(kind,seed);
                add(s.kind);
                add(s.height);
                s.logs.forEach((c,a)->cell("log",c.x(),c.y(),c.z(),a));
                s.leaves.forEach((c,d)->cell("leaf",c.x(),c.y(),c.z(),d));
                s.hanging.forEach(c->cell("hang",c.x(),c.y(),c.z(),0));
                cases++;
            }
            for (int size=0;size<3;size++) {
                add("navya/" + size + "/" + seed);
                var s = new NavyaTreePlan(size,seed);
                s.logs.forEach((c,t)->cell("log",c.x(),c.y(),c.z(),t.axis()+":"+t.weathered()));
                s.foliage.forEach(c->cell("leaf",c.x(),c.y(),c.z(),0));
                cases++;
            }
            add("cinder/" + seed);
            var s = new CinderTreePlan(seed);
            s.logs.forEach((c,a)->cell("log",c.x(),c.y(),c.z(),a));
            s.leaves.forEach(c->cell("leaf",c.x(),c.y(),c.z(),0));
            cases++;
        }
        System.out.println(cases + " ordered tree plans: " + HexFormat.of().formatHex(DIGEST.digest()));
    }
}
