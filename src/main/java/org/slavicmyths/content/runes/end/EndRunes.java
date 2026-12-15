package org.slavicmyths.content.runes.end;

import java.util.*;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.*;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.registry.ModItems;
import org.slavicmyths.content.runes.Runes;
import org.slavicmyths.content.weapons.end.*;
import org.slavicmyths.content.weapons.academy.*;
import org.slavicmyths.content.armor.end.EndArmor;

public final class EndRunes {
    private static final Map<String,DeferredHolder<Item,Item>> ITEMS=new LinkedHashMap<>();
    static {
        for(String id:EndRuneRules.IDS) ITEMS.put(id,ModItems.ITEMS.register("rune_"+id,()->new RuneItem(id)));
    }
    public static void init(){}
    public static Item item(String id){return ITEMS.get(id).get();}
    public static boolean endEquipment(ItemStack s){
        return EndWeapons.spec(s)!=null||AcademyRewards.spec(s)!=null||s.getItem() instanceof EndArmor.Piece||s.getItem() instanceof AcademyRewards.Piece;
    }
    public static int endCapacity(ItemStack s){
        var spec=EndWeapons.spec(s);
        if(spec!=null)return spec.support()?0:4;
        if(AcademyRewards.spec(s)!=null||s.getItem() instanceof EndArmor.Piece||s.getItem() instanceof AcademyRewards.Piece)return 4;
        return -1;
    }
    public static String weaponCategory(ItemStack s){
        var spec=EndWeapons.spec(s);
        if(spec!=null)return spec.support()?"":switch(spec){case KLADENETS,WING->"sword";case BONE,GAUNTLET->"heavy";case CHAIN->"whip";default->"staff";};
        if(AcademyRewards.spec(s)!=null)return "staff";
        return Runes.category(s);
    }
    public static boolean supports(ItemStack s,String id){
        if(!EndRuneRules.v(id)||s.isEmpty()||Runes.capacity(s)<=0)return false;
        boolean high=endEquipment(s)||Runes.capacity(s)>=3||s.getItem() instanceof TieredItem t&&t.getTier()==Tiers.NETHERITE;
        if(!high)return false;
        if(EndRuneRules.tool(id))return switch(id){case "miner_v"->s.getItem() instanceof PickaxeItem;case "excavator_v"->s.getItem() instanceof ShovelItem;case "farmer_v"->s.getItem() instanceof HoeItem;case "lumberjack_v"->s.getItem() instanceof AxeItem;default->false;};
        var slot=switch(id){case "phase_trail_v"->ArmorItem.Type.BOOTS;case "eternal_light_v","distortion_v"->ArmorItem.Type.CHESTPLATE;case "clarity_v"->ArmorItem.Type.HELMET;case "weightlessness_v"->ArmorItem.Type.LEGGINGS;default->null;};
        if(slot!=null)return s.getItem() instanceof ArmorItem a&&a.getType()==slot;
        if(id.equals("constellations_v"))return EndWeapons.spec(s)!=null&&!EndWeapons.spec(s).support()||AcademyRewards.spec(s)!=null;
        if(id.equals("pursuing_star_v"))return Set.of("bow","staff").contains(weaponCategory(s));
        String c=weaponCategory(s);
        if(id.equals("rift_v"))return Set.of("sword","dagger","spear","heavy","whip","staff").contains(c);
        return Set.of("sword","dagger","spear","heavy","whip","staff","bow").contains(c);
    }
    public static Component effect(String id){return Component.translatable("item.slavicmyths.rune_"+id+".desc");}
    public static Component compatible(String id){return Component.translatable("item.slavicmyths.rune_"+id+".compatible");}
    public static final class RuneItem extends Item{
        private final String id;
        RuneItem(String id){super(new Item.Properties().rarity(Rarity.EPIC));this.id=id;}
        @Override public Component getName(ItemStack stack){return Component.translatable(getDescriptionId()).withStyle(EndRuneRules.trophy(id)?ChatFormatting.LIGHT_PURPLE:ChatFormatting.GOLD);}
        @Override public void appendHoverText(ItemStack s,TooltipContext c,List<Component> lines,TooltipFlag f){
            lines.add(Component.translatable(EndRuneRules.trophy(id)?"end_runes.rarity.mythic":"end_runes.rarity.legendary").withStyle(EndRuneRules.trophy(id)?ChatFormatting.LIGHT_PURPLE:ChatFormatting.GOLD));
            lines.add(effect(id));lines.add(compatible(id));
        }
    }
    private EndRunes(){}
}
