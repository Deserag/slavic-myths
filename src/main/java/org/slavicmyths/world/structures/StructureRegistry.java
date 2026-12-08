package org.slavicmyths.world.structures;

import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.slavicmyths.world.regions.deadbog.DeadBogSiteStructure;
import org.slavicmyths.world.regions.deadbog.DeadBogSitePiece;
import org.slavicmyths.swamp.SwampPiece;
import org.slavicmyths.swamp.SwampStructure;
import org.slavicmyths.worldgen.LandFoundationPiece;

/**
 * Common owner of native structure type and saved piece registries.
 *
 * Regional codecs and factories remain lazy and local. The historic swamp and
 * foundation registrations must be installed first, as they were when the
 * registries lived in SwampStructures. The old facade aliases these objects;
 * it never creates a second DeferredRegister.
 */
public final class StructureRegistry {
    public static final DeferredRegister<StructureType<?>> STRUCTURES =
        DeferredRegister.create(Registries.STRUCTURE_TYPE, "slavicmyths");
    public static final DeferredRegister<StructurePieceType> PIECES =
        DeferredRegister.create(Registries.STRUCTURE_PIECE, "slavicmyths");

    // Legacy aliases expose these exact collections; do not change their ABI here.
    public static final String[] SWAMP_IDS = StructureFamilies.SWAMP_IDS.toArray(String[]::new);
    public static final Map<String, DeferredHolder<StructureType<?>, StructureType<SwampStructure>>>
        SWAMP_TYPES = new LinkedHashMap<>();
    public static final DeferredHolder<StructurePieceType, StructurePieceType> LAND_FOUNDATION =
        PIECES.register("land_foundation", () -> (context, tag) -> new LandFoundationPiece(tag));
    public static final DeferredHolder<StructurePieceType, StructurePieceType> SWAMP_PIECE =
        PIECES.register("swamp_piece", () -> (context, tag) -> new SwampPiece(context.structureTemplateManager(), tag));

    static {
        for (String id : SWAMP_IDS) {
            SWAMP_TYPES.put(id, STRUCTURES.register(id, () -> () -> SwampStructure.codec(id)));
        }
    }

    public static final DeferredHolder<StructureType<?>, StructureType<DeadBogSiteStructure>> DEADBOG_SHRINE =
        STRUCTURES.register(DeadBogSiteStructure.SHRINE, () -> () -> DeadBogSiteStructure.codec(true));
    public static final DeferredHolder<StructureType<?>, StructureType<DeadBogSiteStructure>> DEADBOG_GATE =
        STRUCTURES.register(DeadBogSiteStructure.GATE, () -> () -> DeadBogSiteStructure.codec(false));
    public static final DeferredHolder<StructurePieceType, StructurePieceType> DEADBOG_PIECE =
        PIECES.register("deadbog_site_piece", () -> (context, tag) -> new DeadBogSitePiece(tag));

    public static boolean isSwampStructure(String id) {
        return SWAMP_TYPES.containsKey(id);
    }

    /** Resolve the active datapack registry, never retain a level-specific Structure in a static cache. */
    public static Structure get(ServerLevel world, String id) {
        return NativeStructureCatalog.get(world.registryAccess(), id);
    }

    private StructureRegistry() {}
}
