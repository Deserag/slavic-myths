package org.slavicmyths.item;

import org.slavicmyths.content.weapons.MeleeEnchantments;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.phys.Vec3;

public final class ClubItem extends SwordItem {
    public ClubItem(Properties properties) { super(Tiers.WOOD, properties.attributes(SwordItem.createAttributes(Tiers.WOOD, 4, -3.1F))); }
    @Override public boolean supportsEnchantment(ItemStack stack, Holder<Enchantment> enchantment) {
        return MeleeEnchantments.supported(enchantment) || super.supportsEnchantment(stack, enchantment);
    }

    @Override public boolean isPrimaryItemFor(ItemStack stack, Holder<Enchantment> enchantment) {
        return MeleeEnchantments.primary(enchantment) || super.isPrimaryItemFor(stack, enchantment);
    }

    @Override public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (!attacker.level().isClientSide) {
            Vec3 look = attacker.getLookAngle();
            target.push(look.x * 0.35, 0.08, look.z * 0.35);
        }
        return super.hurtEnemy(stack, target, attacker);
    }
}
