package org.slavicmyths.znakharstvo;

import java.util.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.*;

public final class ZnakharRecipes {
    public enum CatalystMode { KEEP, CONSUME, DAMAGE }
    public record Part(String id, int count, CatalystMode mode) {
        public boolean matches(ItemStack stack) { return !stack.isEmpty() && BuiltInRegistries.ITEM.getKey(stack.getItem()).toString().equals(id); }
        public ItemStack stack() { return new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse(id)), count); }
    }
    public record Recipe(String id, int count, List<Part> input, List<Part> catalysts) {
        public ItemStack result() { return new ItemStack(ZnakharContent.item(id), count); }
    }
    private static final List<Recipe> RECIPES = new ArrayList<>();
    static {
        recipe("coating_poison", 1, "slavicmyths:cloth_bag,slavicmyths:znakhar_poison_concentrate,minecraft:spider_eye", "");
        recipe("coating_paralysis", 1, "slavicmyths:cloth_bag,slavicmyths:znakhar_poison_concentrate,minecraft:slime_ball,minecraft:poisonous_potato", "");
        recipe("coating_weakness", 1, "slavicmyths:cloth_bag,slavicmyths:znakhar_poison_concentrate,minecraft:red_mushroom,slavicmyths:ground_wormwood", "");
        recipe("staff_heal", 1, "minecraft:stick*3,slavicmyths:amber,slavicmyths:znakhar_healing_extract", "");
        recipe("charge_heal", 2, "slavicmyths:znakhar_healing_extract,minecraft:honey_bottle", "");
        recipe("staff_cleanse", 1, "minecraft:stick*3,minecraft:amethyst_shard,slavicmyths:znakhar_cleansing_base", "");
        recipe("charge_cleanse", 2, "slavicmyths:znakhar_cleansing_base,minecraft:amethyst_shard", "");
        recipe("staff_vital", 1, "minecraft:stick*3,slavicmyths:fern_flower,slavicmyths:honey_infusion", "");
        recipe("charge_vital", 2, "slavicmyths:znakhar_vitality_1_1,minecraft:glowstone_dust", "");
        recipe("coating_poison_2", 1, "slavicmyths:znakhar_coating_poison,slavicmyths:znakhar_poison_concentrate,minecraft:glowstone_dust", "");
        recipe("coating_poison_3", 1, "slavicmyths:znakhar_coating_poison_2,slavicmyths:znakhar_poison_concentrate,slavicmyths:nav_essence", "slavicmyths:leshy_heart");
        recipe("coating_paralysis_2", 1, "slavicmyths:znakhar_coating_paralysis,slavicmyths:znakhar_poison_concentrate,minecraft:glowstone_dust", "");
        recipe("coating_paralysis_3", 1, "slavicmyths:znakhar_coating_paralysis_2,slavicmyths:znakhar_poison_concentrate,slavicmyths:nav_essence", "slavicmyths:leshy_heart");
        recipe("coating_weakness_2", 1, "slavicmyths:znakhar_coating_weakness,slavicmyths:znakhar_poison_concentrate,minecraft:glowstone_dust", "");
        recipe("coating_weakness_3", 1, "slavicmyths:znakhar_coating_weakness_2,slavicmyths:znakhar_poison_concentrate,slavicmyths:nav_essence", "slavicmyths:leshy_heart");
        recipe("coating_necrotic", 1, "slavicmyths:cloth_bag,slavicmyths:znakhar_poison_concentrate,minecraft:rotten_flesh,slavicmyths:upyr_fang", "");
        recipe("coating_necrotic_2", 1, "slavicmyths:znakhar_coating_necrotic,slavicmyths:znakhar_poison_concentrate,minecraft:glowstone_dust", "");
        recipe("coating_necrotic_3", 1, "slavicmyths:znakhar_coating_necrotic_2,slavicmyths:znakhar_poison_concentrate,slavicmyths:nav_essence", "slavicmyths:leshy_heart");
        recipe("coating_sleep", 1, "slavicmyths:cloth_bag,slavicmyths:znakhar_poison_concentrate,slavicmyths:pasque_flower", "");
        recipe("coating_sleep_2", 1, "slavicmyths:znakhar_coating_sleep,slavicmyths:znakhar_poison_concentrate,minecraft:glowstone_dust", "");
        recipe("coating_sleep_3", 1, "slavicmyths:znakhar_coating_sleep_2,slavicmyths:znakhar_poison_concentrate,slavicmyths:nav_essence", "slavicmyths:leshy_heart");
        recipe("coating_mor", 1, "slavicmyths:cloth_bag,slavicmyths:znakhar_poison_concentrate,slavicmyths:mor_dust,slavicmyths:nav_essence", "");
        recipe("coating_mor_2", 1, "slavicmyths:znakhar_coating_mor,slavicmyths:znakhar_poison_concentrate,minecraft:glowstone_dust", "");
        recipe("coating_mor_3", 1, "slavicmyths:znakhar_coating_mor_2,slavicmyths:znakhar_poison_concentrate,slavicmyths:nav_essence", "slavicmyths:leshy_heart");
        recipe("coating_bleed", 1, "slavicmyths:cloth_bag,slavicmyths:znakhar_poison_concentrate,slavicmyths:znakhar_bone_powder,slavicmyths:upyr_fang", "");
        recipe("coating_bleed_2", 1, "slavicmyths:znakhar_coating_bleed,slavicmyths:znakhar_poison_concentrate,minecraft:glowstone_dust", "");
        recipe("coating_bleed_3", 1, "slavicmyths:znakhar_coating_bleed_2,slavicmyths:znakhar_poison_concentrate,slavicmyths:nav_essence", "slavicmyths:leshy_heart");
        recipe("coating_exhaustion", 1, "slavicmyths:cloth_bag,slavicmyths:znakhar_poison_concentrate,slavicmyths:ground_wormwood", "");
        recipe("coating_exhaustion_2", 1, "slavicmyths:znakhar_coating_exhaustion,slavicmyths:znakhar_poison_concentrate,minecraft:glowstone_dust", "");
        recipe("coating_exhaustion_3", 1, "slavicmyths:znakhar_coating_exhaustion_2,slavicmyths:znakhar_poison_concentrate,slavicmyths:nav_essence", "slavicmyths:leshy_heart");
        recipe("coating_frost", 1, "slavicmyths:cloth_bag,slavicmyths:znakhar_poison_concentrate,minecraft:snowball,minecraft:ice", "");
        recipe("coating_frost_2", 1, "slavicmyths:znakhar_coating_frost,slavicmyths:znakhar_poison_concentrate,minecraft:glowstone_dust", "");
        recipe("coating_frost_3", 1, "slavicmyths:znakhar_coating_frost_2,slavicmyths:znakhar_poison_concentrate,slavicmyths:nav_essence", "slavicmyths:leshy_heart");
        recipe("ritual_needle", 1, "minecraft:iron_ingot,minecraft:copper_ingot", "");
        recipe("doll_blank", 1, "slavicmyths:linen_cloth*2,slavicmyths:linen_thread*2,minecraft:wheat", "");
        recipe("doll_bound", 1, "slavicmyths:znakhar_doll_blank", "slavicmyths:znakhar_ritual_needle");
        recipe("ritual_weakness", 1, "slavicmyths:ground_wormwood,minecraft:rotten_flesh,slavicmyths:cloth_bag", "");
        recipe("ritual_immobility", 1, "minecraft:slime_ball,slavicmyths:znakhar_coating_paralysis,slavicmyths:cloth_bag", "");
        recipe("ritual_hunger", 1, "slavicmyths:znakhar_coating_exhaustion,minecraft:rotten_flesh,slavicmyths:cloth_bag", "");
        recipe("ritual_nightmare", 1, "slavicmyths:ghost_fungus,slavicmyths:nav_essence,slavicmyths:cloth_bag", "");
        recipe("ritual_lift", 1, "minecraft:breeze_rod,slavicmyths:znakhar_mystic_base,slavicmyths:cloth_bag", "");
        recipe("ritual_heal", 1, "slavicmyths:znakhar_healing_extract,slavicmyths:honey_infusion,slavicmyths:cloth_bag", "");
        recipe("ritual_death", 1, "slavicmyths:znakhar_coating_mor_3,slavicmyths:znakhar_mystic_base,slavicmyths:cloth_bag", "slavicmyths:nine_mor_heart");
        recipe("template_vitality", 1, "minecraft:paper,slavicmyths:amber,slavicmyths:znakhar_vitality_1_1", "");
        recipe("template_vampirism", 1, "minecraft:paper,slavicmyths:upyr_fang,slavicmyths:znakhar_blood_base", "");
        recipe("template_cleansing", 1, "minecraft:paper,minecraft:amethyst_shard,slavicmyths:znakhar_cleansing_base", "");
        recipe("template_healer", 1, "minecraft:paper,slavicmyths:living_root,slavicmyths:znakhar_healing_extract", "");
        recipe("template_poisoner", 1, "minecraft:paper,minecraft:spider_eye,slavicmyths:znakhar_poison_concentrate", "");
        recipe("template_last_chance", 1, "minecraft:paper,minecraft:ghast_tear,slavicmyths:znakhar_mystic_base", "");
        recipe("herbal_powder", 2, "slavicmyths:chamomile,slavicmyths:yarrow", "");
        recipe("bone_powder", 2, "minecraft:bone", "");
        recipe("healing_extract", 1, "slavicmyths:chamomile,slavicmyths:yarrow,slavicmyths:wild_aloe,slavicmyths:znakhar_clay_vessel", "");
        recipe("berry_extract", 1, "slavicmyths:blueberry,slavicmyths:cranberry,slavicmyths:lingonberry,slavicmyths:znakhar_clay_vessel", "");
        recipe("poison_concentrate", 1, "minecraft:spider_eye*2,slavicmyths:ground_wormwood,slavicmyths:znakhar_clay_vessel", "");
        recipe("ointment_base", 2, "slavicmyths:animal_fat*2,slavicmyths:znakhar_healing_extract", "");
        recipe("cleansing_base", 2, "minecraft:milk_bucket,minecraft:honey_bottle,slavicmyths:garlic", "");
        recipe("blood_base", 2, "minecraft:rotten_flesh*2,slavicmyths:znakhar_berry_extract,minecraft:water_bucket", "");
        recipe("mystic_base", 1, "slavicmyths:nav_essence,slavicmyths:ghost_fungus,slavicmyths:znakhar_clay_vessel", "");
        recipe("bandage_heal", 2, "slavicmyths:linen_cloth,slavicmyths:znakhar_healing_extract", "");
        recipe("bandage_food", 2, "slavicmyths:linen_cloth,minecraft:honey_bottle,slavicmyths:znakhar_berry_extract", "");
        recipe("bandage_cleanse", 2, "slavicmyths:linen_cloth,slavicmyths:znakhar_cleansing_base", "");
        recipe("bandage_guard", 2, "slavicmyths:linen_cloth,slavicmyths:znakhar_bone_powder", "");
        recipe("bandage_swift", 2, "slavicmyths:linen_cloth,minecraft:sugar,slavicmyths:znakhar_decoction_swift", "");
        recipe("bandage_warm", 2, "slavicmyths:linen_cloth,slavicmyths:animal_fat,slavicmyths:black_pepper", "");
        recipe("decoction_strength", 1, "slavicmyths:znakhar_bone_powder,slavicmyths:garlic,minecraft:blaze_powder,slavicmyths:znakhar_clay_vessel", "");
        recipe("decoction_guard", 1, "slavicmyths:znakhar_bone_powder,slavicmyths:animal_fat,slavicmyths:black_radish,slavicmyths:znakhar_clay_vessel", "");
        recipe("decoction_swift", 1, "minecraft:sugar,minecraft:rabbit_foot,slavicmyths:yarrow,slavicmyths:znakhar_clay_vessel", "");
        recipe("decoction_cleanse", 1, "slavicmyths:znakhar_cleansing_base,slavicmyths:chamomile,slavicmyths:znakhar_clay_vessel", "");
        recipe("decoction_food", 1, "slavicmyths:honey_infusion,slavicmyths:znakhar_berry_extract,slavicmyths:barley_grain", "");
        recipe("vitality_1_1", 1, "slavicmyths:honey_infusion,slavicmyths:nettle,slavicmyths:znakhar_healing_extract", "");
        recipe("vitality_1_2", 1, "slavicmyths:znakhar_vitality_1_1,minecraft:redstone,minecraft:honey_bottle", "");
        recipe("vitality_1_3", 1, "slavicmyths:znakhar_vitality_1_2,minecraft:redstone,slavicmyths:juniper_berries", "");
        recipe("vitality_1_4", 1, "slavicmyths:znakhar_vitality_1_3,slavicmyths:nav_essence", "slavicmyths:leshy_heart");
        recipe("vitality_2_1", 1, "slavicmyths:znakhar_vitality_1_1,minecraft:glowstone_dust,slavicmyths:znakhar_healing_extract", "");
        recipe("vitality_2_2", 1, "slavicmyths:znakhar_vitality_1_2,minecraft:glowstone_dust,slavicmyths:znakhar_healing_extract", "");
        recipe("vitality_2_2", 1, "slavicmyths:znakhar_vitality_2_1,minecraft:redstone,minecraft:honey_bottle", "");
        recipe("vitality_2_3", 1, "slavicmyths:znakhar_vitality_1_3,minecraft:glowstone_dust,slavicmyths:znakhar_healing_extract", "");
        recipe("vitality_2_3", 1, "slavicmyths:znakhar_vitality_2_2,minecraft:redstone,slavicmyths:juniper_berries", "");
        recipe("vitality_2_4", 1, "slavicmyths:znakhar_vitality_1_4,minecraft:glowstone_dust,slavicmyths:znakhar_healing_extract", "");
        recipe("vitality_2_4", 1, "slavicmyths:znakhar_vitality_2_3,slavicmyths:nav_essence", "slavicmyths:leshy_heart");
        recipe("vitality_3_1", 1, "slavicmyths:znakhar_vitality_2_1,minecraft:ghast_tear,slavicmyths:living_root", "");
        recipe("vitality_3_2", 1, "slavicmyths:znakhar_vitality_2_2,minecraft:ghast_tear,slavicmyths:living_root", "");
        recipe("vitality_3_2", 1, "slavicmyths:znakhar_vitality_3_1,minecraft:redstone,minecraft:honey_bottle", "");
        recipe("vitality_3_3", 1, "slavicmyths:znakhar_vitality_2_3,minecraft:ghast_tear,slavicmyths:living_root", "");
        recipe("vitality_3_3", 1, "slavicmyths:znakhar_vitality_3_2,minecraft:redstone,slavicmyths:juniper_berries", "");
        recipe("vitality_3_4", 1, "slavicmyths:znakhar_vitality_2_4,minecraft:ghast_tear,slavicmyths:living_root", "");
        recipe("vitality_3_4", 1, "slavicmyths:znakhar_vitality_3_3,slavicmyths:nav_essence", "slavicmyths:leshy_heart");
        recipe("vitality_4_1", 1, "slavicmyths:znakhar_vitality_3_1,slavicmyths:znakhar_mystic_base", "slavicmyths:leshy_heart");
        recipe("vitality_4_2", 1, "slavicmyths:znakhar_vitality_3_2,slavicmyths:znakhar_mystic_base", "slavicmyths:leshy_heart");
        recipe("vitality_4_2", 1, "slavicmyths:znakhar_vitality_4_1,minecraft:redstone,minecraft:honey_bottle", "");
        recipe("vitality_4_3", 1, "slavicmyths:znakhar_vitality_3_3,slavicmyths:znakhar_mystic_base", "slavicmyths:leshy_heart");
        recipe("vitality_4_3", 1, "slavicmyths:znakhar_vitality_4_2,minecraft:redstone,slavicmyths:juniper_berries", "");
        recipe("vitality_4_4", 1, "slavicmyths:znakhar_vitality_3_4,slavicmyths:znakhar_mystic_base", "slavicmyths:leshy_heart");
        recipe("vitality_4_4", 1, "slavicmyths:znakhar_vitality_4_3,slavicmyths:nav_essence", "slavicmyths:leshy_heart");
        recipe("relic_last_breath", 1, "slavicmyths:amber,minecraft:ghast_tear,slavicmyths:znakhar_healing_extract", "");
        recipe("relic_cleanse", 1, "slavicmyths:amber,slavicmyths:znakhar_cleansing_base,minecraft:amethyst_shard", "");
        recipe("relic_food", 1, "slavicmyths:amber,slavicmyths:znakhar_decoction_food,minecraft:honey_bottle", "");
        recipe("relic_blood", 1, "slavicmyths:amber,slavicmyths:upyr_fang,slavicmyths:znakhar_blood_base", "");
        recipe("relic_guard", 1, "slavicmyths:amber,slavicmyths:znakhar_bone_powder,minecraft:slime_ball", "");
        recipe("relic_ghost", 1, "slavicmyths:amber,slavicmyths:nav_essence,slavicmyths:ghost_fungus", "");
        recipe("powder_protection", 2, "slavicmyths:znakhar_herbal_powder,slavicmyths:znakhar_cleansing_base,slavicmyths:znakhar_poison_concentrate,minecraft:glowstone_dust", "");
        recipe("staff_reflection", 1, "slavicmyths:znakhar_staff_cleanse,slavicmyths:nine_mor_heart,slavicmyths:znakhar_mystic_base,minecraft:amethyst_shard*3", "slavicmyths:leshy_heart");
        recipe("herbal_powder", 2, "slavicmyths:st_johns_wort,slavicmyths:nettle", "minecraft:shears@DAMAGE");
        recipe("ointment_base", 2, "slavicmyths:animal_fat,slavicmyths:wild_aloe", "minecraft:honey_bottle@CONSUME");
    }
    public static final List<String> CATEGORIES=List.of("Заготовки","Отвары","Повязки","Яды","Посохи","Обереги","Обряды","Украшения");
    public static int category(Recipe r){return ZnakharCatalog.category(r.id());}
    public static String station(Recipe r) {
        return switch(r.id()) {
            case "healing_extract","berry_extract" -> "Пресс";
            case "blood_base","poison_concentrate" -> "Котёл";
            case "cleansing_base" -> "Чан";
            default -> "";
        };
    }
    public static boolean valid(Recipe r) {
        return ZnakharContent.ITEMS.containsKey(r.id())&&r.input().stream().allMatch(p->!p.stack().isEmpty())
            &&r.catalysts().stream().allMatch(p->!p.stack().isEmpty());
    }
    public static List<Recipe> all() { return Collections.unmodifiableList(RECIPES); }
    private static List<Part> parts(String value) {
        if (value.isEmpty()) return List.of();
        return Arrays.stream(value.split(",")).map(s -> {
            String[] mode = s.split("@");
            String[] split = mode[0].split("\\*");
            return new Part(split[0], split.length == 1 ? 1 : Integer.parseInt(split[1]), mode.length == 1 ? CatalystMode.KEEP : CatalystMode.valueOf(mode[1]));
        }).toList();
    }
    private static void recipe(String id, int count, String input, String catalysts) {
        RECIPES.add(new Recipe(id, count, parts(input), parts(catalysts)));
    }
    private ZnakharRecipes() {}
}
