package org.slavicmyths.travel;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemContainerContents;
import org.slavicmyths.item.ItemState;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurioItem;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.level.Level;

/** Early-game, unstackable travelling storage. Color and contents belong to the stack. */
public final class KotomkaItem extends Item implements ICurioItem {
    public static final int CAPACITY = 27;
    public static final int DEFAULT_COLOR = DyeColor.RED.getTextureDiffuseColor() & 0xFFFFFF;

    public KotomkaItem() {
        super(new Properties().stacksTo(1)
                .component(DataComponents.DYED_COLOR, new DyedItemColor(DEFAULT_COLOR, true)));
    }

    @Override public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.containerMenu != player.inventoryMenu || !isBag(stack) || player.isSpectator())
            return InteractionResultHolder.fail(stack);
        if (player instanceof ServerPlayer serverPlayer) KotomkaMenu.open(serverPlayer, hand);
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override public boolean canFitInsideContainerItems() {
        return false;
    }

    public static boolean isBag(ItemStack stack) { return stack.getItem() instanceof KotomkaItem && stack.getCount() == 1; }

    public static NonNullList<ItemStack> contents(ItemStack stack) {
        NonNullList<ItemStack> contents = NonNullList.withSize(CAPACITY, ItemStack.EMPTY);
        stack.getOrDefault(ItemState.KOTOMKA_CONTENTS.get(), ItemContainerContents.EMPTY).copyInto(contents);
        return contents;
    }

    @Override public boolean canEquip(SlotContext context, ItemStack stack) {
        return "back".equals(context.identifier()) && !context.cosmetic()
                && CuriosApi.getCuriosInventory(context.entity()).map(inv -> inv.findCurios(KotomkaItem::isBag).isEmpty()).orElse(false);
    }

    public static boolean hasEquipped(Player player) { return isBag(equipped(player)); }

    static ItemStack equipped(Player player) {
        return CuriosApi.getCuriosInventory(player).map(inv -> inv.findCurios(KotomkaItem::isBag).stream()
                .filter(result -> "back".equals(result.slotContext().identifier()) && !result.slotContext().cosmetic())
                .map(result -> result.stack()).findFirst().orElse(ItemStack.EMPTY)).orElse(ItemStack.EMPTY);
    }

    @Override public void appendHoverText(ItemStack stack, TooltipContext context, java.util.List<Component> lines, TooltipFlag flag) {
        lines.add(Component.translatable("item.slavicmyths.kotomka.info").withStyle(net.minecraft.ChatFormatting.GRAY));
    }

    public static int color(ItemStack stack) {
        return DyedItemColor.getOrDefault(stack, DEFAULT_COLOR) & 0xFFFFFF;
    }

    public static ItemStack recolor(ItemStack stack, DyeColor dye) {
        if (!(stack.getItem() instanceof KotomkaItem) || stack.getCount() != 1) return ItemStack.EMPTY;
        ItemStack result = stack.copyWithCount(1);
        result.set(DataComponents.DYED_COLOR, new DyedItemColor(dye.getTextureDiffuseColor() & 0xFFFFFF, true));
        return result;
    }
}
