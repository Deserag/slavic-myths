package org.slavicmyths.content.accessories.netherboss;
import java.util.*;
import net.minecraft.world.item.*;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.registry.ModItems;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurioItem;
import org.slavicmyths.content.accessories.netherboss.NetherTrophies;
public class NetherTrophyItem extends Item implements ICurioItem {
  final boolean pendant;public NetherTrophyItem(boolean p){super(new Properties().stacksTo(1).rarity(Rarity.EPIC));pendant=p;}
  @Override public void appendHoverText(ItemStack stack,TooltipContext c,java.util.List<net.minecraft.network.chat.Component> lines,TooltipFlag flag){lines.add(net.minecraft.network.chat.Component.translatable(pendant?"netherboss.tooltip.pendant":"netherboss.tooltip.horn"));lines.add(net.minecraft.network.chat.Component.translatable("netherboss.tooltip.controls"));}
  @Override public boolean canEquip(SlotContext c,ItemStack stack){return c.identifier().equals(pendant?"necklace":"belt");}
  @Override public InteractionResultHolder<ItemStack> use(Level world,Player player,InteractionHand hand){
   if(world.isClientSide)return InteractionResultHolder.success(player.getItemInHand(hand));
   return player instanceof ServerPlayer p&&NetherTrophies.activate(p,pendant)?InteractionResultHolder.consume(player.getItemInHand(hand)):InteractionResultHolder.fail(player.getItemInHand(hand));
  }
 }
