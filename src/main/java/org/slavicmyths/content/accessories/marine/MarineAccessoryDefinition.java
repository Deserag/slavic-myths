package org.slavicmyths.content.accessories.marine;

import java.util.Arrays;
import java.util.Map;
import java.util.stream.Collectors;

/** Curios bootstrap identities; server behavior remains in the existing facade. */
public enum MarineAccessoryDefinition {
    TIDE_RING("tide_ring", "ring"),
    ABYSS_NECKLACE("abyss_necklace", "necklace"),
    STORM_BRACELET("storm_bracelet", "charm"),
    TAILWIND_FEATHER("tailwind_feather", "charm"),
    TSAR_PIKE_BELT("tsar_pike_belt", "belt"),
    ZHELVA_AMULET("zhelva_amulet", "charm"),
    SEA_LORD_CROWN("sea_lord_crown", "head");

    public static final Map<String, String> SLOTS = Arrays.stream(values())
        .collect(Collectors.toUnmodifiableMap(MarineAccessoryDefinition::itemId, MarineAccessoryDefinition::slot));
    private final String itemId;
    private final String slot;

    MarineAccessoryDefinition(String itemId, String slot) {
        this.itemId = itemId;
        this.slot = slot;
    }

    public String itemId() { return itemId; }
    public String slot() { return slot; }
}
