package org.slavicmyths.item;

import org.slavicmyths.content.weapons.MeleeEnchantments;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.phys.Vec3;

/** Existing IDs and measured push, with a native main-hand interaction-range modifier. */
public final class SpearItem extends SwordItem {
    public SpearItem(Tier tier, Properties properties) { this(tier,4+tier.getAttackDamageBonus(),properties); }
    public SpearItem(Tier tier,float damage,Properties properties) { super(tier, properties.attributes(attributes(tier,damage))); }
    public static net.minecraft.world.item.component.ItemAttributeModifiers attributes(Tier tier,float damage){return SwordItem.createAttributes(tier, damage-1-tier.getAttackDamageBonus(), -2.8F)
        .withModifierAdded(net.minecraft.world.entity.ai.attributes.Attributes.ENTITY_INTERACTION_RANGE,
            new net.minecraft.world.entity.ai.attributes.AttributeModifier(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("slavicmyths","spear_reach"),1.25,
                net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_VALUE),net.minecraft.world.entity.EquipmentSlotGroup.MAINHAND); }
    @Override public boolean supportsEnchantment(ItemStack stack, Holder<Enchantment> enchantment) {
        return MeleeEnchantments.supported(enchantment) || super.supportsEnchantment(stack, enchantment);
    }

    @Override public boolean isPrimaryItemFor(ItemStack stack, Holder<Enchantment> enchantment) {
        return MeleeEnchantments.primary(enchantment) || super.isPrimaryItemFor(stack, enchantment);
    }

    @Override public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (!attacker.level().isClientSide) {
            Vec3 look = attacker.getLookAngle();
            target.push(look.x * 0.18, 0.03, look.z * 0.18);
        }
        return super.hurtEnemy(stack, target, attacker);
    }
}
