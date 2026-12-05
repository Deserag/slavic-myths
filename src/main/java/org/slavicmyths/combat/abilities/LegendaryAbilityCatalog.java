package org.slavicmyths.combat.abilities;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Shared immutable definitions of the additional legendary action slots.
 * No game, item registry, server execution or client rendering dependency.
 * Registry paths, wire action IDs, icon IDs and saved deadline keys are compatibility contracts.
 */
public final class LegendaryAbilityCatalog {
    private LegendaryAbilityCatalog() {}

    public enum Input {
        LEFT_CLICK(0, "L", "ЛКМ"),
        RIGHT_CLICK(1, "R", "ПКМ"),
        SHIFT_LEFT_CLICK(2, "S+L", "Shift+ЛКМ"),
        SHIFT_RIGHT_CLICK(3, "S+R", "Shift+ПКМ");

        public final int wireId;
        public final String label;
        public final String tooltipLabel;

        Input(int wireId, String label, String tooltipLabel) {
            this.wireId = wireId;
            this.label = label;
            this.tooltipLabel = tooltipLabel;
        }
    }

    public enum Skill {
        LOMEYA("lomeya_hammer","lomeya_cross_strike",Input.SHIFT_LEFT_CLICK,200,2,
            "Скрещённый удар: до 4 целей, 42 урона, отталкивание, откат 10 с."),
        NEVEYA("neveya_scythe","neveya_mark_rupture",Input.SHIFT_LEFT_CLICK,180,2,
            "Разрыв метки: 30 урона (50 по своей метке), дальность 6 блоков, откат 9 с."),
        SPEAR("nine_mor_spear","nine_mor_spear_pierce",Input.SHIFT_LEFT_CLICK,160,2,
            "Пронзающий выпад: до 3 целей на линии, 42 урона, дальность 8 блоков, откат 8 с."),
        AXE("nine_mor_axe","nine_mor_axe_bone_guard",Input.SHIFT_LEFT_CLICK,280,2,
            "Костяной заслон: 8 ед. поглощения на 6 с., откат 14 с."),
        POLOZ("poloz_whip","poloz_serpent_grasp",Input.SHIFT_LEFT_CLICK,200,1,
            "Змеиный захват: 32 урона и притягивание доступной цели, 8 блоков, откат 10 с."),
        KARACHUN("karachun_scythe","karachun_shadow_step",Input.RIGHT_CLICK,240,2,
            "Сумрачный шаг: Скорость II на 4 с. и Сопротивление I на 2 с., откат 12 с."),
        PHARAOHKA("pharaohka_trident","pharaohka_water_lance",Input.SHIFT_LEFT_CLICK,160,2,
            "Водяное копьё: 30 урона и замедление на 2 с., дальность 8 блоков, откат 8 с."),
        ANCHOR("storm_anchor","storm_anchor_brace",Input.SHIFT_LEFT_CLICK,240,2,
            "Якорная стойка: Сопротивление II и Замедление I на 3 с., откат 12 с."),
        HARPOON("storm_harpoon","storm_harpoon_pierce",Input.SHIFT_LEFT_CLICK,140,0,
            "Пробивающий выпад: до 2 целей на линии, 34 урона, 5 блоков, откат 7 с."),
        ASHEN_ARC("ashen_greatsword","ashen_ash_arc",Input.RIGHT_CLICK,160,2,
            "Пепельная дуга: до 3 целей, 38 урона и огонь на 2 с., откат 8 с."),
        ASHEN_CUT("ashen_greatsword","ashen_coal_cut",Input.SHIFT_LEFT_CLICK,200,2,
            "Угольный разрез: 42 урона и огонь на 4 с., дальность 6 блоков, откат 10 с."),
        TUGARIN_CROSS("tugarin_sword","tugarin_cross_slash",Input.RIGHT_CLICK,140,2,
            "Перекрёстный удар: до 3 целей, 12 урона и кровотечение II, откат 7 с."),
        TUGARIN_THRUST("tugarin_sword","tugarin_serpent_thrust",Input.SHIFT_LEFT_CLICK,160,2,
            "Змеиный выпад: 16 урона, кровотечение II и замедление на 2 с., дальность 5 блоков, откат 8 с."),
        OSTROGA_SWEEP("navya_ostroga","navya_ostroga_spectral_sweep",Input.SHIFT_LEFT_CLICK,160,2,
            "Призрачный размах: 28 урона до 3 целей, радиус 4,5 блока, отталкивание; откат 8 с."),
        OSTROGA_SEAL("navya_ostroga","navya_ostroga_grave_seal",Input.SHIFT_RIGHT_CLICK,240,2,
            "Печать Нави: 34 урона на расстоянии до 7 блоков; замедление на 2 с., а по уже замедленной цели — иссушение на 3 с.; откат 12 с."),
        SHADOW_VEIL("shadow_throwing_knife","shadow_knife_veil",Input.SHIFT_LEFT_CLICK,280,2,
            "Завеса теней: Невидимость и Скорость I на 3 с.; откат 14 с."),
        VOLCANIC_LASH("volcanic_heart_flail","volcanic_heart_lash",Input.SHIFT_LEFT_CLICK,180,2,
            "Раскалённая цепь: 36 урона до 6 блоков, огонь на 3 с. и отталкивание; откат 9 с."),
        INFERNAL_QUICK("infernal_bow","infernal_bow_ember_shot",Input.SHIFT_LEFT_CLICK,120,0,
            "Угольная стрела: быстрый выстрел без натяжения, 20 базового урона; расходует стрелу по обычным правилам; откат 6 с."),
        EMPOWERED_QUICK("empowered_infernal_bow","empowered_infernal_bow_ash_shot",Input.SHIFT_LEFT_CLICK,120,0,
            "Пепельная стрела: быстрый выстрел без натяжения, 26 базового урона и замедление усиленного лука; расходует стрелу по обычным правилам; откат 6 с.");

        public final String weapon;
        public final String icon;
        public final Input input;
        public final int cooldown;
        public final int wear;
        public final String description;
        private final String key;
        private final String translationKey;
        private final String tooltipFallback;

        Skill(String weapon, String icon, Input input, int cooldown, int wear, String description) {
            this.weapon = weapon;
            this.icon = icon;
            this.input = input;
            this.cooldown = cooldown;
            this.wear = wear;
            this.description = description;
            this.key = "LegendaryExtraReady_" + icon;
            this.translationKey = "tooltip.slavicmyths.legendary." + icon;
            this.tooltipFallback = input.tooltipLabel + " — " + description;
        }

        public String key() {
            return key;
        }

        public String label() {
            return input.label;
        }

        public String translationKey() {
            return translationKey;
        }

        public String tooltipFallback() {
            return tooltipFallback;
        }

        public long remaining(long deadline, long now) {
            return Math.max(0L, deadline - now);
        }
    }

    private static final Map<String, List<Skill>> BY_WEAPON = index();

    private static Map<String, List<Skill>> index() {
        Map<String, List<Skill>> groups = new HashMap<>();
        Set<String> icons = new HashSet<>();
        for (Skill skill : Skill.values()) {
            if (skill.cooldown <= 0 || skill.wear < 0 || !icons.add(skill.icon)) {
                throw new IllegalStateException("Invalid legendary definition: " + skill.name());
            }
            List<Skill> group = groups.computeIfAbsent(skill.weapon, ignored -> new ArrayList<>());
            if (group.stream().anyMatch(existing -> existing.input == skill.input)) {
                throw new IllegalStateException("Duplicate legendary input: " + skill.weapon + "/" + skill.input);
            }
            group.add(skill);
        }
        groups.replaceAll((id, group) -> List.copyOf(group));
        return Map.copyOf(groups);
    }

    public static List<Skill> forWeapon(String namespace, String path) {
        if (!"slavicmyths".equals(namespace) || path == null) {
            return List.of();
        }
        return BY_WEAPON.getOrDefault(path, List.of());
    }

    public static Skill skill(String namespace, String path, Input input) {
        for (Skill skill : forWeapon(namespace, path)) {
            if (skill.input == input) {
                return skill;
            }
        }
        return null;
    }
}
