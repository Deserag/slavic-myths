package org.slavicmyths.content.weapons;

import net.minecraft.core.Holder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;

/** Use the native melee pool for weapons with custom attacks and no sword sweep. */
public final class MeleeEnchantments {
    private MeleeEnchantments() {}

    public static boolean supported(Holder<Enchantment> enchantment) {
        return !enchantment.is(Enchantments.SWEEPING_EDGE)
            && enchantment.value().isSupportedItem(new ItemStack(Items.IRON_SWORD));
    }

    public static boolean primary(Holder<Enchantment> enchantment) {
        return !enchantment.is(Enchantments.SWEEPING_EDGE)
            && enchantment.value().isPrimaryItem(new ItemStack(Items.IRON_SWORD));
    }
}
