package org.slavicmyths.content.armor.end;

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
import org.slavicmyths.content.weapons.end.EndWeapons;

public final class EndArmor {
    private static final ArmorItem.Type[] TYPES={ArmorItem.Type.HELMET,ArmorItem.Type.CHESTPLATE,ArmorItem.Type.LEGGINGS,ArmorItem.Type.BOOTS};
    private static final EquipmentSlot[] SLOTS={EquipmentSlot.HEAD,EquipmentSlot.CHEST,EquipmentSlot.LEGS,EquipmentSlot.FEET};
    private static final Map<EndArmorDefinition,Map<ArmorItem.Type,DeferredHolder<Item,Item>>> ITEMS=new EnumMap<>(EndArmorDefinition.class);
    private static final Map<EndArmorDefinition,DeferredHolder<ArmorMaterial,ArmorMaterial>> MATERIALS=new EnumMap<>(EndArmorDefinition.class);
    private static final Map<String,DeferredHolder<Item,Item>> SEALS=new LinkedHashMap<>();
    static {
        for(var name:List.of("dream","reality","mentor","archive","alchemy","architect"))
            SEALS.put(name,ModItems.ITEMS.register("academy_"+name+"_armor_seal",()->new Item(new Item.Properties().rarity(Rarity.RARE).fireResistant())));
        for(var def:EndArmorDefinition.values()){
            MATERIALS.put(def,ModGear.ARMOR_MATERIALS.register(def.id+"_armor",()->new ArmorMaterial(
                Map.of(TYPES[0],def.defense.get(0),TYPES[1],def.defense.get(1),TYPES[2],def.defense.get(2),TYPES[3],def.defense.get(3)),
                20,SoundEvents.ARMOR_EQUIP_NETHERITE,()->Ingredient.of(switch(def){
                    case WANDERER->EndWeapons.material("end_watcher_prism");
                    case LORD->EndWeapons.material("end_dragon_bone");
                    case MAGISTER->seal("reality");
                }),List.of(new ArmorMaterial.Layer(id(def.id))),def.toughness,def.knockback)));
            var items=new EnumMap<ArmorItem.Type,DeferredHolder<Item,Item>>(ArmorItem.Type.class);
            ITEMS.put(def,items);
            for(var type:TYPES)items.put(type,ModItems.ITEMS.register(itemId(def,type),()->new Piece(def,type)));
        }
    }
    public static void init(){}
    public static Item seal(String key){return SEALS.get(key).get();}
    public static ResourceLocation id(String path){return ResourceLocation.fromNamespaceAndPath("slavicmyths",path);}
    public static String itemId(EndArmorDefinition def,ArmorItem.Type type){return def.id+"_"+type.name().toLowerCase(Locale.ROOT);}
    private static int index(ArmorItem.Type type){return switch(type){case HELMET->0;case CHESTPLATE->1;case LEGGINGS->2;case BOOTS->3;default->throw new IllegalArgumentException(type.name());};}
    public static Collection<Item> items(){return ITEMS.values().stream().flatMap(m->m.values().stream()).map(DeferredHolder::get).toList();}
    public static boolean worn(LivingEntity e,EndArmorDefinition def,EquipmentSlot slot){
        return e.getItemBySlot(slot).getItem() instanceof Piece p&&p.definition==def&&p.getEquipmentSlot()==slot;
    }
    public static boolean full(LivingEntity e,EndArmorDefinition def){
        if(!e.isAlive()||e.isSpectator())return false;
        for(var slot:SLOTS)if(!worn(e,def,slot))return false;
        return true;
    }
    public static boolean anyFull(LivingEntity e){for(var def:EndArmorDefinition.values())if(full(e,def))return true;return false;}
    public static final class Piece extends ArmorItem{
        public final EndArmorDefinition definition;
        Piece(EndArmorDefinition definition,Type type){super(MATERIALS.get(definition),type,new Item.Properties().durability(definition.durability).rarity(Rarity.EPIC).fireResistant());this.definition=definition;}
        @Override public Component getName(ItemStack stack){return Component.translatable(getDescriptionId()).withStyle(ChatFormatting.GOLD);}
        @Override public ItemAttributeModifiers getDefaultAttributeModifiers(ItemStack stack){
            var group=EquipmentSlotGroup.bySlot(getEquipmentSlot());String key=itemId(definition,getType());
            var mods=super.getDefaultAttributeModifiers(stack).withModifierAdded(Attributes.MAX_HEALTH,new AttributeModifier(id(key+"_hp"),definition.health.get(index(getType())),AttributeModifier.Operation.ADD_VALUE),group);
            if(getType()==Type.BOOTS)mods=mods.withModifierAdded(Attributes.MOVEMENT_SPEED,new AttributeModifier(id(key+"_speed"),definition.speed,AttributeModifier.Operation.ADD_MULTIPLIED_BASE),group);
            if(getType()==Type.LEGGINGS&&definition==EndArmorDefinition.WANDERER)mods=mods.withModifierAdded(Attributes.STEP_HEIGHT,new AttributeModifier(id(key+"_step"),.5,AttributeModifier.Operation.ADD_VALUE),group);
            if(getType()==Type.LEGGINGS&&definition==EndArmorDefinition.LORD)mods=mods.withModifierAdded(Attributes.ATTACK_SPEED,new AttributeModifier(id(key+"_attack_speed"),.15,AttributeModifier.Operation.ADD_MULTIPLIED_BASE),group);
            return mods;
        }
        @Override public ResourceLocation getArmorTexture(ItemStack stack,Entity e,EquipmentSlot slot,ArmorMaterial.Layer layer,boolean inner){return id("textures/armor/end_drop/"+definition.id+".png");}
        @Override public void appendHoverText(ItemStack s,TooltipContext c,List<Component> lines,TooltipFlag f){
            super.appendHoverText(s,c,lines,f);
            lines.add(Component.translatable("armor.slavicmyths."+itemId(definition,getType())).withStyle(ChatFormatting.GOLD));
            lines.add(Component.translatable("armor.slavicmyths."+definition.id+".set").withStyle(ChatFormatting.AQUA));
        }
    }
    private EndArmor(){}
}
