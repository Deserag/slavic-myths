package org.slavicmyths.content.runes.industry;
import org.slavicmyths.content.runes.RuneDefinition;
import org.slavicmyths.industry.*;
import java.util.*;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.*;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.registry.ModItems;
import org.slavicmyths.rpg.*;
public final class MiningRunes {
    public static final Set<String> IDS=org.slavicmyths.content.runes.RuneFamilyDefinitions.MININGRUNES_IDS;
    public static final Map<String,DeferredHolder<Item,Item>> ITEMS=new LinkedHashMap<>();
    static {for(String id:MiningRuneDefinitions.REGISTRATION_IDS){String item=itemId(id);ITEMS.put(id,ModItems.ITEMS.register(item,()->new IndustryItem(new Item.Properties(),item)));}}
    public static void init(){for(String id:IDS)RuneDefinition.ALL.put(id,new RuneDefinition(id,Map.of(),MiningRuneDefinitions.CATEGORIES));}
    public static boolean mining(String id){return IDS.contains(id);}
    public static String itemId(String id){return MiningRuneDefinitions.itemId(id);}
    public static Component name(String id){return Component.translatable("item.slavicmyths."+itemId(id));}
    public static List<Component> tooltip(String id){return List.of(Component.translatable("rune_foundation.slavicmyths.tier",MiningRuneDefinitions.tierLabel(id)),Component.translatable("industry.slavicmyths.hint."+itemId(id)),Component.translatable("industry.slavicmyths.miner_sells_runes"));}
    public static double speed(List<String> runes,boolean ring){return IndustryRules.speed(runes,ring);}
    public static int fortune(int level,boolean rune,boolean silk){return IndustryRules.fortune(level,rune,silk);}
    private MiningRunes(){}
}
