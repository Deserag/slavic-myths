package org.slavicmyths.content.weapons.marine;

import org.slavicmyths.content.weapons.MeleeEnchantments;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.core.Holder;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.*;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.registry.ModItems;
import org.slavicmyths.combat.MaceItem;
import org.slavicmyths.combat.WeaponInputHandler;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;

/** Eight real registered items. Ability and survival reward admission are staged separately. */
public final class SeaRelicWeapons {
 private static final Map<SeaRelicSpec,DeferredHolder<Item,Item>> ITEMS=new EnumMap<>(SeaRelicSpec.class);
 static {for(var spec:SeaRelicSpec.values())ITEMS.put(spec,ModItems.ITEMS.register(spec.id,()->new Relic(spec)));}
 public static void init(){}
 public static Item item(SeaRelicSpec spec){return ITEMS.get(spec).get();}
 public static SeaRelicSpec spec(ItemStack stack){return stack.getItem() instanceof Relic relic?relic.spec:null;}
 public static final class Relic extends Item implements WeaponInputHandler {
  public final SeaRelicSpec spec;
  private Relic(SeaRelicSpec spec){
   super(new Properties().durability(spec.durability).rarity(Rarity.EPIC).attributes(MaceItem.attributes(spec.damage,spec.speed)));
   this.spec=spec;
  }
  private boolean usesMeleeEnchantments() {
      return !spec.category.equals("staff");
  }

  @Override public int getEnchantmentValue() {
      return usesMeleeEnchantments()?18:super.getEnchantmentValue();
  }

  @Override public boolean supportsEnchantment(ItemStack stack, Holder<Enchantment> enchantment) {
      return (usesMeleeEnchantments() && MeleeEnchantments.supported(enchantment)) || super.supportsEnchantment(stack, enchantment);
  }

  @Override public boolean isPrimaryItemFor(ItemStack stack, Holder<Enchantment> enchantment) {
      return (usesMeleeEnchantments() && MeleeEnchantments.primary(enchantment)) || super.isPrimaryItemFor(stack, enchantment);
  }

  @Override public boolean intercepts(Action action){return SeaRelicAbility.find(spec,action.spec())!=null;}
  @Override public void onWeaponAction(ServerPlayer p,ItemStack held,Action action){SeaRelicSkills.cast(p,held,spec,action);}
  @Override public void appendHoverText(ItemStack s,TooltipContext c,java.util.List<Component> lines,TooltipFlag f){super.appendHoverText(s,c,lines,f);for(var a:SeaRelicAbility.forWeapon(spec))lines.add(Component.literal(a.action.tooltipLabel+" — ").append(Component.translatable(a.translation())).append(": ").append(Component.translatable(a.translation()+".desc")).withStyle(net.minecraft.ChatFormatting.AQUA));}
  @Override public boolean hurtEnemy(ItemStack stack,LivingEntity target,LivingEntity attacker){
   if(!attacker.level().isClientSide)stack.hurtAndBreak(1,attacker,EquipmentSlot.MAINHAND);
   return true;
  }
 }
 private SeaRelicWeapons(){}
}
