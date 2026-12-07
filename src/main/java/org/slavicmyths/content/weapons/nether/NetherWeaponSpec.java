package org.slavicmyths.content.weapons.nether;

import org.slavicmyths.combat.definitions.WeaponDefinition;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/** Bootstrap attributes and native charge timing; HP and ticks. No registry/client dependencies. */
public enum NetherWeaponSpec implements WeaponDefinition {
    OSTROGA("navya_ostroga", 24, 1.15F, 1800, 240, 10),
    GREATSWORD("ashen_greatsword", 32, .9F, 1950, 360, 16),
    KNIFE("shadow_throwing_knife", 18, 2, 1650, 240, 24),
    FLAIL("volcanic_heart_flail", 29, .9F, 1800, 360, 18),
    BOW("infernal_bow", 0, 1, 1200, 200, 24),
    EMPOWERED_BOW("empowered_infernal_bow", 0, 1, 1600, 260, 24);

    public final String id;
    public final float damage;
    public final float speed;
    public final int durability;
    public final int cooldown;
    public final int charge;
    public final String stackDeadlineKey;
    public static final String HUD_READY = "NetherHudReady";

    NetherWeaponSpec(String id, float damage, float speed, int durability, int cooldown, int charge) {
        this.id = id;
        this.damage = damage;
        this.speed = speed;
        this.durability = durability;
        this.cooldown = cooldown;
        this.charge = charge;
        this.stackDeadlineKey = "slavicmyths_skill_" + id;
    }

    /** Passive and impact parameters shared by native hooks and server skill executors. */
    public static final class Effects {
        public static final double OSTROGA_PROC_CHANCE = .2;
        public static final float KNIFE_PROC_CHANCE = .2F;
        public static final int PROC_COOLDOWN = 80, OSTROGA_SLOW_TICKS = 40;
        public static final int KNIFE_WEAKNESS_TICKS = 40, KNIFE_SKILL_WEAKNESS_TICKS = 60;
        public static final int KNIFE_ARMOR_TICKS = 60, KNIFE_ARMOR_REDUCTION = -2;
        public static final int GREATSWORD_ONE_HAND_PENALTY = -6;
        public static final double GREATSWORD_KNOCKBACK = .35;
        public static final int FLAIL_FIRE_TICKS = 160;
        public static final int BOW_FIRE_SECONDS = 6, BOW_FIRE_TICKS = 100, BOW_SKILL_FIRE_TICKS = 160;
        public static final int BOW_SLOW_TICKS = 60;
        public static final double BOW_CHAIN_RADIUS = 2.5;
        public static final float BOW_CHAIN_MAX_DAMAGE = 6F, BOW_CHAIN_FACTOR = .55F;
        private Effects() {}
    }

    public record ChargedAttack(float damage, double range, int targets, float knockback, int wear) {}
    private static final ChargedAttack THRUST = new ChargedAttack(30, 4.25, 1, 0, 4);
    private static final ChargedAttack SWEEP = new ChargedAttack(44, 3.5, 3, .6F, 5);
    private static final ChargedAttack FLAIL_SWEEP = new ChargedAttack(40, 3.25, 4, 1.2F, 4);
    // Existing public release API also accepts other IDs; retain its old fallback exactly.
    private static final ChargedAttack FALLBACK_SWEEP = new ChargedAttack(44, 3.5, 3, .6F, 4);
    public static ChargedAttack chargedAttack(String id) {
        return switch (id) {
            case "navya_ostroga" -> THRUST;
            case "ashen_greatsword" -> SWEEP;
            case "volcanic_heart_flail" -> FLAIL_SWEEP;
            default -> FALLBACK_SWEEP;
        };
    }
    public record BowShot(int drawTicks, float damage, float specialDamage, float quickSpeed) {}
    private static final BowShot NORMAL_BOW = new BowShot(16, 24F, 34F, 2.8F);
    private static final BowShot UPGRADED_BOW = new BowShot(14, 30F, 42F, 3.2F);
    public static BowShot bowShot(boolean empowered) { return empowered ? UPGRADED_BOW : NORMAL_BOW; }
    public static float knifeProjectileDamage(boolean special) { return special ? 32 : 22; }

    private static final Map<String, NetherWeaponSpec> BY_ID = Arrays.stream(values())
            .collect(Collectors.toUnmodifiableMap(spec -> spec.id, Function.identity()));
    public static final List<String> IDS = Arrays.stream(values()).map(spec -> spec.id).toList();

    public static NetherWeaponSpec byId(String id) {
        return id == null ? null : BY_ID.get(id);
    }

    public static String stackDeadlineKey(String id) {
        var spec = byId(id);
        return spec == null ? "slavicmyths_skill_" + id : spec.stackDeadlineKey;
    }
    @Override public String id() { return id; }
    @Override public Family family() { return Family.NETHER; }
    @Override public Rarity rarity() { return Rarity.EPIC; }

}
