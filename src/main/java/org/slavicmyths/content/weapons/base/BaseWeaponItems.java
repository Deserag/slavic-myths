package org.slavicmyths.content.weapons.base;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.Tier;
import org.slavicmyths.combat.ThrowingWeaponItem;
import org.slavicmyths.combat.FlailItem;
import org.slavicmyths.combat.FieldBowItem;
import org.slavicmyths.item.SpearItem;

/** Native factory adapter. Registration order, tier and property ownership stay with registrars. */
public final class BaseWeaponItems {
    public static Item create(BaseWeaponSpec spec, Tier tier, Item.Properties properties) {
        return switch (spec.form()) {
            case SPEAR -> new SpearItem(tier, spec.spearDamage(tier.getAttackDamageBonus()), properties);
            case SULITSA -> new ThrowingWeaponItem(tier, false, properties);
            case THROWING_KNIFE -> new ThrowingWeaponItem(tier, true, properties);
        };
    }

    public static Item create(BaseFlailSpec spec, Tier tier, Item.Properties properties) {
        return spec == BaseFlailSpec.IRON
                ? new FlailItem(properties)
                : new FlailItem(tier, properties, spec.directMultiplier());
    }

    public static Item create(FieldBowSpec spec) {
        return new FieldBowItem(spec.heavy(), new Item.Properties().durability(spec.durability()));
    }

    private BaseWeaponItems() {}
}
