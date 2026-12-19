package org.slavicmyths.gorodishche;

import java.nio.charset.StandardCharsets;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import org.slavicmyths.yaga.YagaServices;

/** One elder per native hall, with a personal quest chain shared by all elders. */
@EventBusSubscriber(modid = "slavicmyths")
public final class CityElder {
    private static final String ELDER = "SlavicCityElder";
    private static final String STAGE = "SlavicCityElderStage";
    private static final ResourceLocation CITY = ResourceLocation.parse("slavicmyths:gorodishche");

    private record Order(String name, YagaServices.Need[] needs, YagaServices.Need[] rewards) {}

    private static YagaServices.Need item(String id, int count) {
        return new YagaServices.Need(id, count);
    }

    private static final Order[] ORDERS = {
        new Order("supplies", new YagaServices.Need[] {
            item("ovinnaya_zola", 2), item("pylayuschaya_cheshuya", 1),
            item("klyk_volkolaka", 1), item("uzel_podveya", 1)
        }, new YagaServices.Need[] {item("perunite", 2)}),
        new Order("hunters", new YagaServices.Need[] {
            item("iskra_ovinnika", 1), item("ognennoe_pero", 1),
            item("nochnoy_kogot", 1), item("vihrevaya_nit", 1)
        }, new YagaServices.Need[] {item("hearth_guardian_boots", 1)}),
        new Order("bosses", new YagaServices.Need[] {
            item("us_tugarina", 1), item("oko_likha", 1)
        }, new YagaServices.Need[] {item("runic_anvil", 1), item("rune_protection", 1)})
    };

    @SubscribeEvent
    public static void findHall(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.isSpectator()
                || player.tickCount % 60 != 0) return;
        ServerLevel level = player.serverLevel();
        BlockPos pos = player.blockPosition();
        var type = level.registryAccess().registryOrThrow(Registries.STRUCTURE).get(CITY);
        var chunk = level.getChunkSource().getChunkNow(pos.getX() >> 4, pos.getZ() >> 4);
        if (type == null || chunk == null) return;
        if (ensureElder(level, pos, chunk.getStartForStructure(type))) return;
        var references = chunk.getAllReferences().get(type);
        if (references == null) return;
        for (long reference : references) {
            var origin = new ChunkPos(reference);
            var owner = level.getChunkSource().getChunkNow(origin.x, origin.z);
            if (owner != null && ensureElder(level, pos, owner.getStartForStructure(type))) return;
        }
    }

    private static boolean ensureElder(ServerLevel level, BlockPos visitor, StructureStart start) {
        if (start == null || !start.isValid()) return false;
        for (var piece : start.getPieces()) {
            if (!(piece instanceof CityBuildingPiece building) || !piece.getBoundingBox().isInside(visitor)) continue;
            var anchor = building.elderPosition();
            if (anchor.isEmpty()) continue;
            BlockPos pos = anchor.get();
            if (level.getChunkSource().getChunkNow(pos.getX() >> 4, pos.getZ() >> 4) == null) return true;
            UUID id = UUID.nameUUIDFromBytes(("slavicmyths:city_elder:" + pos.asLong()).getBytes(StandardCharsets.UTF_8));
            if (level.getEntity(id) != null || !level.getBlockState(pos).isAir()
                    || !level.getBlockState(pos.above()).isAir() || level.getBlockState(pos.below()).isAir()) return true;
            Villager elder = EntityType.VILLAGER.create(level);
            if (elder == null) return true;
            elder.setUUID(id);
            elder.getPersistentData().putBoolean(ELDER, true);
            elder.setVillagerData(elder.getVillagerData().setProfession(VillagerProfession.CLERIC).setLevel(5));
            elder.setCustomName(Component.translatable("slavicmyths.city_elder.name"));
            elder.setCustomNameVisible(true);
            elder.setNoAi(true);
            elder.setInvulnerable(true);
            elder.setPersistenceRequired();
            elder.moveTo(pos.getX() + .5, pos.getY(), pos.getZ() + .5, building.facing().toYRot(), 0);
            level.addFreshEntity(elder);
            return true;
        }
        return false;
    }

    @SubscribeEvent
    public static void talk(PlayerInteractEvent.EntityInteract event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || event.getHand() != InteractionHand.MAIN_HAND
                || !(event.getTarget() instanceof Villager elder) || !elder.getPersistentData().getBoolean(ELDER)) return;
        event.setCancellationResult(InteractionResult.SUCCESS);
        event.setCanceled(true);
        if (player.isSpectator()) return;
        var progress = player.getPersistentData().getCompound(net.minecraft.world.entity.player.Player.PERSISTED_NBT_TAG);
        int stage = progress.getInt(STAGE);
        if (stage < 0 || stage >= ORDERS.length) {
            player.sendSystemMessage(Component.translatable("slavicmyths.city_elder.completed"));
            return;
        }
        Order order = ORDERS[stage];
        if (!player.isShiftKeyDown() || !YagaServices.has(player.getInventory(), order.needs())) {
            player.sendSystemMessage(Component.translatable("slavicmyths.city_elder." + order.name(),
                    describe(order.needs()), describe(order.rewards())));
            player.sendSystemMessage(Component.translatable("slavicmyths.city_elder.hint"));
            return;
        }
        var rewards = java.util.Arrays.stream(order.rewards()).map(YagaServices.Need::stack).toList();
        YagaServices.consume(player.getInventory(), order.needs());
        progress.putInt(STAGE, stage + 1);
        player.getPersistentData().put(net.minecraft.world.entity.player.Player.PERSISTED_NBT_TAG, progress);
        rewards.forEach(reward -> YagaServices.give(player, reward));
        player.sendSystemMessage(Component.translatable("slavicmyths.city_elder.rewarded"));
    }

    private static Component describe(YagaServices.Need[] items) {
        var text = Component.empty();
        for (int i = 0; i < items.length; i++) {
            if (i != 0) text.append(", ");
            text.append(items[i].count + " × ").append(items[i].stack().getHoverName());
        }
        return text;
    }

    private CityElder() {}
}
