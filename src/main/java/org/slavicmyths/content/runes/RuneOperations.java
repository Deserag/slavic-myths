package org.slavicmyths.content.runes;
import org.slavicmyths.content.runes.AdvancedRunes;
import org.slavicmyths.content.runes.RareRuneRuntime;
import org.slavicmyths.content.runes.RuneBalance;
import org.slavicmyths.content.runes.RuneDefinition;
import org.slavicmyths.content.runes.RuneRework;
import org.slavicmyths.content.runes.RuneRuntime;
import org.slavicmyths.rpg.PathData;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.resources.ResourceLocation;
import org.slavicmyths.registry.ModItems;
import org.slavicmyths.progression.Knowledge;
import static org.slavicmyths.content.runes.Runes.armor;
import static org.slavicmyths.content.runes.Runes.blocker;
import static org.slavicmyths.content.runes.Runes.capacity;
import static org.slavicmyths.content.runes.Runes.category;
import static org.slavicmyths.content.runes.Runes.compatible;
import static org.slavicmyths.content.runes.Runes.cost;
import static org.slavicmyths.content.runes.Runes.extra;
import static org.slavicmyths.content.runes.Runes.forgeCount;
import static org.slavicmyths.content.runes.Runes.forgeMaterial;
import static org.slavicmyths.content.runes.Runes.installationBlocker;
import static org.slavicmyths.content.runes.Runes.installationReason;
import static org.slavicmyths.content.runes.Runes.inventoryCount;
import static org.slavicmyths.content.runes.Runes.itemId;
import static org.slavicmyths.content.runes.Runes.list;
import static org.slavicmyths.content.runes.Runes.max;
import static org.slavicmyths.content.runes.Runes.operation;
import static org.slavicmyths.content.runes.Runes.operationCost;
import static org.slavicmyths.content.runes.Runes.preview;
import static org.slavicmyths.content.runes.Runes.rune;
import static org.slavicmyths.content.runes.Runes.slots;
import static org.slavicmyths.content.runes.Runes.write;

/** Existing rune Operations behavior, isolated behind the stable Runes facade. */
final class RuneOperations {
    public static net.minecraft.network.chat.Component installationBlocker(ItemStack equipment,ItemStack material){
  String id=rune(material);boolean legacy=material.getOrDefault(org.slavicmyths.item.ItemState.LEGACY_RUNE_SPECIALS.get(),List.of()).contains(id);String reason=installationReason(equipment.getCount(),max(equipment),slots(equipment),list(equipment),id,compatible(equipment,id)||legacy&&(id.equals("heat")||id.equals("wind"))&&RuneDefinition.ALL.get(id).categories().contains(category(equipment)));
  return reason.isEmpty()?null:reason.equals("incompatible_rune")&&RuneBalance.modern(id)?net.minecraft.network.chat.Component.translatable("rune2.slavicmyths.incompatible",RuneRework.compatibility(id)):text(reason);
 }

    public static int cost(net.minecraft.world.entity.player.Player p,int base){return p.isCreative()?0:PathData.data(p).getCompound("Skills").getInt("rune_knowledge")>0?Math.max(1,(int)Math.ceil(base*.85)):base;}

    public static Item forgeMaterial(ItemStack weapon){if(weapon.getItem() instanceof org.slavicmyths.morovoy.MorovoyStaff.Staff&&slots(weapon)==2)return net.minecraft.core.registries.BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("slavicmyths","roasted_runnik"));if(weapon.getItem() instanceof org.slavicmyths.content.armor.sisters.SistersArmor.Piece&&slots(weapon)==2)return net.minecraft.core.registries.BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("slavicmyths","roasted_runnik"));if(weapon.getItem() instanceof org.slavicmyths.content.weapons.nether.InfernalBow.Empowered&&slots(weapon)==2)return net.minecraft.core.registries.BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("slavicmyths","roasted_runnik"));return slots(weapon)==0?Items.IRON_INGOT:slots(weapon)==1?ModItems.SILVER_INGOT.get():ModItems.PERUNITE.get();}

    public static int forgeCount(ItemStack weapon){return slots(weapon)==1?2:3;}

    public static Item extra(ItemStack weapon){if(weapon.getItem() instanceof org.slavicmyths.morovoy.MorovoyStaff.Staff&&slots(weapon)==2)return org.slavicmyths.sisters.SistersContent.NETHER_SOUL_IV.get();if(weapon.getItem() instanceof org.slavicmyths.content.armor.sisters.SistersArmor.Piece&&slots(weapon)==2)return org.slavicmyths.sisters.SistersContent.NETHER_SOUL_IV.get();if(weapon.getItem() instanceof org.slavicmyths.content.weapons.nether.InfernalBow.Empowered&&slots(weapon)==2)return org.slavicmyths.sisters.SistersContent.NETHER_SOUL_IV.get();return slots(weapon)==0?null:slots(weapon)==1?ModItems.ANCIENT_SIGN.get():ModItems.OVINNIK_CLAW.get();}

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
  else if(action==1){String added=rune(material);material.shrink(1);if(org.slavicmyths.rewards.RewardContent.RUNES.contains(added))org.slavicmyths.rewards.RewardEvents.fx(p,"rune_anvil_socket");Knowledge.award(p,"rune_installed");}
  if(action>=2){String removed=list(weapon).get(action-2);ItemStack returned=new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("slavicmyths",itemId(removed))));returned.set(org.slavicmyths.item.ItemState.LEGACY_RUNE_SPECIALS.get(),org.slavicmyths.item.ItemState.legacyRuneSpecials(weapon).contains(removed)&&list(weapon).subList(0,action-2).stream().noneMatch(removed::equals)?List.of(removed):List.of());if(!p.getInventory().add(returned))p.drop(returned,false);}
  write(weapon,slots(result),list(result));weapon.set(org.slavicmyths.item.ItemState.LEGACY_RUNE_SPECIALS.get(),org.slavicmyths.item.ItemState.legacyRuneSpecials(result));if(list(result).size()==3)Knowledge.award(p,"three_signs");inv.setChanged();AdvancedRunes.reset(p);RuneRuntime.refresh(p);RareRuneRuntime.refresh(p);org.slavicmyths.content.runes.earth.EarthRune.refresh(p);PathData.message(p,"operation_done");
 }
    private RuneOperations() {}
}
