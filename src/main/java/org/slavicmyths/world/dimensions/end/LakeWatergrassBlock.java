package org.slavicmyths.world.dimensions.end;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.SeagrassBlock;
import net.minecraft.world.level.block.state.BlockState;

public final class LakeWatergrassBlock extends SeagrassBlock {
    private static final MapCodec<SeagrassBlock> LAKE_CODEC = simpleCodec(LakeWatergrassBlock::new);
    public LakeWatergrassBlock(Properties properties) { super(properties); }
    @Override public MapCodec<SeagrassBlock> codec() { return LAKE_CODEC; }
    @Override public boolean isValidBonemealTarget(LevelReader world,BlockPos pos,BlockState state) { return false; }
    @Override public void performBonemeal(ServerLevel world,RandomSource random,BlockPos pos,BlockState state) {}
}
