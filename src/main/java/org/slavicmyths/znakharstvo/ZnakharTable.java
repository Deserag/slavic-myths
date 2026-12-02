package org.slavicmyths.znakharstvo;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public final class ZnakharTable extends Block {
    public ZnakharTable() { super(Properties.ofFullCopy(Blocks.CRAFTING_TABLE).strength(2.5F)); }
    @Override public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (player instanceof ServerPlayer server && !player.isSpectator())
            server.openMenu(new SimpleMenuProvider((id, inv, owner) -> new ZnakharMenu(id, inv, pos),
                Component.translatableWithFallback("block.slavicmyths.znakhar_table", "Знахарский стол")), pos);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
