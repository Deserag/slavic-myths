package org.slavicmyths.world.structures;

import java.util.Arrays;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/** Explicit nearby-template command policy, separate from natural structure variants. */
public enum TemplateSiteCatalog {
    BARRACKS("barracks", "military/barracks", Mode.DIRECT),
    SWAMP_HUT(StructureFamilies.SWAMP_HUT, "swamp/v097_abandoned_0", Mode.SWAMP),
    ABANDONED_SETTLEMENT(StructureFamilies.ABANDONED_SETTLEMENT, "swamp/v097_cluster_0", Mode.SWAMP),
    BOG_CAUSEWAY(StructureFamilies.BOG_CAUSEWAY, "swamp/v097_boardwalk_0", Mode.SWAMP),
    FLOODED_SHRINE(StructureFamilies.FLOODED_SHRINE, "swamp/v097_shrine_0", Mode.SWAMP),
    FISHING_CAMP(StructureFamilies.FISHING_CAMP, "swamp/v097_fisher_0", Mode.SWAMP),
    UNDERWATER_RUINS(StructureFamilies.UNDERWATER_RUINS, "swamp/ruin_0", Mode.UNDERWATER),
    SWAMP_WATCHTOWER(StructureFamilies.SWAMP_WATCHTOWER, "swamp/v097_watchtower_0", Mode.SWAMP);

    private enum Mode { DIRECT, SWAMP, UNDERWATER }

    private static final Map<String,TemplateSiteCatalog> BY_ID = Arrays.stream(values())
            .collect(Collectors.toUnmodifiableMap(TemplateSiteCatalog::id, Function.identity()));
    private final String id, templatePath;
    private final Mode mode;

    TemplateSiteCatalog(String id, String templatePath, Mode mode) {
        this.id = id;
        this.templatePath = templatePath;
        this.mode = mode;
    }

    public String id() { return id; }
    public String templatePath() { return templatePath; }
    public boolean requiresBiome() { return mode != Mode.DIRECT; }
    public boolean swampPiece() { return mode != Mode.DIRECT; }
    public boolean underwater() { return mode == Mode.UNDERWATER; }
    public static TemplateSiteCatalog find(String id) { return BY_ID.get(id); }
}
