package org.slavicmyths.entity.boss.shared;

import java.util.ArrayList;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import org.slavicmyths.combat.CombatTargeting;
import org.slavicmyths.entity.boss.savanna.Polkan;
import org.slavicmyths.entity.boss.targeting.BossThreat;

/** Server-side, saved per existing boss. Never spawns or replaces an entity. */
@EventBusSubscriber(modid = "slavicmyths")
public final class RegionalBossRecovery {
    private static final String KEY = "slavicmyths:boss_attempt";
    private static final TagKey<EntityType<?>> TYPES = TagKey.create(Registries.ENTITY_TYPE,
        ResourceLocation.fromNamespaceAndPath("slavicmyths", "regional_boss_recovery"));
    private static final double RADIUS_SQUARED = 96 * 96;
    private static final Map<Mob, BossAttempt> ATTEMPTS = new WeakHashMap<>();

    private RegionalBossRecovery() {}

    private static boolean eligible(ServerPlayer player) {
        return !player.isCreative() && !player.isSpectator() && !(player instanceof FakePlayer);
    }

    private static ServerPlayer player(Entity entity) {
        if (entity instanceof ServerPlayer player) return player;
        if (entity instanceof LivingEntity living && entity.level() instanceof ServerLevel level) {
            var id = CombatTargeting.affiliation(living);
            if (id != null) return level.getServer().getPlayerList().getPlayer(id);
        }
        return null;
    }

    private static Mob boss(Entity entity) {
        if (entity instanceof LivingEntity living) entity = Polkan.encounterLeader(living);
        return entity instanceof Mob mob && mob.isAlive() && !mob.level().isClientSide
            && mob.getType().is(TYPES) ? mob : null;
    }

    // Trial actors must never be healed after an accepted victory or outside their active trial.
    private static boolean active(Mob boss) {
        if (boss instanceof org.slavicmyths.entity.boss.guardians.GuardianEntity guardian) return guardian.fighting();
        if (boss instanceof org.slavicmyths.entity.boss.winter.icequeen.IceQueen queen) return queen.active();
        if (boss instanceof org.slavicmyths.entity.boss.winter.morozko.Morozko frost) return frost.fighting();
        if (boss instanceof org.slavicmyths.entity.boss.winter.karachun.Karachun night) return night.fighting();
        if (boss instanceof org.slavicmyths.entity.boss.badlands.kingdom.CopperMistress mistress) return mistress.fighting();
        if (boss instanceof org.slavicmyths.entity.boss.end.lighthouse.LighthouseGuardian guardian) return guardian.fighting();
        return true;
    }

    public static boolean hasAttempt(Mob boss) { return boss.getPersistentData().contains(KEY); }

    public static void join(Mob boss, LivingEntity attacker) {
        var participant = player(attacker);
        if (boss(boss) != boss || !active(boss) || participant == null || !eligible(participant)
            || participant.level() != boss.level() || boss.distanceToSqr(participant) > RADIUS_SQUARED) return;
        var attempt = ATTEMPTS.computeIfAbsent(boss, RegionalBossRecovery::read);
        attempt.join(participant.getUUID());
        write(boss, attempt);
    }

    @SubscribeEvent
    public static void damage(LivingDamageEvent.Pre event) {
        if (event.getNewDamage() <= 0 || event.getEntity().level().isClientSide) return;
        var victimBoss = boss(event.getEntity());
        if (victimBoss != null && event.getSource().getEntity() instanceof LivingEntity attacker) join(victimBoss, attacker);
        var attackingBoss = boss(event.getSource().getEntity());
        if (attackingBoss != null) join(attackingBoss, event.getEntity());
    }

    @SubscribeEvent
    public static void tick(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof Mob mob) || !(mob.level() instanceof ServerLevel)
            || mob.tickCount % 10 != 0 || boss(mob) != mob) return;
        if (!active(mob)) return;
        if (mob.getTarget() != null && mob.getTarget().isAlive()) join(mob, mob.getTarget());
        if (mob.getPersistentData().contains(KEY)) ATTEMPTS.computeIfAbsent(mob, RegionalBossRecovery::read);
    }

    /** Called only after vanilla accepts death; canceled deaths and totems spend no attempts. */
    public static void playerDied(LivingEntity entity) {
        if (!(entity instanceof ServerPlayer participant) || !eligible(participant)) return;
        // A restored boss may not have had its first tick yet when a returning player dies.
        for (var loaded : participant.serverLevel().getEntitiesOfClass(Mob.class,
            participant.getBoundingBox().inflate(96), mob -> mob.getType().is(TYPES) && hasAttempt(mob)))
            ATTEMPTS.computeIfAbsent(loaded, RegionalBossRecovery::read);
        for (var entry : new ArrayList<>(ATTEMPTS.entrySet())) {
            var boss = entry.getKey();
            var attempt = entry.getValue();
            if (boss == null || boss.isRemoved() || !boss.isAlive() || !active(boss)
                || boss.level() != participant.level() || boss.distanceToSqr(participant) > RADIUS_SQUARED
                || !attempt.members.containsKey(participant.getUUID())) continue;
            attempt.died(participant.getUUID());
            boolean reset = attempt.resetDue();
            var message = reset
                ? Component.translatable("message.slavicmyths.boss_attempt.reset", boss.getDisplayName())
                : Component.translatable("message.slavicmyths.boss_attempt.death", boss.getDisplayName(), attempt.deaths(), attempt.limit());
            participant.sendSystemMessage(message);
            for (var id : attempt.members.keySet()) {
                var other = participant.getServer().getPlayerList().getPlayer(id);
                if (other != null && other != participant) other.sendSystemMessage(message);
            }
            if (reset) recover(boss);
            else write(boss, attempt);
        }
    }

    private static void clear(Mob boss) {
        ATTEMPTS.remove(boss);
        boss.getPersistentData().remove(KEY);
    }

    public static void recover(Mob boss) {
        if (!boss.isAlive() || boss.level().isClientSide) return;
        clear(boss);
        boss.setHealth(boss.getMaxHealth());
        BossThreat.clear(boss);
        boss.setTarget(null);
        boss.setLastHurtByMob(null);
        boss.getNavigation().stop();
        if (boss instanceof Polkan polkan) polkan.recoverAfterPartyDefeat();
        if (boss instanceof org.slavicmyths.entity.boss.winter.icequeen.IceQueen queen) queen.recoverAfterPartyDefeat();
        if (boss instanceof org.slavicmyths.entity.boss.winter.morozko.Morozko frost) frost.recoverAfterPartyDefeat();
        if (boss instanceof org.slavicmyths.entity.boss.winter.karachun.Karachun night) night.recoverAfterPartyDefeat();
        if (boss instanceof org.slavicmyths.entity.boss.badlands.kingdom.CopperMistress mistress) mistress.recoverAfterPartyDefeat();
        if (boss instanceof org.slavicmyths.entity.boss.guardians.GuardianEntity guardian) guardian.recoverAfterPartyDefeat();
    }

    private static BossAttempt read(Mob boss) {
        var data = boss.getPersistentData().getCompound(KEY);
        var attempt = new BossAttempt();
        for (var tag : data.getList("Members", 10)) {
            var row = (CompoundTag) tag;
            if (!row.hasUUID("Player")) continue;
            var id = row.getUUID("Player");
            attempt.join(id);
            attempt.members.get(id).deaths = Math.max(0, row.getInt("Deaths"));
        }
        return attempt;
    }

    private static void write(Mob boss, BossAttempt attempt) {
        var data = new CompoundTag();
        var members = new ListTag();
        attempt.members.forEach((id, member) -> {
            var row = new CompoundTag();
            row.putUUID("Player", id);
            row.putInt("Deaths", member.deaths);
            members.add(row);
        });
        data.put("Members", members);
        boss.getPersistentData().put(KEY, data);
    }
}
