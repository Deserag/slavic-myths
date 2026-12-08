package org.slavicmyths.world.regions.deadbog;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.slavicmyths.quest185.CleansingTasks;
import org.slavicmyths.quest185.Quest185Content;
import org.slavicmyths.world.structures.StructureRegistry;

/** Cleansing is limited to the exact altar of an accepted, placed native structure. */
public final class DeadBogShrineCleansing {
    public enum Result { PASS, FAIL, SUCCESS }

    public static Result tryCleanse(ServerPlayer player, BlockPos pos, ItemStack powder) {
        var world = player.serverLevel();
        if (!world.dimension().equals(Level.OVERWORLD) || !world.hasChunkAt(pos)
                || !world.getBlockState(pos).is(DeadBogContent.get("deadbog_vined_carved"))) return Result.PASS;
        var structure = StructureRegistry.get(world, DeadBogSiteStructure.SHRINE);
        if (structure == null) return Result.PASS;
        // The entire start and altar live in the same chunk; do not load neighbors.
        var chunk = world.getChunkSource().getChunkNow(pos.getX() >> 4,pos.getZ() >> 4);
        if (chunk == null) return Result.PASS;
        var start = chunk.getStartForStructure(structure);
        if (start == null || !start.isValid()) return Result.PASS;
        for(var raw:start.getPieces()) {
            if (!(raw instanceof DeadBogSitePiece piece) || !piece.isShrine() || !piece.isPlaced()
                    || !piece.altar().equals(pos)) continue;
            if (piece.isCleansed() || powder.isEmpty() || !powder.is(Quest185Content.POWDER.get())
                    || !CleansingTasks.permitted(player,pos,world.getBlockState(pos))) return Result.FAIL;
            if (!world.setBlock(pos,DeadBogContent.get("deadbog_stone_carved").defaultBlockState(),3)) return Result.FAIL;
            piece.markCleansed();
            chunk.setUnsaved(true);
            if (!player.isCreative()) {
                powder.shrink(1);
                var reward=new ItemStack(org.slavicmyths.registry.ModItems.DEADBOG_SHRINE_SHARD.get());
                if (!player.getInventory().add(reward) && !reward.isEmpty()) player.drop(reward,false);
            }
            world.playSound(null,pos,Quest185Content.SOUNDS.get("purify").get(),SoundSource.PLAYERS,0.65F,1.0F);
            world.sendParticles(Quest185Content.GREEN.get(),pos.getX()+0.5,pos.getY()+1.0,pos.getZ()+0.5,22,0.6,0.45,0.6,0.02);
            player.displayClientMessage(Component.translatable("message.slavicmyths.deadbog.shrine_cleansed"),true);
            return Result.SUCCESS;
        }
        return Result.PASS;
    }
    private DeadBogShrineCleansing() {}
}
