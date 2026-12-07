package org.slavicmyths.entity.boss.sisters.encounter;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.slavicmyths.entity.boss.sisters.*;
import org.slavicmyths.entity.boss.sisters.combat.SisterPairCombat;
import org.slavicmyths.sisters.SistersContent;

/** Owned spirit and bone-wall creation with original caps and placement. */
public final class SisterSummons {
    private SisterSummons(){}
    public static void createWall(SisterBoss boss,ServerLevel world,LivingEntity target){
        if (world.getEntitiesOfClass(BoneBarrier.class,boss.getBoundingBox().inflate(35)).size()>=10)return;
        Vec3 backwards=target.getLookAngle().multiply(-1,0,-1).normalize();
        if (backwards.lengthSqr()<.01) backwards=target.position().subtract(boss.position()).multiply(1,0,1).normalize();
        Vec3 center=target.position().add(backwards.scale(3.0));
        Vec3 side=new Vec3(-backwards.z,0,backwards.x);
        for (int i=-2;i<=2;i++) {
            Vec3 site=center.add(side.scale(i*.96));
            BlockPos ground=BlockPos.containing(site);
            if(!world.hasChunkAt(ground) || !world.getBlockState(ground).getCollisionShape(world,ground).isEmpty())continue;
            BoneBarrier part=SistersContent.BARRIER.get().create(world);
            if(part==null)continue;
            part.setPos(site.x,site.y,site.z);
            if(!world.noCollision(part) || !world.getEntitiesOfClass(Player.class,part.getBoundingBox().inflate(.3)).isEmpty())continue;
            part.bind(boss,Math.abs(i)*2);
            world.addFreshEntity(part);
        }
    }
    public static void summonSpirits(SisterBoss boss,ServerLevel world,LivingEntity target){
        int active=world.getEntitiesOfClass(FeverSpirit.class,boss.getBoundingBox().inflate(36),e -> boss.getUUID().equals(e.ownerId())).size();
        for(int i=0;i<Math.min(boss.enraged()?3:2,6-active);i++) {
            FeverSpirit spirit=SistersContent.SPIRIT.get().create(world);
            if(spirit==null)break;
            Vec3 spawn=SisterPairCombat.lanternOrigin(boss).add(Math.cos(i*2.3)*.35,-.25,Math.sin(i*2.3)*.35);
            spirit.setPos(spawn.x,spawn.y,spawn.z);
            if(!world.noCollision(spirit))continue;
            spirit.bind(boss,i);spirit.setTarget(target);world.addFreshEntity(spirit);
        }
    }
}
