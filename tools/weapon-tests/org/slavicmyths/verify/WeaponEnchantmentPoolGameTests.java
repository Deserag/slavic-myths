package org.slavicmyths.verify;

import com.mojang.logging.LogUtils;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.EnchantmentMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EnchantingTableBlock;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder("slavicmyths_weapon_architecture")
@PrefixGameTestTemplate(false)
public final class WeaponEnchantmentPoolGameTests {
    @GameTest(template="empty")
    public static void enchantingTableOffersTheCorrectWeaponFamilies(GameTestHelper test) {
        var enchantments = test.getLevel().registryAccess().registryOrThrow(Registries.ENCHANTMENT);
        var table = enchantments.getTag(EnchantmentTags.IN_ENCHANTING_TABLE).orElseThrow();
        record Family(List<String> ids, Set<String> required, Set<String> forbidden) {}
        var families = List.of(
            new Family(List.of("tugarin_sword", "ancient_carolingian_sword", "restored_carolingian_sword", "zhara_sword", "trophy_kalin_sabre"),
                Set.of("sharpness", "looting", "fire_aspect", "sweeping_edge"), Set.of("power", "efficiency", "mending")),
            new Family(List.of("iron_spear", "ancient_spear", "nine_mor_spear", "club", "ataman_flail", "badlands_mace", "desert_glass_blade", "captain_sabre", "end_kladenets", "gneteya_great_hammer", "lomeya_hammer", "neveya_scythe"),
                Set.of("sharpness", "looting"), Set.of("sweeping_edge", "power", "mending")),
            new Family(List.of("battle_axe", "desert_axe", "zhara_axe", "nine_mor_axe"),
                Set.of("efficiency", "fortune"), Set.of("sharpness", "power", "mending")),
            new Family(List.of("short_bow", "finist_bow", "polkan_bow", "div_bow", "badlands_bow", "empowered_infernal_bow"),
                Set.of("power", "punch", "infinity"), Set.of("sharpness", "piercing", "mending")),
            new Family(List.of("serpent_crossbow", "ice_crossbow", "steppe_crossbow", "badlands_crossbow"),
                Set.of("piercing", "quick_charge", "multishot"), Set.of("power", "sharpness", "mending")),
            new Family(List.of("pharaohka_trident"),
                Set.of("loyalty", "impaling"), Set.of("sharpness", "power", "mending")));
        for (var family : families) for (String id : family.ids()) {
            var item = BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("slavicmyths", id));
            var stack = new ItemStack(item);
            test.assertTrue(!stack.isEmpty() && item.getEnchantmentValue() > 0 && stack.isEnchantable(), id + " cannot enter the table");
            var actual = new HashSet<String>();
            for (int level = 1; level <= 50; level++) {
                for (var result : EnchantmentHelper.getAvailableEnchantmentResults(level, stack, table.stream())) {
                    actual.add(result.enchantment.unwrapKey().orElseThrow().location().getPath());
                }
            }
            test.assertTrue(actual.containsAll(family.required()), id + " missing table enchantment: " + actual);
            test.assertTrue(Collections.disjoint(actual, family.forbidden()), id + " received an unrelated enchantment: " + actual);
        }
        var axe = new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("slavicmyths", "zhara_axe")));
        var sharpness = enchantments.getHolderOrThrow(Enchantments.SHARPNESS);
        test.assertTrue(axe.getItem().supportsEnchantment(axe, sharpness) && !axe.getItem().isPrimaryItemFor(axe, sharpness), "The axe must accept a Sharpness book without rolling Sharpness at the table");
        var harpoonAmmo = new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("slavicmyths", "storm_harpoon")));
        test.assertTrue(harpoonAmmo.getMaxStackSize() > 1 && !harpoonAmmo.isEnchantable(), "Consumable harpoon ammunition must stay stackable and outside the table pool");
        test.succeed();
    }

    @GameTest(template="empty")
    public static void enchantingTableOffersAndAppliesWeaponEnchantments(GameTestHelper test) {
        var level = test.getLevel();
        var tablePos = test.absolutePos(new BlockPos(0, 12, 0));
        level.setBlockAndUpdate(tablePos, Blocks.ENCHANTING_TABLE.defaultBlockState());
        for (var offset : EnchantingTableBlock.BOOKSHELF_OFFSETS.subList(0, 15)) {
            level.setBlockAndUpdate(tablePos.offset(offset), Blocks.BOOKSHELF.defaultBlockState());
        }

        var registry = level.registryAccess().registryOrThrow(Registries.ENCHANTMENT);
        var enchantmentIds = registry.asHolderIdMap();
        var player = test.makeMockPlayer(GameType.SURVIVAL);
        var access = ContainerLevelAccess.create(level, tablePos);
        var examples = Map.of(
            "tugarin_sword", Enchantments.SHARPNESS,
            "iron_spear", Enchantments.LOOTING,
            "gneteya_great_hammer", Enchantments.SHARPNESS,
            "zhara_axe", Enchantments.EFFICIENCY,
            "badlands_bow", Enchantments.POWER,
            "badlands_crossbow", Enchantments.QUICK_CHARGE,
            "pharaohka_trident", Enchantments.IMPALING
        );
        for (var entry : examples.entrySet()) {
            String id = entry.getKey();
            var item = BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("slavicmyths", id));
            var enchantment = registry.getHolderOrThrow(entry.getValue());
            boolean applied = false;
            for (int seed = 0; seed < 256 && !applied; seed++) {
                player.getRandom().setSeed(seed);
                player.onEnchantmentPerformed(ItemStack.EMPTY, 0);
                var menu = new EnchantmentMenu(1, player.getInventory(), access);
                menu.getSlot(0).set(new ItemStack(item));
                test.assertTrue(menu.costs[2] == 30, "The table must offer a level 30 enchantment");
                if (menu.enchantClue[2] != enchantmentIds.getId(enchantment)) continue;

                player.experienceLevel = 30;
                menu.getSlot(1).set(new ItemStack(Items.LAPIS_LAZULI, 3));
                test.assertTrue(menu.clickMenuButton(player, 2), id + " enchantment offer could not be selected");
                int enchantmentLevel = menu.getSlot(0).getItem().getEnchantments().getLevel(enchantment);
                test.assertTrue(enchantmentLevel > 0, id + " did not receive its displayed enchantment");
                test.assertTrue(menu.getSlot(1).getItem().isEmpty() && player.experienceLevel == 27, id + " had incorrect cost");
                LogUtils.getLogger().info("Enchanting table level 30: {} -> {} {}", id, entry.getValue().location(), enchantmentLevel);
                applied = true;
            }
            test.assertTrue(applied, id + " never offered " + entry.getValue().location());
        }
        test.succeed();
    }
}
