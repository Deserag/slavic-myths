package org.slavicmyths.morovoy;

import org.slavicmyths.world.structures.StructureRegistry;

import org.slavicmyths.world.biomes.BiomeTagCatalog;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.neoforged.neoforge.registries.DeferredHolder;

/** Arena-only registration. Boss entity, loot and quests are deliberately absent. */
public final class MorovoyArenaWorldgen {
 public static ResourceLocation id(String path){return ResourceLocation.fromNamespaceAndPath("slavicmyths",path);}
 public static final TagKey<Biome> BIOMES=BiomeTagCatalog.MOROVOY_ARENA;
 public static final DeferredHolder<StructureType<?>,StructureType<MorovoyArenaStructure>> STRUCTURE=
  StructureRegistry.STRUCTURES.register("morovoy_raven_arena",()->()->MorovoyArenaStructure.CODEC);
 public static final DeferredHolder<StructurePieceType,StructurePieceType> PIECE=
  StructureRegistry.PIECES.register("morovoy_raven_arena",()->(context,tag)->new MorovoyArenaPiece(tag));
 public static final DeferredHolder<StructureType<?>,StructureType<MorovoyZmeyArenaStructure>> ZMEY_STRUCTURE=
  StructureRegistry.STRUCTURES.register("morovoy_fire_zmey_arena",()->()->MorovoyZmeyArenaStructure.CODEC);
 public static void init(){}
 private MorovoyArenaWorldgen(){}
}
