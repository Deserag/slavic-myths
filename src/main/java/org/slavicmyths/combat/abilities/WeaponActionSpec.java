package org.slavicmyths.combat.abilities;

/** Shared stable input protocol; never renumber values or use ordinal on the wire. */
public enum WeaponActionSpec {
    LEFT_CLICK(0, "L", "ЛКМ", false),
    RIGHT_CLICK(1, "R", "ПКМ", false),
    SHIFT_LEFT_CLICK(2, "S+L", "Shift+ЛКМ", true),
    SHIFT_RIGHT_CLICK(3, "S+R", "Shift+ПКМ", true);

    public final int wireId;
    public final String label;
    public final String tooltipLabel;
    public final boolean shifted;

    WeaponActionSpec(int wireId, String label, String tooltipLabel, boolean shifted) {
        this.wireId = wireId;
        this.label = label;
        this.tooltipLabel = tooltipLabel;
        this.shifted = shifted;
    }

    private static final WeaponActionSpec[] BY_ID = index();

    private static WeaponActionSpec[] index() {
        WeaponActionSpec[] result = new WeaponActionSpec[values().length];
        for (WeaponActionSpec spec : values()) {
            if (spec.wireId < 0 || spec.wireId >= result.length || result[spec.wireId] != null) {
                throw new IllegalStateException("Invalid action wire ID: " + spec.name());
            }
            result[spec.wireId] = spec;
        }
        return result;
    }

    public static WeaponActionSpec fromId(int id) {
        return id >= 0 && id < BY_ID.length ? BY_ID[id] : null;
    }
}
