package org.slavicmyths.systems.storage;

import net.minecraft.world.InteractionResult;
import net.minecraft.world.Container;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.properties.ChestType;
import org.slavicmyths.storage.Household;
import org.slavicmyths.storage.StorageTile;

public final class StorageUpgradeItem extends Item {
    private final StorageTier target;
    public StorageUpgradeItem(StorageTier target, Properties properties) { super(properties); this.target = target; }

    public static void interact(net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickBlock event) {
        if (!(event.getItemStack().getItem() instanceof StorageUpgradeItem upgrade)) return;
        InteractionResult result = upgrade.useOn(new UseOnContext(event.getEntity(), event.getHand(), event.getHitVec()));
        if (result != InteractionResult.PASS) {
            event.setCancellationResult(result);
            event.setCanceled(true);
        }
    }

    @Override public InteractionResult useOn(UseOnContext context) {
        var level = context.getLevel();
        var pos = context.getClickedPos();
        var player = context.getPlayer();
        var state = level.getBlockState(pos);
        var entity = level.getBlockEntity(pos);
        if (player == null || player.isSpectator() || !level.mayInteract(player, pos)
                || !player.mayUseItemAt(pos, context.getClickedFace(), context.getItemInHand())) return InteractionResult.FAIL;
        boolean eligible = entity instanceof ImprovedStorageTile tile ? tile.tier.ordinal() + 1 == target.ordinal()
                : target == StorageTier.IRON && (entity instanceof StorageTile tile && tile.kind == Household.Kind.CHEST
                || (state.is(net.minecraft.world.level.block.Blocks.CHEST)
                || state.is(net.minecraft.world.level.block.Blocks.TRAPPED_CHEST))
                && state.getValue(ChestBlock.TYPE) == ChestType.SINGLE);
        if (!eligible || !(entity instanceof Container container)) return InteractionResult.PASS;
        if (entity instanceof ImprovedStorageTile tile && tile.hasViewers()) return InteractionResult.FAIL;
        if (entity instanceof StorageTile tile && tile.hasViewers()) return InteractionResult.FAIL;
        if (entity instanceof net.minecraft.world.level.block.entity.ChestBlockEntity
                && net.minecraft.world.level.block.entity.ChestBlockEntity.getOpenCount(level, pos) > 0)
            return InteractionResult.FAIL;
        if (entity instanceof BaseContainerBlockEntity base && !base.canOpen(player)) return InteractionResult.FAIL;
        if (entity instanceof RandomizableContainerBlockEntity random && random.getLootTable() != null)
            return InteractionResult.FAIL;
        if (level.isClientSide) return InteractionResult.SUCCESS;
        var saved = entity.saveWithFullMetadata(level.registryAccess());
        var replacement = ImprovedStorage.BLOCKS.get(target).get().defaultBlockState()
                .setValue(HorizontalDirectionalBlock.FACING, state.getValue(HorizontalDirectionalBlock.FACING));
        player.closeContainer();
        container.clearContent();
        if (!level.setBlock(pos, replacement, 3)) {
            entity.loadWithComponents(saved, level.registryAccess());
            entity.setChanged();
            return InteractionResult.FAIL;
        }
        if (level.getBlockEntity(pos) instanceof ImprovedStorageTile upgraded) {
            upgraded.loadWithComponents(saved, level.registryAccess());
            upgraded.setChanged();
            if (!player.getAbilities().instabuild) context.getItemInHand().shrink(1);
            return InteractionResult.CONSUME;
        }
        level.setBlock(pos, state, 3);
        if (level.getBlockEntity(pos) != null) {
            level.getBlockEntity(pos).loadWithComponents(saved, level.registryAccess());
            level.getBlockEntity(pos).setChanged();
        }
        return InteractionResult.FAIL;
    }
}
