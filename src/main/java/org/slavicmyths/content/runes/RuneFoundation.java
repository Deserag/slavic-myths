package org.slavicmyths.content.runes;
import org.slavicmyths.content.runes.RuneBase;
import org.slavicmyths.rpg.*;

import java.util.*;
import net.minecraft.world.item.*;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.registry.ModItems;
import org.slavicmyths.item.ItemState;

public final class RuneFoundation {
    public static final Map<String,DeferredHolder<Item,Item>> ITEMS = new LinkedHashMap<>();
    static {
        ITEMS.put("rune_chisel",ModItems.ITEMS.register("rune_chisel",()->new FoundationItem("rune_chisel",new Item.Properties().durability(RuneFoundationDefinitions.CHISEL_DURABILITY))));
        for(String id:RuneFoundationDefinitions.MATERIAL_IDS)
            ITEMS.put(id,ModItems.ITEMS.register(id,()->new FoundationItem(id,properties(id))));
        for(int tier=1;tier<=5;tier++) {
            int t=tier;
            ITEMS.put("blank_rune_"+t,ModItems.ITEMS.register("blank_rune_"+t,()->new BlankItem(t)));
        }
    }
    private static Item.Properties properties(String id){var p=new Item.Properties();if(id.equals("empowered_soul")||id.equals("soul_fragment_ii"))p.rarity(Rarity.UNCOMMON);if(id.equals("bound_soul")||id.equals("soul_fragment_iii"))p.rarity(Rarity.RARE);if(id.equals("end_soul_v")||id.equals("soul_fragment_iv")||id.equals("soul_fragment_v"))p.rarity(Rarity.EPIC);return p;}
    public static void init() { }
    public static Item item(String id) { return ITEMS.get(id).get(); }
    public static ItemStack blank(int tier,String material) {
        ItemStack s=new ItemStack(item("blank_rune_"+tier));s.set(ItemState.RUNE_BASE.get(),new RuneBase(tier,material));return s;
    }
    public static List<ItemStack> creative() {
        List<ItemStack> out=new ArrayList<>();
        // One visible substrate per tier. Material alternatives remain craftable and JEI-aware.
        for(var entry:ITEMS.entrySet()) {
            out.add(new ItemStack(entry.getValue().get()));
        }return out;
    }
    private static final class BlankItem extends Item {
        BlankItem(int tier) {super(new Item.Properties().component(ItemState.RUNE_BASE.get(),new RuneBase(tier,RuneFoundationDefinitions.material(tier))));}
        @Override public void appendHoverText(ItemStack s,TooltipContext context,List<Component> lines,TooltipFlag flag) {
            RuneBase b=s.get(ItemState.RUNE_BASE.get());
            if(b!=null){lines.add(Component.translatable("rune_foundation.slavicmyths.tier",RuneFoundationDefinitions.tierLabel(b.tier())));
                lines.add(Component.translatable("rune_foundation.slavicmyths.base",Component.translatable("rune_foundation.slavicmyths.material."+b.material())));}
            lines.add(Component.translatable("rune_foundation.slavicmyths.no_effect"));
        }
    }
    private static final class FoundationItem extends Item {
        private final String id;
        FoundationItem(String id,Properties props){super(props);this.id=id;}
        @Override public void appendHoverText(ItemStack stack,TooltipContext context,List<Component> lines,TooltipFlag flag){lines.add(Component.translatable("rune_foundation.slavicmyths.info."+id));}
    }
    private RuneFoundation() { }
}
