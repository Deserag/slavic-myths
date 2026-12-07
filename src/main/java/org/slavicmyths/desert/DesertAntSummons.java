package org.slavicmyths.desert;
import org.slavicmyths.entity.boss.desert.AntMinionEntity;

import java.util.List;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;

/** Owns the lifecycle of weapon-bound ants without exposing minion entities to weapon execution. */
public final class DesertAntSummons {
    private static List<AntMinionEntity> owned(ServerPlayer player, int range) {
        return player.serverLevel().getEntitiesOfClass(AntMinionEntity.class,
                player.getBoundingBox().inflate(range), ant -> ant.playerBound()
                        && !ant.accessoryBound() && player.getUUID().equals(ant.ownerId()) && ant.isAlive());
    }

    public static boolean summon(ServerPlayer player, LivingEntity target, int range, int count) {
        for (var ant : owned(player, range)) ant.discard();
        int spawned = 0;
        for (int i = 0; i < count; i++) {
            double angle = i * Math.PI / 2;
            var position = player.position().add(Math.cos(angle) * 1.6, 0, Math.sin(angle) * 1.6);
            var ant = AntContent.WORKER.get().create(player.serverLevel());
            if (ant == null) continue;
            ant.setPos(position.x, position.y, position.z);
            if (!player.serverLevel().noCollision(ant)) continue;
            ant.bindPlayer(player, i);
            if (target != null) ant.command(target);
            if (player.serverLevel().addFreshEntity(ant)) spawned++;
        }
        return spawned > 0;
    }

    public static boolean command(ServerPlayer player, LivingEntity target, int range) {
        var ants = owned(player, range);
        if (ants.isEmpty()) return false;
        for (var ant : ants) {
            ant.command(target);
            ant.enrage();
        }
        return true;
    }

    private DesertAntSummons() {}
}
