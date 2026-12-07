package org.slavicmyths.chud;

import org.slavicmyths.world.structures.StructureRegistry;

import net.minecraft.world.level.levelgen.structure.*;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.neoforged.neoforge.registries.DeferredHolder;

public final class ChudStructures {
    public static final DeferredHolder<StructureType<?>,StructureType<ChudStructure>> TYPE=StructureRegistry.STRUCTURES.register("chud_city",()->()->ChudStructure.CODEC);
    public static final DeferredHolder<StructurePieceType,StructurePieceType> PIECE=StructureRegistry.PIECES.register("chud_city_v1",()->(context,tag)->new ChudPiece(tag));
    public static final DeferredHolder<StructurePieceType,StructurePieceType> ACCESS=StructureRegistry.PIECES.register("chud_surface_access",()->(context,tag)->new ChudAccessPiece(tag));
    public static void init() {AbandonedStructures.init();}
    private ChudStructures() {}
}
