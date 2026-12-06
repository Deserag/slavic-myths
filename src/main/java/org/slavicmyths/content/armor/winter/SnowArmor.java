package org.slavicmyths.content.armor.winter;
import org.slavicmyths.content.armor.ArmorDefinitions;
import org.slavicmyths.winter.*;

import java.util.*;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.item.ModGear;
import org.slavicmyths.registry.ModItems;

public final class SnowArmor {
    public static final DeferredHolder<Item,Item> TEMPERED_INGOT=ModItems.ITEMS.register("winter_armor_ingot",()->new Item(new Item.Properties().rarity(Rarity.RARE)));
    public static final DeferredHolder<ArmorMaterial,ArmorMaterial> MATERIAL=ModGear.ARMOR_MATERIALS.register(ArmorDefinitions.SNOW.materialId(),()->new ArmorMaterial(
        Map.of(ArmorItem.Type.HELMET,ArmorDefinitions.SNOW.piece(0).defense(),ArmorItem.Type.CHESTPLATE,ArmorDefinitions.SNOW.piece(1).defense(),ArmorItem.Type.LEGGINGS,ArmorDefinitions.SNOW.piece(2).defense(),ArmorItem.Type.BOOTS,ArmorDefinitions.SNOW.piece(3).defense()),
        ArmorDefinitions.SNOW.enchantment(),SoundEvents.ARMOR_EQUIP_NETHERITE,()->Ingredient.of(ModItems.WINTER_STEEL_INGOT.get()),
        List.of(new ArmorMaterial.Layer(id(ArmorDefinitions.SNOW.materialId()))),ArmorDefinitions.SNOW.toughness(),ArmorDefinitions.SNOW.knockback()));
    public static final Map<ArmorItem.Type,DeferredHolder<Item,Item>> ITEMS=new EnumMap<>(ArmorItem.Type.class);
    static {
        for(var type:List.of(ArmorItem.Type.HELMET,ArmorItem.Type.CHESTPLATE,ArmorItem.Type.LEGGINGS,ArmorItem.Type.BOOTS))
            ITEMS.put(type,ModItems.ITEMS.register(itemId(type),()->new Piece(type)));
    }
    public static void init(){}
    public static ResourceLocation id(String name){return ResourceLocation.fromNamespaceAndPath("slavicmyths",name);}
    public static String itemId(ArmorItem.Type type){return switch(type){case HELMET->ArmorDefinitions.SNOW.piece(0).itemId();case CHESTPLATE->ArmorDefinitions.SNOW.piece(1).itemId();case LEGGINGS->ArmorDefinitions.SNOW.piece(2).itemId();case BOOTS->ArmorDefinitions.SNOW.piece(3).itemId();default->throw new IllegalArgumentException("Not a player armor slot");};}
    public static int durability(ArmorItem.Type type){return switch(type){case HELMET->ArmorDefinitions.SNOW.piece(0).durability();case CHESTPLATE->ArmorDefinitions.SNOW.piece(1).durability();case LEGGINGS->ArmorDefinitions.SNOW.piece(2).durability();case BOOTS->ArmorDefinitions.SNOW.piece(3).durability();default->0;};}
    public static int hp(ArmorItem.Type type){return switch(type){case HELMET->ArmorDefinitions.SNOW.piece(0).health();case CHESTPLATE->ArmorDefinitions.SNOW.piece(1).health();case LEGGINGS->ArmorDefinitions.SNOW.piece(2).health();case BOOTS->ArmorDefinitions.SNOW.piece(3).health();default->0;};}
    private static final EquipmentSlot[] SLOTS={EquipmentSlot.HEAD,EquipmentSlot.CHEST,EquipmentSlot.LEGS,EquipmentSlot.FEET};
    public static int count(LivingEntity e){int count=0;for(var slot:SLOTS){var stack=e.getItemBySlot(slot);if(stack.getItem() instanceof Piece piece&&piece.getEquipmentSlot()==slot)count++;}return count;}
    public static boolean full(LivingEntity e){return e.isAlive()&&count(e)==4;}
    public static final class Piece extends ArmorItem {
        public Piece(Type type){super(MATERIAL,type,new Item.Properties().durability(SnowArmor.durability(type)).rarity(Rarity.EPIC).fireResistant());}
        @Override public ItemAttributeModifiers getDefaultAttributeModifiers(ItemStack stack){
            return super.getDefaultAttributeModifiers(stack).withModifierAdded(Attributes.MAX_HEALTH,
                    new AttributeModifier(id(itemId(getType())+"_hp"),hp(getType()),AttributeModifier.Operation.ADD_VALUE),
                    EquipmentSlotGroup.bySlot(getEquipmentSlot()));
        }
        @Override public boolean canWalkOnPowderedSnow(ItemStack stack,LivingEntity wearer){return getType()==Type.BOOTS&&full(wearer);}
        @Override public void appendHoverText(ItemStack stack,TooltipContext context,List<Component> lines,TooltipFlag flag){
            super.appendHoverText(stack,context,lines,flag);
            lines.add(Component.translatable("armor.slavicmyths.snow.piece").withStyle(ChatFormatting.AQUA));
            lines.add(Component.translatable("armor.slavicmyths.snow.sockets",org.slavicmyths.content.runes.Runes.slots(stack),3).withStyle(ChatFormatting.GRAY));
            lines.add(Component.translatable("armor.slavicmyths.snow.set").withStyle(ChatFormatting.AQUA));
            lines.add(Component.translatable("armor.slavicmyths.snow.aura").withStyle(ChatFormatting.GRAY));
        }
    }
    private SnowArmor(){}
}
