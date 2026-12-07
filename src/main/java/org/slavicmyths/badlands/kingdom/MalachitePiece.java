package org.slavicmyths.badlands.kingdom;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.*;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.*;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;

public final class MalachitePiece extends StructurePiece {
    private final BlockPos origin;
    public MalachitePiece(BlockPos o,int min,int max){super(MalachiteStructure.PIECE.get(),0,MalachiteBuild.bounds(o,min,max));origin=o.immutable();}
    public MalachitePiece(CompoundTag n){super(MalachiteStructure.PIECE.get(),n);origin=BlockPos.of(n.getLong("Origin"));if(n.getInt("PlanVersion")!=1)throw new IllegalArgumentException("Unknown Malachite Kingdom plan");}
    @Override protected void addAdditionalSaveData(StructurePieceSerializationContext c,CompoundTag n){n.putLong("Origin",origin.asLong());n.putInt("PlanVersion",1);}
    private static class Renderer {static final MalachiteBuild BUILD=new MalachiteBuild();}
    static MalachiteBuild build(){return Renderer.BUILD;}
    @Override public void postProcess(WorldGenLevel w,StructureManager sm,ChunkGenerator g,RandomSource random,BoundingBox clip,ChunkPos chunk,BlockPos pivot){
        build().render(w,origin,clip);
        if(MalachitePopulation.hasSlot(origin,chunk)){
            var server=w.getLevel();
            server.getServer().execute(()->MalachitePopulation.get(server).natural(origin,chunk));
        }
    }
}
