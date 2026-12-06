package org.slavicmyths.entity.boss.badlands.encounter;

import java.util.*;
import java.util.function.*;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;
import org.slavicmyths.registry.ModEntities;
import org.slavicmyths.entity.boss.badlands.Basilisk;
import org.slavicmyths.entity.boss.badlands.BasiliskGuard;
import org.slavicmyths.entity.boss.badlands.ClayGolem;
import org.slavicmyths.entity.boss.badlands.ClayGolemMinion;
import org.slavicmyths.entity.boss.badlands.kingdom.CopperMistress;
import org.slavicmyths.entity.boss.badlands.kingdom.CopperTrialGolem;
import static org.slavicmyths.entity.boss.badlands.rules.BasiliskRules.MAX_GUARDS;

/** Entity-specific summon policies; keep distinct caps, placement and bind order. */
public final class BadlandsSummons {
    private BadlandsSummons() {}

public static void summonBasilisk(Basilisk boss,ServerLevel w,IntUnaryOperator roll){
  int count=w.getEntitiesOfClass(BasiliskGuard.class,boss.getBoundingBox().inflate(64),g->g.belongsTo(boss.getUUID())).size(),want=Math.min(MAX_GUARDS-count,2+roll.applyAsInt(2));
  for(int i=0;i<24&&want>0;i++){double a=i*Math.PI/6;Vec3 p=boss.position().add(Math.cos(a)*5,0,Math.sin(a)*5);if(!w.hasChunkAt(BlockPos.containing(p)))continue;
   var g=ModEntities.BASILISK_GUARD.get().create(w);if(g==null)continue;g.moveTo(p.x,p.y,p.z,boss.getYRot(),0);BlockPos pos=BlockPos.containing(p);if(!w.noCollision(g,g.getBoundingBox())||!w.getBlockState(pos.below()).isFaceSturdy(w,pos.below(),net.minecraft.core.Direction.UP))continue;g.bind(boss);if(w.addFreshEntity(g))want--;
  }
 }

public static void summonClay(ClayGolem boss,ServerLevel w){
  long existing=w.getEntitiesOfClass(ClayGolemMinion.class,boss.getBoundingBox().inflate(64),m->m.belongsTo(boss.getUUID())).size();
  int count=(int)Math.min(4,Math.max(0,6-existing));
  for(int i=0;i<count;i++){double a=i*Math.PI/2;Vec3 v=boss.position().add(Math.cos(a)*4,0,Math.sin(a)*4);if(!w.hasChunkAt(BlockPos.containing(v)))continue;
   var m=ModEntities.CLAY_GOLEM_MINION.get().create(w);if(m==null)continue;m.bind(boss);m.moveTo(v.x,v.y,v.z,boss.getYRot(),0);if(w.noCollision(m,m.getBoundingBox()))w.addFreshEntity(m);}
 }

public static void summonCopper(CopperMistress boss,ServerLevel w,List<UUID> summons,IntSupplier phase,DoubleSupplier roll,Consumer<CopperTrialGolem> onSpawn){
        summons.removeIf(id->!(w.getEntity(id) instanceof CopperTrialGolem g)||!g.isAlive());
        int limit=phase.getAsInt()+1;
        for(int i=0;i<limit&&summons.size()<limit;i++){
            double a=2*Math.PI*i/limit+roll.getAsDouble()*.4;
            BlockPos pos=BlockPos.containing(boss.position().add(Math.cos(a)*3,0,Math.sin(a)*3));
            if(!w.hasChunkAt(pos)||!w.getBlockState(pos.below()).isSolidRender(w,pos.below()))continue;
            var g=org.slavicmyths.registry.ModEntities.COPPER_TRIAL_GOLEM.get().create(w);if(g==null)continue;
            g.bind(boss.getUUID(),w.getGameTime()+600);g.moveTo(pos.getX()+.5,pos.getY(),pos.getZ()+.5,boss.getYRot(),0);
            if(w.noCollision(g)&&w.addFreshEntity(g)){summons.add(g.getUUID());onSpawn.accept(g);}
        }
    }
}
