package org.slavicmyths.world.dimensions.end;

import java.nio.charset.StandardCharsets;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import org.slavicmyths.entity.boss.end.koschei.KoscheiCommands;
import org.slavicmyths.world.structures.koschei.KoscheiCastlePlan;
import org.slavicmyths.worldgen.ManualStructureRecords;

@EventBusSubscriber(modid="slavicmyths")
public final class EndNaturalHomesPopulation {
    @SubscribeEvent
    public static void tick(LevelTickEvent.Post event){
        if(!(event.getLevel() instanceof ServerLevel world)||!world.dimension().equals(Level.END)
                ||world.getGameTime()%40!=0)return;
        for(var player:world.players()){
            if(!player.isAlive()||player.isSpectator())continue;
            var at=player.blockPosition();
            var site=EndNaturalHomesLayout.at(world.getSeed(),at.getX(),at.getZ()).orElse(null);
            if(site==null)continue;
            var bounds=site.bounds();
            if(!bounds.intersects(at.getX()-24,at.getZ()-24,at.getX()+24,at.getZ()+24))continue;
            boolean academy=site.kind()==EndNaturalHomesLayout.Kind.ACADEMY;
            var origin=site.origin();
            var id=UUID.nameUUIDFromBytes(("slavicmyths:natural_end:"+site.kind()+":"+origin.asLong()).getBytes(StandardCharsets.UTF_8));
            var records=ManualStructureRecords.get(world);
            var overlaps=records.overlapping(bounds);
            var entry=overlaps.stream().filter(record->record.id().equals(id)).findFirst().orElse(null);
            if(entry==null){
                if(!overlaps.isEmpty()||!nearMarker(world,site,at))continue;
                BlockPos arrival=academy?origin.offset(0,1,55):
                    origin.offset(-KoscheiCastlePlan.TOWER_CENTER,1,-KoscheiCastlePlan.TOWER_CENTER-17);
                records.add(id,academy?"site/academy":"site/koschei_castle",0,arrival,bounds);
                continue;
            }
            if(academy||entry.tier()!=0||world.getDifficulty()==Difficulty.PEACEFUL)continue;
            BlockPos arena=origin.above(KoscheiCastlePlan.ARENA_Y+1);
            if(!world.hasChunkAt(arena)||player.position().distanceToSqr(Vec3.atBottomCenterOf(arena))>=48*48)continue;
            BlockPos marker=site.marker(arena.getX()>>4,arena.getZ()>>4);
            if(world.getBlockState(marker).is(Blocks.STRUCTURE_VOID)
                    &&world.getBlockState(arena.below()).isFaceSturdy(world,arena.below(),Direction.UP)
                    &&KoscheiCommands.spawnAtCastle(world,arena))
                records.replace(id,entry.family(),1,entry.arrival(),bounds);
        }
    }

    private static boolean nearMarker(ServerLevel world,EndNaturalHomesLayout.Site site,BlockPos at){
        int cx=at.getX()>>4,cz=at.getZ()>>4;
        for(int x=cx-1;x<=cx+1;x++)for(int z=cz-1;z<=cz+1;z++){
            var marker=site.marker(x,z);
            if(world.hasChunkAt(marker)&&world.getBlockState(marker).is(Blocks.STRUCTURE_VOID))return true;
        }
        return false;
    }

    private EndNaturalHomesPopulation(){}
}
