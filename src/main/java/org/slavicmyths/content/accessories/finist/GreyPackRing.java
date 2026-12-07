package org.slavicmyths.content.accessories.finist;
import org.slavicmyths.finist.*;
import java.util.*;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.core.*;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.levelgen.Heightmap;
import org.slavicmyths.entity.creatures.wildlife.WildlifeEntity;
import org.slavicmyths.content.accessories.FolkAccessoryItem;
import org.slavicmyths.military.GreyWolfStory;
import org.slavicmyths.rpg.PathData;
import top.theillusivec4.curios.api.*;
import top.theillusivec4.curios.api.type.capability.ICurioItem;
/** Player-owned cooldown; item copies and reconnects never reset it. Existing wolves/AI are reused. */
public final class GreyPackRing extends Item implements ICurioItem {
 public GreyPackRing(Properties p){super(p.stacksTo(1));}
 public boolean canEquip(SlotContext c,ItemStack s){return c.identifier().equals("ring");}
 public static net.minecraft.nbt.CompoundTag data(ServerPlayer p){return GreyPackRingState.data(p);}
 public static ItemStack equipped(ServerPlayer p){var inv=CuriosApi.getCuriosInventory(p).orElse(null);if(inv==null)return ItemStack.EMPTY;var slots=inv.getStacksHandler("ring").orElse(null);if(slots==null)return ItemStack.EMPTY;for(int i=0;i<Math.min(8,slots.getSlots());i++){var s=slots.getStacks().getStackInSlot(i);if(inv.isSlotActive("ring",i)&&s.is(FinistItems.RING.get()))return s;}return ItemStack.EMPTY;}
 public static long now(ServerPlayer p){return GreyPackRingState.now(p);}
 public static boolean activate(ServerPlayer p){return GreyPackRingEffects.activate(p);}
 public static List<BlockPos> spots(ServerPlayer p){return GreyPackRingEffects.spots(p);}
 public static void tick(ServerPlayer p){GreyPackRingEffects.tick(p);}
 public static boolean enemy(ServerPlayer owner,LivingEntity target){return GreyPackRingEffects.enemy(owner,target);}
 public static LivingEntity target(ServerPlayer p,WildlifeEntity wolf){return GreyPackRingEffects.target(p,wolf);}
 public static void attacked(ServerPlayer p,LivingEntity target){GreyPackRingEffects.attacked(p,target);}
 public static void sound(ServerPlayer p,String name,float volume){GreyPackRingEffects.sound(p,name,volume);}
 @Override public void appendHoverText(ItemStack s,TooltipContext c,List<Component> lines,TooltipFlag f){for(String key:List.of("ring.effect","ring.health","ring.duration","ring.cooldown","ring.use"))lines.add(GreyWolfStory.text(key).withStyle(net.minecraft.ChatFormatting.GRAY));}
}
