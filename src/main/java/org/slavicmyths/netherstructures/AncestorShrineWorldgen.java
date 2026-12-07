package org.slavicmyths.netherstructures;

import org.slavicmyths.world.structures.StructureRegistry;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.neoforged.neoforge.registries.DeferredHolder;

/** Native 2.1.5 structure: NO new items, blocks, mobs, dimensions or rituals. */
public final class AncestorShrineWorldgen {
    public static final DeferredHolder<StructureType<?>, StructureType<AncestorShrineStructure>> STRUCTURE =
        StructureRegistry.STRUCTURES.register("ancestor_shrine",()->()->AncestorShrineStructure.CODEC);
    public static final DeferredHolder<StructurePieceType,StructurePieceType> PIECE =
        StructureRegistry.PIECES.register("ancestor_shrine",()->(context,tag)->new AncestorShrinePiece(tag));
    public static ResourceLocation id(String path){
        return ResourceLocation.fromNamespaceAndPath("slavicmyths",path);
    }
    public static void init(){}
    private AncestorShrineWorldgen(){}
}
