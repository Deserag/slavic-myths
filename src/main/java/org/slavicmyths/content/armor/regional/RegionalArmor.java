package org.slavicmyths.content.armor.regional;
import org.slavicmyths.content.armor.regional.*;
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

public final class RegionalArmor {
    public enum SetKind {
        DESERT("desert",new int[]{5,9,7,4},new int[]{3,6,5,2},2.5F,0F),
        MALACHITE("malachite",new int[]{4,9,8,4},new int[]{4,6,5,3},3.5F,.125F),
        EARTH_WORLD("earth_world",new int[]{6,12,10,6},new int[]{5,9,7,5},4.5F,.175F),
        ROGUE("rogue",new int[]{4,7,6,3},new int[]{2,4,4,2},2F,.025F),
        VEDUN("vedun",new int[]{3,7,5,3},new int[]{3,5,4,2},1.5F,.05F);
        public final String key;
        final int[] armor,hp;
        final float toughness,knockback;
        SetKind(String key,int[] armor,int[] hp,float toughness,float knockback){
            this.key=key;this.armor=armor;this.hp=hp;this.toughness=toughness;this.knockback=knockback;
        }
    }
    public static final DeferredHolder<Item,Item> INDRIK_GLAND=ModItems.ITEMS.register("indrik_venom_gland",()->new Item(new Item.Properties().rarity(Rarity.RARE)));
    private static final ArmorItem.Type[] TYPES={ArmorItem.Type.HELMET,ArmorItem.Type.CHESTPLATE,ArmorItem.Type.LEGGINGS,ArmorItem.Type.BOOTS};
    private static final EquipmentSlot[] SLOTS={EquipmentSlot.HEAD,EquipmentSlot.CHEST,EquipmentSlot.LEGS,EquipmentSlot.FEET};
    public static final Map<SetKind,Map<ArmorItem.Type,DeferredHolder<Item,Item>>> ITEMS=new EnumMap<>(SetKind.class);
    private static final Map<SetKind,DeferredHolder<ArmorMaterial,ArmorMaterial>> MATERIALS=new EnumMap<>(SetKind.class);
    static {
        for(var kind:SetKind.values()){
            MATERIALS.put(kind,ModGear.ARMOR_MATERIALS.register(kind.key+"_armor",()->new ArmorMaterial(
                Map.of(TYPES[0],kind.armor[0],TYPES[1],kind.armor[1],TYPES[2],kind.armor[2],TYPES[3],kind.armor[3]),
                18,SoundEvents.ARMOR_EQUIP_NETHERITE,
                ()->Ingredient.of(switch(kind){case DESERT->ModItems.FIERY_IRON_INGOT.get();case MALACHITE->ModItems.MALACHITE_BRONZE_INGOT.get();case EARTH_WORLD->org.slavicmyths.poloz.PolozContent.SCALE.get();case ROGUE->Items.LEATHER;case VEDUN->ModItems.LINEN_CLOTH.get();}),
                List.of(new ArmorMaterial.Layer(id(kind.key+"_armor"))),kind.toughness,kind.knockback)));
            Map<ArmorItem.Type,DeferredHolder<Item,Item>> items=new EnumMap<>(ArmorItem.Type.class);
            ITEMS.put(kind,items);
            for(var type:TYPES)items.put(type,ModItems.ITEMS.register(itemId(kind,type),()->new Piece(kind,type)));
        }
    }
    public static void init(){}
    public static ResourceLocation id(String key){return ResourceLocation.fromNamespaceAndPath("slavicmyths",key);}
    private static int index(ArmorItem.Type type){return switch(type){case HELMET->0;case CHESTPLATE->1;case LEGGINGS->2;case BOOTS->3;default->throw new IllegalArgumentException();};}
    public static String itemId(SetKind kind,ArmorItem.Type type){return kind.key+"_"+switch(type){case HELMET->"helmet";case CHESTPLATE->"chestplate";case LEGGINGS->"leggings";case BOOTS->"boots";default->throw new IllegalArgumentException();};}
    public static boolean worn(LivingEntity e,SetKind kind,EquipmentSlot slot){
        return e.getItemBySlot(slot).getItem() instanceof Piece p&&p.kind==kind&&p.getEquipmentSlot()==slot;
    }
    public static boolean full(LivingEntity e,SetKind kind){
        if(!e.isAlive()||e.isSpectator())return false;
        for(var slot:SLOTS)if(!worn(e,kind,slot))return false;
        return true;
    }
    public static final class Piece extends ArmorItem {
        public final SetKind kind;
        Piece(SetKind kind,Type type){
            super(MATERIALS.get(kind),type,new Item.Properties().durability(new int[]{550,800,750,650}[index(type)]+(kind==SetKind.EARTH_WORLD?500:kind==SetKind.MALACHITE?100:0)).rarity(Rarity.EPIC).fireResistant());
            this.kind=kind;
        }
        @Override public ItemAttributeModifiers getDefaultAttributeModifiers(ItemStack stack){
            var slot=EquipmentSlotGroup.bySlot(getEquipmentSlot());
            var key=itemId(kind,getType());
            var mods=super.getDefaultAttributeModifiers(stack).withModifierAdded(Attributes.MAX_HEALTH,
                new AttributeModifier(id(key+"_hp"),kind.hp[index(getType())],AttributeModifier.Operation.ADD_VALUE),slot);
            if(kind==SetKind.DESERT)mods=mods.withModifierAdded(Attributes.MOVEMENT_SPEED,
                new AttributeModifier(id(key+"_speed"),new double[]{.03,.04,.04,.04}[index(getType())],AttributeModifier.Operation.ADD_MULTIPLIED_BASE),slot);
            if((kind==SetKind.EARTH_WORLD||kind==SetKind.ROGUE)&&getType()==Type.BOOTS)mods=mods.withModifierAdded(Attributes.MOVEMENT_SPEED,
                new AttributeModifier(id(key+"_speed"),.25,AttributeModifier.Operation.ADD_MULTIPLIED_BASE),slot);
            return mods;
        }
        @Override public ResourceLocation getArmorTexture(ItemStack stack,Entity e,EquipmentSlot slot,ArmorMaterial.Layer layer,boolean inner){
            return id("textures/armor/"+kind.key+"/atlas.png");
        }
        @Override public void appendHoverText(ItemStack s,TooltipContext c,List<Component> lines,TooltipFlag f){
            super.appendHoverText(s,c,lines,f);
            lines.add(Component.translatable("armor.slavicmyths."+itemId(kind,getType())).withStyle(ChatFormatting.GOLD));
            lines.add(Component.translatable("armor.slavicmyths."+kind.key+".set").withStyle(ChatFormatting.AQUA));
            lines.add(Component.translatable(kind==SetKind.EARTH_WORLD?"armor.slavicmyths.earth_world.activation":kind==SetKind.VEDUN?"armor.slavicmyths.vedun.activation":"armor.slavicmyths.regional.activation").withStyle(ChatFormatting.GRAY));
            lines.add(Component.translatable(kind==SetKind.EARTH_WORLD?"armor.slavicmyths.earth_world.sockets":"armor.slavicmyths.regional.sockets",org.slavicmyths.content.runes.Runes.slots(s)).withStyle(ChatFormatting.GRAY));
        }
    }
    private RegionalArmor(){}
}
