package org.slavicmyths.entity.boss.end.academy;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.common.util.FakePlayer;

/** Pass a confirmed resident victory from LivingDeathEvent to its single loot callback. */
public final class AcademyVictory {
    private static final String WINNER = "slavicmyths:academy_loot_winner";

    private AcademyVictory() {}

    static boolean participant(ServerPlayer player, LivingEntity boss) {
        return !(player instanceof FakePlayer) && player.level() == boss.level()
                && player.isAlive() && !player.isCreative() && !player.isSpectator();
    }

    static void confirm(LivingEntity boss, ServerPlayer player) {
        boss.getPersistentData().putUUID(WINNER, player.getUUID());
    }

    public static boolean claim(LivingEntity boss, ServerPlayer player) {
        var site = switch (boss) {
            case Magister b -> b.siteId();
            case Mentor b -> b.siteId();
            case Bookworm b -> b.siteId();
            case DreamEater b -> b.siteId();
            case Archalchemist b -> b.siteId();
            case VoidArchitect b -> b.siteId();
            case PrimordialMor b -> b.siteId();
            default -> null;
        };
        // Standalone encounters have no site ledger and retain their existing reward rules.
        if (site == null) return true;
        var data = boss.getPersistentData();
        if (!data.hasUUID(WINNER) || !player.getUUID().equals(data.getUUID(WINNER))) return false;
        data.remove(WINNER);
        return true;
    }
}
