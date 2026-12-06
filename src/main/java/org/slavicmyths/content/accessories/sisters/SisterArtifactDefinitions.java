package org.slavicmyths.content.accessories.sisters;
import java.util.List;
/** Immutable artifact identity, slot and component-capacity contract. */
public final class SisterArtifactDefinitions {
    public static final List<String> IDS = List.of("tryaseya","gneteya","ledeya","agneya","neveya","lomeya");
    public static final List<String> TYPES = List.of("sisters_ring","sisters_necklace","sisters_belt","sisters_crown","sisters_brooch");
    public static final List<String> SLOTS = List.of("ring","necklace","belt","head","charm");
    public static final int MAX_POWERS = 3;
    private SisterArtifactDefinitions() { }
}
