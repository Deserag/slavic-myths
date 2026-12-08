package org.slavicmyths.combat;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;

/** Shared immutable entity-type tag identities, independent of effect and targeting execution. */
final class CombatEntityTags {
    static final TagKey<EntityType<?>> CONTROL_IMMUNE = tag("control_immune");
    static final TagKey<EntityType<?>> BLEED_IMMUNE = tag("bleed_immune");

    private CombatEntityTags() {}

    private static TagKey<EntityType<?>> tag(String id) {
        return TagKey.create(Registries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath("slavicmyths", id));
    }
}
