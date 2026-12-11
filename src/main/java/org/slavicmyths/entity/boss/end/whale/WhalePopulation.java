package org.slavicmyths.entity.boss.end.whale;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

/** Rare encounter, independent of ordinary fauna quotas. Only already loaded chunks are considered. */
public final class WhalePopulation {
    public static void tick(LevelTickEvent.Post event){
        if(!(event.getLevel() instanceof ServerLevel w)||!w.dimension().equals(Level.END)
            ||w.getGameTime()%1200!=0||w.getDifficulty()==Difficulty.PEACEFUL
            ||!w.getGameRules().getBoolean(GameRules.RULE_DOMOBSPAWNING))return;
        for(var p:w.players()){
            if(p.isSpectator()||!p.isAlive()||Math.hypot(p.getX(),p.getZ())<1300||w.getRandom().nextInt(20)!=0)continue;
            var region=new AABB(p.getX()-1024,w.getMinBuildHeight(),p.getZ()-1024,p.getX()+1024,w.getMaxBuildHeight(),p.getZ()+1024);
            if(!w.getEntitiesOfClass(GreatSkyWhale.class,region,GreatSkyWhale::isAlive).isEmpty())continue;
            for(int i=0;i<5;i++){
                double a=w.getRandom().nextDouble()*Math.PI*2,r=72+w.getRandom().nextDouble()*24;
                double x=p.getX()+Math.cos(a)*r,z=p.getZ()+Math.sin(a)*r;
                double y=Math.min(w.getMaxBuildHeight()-55,Math.max(145,p.getY()+12));
                if(!w.hasChunkAt(BlockPos.containing(x,y,z)))continue;
                var whale=WhaleContent.TYPE.get().create(w);if(whale==null)return;
                whale.moveTo(x,y,z,w.getRandom().nextFloat()*360F,0);
                if(whale.clear(w,Vec3.ZERO)&&w.addFreshEntity(whale))break;
                whale.discard();
            }
        }
    }
    private WhalePopulation(){}
}
