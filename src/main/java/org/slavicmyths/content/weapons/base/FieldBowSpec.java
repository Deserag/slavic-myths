package org.slavicmyths.content.weapons.base;

import org.slavicmyths.combat.definitions.WeaponDefinition;

/** Immutable field-bow registration and native draw profile. */
public enum FieldBowSpec implements WeaponDefinition {
    SHORT("short_bow", false, 300, 12, 2.4F, 1.1F, .8, 10, 1.3F),
    HEAVY("heavy_bow", true, 500, 26, 3.6F, .7F, 1.55, 24, .8F);

    private final String id;
    private final boolean heavy;
    private final int durability;
    private final int drawTicks;
    private final float velocity;
    private final float inaccuracy;
    private final double damageMultiplier;
    private final int range;
    private final float pitch;

    FieldBowSpec(String id, boolean heavy, int durability, int drawTicks, float velocity,
            float inaccuracy, double damageMultiplier, int range, float pitch) {
        this.id = id;
        this.heavy = heavy;
        this.durability = durability;
        this.drawTicks = drawTicks;
        this.velocity = velocity;
        this.inaccuracy = inaccuracy;
        this.damageMultiplier = damageMultiplier;
        this.range = range;
        this.pitch = pitch;
    }

    @Override public String id() { return id; }
    @Override public Family family() { return Family.BASE; }
    @Override public Rarity rarity() { return Rarity.COMMON; }
    public boolean heavy() { return heavy; }
    public int durability() { return durability; }
    public int drawTicks() { return drawTicks; }
    public float velocity() { return velocity; }
    public float inaccuracy() { return inaccuracy; }
    public double damageMultiplier() { return damageMultiplier; }
    public int range() { return range; }
    public float pitch() { return pitch; }
    public static FieldBowSpec forHeavy(boolean heavy) { return heavy ? HEAVY : SHORT; }
}
