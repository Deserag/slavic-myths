package org.slavicmyths.content.accessories;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** Bootstrap metadata only: no registry, world, player, effects or client dependencies. */
public final class BaseAccessoryCatalog {
    public record Definition(String id, String slot) { }

    public static final List<Definition> DEFINITIONS = List.of(
        new Definition("pool_ring", "ring"),
        new Definition("bath_ward", "charm"),
        new Definition("harvest_ring", "ring"),
        new Definition("podvey_belt", "belt"),
        new Definition("leshy_necklace", "necklace"),
        new Definition("spark_ring", "ring"),
        new Definition("gneteya_amulet", "necklace")
    );
    public static final List<String> IDS = DEFINITIONS.stream().map(Definition::id).toList();
    public static final Map<String, String> SLOTS = DEFINITIONS.stream()
        .collect(Collectors.toUnmodifiableMap(Definition::id, Definition::slot));

    private BaseAccessoryCatalog() { }
}
