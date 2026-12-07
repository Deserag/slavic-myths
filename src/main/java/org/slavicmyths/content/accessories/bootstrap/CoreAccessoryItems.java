package org.slavicmyths.content.accessories.bootstrap;
import java.util.function.Supplier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Rarity;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.slavicmyths.item.ModGear;
import org.slavicmyths.content.armor.travel.SevenLeagueBoots;

/** Called once at each original ModItems field position; no eager registrations or registry copies. */
public final class CoreAccessoryItems {
    public static DeferredHolder<Item, Item> registerFrostPermafrostRing(DeferredRegister<Item> registry, Supplier<Item.Properties> properties) {
        return registry.register("frost_permafrost_ring", () -> new org.slavicmyths.content.accessories.FolkAccessoryItem(new Item.Properties().rarity(Rarity.RARE), "ring"));
    }
    public static DeferredHolder<Item, Item> registerWinterOwlFeather(DeferredRegister<Item> registry, Supplier<Item.Properties> properties) {
        return registry.register("winter_owl_feather", () -> new org.slavicmyths.content.accessories.FolkAccessoryItem(new Item.Properties().rarity(Rarity.RARE), "charm"));
    }
    public static DeferredHolder<Item, Item> registerNorthernWolverineFang(DeferredRegister<Item> registry, Supplier<Item.Properties> properties) {
        return registry.register("northern_wolverine_fang", () -> new org.slavicmyths.content.accessories.FolkAccessoryItem(new Item.Properties().rarity(Rarity.RARE), "necklace"));
    }
    public static DeferredHolder<Item, Item> registerIceCaptainBelt(DeferredRegister<Item> registry, Supplier<Item.Properties> properties) {
        return registry.register("ice_captain_belt", () -> new org.slavicmyths.content.accessories.FolkAccessoryItem(new Item.Properties().rarity(Rarity.RARE), "belt"));
    }
    public static DeferredHolder<Item, Item> registerSnowQueenHeart(DeferredRegister<Item> registry, Supplier<Item.Properties> properties) {
        return registry.register("snow_queen_heart", () -> new org.slavicmyths.content.accessories.FolkAccessoryItem(new Item.Properties().rarity(Rarity.RARE), "necklace"));
    }
    public static DeferredHolder<Item, Item> registerSilenceRing(DeferredRegister<Item> registry, Supplier<Item.Properties> properties) {
        return registry.register("silence_ring", () -> new org.slavicmyths.content.accessories.FolkAccessoryItem(new Item.Properties().rarity(Rarity.RARE), "ring"));
    }
    public static DeferredHolder<Item, Item> registerIceCrown(DeferredRegister<Item> registry, Supplier<Item.Properties> properties) {
        return registry.register("ice_crown", () -> new org.slavicmyths.content.accessories.FolkAccessoryItem(new Item.Properties().rarity(Rarity.EPIC), "head"));
    }
    public static DeferredHolder<Item, Item> registerMytarPurse(DeferredRegister<Item> registry, Supplier<Item.Properties> properties) {
        return registry.register("mytar_purse", () -> new org.slavicmyths.content.accessories.FolkAccessoryItem(properties.get().rarity(Rarity.RARE), "belt"));
    }
    public static DeferredHolder<Item, Item> registerBaukHideCharmItem(DeferredRegister<Item> registry, Supplier<Item.Properties> properties) {
        return registry.register("bauk_hide_charm", () -> new org.slavicmyths.content.accessories.FolkAccessoryItem(properties.get().rarity(Rarity.EPIC), "charm"));
    }
    public static DeferredHolder<Item, Item> registerPerunCharm(DeferredRegister<Item> registry, Supplier<Item.Properties> properties) {
        return registry.register("perun_charm", () -> new org.slavicmyths.content.accessories.PerunCharmItem(properties.get().rarity(Rarity.UNCOMMON)));
    }
    public static DeferredHolder<Item, Item> registerAmberCharm(DeferredRegister<Item> registry, Supplier<Item.Properties> properties) {
        return registry.register("amber_charm", () -> new org.slavicmyths.content.accessories.AmberCharmItem(properties.get()));
    }
    public static DeferredHolder<Item, Item> registerForestCharm(DeferredRegister<Item> registry, Supplier<Item.Properties> properties) {
        return registry.register("forest_charm", () -> new org.slavicmyths.content.accessories.SimpleCharmItem("forest_charm", properties.get()));
    }
    public static DeferredHolder<Item, Item> registerHunterCharm(DeferredRegister<Item> registry, Supplier<Item.Properties> properties) {
        return registry.register("hunter_charm", () -> new org.slavicmyths.content.accessories.SimpleCharmItem("hunter_charm", properties.get()));
    }
    public static DeferredHolder<Item, Item> registerTravelerCharm(DeferredRegister<Item> registry, Supplier<Item.Properties> properties) {
        return registry.register("traveler_charm", () -> new org.slavicmyths.content.accessories.SimpleCharmItem("traveler_charm", properties.get()));
    }
    public static DeferredHolder<Item, Item> registerInvisibilityCap(DeferredRegister<Item> registry, Supplier<Item.Properties> properties) {
        return registry.register("invisibility_cap", () -> new org.slavicmyths.content.accessories.FolkAccessoryItem(properties.get().rarity(Rarity.RARE),"head"));
    }
    public static DeferredHolder<Item, Item> registerRetributionCharm(DeferredRegister<Item> registry, Supplier<Item.Properties> properties) {
        return registry.register("retribution_charm", () -> new org.slavicmyths.content.accessories.FolkAccessoryItem(properties.get().rarity(Rarity.RARE),"charm"));
    }
    public static DeferredHolder<Item, Item> registerPerunRing(DeferredRegister<Item> registry, Supplier<Item.Properties> properties) {
        return registry.register("perun_ring", () -> new org.slavicmyths.content.accessories.FolkAccessoryItem(properties.get().rarity(Rarity.RARE),"ring"));
    }
    public static DeferredHolder<Item, Item> registerVelesAmulet(DeferredRegister<Item> registry, Supplier<Item.Properties> properties) {
        return registry.register("veles_amulet", () -> new org.slavicmyths.content.accessories.FolkAccessoryItem(properties.get().rarity(Rarity.UNCOMMON),"necklace"));
    }
    public static DeferredHolder<Item, Item> registerHunterBelt(DeferredRegister<Item> registry, Supplier<Item.Properties> properties) {
        return registry.register("hunter_belt", () -> new org.slavicmyths.content.accessories.FolkAccessoryItem(properties.get().rarity(Rarity.UNCOMMON),"belt"));
    }
    public static DeferredHolder<Item, Item> registerResinRing(DeferredRegister<Item> registry, Supplier<Item.Properties> properties) {
        return registry.register("resin_ring", () -> new org.slavicmyths.content.accessories.FolkAccessoryItem(properties.get().rarity(Rarity.UNCOMMON),"ring"));
    }
    public static DeferredHolder<Item, Item> registerDepthAmulet(DeferredRegister<Item> registry, Supplier<Item.Properties> properties) {
        return registry.register("depth_amulet", () -> new org.slavicmyths.content.accessories.FolkAccessoryItem(properties.get().rarity(Rarity.RARE),"necklace"));
    }
    public static DeferredHolder<Item, Item> registerLunula(DeferredRegister<Item> registry, Supplier<Item.Properties> properties) {
        return registry.register("lunula", () -> new org.slavicmyths.content.accessories.FolkAccessoryItem(properties.get().rarity(Rarity.UNCOMMON),"necklace"));
    }
    public static DeferredHolder<Item, Item> registerGrivna(DeferredRegister<Item> registry, Supplier<Item.Properties> properties) {
        return registry.register("grivna", () -> new org.slavicmyths.content.accessories.FolkAccessoryItem(properties.get().rarity(Rarity.UNCOMMON),"necklace"));
    }
    public static DeferredHolder<Item, Item> registerGraveWard(DeferredRegister<Item> registry, Supplier<Item.Properties> properties) {
        return registry.register("grave_ward", () -> new org.slavicmyths.content.accessories.FolkAccessoryItem(properties.get().rarity(Rarity.UNCOMMON),"charm"));
    }
    public static DeferredHolder<Item, Item> registerZolnyObereg(DeferredRegister<Item> registry, Supplier<Item.Properties> properties) {
        return registry.register("zolny_obereg", () -> new org.slavicmyths.content.accessories.FolkAccessoryItem(properties.get().rarity(Rarity.RARE),"necklace"));
    }
    public static DeferredHolder<Item, Item> registerVolchiyPoyas(DeferredRegister<Item> registry, Supplier<Item.Properties> properties) {
        return registry.register("volchiy_poyas", () -> new org.slavicmyths.content.accessories.FolkAccessoryItem(properties.get().rarity(Rarity.RARE),"belt"));
    }
    public static DeferredHolder<Item, Item> registerOberegPadayuscheyZvezdy(DeferredRegister<Item> registry, Supplier<Item.Properties> properties) {
        return registry.register("obereg_padayuschey_zvezdy", () -> new org.slavicmyths.content.accessories.FolkAccessoryItem(properties.get().rarity(Rarity.RARE),"necklace"));
    }
    public static DeferredHolder<Item, Item> registerOdnoglazyyObereg(DeferredRegister<Item> registry, Supplier<Item.Properties> properties) {
        return registry.register("odnoglazyy_obereg", () -> new org.slavicmyths.content.accessories.FolkAccessoryItem(properties.get().rarity(Rarity.EPIC),"necklace"));
    }
    public static DeferredHolder<Item, Item> registerPoyasTugarina(DeferredRegister<Item> registry, Supplier<Item.Properties> properties) {
        return registry.register("poyas_tugarina", () -> new org.slavicmyths.content.accessories.FolkAccessoryItem(properties.get().rarity(Rarity.EPIC),"belt"));
    }
    private CoreAccessoryItems() { }
}
