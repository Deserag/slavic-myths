package org.slavicmyths.dozhinnik;

import org.slavicmyths.entity.boss.seasonal.dozhinnik.DozhinnikBoss;

import net.minecraft.world.entity.*;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.registry.ModBlocks;
import org.slavicmyths.registry.ModEntities;
import static org.slavicmyths.dozhinnik.DozhinnikRules.Material;
public final class DozhinnikContent {
 public static final DeferredHolder<EntityType<?>,EntityType<DozhinnikBoss>> BOSS=ModEntities.ENTITIES.register("dozhinnik",()->EntityType.Builder.of(DozhinnikBoss::new,MobCategory.MONSTER).sized(1.05F,1.5F).clientTrackingRange(16).updateInterval(2).build("slavicmyths:dozhinnik"));
 public static final DeferredHolder<Block,Block> LOG=ModBlocks.BLOCKS.register("dozhinnik_log",()->solid(2));
 public static final DeferredHolder<Block,Block> STONE=ModBlocks.BLOCKS.register("dozhinnik_stone",()->solid(1.8F));
 public static final DeferredHolder<Block,Block> EARTH=ModBlocks.BLOCKS.register("dozhinnik_earth",()->solid(.7F));
 public static final DeferredHolder<Block,Block> VINE=ModBlocks.BLOCKS.register("dozhinnik_vine",()->new Block(BlockBehaviour.Properties.of().strength(.35F).noCollission().noOcclusion().noLootTable().pushReaction(PushReaction.BLOCK)));
 private static Block solid(float hard){return new Block(BlockBehaviour.Properties.of().strength(hard,6).noLootTable().pushReaction(PushReaction.BLOCK));}
 public static Block block(Material m){return switch(m){case LOG->LOG.get();case STONE->STONE.get();case EARTH->EARTH.get();case VINE->VINE.get();};}
 public static boolean temporary(Block b){return b==LOG.get()||b==STONE.get()||b==EARTH.get()||b==VINE.get();}
 public static void init(){}
 private DozhinnikContent(){}
}
