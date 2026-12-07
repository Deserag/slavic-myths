package org.slavicmyths.combat.abilities;

import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;

/** Registry adapter for common/client/server callers; never executes a skill. */
public final class LegendaryAbilityLookup {
    private LegendaryAbilityLookup() {}

    public static List<LegendaryAbilityCatalog.Skill> skills(ItemStack stack) {
        if (stack.isEmpty()) {
            return List.of();
        }
        var id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        return LegendaryAbilityCatalog.forWeapon(id.getNamespace(), id.getPath());
    }

    public static LegendaryAbilityCatalog.Skill skill(ItemStack stack, WeaponActionSpec input) {
        for (var definition : skills(stack)) {
            if (definition.input == input) {
                return definition;
            }
        }
        return null;
    }

    public static boolean supports(ItemStack stack, WeaponActionSpec input) {
        return skill(stack, input) != null;
    }
}
