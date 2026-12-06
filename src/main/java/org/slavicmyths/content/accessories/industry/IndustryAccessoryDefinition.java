package org.slavicmyths.content.accessories.industry;
/** Stable industry accessory identities and Curios slots. */
public enum IndustryAccessoryDefinition {
    GOGGLES("miners_goggles", "head"),
    RING("prospectors_ring", "ring"),
    AMULET("stone_path_amulet", "necklace"),
    BELT("underground_guard_belt", "belt");
    private final String id, slot;
    IndustryAccessoryDefinition(String id, String slot) { this.id = id; this.slot = slot; }
    public String id() { return id; }
    public String slot() { return slot; }
}
