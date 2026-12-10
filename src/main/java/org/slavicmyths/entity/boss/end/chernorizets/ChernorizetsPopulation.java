package org.slavicmyths.entity.boss.end.chernorizets;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.*;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import org.slavicmyths.world.dimensions.end.ChernorizetsTemplePiece;
import org.slavicmyths.worldgen.ManualStructureRecords;

/** One resident per completed temple; never loads chunks or spawns from a reserved construction. */
public final class ChernorizetsPopulation extends SavedData{
    private static final ResourceLocation ID=ResourceLocation.fromNamespaceAndPath("slavicmyths","chernorizets_temple");
    private final Set<Long> spawned=new HashSet<>();
    private static ChernorizetsPopulation get(ServerLevel w){return w.getDataStorage().computeIfAbsent(
        new SavedData.Factory<>(ChernorizetsPopulation::new,(tag,regs)->load(tag)),"slavicmyths_chernorizets_population");}
    private static ChernorizetsPopulation load(CompoundTag n){var d=new ChernorizetsPopulation();for(long v:n.getLongArray("Spawned"))d.spawned.add(v);return d;}
    @Override public CompoundTag save(CompoundTag n,HolderLookup.Provider r){n.putLongArray("Spawned",spawned.stream().mapToLong(Long::longValue).toArray());return n;}
    public static boolean place(ServerLevel w,BlockPos origin){
        var at=origin.above();var data=get(w);long key=origin.asLong();
        if(data.spawned.contains(key))return false;
        if(!w.hasChunkAt(at)||!w.getBlockState(origin).isFaceSturdy(w,origin,Direction.UP))return false;
        var existing=w.getEntitiesOfClass(Chernorizets.class,new AABB(at).inflate(24),e->e.bound()&&e.home().equals(at));
        if(!existing.isEmpty()){data.spawned.add(key);data.setDirty();return true;}
        var boss=ChernorizetsContent.TYPE.get().create(w);if(boss==null)return false;
        boss.bind(at);boss.moveTo(at.getX()+.5,at.getY()+.125,at.getZ()+.5,0,0);
        if(!w.noCollision(boss,boss.getBoundingBox())||!w.addFreshEntity(boss)){boss.discard();return false;}
        data.spawned.add(key);data.setDirty();return true;
    }
    public static void tick(LevelTickEvent.Post event){
        if(!(event.getLevel() instanceof ServerLevel w)||w.getGameTime()%40!=0||
            (!w.dimension().equals(Level.END)&&!w.dimension().equals(Level.OVERWORLD))||
            w.getDifficulty()==Difficulty.PEACEFUL||!w.getGameRules().getBoolean(GameRules.RULE_DOMOBSPAWNING))return;
        var structure=w.registryAccess().registryOrThrow(Registries.STRUCTURE).get(ID);if(structure==null)return;
        Set<BlockPos> origins=new HashSet<>();
        for(var player:w.players()){
            if(!player.isAlive()||player.isSpectator())continue;
            var at=player.blockPosition();int cx=at.getX()>>4,cz=at.getZ()>>4;
            var near=new BoundingBox(at.getX()-56,w.getMinBuildHeight(),at.getZ()-56,at.getX()+56,w.getMaxBuildHeight()-1,at.getZ()+56);
            Set<Long> manual=new HashSet<>();
            for(var record:ManualStructureRecords.get(w).overlapping(near)){
                if(!record.family().equals("construction")&&!record.family().equals("site/chernorizets_temple"))continue;
                var box=record.bounds();int x=(box.minX()+box.maxX())/2,z=(box.minZ()+box.maxZ())/2;manual.add(ChunkPos.asLong(x>>4,z>>4));
                if(record.family().equals("site/chernorizets_temple"))origins.add(record.arrival().offset(0,-1,-35));
            }
            if(!w.dimension().equals(Level.END))continue;
            for(int x=cx-3;x<=cx+3;x++)for(int z=cz-3;z<=cz+3;z++){
                var ch=w.getChunkSource().getChunkNow(x,z);if(ch==null)continue;var refs=ch.getAllReferences().get(structure);if(refs==null)continue;
                for(long ref:refs){if(manual.contains(ref))continue;var cp=new ChunkPos(ref);var center=w.getChunkSource().getChunkNow(cp.x,cp.z);if(center==null)continue;
                    var start=center.getStartForStructure(structure);if(start==null||!start.isValid())continue;
                    for(var piece:start.getPieces())if(piece instanceof ChernorizetsTemplePiece p)origins.add(p.origin());
                }
            }
        }
        for(var o:origins)if(w.players().stream().anyMatch(p->!p.isSpectator()&&p.isAlive()&&p.distanceToSqr(o.getX()+.5,o.getY()+1,o.getZ()+.5)<48*48))place(w,o);
    }
}
