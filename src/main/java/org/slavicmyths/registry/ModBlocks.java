package org.slavicmyths.registry;

import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import org.slavicmyths.registry.ModItems;
import org.slavicmyths.SlavicMyths;

public final class ModBlocks {

    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(Registries.BLOCK, SlavicMyths.MOD_ID);
    public static final DeferredHolder<Block, Block> CLAY_GOLEM_TEMP=BLOCKS.register("clay_golem_temporary",()->new org.slavicmyths.badlands.ClayTemporaryBlock(BlockBehaviour.Properties.ofFullCopy(net.minecraft.world.level.block.Blocks.TERRACOTTA).strength(.7F).noLootTable()));
    public static final DeferredHolder<Block, Block> HEAT_BERRY_BUSH = BLOCKS.register("heat_berry_bush",()->new org.slavicmyths.farming.NetherPlant(0,plantProperties().randomTicks().noOcclusion()));
    public static final DeferredHolder<Block, Block> SERNICA_CROP = BLOCKS.register("sernica_crop",()->new org.slavicmyths.farming.NetherPlant(1,plantProperties().randomTicks().noOcclusion()));
    public static final DeferredHolder<Block, Block> COAL_PLUM_SAPLING = BLOCKS.register("coal_plum_sapling",()->new org.slavicmyths.farming.NetherPlant(2,plantProperties().randomTicks().noOcclusion()));
    public static final DeferredHolder<Block, Block> COAL_PLUM_LEAVES = BLOCKS.register("coal_plum_leaves",()->new org.slavicmyths.farming.NetherPlant(3,plantProperties().randomTicks().noOcclusion()));
    public static final DeferredHolder<Block, Block> CRIMSON_PEPPER_CROP = BLOCKS.register("crimson_pepper_crop",()->new org.slavicmyths.farming.CrimsonPepperCrop(plantProperties().randomTicks().noOcclusion()));
    public static final DeferredHolder<Block, Block> GARLIC_CROP = BLOCKS.register("garlic_crop", () -> new org.slavicmyths.farming.FoodCrop(plantProperties().randomTicks().noOcclusion(), () -> ModItems.GARLIC_CLOVE.get()));
    public static final DeferredHolder<Block, Block> HORSERADISH_CROP = BLOCKS.register("horseradish_crop", () -> new org.slavicmyths.farming.FoodCrop(plantProperties().randomTicks().noOcclusion(), () -> ModItems.HORSERADISH_CUTTING.get()));
    public static final DeferredHolder<Block, Block> BLACK_RADISH_CROP = BLOCKS.register("black_radish_crop", () -> new org.slavicmyths.farming.FoodCrop(plantProperties().randomTicks().noOcclusion(), () -> ModItems.BLACK_RADISH_SEEDS.get()));
    public static final DeferredHolder<Block, Block> MUSTARD_CROP = BLOCKS.register("mustard_crop", () -> new org.slavicmyths.farming.FoodCrop(plantProperties().randomTicks().noOcclusion(), () -> ModItems.MUSTARD_SEEDS.get()));
    public static final DeferredHolder<Block, Block> ONION_CROP = BLOCKS.register("onion_crop", () -> new org.slavicmyths.farming.FoodCrop(plantProperties().randomTicks().noOcclusion(), () -> ModItems.ONION_SET.get()));
    public static final DeferredHolder<Block, org.slavicmyths.morovoy.VioletFireBlock> VIOLET_FIRE = BLOCKS.register("violet_fire", () -> new org.slavicmyths.morovoy.VioletFireBlock(BlockBehaviour.Properties.of().noCollission().noOcclusion().replaceable().noLootTable().lightLevel(state -> 13).strength(0F)));
    public static final DeferredHolder<Block, Block> BAUK_HEAD = BLOCKS.register("bauk_head", () -> new org.slavicmyths.posad.boss.BaukHeadBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BROWN).strength(3F).sound(SoundType.BONE_BLOCK).noOcclusion().pushReaction(net.minecraft.world.level.material.PushReaction.BLOCK)));
    public static final DeferredHolder<Block,Block> SILVER_BLOCK=BLOCKS.register("silver_block",()->new Block(BlockBehaviour.Properties.ofFullCopy(net.minecraft.world.level.block.Blocks.IRON_BLOCK)));
    public static final DeferredHolder<Block,Block> PURIFIED_IRON_BLOCK=BLOCKS.register("purified_iron_block",()->new Block(BlockBehaviour.Properties.ofFullCopy(net.minecraft.world.level.block.Blocks.IRON_BLOCK).mapColor(MapColor.METAL).requiresCorrectToolForDrops()));
    public static final DeferredHolder<Block,Block> HARDENED_IRON_BLOCK=BLOCKS.register("hardened_iron_block",()->new Block(BlockBehaviour.Properties.ofFullCopy(net.minecraft.world.level.block.Blocks.IRON_BLOCK).mapColor(MapColor.COLOR_GRAY).requiresCorrectToolForDrops()));
    public static final DeferredHolder<Block,Block> PURIFIED_COPPER_BLOCK=BLOCKS.register("purified_copper_block",()->new Block(BlockBehaviour.Properties.ofFullCopy(net.minecraft.world.level.block.Blocks.IRON_BLOCK).mapColor(MapColor.COLOR_ORANGE).requiresCorrectToolForDrops()));
    public static final DeferredHolder<Block,Block> PERUNITE_BLOCK=BLOCKS.register("perunite_block",()->new Block(BlockBehaviour.Properties.ofFullCopy(net.minecraft.world.level.block.Blocks.IRON_BLOCK).mapColor(MapColor.COLOR_BLUE).requiresCorrectToolForDrops()));
    public static final DeferredHolder<Block,Block> ALATYR_BLOCK=BLOCKS.register("alatyr_block",()->new Block(BlockBehaviour.Properties.ofFullCopy(net.minecraft.world.level.block.Blocks.IRON_BLOCK).mapColor(MapColor.COLOR_LIGHT_GRAY).requiresCorrectToolForDrops()));
    public static final DeferredHolder<Block,Block> WINTER_STEEL_BLOCK=BLOCKS.register("winter_steel_block",()->new Block(BlockBehaviour.Properties.ofFullCopy(net.minecraft.world.level.block.Blocks.IRON_BLOCK).mapColor(MapColor.COLOR_LIGHT_BLUE).requiresCorrectToolForDrops()));
    public static final DeferredHolder<Block,Block> WINTER_ARMOR_BLOCK=BLOCKS.register("winter_armor_block",()->new Block(BlockBehaviour.Properties.ofFullCopy(net.minecraft.world.level.block.Blocks.IRON_BLOCK).mapColor(MapColor.COLOR_BLUE).requiresCorrectToolForDrops()));
    public static final DeferredHolder<Block,Block> FIERY_IRON_BLOCK=BLOCKS.register("fiery_iron_block",()->new Block(BlockBehaviour.Properties.ofFullCopy(net.minecraft.world.level.block.Blocks.IRON_BLOCK).mapColor(MapColor.COLOR_GRAY).requiresCorrectToolForDrops()));
    public static final DeferredHolder<Block,Block> FIERY_GOLD_BLOCK=BLOCKS.register("fiery_gold_block",()->new Block(BlockBehaviour.Properties.ofFullCopy(net.minecraft.world.level.block.Blocks.IRON_BLOCK).mapColor(MapColor.COLOR_YELLOW).requiresCorrectToolForDrops()));
    public static final DeferredHolder<Block,Block> STEPPE_BLOCK=BLOCKS.register("steppe_block",()->new Block(BlockBehaviour.Properties.ofFullCopy(net.minecraft.world.level.block.Blocks.IRON_BLOCK).mapColor(MapColor.COLOR_BROWN).requiresCorrectToolForDrops()));
    public static final DeferredHolder<Block,Block> MALACHITE_BRONZE_BLOCK=BLOCKS.register("malachite_bronze_block",()->new Block(BlockBehaviour.Properties.ofFullCopy(net.minecraft.world.level.block.Blocks.IRON_BLOCK).mapColor(MapColor.COLOR_GREEN).requiresCorrectToolForDrops()));
    public static final DeferredHolder<Block,Block> JASPER_STEEL_BLOCK=BLOCKS.register("jasper_steel_block",()->new Block(BlockBehaviour.Properties.ofFullCopy(net.minecraft.world.level.block.Blocks.IRON_BLOCK).mapColor(MapColor.COLOR_RED).requiresCorrectToolForDrops()));
    public static final DeferredHolder<Block,Block> AGATE_GOLD_BLOCK=BLOCKS.register("agate_gold_block",()->new Block(BlockBehaviour.Properties.ofFullCopy(net.minecraft.world.level.block.Blocks.IRON_BLOCK).mapColor(MapColor.COLOR_YELLOW).requiresCorrectToolForDrops()));
    public static final DeferredHolder<Block,Block> ANCIENT_SERPENT_STEEL_BLOCK=BLOCKS.register("ancient_serpent_steel_block",()->new Block(BlockBehaviour.Properties.ofFullCopy(net.minecraft.world.level.block.Blocks.IRON_BLOCK).mapColor(MapColor.COLOR_BLACK).requiresCorrectToolForDrops()));
    public static final DeferredHolder<Block,Block> CURSED_STEEL_BLOCK=BLOCKS.register("cursed_steel_block",()->new Block(BlockBehaviour.Properties.ofFullCopy(net.minecraft.world.level.block.Blocks.IRON_BLOCK).mapColor(MapColor.COLOR_CYAN).requiresCorrectToolForDrops()));
    public static final DeferredHolder<Block,Block> PLACH_TRAVA=BLOCKS.register("plach_trava",org.slavicmyths.volkolak.PlachTravaBlock::new);
    public static final DeferredHolder<Block,Block> CURSED_SKULL_CACHE=BLOCKS.register("cursed_skull_cache",org.slavicmyths.volkolak.SkullCacheBlock::new);

    public static final DeferredHolder<Block, Block> RYE_CROP = BLOCKS.register("rye_crop", () -> new org.slavicmyths.farming.FarmingCrop(plantProperties().randomTicks().noOcclusion(), () -> ModItems.RYE_SEEDS.get(), 1F));
    public static final DeferredHolder<Block, Block> BARLEY_CROP = BLOCKS.register("barley_crop", () -> new org.slavicmyths.farming.FarmingCrop(plantProperties().randomTicks().noOcclusion(), () -> ModItems.BARLEY_SEEDS.get(), 1F));
    public static final DeferredHolder<Block, Block> OAT_CROP = BLOCKS.register("oat_crop", () -> new org.slavicmyths.farming.FarmingCrop(plantProperties().randomTicks().noOcclusion(), () -> ModItems.OAT_SEEDS.get(), 1F));
    public static final DeferredHolder<Block, Block> TURNIP_CROP = BLOCKS.register("turnip_crop", () -> new org.slavicmyths.farming.FarmingCrop(plantProperties().randomTicks().noOcclusion(), () -> ModItems.TURNIP_SEEDS.get(), 1F));
    public static final DeferredHolder<Block, Block> CABBAGE_CROP = BLOCKS.register("cabbage_crop", () -> new org.slavicmyths.farming.FarmingCrop(plantProperties().randomTicks().noOcclusion(), () -> ModItems.CABBAGE_SEEDS.get(), .8F));
    public static final DeferredHolder<Block, Block> PEA_CROP = BLOCKS.register("pea_crop", () -> new org.slavicmyths.farming.FarmingCrop(plantProperties().randomTicks().noOcclusion(), () -> ModItems.PEA_SEEDS.get(), 1F));
    public static final DeferredHolder<Block, Block> FLAX_CROP = BLOCKS.register("flax_crop", () -> new org.slavicmyths.farming.FarmingCrop(plantProperties().randomTicks().noOcclusion(), () -> ModItems.FLAX_SEEDS.get(), .9F));

    // Wild plants: no growth state, random ticks, tile entities or scanning.
    public static final DeferredHolder<Block, Block> FLAX = BLOCKS.register("flax",
            () -> new WildPlantBlock(plantProperties()));
    public static final DeferredHolder<Block, Block> WORMWOOD = BLOCKS.register("wormwood",
            () -> new WildPlantBlock(plantProperties()));
    public static final DeferredHolder<Block, Block> ST_JOHNS_WORT = BLOCKS.register("st_johns_wort", () -> new WildPlantBlock(plantProperties()));
    public static final DeferredHolder<Block, Block> NETTLE = BLOCKS.register("nettle", () -> new WildPlantBlock(plantProperties()));
    public static final DeferredHolder<Block, Block> FIREWEED = BLOCKS.register("fireweed", () -> new WildPlantBlock(plantProperties()));
    public static final DeferredHolder<Block, Block> JUNIPER_BERRIES = BLOCKS.register("juniper_berries", () -> new WildPlantBlock(plantProperties()));
    public static final DeferredHolder<Block, Block> WILD_ALOE = BLOCKS.register("wild_aloe", () -> new WildPlantBlock(plantProperties().noOcclusion()));
    public static final DeferredHolder<Block, Block> RED_GRASS = BLOCKS.register("red_grass", () -> new WildPlantBlock(plantProperties().noOcclusion()));
    public static final DeferredHolder<Block, Block> ELEPHANT_GRASS = BLOCKS.register("elephant_grass", () -> new net.minecraft.world.level.block.DoublePlantBlock(plantProperties().noOcclusion()));
    public static final DeferredHolder<Block, Block> THORN_BUSH = BLOCKS.register("thorn_bush", () -> new WildPlantBlock(plantProperties().noOcclusion()));
    public static final DeferredHolder<Block, Block> KIWANO = BLOCKS.register("kiwano", () -> new WildPlantBlock(plantProperties().noOcclusion()));
    public static final DeferredHolder<Block, Block> WILD_SORGHUM = BLOCKS.register("wild_sorghum", () -> new WildPlantBlock(plantProperties().noOcclusion()));
    public static final DeferredHolder<Block, Block> PERUNITE_ORE = BLOCKS.register("perunite_ore",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(3.0F, 3.0F)
                    .sound(SoundType.STONE)
                    .requiresCorrectToolForDrops()));
    public static final DeferredHolder<Block, Block> SILVER_ORE = BLOCKS.register("silver_ore",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(3.0F).sound(SoundType.STONE)
                    .requiresCorrectToolForDrops()));
    public static final DeferredHolder<Block, Block> CARVED_OAK_PILLAR = BLOCKS.register("carved_oak_pillar",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(2.0F).sound(SoundType.WOOD)));
    public static final DeferredHolder<Block, Block> CARVED_BIRCH_PLANKS = BLOCKS.register("carved_birch_planks",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(2.0F).sound(SoundType.WOOD)));
    public static final DeferredHolder<Block, Block> CARVED_OAK_BLOCK = BLOCKS.register("carved_oak_block",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(2.0F).sound(SoundType.WOOD)));
    public static final DeferredHolder<Block, Block> STRAW_BLOCK = BLOCKS.register("straw_block",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.GRASS).strength(0.5F).sound(SoundType.GRASS)));
    public static final DeferredHolder<Block, Block> AMBER_BLOCK = BLOCKS.register("amber_block",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(1.5F).sound(SoundType.GLASS)));
    public static final DeferredHolder<Block, Block> RITUAL_CANDLE = BLOCKS.register("ritual_candle",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.NONE).noOcclusion().noCollission().strength(0.2F)
                    .sound(SoundType.WOOL).lightLevel(s -> 10)));
    public static final DeferredHolder<Block, Block> WALL_CARVING = BLOCKS.register("wall_carving",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(1.0F).sound(SoundType.WOOD)));

    private static BlockBehaviour.Properties plantProperties() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).noCollission().instabreak().sound(SoundType.GRASS);
    }

    public static final DeferredHolder<Block, Block> HEARTH = BLOCKS.register("hearth", () -> new org.slavicmyths.block.HearthBlock(
            BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(2.5F).sound(SoundType.STONE).lightLevel(s -> 7).noOcclusion()));
    public static final DeferredHolder<Block, Block> ANCIENT_IDOL = BLOCKS.register("ancient_idol", () -> new org.slavicmyths.block.IdolBlock(
            BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(3.0F).sound(SoundType.WOOD).noOcclusion()));
    public static final DeferredHolder<Block, Block> ALTAR = BLOCKS.register("altar", () -> new org.slavicmyths.block.AltarBlock(
            BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(3.0F).sound(SoundType.STONE).noOcclusion()));

    public static final DeferredHolder<Block, Block> BATH_STOVE = BLOCKS.register("bath_stove", () -> new org.slavicmyths.block.BathStoveBlock(BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(3).sound(SoundType.STONE).noOcclusion().lightLevel(s -> 4)));
    public static final DeferredHolder<Block, Block> WOODEN_TUB = BLOCKS.register("wooden_tub", () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(2).sound(SoundType.WOOD).noOcclusion()));
    public static final DeferredHolder<Block, Block> PATH_STONE = BLOCKS.register("path_stone", () -> new org.slavicmyths.rpg.RpgBlock(BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(3.5F).sound(SoundType.STONE).noOcclusion(),false));
    public static final DeferredHolder<Block, Block> RUNIC_ANVIL = BLOCKS.register("runic_anvil", () -> new org.slavicmyths.rpg.RpgBlock(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(4F).sound(SoundType.ANVIL).noOcclusion(),true));
    public static final DeferredHolder<Block, Block> RASPBERRY_BUSH=BLOCKS.register("raspberry_bush",()->new org.slavicmyths.block.FolkBerryBush(true));
    public static final DeferredHolder<Block, Block> BLUEBERRY_BUSH=BLOCKS.register("blueberry_bush",()->new org.slavicmyths.block.FolkBerryBush(false));
    public static final DeferredHolder<Block, Block> KITCHEN_TABLE=BLOCKS.register("kitchen_table",org.slavicmyths.block.KitchenTableBlock::new);
    public static final DeferredHolder<Block, Block> SKATERT=BLOCKS.register("skatert",org.slavicmyths.artifact.SkatertBlock::new);
    public static final DeferredHolder<Block, Block> FISHING_NET=BLOCKS.register("fishing_net",org.slavicmyths.water.FishingNetBlock::new);
    public static final DeferredHolder<Block, Block> REED=BLOCKS.register("reed",org.slavicmyths.water.ReedBlock::new);
    public static final DeferredHolder<Block, Block> WATER_GRASS=BLOCKS.register("water_grass",()->new net.minecraft.world.level.block.SeagrassBlock(BlockBehaviour.Properties.of().mapColor(MapColor.WATER).noCollission().instabreak().sound(SoundType.WET_GRASS)));
    public static final DeferredHolder<Block, Block> WHITE_LILY=BLOCKS.register("white_lily",()->new net.minecraft.world.level.block.WaterlilyBlock(BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).noCollission().instabreak().sound(SoundType.LILY_PAD)));
    public static final DeferredHolder<Block, Block> POOL_STONE=BLOCKS.register("pool_stone",org.slavicmyths.depth.PoolStoneBlock::new);
    public static final DeferredHolder<Block, Block> ARMORER_TABLE=BLOCKS.register("armorer_table",org.slavicmyths.armorer.ArmorerBlock::new);
    public static final DeferredHolder<Block, Block> BURIAL_COFFIN=BLOCKS.register("burial_log_coffin",org.slavicmyths.kurgan.BurialCoffinBlock::new);
    private static final class WildPlantBlock extends BushBlock {
        private static final com.mojang.serialization.MapCodec<WildPlantBlock> CODEC = simpleCodec(WildPlantBlock::new);
        private WildPlantBlock(BlockBehaviour.Properties properties) { super(properties); }
        @Override protected com.mojang.serialization.MapCodec<WildPlantBlock> codec() { return CODEC; }
    }
    private ModBlocks() { }
 public static final DeferredHolder<Block, Block> YAGA_CAULDRON=BLOCKS.register("yaga_cauldron",org.slavicmyths.yaga.YagaCauldronBlock::new);
 public static final DeferredHolder<Block, Block> YAGA_DRIED_HERBS=BLOCKS.register("yaga_dried_herbs",()->new Block(BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).strength(-1,3600000).noCollission().noOcclusion().noLootTable()));
 public static final DeferredHolder<Block, Block> YAGA_BONE_CHARM=BLOCKS.register("yaga_bone_charm",()->new Block(BlockBehaviour.Properties.of().mapColor(MapColor.NONE).strength(-1,3600000).noCollission().noOcclusion().noLootTable()));
 public static final DeferredHolder<Block, Block> YAGA_CHICKEN_LEG=BLOCKS.register("yaga_chicken_leg",org.slavicmyths.yaga.YagaLegBlock::new);
}
