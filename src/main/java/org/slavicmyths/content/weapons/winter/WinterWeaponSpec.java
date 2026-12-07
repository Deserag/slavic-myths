package org.slavicmyths.content.weapons.winter;

import org.slavicmyths.combat.definitions.WeaponDefinition;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.slavicmyths.combat.abilities.WeaponActionSpec;
import static org.slavicmyths.combat.abilities.WeaponActionSpec.*;

/** One shared input, persisted deadline and HUD description for the winter family. */
public enum WinterWeaponSpec implements WeaponDefinition {
    CAPTAIN_AXES("ice_captain_axes", "captain", List.of(
            new HudSlot("winter_captain_throw", RIGHT_CLICK, true),
            new HudSlot("winter_captain_crush", SHIFT_LEFT_CLICK, true),
            new HudSlot("winter_captain_vortex", SHIFT_RIGHT_CLICK, true))),
    WANDERER_HAMMERS("snow_wanderer_hammers", "hammers", List.of(
            new HudSlot("winter_hammer_wave", RIGHT_CLICK, true),
            new HudSlot("winter_hammer_crush", SHIFT_LEFT_CLICK, true))),
    SILENCE_SWORD("absolute_silence_sword", "silence", List.of(
            new HudSlot("winter_silence_wave", RIGHT_CLICK, true),
            new HudSlot("winter_silence_seven", SHIFT_LEFT_CLICK, true),
            new HudSlot("winter_silence_execution", SHIFT_RIGHT_CLICK, true))),
    BLADES("silence_blades", "BLADES", List.of(
            new HudSlot("winter_blades_throw", RIGHT_CLICK, true),
            new HudSlot("winter_blades_behind", SHIFT_RIGHT_CLICK, true)), new MeleeAttributes(24, 2.0F, 0)),
    CLAWS("northern_beast_claws", "CLAWS", List.of(
            new HudSlot("winter_claw_dash", RIGHT_CLICK, true),
            new HudSlot("winter_claw_flurry", SHIFT_LEFT_CLICK, true)), new MeleeAttributes(19, 2.5F, 0)),
    SWORD("ice_sword", "SWORD", List.of(
            new HudSlot("winter_sword_wave", RIGHT_CLICK, true)), new MeleeAttributes(12, 1.6F, 0)),
    AXE("ice_axe", "AXE", List.of(
            new HudSlot("winter_axe_crush", RIGHT_CLICK, true)), new MeleeAttributes(16, 1.0F, 0)),
    MACE("ice_mace", "MACE", List.of(
            new HudSlot("winter_mace_slam", RIGHT_CLICK, true)), new MeleeAttributes(18, .85F, 0)),
    HALBERD("ice_halberd", "HALBERD", List.of(
            new HudSlot("winter_halberd_sweep", RIGHT_CLICK, true),
            new HudSlot("winter_halberd_projectile", SHIFT_RIGHT_CLICK, true)), new MeleeAttributes(14, 1.15F, 1.25F)),
    SCYTHE("ice_scythe", "SCYTHE", List.of(
            new HudSlot("winter_scythe_harvest", RIGHT_CLICK, true)), new MeleeAttributes(13, 1.25F, .75F)),
    BOW("winter_hunt_bow", "bow", List.of(
            new HudSlot("winter_bow_draw", RIGHT_CLICK, false),
            new HudSlot("winter_bow_ice", SHIFT_LEFT_CLICK, true),
            new HudSlot("winter_bow_volley", SHIFT_RIGHT_CLICK, true))),
    CROSSBOW("ice_crossbow", "crossbow", List.of(
            new HudSlot("winter_crossbow_load", RIGHT_CLICK, false),
            new HudSlot("winter_crossbow_ice", SHIFT_RIGHT_CLICK, true),
            new HudSlot("winter_crossbow_shot", SHIFT_LEFT_CLICK, true))),
    QUEEN("ice_queen_spear_staff", "spear", List.of(
            new HudSlot("winter_queen_switch", RIGHT_CLICK, true),
            new HudSlot("winter_queen_dash", SHIFT_LEFT_CLICK, true),
            new HudSlot("winter_queen_sweep", SHIFT_RIGHT_CLICK, true))),
    KALIN("trophy_kalin_sabre", "kalin", List.of(
            new HudSlot("trophy_kalin_sabre_sweeping_strike", RIGHT_CLICK, true),
            new HudSlot("kalin_summoned_blades", SHIFT_RIGHT_CLICK, true),
            new HudSlot("kalin_thrust", SHIFT_LEFT_CLICK, true),
            new HudSlot("critical_strike", null, false)));

    /** A zero-readiness row remains a native action or passive, not a deadline. */
    public record HudSlot(String icon, WeaponActionSpec action, boolean deadline) {
        public String label() {
            return action == null ? "" : action.label;
        }
    }

    private static final List<HudSlot> STAFF_SLOTS = List.of(
            new HudSlot("winter_queen_switch", RIGHT_CLICK, true),
            new HudSlot("winter_queen_bolt", LEFT_CLICK, true),
            new HudSlot("winter_queen_spikes", SHIFT_LEFT_CLICK, true),
            new HudSlot("winter_queen_golem", SHIFT_RIGHT_CLICK, true));
    private static final int STAFF_MASK = inputMask(STAFF_SLOTS);
    private static final Map<String, WinterWeaponSpec> BY_ID = index();

    public record PairAttributes(float damage, float speed, float knockback) {}
    private static final PairAttributes CAPTAIN_ATTRIBUTES = new PairAttributes(28,1.5F,.15F);
    private static final PairAttributes HAMMER_ATTRIBUTES = new PairAttributes(25,1.05F,.35F);

    public PairAttributes pairAttributes() {
        return switch(this) {
            case CAPTAIN_AXES -> CAPTAIN_ATTRIBUTES;
            case WANDERER_HAMMERS -> HAMMER_ATTRIBUTES;
            default -> throw new IllegalStateException("Not a paired mace definition: "+id);
        };
    }

    public Rarity rarity() {
        return switch(this) {
            case CAPTAIN_AXES, SILENCE_SWORD, QUEEN -> Rarity.EPIC;
            case WANDERER_HAMMERS, BLADES, CLAWS, BOW, KALIN -> Rarity.RARE;
            default -> Rarity.UNCOMMON;
        };
    }

    public record MeleeAttributes(float damage, float speed, float reach) {}

    public final String id;
    private final MeleeAttributes meleeAttributes;
    private final String family;
    private final List<HudSlot> slots;
    private final int inputMask;

    WinterWeaponSpec(String id, String family, List<HudSlot> slots) {
        this(id, family, slots, null);
    }

    WinterWeaponSpec(String id, String family, List<HudSlot> slots, MeleeAttributes meleeAttributes) {
        this.meleeAttributes = meleeAttributes;
        this.id = id;
        this.family = family;
        this.slots = slots;
        this.inputMask = inputMask(slots);
    }

    public MeleeAttributes meleeAttributes() {
        if (meleeAttributes == null) throw new IllegalStateException("Not a melee definition: " + id);
        return meleeAttributes;
    }

    private static Map<String, WinterWeaponSpec> index() {
        Map<String, WinterWeaponSpec> result = new HashMap<>();
        for (WinterWeaponSpec spec : values()) {
            if (result.put(spec.id, spec) != null) {
                throw new IllegalStateException("Duplicate winter weapon: " + spec.id);
            }
        }
        return Map.copyOf(result);
    }

    public static WinterWeaponSpec byId(String id) {
        return BY_ID.get(id);
    }

    public List<HudSlot> hudSlots(boolean staff) {
        return this == QUEEN && staff ? STAFF_SLOTS : slots;
    }

    private static int inputMask(List<HudSlot> slots) {
        int mask = 0;
        for (HudSlot slot : slots) {
            if (slot.deadline()) {
                int bit = 1 << slot.action().wireId;
                if ((mask & bit) != 0) throw new IllegalStateException("Duplicate winter action");
                mask |= bit;
            }
        }
        return mask;
    }

    public boolean intercepts(WeaponActionSpec action, boolean staff) {
        return action != null && ((this == QUEEN && staff ? STAFF_MASK : inputMask) & (1 << action.wireId)) != 0;
    }

    /** Base durations before the existing accessory modifier. Unsupported/native slots are zero. */
    public int cooldownTicks(WeaponActionSpec action, boolean staff) {
        if (action == null) return 0;
        return switch (this) {
            case CAPTAIN_AXES -> switch (action) {
                case RIGHT_CLICK -> WinterAbilityTuning.CAPTAIN_THROW_COOLDOWN;
                case SHIFT_LEFT_CLICK -> 240;
                case SHIFT_RIGHT_CLICK -> WinterAbilityTuning.CAPTAIN_SPIN_COOLDOWN;
                default -> 0;
            };
            case WANDERER_HAMMERS -> switch (action) {
                case RIGHT_CLICK -> WinterAbilityTuning.HAMMER_WAVE_COOLDOWN;
                case SHIFT_LEFT_CLICK -> 200;
                default -> 0;
            };
            case SILENCE_SWORD -> switch (action) {
                case RIGHT_CLICK -> WinterAbilityTuning.SILENCE_WAVE_COOLDOWN;
                case SHIFT_LEFT_CLICK -> WinterAbilityTuning.SILENCE_BLADES_COOLDOWN;
                case SHIFT_RIGHT_CLICK -> WinterAbilityTuning.SILENCE_EXECUTION_COOLDOWN;
                default -> 0;
            };
            case BLADES -> switch (action) {
                case RIGHT_CLICK -> WinterAbilityTuning.BLADE_THROW_COOLDOWN;
                case SHIFT_RIGHT_CLICK -> WinterAbilityTuning.BLADE_BEHIND_COOLDOWN;
                default -> 0;
            };
            case CLAWS -> switch (action) {
                case RIGHT_CLICK -> 120;
                case SHIFT_LEFT_CLICK -> WinterAbilityTuning.CLAW_FLURRY_COOLDOWN;
                default -> 0;
            };
            case SWORD -> action == RIGHT_CLICK ? 100 : 0;
            case AXE -> action == RIGHT_CLICK ? 140 : 0;
            case MACE -> action == RIGHT_CLICK ? 160 : 0;
            case HALBERD -> action == RIGHT_CLICK || action == SHIFT_RIGHT_CLICK ? 140 : 0;
            case SCYTHE -> action == RIGHT_CLICK ? 120 : 0;
            case BOW -> switch (action) {
                case SHIFT_LEFT_CLICK -> WinterAbilityTuning.BOW_ICE_COOLDOWN;
                case SHIFT_RIGHT_CLICK -> WinterAbilityTuning.BOW_VOLLEY_COOLDOWN;
                default -> 0;
            };
            case CROSSBOW -> switch (action) {
                case SHIFT_RIGHT_CLICK -> WinterAbilityTuning.CROSSBOW_CHARGE_COOLDOWN;
                case SHIFT_LEFT_CLICK -> WinterAbilityTuning.CROSSBOW_SHOT_COOLDOWN;
                default -> 0;
            };
            case QUEEN -> switch (action) {
                case RIGHT_CLICK -> 10;
                case LEFT_CLICK -> staff ? WinterAbilityTuning.STAFF_BOLT_COOLDOWN : 0;
                case SHIFT_LEFT_CLICK -> staff ? WinterAbilityTuning.STAFF_SPIKES_COOLDOWN : WinterAbilityTuning.SPEAR_DASH_COOLDOWN;
                case SHIFT_RIGHT_CLICK -> staff ? WinterAbilityTuning.STAFF_GOLEM_COOLDOWN : WinterAbilityTuning.SPEAR_SWEEP_COOLDOWN;
            };
            case KALIN -> switch (action) {
                case RIGHT_CLICK -> 140;
                case SHIFT_LEFT_CLICK -> 160;
                case SHIFT_RIGHT_CLICK -> 240;
                default -> 0;
            };
        };
    }

    public String cooldownKey(WeaponActionSpec action, boolean staff) {
        if (this == QUEEN && action == RIGHT_CLICK) return WinterWeaponState.MODE_COOLDOWN;
        if (this == CROSSBOW) {
            return switch (action) {
                case SHIFT_RIGHT_CLICK -> WinterWeaponState.CROSSBOW_CHARGE;
                case SHIFT_LEFT_CLICK -> WinterWeaponState.CROSSBOW_FIRE;
                default -> "";
            };
        }
        if (this == KALIN) {
            return switch (action) {
                case RIGHT_CLICK -> WinterWeaponState.KALIN_WAVE;
                case SHIFT_RIGHT_CLICK -> WinterWeaponState.KALIN_SUMMON;
                case SHIFT_LEFT_CLICK -> WinterWeaponState.KALIN_THRUST;
                default -> "";
            };
        }
        return WinterWeaponState.deadline(this == QUEEN && staff ? "staff" : family, action);
    }
    @Override public String id() { return id; }
    @Override public Family family() { return Family.WINTER; }

}
