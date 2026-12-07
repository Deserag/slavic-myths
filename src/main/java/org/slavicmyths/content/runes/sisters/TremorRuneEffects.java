package org.slavicmyths.content.runes.sisters;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import static org.slavicmyths.content.runes.sisters.TremorRune.hit;

/** Family-owned execution/presentation; the original facade preserves bootstrap and event/API entry points. */
final class TremorRuneEffects {
    public static void hit(LivingDamageEvent.Post event) {
        if(event.getNewDamage()<=0||!(event.getSource().getEntity() instanceof ServerPlayer player))return;
        LivingEntity victim=event.getEntity();
        boolean melee=event.getSource().getDirectEntity()==player;
        boolean arrow=event.getSource().getDirectEntity() instanceof AbstractArrow;
        if(!melee&&!arrow||!org.slavicmyths.rpg.Abilities.canHit(player,victim)
                ||!org.slavicmyths.content.runes.Runes.has(player.getMainHandItem(),"tremor_iii"))return;
        long now=player.serverLevel().getGameTime();
        if(victim.getPersistentData().getLong("SistersTremorRuneUntil")>now)return;
        victim.getPersistentData().putLong("SistersTremorRuneUntil",now+60);
        victim.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,90,1),player);
        player.serverLevel().sendParticles(ParticleTypes.PORTAL,victim.getX(),victim.getY()+.65,victim.getZ(),20,.6,.3,.6,.25);
        player.serverLevel().sendParticles(ParticleTypes.CRIT,victim.getX(),victim.getY()+.55,victim.getZ(),8,.5,.2,.5,.04);
    }
    private TremorRuneEffects() {}
}
