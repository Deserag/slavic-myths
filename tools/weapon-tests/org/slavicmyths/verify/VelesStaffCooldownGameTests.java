package org.slavicmyths.verify;

import java.util.UUID;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.minecraft.gametest.framework.GameTest;
import org.slavicmyths.artifact.ArtifactEvents;
import org.slavicmyths.artifact.VelesStaffItem;
import org.slavicmyths.content.weapons.NativeWeaponSpec;
import org.slavicmyths.content.weapons.WeaponHudCatalog;
import org.slavicmyths.registry.ModItems;

@GameTestHolder("slavicmyths_weapon_architecture")
@PrefixGameTestTemplate(false)
public final class VelesStaffCooldownGameTests {
    private static final class Connection extends net.minecraft.network.Connection {
        private final io.netty.channel.embedded.EmbeddedChannel channel =
            new io.netty.channel.embedded.EmbeddedChannel();
        Connection() { super(net.minecraft.network.protocol.PacketFlow.SERVERBOUND); }
        @Override public io.netty.channel.Channel channel() { return channel; }
    }

    private static final class Listener extends net.minecraft.server.network.ServerGamePacketListenerImpl {
        Listener(ServerPlayer p) {
            super(p.getServer(), new Connection(), p,
                net.minecraft.server.network.CommonListenerCookie.createInitial(p.getGameProfile(), false));
        }
        @Override public void send(net.minecraft.network.protocol.Packet<?> packet) {}
        @Override public void send(net.minecraft.network.protocol.Packet<?> packet,
                net.minecraft.network.PacketSendListener listener) {}
    }

    @GameTest(template = "empty")
    public static void hudListsOnlyImplementedSummons(GameTestHelper t) {
        var flags = new WeaponHudCatalog.Flags(false, false, false, false);
        var steppe = WeaponHudCatalog.slots(NativeWeaponSpec.STEPPE_VELES_STAFF.id(), flags);
        var forest = WeaponHudCatalog.slots(NativeWeaponSpec.VELES_STAFF.id(), flags);
        t.assertTrue(steppe.size() == 2 && steppe.get(0).label().equals("R")
            && steppe.get(1).label().equals("S+L"), "steppe HUD must show both implemented summons");
        t.assertTrue(forest.size() == 1 && forest.getFirst().label().equals("R"),
            "ordinary staff must show only its forest summon");
        t.succeed();
    }

    @GameTest(template = "empty")
    public static void steppeSummonsHaveIndependentDeadlines(GameTestHelper t) {
        var w = t.getLevel();
        var p = new ServerPlayer(w.getServer(), w,
            new com.mojang.authlib.GameProfile(UUID.randomUUID(), "VelesCooldown"),
            ClientInformation.createDefault());
        p.connection = new Listener(p);
        p.moveTo(t.absoluteVec(new Vec3(3, 2, 3)));
        p.setNoGravity(true);
        var floor = p.blockPosition().below();
        for (int x = -10; x <= 10; x++) for (int z = -10; z <= 10; z++) {
            w.setBlockAndUpdate(floor.offset(x, 0, z), Blocks.STONE.defaultBlockState());
        }
        var staff = new ItemStack(ModItems.STEPPE_VELES_STAFF.get());
        p.setItemSlot(EquipmentSlot.MAINHAND, staff);
        var item = (VelesStaffItem) staff.getItem();
        t.assertTrue(item.use(w, p, InteractionHand.MAIN_HAND).getResult().consumesAction(),
            "forest summon did not cast");
        long now = ArtifactEvents.now(w);
        var data = p.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG);
        t.assertTrue(data.getLong("SlavicGuardianReady") > now
            && data.getLong("SlavicSteppeGuardianReady") == 0,
            "forest cast used the steppe deadline");
        p.setShiftKeyDown(true);
        VelesStaffItem.steppeSkill(p);
        data = p.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG);
        t.assertTrue(data.getLong("SlavicSteppeGuardianReady") > now,
            "forest cooldown blocked the independent steppe summon");
        t.succeed();
    }

    private VelesStaffCooldownGameTests() {}
}
