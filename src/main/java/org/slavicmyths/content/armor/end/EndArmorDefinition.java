package org.slavicmyths.content.armor.end;

import java.util.List;

/** Immutable piece values in helmet, chestplate, leggings, boots order. Health is in HP. */
public enum EndArmorDefinition {
    WANDERER("end_wanderer", List.of(5,10,8,5), List.of(4,8,6,4), 3F,.10F,1500,.20),
    LORD("end_lord", List.of(6,12,9,5), List.of(5,10,8,5), 4F,.125F,1700,.15),
    MAGISTER("academy_magister", List.of(6,12,10,6), List.of(6,10,8,6), 4.5F,.15F,1800,.15);

    public static final int VOID_RESCUE_TICKS=72000, LORD_STEP_TICKS=1200;
    public static final int SHIELD_MAX=12, SHIELD_DELAY=160, SHIELD_REGEN=2, SHIELD_INTERVAL=20;
    public static final int LORD_CHARGES=10, REFLECT_TICKS=600, RESONANCE_TICKS=200;
    public static final float STEP_RANGE=10F, BURST_DAMAGE=12F, BURST_RADIUS=3F;
    public final String id;
    public final List<Integer> defense, health;
    public final float toughness, knockback;
    public final int durability;
    public final double speed;
    EndArmorDefinition(String id,List<Integer> defense,List<Integer> health,float toughness,float knockback,int durability,double speed){
        this.id=id;this.defense=List.copyOf(defense);this.health=List.copyOf(health);
        this.toughness=toughness;this.knockback=knockback;this.durability=durability;this.speed=speed;
    }
}
