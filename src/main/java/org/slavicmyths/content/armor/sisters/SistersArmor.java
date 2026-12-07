package org.slavicmyths.content.armor.sisters;
import org.slavicmyths.content.armor.ArmorDefinitions;
import org.slavicmyths.sisters.*;

import java.util.List;
import java.util.Map;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.item.ModGear;
import org.slavicmyths.registry.ModItems;

/** An upgrade path for the four level-7 sisters, reusing existing equipment bases. */
public final class SistersArmor {
    public static final DeferredHolder<ArmorMaterial,ArmorMaterial> MATERIAL = ModGear.ARMOR_MATERIALS.register(ArmorDefinitions.SISTERS.materialId(), () -> new ArmorMaterial(
        Map.of(ArmorItem.Type.HELMET,ArmorDefinitions.SISTERS.piece(0).defense(),ArmorItem.Type.CHESTPLATE,ArmorDefinitions.SISTERS.piece(1).defense(),ArmorItem.Type.LEGGINGS,ArmorDefinitions.SISTERS.piece(2).defense(),ArmorItem.Type.BOOTS,ArmorDefinitions.SISTERS.piece(3).defense()),
        ArmorDefinitions.SISTERS.enchantment(),SoundEvents.ARMOR_EQUIP_NETHERITE,()->Ingredient.of(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("slavicmyths","alatyr_ingot"))),
        List.of(new ArmorMaterial.Layer(ResourceLocation.fromNamespaceAndPath("slavicmyths",ArmorDefinitions.SISTERS.materialId()))),ArmorDefinitions.SISTERS.toughness(),ArmorDefinitions.SISTERS.knockback()));

    public static final DeferredHolder<Item,Item> TRYASEYA_BOOTS = ModItems.ITEMS.register(ArmorDefinitions.SISTERS.piece(3).itemId(), () -> new Piece(ArmorItem.Type.BOOTS,ArmorDefinitions.SISTERS.piece(3).itemId(),ArmorDefinitions.SISTERS.piece(3).durability(),ArmorDefinitions.SISTERS.piece(3).health()));
    public static final DeferredHolder<Item,Item> GNETEYA_CHESTPLATE = ModItems.ITEMS.register(ArmorDefinitions.SISTERS.piece(1).itemId(), () -> new Piece(ArmorItem.Type.CHESTPLATE,ArmorDefinitions.SISTERS.piece(1).itemId(),ArmorDefinitions.SISTERS.piece(1).durability(),ArmorDefinitions.SISTERS.piece(1).health()));
    public static final DeferredHolder<Item,Item> LEDEYA_HELMET = ModItems.ITEMS.register(ArmorDefinitions.SISTERS.piece(0).itemId(), () -> new Piece(ArmorItem.Type.HELMET,ArmorDefinitions.SISTERS.piece(0).itemId(),ArmorDefinitions.SISTERS.piece(0).durability(),ArmorDefinitions.SISTERS.piece(0).health()));
    public static final DeferredHolder<Item,Item> AGNEYA_LEGGINGS = ModItems.ITEMS.register(ArmorDefinitions.SISTERS.piece(2).itemId(), () -> new Piece(ArmorItem.Type.LEGGINGS,ArmorDefinitions.SISTERS.piece(2).itemId(),ArmorDefinitions.SISTERS.piece(2).durability(),ArmorDefinitions.SISTERS.piece(2).health()));

    public static void init() {}

    public static boolean wears(LivingEntity entity, EquipmentSlot slot) {
        ItemStack stack=entity.getItemBySlot(slot);
        return stack.getItem() instanceof Piece;
    }

    public static boolean full(LivingEntity entity) {
        return entity.getItemBySlot(EquipmentSlot.FEET).is(TRYASEYA_BOOTS.get())
            && entity.getItemBySlot(EquipmentSlot.CHEST).is(GNETEYA_CHESTPLATE.get())
            && entity.getItemBySlot(EquipmentSlot.HEAD).is(LEDEYA_HELMET.get())
            && entity.getItemBySlot(EquipmentSlot.LEGS).is(AGNEYA_LEGGINGS.get());
    }

    public static final class Piece extends ArmorItem {
        private final String id;
        private final int bonusHealth;
        private Piece(Type type,String id,int durability,int bonusHealth) {
            super(MATERIAL,type,new Item.Properties().durability(durability).rarity(Rarity.EPIC).fireResistant());
            this.id=id;this.bonusHealth=bonusHealth;
        }
        @Override public Component getName(ItemStack stack) {
            return Component.translatable("item.slavicmyths."+id);
        }
        @Override public ItemAttributeModifiers getDefaultAttributeModifiers(ItemStack stack) {
            ItemAttributeModifiers mods=super.getDefaultAttributeModifiers(stack);
            EquipmentSlotGroup group=EquipmentSlotGroup.bySlot(getEquipmentSlot());
            mods=mods.withModifierAdded(Attributes.MAX_HEALTH,new AttributeModifier(ResourceLocation.fromNamespaceAndPath("slavicmyths",id+"_hp"),bonusHealth,AttributeModifier.Operation.ADD_VALUE),group);
            if(getType()==Type.BOOTS) {
                mods=mods.withModifierAdded(Attributes.MOVEMENT_SPEED,new AttributeModifier(ResourceLocation.fromNamespaceAndPath("slavicmyths","wind_boots_speed"),org.slavicmyths.content.armor.unique.UniqueEquipmentRules.SPEED,AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL),group);
                mods=mods.withModifierAdded(Attributes.JUMP_STRENGTH,new AttributeModifier(ResourceLocation.fromNamespaceAndPath("slavicmyths","wind_boots_jump"),org.slavicmyths.content.armor.unique.UniqueEquipmentRules.JUMP,AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL),group);
            }
            return mods;
        }
        @Override public ResourceLocation getArmorTexture(ItemStack stack,Entity entity,EquipmentSlot slot,ArmorMaterial.Layer layer,boolean inner) {
            return ResourceLocation.fromNamespaceAndPath("slavicmyths","textures/armor/sisters/"+id+".png");
        }
        @Override public void appendHoverText(ItemStack stack,TooltipContext context,List<Component> lines,TooltipFlag flags) {
            super.appendHoverText(stack,context,lines,flags);
            lines.add(Component.translatable("armor.slavicmyths.sisters."+id).withStyle(ChatFormatting.GOLD));
            lines.add(Component.translatable("armor.slavicmyths.sisters.set").withStyle(ChatFormatting.GRAY));
            if(getType()==Type.CHESTPLATE){
                lines.add(Component.translatable("armor.slavicmyths.sisters.aura").withStyle(ChatFormatting.GRAY));
                lines.add(Component.translatable("armor.slavicmyths.sisters.aura_effect").withStyle(ChatFormatting.GRAY));
            }
        }
    }
    private SistersArmor() {}
}
