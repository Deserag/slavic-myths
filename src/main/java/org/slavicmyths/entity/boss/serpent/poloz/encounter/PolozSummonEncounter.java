package org.slavicmyths.entity.boss.serpent.poloz.encounter;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import org.slavicmyths.entity.creatures.spirits.LandSpiritEntity;
import org.slavicmyths.registry.ModEntities;
import org.slavicmyths.entity.boss.serpent.poloz.GreatPoloz;
import org.slavicmyths.entity.boss.serpent.poloz.combat.PolozAttackExecution.Particles;

/** Summon composition, placement, ownership and successful-add effects. */
public final class PolozSummonEncounter {
 private PolozSummonEncounter(){}
 public static void summon(GreatPoloz boss,ServerLevel w,RandomSource random,Particles fx){int count=boss.phase()==3?6:4;for(int i=0;i<count&&boss.minions.size()<8;i++){EntityType<? extends LandSpiritEntity> type=i<2?ModEntities.KIKIMORA.get():i==4?ModEntities.LESHY.get():ModEntities.POLUDNITSA.get();var m=type.create(w);if(m==null)continue;double a=random.nextDouble()*Math.PI*2;BlockPos p=boss.blockPosition().offset((int)(Math.cos(a)*9),0,(int)(Math.sin(a)*9));if(!w.hasChunkAt(p))continue;p=w.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,p);m.moveTo(Vec3.atBottomCenterOf(p));m.getPersistentData().putUUID("summonedByPolozUUID",boss.getUUID());if(m.mor.apply(true)&&w.noCollision(m)&&w.addFreshEntity(m)){boss.minions.add(m.getUUID());fx.emit(w,net.minecraft.core.particles.ParticleTypes.ENCHANT,m.position().add(0,.6,0),8,.8);}}}
}
