package org.slavicmyths.content.armor.bootstrap;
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
/** Armor behavior; combat facade retains its original nested type for callers. */
public class BasePlateArmor extends ArmorItem {
  private static final ResourceLocation WEIGHT=ResourceLocation.fromNamespaceAndPath("slavicmyths","5d907140-6313-461d-aa06-d4c6623f0800");
  public BasePlateArmor(Properties properties){super(ModGear.PLATE,Type.CHESTPLATE,properties.durability(352));}
  @Override public ItemAttributeModifiers getDefaultAttributeModifiers() {
   return super.getDefaultAttributeModifiers().withModifierAdded(Attributes.MOVEMENT_SPEED,
    new AttributeModifier(WEIGHT,-.05,AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL),EquipmentSlotGroup.CHEST);
  }
 }
