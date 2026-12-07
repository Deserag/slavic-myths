package org.slavicmyths.sisters;
import org.slavicmyths.content.runes.sisters.SisterRunes;
import org.slavicmyths.content.runes.sisters.TremorRune;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import org.slavicmyths.morovoy.MorovoyFireZmeyContent;
import org.slavicmyths.entity.boss.mor.morovoy.MorovoyRaven;
import org.slavicmyths.morovoy.MorovoyRavenContent;
import org.slavicmyths.entity.boss.mor.ninemor.NineMorSerpent;
import org.slavicmyths.viy.ViyContent;

/** Single authority for the former BossLoot25 and BossLootV25 supplemental drops. */
@EventBusSubscriber(modid = "slavicmyths")
public final class BossLootV25 {
    private static final String AWARDED = "SlavicMythsV25BossLootAwarded";
    private static final String LEGACY_AWARDED = "SlavicBossLoot25Awarded";

    private static void add(LivingDropsEvent event, ServerLevel level, Item item, int amount) {
        if (amount < 1 || event.getDrops().stream().anyMatch(drop -> drop.getItem().is(item))) return;
        var entity = event.getEntity();
        event.getDrops().add(new ItemEntity(level, entity.getX(), entity.getY() + .45, entity.getZ(), new ItemStack(item, amount)));
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void drops(LivingDropsEvent event) {
        var victim = event.getEntity();
        if (event.isCanceled() || !(victim.level() instanceof ServerLevel world)
                || !world.getGameRules().getBoolean(GameRules.RULE_DOMOBLOOT)) return;
        if (!(event.getSource().getEntity() instanceof ServerPlayer)
                && !(victim.getKillCredit() instanceof ServerPlayer)) return;
        var data = victim.getPersistentData();
        if (data.getBoolean(AWARDED) || data.getBoolean(LEGACY_AWARDED)
                || data.getBoolean("SlavicViySummoned")) return;

        EntityType<?> type = victim.getType();
        Item material = null, shard = null;
        boolean upper = false;
        if (type == SistersContent.TRYASEYA.get()) {
            material = SistersContent.TRYASEYA_INGOT.get();
            shard = SistersContent.TRYASEYA_SHARD.get();
        } else if (type == SistersContent.GNETEYA.get()) {
            material = SistersContent.GNETEYA_INGOT.get();
            shard = SistersContent.GNETEYA_SHARD.get();
        } else if (type == SistersContent.LEDEYA.get()) {
            material = SistersContent.LEDEYA_INGOT.get();
            shard = SistersContent.LEDEYA_SHARD.get();
        } else if (type == SistersContent.AGNEYA.get()) {
            material = SistersContent.AGNEYA_INGOT.get();
            shard = SistersContent.AGNEYA_SHARD.get();
        } else if (type == SistersContent.NEVEYA.get()) {
            material = SistersContent.NEVEYA_INGOT.get();
            shard = SistersContent.NEVEYA_SHARD.get();
            upper = true;
        } else if (type == SistersContent.LOMEYA.get()) {
            material = SistersContent.LOMEYA_INGOT.get();
            shard = SistersContent.LOMEYA_SHARD.get();
            upper = true;
        }
        var random = victim.getRandom();
        if (material != null) {
            add(event, world, material, 2 + random.nextInt(2));
            add(event, world, shard, 1 + random.nextInt(3));
            if (upper) {
                add(event, world, SistersContent.NETHER_SOUL_V.get(), 1);
                if (random.nextFloat() < .85F) add(event, world, SistersContent.NETHER_SOUL_IV.get(), 1);
                // The old two routes could award the same soul; keep one guaranteed V.
            } else {
                add(event, world, SistersContent.NETHER_SOUL_IV.get(), 1);
            }
            if (type == SistersContent.GNETEYA.get()) add(event, world, SisterRunes.item(SisterRunes.PRESSURE), 1);
            if (type == SistersContent.LEDEYA.get()) add(event, world, SisterRunes.item(SisterRunes.ICE), 1);
            if (type == SistersContent.AGNEYA.get()) add(event, world, SisterRunes.item(SisterRunes.FIRE), 1);
            if (type == SistersContent.LOMEYA.get()) add(event, world, SisterRunes.item(SisterRunes.FRACTURE), 1);
            if (type == SistersContent.NEVEYA.get()) add(event, world, SisterRunes.item(SisterRunes.HARVEST), 1);
            if (type == SistersContent.TRYASEYA.get() && random.nextFloat() < .30F)
                add(event, world, TremorRune.ITEM.get(), 1);
            if (type == SistersContent.NEVEYA.get())
                add(event, world, SistersContent.NEVEYA_SCYTHE.get(), 1);
            if (type == SistersContent.LOMEYA.get()) {
                add(event, world, SistersContent.LOMEYA_HAMMER.get(), 1);
                add(event, world, SistersContent.LOMEYA_HAMMER_OFFHAND.get(), 1);
                add(event, world, SistersContent.HUNTER_BOW_CORE.get(), 1);
            }
        } else if (type == SistersContent.GLUHEYA.get()) {
            add(event, world, SisterRunes.item(SisterRunes.SILENCE), 1);
        } else if (type == org.slavicmyths.maslenitsa.MaslenitsaContent.BOSS.get()) {
            add(event, world, org.slavicmyths.content.runes.RitualRunes.item("eternal_flame"), 1);
        } else if (type == org.slavicmyths.kupala.KupalaContent.BOSS.get()) {
            add(event, world, org.slavicmyths.content.runes.RitualRunes.item("elemental_union"), 1);
        } else if (type == org.slavicmyths.dozhinnik.DozhinnikContent.BOSS.get()) {
            add(event, world, org.slavicmyths.content.runes.RitualRunes.item("unyielding"), 1);
        } else if (type == ViyContent.VIY.get()) {
            add(event, world, SisterRunes.item(SisterRunes.GAZE), 1);
            add(event, world, ViyContent.VIY_EYE.get(), 1);
            add(event, world, ViyContent.VIY_SHARD.get(), 1);
            add(event, world, ViyContent.VIY_RING.get(), 1);
            add(event, world, SistersContent.NETHER_SOUL_IV.get(), 2 + random.nextInt(2));
            if (random.nextFloat() < .60F) add(event, world, SistersContent.NETHER_SOUL_V.get(), 1);
        } else if (type == MorovoyFireZmeyContent.BOSS.get()) {
            add(event, world, MorovoyFireZmeyContent.BONE.get(), 2 + random.nextInt(2));
            add(event, world, MorovoyFireZmeyContent.CORE.get(), 1);
            if (random.nextFloat() < .65F) add(event, world, SistersContent.NETHER_SOUL_IV.get(), 1);
        } else if (victim instanceof MorovoyRaven raven && !raven.minion()) {
            add(event, world, MorovoyRavenContent.FEATHER.get(), 2 + random.nextInt(2));
            if (random.nextFloat() < .70F) add(event, world, MorovoyRavenContent.CORE.get(), 1);
            if (random.nextFloat() < .65F) add(event, world, SistersContent.NETHER_SOUL_IV.get(), 1);
        } else if (victim instanceof NineMorSerpent) {
            add(event, world, SistersContent.NETHER_SOUL_V.get(), 2 + random.nextInt(2));
        } else return;
        data.putBoolean(AWARDED, true);
        data.putBoolean(LEGACY_AWARDED, true);
    }

    private BossLootV25() {}
}
