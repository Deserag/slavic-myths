package org.slavicmyths.qa;

import java.util.List;
import java.util.UUID;
import com.mojang.authlib.GameProfile;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.*;
import net.minecraft.network.Connection;
import net.minecraft.network.PacketSendListener;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.server.level.*;
import net.minecraft.server.network.*;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.GameType;
import net.neoforged.neoforge.gametest.*;
import org.slavicmyths.travel.*;
import org.slavicmyths.registry.ModItems;
import org.slavicmyths.item.ItemState;

@GameTestHolder("slavicmyths_accessories278")
@PrefixGameTestTemplate(false)
public final class TravelerBagTests {
    private static ItemStack bag() { return new ItemStack(ModItems.KOTOMKA.get()); }
    private static int count(ItemStack stack) { return KotomkaItem.contents(stack).stream().mapToInt(ItemStack::getCount).sum(); }

    @GameTest(template="empty", timeoutTicks=40)
    public static void travelerBagColorsAndPersistence(GameTestHelper t) {
        ItemStack bag = bag();
        t.assertTrue(bag.getMaxStackSize() == 1 && KotomkaItem.contents(bag).size() == 27, "capacity or stacking");
        t.assertTrue(KotomkaItem.color(bag) == (0xffffff & DyeColor.RED.getTextureDiffuseColor()), "default red");
        NonNullList<ItemStack> contents = NonNullList.withSize(27, ItemStack.EMPTY);
        for (int i = 0; i < 27; i++) contents.set(i, new ItemStack(Items.DIAMOND, i + 1));
        bag.set(ItemState.KOTOMKA_CONTENTS.get(), ItemContainerContents.fromItems(contents));
        var colors = new java.util.HashSet<Integer>();
        var recipe = new KotomkaDyeRecipe(CraftingBookCategory.EQUIPMENT);
        for (DyeColor color : DyeColor.values()) {
            var input = CraftingInput.of(2, 1, List.of(bag, new ItemStack(DyeItem.byColor(color))));
            t.assertTrue(recipe.matches(input, t.getLevel()), "dye match " + color);
            ItemStack dyed = recipe.assemble(input, t.getLevel().registryAccess());
            t.assertTrue(!dyed.isEmpty() && count(dyed) == 378 && KotomkaItem.contents(dyed).get(26).getCount() == 27, "dye loses content " + color);
            colors.add(KotomkaItem.color(dyed));
            var roundtrip = ItemStack.parse(t.getLevel().registryAccess(), dyed.save(t.getLevel().registryAccess())).orElseThrow();
            t.assertTrue(ItemStack.matches(roundtrip, dyed), "NBT roundtrip " + color);
            bag = dyed;
        }
        t.assertTrue(colors.size() == 16, "16 distinct colors");
        t.assertTrue(!recipe.matches(CraftingInput.of(2,1,List.of(bag,bag.copy())),t.getLevel()), "two bags cannot dye");
        t.assertTrue(!recipe.matches(CraftingInput.of(3,1,List.of(bag,new ItemStack(Items.RED_DYE),new ItemStack(Items.BLUE_DYE))),t.getLevel()), "extra dye cannot match");
        t.succeed();
    }

    @GameTest(template="empty", timeoutTicks=40)
    public static void travelerBagMenuConservation(GameTestHelper t) {
        ServerPlayer player = player(t);
        try {
            var inv = player.getInventory();
            inv.selected = 0;
            ItemStack bag = bag();
            inv.setItem(0, bag);
            inv.setItem(1, new ItemStack(Items.DIAMOND, 64));
            var menu = new KotomkaMenu(1, inv, 0);
            t.assertTrue(menu.slots.size() == 63 && menu.stillValid(player), "27 plus 36 menu");
            t.assertTrue(!menu.getSlot(54).mayPickup(player) && !menu.getSlot(54).mayPlace(new ItemStack(Items.STICK)), "source locked");
            menu.clicked(55, 0, ClickType.QUICK_MOVE, player);
            t.assertTrue(count(bag) == 64 && inv.getItem(1).isEmpty(), "shift insert conserves items");
            menu.clicked(0, 0, ClickType.SWAP, player);
            t.assertTrue(inv.getItem(0) == bag && count(bag) == 64, "hotbar swap rejected");
            menu.clicked(0, 0, ClickType.QUICK_MOVE, player);
            t.assertTrue(count(bag) == 0 && inv.items.stream().filter(s -> s.is(Items.DIAMOND)).mapToInt(ItemStack::getCount).sum() == 64, "shift removal conserves items");
            t.assertTrue(!KotomkaMenu.allowed(bag()) && !KotomkaMenu.allowed(new ItemStack(Items.SHULKER_BOX))
                    && !KotomkaMenu.allowed(new ItemStack(Items.RED_SHULKER_BOX)), "nested containers");
            t.assertTrue(KotomkaMenu.allowed(new ItemStack(Items.BREAD)), "ordinary item");
            inv.selected = 1;
            t.assertTrue(!menu.stillValid(player), "selected source changes");
            inv.selected = 0;
            inv.setItem(0, bag());
            t.assertTrue(!menu.stillValid(player), "replacement cannot reopen snapshot");
            menu.clicked(55, 0, ClickType.QUICK_MOVE, player);
            t.assertTrue(count(bag) == 0 && count(inv.getItem(0)) == 0, "stale snapshot cannot write");
        } finally { player.discard(); }
        t.succeed();
    }

    private static final class TestConnection extends Connection {
        private final io.netty.channel.embedded.EmbeddedChannel channel = new io.netty.channel.embedded.EmbeddedChannel();
        TestConnection() { super(PacketFlow.SERVERBOUND); }
        @Override public io.netty.channel.Channel channel() { return channel; }
    }
    private static final class TestListener extends ServerGamePacketListenerImpl {
        TestListener(ServerPlayer p) { super(p.getServer(), new TestConnection(), p, CommonListenerCookie.createInitial(p.getGameProfile(), false)); }
        @Override public void send(Packet<?> p) {}
        @Override public void send(Packet<?> p, PacketSendListener l) {}
    }
    private static ServerPlayer player(GameTestHelper t) {
        var world = t.getLevel();
        var p = new ServerPlayer(world.getServer(), world, new GameProfile(UUID.randomUUID(), "BagQa"), ClientInformation.createDefault());
        p.connection = new TestListener(p);
        p.setGameMode(GameType.SURVIVAL);
        return p;
    }
}
