package org.slavicmyths.nethersmithing;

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

    NetherWeaponSpec(String id, float damage, float speed, int durability, int cooldown, int charge) {
        this.id = id;
        this.damage = damage;
        this.speed = speed;
        this.durability = durability;
        this.cooldown = cooldown;
        this.charge = charge;
        this.stackDeadlineKey = "slavicmyths_skill_" + id;
    }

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
