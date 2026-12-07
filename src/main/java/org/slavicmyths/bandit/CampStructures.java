package org.slavicmyths.bandit;

import org.slavicmyths.world.structures.StructureFamilies;

import org.slavicmyths.world.structures.StructureRegistry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;
public final class CampStructures {
 public static final DeferredHolder<StructureType<?>,StructureType<CampStructure>> SMALL=StructureRegistry.STRUCTURES.register(StructureFamilies.CAMP_SMALL,()->()->CampStructure.codec(false));
 public static final DeferredHolder<StructureType<?>,StructureType<CampStructure>> MEDIUM=StructureRegistry.STRUCTURES.register(StructureFamilies.CAMP_MEDIUM,()->()->CampStructure.codec(true));
 public static final DeferredHolder<StructureType<?>,StructureType<LargeCampStructure>> LARGE=StructureRegistry.STRUCTURES.register(StructureFamilies.CAMP_LARGE,()->()->LargeCampStructure.CODEC);
 public static final DeferredHolder<StructurePieceType,StructurePieceType> PIECE=StructureRegistry.PIECES.register("bandit_camp_piece",()->(context,tag)->new CampPiece(context.structureTemplateManager(),tag));
 public static final DeferredHolder<StructurePieceType,StructurePieceType> LARGE_PIECE=StructureRegistry.PIECES.register("large_camp_piece",()->(context,tag)->new LargeCampPiece(context.structureTemplateManager(),tag));
 public static void register(){}
 private CampStructures(){}
}
