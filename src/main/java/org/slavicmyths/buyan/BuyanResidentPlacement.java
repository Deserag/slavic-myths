package org.slavicmyths.buyan;

import com.mojang.logging.LogUtils;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerData;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.npc.VillagerType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import org.slavicmyths.village.VillageRoles;

/** Deterministic resident identity, bounded placement and supported workstation setup. */
final class BuyanResidentPlacement {
    private BuyanResidentPlacement(){}
    private static UUID identity(ServerLevel world, BuyanState.Site site, int slot) {
        String name = "slavicmyths:buyan:" + world.dimension().location() + ":"
            + site.x() + ":" + site.z() + ":" + slot;
        return UUID.nameUUIDFromBytes(name.getBytes(StandardCharsets.UTF_8));
    }

    static boolean trySpawn(ServerLevel world, BuyanState.Site site,
                                    BuyanCityPlan.Layout city, int slot) {
        UUID id = identity(world, site, slot);
        if (world.getEntity(id) != null) return true;
        String role = BuyanResidentRoles.role(slot);
        BlockPos anchor;
        if (slot == BuyanResidentRoles.PRINCE) {
            anchor = BuyanTerem.princeHome(world, site);
        } else {
            BuyanCityHousing.Building house = BuyanCityHousing.buildings().get(slot % 8);
            int outsideZ = house.facesSouth() ? house.z() + house.depth() + 1 : house.z() - 2;
            anchor = new BlockPos(site.x() + house.x() + house.width() / 2 + slot / 8 - 1,
                city.centerY() + 1, site.z() + outsideZ);
        }
        BlockPos spawn = findClearSpace(world, site, anchor);
        if (spawn == null) return false;

        Villager villager = EntityType.VILLAGER.create(world);
        if (villager == null) return false;
        villager.setUUID(id);
        villager.setPos(spawn.getX() + 0.5D, spawn.getY(), spawn.getZ() + 0.5D);
        villager.setVillagerData(new VillagerData(VillagerType.PLAINS, BuyanResidentRoles.profession(role), 1));
        villager.setData(VillageRoles.BUYAN_ROLE, role);
        villager.setPersistenceRequired();
        villager.restrictTo(anchor, slot == BuyanResidentRoles.PRINCE ? 24 : 40);
        villager.setCustomName(Component.literal(BuyanResidentRoles.display(role)));
        villager.setCustomNameVisible(slot == BuyanResidentRoles.PRINCE);
        if (!world.addFreshEntity(villager)) return false;

        if (slot < BuyanResidentRoles.CITIZENS) {
            BuyanCityHousing.Building building = BuyanCityHousing.buildings().get(slot % 8);
            addWorkstation(world, site, city, building, slot, role);
        } else {
            addPrinceWorkstation(world, spawn);
        }
        LogUtils.getLogger().info("Buyan island resident {} spawned at {}", role, spawn);
        return true;
    }

    private static BlockPos findClearSpace(ServerLevel world, BuyanState.Site site, BlockPos anchor) {
        for (int distance = 0; distance <= 4; distance++) {
            for (int dx = -distance; dx <= distance; ++dx) {
                for (int dz = -distance; dz <= distance; ++dz) {
                    if (Math.max(Math.abs(dx), Math.abs(dz)) != distance) continue;
                    for (int dy = -1; dy <= 2; ++dy) {
                        BlockPos pos = anchor.offset(dx, dy, dz);
                        long x = (long) pos.getX() - site.x();
                        long z = (long) pos.getZ() - site.z();
                        if (x * x + z * z >= (long) site.radius() * site.radius()
                                || !world.getWorldBorder().isWithinBounds(pos)
                                || !loaded(world, pos) || !loaded(world, pos.below())) continue;
                        if (world.getBlockState(pos).isAir()
                                && world.getBlockState(pos.above()).isAir()
                                && world.getBlockState(pos.below()).isFaceSturdy(world, pos.below(), Direction.UP))
                            return pos;
                    }
                }
            }
        }
        return null;
    }

    private static boolean loaded(ServerLevel world, BlockPos pos) {
        return world.getChunkSource().hasChunk(pos.getX() >> 4, pos.getZ() >> 4);
    }

    private static void addWorkstation(ServerLevel world, BuyanState.Site site,
                                       BuyanCityPlan.Layout city, BuyanCityHousing.Building b,
                                       int slot, String role) {
        Block workplace = BuyanResidentRoles.workstation(role);
        if (workplace == null) return;
        int x = slot / 8 == 0 ? 6 : 7;
        int z = slot / 8 == 0 ? 3 : 11;
        int wx = site.x() + b.x() + (b.mirror() ? b.width() - 1 - x : x);
        int wz = site.z() + b.z() + (b.facesSouth() ? b.depth() - 1 - z : z);
        placeStationIfEmpty(world, new BlockPos(wx, city.centerY() + 1, wz), workplace);
    }

    private static void addPrinceWorkstation(ServerLevel world, BlockPos at) {
        // Only an empty, supported space is considered; never replace palace blocks.
        for (int x = -2; x <= 2; x++) {
            BlockPos pos = at.offset(x, 0, 3);
            if (placeStationIfEmpty(world, pos, Blocks.LECTERN)) return;
        }
    }

    private static boolean placeStationIfEmpty(ServerLevel world, BlockPos pos, Block station) {
        if (!loaded(world, pos) || !world.getBlockState(pos).isAir()
            || !world.getBlockState(pos.below()).isFaceSturdy(world, pos.below(), Direction.UP)) return false;
        return world.setBlock(pos, station.defaultBlockState(), 3);
    }

}
