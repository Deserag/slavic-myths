package org.slavicmyths.content.accessories.finist;
import org.slavicmyths.content.accessories.finist.GreyPackRing;
import org.slavicmyths.finist.*;
import java.util.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.*;
import net.minecraft.network.chat.Component;
import org.slavicmyths.item.*;
import org.slavicmyths.item.ItemState.QuiverState;
import org.slavicmyths.military.GreyWolfStory;
import top.theillusivec4.curios.api.*;
import top.theillusivec4.curios.api.type.capability.ICurioItem;
public final class FinistQuiver extends Item implements ICurioItem {

 public FinistQuiver(Properties p){super(p.component(ItemState.FINIST_QUIVER.get(),new QuiverState(12,0,"")));}
 public boolean canEquip(SlotContext c,ItemStack s){return c.identifier().equals("belt");}
 public static ItemStack equipped(LivingEntity e){var inv=CuriosApi.getCuriosInventory(e).orElse(null);if(inv==null||!inv.isSlotActive("belt",0))return ItemStack.EMPTY;var slots=inv.getStacksHandler("belt").orElse(null);if(slots==null||slots.getSlots()<1)return ItemStack.EMPTY;var s=slots.getStacks().getStackInSlot(0);return s.is(FinistItems.QUIVER.get())?s:ItemStack.EMPTY;}
 public static QuiverState state(ItemStack s){return FinistQuiverState.state(s);}
 public static int charges(ItemStack s){return FinistQuiverState.charges(s);}
 public static boolean spend(ItemStack s){return FinistQuiverState.spend(s);}
 @Override public void onEquip(SlotContext c,ItemStack previous,ItemStack s){FinistQuiverState.onEquip(c,previous,s);}
 @Override public void onUnequip(SlotContext c,ItemStack next,ItemStack s){FinistQuiverState.onUnequip(c,next,s);}
 private static void reset(ServerPlayer p,ItemStack s){FinistQuiverState.reset(p,s);}
 @Override public void curioTick(SlotContext c,ItemStack s){FinistQuiverState.curioTick(c,s);}
 @Override public void appendHoverText(ItemStack s,TooltipContext c,List<Component> lines,TooltipFlag f){lines.add(GreyWolfStory.text("quiver.charges",charges(s)));for(String key:List.of("quiver.recharge","quiver.pair","quiver.bonus","quiver.equip"))lines.add(GreyWolfStory.text(key).withStyle(net.minecraft.ChatFormatting.GRAY));}
}
