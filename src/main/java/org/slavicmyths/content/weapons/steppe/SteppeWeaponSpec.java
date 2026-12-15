package org.slavicmyths.content.weapons.steppe;

import org.slavicmyths.combat.definitions.WeaponDefinition;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.slavicmyths.combat.abilities.WeaponActionSpec;

/** Shared immutable steppe weapon metadata. No registry, server, or rendering dependency. */
public enum SteppeWeaponSpec implements WeaponDefinition {
    POLKAN_SPEAR("polkan_spear", "Копьё Полкана", 22F, 1.35F, 1700, "ПКМ: возвратное копьё; Shift+ЛКМ: размах; Shift+ПКМ: три броска.",
            Rank.EPIC, false, false, false, 1.5F, 14,
            List.of("ПКМ — Возвратное копьё: 34 урона; перезарядка 4 сек.",
                "Shift + ЛКМ — Размах: 25 урона, радиус 5 блоков; перезарядка 5 сек.",
                "Shift + ПКМ — Три броска: 34 урона за попадание; перезарядка 20 сек."),
            List.of(new HudSlot("polkan_spear_return", "polkan_spear_return", WeaponActionSpec.RIGHT_CLICK, Readiness.DEADLINE),
                new HudSlot("polkan_spear_sweep", "polkan_spear_sweep", WeaponActionSpec.SHIFT_LEFT_CLICK, Readiness.DEADLINE),
                new HudSlot("polkan_spear_triple_throw", "polkan_spear_triple_throw", WeaponActionSpec.SHIFT_RIGHT_CLICK, Readiness.DEADLINE))),
    POLKAN_BOW("polkan_bow", "Лук Полкана", 0F, 0F, 1200, "Shift+ЛКМ: тройной залп; Shift+ПКМ: руническая стрела.",
            Rank.EPIC, true, false, false, 0F, 12,
            List.of("ПКМ — Выстрел: удерживайте и отпустите.",
                "Shift + ЛКМ — Тройной залп: до трёх стрел по 20 урона; перезарядка 5 сек.",
                "Shift + ПКМ — Руническая стрела: пробивающий выстрел, 34 урона; перезарядка 8 сек."),
            List.of(new HudSlot("winter_bow_draw", "winter_bow_draw", WeaponActionSpec.RIGHT_CLICK, Readiness.VANILLA),
                new HudSlot("polkan_bow_triple_volley", "polkan_bow_triple_volley", WeaponActionSpec.SHIFT_LEFT_CLICK, Readiness.DEADLINE),
                new HudSlot("polkan_bow_runic_arrow", "polkan_bow_runic_arrow", WeaponActionSpec.SHIFT_RIGHT_CLICK, Readiness.DEADLINE))),
    DIV_CLAWS("div_claws", "Когти Дива", 22F, 2.1F, 1500, "ПКМ: рывок; Shift+ЛКМ: четыре удара; Shift+ПКМ: пикирование.",
            Rank.EPIC, false, true, false, 0F, 14,
            List.of("ПКМ — Рывок: 28 урона; перезарядка 5 сек.",
                "Shift + ЛКМ — Серия когтей: до четырёх ударов по 18 урона; перезарядка 9 сек.",
                "Shift + ПКМ — Пикирование: 24 урона по области; перезарядка 11 сек.",
                "Пассивная способность: накладывает проклятия Дива."),
            List.of(new HudSlot("div_claws_dash", "div_claws_dash", WeaponActionSpec.RIGHT_CLICK, Readiness.DEADLINE),
                new HudSlot("div_claws_flurry", "div_claws_flurry", WeaponActionSpec.SHIFT_LEFT_CLICK, Readiness.DEADLINE),
                new HudSlot("div_claws_dive", "div_claws_dive", WeaponActionSpec.SHIFT_RIGHT_CLICK, Readiness.DEADLINE))),
    SKARAPEYA_BLADE("skarapeya_blade", "Змеиный клинок Скарапеи", 32F, 1.25F, 2200, "ПКМ: волна или бросок; Shift+ЛКМ: круговой удар или серия; Shift+ПКМ: разделение.",
            Rank.EPIC, false, false, true, .75F, 14,
            List.of("ПКМ — Змеиная волна: 36 урона, дальность 18 блоков; в разделённом режиме — бросок двух клинков.",
                "Shift + ЛКМ — Круговой удар: 34 урона; в разделённом режиме — серия из трёх ударов.",
                "Shift + ПКМ — Разделение: переключение формы клинка.",
                "Пассивная способность: ядовитые удары."),
            List.of(new HudSlot("serpent_blade_wave", "skarapeya_blade_dual_throw", WeaponActionSpec.RIGHT_CLICK, Readiness.DEADLINE),
                new HudSlot("skarapeya_blade_sweep", "skarapeya_blade_flurry", WeaponActionSpec.SHIFT_LEFT_CLICK, Readiness.DEADLINE),
                new HudSlot("split_blade_mode", "split_blade_mode", WeaponActionSpec.SHIFT_RIGHT_CLICK, Readiness.DEADLINE))),
    SKARAPEYA_GUSLI("skarapeya_gusli", "Гусли Скарапеи", 8F, 1.4F, 1400, "ЛКМ: волна; ПКМ: мелодия; Shift+ЛКМ: зона; Shift+ПКМ: яд.",
            Rank.EPIC, false, false, true, 0F, 15,
            List.of("ЛКМ — Звуковая волна: 27 урона; дальность 16 блоков.",
                "ПКМ — Мелодия: пять волн по 24 урона; перезарядка 11 сек.",
                "Shift + ЛКМ — Ядовитая зона: пять импульсов по 16 урона; радиус 4 блока.",
                "Shift + ПКМ — Смена яда: семь видов."),
            List.of(new HudSlot("skarapeya_gusli_wave", "skarapeya_gusli_wave", WeaponActionSpec.LEFT_CLICK, Readiness.DEADLINE),
                new HudSlot("skarapeya_gusli_melody", "skarapeya_gusli_melody", WeaponActionSpec.RIGHT_CLICK, Readiness.DEADLINE),
                new HudSlot("skarapeya_gusli_venom_zone", "skarapeya_gusli_venom_zone", WeaponActionSpec.SHIFT_LEFT_CLICK, Readiness.DEADLINE),
                new HudSlot("skarapeya_gusli_poison_mode", "skarapeya_gusli_poison_mode", WeaponActionSpec.SHIFT_RIGHT_CLICK, Readiness.DEADLINE))),
    JACKAL_DAGGERS("jackal_daggers", "Кинжалы степного охотника", 10F, 2.3F, 800, "ПКМ: рывок; Shift+ЛКМ: серия. +5 п.п. к критическому шансу.",
            Rank.RARE, false, true, false, 0F, 6,
            List.of("ПКМ — Рывок: 18 урона; перезарядка 5 сек.",
                "Shift + ЛКМ — Серия: до трёх ударов по 9 урона; перезарядка 9 сек.",
                "Пассивная способность: +5 п.п. к критическому шансу."),
            List.of(new HudSlot("jackal_daggers_dash", "jackal_daggers_dash", WeaponActionSpec.RIGHT_CLICK, Readiness.DEADLINE),
                new HudSlot("jackal_daggers_flurry", "jackal_daggers_flurry", WeaponActionSpec.SHIFT_LEFT_CLICK, Readiness.DEADLINE),
                new HudSlot("critical_strike", "critical_strike", null, Readiness.PASSIVE))),
    HYENA_KNUCKLES("hyena_knuckles", "Кастеты чёрной гиены", 12F, 2F, 1000, "ПКМ: удар по раненым; Shift+ЛКМ: серия с кровотечением.",
            Rank.RARE, false, true, false, 0F, 6,
            List.of("ПКМ — Удар хищника: 18 урона или 24 урона по цели с менее чем половиной здоровья.",
                "Shift + ЛКМ — Серия: до трёх ударов по 9 урона; перезарядка 9 сек.",
                "Пассивная способность: кровотечение и +20% обычного урона по раненым целям."),
            List.of(new HudSlot("hyena_knuckles_predator_strike", "hyena_knuckles_predator_strike", WeaponActionSpec.RIGHT_CLICK, Readiness.DEADLINE),
                new HudSlot("hyena_knuckles_bleeding_flurry", "hyena_knuckles_bleeding_flurry", WeaponActionSpec.SHIFT_LEFT_CLICK, Readiness.DEADLINE))),
    POLKAN_AXE("polkan_axe", "Секира степного князя", 23F, 0.95F, 1400, "ПКМ: рывок; Shift+ЛКМ: размах; Shift+ПКМ: приказ князя.",
            Rank.EPIC, false, false, false, 0F, 14,
            List.of("ПКМ — Рывок князя: 32 урона; перезарядка 7 сек.",
                "Shift + ЛКМ — Размах: 25 урона; перезарядка 5 сек."),
            List.of(new HudSlot("polkan_axe_prince_dash", "polkan_axe_prince_dash", WeaponActionSpec.RIGHT_CLICK, Readiness.DEADLINE),
                new HudSlot("polkan_axe_sweep", "polkan_axe_sweep", WeaponActionSpec.SHIFT_LEFT_CLICK, Readiness.DEADLINE),
                new HudSlot("polkan_axe_command", "polkan_axe_command", WeaponActionSpec.SHIFT_RIGHT_CLICK, Readiness.DEADLINE))),
    DIV_STAFF("div_staff", "Посох четырёх проклятий", 20F, 1.3F, 1200, "ПКМ: метка; Shift+ЛКМ: веер; Shift+ПКМ: взрыв четырёх меток.",
            Rank.EPIC, false, false, false, 0F, 14,
            List.of("ПКМ — Проклятая метка: 26 урона; дальность 24 блока.",
                "Shift + ЛКМ — Веер проклятий: 26 урона; радиус 7 блоков.",
                "Shift + ПКМ — Взрыв меток: 36 урона; требует четыре метки; перезарядка 6 сек."),
            List.of(new HudSlot("div_staff_cursed_mark", "div_staff_cursed_mark", WeaponActionSpec.RIGHT_CLICK, Readiness.DEADLINE),
                new HudSlot("div_staff_curse_fan", "div_staff_curse_fan", WeaponActionSpec.SHIFT_LEFT_CLICK, Readiness.DEADLINE),
                new HudSlot("div_staff_mark_burst", "div_staff_mark_burst", WeaponActionSpec.SHIFT_RIGHT_CLICK, Readiness.DEADLINE))),
    DIV_BOW("div_bow", "Лук проклятых перьев", 0F, 0F, 1050, "Shift+ЛКМ: веер; Shift+ПКМ: пробивающее перо.",
            Rank.EPIC, true, false, false, 0F, 12,
            List.of("ПКМ — Выстрел: удерживайте и отпустите.",
                "Shift + ЛКМ — Веер перьев: до трёх стрел по 23 урона с проклятием; перезарядка 5 сек.",
                "Shift + ПКМ — Пробивающее перо: 38 урона с проклятием; перезарядка 8 сек."),
            List.of(new HudSlot("winter_bow_draw", "winter_bow_draw", WeaponActionSpec.RIGHT_CLICK, Readiness.VANILLA),
                new HudSlot("div_bow_feather_fan", "div_bow_feather_fan", WeaponActionSpec.SHIFT_LEFT_CLICK, Readiness.DEADLINE),
                new HudSlot("div_bow_piercing_feather", "div_bow_piercing_feather", WeaponActionSpec.SHIFT_RIGHT_CLICK, Readiness.DEADLINE))),
    SKARAPEYA_WHIP("skarapeya_whip", "Кнут семи змей", 27F, 1.4F, 1600, "ПКМ: хлёсткий удар; Shift+ЛКМ: круговой удар; Shift+ПКМ: яд.",
            Rank.EPIC, false, false, true, 1.5F, 14,
            List.of("ПКМ — Хлёсткий удар: 34 урона; дальность 12 блоков.",
                "Shift + ЛКМ — Круговой удар: 28 урона; радиус 5 блоков.",
                "Shift + ПКМ — Смена яда: семь видов."),
            List.of(new HudSlot("skarapeya_whip_strike", "skarapeya_whip_strike", WeaponActionSpec.RIGHT_CLICK, Readiness.DEADLINE),
                new HudSlot("skarapeya_whip_sweep", "skarapeya_whip_sweep", WeaponActionSpec.SHIFT_LEFT_CLICK, Readiness.DEADLINE),
                new HudSlot("skarapeya_gusli_poison_mode", "skarapeya_gusli_poison_mode", WeaponActionSpec.SHIFT_RIGHT_CLICK, Readiness.DEADLINE))),
    SKARAPEYA_NEEDLE("skarapeya_needle", "Игла Скарапеи", 3F, 1F, 640, "ЛКМ: выстрел; ПКМ: ядовитая нить; Shift+ЛКМ: три иглы; Shift+ПКМ: яд. Расходуется прочность, не боеприпасы.",
            Rank.EPIC, false, false, true, 0F, 15,
            List.of("ЛКМ — Ядовитая игла: 24 урона, перезарядка 0,4 сек.",
                "Shift + ЛКМ — Тройной выстрел: до трёх игл; перезарядка 3 сек.",
                "Shift + ПКМ — Смена яда: семь видов.",
                "Ограничение: расходует 1 прочность за иглу, не требует боеприпасов."),
            List.of(new HudSlot("skarapeya_needle_shot", "skarapeya_needle_shot", WeaponActionSpec.LEFT_CLICK, Readiness.DEADLINE),
                new HudSlot("skarapeya_needle_venom_thread", "skarapeya_needle_venom_thread", WeaponActionSpec.RIGHT_CLICK, Readiness.DEADLINE),
                new HudSlot("skarapeya_needle_triple_shot", "skarapeya_needle_triple_shot", WeaponActionSpec.SHIFT_LEFT_CLICK, Readiness.DEADLINE),
                new HudSlot("skarapeya_gusli_poison_mode", "skarapeya_gusli_poison_mode", WeaponActionSpec.SHIFT_RIGHT_CLICK, Readiness.DEADLINE))),
    STEPPE_SWORD("steppe_sword", "Степной меч", 12F, 1.6F, 1100, "ПКМ: специальный удар.",
            Rank.UNCOMMON, false, false, false, 0F, 2,
            List.of("ПКМ — Размашистый удар: 14 урона; перезарядка 5 сек."),
            List.of(new HudSlot("winter_sword_wave", "winter_sword_wave", WeaponActionSpec.RIGHT_CLICK, Readiness.DEADLINE))),
    STEPPE_AXE("steppe_axe", "Степной топор", 16F, 1F, 1100, "ПКМ: специальный удар.",
            Rank.UNCOMMON, false, false, false, 0F, 2,
            List.of("ПКМ — Тяжёлый удар: 22 урона; перезарядка 5 сек."),
            List.of(new HudSlot("winter_axe_crush", "winter_axe_crush", WeaponActionSpec.RIGHT_CLICK, Readiness.DEADLINE))),
    STEPPE_MACE("steppe_mace", "Степная булава", 18F, 0.85F, 1100, "ПКМ: специальный удар.",
            Rank.UNCOMMON, false, false, false, 0F, 2,
            List.of("ПКМ — Удар булавы: 20 урона по области; перезарядка 5 сек."),
            List.of(new HudSlot("winter_mace_slam", "winter_mace_slam", WeaponActionSpec.RIGHT_CLICK, Readiness.DEADLINE))),
    STEPPE_HALBERD("steppe_halberd", "Степная алебарда", 14F, 1.15F, 1100, "ПКМ: специальный удар.",
            Rank.UNCOMMON, false, false, false, 1.5F, 14,
            List.of("ПКМ / Shift + ЛКМ — Размах: 16 урона по области.",
                "Shift + ПКМ — Волна: 18 урона, дальность 7 блоков; перезарядка 5 сек."),
            List.of(new HudSlot("winter_halberd_sweep", "winter_halberd_sweep", WeaponActionSpec.RIGHT_CLICK, Readiness.DEADLINE),
                new HudSlot("winter_halberd_sweep", "winter_halberd_sweep", WeaponActionSpec.SHIFT_LEFT_CLICK, Readiness.DEADLINE),
                new HudSlot("winter_halberd_projectile", "winter_halberd_projectile", WeaponActionSpec.SHIFT_RIGHT_CLICK, Readiness.DEADLINE))),
    STEPPE_SCYTHE("steppe_scythe", "Степная коса", 13F, 1.25F, 1100, "ПКМ: специальный удар.",
            Rank.UNCOMMON, false, false, false, .75F, 2,
            List.of("ПКМ — Жатва: 15 урона по области; перезарядка 5 сек."),
            List.of(new HudSlot("winter_scythe_harvest", "winter_scythe_harvest", WeaponActionSpec.RIGHT_CLICK, Readiness.DEADLINE))),
    STEPPE_SPEAR("steppe_spear", "Степное копьё", 12F, 1.5F, 1100, "ПКМ: специальный удар.",
            Rank.UNCOMMON, false, false, false, .75F, 2,
            List.of("ПКМ — Возвратное копьё: 16 урона; перезарядка 4 сек."),
            List.of(new HudSlot("winter_captain_throw", "winter_captain_throw", WeaponActionSpec.RIGHT_CLICK, Readiness.DEADLINE))),
    STEPPE_BOW("steppe_bow", "Степной лук", 0F, 0F, 680, "Обычный выстрел.",
            Rank.UNCOMMON, true, false, false, 0F, 0,
            List.of("ПКМ — Выстрел: удерживайте и отпустите."),
            List.of(new HudSlot("winter_bow_draw", "winter_bow_draw", WeaponActionSpec.RIGHT_CLICK, Readiness.VANILLA))),
    STEPPE_CROSSBOW("steppe_crossbow", "Степной арбалет", 0F, 0F, 720, "Обычная зарядка и выстрел.",
            Rank.UNCOMMON, false, false, false, 0F, 0,
            List.of("ПКМ — Зарядка и выстрел: удерживайте для зарядки."),
            List.of(new HudSlot("winter_crossbow_load", "winter_crossbow_load", WeaponActionSpec.RIGHT_CLICK, Readiness.VANILLA)));

    public enum Rank { UNCOMMON, RARE, EPIC }
    public enum Readiness { DEADLINE, VANILLA, PASSIVE }

    /** Split blade forms change the icon, not the persisted action key. */
    public record HudSlot(String icon, String splitIcon, WeaponActionSpec action, Readiness readiness) {
        public String icon(boolean split) {
            return split ? splitIcon : icon;
        }

        public String label() {
            return action == null ? "" : action.label;
        }
    }

    public final String id, name, tip;
    public final float damage, speed, reach;
    public final int durability;
    public final Rank rank;
    public final boolean bow, pair, serpent;
    private final int inputMask;
    private final List<String> descriptions;
    private final List<HudSlot> hudSlots;
    private final List<String> cooldownKeys;
    private static final Map<String, SteppeWeaponSpec> BY_ID = index();

    SteppeWeaponSpec(String id, String name, float damage, float speed, int durability, String tip,
                     Rank rank, boolean bow, boolean pair, boolean serpent, float reach, int inputMask,
                     List<String> descriptions, List<HudSlot> hudSlots) {
        this.id = id;
        this.name = name;
        this.damage = damage;
        this.speed = speed;
        this.durability = durability;
        this.tip = tip;
        this.rank = rank;
        this.bow = bow;
        this.pair = pair;
        this.serpent = serpent;
        this.reach = reach;
        this.inputMask = inputMask;
        this.descriptions = List.copyOf(descriptions);
        this.hudSlots = List.copyOf(hudSlots);
        this.cooldownKeys = List.of(legacyKey(id, 0), legacyKey(id, 1), legacyKey(id, 2), legacyKey(id, 3));
        int declared = 0;
        for (HudSlot slot : hudSlots) {
            if (slot.readiness() == Readiness.DEADLINE) {
                int bit = 1 << slot.action().wireId;
                if ((declared & bit) != 0) throw new IllegalStateException("Duplicate steppe slot " + id);
                declared |= bit;
            }
        }
        if (declared != inputMask) throw new IllegalStateException("Steppe input/HUD mismatch " + id);
    }

    private static Map<String, SteppeWeaponSpec> index() {
        var result = new HashMap<String, SteppeWeaponSpec>();
        for (var spec : values()) {
            if (result.put(spec.id, spec) != null) throw new IllegalStateException("Duplicate steppe ID " + spec.id);
        }
        return Map.copyOf(result);
    }

    public static SteppeWeaponSpec byId(String id) {
        return id == null ? null : BY_ID.get(id);
    }

    public boolean standard() {
        return id.startsWith("steppe_");
    }

    public boolean intercepts(WeaponActionSpec action) {
        return action != null && (inputMask & (1 << action.wireId)) != 0;
    }

    private static String legacyKey(String id, int action) {
        return "SteppeCD_" + id + "_" + action;
    }

    public String cooldownKey(WeaponActionSpec action) {
        return cooldownKeys.get(action.wireId);
    }

    public List<String> cooldownKeys() {
        return cooldownKeys;
    }

    public List<String> descriptions() {
        return descriptions;
    }

    public List<HudSlot> hudSlots() {
        return hudSlots;
    }
    @Override public String id() { return id; }
    @Override public Family family() { return Family.STEPPE; }
    @Override public Rarity rarity() { return Rarity.valueOf(rank.name()); }

}
