package org.slavicmyths.badlands.temple;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.*;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.*;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
public final class BasiliskTemplePiece extends StructurePiece {
    private final BlockPos origin;
    private final long seed;
    private final Set<Long> initialized=new HashSet<>();
    private BasiliskTemplePlan plan;
    public BasiliskTemplePiece(BlockPos origin,long seed){super(BasiliskTempleStructure.PIECE.get(),0,BasiliskTempleBuild.bounds(origin));this.origin=origin;this.seed=seed;}
    public BasiliskTemplePiece(CompoundTag n){super(BasiliskTempleStructure.PIECE.get(),n);origin=BlockPos.of(n.getLong("Origin"));seed=n.getLong("Seed");for(long p:n.getLongArray("Caches"))initialized.add(p);}
    @Override protected void addAdditionalSaveData(StructurePieceSerializationContext c,CompoundTag n){n.putLong("Origin",origin.asLong());n.putLong("Seed",seed);n.putInt("PlanVersion",BasiliskTemplePlan.VERSION);n.putLongArray("Caches",initialized.stream().mapToLong(Long::longValue).toArray());}
    @Override public synchronized void postProcess(WorldGenLevel w,StructureManager sm,ChunkGenerator g,RandomSource random,BoundingBox clip,ChunkPos chunk,BlockPos pivot){
        if(plan==null)plan=new BasiliskTemplePlan(seed);
        BasiliskTempleBuild.render(w,origin,plan,clip,initialized);
        BlockPos at=origin.offset(0,2,BasiliskTemplePlan.CZ);
        if((at.getX()>>4)==chunk.x&&(at.getZ()>>4)==chunk.z){
            var level=w.getLevel();level.getServer().execute(()->BasiliskTempleRecords.get(level).natural(origin));
        }
    }
}
