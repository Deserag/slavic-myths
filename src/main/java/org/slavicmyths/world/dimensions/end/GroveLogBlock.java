package org.slavicmyths.world.dimensions.end;

import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.ItemAbility;
import net.neoforged.neoforge.common.ItemAbilities;

public final class GroveLogBlock extends RotatedPillarBlock {
    private final boolean wood, stripped;
    public GroveLogBlock(boolean wood,boolean stripped) {
        super(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_LOG));
        this.wood=wood; this.stripped=stripped;
    }
    @Override public BlockState getToolModifiedState(BlockState state,UseOnContext context,ItemAbility ability,boolean simulate) {
        if(ability==ItemAbilities.AXE_STRIP&&!stripped&&context.getItemInHand().canPerformAction(ability))
            return (wood?CelestialGroveBlocks.STRIPPED_WOOD:CelestialGroveBlocks.STRIPPED_LOG).get().defaultBlockState().setValue(AXIS,state.getValue(AXIS));
        return super.getToolModifiedState(state,context,ability,simulate);
    }
}
