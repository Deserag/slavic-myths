package org.slavicmyths.textile;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Animal;
import org.slavicmyths.combat.CombatTargeting;
import org.slavicmyths.combat.CreatureProperties;
import org.slavicmyths.entity.boss.savanna.SavannaAnimal;
import org.slavicmyths.entity.creatures.wildlife.WildlifeEntity;
import org.slavicmyths.husbandry.YardAnimal;

/** Real adult fauna only. Boss rewards and summoned/story actors keep their native loot path. */
public final class CarcassAnimals {
    private static final net.minecraft.tags.TagKey<net.minecraft.world.entity.EntityType<?>> BOSS_LOOT=net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ENTITY_TYPE,Textiles.id("boss_threat"));
    private static final net.minecraft.tags.TagKey<net.minecraft.world.entity.EntityType<?>> ADDITIONAL=net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ENTITY_TYPE,Textiles.id("carcass_animals"));
    private CarcassAnimals() {}
    public static boolean eligible(LivingEntity animal) {
        if (animal.isBaby() || animal.getType().is(CombatTargeting.BOSS)
            || animal.getType().is(BOSS_LOOT) || animal.getType().is(CombatTargeting.STORY)
            || CombatTargeting.affiliation(animal) != null
            || CreatureProperties.traits(animal).contains(CreatureProperties.Trait.SUMMONED)) return false;
        // Fox gifts and undead horses keep their native loot. Equine equipment is
        // separated from natural leather by TextileEvents before bundling.
        if(animal instanceof net.minecraft.world.entity.animal.horse.SkeletonHorse||animal instanceof net.minecraft.world.entity.animal.horse.ZombieHorse||animal instanceof net.minecraft.world.entity.animal.Fox)return false;
        if (animal instanceof WildlifeEntity wildlife && wildlife.isMother()) return false;
        if (animal instanceof SavannaAnimal savanna && (savanna.polkanGuard() || savanna.isEncounterMember())) return false;
        if (animal instanceof Animal) return true;
        boolean mod = BuiltInRegistries.ENTITY_TYPE.getKey(animal.getType()).getNamespace().equals("slavicmyths");
        return mod && (animal instanceof WildlifeEntity || animal instanceof SavannaAnimal || animal.getType().is(ADDITIONAL)
            || CreatureProperties.nature(animal) == CreatureProperties.Nature.ANIMAL);
    }
    public static Carcass.Kind kind(LivingEntity animal) {
        if (animal instanceof YardAnimal yard) return switch (yard.kind) {
            case 0 -> Carcass.Kind.GOOSE; case 1 -> Carcass.Kind.DUCK; default -> Carcass.Kind.DOMESTIC_GOAT;
        };
        if (animal instanceof net.minecraft.world.entity.animal.Cow) return Carcass.Kind.COW;
        if (animal instanceof net.minecraft.world.entity.animal.Pig) return Carcass.Kind.PIG;
        if (animal instanceof net.minecraft.world.entity.animal.Sheep) return Carcass.Kind.SHEEP;
        if (animal instanceof net.minecraft.world.entity.animal.Rabbit) return Carcass.Kind.RABBIT;
        return Carcass.Kind.GENERIC;
    }
}
