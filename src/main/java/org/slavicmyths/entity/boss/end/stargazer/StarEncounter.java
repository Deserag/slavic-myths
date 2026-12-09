package org.slavicmyths.entity.boss.end.stargazer;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.slavicmyths.world.dimensions.end.StarObservatoryPlan;

/** The main indoor rotunda is the arena. Only the original generated projector can create a resident. */
public final class StarEncounter {
    public static BlockPos arenaCenter(BlockPos origin){
        var at=StarObservatoryPlan.ARENA;return origin.offset(at.x(),at.y(),at.z());
    }
    public static BlockPos residentProjector(BlockPos origin){
        var at=StarObservatoryPlan.DEVICES.get(StarObservatoryPlan.RESIDENT_DEVICE);
        return origin.offset(at.x(),at.y(),at.z());
    }
    public static boolean trySpawn(ServerLevel w,BlockPos origin){
        if(!w.dimension().equals(Level.END)||w.getDifficulty()==Difficulty.PEACEFUL)return false;
        BlockPos center=arenaCenter(origin);
        Vec3 home=Vec3.atBottomCenterOf(center);
        if(w.players().stream().noneMatch(p->p.isAlive()&&!p.isSpectator()&&!p.isCreative()&&p.position().distanceToSqr(home)<26*26))return false;
        return spawnForCommand(w,origin);
    }
    public static boolean spawnForCommand(ServerLevel w,BlockPos origin){
        if(!w.dimension().equals(Level.END)&&!w.dimension().equals(Level.OVERWORLD))return false;
        BlockPos center=arenaCenter(origin);
        Vec3 home=Vec3.atBottomCenterOf(center);
        var boss=StargazerContent.TYPE.get().create(w);if(boss==null)return false;
        for(int i=0;i<8;i++){
            double a=i*Math.PI/4;Vec3 at=home.add(Math.cos(a)*9,0,Math.sin(a)*9);
            boss.moveTo(at.x,at.y,at.z,0,0);
            if(!StarArena.safe(w,boss,at,center))continue;
            boss.bind(center);
            if(w.addFreshEntity(boss))return true;
        }
        return false;
    }
    private StarEncounter(){}
}
