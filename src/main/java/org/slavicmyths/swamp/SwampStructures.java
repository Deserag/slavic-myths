package org.slavicmyths.swamp;

import org.slavicmyths.world.structures.StructureRegistry;
import java.util.*;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;
public final class SwampStructures {
 // Compatibility facades for existing callers and saved piece types.
 public static final DeferredRegister<StructureType<?>> STRUCTURES=StructureRegistry.STRUCTURES;
 public static final DeferredRegister<StructurePieceType> PIECES=StructureRegistry.PIECES;
 public static final String[] IDS=StructureRegistry.SWAMP_IDS;
 public static final Map<String,DeferredHolder<StructureType<?>,StructureType<SwampStructure>>> TYPES=StructureRegistry.SWAMP_TYPES;
 public static final DeferredHolder<StructurePieceType,StructurePieceType> LAND_FOUNDATION=StructureRegistry.LAND_FOUNDATION;
 public static final DeferredHolder<StructurePieceType,StructurePieceType> PIECE=StructureRegistry.SWAMP_PIECE;
 public static Structure get(net.minecraft.server.level.ServerLevel world,String id){return StructureRegistry.get(world,id);}
 public static boolean occupied(net.minecraft.world.level.WorldGenLevel world,net.minecraft.core.BlockPos pos){
 if(!(world instanceof net.minecraft.server.level.WorldGenRegion region))return false;
 var manager=world.getLevel().structureManager().forWorldGenRegion(region);
 for(String id:IDS){Structure structure=get(world.getLevel(),id);if(structure!=null&&manager.startsForStructure(net.minecraft.core.SectionPos.of(pos),structure).stream().anyMatch(net.minecraft.world.level.levelgen.structure.StructureStart::isValid))return true;}return false;
 }
 private SwampStructures(){}
}
