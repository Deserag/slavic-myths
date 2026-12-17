package org.slavicmyths.znakharstvo;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;

/** One bounded, server-authoritative burst per successful medicinal or ritual action.
 * Uses ordinary Minecraft particles and sounds, no custom renderer or per-tick state.
 */
final class ZnakharFeedback {
    enum Tone { HEAL, CLEANSE, VITAL, HERBAL, RITUAL }
    static void burst(LivingEntity target,Tone tone){
        if(!(target.level() instanceof ServerLevel level))return;
        ParticleOptions particle=switch(tone){
            case HEAL -> ParticleTypes.HEART;
            case CLEANSE -> ParticleTypes.WAX_OFF;
            case VITAL, HERBAL -> ParticleTypes.HAPPY_VILLAGER;
            case RITUAL -> ParticleTypes.WITCH;
        };
        int count=tone==Tone.HEAL?4:8;
        level.sendParticles(particle,target.getX(),target.getY()+target.getBbHeight()*.6,target.getZ(),
            count,.28,.32,.28,.015);
    }
    static void sound(LivingEntity target,boolean liquid){
        if(!(target.level() instanceof ServerLevel level))return;
        SoundEvent sound=liquid?SoundEvents.GENERIC_DRINK:SoundEvents.BUNDLE_INSERT;
        level.playSound(null,target.blockPosition(),sound,SoundSource.PLAYERS,.65F,1F);
    }
    private ZnakharFeedback(){}
}
