package org.slavicmyths.entity.registry;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import org.slavicmyths.entity.creatures.wildlife.RiverFish;
import org.slavicmyths.entity.creatures.wildlife.WildlifeEntity;

/** Original native default attribute expressions, grouped by ordinary creature family. */
public final class CreatureAttributes {
    private CreatureAttributes(){}
    public static AttributeSupplier.Builder pike(){return RiverFish.createAttributes().add(Attributes.MAX_HEALTH,8).add(Attributes.MOVEMENT_SPEED,.7);}
    public static AttributeSupplier.Builder carp(){return RiverFish.createAttributes().add(Attributes.MAX_HEALTH,6).add(Attributes.MOVEMENT_SPEED,.5);}
    public static AttributeSupplier.Builder crayfish(){return RiverFish.createAttributes().add(Attributes.MAX_HEALTH,4).add(Attributes.MOVEMENT_SPEED,.25);}
    public static AttributeSupplier.Builder nochnitsa(){return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH,50).add(Attributes.ARMOR,0).add(Attributes.ATTACK_DAMAGE,6).add(Attributes.MOVEMENT_SPEED,.26).add(Attributes.FOLLOW_RANGE,24).add(Attributes.KNOCKBACK_RESISTANCE,.05);}
    public static AttributeSupplier.Builder bannik(){return Mob.createMobAttributes().add(Attributes.MAX_HEALTH,80).add(Attributes.MOVEMENT_SPEED,.26).add(Attributes.ATTACK_DAMAGE,7).add(Attributes.ARMOR,5).add(Attributes.KNOCKBACK_RESISTANCE,.7).add(Attributes.FOLLOW_RANGE,20);}
    public static AttributeSupplier.Builder domovoy(){
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 12).add(Attributes.MOVEMENT_SPEED, 0.25)
                .add(Attributes.FOLLOW_RANGE, 12).add(Attributes.ATTACK_DAMAGE, 2);}
    public static AttributeSupplier.Builder igosha(){return Mob.createMobAttributes().add(Attributes.MAX_HEALTH,30).add(Attributes.MOVEMENT_SPEED,.32).add(Attributes.ATTACK_DAMAGE,4).add(Attributes.FOLLOW_RANGE,24);}
    public static AttributeSupplier.Builder kikimora(){return Mob.createMobAttributes().add(Attributes.MAX_HEALTH,75).add(Attributes.MOVEMENT_SPEED,.28).add(Attributes.ATTACK_DAMAGE,5).add(Attributes.ARMOR,2).add(Attributes.FOLLOW_RANGE,28);}
    public static AttributeSupplier.Builder leshy(){return Mob.createMobAttributes().add(Attributes.MAX_HEALTH,200).add(Attributes.ARMOR,8).add(Attributes.MOVEMENT_SPEED,.30).add(Attributes.FOLLOW_RANGE,36).add(Attributes.ATTACK_DAMAGE,8).add(Attributes.KNOCKBACK_RESISTANCE,.25);}
    public static AttributeSupplier.Builder polevik(){return Mob.createMobAttributes().add(Attributes.MAX_HEALTH,44).add(Attributes.MOVEMENT_SPEED,.30).add(Attributes.ATTACK_DAMAGE,6).add(Attributes.ARMOR,3).add(Attributes.FOLLOW_RANGE,24);}
    public static AttributeSupplier.Builder poludnitsa(){return Mob.createMobAttributes().add(Attributes.MAX_HEALTH,100).add(Attributes.MOVEMENT_SPEED,.28).add(Attributes.ATTACK_DAMAGE,7).add(Attributes.ARMOR,4).add(Attributes.FOLLOW_RANGE,32);}
    public static AttributeSupplier.Builder bolotnik(){return Mob.createMobAttributes().add(Attributes.MAX_HEALTH,48).add(Attributes.MOVEMENT_SPEED,.20).add(Attributes.ATTACK_DAMAGE,7).add(Attributes.ARMOR,4).add(Attributes.KNOCKBACK_RESISTANCE,.4).add(Attributes.FOLLOW_RANGE,24);}
    public static AttributeSupplier.Builder rusalka(){return Mob.createMobAttributes().add(Attributes.MAX_HEALTH,28).add(Attributes.MOVEMENT_SPEED,.23).add(Attributes.ATTACK_DAMAGE,3).add(Attributes.FOLLOW_RANGE,20);}
    public static AttributeSupplier.Builder vodyanoy(){return Mob.createMobAttributes().add(Attributes.MAX_HEALTH,44).add(Attributes.MOVEMENT_SPEED,.21).add(Attributes.ATTACK_DAMAGE,5).add(Attributes.FOLLOW_RANGE,24);}
    public static AttributeSupplier.Builder wildlife(WildlifeEntity.Kind k){
  return Mob.createMobAttributes().add(Attributes.MAX_HEALTH,k==WildlifeEntity.Kind.BEAR?50:k==WildlifeEntity.Kind.CUB?12:k==WildlifeEntity.Kind.WOLF?30:k==WildlifeEntity.Kind.BOAR?36:k==WildlifeEntity.Kind.STAG?26:22)
   .add(Attributes.MOVEMENT_SPEED,k==WildlifeEntity.Kind.BEAR?.25:k==WildlifeEntity.Kind.CUB?.29:k==WildlifeEntity.Kind.WOLF?.32:k==WildlifeEntity.Kind.BOAR?.28:.34)
   .add(Attributes.ARMOR,k==WildlifeEntity.Kind.BEAR?3:k==WildlifeEntity.Kind.WOLF?1:k==WildlifeEntity.Kind.BOAR?2:0)
   .add(Attributes.ATTACK_DAMAGE,k==WildlifeEntity.Kind.BEAR?7:k==WildlifeEntity.Kind.WOLF?5:k==WildlifeEntity.Kind.BOAR?4:k==WildlifeEntity.Kind.STAG?4:0).add(Attributes.FOLLOW_RANGE,k==WildlifeEntity.Kind.BOAR?20:24);}
}
