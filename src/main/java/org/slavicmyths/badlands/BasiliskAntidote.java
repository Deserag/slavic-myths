package org.slavicmyths.badlands;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
public final class BasiliskAntidote extends Item {
 public BasiliskAntidote(Properties p){super(p);}
 @Override public InteractionResultHolder<ItemStack> use(Level w,Player p,InteractionHand hand){ItemStack stack=p.getItemInHand(hand);if(p instanceof ServerPlayer server&&BasiliskStone.amount(server)>0){BasiliskStone.antidote(server);if(!p.getAbilities().instabuild)stack.shrink(1);return InteractionResultHolder.success(stack);}return InteractionResultHolder.sidedSuccess(stack,w.isClientSide);}
}
