package org.slavicmyths.underground;

import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.event.level.BlockEvent;
import org.slavicmyths.entity.creatures.underground.Skarbnik;

/** Bounded loaded-only ore search and native mining retaliation; no terrain mutation. */
@EventBusSubscriber(modid="slavicmyths")
public final class CaveFolkloreHabitat {
    private CaveFolkloreHabitat(){}
    public static Optional<BlockPos> ore(ServerLevel world,BlockPos center){
        BlockPos best=null;double nearest=Double.MAX_VALUE;
        for(int x=-4;x<=4;x++)for(int z=-4;z<=4;z++){
            var column=center.offset(x,0,z);
            if(world.getChunkSource().getChunkNow(column.getX()>>4,column.getZ()>>4)==null)continue;
            for(int y=-3;y<=3;y++){
                var p=column.above(y);double distance=p.distSqr(center);
                if(distance<nearest&&world.getBlockState(p).is(Tags.Blocks.ORES)){best=p;nearest=distance;}
            }
        }
        return Optional.ofNullable(best);
    }
    @SubscribeEvent(priority=net.neoforged.bus.api.EventPriority.LOWEST)
    public static void mining(BlockEvent.BreakEvent event){
        if(!(event.getLevel() instanceof ServerLevel world)||!(event.getPlayer() instanceof net.minecraft.server.level.ServerPlayer player)||!event.getState().is(Tags.Blocks.ORES))return;
        for(var guardian:world.getEntitiesOfClass(Skarbnik.class,new net.minecraft.world.phys.AABB(event.getPos()).inflate(16),e->e.isAlive()))guardian.mined(player,event.getPos());
    }
}
