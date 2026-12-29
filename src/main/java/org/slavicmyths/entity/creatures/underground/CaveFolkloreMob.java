package org.slavicmyths.entity.creatures.underground;

import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import org.slavicmyths.entity.boss.underground.EncounterMob;

/** Ordinary cave encounters share native pursuit, home, action sync and one-shot spawn ownership. */
public abstract class CaveFolkloreMob extends EncounterMob {
    protected CaveFolkloreMob(EntityType<? extends Monster> type,Level level){super(type,level);}
    protected boolean strike(LivingEntity victim,float damage,double reach){
        return validTarget(victim)&&distanceToSqr(victim)<=reach*reach&&hasLineOfSight(victim)
            &&victim.hurt(damageSources().mobAttack(this),damage);
    }
    protected void stoneDust(double x,double y,double z,int count){
        if(level() instanceof ServerLevel world)world.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK,Blocks.STONE.defaultBlockState()),x,y,z,count,.12,.08,.12,.02);
    }
}
