package org.slavicmyths.travel;

import net.minecraft.core.component.DataComponents;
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
public final class KotomkaItem extends Item {
    public static final int CAPACITY = 27;
    public static final int DEFAULT_COLOR = DyeColor.RED.getTextureDiffuseColor() & 0xFFFFFF;

    public KotomkaItem() {
        super(new Properties().stacksTo(1)
                .component(DataComponents.DYED_COLOR, new DyedItemColor(DEFAULT_COLOR, true)));
    }

    @Override public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.containerMenu != player.inventoryMenu || stack.getCount() != 1)
            return InteractionResultHolder.fail(stack);
        if (player instanceof ServerPlayer serverPlayer) KotomkaMenu.open(serverPlayer, hand);
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override public boolean canFitInsideContainerItems() {
        return false;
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
