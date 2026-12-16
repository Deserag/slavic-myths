package org.slavicmyths.registry;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.registries.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.*;
import net.neoforged.neoforge.registries.*;
import org.slavicmyths.garden.Gardens;
import org.slavicmyths.content.runes.RuneFoundation;

/** Standard NeoForge tabs. Existing tab IDs and category indices remain compatible. */
public final class ModItemGroup {
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, "slavicmyths");
    public static final String[] IDS = CreativeCatalog.TABS.toArray(String[]::new);
    private static final int[] DISPLAY_ORDER = {0, 1, 14, 2, 3, 9, 4, 5, 6, 12, 7, 13, 10, 8, 11};
    public static final List<DeferredHolder<CreativeModeTab, CreativeModeTab>> THEMATIC = new ArrayList<>();
    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TAB;
    /** Dedicated creative inventory tab for vessels, shipyard tools and future ship upgrades. */
    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> SHIPBUILDING = TABS.register("shipbuilding", () ->
            CreativeModeTab.builder()
                    .title(Component.translatableWithFallback("itemGroup.slavicmyths.shipbuilding", "Кораблестроение"))
                    .icon(() -> new ItemStack(org.slavicmyths.ships.RaftContent.RAFT_ITEM.get()))
                    .displayItems((parameters, output) -> {
                        output.accept(org.slavicmyths.ships.RaftContent.RAFT_ITEM.get());
                        output.accept(org.slavicmyths.ships.RaftContent.RAFT_LONG.get());
                        output.accept(org.slavicmyths.ships.RaftContent.RAFT_WIDE.get());
                        output.accept(org.slavicmyths.ships.RaftContent.RAFT_CARGO.get());
                        output.accept(org.slavicmyths.ships.RaftContent.FIRST_SHIP_ITEM.get());
                        // Same item IDs; only installed sail/helm state differs.
                        output.accept(org.slavicmyths.ships.RaftContent.readyRaft(org.slavicmyths.ships.RaftSize.SMALL, 1));
                        output.accept(org.slavicmyths.ships.RaftContent.readyRaft(org.slavicmyths.ships.RaftSize.LONG, 1));
                        output.accept(org.slavicmyths.ships.RaftContent.readyRaft(org.slavicmyths.ships.RaftSize.WIDE, 1));
                        output.accept(org.slavicmyths.ships.RaftContent.readyRaft(org.slavicmyths.ships.RaftSize.CARGO, 1));
                        output.accept(org.slavicmyths.ships.RaftContent.readyRaft(org.slavicmyths.ships.RaftSize.CARGO, 2));
                        output.accept(org.slavicmyths.ships.RaftContent.SHIPYARD_BENCH_ITEM.get());
                        output.accept(org.slavicmyths.ships.RaftContent.DECK_SECTION.get());
                        output.accept(org.slavicmyths.ships.RaftContent.RAIL_MODULE.get());
                        output.accept(org.slavicmyths.ships.RaftContent.SAIL_MODULE.get());
                        output.accept(org.slavicmyths.ships.RaftContent.REINFORCED_SAILCLOTH.get());
                        output.accept(org.slavicmyths.ships.RaftContent.SAIL_LINEN_MODULE.get());
                        output.accept(org.slavicmyths.ships.RaftContent.SAIL_REINFORCED_MODULE.get());
                        output.accept(org.slavicmyths.ships.RaftContent.SAIL_RIGGING_KIT.get());
                        output.accept(org.slavicmyths.ships.RaftContent.HELM_MODULE.get());
                        output.accept(org.slavicmyths.ships.RaftContent.OAR_MODULE.get());
                        output.accept(org.slavicmyths.ships.RaftContent.SHIPYARD_KEY.get());
                    })
                    .withTabsAfter(ResourceLocation.fromNamespaceAndPath("slavicmyths", "furniture"))
                    .build());
    private static final Set<String> REPORTED_FALLBACKS = ConcurrentHashMap.newKeySet();
    static {
        if (DISPLAY_ORDER.length != IDS.length || java.util.Arrays.stream(DISPLAY_ORDER).anyMatch(index -> index < 0 || index >= IDS.length) || java.util.Arrays.stream(DISPLAY_ORDER).distinct().count() != IDS.length) throw new IllegalStateException("Creative tab display order must be a permutation of catalog tabs");
        for (int index = 0; index < IDS.length; index++) {
            int category = index;
            int position = 0;
            while (DISPLAY_ORDER[position] != category) position++;
            int slot = position;
            THEMATIC.add(TABS.register(IDS[category], () -> {
                var builder = CreativeModeTab.builder()
                        .title(category == 11 ? Component.translatableWithFallback("itemGroup.slavicmyths.heads", "Головы боссов") : Component.translatable("itemGroup.slavicmyths." + IDS[category]))
                        .icon(() -> new ItemStack(icon(category)))
                        .displayItems((parameters, output) -> stacks(category).forEach(output::accept));
                builder.withTabsBefore(slot == 0 ? ResourceLocation.fromNamespaceAndPath("minecraft", "spawn_eggs")
                        : ResourceLocation.fromNamespaceAndPath("slavicmyths", IDS[DISPLAY_ORDER[slot - 1]]));
                if (slot + 1 < DISPLAY_ORDER.length)
                    builder.withTabsAfter(ResourceLocation.fromNamespaceAndPath("slavicmyths", IDS[DISPLAY_ORDER[slot + 1]]));
                return builder.build();
            }));
        }
        TAB = THEMATIC.getFirst();
    }

    private static Item icon(int category) {
        return switch (category) {
            case 0 -> ModItems.LORE_BOOK.get();
            case 1 -> ModItems.SILVER_INGOT.get();
            case 2 -> ModItems.RYE_SEEDS.get();
            case 3 -> ModItems.KARAVAI.get();
            case 4 -> ModItems.SICKLE.get();
            case 5 -> ModItems.PERUNITE_CHESTPLATE.get();
            case 6 -> Gardens.ITEMS.get("apple_planks").get();
            case 7 -> ModItems.THUNDER_STONE.get();
            case 8 -> ModItems.DOMOVOY_SPAWN_EGG.get();
            case 9 -> ModItems.PERUNITE_SWORD.get();
            case 10 -> ModItems.LUNULA.get();
            case 11 -> org.slavicmyths.trophy.TrophyHeads.ITEMS.get(org.slavicmyths.trophy.TrophyHeads.Kind.POSTEN).get();
            case 12 -> org.slavicmyths.furniture.Furniture.get("pine_chair").asItem();
            case 13 -> org.slavicmyths.content.runes.RitualRunes.item("eternal_flame");
            case 14 -> BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("slavicmyths", "firebird_feather"));
            default -> throw new IllegalArgumentException("Unknown creative category " + category);
        };
    }

    public static int category(Item item) {
        var key = BuiltInRegistries.ITEM.getKey(item);
        if (!key.getNamespace().equals("slavicmyths")) return -1;
        String path = key.getPath();
        if (org.slavicmyths.brewing.Brewing.ITEMS.containsKey(path) && !org.slavicmyths.brewing.Brewing.inGeneralTab(path)) return -1; // Dedicated brewing tab, except crops and magical powder.
        if (path.startsWith("znakhar_")) return -1; // Dedicated znakhars tab.
        if (path.equals("wooden_barrel")) return -1; // Registered only for old saves.
        if (path.equals("raft_2511_test") || path.startsWith("raft_") || path.startsWith("ship_") ||
                path.equals("shipyard_key") || path.equals("reinforced_sailcloth") || path.equals("shipyard_workbench")) return -1; // Shipbuilding only.
        if (CreativeCatalog.entry(path) != null) return CreativeCatalog.category(path);
        // Uncatalogued future boss head blocks must not leak into the building category.
        if (path.endsWith("_head") && item instanceof BlockItem) return 11;
        if (REPORTED_FALLBACKS.add(path))
            System.getLogger("slavicmyths.creative").log(System.Logger.Level.WARNING,
                    "Uncatalogued item {0}; add its category and progression to creative_catalog.tsv", key);
        return fallback(item);
    }

    private static int fallback(Item item) {
        if (item instanceof SpawnEggItem) return 8;
        if (item instanceof ArmorItem || item instanceof ShieldItem
                || item instanceof org.slavicmyths.textile.ClothingItem) return 5;
        if (item instanceof SwordItem || item instanceof BowItem || item instanceof CrossbowItem) return 9;
        if (item instanceof TieredItem) return 4;
        if (item instanceof ItemNameBlockItem) return 2;
        if (item.components().has(net.minecraft.core.component.DataComponents.FOOD)) return 3;
        if (item instanceof BlockItem || item instanceof SignItem || item instanceof HangingSignItem) return 6;
        if (item instanceof org.slavicmyths.content.accessories.FolkAccessoryItem) return 10;
        return 1;
    }

    public static List<Item> items(int category) {
        if (category < 0 || category >= IDS.length) return List.of();
        // Include actual namespace entries from every registration module.
        return BuiltInRegistries.ITEM.stream()
                .filter(item -> BuiltInRegistries.ITEM.getKey(item).getNamespace().equals("slavicmyths"))
                .filter(item -> category(item) == category)
                .sorted(Comparator.<Item>comparingInt(item -> category == 8 ? MobEggOrder.rank(BuiltInRegistries.ITEM.getKey(item).getPath()) : category == 9 ? WeaponPresentation.rank(BuiltInRegistries.ITEM.getKey(item).getPath(), item.components().getOrDefault(net.minecraft.core.component.DataComponents.RARITY, Rarity.COMMON)) : category == 10 ? AccessoryPresentation.rank(item.components().getOrDefault(net.minecraft.core.component.DataComponents.RARITY, Rarity.COMMON)) : 0)
                        .thenComparingInt(item -> category == 10 && AccessoryPresentation.isActive(BuiltInRegistries.ITEM.getKey(item).getPath()) ? 1 : 0)
                        .thenComparingInt(item -> category == 10 ? AccessoryPresentation.slotOrder(BuiltInRegistries.ITEM.getKey(item).getPath()) : 0)
                        .thenComparingInt(item -> CreativeCatalog.order(BuiltInRegistries.ITEM.getKey(item).getPath()))
                        .thenComparing(item -> BuiltInRegistries.ITEM.getKey(item).getPath()))
                .toList();
    }

    public static List<ItemStack> stacks(int category) {
        var result = new ArrayList<ItemStack>();
        // Preserve typed blank substrates in the rune tab, without duplicate default stacks.
        var blanks = category == 13 ? RuneFoundation.creative().stream()
                .filter(stack -> BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath().startsWith("blank_rune_"))
                .toList() : List.<ItemStack>of();
        for (var item : items(category)) {
            var variants = blanks.stream().filter(stack -> stack.getItem() == item).toList();
            if (variants.isEmpty()) result.add(new ItemStack(item));
            else variants.forEach(stack -> result.add(stack.copy()));
        }
        return result;
    }
    private ModItemGroup() { }
}
