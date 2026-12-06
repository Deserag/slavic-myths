package org.slavicmyths.content.armor.bootstrap;
import java.util.function.Supplier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Rarity;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.slavicmyths.item.ModGear;
import org.slavicmyths.content.armor.travel.SevenLeagueBoots;

/** Called once at each original ModItems field position; no eager registrations or registry copies. */
public final class CoreArmorItems {
    public static DeferredHolder<Item, Item> registerPeruniteHelmet(DeferredRegister<Item> registry, Supplier<Item.Properties> properties) {
        return registry.register("perunite_helmet", () -> new ArmorItem(ModGear.PERUNITE_ARMOR, ArmorItem.Type.HELMET, properties.get().durability(ArmorItem.Type.HELMET.getDurability(28))));
    }
    public static DeferredHolder<Item, Item> registerPeruniteChestplate(DeferredRegister<Item> registry, Supplier<Item.Properties> properties) {
        return registry.register("perunite_chestplate", () -> new ArmorItem(ModGear.PERUNITE_ARMOR, ArmorItem.Type.CHESTPLATE, properties.get().durability(ArmorItem.Type.CHESTPLATE.getDurability(28))));
    }
    public static DeferredHolder<Item, Item> registerPeruniteLeggings(DeferredRegister<Item> registry, Supplier<Item.Properties> properties) {
        return registry.register("perunite_leggings", () -> new ArmorItem(ModGear.PERUNITE_ARMOR, ArmorItem.Type.LEGGINGS, properties.get().durability(ArmorItem.Type.LEGGINGS.getDurability(28))));
    }
    public static DeferredHolder<Item, Item> registerPeruniteBoots(DeferredRegister<Item> registry, Supplier<Item.Properties> properties) {
        return registry.register("perunite_boots", () -> new ArmorItem(ModGear.PERUNITE_ARMOR, ArmorItem.Type.BOOTS, properties.get().durability(ArmorItem.Type.BOOTS.getDurability(28))));
    }
    public static DeferredHolder<Item, Item> registerSevenLeagueBoots(DeferredRegister<Item> registry, Supplier<Item.Properties> properties) {
        return registry.register("seven_league_boots", () -> new org.slavicmyths.content.armor.travel.SevenLeagueBoots(properties.get().rarity(Rarity.RARE)));
    }
    public static DeferredHolder<Item, Item> registerGambeson(DeferredRegister<Item> registry, Supplier<Item.Properties> properties) {
        return registry.register("gambeson", () -> new ArmorItem(ModGear.GAMBESON,ArmorItem.Type.CHESTPLATE,properties.get().durability(192)));
    }
    public static DeferredHolder<Item, Item> registerPlateCuirass(DeferredRegister<Item> registry, Supplier<Item.Properties> properties) {
        return registry.register("plate_cuirass", () -> new org.slavicmyths.combat.CombatEquipment.PlateArmor(properties.get()));
    }
    private CoreArmorItems() { }
}
