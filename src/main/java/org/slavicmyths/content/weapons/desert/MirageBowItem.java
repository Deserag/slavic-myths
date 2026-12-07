package org.slavicmyths.content.weapons.desert;

import java.util.List;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.*;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.InteractionHand;
import net.minecraft.network.chat.Component;
import org.slavicmyths.combat.*;
import org.slavicmyths.rpg.PathData;

/** Native held bow draw and release. Special volleys use the common server input contract. */
public final class MirageBowItem extends BowItem implements WeaponInputHandler {
 public MirageBowItem(){super(new Item.Properties().durability(Tiers.DIAMOND.getUses()).rarity(Rarity.valueOf(DesertWeaponSpec.MIRAGE_BOW.rarity().name())).attributes(org.slavicmyths.combat.MaceItem.attributes(DesertWeaponSpec.MIRAGE_BOW.baseDamage,DesertWeaponSpec.MIRAGE_BOW.attackSpeed())));}
 @Override public net.minecraft.world.entity.projectile.AbstractArrow customArrow(net.minecraft.world.entity.projectile.AbstractArrow arrow,ItemStack projectile,ItemStack weapon){
  arrow.setBaseDamage(arrow.getBaseDamage()+(double)DesertWeaponSpec.MIRAGE_BOW.baseDamage/3D-2D);arrow.setCritArrow(false);return arrow;
 }
 @Override public boolean intercepts(Action a){return a==Action.SHIFT_LEFT_CLICK||a==Action.SHIFT_RIGHT_CLICK;}
 @Override public void onWeaponAction(ServerPlayer p,ItemStack held,Action a){
  if(!intercepts(a)||held.getItem()!=this||p.getMainHandItem()!=held||!p.isAlive()||p.isSpectator()||!p.isShiftKeyDown())return;
  DesertWeaponSkills.mirageVolley(p,held,a==Action.SHIFT_LEFT_CLICK?1:2);
 }
 @Override public void appendHoverText(ItemStack stack,TooltipContext context,List<Component> lines,TooltipFlag flag){
  lines.add(Component.translatable("tooltip.slavicmyths.mirage_bow.controls"));
  lines.add(Component.translatable("tooltip.slavicmyths.mirage_bow.volley"));
  lines.add(Component.translatable("tooltip.slavicmyths.mirage_bow.pierce"));
 }
}
