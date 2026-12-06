package org.slavicmyths.content.runes;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.world.item.ItemStack;
import static org.slavicmyths.content.runes.Runes.IDS;
import static org.slavicmyths.content.runes.Runes.has;
import static org.slavicmyths.content.runes.Runes.itemId;
import static org.slavicmyths.content.runes.Runes.list;
import static org.slavicmyths.content.runes.Runes.max;
import static org.slavicmyths.content.runes.Runes.occupied;
import static org.slavicmyths.content.runes.Runes.rune;
import static org.slavicmyths.content.runes.Runes.slots;
import static org.slavicmyths.content.runes.Runes.write;

/** Existing rune SocketState behavior, isolated behind the stable Runes facade. */
final class RuneSocketState {
    public static int slots(ItemStack s){return Math.max(0,Math.min(max(s),org.slavicmyths.item.ItemState.runes(s).slots()));}

    public static List<String> list(ItemStack s){List<String> out=new ArrayList<>();for(String id:org.slavicmyths.item.ItemState.runes(s).runes())if(out.size()<slots(s)&&Arrays.asList(IDS).contains(id))out.add(id);return out;}

    public static boolean has(ItemStack s,String rune){return list(s).contains(rune);}

    public static int occupied(ItemStack s){return list(s).size();}

    public static void write(ItemStack s,int slots,List<String> runes){org.slavicmyths.item.ItemState.runes(s,slots,runes);}

    public static String rune(ItemStack stack){var key=net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem());if(!key.getNamespace().equals("slavicmyths"))return "";for(String id:org.slavicmyths.content.runes.industry.MiningRunes.IDS)if(key.getPath().equals(org.slavicmyths.content.runes.industry.MiningRunes.itemId(id)))return id;if(key.getPath().equals("frost_resistance_rune"))return "frost_resistance";if(key.getPath().equals("frost_rune"))return "frost";if(key.getPath().equals("rune_of_waning"))return "waning";String id=key.getPath().startsWith("rune_")?key.getPath().substring(5):"";return Arrays.asList(IDS).contains(id)?id:"";}
    private RuneSocketState() {}
}
