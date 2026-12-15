package org.slavicmyths.content.runes;
import org.slavicmyths.content.runes.AdvancedRunes;
import org.slavicmyths.content.runes.RareRunes;
import org.slavicmyths.content.runes.RitualRunes;
import org.slavicmyths.content.runes.RuneBalance;
import org.slavicmyths.content.runes.RuneDefinition;
import org.slavicmyths.content.runes.RuneRework;
import org.slavicmyths.content.runes.TrialRunes;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MaceItem;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TieredItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.TridentItem;
import net.minecraft.tags.ItemTags;
import net.minecraft.resources.ResourceLocation;
import org.slavicmyths.registry.ModItems;
import static org.slavicmyths.content.runes.Runes.armor;
import static org.slavicmyths.content.runes.Runes.armorCapacity;
import static org.slavicmyths.content.runes.Runes.capacity;
import static org.slavicmyths.content.runes.Runes.category;
import static org.slavicmyths.content.runes.Runes.compatible;
import static org.slavicmyths.content.runes.Runes.heavy;
import static org.slavicmyths.content.runes.Runes.max;
import static org.slavicmyths.content.runes.Runes.rune;
import static org.slavicmyths.content.runes.Runes.slots;
import static org.slavicmyths.content.runes.Runes.tagged;

/** Existing rune EquipmentPolicy behavior, isolated behind the stable Runes facade. */
final class RuneEquipmentPolicy {
    private static final java.util.Map<String,net.minecraft.tags.TagKey<Item>> TAGS=new java.util.HashMap<>();

    static {for(String key:new String[]{"rune_staff","rune_sword","rune_dagger","rune_spear","rune_heavy","rune_capacity_1","rune_capacity_3","no_reforging"})TAGS.put(key,ItemTags.create(ResourceLocation.fromNamespaceAndPath("slavicmyths",key)));}

    public static boolean tagged(ItemStack s,String tag){return s.is(TAGS.get(tag));}

    public static boolean heavy(ItemStack s){return tagged(s,"rune_heavy")||s.getItem() instanceof AxeItem;}

    public static boolean armor(ItemStack s){return s.getItem() instanceof ArmorItem a&&a.getType()!=ArmorItem.Type.BODY;}

    public static String category(ItemStack s){
  var seaRelic=org.slavicmyths.content.weapons.marine.SeaRelicWeapons.spec(s);if(seaRelic!=null)return seaRelic.category;
  if(s.is(org.slavicmyths.content.weapons.marine.MarineWeapons.ANCHOR.get()))return "heavy";
  if(s.is(org.slavicmyths.content.weapons.marine.MarineWeapons.STAFF.get()))return "staff";
  // Armor stores runes, but is never classified as a combat weapon.
  if(s.isEmpty()||s.getItem() instanceof ArmorItem)return "";
  if(s.is(org.slavicmyths.ninemor.NineMorContent.SPEAR.get()))return "spear";
  if(s.is(org.slavicmyths.ninemor.NineMorContent.AXE.get()))return "heavy";
  if(s.is(org.slavicmyths.ninemor.NineMorContent.SHIELD.get()))return "shield";
  if(s.getItem() instanceof org.slavicmyths.karachun.NightScythe||s.getItem() instanceof org.slavicmyths.sisters.GneteyaGreatHammer)return "heavy";
  if(s.getItem() instanceof org.slavicmyths.morozko.FrostStaff)return "staff";
  if(s.getItem() instanceof org.slavicmyths.poloz.PolozWhip)return "whip";
  if(s.getItem() instanceof PickaxeItem)return "pickaxe";
  if(s.getItem() instanceof org.slavicmyths.combat.ThrowingWeaponItem item)return item.knife?"dagger":"spear";
  if(s.getItem() instanceof org.slavicmyths.item.SpearItem)return "spear";
  if(s.getItem() instanceof org.slavicmyths.bandit.NightingaleDagger)return "dagger";
  if(s.getItem() instanceof org.slavicmyths.morovoy.MorovoyStaff.Staff)return "staff";
 if(s.getItem() instanceof org.slavicmyths.artifact.VelesStaffItem)return "staff";
  if(s.is(org.slavicmyths.registry.ModItems.POOL_SPEAR.get())||s.is(org.slavicmyths.registry.ModItems.ANCIENT_SPEAR.get())||s.is(org.slavicmyths.registry.ModItems.RESTORED_SPEAR.get()))return "spear";
  for(String c:new String[]{"staff","dagger","spear","heavy","sword"})if(tagged(s,"rune_"+c))return c;
  Item i=s.getItem();if(i instanceof BowItem||i instanceof CrossbowItem)return "bow";if(i instanceof ShieldItem)return "shield";if(i instanceof AxeItem||i instanceof net.minecraft.world.item.MaceItem||i instanceof org.slavicmyths.combat.MaceItem)return "heavy";if(i instanceof TridentItem)return "spear";if(i instanceof SwordItem)return "sword";return "";
 }

    public static int capacity(ItemStack s){int end=org.slavicmyths.content.runes.end.EndRunes.endCapacity(s);if(end>=0)return end;var seaRelic=org.slavicmyths.content.weapons.marine.SeaRelicWeapons.spec(s);if(seaRelic!=null)return seaRelic.sockets;if(org.slavicmyths.content.weapons.marine.MarineWeaponRules.weapon(s))return 3;
  if(s.is(org.slavicmyths.ninemor.NineMorContent.SPEAR.get())||s.is(org.slavicmyths.ninemor.NineMorContent.AXE.get())||s.is(org.slavicmyths.ninemor.NineMorContent.SHIELD.get()))return 4;
  if(s.getItem() instanceof org.slavicmyths.posad.boss.ShackledSickleItem)return 3;
  if(s.getItem() instanceof org.slavicmyths.sisters.BossRewardWeapons.Weapon||s.getItem() instanceof org.slavicmyths.sisters.GneteyaGreatHammer)return 3;
  if(s.getItem() instanceof org.slavicmyths.content.weapons.nether.InfernalBow.Empowered)return 3;
 if(s.getItem() instanceof org.slavicmyths.morovoy.MorovoyStaff.Staff)return 3;
 if(s.getItem() instanceof org.slavicmyths.content.armor.sisters.SistersArmor.Piece)return 3;
   if(s.getItem() instanceof org.slavicmyths.content.armor.marine.MarineArmor.Piece)return 3;
  if(org.slavicmyths.content.weapons.nether.NetherWeapons.owns(s))return 2;
  if(s.getItem() instanceof org.slavicmyths.content.armor.nethersmithing.NetherArmor.Piece p)return org.slavicmyths.content.armor.nethersmithing.NetherArmorRules.sockets(p.king,p.getType());
  if(org.slavicmyths.industry.ChudTools.multi(s)||s.is(org.slavicmyths.industry.ChudTools.PICKAXE.get()))return 2;
  if(org.slavicmyths.content.armor.unique.UniqueEquipment.unique(s))return 3;
  if(armor(s)&&net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(s.getItem()).getNamespace().equals("slavicmyths")){String reward=net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(s.getItem()).getPath();if(reward.equals("trophy_marinka_cloak")||reward.equals("trophy_kartaus_mantle"))return 1;}
  if(armor(s)){var material=((ArmorItem)s.getItem()).getMaterial();return material.unwrapKey().map(key->armorCapacity(key.location())).orElse(0);}
  if(category(s).isEmpty()&&!(s.getItem() instanceof ShovelItem||s.getItem() instanceof HoeItem)||tagged(s,"no_reforging"))return 0;if(tagged(s,"rune_capacity_3")||s.getItem() instanceof org.slavicmyths.artifact.VelesStaffItem)return 3;if(tagged(s,"rune_capacity_1"))return 1;
  if(s.getItem() instanceof TieredItem item){Tier t=item.getTier();if(t==org.slavicmyths.item.ModGear.PERUNITE)return 3;if(t==Tiers.DIAMOND||t==Tiers.NETHERITE)return 2;return 1;}return 2;}

    public static int max(ItemStack s){return Math.max(capacity(s),org.slavicmyths.item.ItemState.runes(s).slots());}

    public static int armorCapacity(ResourceLocation material){return switch(material.toString()){
  case "minecraft:chainmail","minecraft:gold","minecraft:iron","minecraft:turtle","slavicmyths:gambeson","slavicmyths:plate","slavicmyths:steppe_armor"->1;
  case "minecraft:diamond","minecraft:netherite","slavicmyths:poloz_armor"->2;
  case "slavicmyths:perunite","slavicmyths:dragon","slavicmyths:snow_armor","slavicmyths:desert_armor","slavicmyths:malachite_armor","slavicmyths:rogue_armor","slavicmyths:vedun_armor"->3;
  case "slavicmyths:earth_world_armor"->4;
  default->0;
 };}

    public static boolean compatible(ItemStack equipment,String id){if(org.slavicmyths.content.runes.end.EndRuneRules.v(id))return org.slavicmyths.content.runes.end.EndRunes.supports(equipment,id);if(org.slavicmyths.marine.rewards.MarineRewardRunes.rune(id))return capacity(equipment)>0&&org.slavicmyths.marine.rewards.MarineRewardRunes.supports(equipment,id);if(TrialRunes.rune(id))return capacity(equipment)>0&&TrialRunes.supports(equipment,id);if(RitualRunes.rune(id))return capacity(equipment)>0&&RitualRunes.supports(equipment,id);if(org.slavicmyths.content.runes.sisters.SisterRunes.rune(id))return capacity(equipment)>0&&org.slavicmyths.content.runes.sisters.SisterRunes.supports(equipment,id);if(org.slavicmyths.content.runes.netherboss.NetherProgressionRunes.rune(id))return capacity(equipment)>0&&org.slavicmyths.content.runes.netherboss.NetherProgressionRunes.supports(equipment,id);if(org.slavicmyths.content.runes.marine.MarineRunes.marine(id))return capacity(equipment)>0&&org.slavicmyths.content.runes.marine.MarineRunes.supports(equipment,id);if(org.slavicmyths.content.runes.netherboss.NetherBossRunes.rune(id))return capacity(equipment)>0&&org.slavicmyths.content.runes.netherboss.NetherBossRunes.supports(equipment,id);if(id.equals("shadow_face"))return equipment.getItem() instanceof ArmorItem a&&a.getType()==ArmorItem.Type.CHESTPLATE&&capacity(equipment)>0;if(org.slavicmyths.content.runes.burningislands.MagmaRunes.rune(id))return org.slavicmyths.content.runes.burningislands.MagmaRunes.supports(equipment)&&capacity(equipment)>0;if(id.equals("ash_mantle"))return armor(equipment)&&capacity(equipment)>0;var rune=RuneDefinition.ALL.get(id);return rune!=null&&capacity(equipment)>0&&(org.slavicmyths.content.runes.tools.ToolRuneRules.tool(id)?org.slavicmyths.content.runes.tools.ToolRuneContent.supports(equipment,id):AdvancedRunes.newRune(id)?AdvancedRunes.supports(equipment,id):(org.slavicmyths.gorynych.GorynychContent.RUNES.contains(id)?org.slavicmyths.gorynych.GorynychEquipment.supports(equipment,id):id.equals("frost_resistance")?armor(equipment):(id.equals("frost")||id.equals("waning"))?Set.of("sword","dagger","spear","heavy","staff","bow","whip").contains(category(equipment)):org.slavicmyths.rewards.RewardContent.RUNES.contains(id)?org.slavicmyths.content.runes.rewards.RewardRunes.supports(equipment,id):id.equals("earth_heart_iii")?armor(equipment):org.slavicmyths.content.runes.industry.MiningRunes.mining(id)?equipment.getItem() instanceof PickaxeItem:RareRunes.rare(id)?RareRunes.supports(equipment,id):RuneBalance.modern(id)?RuneRework.supports(equipment,id):(id.equals("earth_lord_iv")?rune.categories().contains(category(equipment)):(id.equals("ominous_aura")&&armor(equipment)||rune.categories().contains(category(equipment))))));}
    private RuneEquipmentPolicy() {}
}
