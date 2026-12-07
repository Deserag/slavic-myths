package org.slavicmyths.rpg.classes;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

/** Server-side messages, particles and sounds for class ultimate actions. */
public final class ClassUltimatePresentation {
    public static void feedback(ServerPlayer p,String reason){p.displayClientMessage(Component.translatable("classes.slavicmyths.ultimate_"+reason),true);}

    public static void visual(ServerPlayer p,Vec3 at,String skill){var particle=switch(skill){case "earth_thunder"->ParticleTypes.CLOUD;case "living_wall","sacred_circle"->ParticleTypes.ENCHANT;case "living_water"->ParticleTypes.HEART;case "plague_seal"->ParticleTypes.SPORE_BLOSSOM_AIR;case "shadow_pact","false_ambush"->ParticleTypes.SMOKE;case "blood_mark"->ParticleTypes.DAMAGE_INDICATOR;default->ParticleTypes.CRIT;};p.serverLevel().sendParticles(particle,at.x,at.y+.5,at.z,16,.7,.3,.7,.03);p.level().playSound(null,net.minecraft.core.BlockPos.containing(at),net.minecraft.sounds.SoundEvents.ENCHANTMENT_TABLE_USE,net.minecraft.sounds.SoundSource.PLAYERS,.5F,1);}

    private ClassUltimatePresentation(){}
}
