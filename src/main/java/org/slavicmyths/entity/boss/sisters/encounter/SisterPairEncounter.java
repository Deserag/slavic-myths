package org.slavicmyths.entity.boss.sisters.encounter;

import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import org.slavicmyths.entity.boss.sisters.SisterBoss;
import org.slavicmyths.sisters.SistersContent;

/** Paired spawn transaction; original placement, linking and rollback order. */
public final class SisterPairEncounter {
    private SisterPairEncounter(){}
    public static boolean spawnPair(ServerLevel world,BlockPos anchor) {
        if (!world.hasChunkAt(anchor) || !world.hasChunkAt(anchor.offset(3,0,0))) return false;
        SisterBoss g = SistersContent.GNETEYA.get().create(world);
        SisterBoss t = SistersContent.TRYASEYA.get().create(world);
        if (g == null || t == null) return false;
        g.setPos(anchor.getX()+.5,anchor.getY()+1,anchor.getZ()+.5);
        t.setPos(anchor.getX()+3.5,anchor.getY()+1,anchor.getZ()+.5);
        if (!world.noCollision(g) || !world.noCollision(t)) return false;
        UUID encounter = UUID.randomUUID();
        g.link(encounter,t.getUUID());
        t.link(encounter,g.getUUID());
        if (!world.addFreshEntity(g)) return false;
        if (!world.addFreshEntity(t)) { g.discard(); return false; }
        return true;
    }
}
