package org.slavicmyths.entity.boss.nether.rules;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import org.slavicmyths.blackcinder.CinderConfig;
import org.slavicmyths.blackcinder.CinderContent;
import org.slavicmyths.burningislands.IslandsContent;
import org.slavicmyths.navya.NavyaContent;
import org.slavicmyths.losthalls.PostenEncounters;
import org.slavicmyths.entity.boss.nether.posad.PosadBoss;

/** Native attribute builders for regional Nether entities. Existing kinds/config remain authoritative.
 * No registration, config read or gameplay side effect occurs until a native factory calls a builder.
 */
public final class NetherEntityAttributes {
    private NetherEntityAttributes(){}
    public static AttributeSupplier.Builder cinder(CinderContent.Kind k) {return Mob.createMobAttributes().add(Attributes.MAX_HEALTH,CinderConfig.health(k)).add(Attributes.ATTACK_DAMAGE,switch(k){case COAL_CRAWLER->9;case ASH_SPIRIT->6;case PEKELNIK->11;case SPARKLING->0;case ZHARENITSA->17.5;}).add(Attributes.ARMOR,k==CinderContent.Kind.ZHARENITSA?6:0).add(Attributes.MOVEMENT_SPEED,.25).add(Attributes.FLYING_SPEED,k==CinderContent.Kind.ZHARENITSA?.38:.3).add(Attributes.FOLLOW_RANGE,32).add(Attributes.KNOCKBACK_RESISTANCE,k==CinderContent.Kind.ZHARENITSA?.8:.2);}

    public static AttributeSupplier.Builder islands(IslandsContent.Kind k) {return Mob.createMobAttributes().add(Attributes.MAX_HEALTH,k==IslandsContent.Kind.MAGMA_LORD?1400:k==IslandsContent.Kind.VENT_GOLEM?150:55).add(Attributes.ATTACK_DAMAGE,switch(k){case HEAT_SALAMANDER->6;case SLAG_CRAB->7;case VENT_GOLEM->12;case MAGMA_LORD->17.5;}).add(Attributes.MOVEMENT_SPEED,switch(k){case HEAT_SALAMANDER->.24;case SLAG_CRAB->.20;case VENT_GOLEM->.18;case MAGMA_LORD->.23;}).add(Attributes.ARMOR,k==IslandsContent.Kind.MAGMA_LORD?14:0).add(Attributes.FOLLOW_RANGE,32).add(Attributes.KNOCKBACK_RESISTANCE,k==IslandsContent.Kind.MAGMA_LORD?.85:k==IslandsContent.Kind.VENT_GOLEM?.65:.15);}

    public static AttributeSupplier.Builder navya(NavyaContent.Kind kind) {
        double hp=switch(kind){case NAVKA->80;case ROOTLING->120;case CRAWLER->150;case WISP->20;case GUARDIAN->1000;};
        double damage=switch(kind){case NAVKA->6;case ROOTLING->9;case CRAWLER->10;case WISP->0;case GUARDIAN->17;};
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH,hp).add(Attributes.ATTACK_DAMAGE,damage)
                .add(Attributes.MOVEMENT_SPEED,kind==NavyaContent.Kind.GUARDIAN?.20:kind==NavyaContent.Kind.CRAWLER?.29:.25)
                .add(Attributes.ARMOR,kind==NavyaContent.Kind.GUARDIAN?8:0).add(Attributes.FLYING_SPEED,.3).add(Attributes.FOLLOW_RANGE,kind==NavyaContent.Kind.GUARDIAN?40:32)
                .add(Attributes.KNOCKBACK_RESISTANCE,kind==NavyaContent.Kind.GUARDIAN?.9:kind==NavyaContent.Kind.ROOTLING?.4:0);
    }

    public static AttributeSupplier.Builder posad(PosadBoss.Kind kind) {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, kind == PosadBoss.Kind.MYTAR ? 1350D : 1800D).add(Attributes.MOVEMENT_SPEED, kind == PosadBoss.Kind.MYTAR ? .27D : .22D).add(Attributes.ATTACK_DAMAGE, kind == PosadBoss.Kind.MYTAR ? 10D : 15D).add(Attributes.ARMOR, kind == PosadBoss.Kind.MYTAR ? 10D : 8D).add(Attributes.ARMOR_TOUGHNESS, kind == PosadBoss.Kind.MYTAR ? 4D : 2D).add(Attributes.KNOCKBACK_RESISTANCE, kind == PosadBoss.Kind.MYTAR ? .65D : .85D).add(Attributes.FOLLOW_RANGE, kind == PosadBoss.Kind.MYTAR ? 36D : 28D);
    }

    public static AttributeSupplier.Builder ritual(boolean morova) {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH,morova?1600:2200)
            .add(Attributes.MOVEMENT_SPEED,morova?0.28:0.235)
            .add(Attributes.ATTACK_DAMAGE,morova?7:15)
            .add(Attributes.ARMOR,morova?10:18)
            .add(Attributes.KNOCKBACK_RESISTANCE,morova?0.45:0.8)
            .add(Attributes.FOLLOW_RANGE,36);
    }

    public static AttributeSupplier.Builder posten(){return Mob.createMobAttributes().add(Attributes.MAX_HEALTH,PostenEncounters.MAX_HEALTH).add(Attributes.ARMOR,6).add(Attributes.MOVEMENT_SPEED,.22).add(Attributes.FOLLOW_RANGE,32).add(Attributes.KNOCKBACK_RESISTANCE,.8);}
}
