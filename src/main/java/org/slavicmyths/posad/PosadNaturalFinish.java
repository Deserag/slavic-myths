package org.slavicmyths.posad;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.ChunkPos;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.ChunkEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.slavicmyths.netherstructures.NetherBridgeTerrain;

/** One-time repair after vanilla Nether features have decorated a new city chunk. */
@EventBusSubscriber(modid="slavicmyths")
public final class PosadNaturalFinish {
    private static final Map<ServerLevel,Map<Long,Integer>> pending=new ConcurrentHashMap<>();
    private static final Map<ServerLevel,Map<Long,PosadPiece>> owners=new ConcurrentHashMap<>();

    @SubscribeEvent public static void loaded(ChunkEvent.Load event) {
        if(!event.isNewChunk()||!(event.getLevel() instanceof ServerLevel world)
            ||world.dimension()!=Level.NETHER||!(event.getChunk() instanceof LevelChunk chunk))return;
        var structure=world.registryAccess().registryOrThrow(Registries.STRUCTURE)
            .get(ResourceLocation.fromNamespaceAndPath("slavicmyths","nether_posad"));
        if(structure==null||chunk.getReferencesForStructure(structure).isEmpty())return;
        pending.computeIfAbsent(world,key->new ConcurrentHashMap<>()).put(chunk.getPos().toLong(),0);
    }

    @SubscribeEvent public static void tick(ServerTickEvent.Post event) {
        for(var entry:pending.entrySet()){
            var world=entry.getKey();if(world.getServer()!=event.getServer())continue;
            int budget=2;
            for(var queued:entry.getValue().entrySet()){
                if(budget--<=0)break;
                var cp=new ChunkPos(queued.getKey());
                var chunk=world.getChunkSource().getChunkNow(cp.x,cp.z);
                if(chunk==null){entry.getValue().remove(queued.getKey());continue;}
                boolean complete=repair(world,chunk);
                if(complete||queued.getValue()>=200)entry.getValue().remove(queued.getKey());
                else entry.getValue().replace(queued.getKey(),queued.getValue(),queued.getValue()+1);
            }
            if(entry.getValue().isEmpty()){
                pending.remove(world,entry.getValue());
                owners.remove(world);
            }
        }
    }

    private static boolean repair(ServerLevel world,LevelChunk chunk){
        var structure=world.registryAccess().registryOrThrow(Registries.STRUCTURE)
            .get(ResourceLocation.fromNamespaceAndPath("slavicmyths","nether_posad"));
        if(structure==null)return true;
        var refs=chunk.getReferencesForStructure(structure);
        if(refs.isEmpty())return true;
        boolean waiting=false;
        for(long ref:refs){
            var piece=owners.computeIfAbsent(world,key->new ConcurrentHashMap<>()).get(ref);
            if(piece==null){
                var owner=new ChunkPos(ref);
                var ownerChunk=world.getChunkSource().getChunk(owner.x,owner.z,ChunkStatus.STRUCTURE_STARTS,true);
                if(ownerChunk==null){waiting=true;continue;}
                var start=ownerChunk.getStartForStructure(structure);
                if(start==null||!start.isValid())continue;
                for(var raw:start.getPieces())if(raw instanceof PosadPiece p){piece=p;break;}
                if(piece==null)continue;
                owners.get(world).put(ref,piece);
            }
            if(piece.schema()>=29){
                int changed=0;
                int minX=Math.max(chunk.getPos().getMinBlockX(),piece.getBoundingBox().minX());
                int maxX=Math.min(chunk.getPos().getMaxBlockX(),piece.getBoundingBox().maxX());
                int minZ=Math.max(chunk.getPos().getMinBlockZ(),piece.getBoundingBox().minZ());
                int maxZ=Math.min(chunk.getPos().getMaxBlockZ(),piece.getBoundingBox().maxZ());
                for(int x=minX;x<=maxX;x++)for(int z=minZ;z<=maxZ;z++){
                    int dx=x-piece.anchor().getX(),dz=z-piece.anchor().getZ();
                    var local=switch(piece.turns()){
                        case 0 -> new PosadGeometry.Cell(dx,dz);
                        case 1 -> new PosadGeometry.Cell(dz,112-dx);
                        case 2 -> new PosadGeometry.Cell(112-dx,112-dz);
                        default -> new PosadGeometry.Cell(112-dz,dx);
                    };
                    for(int y=0;y<=17;y++){
                        var at=new BlockPos(x,piece.anchor().getY()+y,z);
                        var old=world.getBlockState(at);
                        boolean overwrite=old.is(Blocks.LAVA)||NetherBridgeTerrain.natural(old)
                            ||old.is(Blocks.CRIMSON_ROOTS)||old.is(Blocks.WARPED_ROOTS)
                            ||old.is(Blocks.NETHER_WART_BLOCK)||old.is(Blocks.WARPED_WART_BLOCK)
                            ||old.is(Blocks.CRIMSON_STEM)||old.is(Blocks.WARPED_STEM);
                        if(!overwrite||old.hasBlockEntity())continue;
                        var expected=piece.placedState(local.x(),y,local.z(),world,at);
                        if(expected==null||expected.isAir())continue;
                        if(old.equals(expected))continue;
                        if(overwrite&&world.setBlock(at,expected,2))changed++;
                    }
                }
                if(changed>0)System.out.println("POSAD_FINISH_CHANGED chunk="+chunk.getPos()+" count="+changed);
            }
        }
        return !waiting;
    }
    @SubscribeEvent public static void unload(net.neoforged.neoforge.event.level.LevelEvent.Unload event){
        pending.remove(event.getLevel());owners.remove(event.getLevel());
    }
    private PosadNaturalFinish(){}
}
