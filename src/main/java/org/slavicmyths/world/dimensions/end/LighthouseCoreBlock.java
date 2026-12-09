package org.slavicmyths.world.dimensions.end;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/** The crafted heart works as a navigation light. Only a generated monument owns the great orbital crown. */
public final class LighthouseCoreBlock extends Block implements EntityBlock {
    public static final BooleanProperty MONUMENT=BooleanProperty.create("monument");
    public LighthouseCoreBlock(Properties properties){
        super(properties);
        registerDefaultState(defaultBlockState().setValue(MONUMENT,false));
    }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> builder){
        builder.add(MONUMENT);
    }
    @Override public BlockEntity newBlockEntity(BlockPos pos,BlockState state){return new Tile(pos,state);}
    public static final class Tile extends BlockEntity {
        public Tile(BlockPos pos,BlockState state){super(LighthouseBlocks.CORE_TILE.get(),pos,state);}
        public boolean monument(){return getBlockState().getValue(MONUMENT);}
    }
}
