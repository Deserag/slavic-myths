package org.slavicmyths.posad;

import org.slavicmyths.world.structures.StructureRegistry;

import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.neoforged.neoforge.registries.DeferredHolder;

public final class PosadWorldgen {
    public static final DeferredHolder<StructureType<?>, StructureType<PosadStructure>> STRUCTURE =
        StructureRegistry.STRUCTURES.register("nether_posad", () -> () -> PosadStructure.CODEC);
    public static final DeferredHolder<StructurePieceType, StructurePieceType> PIECE =
        StructureRegistry.PIECES.register("nether_posad", () -> (context, tag) -> new PosadPiece(tag));
    public static void init() {}
    private PosadWorldgen() {}
}
