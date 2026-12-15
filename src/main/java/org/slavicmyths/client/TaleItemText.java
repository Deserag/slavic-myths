package org.slavicmyths.client;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import org.slavicmyths.content.weapons.RegisteredWeaponCatalog;

/** Read the same registered item and tooltip as the inventory, not copied combat values. */
final class TaleItemText {
    static Component display(ItemStack stack,boolean recipe){
        if(stack.isEmpty())return Component.translatable("tales.recipe.unavailable");
        var mc=Minecraft.getInstance();
        var out=Component.empty();
        var weapon=RegisteredWeaponCatalog.find(stack);
        if(weapon!=null){
            out.append(Component.translatable("tales.item.family."+weapon.family().name())).append(" · ")
               .append(Component.translatable("tales.item.role."+weapon.descriptor().role().name())).append("\n\n");
        }
        try{
            var lines=stack.getTooltipLines(Item.TooltipContext.of(mc.level),mc.player,TooltipFlag.NORMAL);
            for(int i=1;i<lines.size();i++){String line=lines.get(i).getString();if(!line.isBlank())out.append(Component.literal(line)).append("\n");}
        }catch(RuntimeException failure){
            out.append(Component.translatable("tales.item.tooltip_unavailable")).append("\n");
        }
        if(stack.getMaxDamage()>0)out.append("\n").append(Component.translatable("tales.item.durability",stack.getMaxDamage()));
        out.append("\n\n").append(Component.translatable(recipe?"tales.item.has_recipe":"tales.item.no_recipe"));
        return out;
    }
    private TaleItemText(){}
}
