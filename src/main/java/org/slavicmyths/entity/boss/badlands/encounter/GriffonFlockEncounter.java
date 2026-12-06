package org.slavicmyths.entity.boss.badlands.encounter;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.slavicmyths.registry.ModEntities;
import org.slavicmyths.entity.boss.badlands.GriffonBoss;
import org.slavicmyths.entity.boss.badlands.GriffonVulture;

/** Boss-bound flock membership, transactional spawning, orders and release. */
public final class GriffonFlockEncounter {
    private GriffonFlockEncounter() {}

public static List<GriffonVulture> flock(GriffonBoss boss,ServerLevel w){return w.getEntitiesOfClass(GriffonVulture.class,boss.getBoundingBox().inflate(96),v->v.isAlive()&&v.belongsTo(boss.getUUID()));}

public static void orderFlock(GriffonBoss boss,ServerLevel w,ServerPlayer p){for(var v:flock(boss,w))v.bossOrder(p,w.getGameTime()+600);}

public static boolean spawnFlock(GriffonBoss boss,ServerLevel w,int count,Vec3 home){
        if(count<=0)return true;
        List<GriffonVulture> made=new ArrayList<>();
        Vec3 center=home==null?boss.position():home;
        for(int i=0;i<36&&made.size()<count;i++){
            double a=i*Math.PI/6,rad=4+(i/12)*2;
            Vec3 pos=center.add(Math.cos(a)*rad,4+(i/12)*2,Math.sin(a)*rad);
            BlockPos bp=BlockPos.containing(pos);
            if(!w.hasChunkAt(bp)||pos.y>w.getMaxBuildHeight()-3||!w.getFluidState(bp).isEmpty())continue;
            var v=ModEntities.GRIFFON_VULTURE.get().create(w);if(v==null)continue;
            v.moveTo(pos.x,pos.y,pos.z,boss.getYRot(),0);
            if(!w.noCollision(v,v.getBoundingBox())||made.stream().anyMatch(x->x.getBoundingBox().intersects(v.getBoundingBox())))continue;
            v.bindBoss(boss);made.add(v);
        }
        if(made.size()!=count)return false;
        List<GriffonVulture> added=new ArrayList<>();
        for(var v:made){if(!w.addFreshEntity(v)){added.forEach(Entity::discard);return false;}added.add(v);}
        return true;
    }

public static void releaseFlock(GriffonBoss boss,ServerLevel w){for(var v:flock(boss,w)){if(org.slavicmyths.dungeon.DungeonGuardians.guardian(boss))v.discard();else v.releaseBoss();}}
}
