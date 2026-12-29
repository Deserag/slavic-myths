package org.slavicmyths.entity.boss.savanna;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.*;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import org.slavicmyths.combat.CreatureHealthBalance;
import org.slavicmyths.registry.ModEntities;
import static org.slavicmyths.entity.boss.savanna.Polkan.*;

/** Original all-or-nothing herd placement and registration transaction. */
final class PolkanHerdEncounter {
    private PolkanHerdEncounter(){}
    static boolean spawn(Polkan owner,ServerLevel w,ServerPlayer summoner,boolean herdCreated,Runnable created){
        boolean dungeon=org.slavicmyths.dungeon.DungeonGuardians.guardian(owner);
        if(herdCreated||PolkanHerd.get(w).exists(owner.getUUID())||!dungeon&&!w.canSeeSky(owner.blockPosition())||!w.noCollision(owner))return false;
        if(!dungeon&&PolkanHerd.get(w).occupied(owner.getUUID(),owner.blockPosition()))return false;
        if(!dungeon&&!w.getEntitiesOfClass(Polkan.class,owner.getBoundingBox().inflate(128),p->p!=owner&&p.isAlive()).isEmpty())return false;
        List<SavannaAnimal> guards=new ArrayList<>();
        for(int i=0;i<HERD_SIZE;i++){
            SavannaAnimal a=ModEntities.POLKAN_TARPAN.get().create(w);if(a==null)return false;boolean found=false;
            for(int attempt=0;attempt<7&&!found;attempt++){
                double angle=i*Math.PI/4+attempt*.2,r=4+attempt*1.5;
                BlockPos col=BlockPos.containing(owner.getX()+Math.cos(angle)*r,owner.getY(),owner.getZ()+Math.sin(angle)*r);
                if(!w.hasChunkAt(col))continue;BlockPos p=dungeon?col:w.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,col);
                if(Math.abs(p.getY()-owner.getY())>4||!dungeon&&!w.canSeeSky(p)||!w.getFluidState(p).isEmpty()||!w.getBlockState(p.below()).isFaceSturdy(w,p.below(),Direction.UP)||(summoner!=null&&!w.mayInteract(summoner,p)))continue;
                a.moveTo(p.getX()+.5,p.getY(),p.getZ()+.5,owner.getYRot(),0);
                if(!w.noCollision(a)||a.getBoundingBox().intersects(owner.getBoundingBox())||guards.stream().anyMatch(g->g.getBoundingBox().intersects(a.getBoundingBox())))continue;found=true;
            }
            if(!found)return false;if(dungeon){a.getPersistentData().putUUID("SlavicDungeonGroup",owner.getPersistentData().getUUID("SlavicDungeonGroup"));a.getPersistentData().putLong("SlavicDungeonOrigin",owner.getPersistentData().getLong("SlavicDungeonOrigin"));}
            a.polkanOwner=owner.getUUID();a.polkanSlot=i;a.setHealth(50);guards.add(a);
        }
        List<SavannaAnimal> added=new ArrayList<>();for(SavannaAnimal a:guards){if(!w.addFreshEntity(a)){added.forEach(Entity::discard);return false;}added.add(a);}
        PolkanHerd.get(w).register(owner.getUUID(),guards);PolkanHerd.get(w).track(owner);created.run();return true;
    }
}
