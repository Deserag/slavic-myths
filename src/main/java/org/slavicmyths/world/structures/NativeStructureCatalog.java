package org.slavicmyths.world.structures;

import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureSet;

/**
 * Read-only access to the current native datapack definitions and structure sets.
 * The passed registry access remains authoritative: never copy or cache it globally,
 * and never replace weighted sets with a single hard-coded Java placement profile.
 */
public final class NativeStructureCatalog {
    public static Registry<Structure> structures(RegistryAccess access) {
        return access.registryOrThrow(Registries.STRUCTURE);
    }

    public static Registry<StructureSet> sets(RegistryAccess access) {
        return access.registryOrThrow(Registries.STRUCTURE_SET);
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath("slavicmyths", path);
    }

    public static Structure get(RegistryAccess access, String path) {
        return structures(access).get(id(path));
    }

    public static StructureSet set(RegistryAccess access, String path) {
        return sets(access).get(id(path));
    }

    private NativeStructureCatalog() {}
}
