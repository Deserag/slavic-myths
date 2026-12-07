package org.slavicmyths.netherstructures;

import org.slavicmyths.world.structures.StructureRegistry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.structure.*;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.neoforged.neoforge.registries.DeferredHolder;
public final class TriznaPyreWorldgen {
    public static final DeferredHolder<StructureType<?>,StructureType<TriznaPyreStructure>> STRUCTURE=StructureRegistry.STRUCTURES.register("trizna_pyre",()->()->TriznaPyreStructure.CODEC);
    public static final DeferredHolder<StructurePieceType,StructurePieceType> PIECE=StructureRegistry.PIECES.register("trizna_pyre",()->(context,tag)->new TriznaPyrePiece(tag));
    public static ResourceLocation id(String s){return ResourceLocation.fromNamespaceAndPath("slavicmyths",s);}
    public static void init(){}
    private TriznaPyreWorldgen(){}
}
