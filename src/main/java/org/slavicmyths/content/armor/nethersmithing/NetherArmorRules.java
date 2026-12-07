package org.slavicmyths.content.armor.nethersmithing;
import org.slavicmyths.content.armor.ArmorDefinitions;
import org.slavicmyths.nethersmithing.*;
import java.util.*;import net.minecraft.world.item.ArmorItem;
/** Owner HP/rune rules; first-set protection/durability and jump remain documented engineering baselines. */
public final class NetherArmorRules {
 public static final List<String> IDS=java.util.stream.Stream.concat(ArmorDefinitions.ZHARA.pieces().stream(),ArmorDefinitions.KING.pieces().stream()).map(ArmorDefinitions.Piece::itemId).toList();
 public static String id(boolean king,ArmorItem.Type type){return switch(type){case HELMET->king?IDS.get(4):IDS.get(0);case CHESTPLATE->king?IDS.get(5):IDS.get(1);case LEGGINGS->king?IDS.get(6):IDS.get(2);case BOOTS->king?IDS.get(7):IDS.get(3);default->throw new IllegalArgumentException("Not a player armor slot");};}
 public static int sockets(boolean king,ArmorItem.Type type){return king||type==ArmorItem.Type.CHESTPLATE||type==ArmorItem.Type.LEGGINGS?3:2;}
 public static double hp(boolean king,ArmorItem.Type type){return switch(type){case HELMET->(king?ArmorDefinitions.KING:ArmorDefinitions.ZHARA).piece(0).health();case CHESTPLATE->(king?ArmorDefinitions.KING:ArmorDefinitions.ZHARA).piece(1).health();case LEGGINGS->(king?ArmorDefinitions.KING:ArmorDefinitions.ZHARA).piece(2).health();case BOOTS->(king?ArmorDefinitions.KING:ArmorDefinitions.ZHARA).piece(3).health();default->0;};}
 public static int durability(boolean king,ArmorItem.Type type){return switch(type){case HELMET->(king?ArmorDefinitions.KING:ArmorDefinitions.ZHARA).piece(0).durability();case CHESTPLATE->(king?ArmorDefinitions.KING:ArmorDefinitions.ZHARA).piece(1).durability();case LEGGINGS->(king?ArmorDefinitions.KING:ArmorDefinitions.ZHARA).piece(2).durability();case BOOTS->(king?ArmorDefinitions.KING:ArmorDefinitions.ZHARA).piece(3).durability();default->0;};}
 public static double speed(boolean leggings,boolean full){return leggings?.15+(full?.05:0):0;}
 private NetherArmorRules(){}
}
