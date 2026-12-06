package org.slavicmyths.content.runes;
import org.slavicmyths.content.runes.AdvancedRunes;
import org.slavicmyths.content.runes.RareRuneRuntime;
import org.slavicmyths.content.runes.RareRunes;
import org.slavicmyths.content.runes.RitualRunes;
import org.slavicmyths.content.runes.RuneBalance;
import org.slavicmyths.content.runes.RuneDefinition;
import org.slavicmyths.content.runes.RuneRework;
import org.slavicmyths.content.runes.RuneRuntime;
import org.slavicmyths.content.runes.TrialRunes;
import org.slavicmyths.rpg.*;
import java.util.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.item.*;
import net.minecraft.nbt.*;
import net.minecraft.tags.ItemTags;
import net.minecraft.resources.ResourceLocation;
import org.slavicmyths.registry.ModItems;
import org.slavicmyths.progression.Knowledge;
public final class Runes {
 public static final String[] IDS={"thunder","heat","forest","midday","shadow","protection","life","wind","strength","speed","resilience","crushing","blood","fortitude","floating_weapon","flight","rare_protection","death","berserker","sacrifice","mining_1","mining_2","fortune_1","ominous_aura","earth_heart_iii","stomp","dispelling","pursuit","suppression","battle_line","earth_lord_iv","frost_resistance","frost","waning","mor_breath","dragon_flame","storm_strike","counterstrike_iii","hunter_iii","last_stand_iii","depths_iii","veles_oath_iv","unbreakable_iv","perun_rage_iv","forest_spirit_iv","mastery_iv","miner_iii","excavator_iii","farmer_iii","lumberjack_iii","miner_iv","excavator_iv","farmer_iv","lumberjack_iv","ash_mantle","magma_1","magma_2","shadow_face","morova_lingering","trizna_ember_ward","tremor_iii","tide","abyss","storm","navya_roots","unpaid_debt","beast_hunger","crushing_pressure","icy_fever","fiery_retribution","silence","fracture","deadly_harvest","cursed_gaze","eternal_flame","elemental_union","unyielding","trial_health","trial_guard","trial_might","trial_recovery","trial_tempering","trial_vitality","trial_blood","trial_fire","trial_ice","trial_toxin","trial_mor","trial_focus","trial_laceration","trial_frostbite","trial_poison","trial_stagger","trial_thunder","trial_ignition","trial_mastery","trial_fortress","trial_steel","trial_echo","trial_titan","trial_bastion","trial_elements","trial_time","trial_doom","trial_immortal"};
 private static final java.util.Map<String,net.minecraft.tags.TagKey<Item>> TAGS=new java.util.HashMap<>();
 static {for(String key:new String[]{"rune_staff","rune_sword","rune_dagger","rune_spear","rune_heavy","rune_capacity_1","rune_capacity_3","no_reforging"})TAGS.put(key,ItemTags.create(ResourceLocation.fromNamespaceAndPath("slavicmyths",key)));}
 public static boolean tagged(ItemStack s,String tag){return s.is(TAGS.get(tag));}
 public static void init(){}
 public static String itemId(String rune){return rune.equals("waning")?"rune_of_waning":rune.equals("frost")?"frost_rune":rune.equals("frost_resistance")?"frost_resistance_rune":org.slavicmyths.content.runes.industry.MiningRunes.mining(rune)?org.slavicmyths.content.runes.industry.MiningRunes.itemId(rune):"rune_"+rune;}
 public static boolean heavy(ItemStack s){return tagged(s,"rune_heavy")||s.getItem() instanceof AxeItem;}
 public static boolean armor(ItemStack s){return s.getItem() instanceof ArmorItem a&&a.getType()!=ArmorItem.Type.BODY;}
 public static String category(ItemStack s){
  if(s.is(org.slavicmyths.marine.MarineWeapons.ANCHOR.get()))return "heavy";
  if(s.is(org.slavicmyths.marine.MarineWeapons.STAFF.get()))return "staff";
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
 public static int capacity(ItemStack s){if(org.slavicmyths.marine.MarineWeaponRules.weapon(s))return 3;
  if(s.is(org.slavicmyths.ninemor.NineMorContent.SPEAR.get())||s.is(org.slavicmyths.ninemor.NineMorContent.AXE.get())||s.is(org.slavicmyths.ninemor.NineMorContent.SHIELD.get()))return 4;
  if(s.getItem() instanceof org.slavicmyths.posad.boss.ShackledSickleItem)return 3;
  if(s.getItem() instanceof org.slavicmyths.sisters.BossRewardWeapons.Weapon||s.getItem() instanceof org.slavicmyths.sisters.GneteyaGreatHammer)return 3;
  if(s.getItem() instanceof org.slavicmyths.nethersmithing.InfernalBow.Empowered)return 3;
 if(s.getItem() instanceof org.slavicmyths.morovoy.MorovoyStaff.Staff)return 3;
 if(s.getItem() instanceof org.slavicmyths.content.armor.sisters.SistersArmor.Piece)return 3;
   if(s.getItem() instanceof org.slavicmyths.content.armor.marine.MarineArmor.Piece)return 3;
  if(org.slavicmyths.nethersmithing.NetherWeapons.owns(s))return 2;
  if(s.getItem() instanceof org.slavicmyths.content.armor.nethersmithing.NetherArmor.Piece p)return org.slavicmyths.content.armor.nethersmithing.NetherArmorRules.sockets(p.king,p.getType());
  if(org.slavicmyths.industry.ChudTools.multi(s)||s.is(org.slavicmyths.industry.ChudTools.PICKAXE.get()))return 2;
  if(org.slavicmyths.content.armor.unique.UniqueEquipment.unique(s))return 3;
  if(armor(s)&&net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(s.getItem()).getNamespace().equals("slavicmyths")){String reward=net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(s.getItem()).getPath();if(reward.equals("trophy_marinka_cloak")||reward.equals("trophy_kartaus_mantle"))return 1;}
  if(armor(s)){var material=((ArmorItem)s.getItem()).getMaterial();return material.unwrapKey().map(key->armorCapacity(key.location())).orElse(0);}
  if(category(s).isEmpty()&&!(s.getItem() instanceof ShovelItem||s.getItem() instanceof HoeItem)||tagged(s,"no_reforging"))return 0;if(tagged(s,"rune_capacity_3")||s.getItem() instanceof org.slavicmyths.artifact.VelesStaffItem)return 3;if(tagged(s,"rune_capacity_1"))return 1;
  if(s.getItem() instanceof TieredItem item){Tier t=item.getTier();if(t==org.slavicmyths.item.ModGear.PERUNITE)return 3;if(t==Tiers.DIAMOND||t==Tiers.NETHERITE)return 2;return 1;}return 2;}
 /** Nominal capacity is centralized; previously earned sockets are grandfathered, never erased. */
 public static int max(ItemStack s){return Math.max(capacity(s),org.slavicmyths.item.ItemState.runes(s).slots());}
 /** Explicit material progression; unknown/decorative materials never gain sockets implicitly. */
 public static int armorCapacity(ResourceLocation material){return switch(material.toString()){
  case "minecraft:chainmail","minecraft:gold","minecraft:iron","minecraft:turtle","slavicmyths:gambeson","slavicmyths:plate","slavicmyths:steppe_armor"->1;
  case "minecraft:diamond","minecraft:netherite","slavicmyths:poloz_armor"->2;
  case "slavicmyths:perunite","slavicmyths:dragon","slavicmyths:snow_armor","slavicmyths:desert_armor","slavicmyths:malachite_armor","slavicmyths:rogue_armor","slavicmyths:vedun_armor"->3;
  case "slavicmyths:earth_world_armor"->4;
  default->0;
 };}
 public static boolean compatible(ItemStack equipment,String id){if(TrialRunes.rune(id))return capacity(equipment)>0&&TrialRunes.supports(equipment,id);if(RitualRunes.rune(id))return capacity(equipment)>0&&RitualRunes.supports(equipment,id);if(org.slavicmyths.content.runes.sisters.SisterRunes.rune(id))return capacity(equipment)>0&&org.slavicmyths.content.runes.sisters.SisterRunes.supports(equipment,id);if(org.slavicmyths.content.runes.netherboss.NetherProgressionRunes.rune(id))return capacity(equipment)>0&&org.slavicmyths.content.runes.netherboss.NetherProgressionRunes.supports(equipment,id);if(org.slavicmyths.content.runes.marine.MarineRunes.marine(id))return capacity(equipment)>0&&org.slavicmyths.content.runes.marine.MarineRunes.supports(equipment,id);if(org.slavicmyths.content.runes.netherboss.NetherBossRunes.rune(id))return capacity(equipment)>0&&org.slavicmyths.content.runes.netherboss.NetherBossRunes.supports(equipment,id);if(id.equals("shadow_face"))return equipment.getItem() instanceof ArmorItem a&&a.getType()==ArmorItem.Type.CHESTPLATE&&capacity(equipment)>0;if(org.slavicmyths.content.runes.burningislands.MagmaRunes.rune(id))return org.slavicmyths.content.runes.burningislands.MagmaRunes.supports(equipment)&&capacity(equipment)>0;if(id.equals("ash_mantle"))return armor(equipment)&&capacity(equipment)>0;var rune=RuneDefinition.ALL.get(id);return rune!=null&&capacity(equipment)>0&&(org.slavicmyths.content.runes.tools.ToolRuneRules.tool(id)?org.slavicmyths.content.runes.tools.ToolRuneContent.supports(equipment,id):AdvancedRunes.newRune(id)?AdvancedRunes.supports(equipment,id):(org.slavicmyths.gorynych.GorynychContent.RUNES.contains(id)?org.slavicmyths.gorynych.GorynychEquipment.supports(equipment,id):id.equals("frost_resistance")?armor(equipment):(id.equals("frost")||id.equals("waning"))?Set.of("sword","dagger","spear","heavy","staff","bow","whip").contains(category(equipment)):org.slavicmyths.rewards.RewardContent.RUNES.contains(id)?org.slavicmyths.content.runes.rewards.RewardRunes.supports(equipment,id):id.equals("earth_heart_iii")?armor(equipment):org.slavicmyths.content.runes.industry.MiningRunes.mining(id)?equipment.getItem() instanceof PickaxeItem:RareRunes.rare(id)?RareRunes.supports(equipment,id):RuneBalance.modern(id)?RuneRework.supports(equipment,id):(id.equals("earth_lord_iv")?rune.categories().contains(category(equipment)):(id.equals("ominous_aura")&&armor(equipment)||rune.categories().contains(category(equipment))))));}
 /** Equipment-only validation shared by preview and the authoritative operation. */
 public static net.minecraft.network.chat.Component installationBlocker(ItemStack equipment,ItemStack material){
  String id=rune(material);boolean legacy=material.getOrDefault(org.slavicmyths.item.ItemState.LEGACY_RUNE_SPECIALS.get(),List.of()).contains(id);String reason=installationReason(equipment.getCount(),max(equipment),slots(equipment),list(equipment),id,compatible(equipment,id)||legacy&&(id.equals("heat")||id.equals("wind"))&&RuneDefinition.ALL.get(id).categories().contains(category(equipment)));
  return reason.isEmpty()?null:reason.equals("incompatible_rune")&&RuneBalance.modern(id)?net.minecraft.network.chat.Component.translatable("rune2.slavicmyths.incompatible",RuneRework.compatibility(id)):text(reason);
 }
 /** Pure admission rule, also checkable without a loader or a world. */
 public static String installationReason(int count,int capacity,int sockets,List<String> installed,String id,boolean compatible){
  if(count!=1||capacity<=0)return "unsupported";
  if(!Arrays.asList(IDS).contains(id))return "need_rune";if(!compatible)return "incompatible_rune";
  if(org.slavicmyths.content.runes.tools.ToolRuneRules.conflict(installed,id))return "tool_family_occupied";
  if(AdvancedRunes.iv(id)&&installed.stream().anyMatch(AdvancedRunes::iv))return "iv_occupied";
  if(org.slavicmyths.content.runes.burningislands.MagmaRunes.conflict(installed,id))return "duplicate_rune";
  if(installed.contains(id)&&!RuneBalance.modern(id))return "duplicate_rune";
  return installed.size()>=Math.max(0,Math.min(sockets,capacity))?"socket_full":"";
 }
 public static int slots(ItemStack s){return Math.max(0,Math.min(max(s),org.slavicmyths.item.ItemState.runes(s).slots()));}
 public static List<String> list(ItemStack s){List<String> out=new ArrayList<>();for(String id:org.slavicmyths.item.ItemState.runes(s).runes())if(out.size()<slots(s)&&Arrays.asList(IDS).contains(id))out.add(id);return out;}
 public static boolean has(ItemStack s,String rune){return list(s).contains(rune);}
 public static int occupied(ItemStack s){return list(s).size();}
 public static void write(ItemStack s,int slots,List<String> runes){org.slavicmyths.item.ItemState.runes(s,slots,runes);}
 public static int cost(net.minecraft.world.entity.player.Player p,int base){return p.isCreative()?0:PathData.data(p).getCompound("Skills").getInt("rune_knowledge")>0?Math.max(1,(int)Math.ceil(base*.85)):base;}
 public static String rune(ItemStack stack){var key=net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem());if(!key.getNamespace().equals("slavicmyths"))return "";for(String id:org.slavicmyths.content.runes.industry.MiningRunes.IDS)if(key.getPath().equals(org.slavicmyths.content.runes.industry.MiningRunes.itemId(id)))return id;if(key.getPath().equals("frost_resistance_rune"))return "frost_resistance";if(key.getPath().equals("frost_rune"))return "frost";if(key.getPath().equals("rune_of_waning"))return "waning";String id=key.getPath().startsWith("rune_")?key.getPath().substring(5):"";return Arrays.asList(IDS).contains(id)?id:"";}
 public static Item forgeMaterial(ItemStack weapon){if(weapon.getItem() instanceof org.slavicmyths.morovoy.MorovoyStaff.Staff&&slots(weapon)==2)return net.minecraft.core.registries.BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("slavicmyths","roasted_runnik"));if(weapon.getItem() instanceof org.slavicmyths.content.armor.sisters.SistersArmor.Piece&&slots(weapon)==2)return net.minecraft.core.registries.BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("slavicmyths","roasted_runnik"));if(weapon.getItem() instanceof org.slavicmyths.nethersmithing.InfernalBow.Empowered&&slots(weapon)==2)return net.minecraft.core.registries.BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("slavicmyths","roasted_runnik"));return slots(weapon)==0?Items.IRON_INGOT:slots(weapon)==1?ModItems.SILVER_INGOT.get():ModItems.PERUNITE.get();}
 public static int forgeCount(ItemStack weapon){return slots(weapon)==1?2:3;}
 public static Item extra(ItemStack weapon){if(weapon.getItem() instanceof org.slavicmyths.morovoy.MorovoyStaff.Staff&&slots(weapon)==2)return org.slavicmyths.sisters.SistersContent.NETHER_SOUL_IV.get();if(weapon.getItem() instanceof org.slavicmyths.content.armor.sisters.SistersArmor.Piece&&slots(weapon)==2)return org.slavicmyths.sisters.SistersContent.NETHER_SOUL_IV.get();if(weapon.getItem() instanceof org.slavicmyths.nethersmithing.InfernalBow.Empowered&&slots(weapon)==2)return org.slavicmyths.sisters.SistersContent.NETHER_SOUL_IV.get();return slots(weapon)==0?null:slots(weapon)==1?ModItems.ANCIENT_SIGN.get():ModItems.OVINNIK_CLAW.get();}
 public static int inventoryCount(net.minecraft.world.entity.player.Player p,Item item){int n=0;for(int i=0;i<p.getInventory().getContainerSize();i++)if(p.getInventory().getItem(i).is(item))n+=p.getInventory().getItem(i).getCount();return n;}
 public static int operationCost(net.minecraft.world.entity.player.Player p,ItemStack weapon,int action){return cost(p,action==0?new int[]{6,15,28}[Math.min(2,slots(weapon))]:action==1?7:2);}
 public static net.minecraft.network.chat.Component blocker(net.minecraft.world.entity.player.Player p,Container inv,int action){
  ItemStack weapon=inv.getItem(0),material=inv.getItem(1);int sockets=slots(weapon);var installed=list(weapon);
  if(weapon.getCount()!=1||max(weapon)==0)return text("unsupported");
  if(action==0){if(sockets>=max(weapon))return text("capacity");if(!material.is(forgeMaterial(weapon))||material.getCount()<forgeCount(weapon))return text("missing_material",forgeMaterial(weapon).getDescription(),forgeCount(weapon));if(extra(weapon)!=null&&inventoryCount(p,extra(weapon))<1)return text("missing_material",extra(weapon).getDescription(),1);}
  else if(action==1){var reason=installationBlocker(weapon,material);if(reason!=null)return reason;}
  else if(action<2||action>5||action-2>=installed.size())return text("no_rune");
  int xp=operationCost(p,weapon,action);if(!p.isCreative()&&p.experienceLevel<xp)return text("need_xp",xp);return null;
 }
 private static net.minecraft.network.chat.Component text(String key,Object... args){return net.minecraft.network.chat.Component.translatable("rpg.slavicmyths."+key,args);}
 /** A copy for presentation only. Never inserted into a menu slot or player inventory. */
 public static ItemStack preview(Container inv,int action){ItemStack result=inv.getItem(0).copy();if(result.getCount()!=1||max(result)==0)return ItemStack.EMPTY;int sockets=slots(result);var installed=list(result);
  if(action==0){if(sockets>=max(result))return ItemStack.EMPTY;sockets++;}
  else if(action==1){if(installationBlocker(result,inv.getItem(1))!=null)return ItemStack.EMPTY;String added=rune(inv.getItem(1));installed.add(added);if(inv.getItem(1).getOrDefault(org.slavicmyths.item.ItemState.LEGACY_RUNE_SPECIALS.get(),List.of()).contains(added)){var provenance=new ArrayList<>(org.slavicmyths.item.ItemState.legacyRuneSpecials(result));if(!provenance.contains(added))provenance.add(added);result.set(org.slavicmyths.item.ItemState.LEGACY_RUNE_SPECIALS.get(),List.copyOf(provenance));}}
  else {int i=action-2;if(action>5||i<0||i>=installed.size())return ItemStack.EMPTY;String removed=installed.get(i);boolean first=installed.subList(0,i).stream().noneMatch(removed::equals);if(first&&org.slavicmyths.item.ItemState.legacyRuneSpecials(result).contains(removed))result.set(org.slavicmyths.item.ItemState.LEGACY_RUNE_SPECIALS.get(),org.slavicmyths.item.ItemState.legacyRuneSpecials(result).stream().filter(id->!id.equals(removed)).toList());installed.remove(i);}
  write(result,sockets,installed);return result;
 }
 public static void operation(ServerPlayer p,Container inv,int action){
  var reason=blocker(p,inv,action);if(reason!=null){p.displayClientMessage(reason,true);return;}
  ItemStack weapon=inv.getItem(0),material=inv.getItem(1),result=preview(inv,action);if(result.isEmpty()||!PathData.pay(p,operationCost(p,weapon,action)))return;
  if(action==0){Item extra=extra(weapon);material.shrink(forgeCount(weapon));if(extra!=null){for(int i=0;i<p.getInventory().getContainerSize();i++){ItemStack stack=p.getInventory().getItem(i);if(stack.is(extra)){stack.shrink(1);p.getInventory().setChanged();break;}}}if(slots(result)>=2)Knowledge.award(p,"reforged");}
  else if(action==1){material.shrink(1);if(org.slavicmyths.rewards.RewardContent.RUNES.contains(rune(inv.getItem(1))))org.slavicmyths.rewards.RewardEvents.fx(p,"rune_anvil_socket");Knowledge.award(p,"rune_installed");}
  if(action>=2){String removed=list(weapon).get(action-2);ItemStack returned=new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("slavicmyths",itemId(removed))));returned.set(org.slavicmyths.item.ItemState.LEGACY_RUNE_SPECIALS.get(),org.slavicmyths.item.ItemState.legacyRuneSpecials(weapon).contains(removed)&&list(weapon).subList(0,action-2).stream().noneMatch(removed::equals)?List.of(removed):List.of());if(!p.getInventory().add(returned))p.drop(returned,false);}
  write(weapon,slots(result),list(result));weapon.set(org.slavicmyths.item.ItemState.LEGACY_RUNE_SPECIALS.get(),org.slavicmyths.item.ItemState.legacyRuneSpecials(result));if(list(result).size()==3)Knowledge.award(p,"three_signs");inv.setChanged();AdvancedRunes.reset(p);RuneRuntime.refresh(p);RareRuneRuntime.refresh(p);org.slavicmyths.content.runes.earth.EarthRune.refresh(p);PathData.message(p,"operation_done");
 }
 private Runes(){}
}
