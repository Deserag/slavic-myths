package org.slavicmyths.client;

import java.util.Map;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

/** Curated sources and meaningful uses verified against loot, recipes and Yaga services. */
@EventBusSubscriber(modid="slavicmyths",value=Dist.CLIENT)
public final class ProgressionMaterialTooltips {
    private static final Map<String,String> SOURCES=Map.ofEntries(
        Map.entry("ovinnaya_zola","ovinnik"),
        Map.entry("iskra_ovinnika","ovinnik"),
        Map.entry("klyk_volkolaka","volkolak"),
        Map.entry("nochnoy_kogot","volkolak"),
        Map.entry("pylayuschaya_cheshuya","fire_serpent"),
        Map.entry("ognennoe_pero","fire_serpent"),
        Map.entry("uzel_podveya","podvey"),
        Map.entry("vihrevaya_nit","podvey"),
        Map.entry("gluheya_frost_shard","gluheya"),
        Map.entry("wolverine_frost_fang","northern_wolverine"),
        Map.entry("auka_frost_core","auka"),
        Map.entry("winter_armor_ingot",""),
        Map.entry("sosud_ognennogo_dyhaniya",""),
        Map.entry("sosud_podveya",""),
        Map.entry("ancient_coin",""),
        Map.entry("winter_steel_ingot","")
    );
    @SubscribeEvent public static void tooltip(ItemTooltipEvent event){
        var id=BuiltInRegistries.ITEM.getKey(event.getItemStack().getItem());
        if(!id.getNamespace().equals("slavicmyths")||!SOURCES.containsKey(id.getPath()))return;
        String source=SOURCES.get(id.getPath());
        if(!source.isEmpty())event.getToolTip().add(Component.translatable("progression.slavicmyths.source",Component.translatable("entity.slavicmyths."+source)).withStyle(ChatFormatting.AQUA));
        event.getToolTip().add(Component.translatable("progression.slavicmyths.use."+id.getPath()).withStyle(ChatFormatting.GRAY));
    }
    private ProgressionMaterialTooltips(){}
}
