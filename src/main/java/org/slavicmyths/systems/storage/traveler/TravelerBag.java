package org.slavicmyths.systems.storage.traveler;

import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.item.ItemState;
import org.slavicmyths.registry.ModItems;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

public final class TravelerBag extends Item implements ICurioItem {
    public static final int CAPACITY = 27;
    public static final String BACK = "back";
    public static final DeferredHolder<Item, Item> ITEM = ModItems.ITEMS.register("traveler_bag", TravelerBag::new);

    private TravelerBag() {
        super(new Properties().stacksTo(1)
                .component(DataComponents.CONTAINER, ItemContainerContents.EMPTY)
                .component(DataComponents.DYED_COLOR, new DyedItemColor(DyeColor.RED.getTextureDiffuseColor(), false)));
    }

    public static void init(IEventBus bus) {
        TravelerBagMenu.register();
        TravelerBagDye.register(bus);
        bus.addListener(TravelerBagNetwork::register);
    }

    public static boolean isBag(ItemStack stack) { return stack.is(ITEM.get()) && stack.getCount() == 1; }

    public static int color(ItemStack stack) {
        return 0xff000000 | stack.getOrDefault(DataComponents.DYED_COLOR,
                new DyedItemColor(DyeColor.RED.getTextureDiffuseColor(), false)).rgb();
    }

    public static ItemStack recolor(ItemStack stack, DyeColor dye) {
        if (!isBag(stack)) return ItemStack.EMPTY;
        ItemStack result = stack.copy();
        result.set(DataComponents.DYED_COLOR, new DyedItemColor(dye.getTextureDiffuseColor(), false));
        return result;
    }

    public static NonNullList<ItemStack> contents(ItemStack stack) {
        NonNullList<ItemStack> items = NonNullList.withSize(CAPACITY, ItemStack.EMPTY);
        stack.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).copyInto(items);
        return items;
    }

    public static boolean allowed(ItemStack stack) {
        if (stack.isEmpty() || stack.getItem() instanceof TravelerBag) return false;
        if (!stack.getItem().canFitInsideContainerItems()) return false;
        if (stack.getItem() instanceof BundleItem) return false;
        if (stack.has(DataComponents.CONTAINER) || stack.has(DataComponents.BUNDLE_CONTENTS)
                || stack.has(ItemState.TROPHIES.get()) || stack.has(ItemState.FLIGHT_CARGO.get())
                || stack.has(ItemState.FINIST_QUIVER.get())) return false;
        return !stack.is(ModItems.MESHOCHEK_TROFEEV.get());
    }

    @Override public boolean canFitInsideContainerItems() { return false; }

    @Override public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (player instanceof ServerPlayer server && !server.isSpectator())
            TravelerBagMenu.open(server, hand == InteractionHand.MAIN_HAND ? player.getInventory().selected : TravelerBagMenu.OFFHAND);
        return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide);
    }

    @Override public boolean canEquip(SlotContext context, ItemStack stack) {
        return BACK.equals(context.identifier()) && !context.cosmetic()
                && CuriosApi.getCuriosInventory(context.entity()).map(inv -> inv.findCurios(TravelerBag::isBag).isEmpty()).orElse(false);
    }

    public static boolean hasEquipped(Player player) { return isBag(equipped(player)); }

    static ItemStack equipped(Player player) {
        return CuriosApi.getCuriosInventory(player).map(inv -> inv.findCurios(TravelerBag::isBag).stream()
                .filter(result -> BACK.equals(result.slotContext().identifier()) && !result.slotContext().cosmetic())
                .map(result -> result.stack()).findFirst().orElse(ItemStack.EMPTY)).orElse(ItemStack.EMPTY);
    }

    @Override public void appendHoverText(ItemStack stack, TooltipContext context, java.util.List<Component> lines, TooltipFlag flag) {
        lines.add(Component.translatable("item.slavicmyths.traveler_bag.info").withStyle(net.minecraft.ChatFormatting.GRAY));
    }
}
