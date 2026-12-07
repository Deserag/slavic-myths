package org.slavicmyths.content.weapons.badlands;

import org.slavicmyths.combat.definitions.WeaponDefinition;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.slavicmyths.combat.abilities.WeaponActionSpec;

/** Immutable badlands definitions; registry objects and effect execution are separate. */
public enum BadlandsWeaponSpec implements WeaponDefinition {
        SWORD("badlands_sword","Малахитовый меч",0,16,1.6F,1400,"Размах"),
        AXE("badlands_axe","Малахитовый топор",0,22,1F,1400,"Тяжёлый удар"),
        SPEAR("badlands_spear","Малахитовое копьё",0,17,1.3F,1400,"Бросок копья"),
        BERDYSH("badlands_berdysh","Малахитовый бердыш",0,20,1.05F,1400,"Широкий размах"),
        MACE("badlands_mace","Малахитовая булава",0,23,.85F,1400,"Удар по земле"),
        SCYTHE("badlands_scythe","Малахитовая коса",0,18,1.25F,1400,"Жатва"),
        BOW("badlands_bow","Малахитовый лук",0,0,0,1400,"Прицельный выстрел"),
        CROSSBOW("badlands_crossbow","Малахитовый самострел",0,0,0,1400,"Тяжёлый болт"),
        HORN("badlands_wind_horn","Рожок буйных ветров",1,22,1.2F,1800,"Глас ветра","Песнь небес"),
        TONGS("badlands_gold_tongs","Златые кузнечные клещи",1,24,1.05F,1900,"Золотой капкан","Золотая жила"),
        HEART("badlands_clay_heart","Сердце живой глины",2,0,0,2400,"Кулак Иванушки","Глиняное погребение","Живая глина","Воплощение Иванушки"),
        GREAT_BOW("badlands_great_bow","Великий лук гиблой земли",2,0,0,2400,"Каменное копьё","Ядовитое жало","Пронзающая смерть","Проклятие Василиска"),
        FURNACE("badlands_aspid_furnace","Горн Аспида",2,0,0,2400,"Раскалённый самородок","Дыхание Аспида","Медная картечь","Пробуждение горнила"),
        GAUNTLETS("badlands_malachite_gauntlets","Малахитовые рукавицы",2,0,0,2400,"Парящие молоты","Магическая кирка","Власть над водой","Власть над огнём"),
        CROWN("badlands_copper_crown","Медный венец",2,0,0,2400,"Рудный залп","Шипы недр","Магнитное притяжение","Призыв малахитовых големов");

    public final String id;
    public final String name;
    public final int rank;
    public final int durability;
    public final float damage;
    public final float speed;
    public final List<String> skills;
    private final List<String> keys;
    private final List<String> icons;
    private static final int[] LEGENDARY_COOLDOWNS = {100,200,400,700};
    private static final int[] GREAT_BOW_COOLDOWNS = {40,200,400,700};

    public int cooldownTicks(int slot) {
        return switch(this) {
            case SWORD,AXE,BERDYSH,MACE,SCYTHE -> 100;
            case SPEAR -> 80;
            case BOW,CROSSBOW -> 0;
            case HORN -> slot==0?160:300;
            case TONGS -> slot==0?180:320;
            case GREAT_BOW -> GREAT_BOW_COOLDOWNS[slot];
            // Owner decision 2026-12-06: ordinary LMB at most 2.5 seconds; Shift skills unchanged.
            case HEART,FURNACE,GAUNTLETS,CROWN -> slot==0?50:LEGENDARY_COOLDOWNS[slot];
        };
    }

    private static final String[] LABELS = {"L", "R", "S+L", "S+R"};
    private static final String[] GREAT_LABELS = {"R", "L", "S+L", "S+R"};
    private static final Map<String, BadlandsWeaponSpec> BY_ID = Arrays.stream(values())
            .collect(Collectors.toUnmodifiableMap(spec -> spec.id, Function.identity()));

    BadlandsWeaponSpec(String id, String name, int rank, float damage, float speed,
            int durability, String... skills) {
        this.id=id;this.name=name;this.rank=rank;this.damage=damage;this.speed=speed;
        this.durability=durability;this.skills=List.of(skills);
        this.keys=java.util.stream.IntStream.range(0,skills.length).mapToObj(i->BadlandsWeaponState.deadline(id,i)).toList();
        this.icons=java.util.stream.IntStream.range(0,skills.length).mapToObj(i->id+"_"+i).toList();
    }

    public static BadlandsWeaponSpec byId(String id) { return id==null?null:BY_ID.get(id); }
    public boolean bow() { return this==BOW || this==GREAT_BOW; }
    public int slot(WeaponActionSpec action) {
        int a=action.wireId;
        if(this==GREAT_BOW)return switch(a){case 0->1;case 1->0;case 2->2;case 3->3;default->-1;};
        if(rank==2)return a;
        if(this==CROSSBOW||this==BOW)return a==1?0:-1;
        return a==1?0:a==2&&rank==1?1:-1;
    }
    public String key(int slot) {
        return slot>=0 && slot<keys.size()?keys.get(slot):BadlandsWeaponState.deadline(id,slot);
    }
    public String icon(int slot) {
        return slot>=0 && slot<icons.size()?icons.get(slot):id+"_"+slot;
    }
    public String keyLabel(int i) {
        if(this==GREAT_BOW)return GREAT_LABELS[i];
        return rank==2?LABELS[i]:i==0?"R":"S+L";
    }
    @Override public String id() { return id; }
    @Override public Family family() { return Family.BADLANDS; }
    @Override public Rarity rarity() { return rank==2?Rarity.EPIC:rank==1?Rarity.RARE:Rarity.UNCOMMON; }

}
