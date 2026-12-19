package org.slavicmyths.content.armor.hunt;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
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

public final class HuntArmor {
    private static final List<ArmorItem.Type> TYPES = List.of(ArmorItem.Type.HELMET, ArmorItem.Type.CHESTPLATE,
            ArmorItem.Type.LEGGINGS, ArmorItem.Type.BOOTS);
    private static final List<EquipmentSlot> SLOTS = List.of(EquipmentSlot.HEAD, EquipmentSlot.CHEST,
            EquipmentSlot.LEGS, EquipmentSlot.FEET);
    private static final Map<HuntArmorRules, DeferredHolder<ArmorMaterial,ArmorMaterial>> MATERIALS =
            new EnumMap<>(HuntArmorRules.class);
    private static boolean active;

    public static void init() {
        if (active) return;
        for (var kind : HuntArmorRules.values()) {
            var defense = new EnumMap<ArmorItem.Type,Integer>(ArmorItem.Type.class);
            for (var type : TYPES) defense.put(type, kind.defense.get(TYPES.indexOf(type)));
            MATERIALS.put(kind, ModGear.ARMOR_MATERIALS.register(kind.key + "_armor", () -> new ArmorMaterial(
                    defense, 12, SoundEvents.ARMOR_EQUIP_IRON,
                    () -> Ingredient.of(BuiltInRegistries.ITEM.get(id(kind.repairMaterial))),
                    List.of(new ArmorMaterial.Layer(id(kind.key + "_armor"))), kind.toughness, 0F)));
            for (var type : TYPES) ModItems.ITEMS.register(itemId(kind,type), () -> new Piece(kind,type));
        }
        active = true;
    }
    public static boolean active() { return active; }
    public static ResourceLocation id(String key) { return ResourceLocation.fromNamespaceAndPath("slavicmyths", key); }
    public static String itemId(HuntArmorRules kind, ArmorItem.Type type) {
        return kind.key + "_" + switch(type) {
            case HELMET -> "helmet";
            case CHESTPLATE -> "chestplate";
            case LEGGINGS -> "leggings";
            case BOOTS -> "boots";
            default -> throw new IllegalArgumentException("Invalid hunt armor slot");
        };
    }
    /** Match all four distinct slots and one family; mixed sets never activate. */
    public static HuntArmorRules fullSet(LivingEntity wearer) {
        if (!active || !wearer.isAlive() || wearer.isSpectator()) return null;
        HuntArmorRules result = null;
        for (var slot : SLOTS) {
            if (!(wearer.getItemBySlot(slot).getItem() instanceof Piece piece) || piece.getEquipmentSlot() != slot
                    || (result != null && result != piece.kind)) return null;
            result = piece.kind;
        }
        return result;
    }

    public static final class Piece extends ArmorItem {
        public final HuntArmorRules kind;
        private Piece(HuntArmorRules kind, Type type) {
            super(MATERIALS.get(kind), type, new Item.Properties()
                    .durability(kind.durability(TYPES.indexOf(type))).rarity(Rarity.RARE));
            this.kind = kind;
        }
        @Override public ItemAttributeModifiers getDefaultAttributeModifiers(ItemStack stack) {
            var base = super.getDefaultAttributeModifiers(stack);
            int hp = kind.health.get(TYPES.indexOf(getType()));
            if (hp == 0) return base;
            return base.withModifierAdded(Attributes.MAX_HEALTH,
                    new AttributeModifier(id(itemId(kind,getType())+"_hp"), hp, AttributeModifier.Operation.ADD_VALUE),
                    EquipmentSlotGroup.bySlot(getEquipmentSlot()));
        }
        @Override public boolean canWalkOnPowderedSnow(ItemStack stack, LivingEntity wearer) {
            return getType() == Type.BOOTS && fullSet(wearer) == HuntArmorRules.NORTH_HUNTER;
        }
        @Override public ResourceLocation getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot,
                                                          ArmorMaterial.Layer layer, boolean inner) {
            return id("textures/models/armor/" + kind.key + "_armor_layer_" + (inner ? "2" : "1") + ".png");
        }
        @Override public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
            super.appendHoverText(stack, context, lines, flag);
            lines.add(Component.translatable("armor.slavicmyths.hunt." + kind.key + ".set").withStyle(ChatFormatting.AQUA));
            lines.add(Component.translatable("armor.slavicmyths.hunt.craft").withStyle(ChatFormatting.GRAY));
        }
    }
    private HuntArmor() {}
}
