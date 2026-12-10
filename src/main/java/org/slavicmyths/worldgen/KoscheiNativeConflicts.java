package org.slavicmyths.worldgen;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import org.slavicmyths.world.structures.SiteFootprint;

/** Manual placement only: resolve native references to actual protected pieces.
 * A neighboring reference is not itself a collision. Chunk loads use SiteChunks.
 */
final class KoscheiNativeConflicts {
    private record Reference(Structure structure,long owner){}
    private record ProtectedPiece(String id,BoundingBox bounds){}
    private final ServerLevel world;
    private final BoundingBox site;
    private final Set<Reference> seen=new LinkedHashSet<>();
    private final List<Reference> pending=new ArrayList<>();
    private final Map<Long,List<ProtectedPiece>> indexed=new HashMap<>();
    private int cursor;

    KoscheiNativeConflicts(ServerLevel world,BoundingBox site){this.world=world;this.site=site;}

    void collect(ChunkAccess chunk,ChunkPos owner){
        for(var e:chunk.getAllStarts().entrySet()){
            if(e.getValue().isValid())enqueue(e.getKey(),owner.toLong());
        }
        for(var e:chunk.getAllReferences().entrySet())
            for(long ref:e.getValue())enqueue(e.getKey(),ref);
    }
    private void enqueue(Structure structure,long owner){
        var key=new Reference(structure,owner);
        if(seen.add(key))pending.add(key);
    }
    String progress(){return cursor+"/"+pending.size();}
    /** One owner per call. Missing owner chunks never silently bypass protection. */
    boolean resolveNext(SiteChunks chunks){
        if(cursor>=pending.size())return true;
        Reference ref=pending.get(cursor);
        ChunkPos owner=new ChunkPos(ref.owner());
        if(!chunks.ready(owner))return false;
        var chunk=world.getChunkSource().getChunkNow(owner.x,owner.z);
        if(chunk==null)return false;
        StructureStart start=chunk.getAllStarts().get(ref.structure());
        if(start!=null&&start.isValid()){
            String id=String.valueOf(world.registryAccess().registryOrThrow(Registries.STRUCTURE).getKey(ref.structure()));
            for(var piece:start.getPieces())index(id,piece.getBoundingBox());
        }
        // A loaded owner with no valid start is a stale reference, not a physical structure.
        cursor++;
        return cursor>=pending.size();
    }
    private void index(String id,BoundingBox bounds){
        if(!site.intersects(bounds))return;
        BoundingBox clip=new BoundingBox(
            Math.max(site.minX(),bounds.minX()),Math.max(site.minY(),bounds.minY()),Math.max(site.minZ(),bounds.minZ()),
            Math.min(site.maxX(),bounds.maxX()),Math.min(site.maxY(),bounds.maxY()),Math.min(site.maxZ(),bounds.maxZ()));
        ProtectedPiece entry=new ProtectedPiece(id,clip);
        SiteFootprint.forEachChunk(clip,(x,z)->indexed.computeIfAbsent(ChunkPos.asLong(x,z),k->new ArrayList<>()).add(entry));
    }
    void check(BlockPos pos){
        var entries=indexed.get(ChunkPos.asLong(pos.getX()>>4,pos.getZ()>>4));
        if(entries==null)return;
        for(var e:entries)if(e.bounds().isInside(pos))
            throw new IllegalStateException("Пересечение с сооружением "+e.id()+" в "+pos.toShortString()+". Выберите другую площадку.");
    }
}
