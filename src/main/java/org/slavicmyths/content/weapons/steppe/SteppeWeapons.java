package org.slavicmyths.content.weapons.steppe;
import org.slavicmyths.savanna.SteppeResources;


import java.util.*;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.item.*;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.combat.*;
import org.slavicmyths.registry.ModItems;
public final class SteppeWeapons {
 public enum Kind {
  POLKAN_SPEAR(SteppeWeaponSpec.POLKAN_SPEAR),
  POLKAN_BOW(SteppeWeaponSpec.POLKAN_BOW),
  DIV_CLAWS(SteppeWeaponSpec.DIV_CLAWS),
  SKARAPEYA_BLADE(SteppeWeaponSpec.SKARAPEYA_BLADE),
  SKARAPEYA_GUSLI(SteppeWeaponSpec.SKARAPEYA_GUSLI),
  JACKAL_DAGGERS(SteppeWeaponSpec.JACKAL_DAGGERS),
  HYENA_KNUCKLES(SteppeWeaponSpec.HYENA_KNUCKLES),
  POLKAN_AXE(SteppeWeaponSpec.POLKAN_AXE),
  DIV_STAFF(SteppeWeaponSpec.DIV_STAFF),
  DIV_BOW(SteppeWeaponSpec.DIV_BOW),
  SKARAPEYA_WHIP(SteppeWeaponSpec.SKARAPEYA_WHIP),
  SKARAPEYA_NEEDLE(SteppeWeaponSpec.SKARAPEYA_NEEDLE),
  STEPPE_SWORD(SteppeWeaponSpec.STEPPE_SWORD),
  STEPPE_AXE(SteppeWeaponSpec.STEPPE_AXE),
  STEPPE_MACE(SteppeWeaponSpec.STEPPE_MACE),
  STEPPE_HALBERD(SteppeWeaponSpec.STEPPE_HALBERD),
  STEPPE_SCYTHE(SteppeWeaponSpec.STEPPE_SCYTHE),
  STEPPE_SPEAR(SteppeWeaponSpec.STEPPE_SPEAR),
  STEPPE_BOW(SteppeWeaponSpec.STEPPE_BOW),
  STEPPE_CROSSBOW(SteppeWeaponSpec.STEPPE_CROSSBOW);

  public final SteppeWeaponSpec definition;
  public final String id, name, tip;
  public final float damage, speed;
  final int durability;

  Kind(SteppeWeaponSpec definition) {
   this.definition = definition;
   this.id = definition.id;
   this.name = definition.name;
   this.tip = definition.tip;
   this.damage = definition.damage;
   this.speed = definition.speed;
   this.durability = definition.durability;
  }

  public boolean bow() { return definition.bow; }
  public boolean standard() { return definition.standard(); }
  public boolean serpent() { return definition.serpent; }
  boolean pair() { return definition.pair; }
  float reach() { return definition.reach; }
 }
 public static final DeferredHolder<Item,Item> NEEDLE_PROJECTILE=ModItems.ITEMS.register("steppe_needle_projectile",()->new Item(new Item.Properties()));
 public static final Map<Kind,DeferredHolder<Item,Item>> ITEMS=new EnumMap<>(Kind.class);
 public static final Map<String,DeferredHolder<Item,Item>> MATERIALS=new LinkedHashMap<>();
 static {
  material("polkan_seal","Воинская печать Полкана");
  material("div_feather","Проклятое перо");
  material("div_eye","Око Дива");
  material("skarapeya_scale","Чешуя Скарапеи");
  material("skarapeya_gland","Ядовитая железа Скарапеи");
  material("skarapeya_fang","Клык Скарапеи");
  for(Kind k:Kind.values())ITEMS.put(k,ModItems.ITEMS.register(k.id,()->k.bow()?new Bow(k):k==Kind.STEPPE_CROSSBOW?new CrossbowItem(properties(k)){
  @Override protected void shootProjectile(LivingEntity shooter,net.minecraft.world.entity.projectile.Projectile projectile,int index,float velocity,float inaccuracy,float angle,LivingEntity target){if(projectile instanceof net.minecraft.world.entity.projectile.AbstractArrow arrow)arrow.setBaseDamage(arrow.getBaseDamage()+SteppeAbilityTuning.NATIVE_CROSSBOW_BONUS);super.shootProjectile(shooter,projectile,index,velocity,inaccuracy,angle,target);}
  @Override public Component getName(ItemStack s){return label(k,s);}}:new Weapon(k)));
 }
 private static void material(String id,String name){MATERIALS.put(id,ModItems.ITEMS.register(id,()->new Item(new Item.Properties().rarity(Rarity.RARE)){@Override public Component getName(ItemStack s){return Component.translatableWithFallback(getDescriptionId(),name);}}));}
 public static Item item(Kind k){return ITEMS.get(k).get();}
 public static void init(){}
 static Item.Properties properties(Kind k){return new Item.Properties().durability(k.durability).rarity(Rarity.valueOf(k.definition.rarity().name()));}
 static Component label(Kind k,ItemStack s){return Component.translatableWithFallback(s.getItem().getDescriptionId(),k.name);}
 static ResourceLocation id(String key){return ResourceLocation.fromNamespaceAndPath("slavicmyths",key);}
 public static Kind kind(ItemStack s){if(s.getItem() instanceof Weapon w)return w.kind;if(s.getItem() instanceof Bow b)return b.kind;return ITEMS.get(Kind.STEPPE_CROSSBOW).isBound()&&s.is(item(Kind.STEPPE_CROSSBOW))?Kind.STEPPE_CROSSBOW:null;}
 private static net.minecraft.nbt.CompoundTag state(ItemStack s){return s.getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag();}
 public static boolean split(ItemStack s){return s.getItem() instanceof Weapon w&&w.kind==Kind.SKARAPEYA_BLADE&&state(s).getBoolean(SteppeWeaponState.SPLIT_KEY);}
 /** Read an existing snapshot without another per-frame custom-data copy. */
 public static boolean split(ItemStack s,net.minecraft.nbt.CompoundTag snapshot){return s.getItem() instanceof Weapon w&&w.kind==Kind.SKARAPEYA_BLADE&&snapshot.getBoolean(SteppeWeaponState.SPLIT_KEY);}
 public static int poison(ItemStack s){return SteppeWeaponState.normalizePoison(state(s).getInt(SteppeWeaponState.POISON_KEY));}
 static void mode(ItemStack s,boolean split){var n=state(s);n.putBoolean(SteppeWeaponState.SPLIT_KEY,split);s.set(DataComponents.CUSTOM_DATA,CustomData.of(n));var current=s.getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS,attrs(Kind.SKARAPEYA_BLADE,!split));var base=attrs(Kind.SKARAPEYA_BLADE,split);for(var e:current.modifiers())if(!e.modifier().id().equals(Item.BASE_ATTACK_DAMAGE_ID)&&!e.modifier().id().equals(Item.BASE_ATTACK_SPEED_ID)&&!e.modifier().id().equals(id("skarapeya_blade_reach")))base=base.withModifierAdded(e.attribute(),e.modifier(),e.slot());s.set(DataComponents.ATTRIBUTE_MODIFIERS,base);}
 static void poison(ItemStack s,int p){var n=state(s);n.putInt(SteppeWeaponState.POISON_KEY,SteppeWeaponState.normalizePoison(p));s.set(DataComponents.CUSTOM_DATA,CustomData.of(n));}
 public static boolean visualPair(ItemStack s){Kind k=kind(s);return k!=null&&(k.pair()||split(s));}
 static ItemAttributeModifiers attrs(Kind k,boolean split){var a=org.slavicmyths.combat.MaceItem.attributes(split?SteppeAbilityTuning.SPLIT_BLADE_DAMAGE:k.damage,split?SteppeAbilityTuning.SPLIT_BLADE_SPEED:k.speed);if(k.reach()>0&&!split)a=a.withModifierAdded(Attributes.ENTITY_INTERACTION_RANGE,new AttributeModifier(id(k.id+"_reach"),k.reach(),AttributeModifier.Operation.ADD_VALUE),EquipmentSlotGroup.MAINHAND);return a;}
 public static boolean isStandard(ItemStack s){var k=kind(s);return k!=null&&k.standard();}
 public static final class Weapon extends Item implements WeaponInputHandler {
  public final Kind kind;
  Weapon(Kind k){super(properties(k).attributes(attrs(k,false)));kind=k;}
  @Override public int getEnchantmentValue(){return 18;}
  @Override public boolean isEnchantable(ItemStack s){return true;}
  @Override public boolean isValidRepairItem(ItemStack s,ItemStack material){return material.is(SteppeResources.ITEMS.get("steppe_ingot").get());}
  @Override public Component getName(ItemStack s){return label(kind,s);}
  @Override public void appendHoverText(ItemStack s,TooltipContext c,List<Component> lines,TooltipFlag f){super.appendHoverText(s,c,lines,f);appendSkillLines(kind,lines);if(kind.serpent())lines.add(Component.literal("Яд: "+SteppeWeaponState.poisonName(poison(s))));if(kind==Kind.SKARAPEYA_BLADE)lines.add(Component.literal(split(s)?"Два клинка":"Двусторонний клинок"));}
  @Override public boolean supportsEnchantment(ItemStack stack,net.minecraft.core.Holder<net.minecraft.world.item.enchantment.Enchantment> e){return !e.is(net.minecraft.world.item.enchantment.Enchantments.SWEEPING_EDGE)&&(e.value().isSupportedItem(new ItemStack(Items.IRON_SWORD))||super.supportsEnchantment(stack,e));}
  @Override public boolean isPrimaryItemFor(ItemStack stack,net.minecraft.core.Holder<net.minecraft.world.item.enchantment.Enchantment> e){return supportsEnchantment(stack,e);}
  @Override public boolean hurtEnemy(ItemStack stack,LivingEntity target,LivingEntity attacker){if(attacker instanceof net.minecraft.server.level.ServerPlayer p){SteppeWeaponSkills.meleePassive(p,target,stack,kind);stack.hurtAndBreak(1,p,EquipmentSlot.MAINHAND);}return true;}
  @Override public boolean intercepts(Action a) {
   return kind.definition.intercepts(a == null ? null : a.spec());
  }
  @Override public void onWeaponAction(net.minecraft.server.level.ServerPlayer p,ItemStack s,Action a){SteppeWeaponSkills.use(p,s,kind,a);}
 }
 public static final class Bow extends BowItem implements WeaponInputHandler{
  final Kind kind;Bow(Kind k){super(properties(k));kind=k;}
  @Override protected void shootProjectile(LivingEntity shooter,net.minecraft.world.entity.projectile.Projectile projectile,int index,float velocity,float inaccuracy,float angle,LivingEntity target){
   if(!shooter.level().isClientSide&&projectile instanceof net.minecraft.world.entity.projectile.AbstractArrow arrow ){arrow.setBaseDamage(arrow.getBaseDamage()+(kind==Kind.DIV_BOW?SteppeAbilityTuning.NATIVE_DIV_BOW_BONUS:kind==Kind.POLKAN_BOW?SteppeAbilityTuning.NATIVE_POLKAN_BOW_BONUS:SteppeAbilityTuning.NATIVE_STEPPE_BOW_BONUS));arrow.getPersistentData().putBoolean(SteppeWeaponState.PROJECTILE_KEY,true);arrow.getPersistentData().putInt(SteppeWeaponState.PROJECTILE_POISON_KEY,-1);arrow.getPersistentData().putBoolean(SteppeWeaponState.PROJECTILE_CURSE_KEY,kind==Kind.DIV_BOW);}
   super.shootProjectile(shooter,projectile,index,velocity,inaccuracy,angle,target);
  }
  @Override public Component getName(ItemStack s){return label(kind,s);}
  @Override public boolean intercepts(Action a){return kind.definition.intercepts(a == null ? null : a.spec());}
  @Override public void onWeaponAction(net.minecraft.server.level.ServerPlayer p,ItemStack s,Action a){SteppeWeaponSkills.use(p,s,kind,a);}
  @Override public void appendHoverText(ItemStack s,TooltipContext c,List<Component> lines,TooltipFlag f){super.appendHoverText(s,c,lines,f);appendSkillLines(kind,lines);}
 }
 private static void appendSkillLines(Kind kind,List<Component> lines){
  for (String skill : kind.definition.descriptions()) lines.add(Component.literal(skill));
  if(kind==Kind.POLKAN_AXE)lines.add(Component.translatable("tooltip.slavicmyths.legendary.polkan_axe_command"));
  if(kind==Kind.SKARAPEYA_NEEDLE)lines.add(Component.translatable("tooltip.slavicmyths.legendary.skarapeya_needle_venom_thread"));
 }
 private SteppeWeapons(){}
}
