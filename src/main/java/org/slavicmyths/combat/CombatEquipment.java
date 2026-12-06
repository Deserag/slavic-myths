package org.slavicmyths.combat;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import org.slavicmyths.item.ModGear;
@EventBusSubscriber(modid="slavicmyths")
public final class CombatEquipment {
 public static final class PlateArmor extends org.slavicmyths.content.armor.bootstrap.BasePlateArmor {
  public PlateArmor(Properties properties){super(properties);}
 }
 @SubscribeEvent public static void hurt(LivingIncomingDamageEvent event) {
  if(event.getEntity().level().isClientSide || event.getSource().is(DamageTypeTags.IS_PROJECTILE)
   || !(event.getSource().getDirectEntity() instanceof LivingEntity attacker))return;
  if(attacker.getMainHandItem().getItem() instanceof MaceItem item) {
   float armor=event.getEntity().getArmorValue();
   event.setAmount(event.getAmount()*(1+Math.min(.45F,armor*item.pressure/20)));
  }
 }
 private CombatEquipment() { }
}
