package org.slavicmyths.content.runes;
import org.slavicmyths.content.runes.AdvancedRuneRules;
import org.slavicmyths.content.runes.AdvancedRunes;
import org.slavicmyths.content.runes.RareRunes;
import org.slavicmyths.content.runes.RitualRunes;
import org.slavicmyths.content.runes.RuneBalance;
import org.slavicmyths.content.runes.RuneDefinition;
import org.slavicmyths.content.runes.RuneRuntime;
import org.slavicmyths.content.runes.Runes;
import org.slavicmyths.content.runes.TrialRunes;
import org.slavicmyths.rpg.*;

import java.util.*;
import net.minecraft.network.chat.Component;
import net.minecraft.ChatFormatting;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.*;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.registry.ModItems;

/** Canonical extension of existing Runes, not another installed-rune component. */
public final class RuneRework {
    public static final TagKey<Item> MELEE=ItemTags.create(ResourceLocation.fromNamespaceAndPath("slavicmyths","rune_melee_weapons"));
    public static final TagKey<Item> HEAVY=ItemTags.create(ResourceLocation.fromNamespaceAndPath("slavicmyths","rune_heavy"));
    public static final Map<String,DeferredHolder<Item,Item>> NEW_ITEMS=new LinkedHashMap<>();
    static {for(String id:AdvancedRuneRules.IDS)NEW_ITEMS.put(id,ModItems.ITEMS.register("rune_"+id,()->new Item(new Item.Properties().rarity(id.endsWith("_iv")?Rarity.EPIC:Rarity.RARE))));}
    static {for(var d:RuneBalance.DEFINITIONS)if(!Set.of("heat","wind").contains(d.id()))NEW_ITEMS.put(d.id(),ModItems.ITEMS.register("rune_"+d.id(),()->new Item(new Item.Properties())));}
    static {for(String id:org.slavicmyths.content.runes.tools.ToolRuneRules.IDS)NEW_ITEMS.put(id,ModItems.ITEMS.register("rune_"+id,()->new Item(new Item.Properties().rarity(id.endsWith("_iv")?Rarity.EPIC:Rarity.RARE))));}
    public static void init(){}
    public static boolean boots(ItemStack s){return s.getItem() instanceof ArmorItem a&&a.getType()==ArmorItem.Type.BOOTS;}
    public static boolean melee(ItemStack s){
        if(s.isEmpty()||s.getItem() instanceof BowItem||s.getItem() instanceof CrossbowItem
                ||s.getItem() instanceof ShieldItem||s.getItem() instanceof ArmorItem)return false;
        return s.is(MELEE)||RuneFamilyDefinitions.RITUALRUNES_MELEE.contains(Runes.category(s));
    }
    public static boolean ranged(ItemStack s){return s.getItem() instanceof BowItem||s.getItem() instanceof CrossbowItem;}
    public static boolean supports(ItemStack s,String id){return switch(id){
        case "strength","crushing","blood"->melee(s);
        case "speed"->melee(s)||boots(s);
        case "resilience","fortitude"->Runes.armor(s)||s.getItem() instanceof ShieldItem;
        case "heat"->melee(s)||Runes.armor(s);
        case "wind"->boots(s)||ranged(s);
        default->false;
    };}
    public static int copies(ItemStack s,String id){return (int)Runes.list(s).stream().filter(id::equals).count();}
    public static int legacyCopies(ItemStack s,String id){return copies(s,id)>0&&org.slavicmyths.item.ItemState.legacyRuneSpecials(s).contains(id)?1:0;}
    public static Component compatibility(String id){return RuneReworkPresentation.compatibility(id);}

    public static List<Component> effects(String id,int copies,ItemStack equipment){return RuneReworkPresentation.effects(id, copies, equipment);}
    public static List<Component> runeTooltip(String id){return RuneReworkPresentation.runeTooltip(id);}
    public static List<Component> equipmentTooltip(ItemStack s){return RuneReworkPresentation.equipmentTooltip(s);}
    private RuneRework(){}
}
