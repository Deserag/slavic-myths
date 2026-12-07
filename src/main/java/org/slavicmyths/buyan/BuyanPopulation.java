package org.slavicmyths.buyan;

import com.mojang.logging.LogUtils;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerData;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.npc.VillagerType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.saveddata.SavedData;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.slavicmyths.village.VillageRoles;

/** Population exists only at completed Buyan islands, never in general village generation. */
@EventBusSubscriber(modid = "slavicmyths")
public final class BuyanPopulation {
    private BuyanPopulation() {}

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        if (event.getServer().getTickCount() % 100 != 0) return;
        for (ServerLevel world : event.getServer().getAllLevels()) {
            if (world.players().isEmpty()) continue;
            BuyanPopulationRecord record = BuyanPopulationRecord.get(world);
            for (BuyanState.Site site : BuyanState.get(world).completedSites()) {
                if (!nearPlayer(world, site) || !ready(world, site)) continue;
                BuyanCityPlan.Layout city = BuyanCityPlan.savedLayout(world, site);
                long key = new BlockPos(site.x(), 0, site.z()).asLong();
                int budget = 4;
                for (int slot = 0; slot < BuyanResidentRoles.TOTAL && budget > 0; ++slot) {
                    if (record.contains(key, slot)) continue;
                    if (BuyanResidentPlacement.trySpawn(world, site, city, slot)) {
                        record.mark(key, slot);
                        budget--;
                    }
                }
            }
        }
    }

    private static boolean ready(ServerLevel world, BuyanState.Site site) {
        return !BuyanState.get(world).active
            && BuyanNatureState.get(world).finishedAt(site)
            && BuyanCityPlan.hasBuilt(world, site)
            && BuyanCityHousing.hasBuilt(world, site)
            && BuyanTerem.hasBuilt(world, site);
    }

    private static boolean nearPlayer(ServerLevel world, BuyanState.Site site) {
        for (var player : world.players()) {
            double dx = player.getX() - site.x();
            double dz = player.getZ() - site.z();
            if (dx * dx + dz * dz <= 180.0D * 180.0D) return true;
        }
        return false;
    }

}
