package org.slavicmyths.content.armor.rewards;
import java.util.*;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.*;
import net.minecraft.sounds.*;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageTypes;
import net.neoforged.bus.api.*;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.*;
import net.neoforged.neoforge.event.entity.player.*;
import org.slavicmyths.content.runes.Runes;
import org.slavicmyths.poloz.*;
import static org.slavicmyths.poloz.PolozRewardEvents.*;
public final class PolozArmorEffects {
public static void tooltip(ItemTooltipEvent e){String setKey=org.slavicmyths.content.armor.ArmorSetHealth.tooltip(e.getItemStack());if(setKey!=null)e.getToolTip().add(Component.translatable(setKey));if(PolozRewards.upgrade(e.getItemStack())!=null)e.getToolTip().add(Component.translatable("poloz.upgrade_help"));}

public static void refresh(LivingEntity e){if(e.level().isClientSide)return;org.slavicmyths.content.armor.ArmorSetHealth.refresh(e);apply(e,Attributes.KNOCKBACK_RESISTANCE,"poloz_set_knockback",PolozRewards.knockback(e));if(e.getHealth()>e.getMaxHealth())e.setHealth(e.getMaxHealth());}

public static void apply(LivingEntity e,net.minecraft.core.Holder<Attribute> attr,String name,double value){var a=e.getAttribute(attr);if(a==null)return;var id=PolozContent.id(name);a.removeModifier(id);if(value>0)a.addTransientModifier(new AttributeModifier(id,value,AttributeModifier.Operation.ADD_VALUE));}

public static void equip(LivingEquipmentChangeEvent e){refresh(e.getEntity());}

public static void join(EntityJoinLevelEvent e){if(e.getEntity() instanceof LivingEntity l)refresh(l);}

public static void login(PlayerEvent.PlayerLoggedInEvent e){refresh(e.getEntity());}

public static void respawn(PlayerEvent.PlayerRespawnEvent e){refresh(e.getEntity());}

public static void dimension(PlayerEvent.PlayerChangedDimensionEvent e){refresh(e.getEntity());}

public static void mitigate(LivingDamageEvent.Pre e){if(!e.getEntity().level().isClientSide&&!e.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY))e.setNewDamage((float)(e.getNewDamage()*(1-PolozRewards.reduction(e.getEntity()))));}

public static void smith(PlayerInteractEvent.RightClickBlock e){var p=e.getEntity();var s=e.getItemStack();if(!p.isShiftKeyDown()||!p.level().getBlockState(e.getPos()).is(Blocks.SMITHING_TABLE)||PolozRewards.upgrade(s)==null)return;
  e.setCanceled(true);e.setCancellationResult(net.minecraft.world.InteractionResult.SUCCESS);if(!(p instanceof ServerPlayer server))return;
  if(!p.mayBuild()||!p.mayInteract(p.level(),e.getPos())||s.getCount()!=1)return;
  if(Runes.inventoryCount(p,PolozContent.SCALE.get())<2){p.displayClientMessage(Component.translatable("poloz.upgrade_need"),true);return;}
  var result=PolozRewards.upgradeCopy(s);int left=2;for(int i=0;i<p.getInventory().getContainerSize()&&left>0;i++){var material=p.getInventory().getItem(i);if(material.is(PolozContent.SCALE.get())){int n=Math.min(left,material.getCount());material.shrink(n);left-=n;}}
  p.setItemInHand(e.getHand(),result);p.getInventory().setChanged();if(left==0&&!result.isEmpty())org.slavicmyths.progression.RegionalAdvancements.upgradedPolozArmor(server,result);p.level().playSound(null,e.getPos(),SoundEvents.SMITHING_TABLE_USE,SoundSource.BLOCKS,1,1);server.containerMenu.broadcastChanges();
 }
 private PolozArmorEffects() {}
}
