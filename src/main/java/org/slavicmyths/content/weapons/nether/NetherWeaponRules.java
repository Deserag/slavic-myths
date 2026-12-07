package org.slavicmyths.content.weapons.nether;


import java.util.List;
import java.util.Objects;

/** Compatibility API for existing callers; immutable definitions own the values. */
public final class NetherWeaponRules {
    public static final List<String> IDS = NetherWeaponSpec.IDS;

    public static float raw(String id) {
        Objects.requireNonNull(id);
        var spec = NetherWeaponSpec.byId(id);
        return spec == null ? 0 : spec.damage;
    }

    public static float speed(String id) {
        Objects.requireNonNull(id);
        var spec = NetherWeaponSpec.byId(id);
        return spec == null ? 1 : spec.speed;
    }

    public static int durability(String id) {
        Objects.requireNonNull(id);
        var spec = NetherWeaponSpec.byId(id);
        return spec == null ? 1200 : spec.durability;
    }

    public static int cooldown(String id) {
        Objects.requireNonNull(id);
        var spec = NetherWeaponSpec.byId(id);
        return spec == null ? 240 : spec.cooldown;
    }

    public static int charge(String id) {
        Objects.requireNonNull(id);
        var spec = NetherWeaponSpec.byId(id);
        return spec == null ? 24 : spec.charge;
    }

    public static double bowBase(double raw, double speed) {
        return Math.max(0, raw - .00001) / Math.max(.01, speed);
    }

    private NetherWeaponRules() {}
}
