package org.slavicmyths.winters;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.neoforged.neoforge.registries.*;
import net.neoforged.bus.api.IEventBus;
/** One artifact; all player state belongs to the existing persisted PathData. */
public final class WintersContent {
 public static final DeferredHolder<Item,Item> AMULET=org.slavicmyths.registry.ModItems.ITEMS.register("amulet_two_winters",WintersItem::new);
 /** Independent recipe/equip prototype; not an upgrade or replacement of Two Winters. */
 public static final DeferredHolder<Item,Item> AURA_WARD=org.slavicmyths.registry.ModItems.ITEMS.register("nether_aura_amulet",()->new org.slavicmyths.content.accessories.FolkAccessoryItem(new Item.Properties().rarity(Rarity.RARE).fireResistant(),"necklace"));
 public static boolean ward(net.minecraft.world.entity.LivingEntity e){return !org.slavicmyths.content.accessories.FolkAccessoryItem.equipped(e,AURA_WARD.get()).isEmpty();}
 public static final DeferredRegister<MobEffect> EFFECTS=DeferredRegister.create(Registries.MOB_EFFECT,"slavicmyths");
 public static final DeferredHolder<MobEffect,MobEffect> AURA=EFFECTS.register("nether_aura",()->new Aura());
 private static final class Aura extends MobEffect {
  Aura(){super(MobEffectCategory.HARMFUL,0x9e1b28);addAttributeModifier(Attributes.ATTACK_DAMAGE,net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("slavicmyths","nether_aura"),-4,AttributeModifier.Operation.ADD_VALUE);}
 }
 public static void init(IEventBus bus){AMULET.getId();EFFECTS.register(bus);WintersRecipe.SERIALIZERS.register(bus);}
 private WintersContent(){}
}
