package org.slavicmyths.content.weapons.academy;

import java.util.*;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.combat.MaceItem;
import org.slavicmyths.combat.WeaponInputHandler;
import org.slavicmyths.item.ModGear;
import org.slavicmyths.registry.ModItems;

public final class AcademyRewards {
 public static final String MODE="AcademyMode";
 private static final Map<AcademyWeaponSpec,DeferredHolder<Item,Item>> WEAPONS=new EnumMap<>(AcademyWeaponSpec.class);
 private static final Map<ArmorItem.Type,DeferredHolder<Item,Item>> ARMOR=new EnumMap<>(ArmorItem.Type.class);
 public static final DeferredHolder<ArmorMaterial,ArmorMaterial> MATERIAL=ModGear.ARMOR_MATERIALS.register("academy_primordial",()->new ArmorMaterial(
  Map.of(ArmorItem.Type.HELMET,6,ArmorItem.Type.CHESTPLATE,12,ArmorItem.Type.LEGGINGS,10,ArmorItem.Type.BOOTS,6),
  20,SoundEvents.ARMOR_EQUIP_NETHERITE,()->Ingredient.of(Items.ECHO_SHARD),
  List.of(new ArmorMaterial.Layer(ResourceLocation.fromNamespaceAndPath("slavicmyths","academy_primordial"))),4.5F,.10F));
 static {
  for(var spec:AcademyWeaponSpec.values())WEAPONS.put(spec,ModItems.ITEMS.register(spec.id(),()->new Relic(spec)));
  for(var type:List.of(ArmorItem.Type.HELMET,ArmorItem.Type.CHESTPLATE,ArmorItem.Type.LEGGINGS,ArmorItem.Type.BOOTS))
   ARMOR.put(type,ModItems.ITEMS.register("academy_primordial_"+type.name().toLowerCase(Locale.ROOT),()->new Piece(type)));
 }
 public static void init(){}
 public static Item item(AcademyWeaponSpec spec){return WEAPONS.get(spec).get();}
 public static Collection<Item> armor(){return ARMOR.values().stream().map(DeferredHolder::get).toList();}
 public static boolean worn(LivingEntity e,EquipmentSlot slot){return e.getItemBySlot(slot).getItem() instanceof Piece piece&&piece.getEquipmentSlot()==slot;}
 public static boolean full(LivingEntity e){
  return e.getItemBySlot(EquipmentSlot.HEAD).is(ARMOR.get(ArmorItem.Type.HELMET).get())&&e.getItemBySlot(EquipmentSlot.CHEST).is(ARMOR.get(ArmorItem.Type.CHESTPLATE).get())
   &&e.getItemBySlot(EquipmentSlot.LEGS).is(ARMOR.get(ArmorItem.Type.LEGGINGS).get())&&e.getItemBySlot(EquipmentSlot.FEET).is(ARMOR.get(ArmorItem.Type.BOOTS).get());
 }
 public static AcademyWeaponSpec spec(ItemStack stack){return stack.getItem() instanceof Relic r?r.spec:null;}
 public static AcademyRewardMode mode(ItemStack stack,AcademyRewardMode fallback){
  String name=stack.getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag().getString(MODE);
  try{var m=AcademyRewardMode.valueOf(name);return m.itemId().equals(fallback.itemId())?m:fallback;}catch(IllegalArgumentException ex){return fallback;}
 }
 public static AcademyRewardMode active(LivingEntity e){
  var held=e.getMainHandItem();var spec=spec(held);if(spec!=null)return mode(held,spec.initial);
  return held.isEmpty()&&e.getOffhandItem().isEmpty()&&full(e)?mode(e.getItemBySlot(EquipmentSlot.CHEST),AcademyRewardMode.CREATOR):null;
 }
 public static boolean armorMode(AcademyRewardMode mode){return AcademyRewardMode.ARMOR_MODES.contains(mode);}
 public static final class Relic extends Item implements WeaponInputHandler {
  final AcademyWeaponSpec spec;
  Relic(AcademyWeaponSpec s){super(new Properties().durability(s.durability).rarity(Rarity.EPIC).attributes(MaceItem.attributes(s.damage,1.3F)));spec=s;}
  @Override public Component getName(ItemStack stack){return Component.translatable(getDescriptionId()).withStyle(style->style.withColor(net.minecraft.network.chat.TextColor.fromRgb(0xAA55FF)));}
  @Override public boolean intercepts(Action action){return true;}
  @Override public void onWeaponAction(ServerPlayer p,ItemStack held,Action action){AcademyRewardCombat.cast(p,action);}
  @Override public void appendHoverText(ItemStack s,TooltipContext c,List<Component> lines,TooltipFlag f){
   tooltipSkills(lines,mode(s,spec.initial));if(spec==AcademyWeaponSpec.RING)lines.add(Component.translatable("item.slavicmyths.academy_arsenal_ring.switch").withStyle(ChatFormatting.GRAY));
  }
 }
 public static final class Piece extends ArmorItem {
  Piece(Type type){super(MATERIAL,type,new Properties().durability(1800).rarity(Rarity.EPIC).fireResistant());}
  @Override public Component getName(ItemStack stack){return Component.translatable(getDescriptionId()).withStyle(ChatFormatting.GOLD);}
  @Override public ItemAttributeModifiers getDefaultAttributeModifiers(ItemStack stack){
   var group=EquipmentSlotGroup.bySlot(getEquipmentSlot());String id=getType().name().toLowerCase(Locale.ROOT);
   int hp=switch(getType()){case HELMET,BOOTS->6;case CHESTPLATE->10;case LEGGINGS->8;default->0;};
   var mods=super.getDefaultAttributeModifiers(stack).withModifierAdded(Attributes.MAX_HEALTH,new AttributeModifier(ResourceLocation.fromNamespaceAndPath("slavicmyths","academy_primordial_"+id+"_hp"),hp,AttributeModifier.Operation.ADD_VALUE),group);
   if(getType()==Type.LEGGINGS)mods=mods.withModifierAdded(Attributes.ATTACK_SPEED,new AttributeModifier(ResourceLocation.fromNamespaceAndPath("slavicmyths","academy_primordial_attack_speed"),.15,AttributeModifier.Operation.ADD_MULTIPLIED_BASE),group);
   if(getType()==Type.BOOTS)mods=mods.withModifierAdded(Attributes.MOVEMENT_SPEED,new AttributeModifier(ResourceLocation.fromNamespaceAndPath("slavicmyths","academy_primordial_speed"),.20,AttributeModifier.Operation.ADD_MULTIPLIED_BASE),group);
   return mods;
  }
  @Override public ResourceLocation getArmorTexture(ItemStack stack,Entity e,EquipmentSlot slot,ArmorMaterial.Layer layer,boolean inner){
   var form=mode(stack,AcademyRewardMode.CREATOR);
   return ResourceLocation.fromNamespaceAndPath("slavicmyths","textures/armor/academy/"+(form==AcademyRewardMode.DEVOURER?"devourer":"creator")+"_layer_"+(inner?"2":"1")+".png");
  }
  @Override public void appendHoverText(ItemStack s,TooltipContext c,List<Component> lines,TooltipFlag f){super.appendHoverText(s,c,lines,f);lines.add(Component.translatable("armor.slavicmyths.academy_primordial_"+getType().name().toLowerCase(Locale.ROOT)).withStyle(ChatFormatting.GOLD));lines.add(Component.translatable("armor.slavicmyths.academy_primordial.set").withStyle(ChatFormatting.AQUA));if(getType()==Type.CHESTPLATE)tooltipSkills(lines,mode(s,AcademyRewardMode.CREATOR));}
 }
 private static void tooltipSkills(List<Component> lines,AcademyRewardMode mode){for(var a:WeaponInputHandler.Action.values()){var skill=mode.skill(a.ordinal());String key="skill.slavicmyths.academy."+skill.icon();lines.add(Component.literal(a.spec().tooltipLabel+" — ").append(Component.translatable(key)).append(": ").append(Component.translatable(key+".desc")).withStyle(ChatFormatting.AQUA));lines.add(Component.translatable("tooltip.slavicmyths.academy.cooldown",skill.cooldownTicks()/20F).withStyle(ChatFormatting.GRAY));}}
 private AcademyRewards(){}
}
