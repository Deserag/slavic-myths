package org.slavicmyths.client;
import org.slavicmyths.content.runes.RareRuneRules;
import org.slavicmyths.content.runes.RareRunes;
import org.slavicmyths.content.runes.RuneDefinition;
import org.slavicmyths.content.runes.RuneRework;
import org.slavicmyths.content.runes.RuneEquipmentPresentation;
import org.slavicmyths.content.runes.Runes;
import net.minecraft.network.chat.Component;
import net.minecraft.client.Minecraft;
import net.minecraft.client.KeyMapping;
import net.minecraft.nbt.CompoundTag;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.MovementInputUpdateEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import org.slavicmyths.rpg.*;
@net.neoforged.fml.common.EventBusSubscriber(modid="slavicmyths",value=Dist.CLIENT)
public final class RpgClient {
 public static CompoundTag data=new CompoundTag();public static int xp;
 public static void keys(net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent e){ClassClient.keys(e);RareRuneClient.keys(e);}
 public static void sync(CompoundTag d,int levels){data=d;xp=levels;ClassClient.synced();RareRuneClient.synced();if(Minecraft.getInstance().player!=null){CompoundTag root=Minecraft.getInstance().player.getPersistentData();if(!root.contains(net.minecraft.world.entity.player.Player.PERSISTED_NBT_TAG))root.put(net.minecraft.world.entity.player.Player.PERSISTED_NBT_TAG,new CompoundTag());root.getCompound(net.minecraft.world.entity.player.Player.PERSISTED_NBT_TAG).put(PathData.KEY,d.copy());}if(Minecraft.getInstance().screen instanceof RpgScreen screen){if(Minecraft.getInstance().player.containerMenu instanceof RpgMenu menu&&menu.anvil)menu.mode=d.getInt("AnvilMode");screen.refresh();}}
 @SubscribeEvent public static void movement(MovementInputUpdateEvent e){if(e.getInput().shiftKeyDown&&PathData.has(e.getEntity(),"light_step")){e.getInput().forwardImpulse*=1.12F;e.getInput().leftImpulse*=1.12F;}}
 @SubscribeEvent public static void tooltip(ItemTooltipEvent e){
  if(e.getEntity()!=null)for(String id:Runes.list(e.getItemStack()))if(RareRunes.rare(id)&&RareRunes.equippedCopies(e.getEntity(),id)>1)e.getToolTip().add(RareRunes.text("conflict"));
  if(net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(e.getItemStack().getItem()).getPath().matches("rune_(flight|rare_protection|death|berserker)_fragment"))e.getToolTip().add(RareRunes.text("fragment"));
  String rune=Runes.rune(e.getItemStack());if(!rune.isEmpty()){var d=RuneDefinition.ALL.get(rune);e.getToolTip().addAll(d.tooltip());e.getToolTip().add(d.compatible());if(RareRuneRules.ACTIVE.contains(rune))e.getToolTip().add(RareRunes.text("activation",RareRuneClient.USE.getTranslatedKeyMessage()));}
  if(Runes.max(e.getItemStack())>0){boolean compact=e.getItemStack().getItem() instanceof org.slavicmyths.content.armor.sisters.SistersArmor.Piece
   ||e.getItemStack().getItem() instanceof org.slavicmyths.morovoy.MorovoyStaff.Staff
   ||e.getItemStack().getItem() instanceof org.slavicmyths.content.weapons.nether.InfernalBow;
  if(compact) e.getToolTip().add(Component.literal("Руны: "+Runes.occupied(e.getItemStack())+" установлено • гнёзда: "+Runes.slots(e.getItemStack())+"/"+Runes.max(e.getItemStack())).withStyle(net.minecraft.ChatFormatting.DARK_AQUA));
  else{e.getToolTip().add(Component.translatable("rpg.slavicmyths.rune_count",Runes.occupied(e.getItemStack()),Runes.max(e.getItemStack())));e.getToolTip().add(Component.translatable("rpg.slavicmyths.sockets",Runes.slots(e.getItemStack()),Runes.max(e.getItemStack())));}e.getToolTip().addAll(RuneRework.equipmentTooltip(e.getItemStack()));if(Runes.armor(e.getItemStack())&&e.getEntity()!=null)e.getToolTip().addAll(RuneEquipmentPresentation.equippedTooltip(e.getEntity()));if(!Runes.armor(e.getItemStack())&&!compact) e.getToolTip().add(Component.translatable("rpg.slavicmyths.free_slots",Runes.slots(e.getItemStack())-Runes.list(e.getItemStack()).size()));}
  if(e.getEntity()!=null&&PathData.has(e.getEntity(),"sign_sense")&&net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(e.getItemStack().getItem())!=null){String id=net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(e.getItemStack().getItem()).getPath();if(id.startsWith("rune_"))e.getToolTip().add(Component.translatable("rpg.slavicmyths."+id));else if(id.equals("ancient_sign")||id.equals("ritual_charcoal")||id.equals("thunder_stone"))e.getToolTip().add(Component.translatable("rpg.slavicmyths.ritual_hint"));}
 }
}
