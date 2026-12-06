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
 public static final String[] IDS=RuneKey.IDS.toArray(String[]::new);

 public static boolean tagged(ItemStack s,String tag){return RuneEquipmentPolicy.tagged(s, tag);}
 public static void init(){}
 public static String itemId(String rune){return rune.equals("waning")?"rune_of_waning":rune.equals("frost")?"frost_rune":rune.equals("frost_resistance")?"frost_resistance_rune":org.slavicmyths.content.runes.industry.MiningRunes.mining(rune)?org.slavicmyths.content.runes.industry.MiningRunes.itemId(rune):"rune_"+rune;}
 public static boolean heavy(ItemStack s){return RuneEquipmentPolicy.heavy(s);}
 public static boolean armor(ItemStack s){return RuneEquipmentPolicy.armor(s);}
 public static String category(ItemStack s){return RuneEquipmentPolicy.category(s);}
 public static int capacity(ItemStack s){return RuneEquipmentPolicy.capacity(s);}
 /** Nominal capacity is centralized; previously earned sockets are grandfathered, never erased. */
 public static int max(ItemStack s){return RuneEquipmentPolicy.max(s);}
 /** Explicit material progression; unknown/decorative materials never gain sockets implicitly. */
 public static int armorCapacity(ResourceLocation material){return RuneEquipmentPolicy.armorCapacity(material);}
 public static boolean compatible(ItemStack equipment,String id){return RuneEquipmentPolicy.compatible(equipment, id);}
 /** Equipment-only validation shared by preview and the authoritative operation. */
 public static net.minecraft.network.chat.Component installationBlocker(ItemStack equipment,ItemStack material){return RuneOperations.installationBlocker(equipment, material);}
 /** Pure admission rule, also checkable without a loader or a world. */
 public static String installationReason(int count,int capacity,int sockets,List<String> installed,String id,boolean compatible){return RuneSocketRules.installationReason(count, capacity, sockets, installed, id, compatible, IDS);}
 public static int slots(ItemStack s){return RuneSocketState.slots(s);}
 public static List<String> list(ItemStack s){return RuneSocketState.list(s);}
 public static boolean has(ItemStack s,String rune){return RuneSocketState.has(s, rune);}
 public static int occupied(ItemStack s){return RuneSocketState.occupied(s);}
 public static void write(ItemStack s,int slots,List<String> runes){RuneSocketState.write(s, slots, runes);}
 public static int cost(net.minecraft.world.entity.player.Player p,int base){return RuneOperations.cost(p, base);}
 public static String rune(ItemStack stack){return RuneSocketState.rune(stack);}
 public static Item forgeMaterial(ItemStack weapon){return RuneOperations.forgeMaterial(weapon);}
 public static int forgeCount(ItemStack weapon){return RuneOperations.forgeCount(weapon);}
 public static Item extra(ItemStack weapon){return RuneOperations.extra(weapon);}
 public static int inventoryCount(net.minecraft.world.entity.player.Player p,Item item){return RuneOperations.inventoryCount(p, item);}
 public static int operationCost(net.minecraft.world.entity.player.Player p,ItemStack weapon,int action){return RuneOperations.operationCost(p, weapon, action);}
 public static net.minecraft.network.chat.Component blocker(net.minecraft.world.entity.player.Player p,Container inv,int action){return RuneOperations.blocker(p, inv, action);}

 /** A copy for presentation only. Never inserted into a menu slot or player inventory. */
 public static ItemStack preview(Container inv,int action){return RuneOperations.preview(inv, action);}
 public static void operation(ServerPlayer p,Container inv,int action){RuneOperations.operation(p, inv, action);}
 private Runes(){}
}
