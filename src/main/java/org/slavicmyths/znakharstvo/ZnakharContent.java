package org.slavicmyths.znakharstvo;
import org.slavicmyths.content.accessories.znakharstvo.ZnakharJewelry;

import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.registry.*;
import org.slavicmyths.rpg.RpgMenu;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.minecraft.world.inventory.MenuType;

public final class ZnakharContent {
    public enum Effect { VITAL, HEAL, FOOD, CLEANSE, GUARD, SWIFT, WARM, STRENGTH }
    public static final Map<String, DeferredHolder<Item, Item>> ITEMS = new LinkedHashMap<>();
    public static final DeferredHolder<Block, Block> TABLE = ModBlocks.BLOCKS.register("znakhar_table", ZnakharTable::new);
    public static final DeferredHolder<Item, Item> TABLE_ITEM = ModItems.ITEMS.register("znakhar_table",
        () -> new BlockItem(TABLE.get(), new Item.Properties()) {
            @Override public Component getName(ItemStack stack) {
                return Component.translatableWithFallback("block.slavicmyths.znakhar_table", "Знахарский стол");
            }
        });
    public static final DeferredHolder<MenuType<?>, MenuType<ZnakharMenu>> MENU =
        RpgMenu.MENUS.register("znakhar_table", () -> IMenuTypeExtension.create((id, inv, buf) -> new ZnakharMenu(id, inv, buf.readBlockPos())));
    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TAB = ModItemGroup.TABS.register("znakharstvo",
        () -> CreativeModeTab.builder().title(Component.translatableWithFallback("itemGroup.slavicmyths.znakharstvo", "Знахарство"))
            .icon(() -> new ItemStack(item("vitality_1_1")))
            .displayItems((params, out) -> { out.accept(TABLE_ITEM.get()); ITEMS.keySet().stream().sorted(ZnakharCatalog.ORDER).forEach(id -> out.accept(item(id))); }).build());
    static {
        ITEMS.put("coating_poison", ModItems.ITEMS.register("znakhar_coating_poison", () -> new ZnakharCoating(ZnakharCoating.Kind.POISON)));
        ITEMS.put("coating_paralysis", ModItems.ITEMS.register("znakhar_coating_paralysis", () -> new ZnakharCoating(ZnakharCoating.Kind.PARALYSIS)));
        ITEMS.put("coating_weakness", ModItems.ITEMS.register("znakhar_coating_weakness", () -> new ZnakharCoating(ZnakharCoating.Kind.WEAKNESS)));
        ITEMS.put("staff_heal", ModItems.ITEMS.register("znakhar_staff_heal", () -> new ZnakharStaff(ZnakharStaff.Kind.HEAL)));
        add("charge_heal", "Заряд: исцеления", null, 0, 0, false);
        ITEMS.put("staff_cleanse", ModItems.ITEMS.register("znakhar_staff_cleanse", () -> new ZnakharStaff(ZnakharStaff.Kind.CLEANSE)));
        add("charge_cleanse", "Заряд: очищения", null, 0, 0, false);
        ITEMS.put("staff_vital", ModItems.ITEMS.register("znakhar_staff_vital", () -> new ZnakharStaff(ZnakharStaff.Kind.VITAL)));
        add("charge_vital", "Заряд: жизненной силы", null, 0, 0, false);
        ITEMS.put("coating_poison_2", ModItems.ITEMS.register("znakhar_coating_poison_2", () -> new ZnakharCoating(ZnakharCoating.Kind.POISON, 2)));
        ITEMS.put("coating_poison_3", ModItems.ITEMS.register("znakhar_coating_poison_3", () -> new ZnakharCoating(ZnakharCoating.Kind.POISON, 3)));
        ITEMS.put("coating_paralysis_2", ModItems.ITEMS.register("znakhar_coating_paralysis_2", () -> new ZnakharCoating(ZnakharCoating.Kind.PARALYSIS, 2)));
        ITEMS.put("coating_paralysis_3", ModItems.ITEMS.register("znakhar_coating_paralysis_3", () -> new ZnakharCoating(ZnakharCoating.Kind.PARALYSIS, 3)));
        ITEMS.put("coating_weakness_2", ModItems.ITEMS.register("znakhar_coating_weakness_2", () -> new ZnakharCoating(ZnakharCoating.Kind.WEAKNESS, 2)));
        ITEMS.put("coating_weakness_3", ModItems.ITEMS.register("znakhar_coating_weakness_3", () -> new ZnakharCoating(ZnakharCoating.Kind.WEAKNESS, 3)));
        ITEMS.put("coating_necrotic", ModItems.ITEMS.register("znakhar_coating_necrotic", () -> new ZnakharCoating(ZnakharCoating.Kind.NECROTIC, 1)));
        ITEMS.put("coating_necrotic_2", ModItems.ITEMS.register("znakhar_coating_necrotic_2", () -> new ZnakharCoating(ZnakharCoating.Kind.NECROTIC, 2)));
        ITEMS.put("coating_necrotic_3", ModItems.ITEMS.register("znakhar_coating_necrotic_3", () -> new ZnakharCoating(ZnakharCoating.Kind.NECROTIC, 3)));
        ITEMS.put("coating_sleep", ModItems.ITEMS.register("znakhar_coating_sleep", () -> new ZnakharCoating(ZnakharCoating.Kind.SLEEP, 1)));
        ITEMS.put("coating_sleep_2", ModItems.ITEMS.register("znakhar_coating_sleep_2", () -> new ZnakharCoating(ZnakharCoating.Kind.SLEEP, 2)));
        ITEMS.put("coating_sleep_3", ModItems.ITEMS.register("znakhar_coating_sleep_3", () -> new ZnakharCoating(ZnakharCoating.Kind.SLEEP, 3)));
        ITEMS.put("coating_mor", ModItems.ITEMS.register("znakhar_coating_mor", () -> new ZnakharCoating(ZnakharCoating.Kind.MOR, 1)));
        ITEMS.put("coating_mor_2", ModItems.ITEMS.register("znakhar_coating_mor_2", () -> new ZnakharCoating(ZnakharCoating.Kind.MOR, 2)));
        ITEMS.put("coating_mor_3", ModItems.ITEMS.register("znakhar_coating_mor_3", () -> new ZnakharCoating(ZnakharCoating.Kind.MOR, 3)));
        ITEMS.put("coating_bleed", ModItems.ITEMS.register("znakhar_coating_bleed", () -> new ZnakharCoating(ZnakharCoating.Kind.BLEED, 1)));
        ITEMS.put("coating_bleed_2", ModItems.ITEMS.register("znakhar_coating_bleed_2", () -> new ZnakharCoating(ZnakharCoating.Kind.BLEED, 2)));
        ITEMS.put("coating_bleed_3", ModItems.ITEMS.register("znakhar_coating_bleed_3", () -> new ZnakharCoating(ZnakharCoating.Kind.BLEED, 3)));
        ITEMS.put("coating_exhaustion", ModItems.ITEMS.register("znakhar_coating_exhaustion", () -> new ZnakharCoating(ZnakharCoating.Kind.EXHAUSTION, 1)));
        ITEMS.put("coating_exhaustion_2", ModItems.ITEMS.register("znakhar_coating_exhaustion_2", () -> new ZnakharCoating(ZnakharCoating.Kind.EXHAUSTION, 2)));
        ITEMS.put("coating_exhaustion_3", ModItems.ITEMS.register("znakhar_coating_exhaustion_3", () -> new ZnakharCoating(ZnakharCoating.Kind.EXHAUSTION, 3)));
        ITEMS.put("coating_frost", ModItems.ITEMS.register("znakhar_coating_frost", () -> new ZnakharCoating(ZnakharCoating.Kind.FROST, 1)));
        ITEMS.put("coating_frost_2", ModItems.ITEMS.register("znakhar_coating_frost_2", () -> new ZnakharCoating(ZnakharCoating.Kind.FROST, 2)));
        ITEMS.put("coating_frost_3", ModItems.ITEMS.register("znakhar_coating_frost_3", () -> new ZnakharCoating(ZnakharCoating.Kind.FROST, 3)));
        ITEMS.put("ritual_needle", ModItems.ITEMS.register("znakhar_ritual_needle", ZnakharDolls.Needle::new));
        ITEMS.put("doll_blank", ModItems.ITEMS.register("znakhar_doll_blank", () -> new ZnakharDolls.Doll(false)));
        ITEMS.put("doll_bound", ModItems.ITEMS.register("znakhar_doll_bound", () -> new ZnakharDolls.Doll(true)));
        ITEMS.put("ritual_weakness", ModItems.ITEMS.register("znakhar_ritual_weakness", () -> new ZnakharDolls.Compound(ZnakharDolls.Kind.WEAKNESS)));
        ITEMS.put("ritual_immobility", ModItems.ITEMS.register("znakhar_ritual_immobility", () -> new ZnakharDolls.Compound(ZnakharDolls.Kind.IMMOBILITY)));
        ITEMS.put("ritual_hunger", ModItems.ITEMS.register("znakhar_ritual_hunger", () -> new ZnakharDolls.Compound(ZnakharDolls.Kind.HUNGER)));
        ITEMS.put("ritual_nightmare", ModItems.ITEMS.register("znakhar_ritual_nightmare", () -> new ZnakharDolls.Compound(ZnakharDolls.Kind.NIGHTMARE)));
        ITEMS.put("ritual_lift", ModItems.ITEMS.register("znakhar_ritual_lift", () -> new ZnakharDolls.Compound(ZnakharDolls.Kind.LIFT)));
        ITEMS.put("ritual_heal", ModItems.ITEMS.register("znakhar_ritual_heal", () -> new ZnakharDolls.Compound(ZnakharDolls.Kind.HEAL)));
        ITEMS.put("ritual_death", ModItems.ITEMS.register("znakhar_ritual_death", () -> new ZnakharDolls.Compound(ZnakharDolls.Kind.DEATH)));
        add("clay_vessel", "Глиняный сосуд", null, 0, 0, false);
        add("herbal_powder", "Травяной порошок", null, 0, 0, false);
        add("bone_powder", "Костный порошок", null, 0, 0, false);
        add("healing_extract", "Лечебный экстракт", null, 0, 0, false);
        add("berry_extract", "Ягодный экстракт", null, 0, 0, false);
        add("poison_concentrate", "Концентрат яда", null, 0, 0, false);
        add("cleansing_base", "Очищающая основа", null, 0, 0, false);
        add("ointment_base", "Мазевая основа", null, 0, 0, false);
        add("mystic_base", "Мистическая основа", null, 0, 0, false);
        add("blood_base", "Кровавая основа", null, 0, 0, false);
        add("bandage_heal", "Лечебный бинт", Effect.HEAL, 0, 0, false);
        add("bandage_food", "Питательная повязка", Effect.FOOD, 0, 0, false);
        add("bandage_cleanse", "Очищающая повязка", Effect.CLEANSE, 0, 0, false);
        add("bandage_guard", "Укрепляющая повязка", Effect.GUARD, 0, 0, false);
        add("bandage_swift", "Повязка проворства", Effect.SWIFT, 0, 0, false);
        add("bandage_warm", "Согревающая повязка", Effect.WARM, 0, 0, false);
        add("decoction_strength", "Отвар богатыря", Effect.STRENGTH, 0, 0, true);
        add("decoction_guard", "Отвар живучести", Effect.GUARD, 0, 0, true);
        add("decoction_swift", "Отвар проворства", Effect.SWIFT, 0, 0, true);
        add("decoction_cleanse", "Отвар очищения", Effect.CLEANSE, 0, 0, true);
        add("decoction_food", "Отвар насыщения", Effect.FOOD, 0, 0, true);
        add("vitality_1_1", "Отвар жизненной силы I/I", Effect.VITAL, 1, 1, true);
        add("vitality_1_2", "Отвар жизненной силы I/II", Effect.VITAL, 1, 2, true);
        add("vitality_1_3", "Отвар жизненной силы I/III", Effect.VITAL, 1, 3, true);
        add("vitality_1_4", "Отвар жизненной силы I/IV", Effect.VITAL, 1, 4, true);
        add("vitality_2_1", "Отвар жизненной силы II/I", Effect.VITAL, 2, 1, true);
        add("vitality_2_2", "Отвар жизненной силы II/II", Effect.VITAL, 2, 2, true);
        add("vitality_2_3", "Отвар жизненной силы II/III", Effect.VITAL, 2, 3, true);
        add("vitality_2_4", "Отвар жизненной силы II/IV", Effect.VITAL, 2, 4, true);
        add("vitality_3_1", "Отвар жизненной силы III/I", Effect.VITAL, 3, 1, true);
        add("vitality_3_2", "Отвар жизненной силы III/II", Effect.VITAL, 3, 2, true);
        add("vitality_3_3", "Отвар жизненной силы III/III", Effect.VITAL, 3, 3, true);
        add("vitality_3_4", "Отвар жизненной силы III/IV", Effect.VITAL, 3, 4, true);
        add("vitality_4_1", "Отвар жизненной силы IV/I", Effect.VITAL, 4, 1, true);
        add("vitality_4_2", "Отвар жизненной силы IV/II", Effect.VITAL, 4, 2, true);
        add("vitality_4_3", "Отвар жизненной силы IV/III", Effect.VITAL, 4, 3, true);
        add("vitality_4_4", "Отвар жизненной силы IV/IV", Effect.VITAL, 4, 4, true);
        ZnakharRelics.register(ITEMS);
        ZnakharJewelry.register(ITEMS);
        ITEMS.put("powder_protection",ModItems.ITEMS.register("znakhar_powder_protection",ZnakharSpecial.ProtectionPowder::new));
        ITEMS.put("staff_reflection",ModItems.ITEMS.register("znakhar_staff_reflection",ZnakharSpecial.ReflectionStaff::new));
    }
    private static void add(String id, String name, Effect effect, int power, int duration, boolean bottle) {
        ITEMS.put(id, ModItems.ITEMS.register("znakhar_" + id,
            () -> new ZnakharItem(id, name, effect, power, duration, bottle)));
    }
    public static Item item(String id) { return ITEMS.get(id).get(); }
    public static void init() {}
    private ZnakharContent() {}
}
