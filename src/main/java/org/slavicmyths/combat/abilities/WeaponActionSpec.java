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

    public static WeaponActionSpec fromId(int id) {
        return switch (id) {
            case 0 -> LEFT_CLICK;
            case 1 -> RIGHT_CLICK;
            case 2 -> SHIFT_LEFT_CLICK;
            case 3 -> SHIFT_RIGHT_CLICK;
            default -> null;
        };
    }
}
