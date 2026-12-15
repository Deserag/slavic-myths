package org.slavicmyths.client;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import org.slavicmyths.content.weapons.RegisteredWeaponCatalog;

/** Read the same registered item and tooltip as the inventory, not copied combat values. */
final class TaleItemText {
    static Component display(ItemStack stack,boolean recipe,java.util.List<Component> sources){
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
        var path=net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath();
        if(path.equals("academy_arsenal_ring")||path.equals("academy_primordial_chestplate")){
            var modes=path.equals("academy_arsenal_ring")?org.slavicmyths.content.weapons.academy.AcademyRewardMode.RING_MODES:org.slavicmyths.content.weapons.academy.AcademyRewardMode.ARMOR_MODES;
            out.append("\n").append(Component.translatable("tales.item.forms")).append("\n");
            for(var mode:modes){
                out.append("\n").append(Component.translatable("tales.item.form."+mode.name())).append("\n");
                String[] inputs={"L","R","S+L","S+R"};
                for(int i=0;i<4;i++){var skill=mode.skill(i);out.append(inputs[i]+" — ").append(Component.translatable("tales.item.skill_stats",skill.damage(),skill.cooldownTicks()/20F)).append("\n");}
            }
        }
        if(stack.getMaxDamage()>0)out.append("\n").append(Component.translatable("tales.item.durability",stack.getMaxDamage()));
        out.append("\n\n");
        var id=net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem());
        var source=org.slavicmyths.tales.TaleRewardSources.find(id.getPath());
        if(source!=null&&!sources.isEmpty()){
            out.append(Component.translatable("tales.item.source",sources.getFirst())).append("\n");
            out.append(Component.translatable(source.chance()<0?"tales.item.source_pool":"tales.item.source_chance",source.chance())).append("\n");
            if(recipe)out.append(Component.translatable("tales.item.has_recipe"));
        }else out.append(Component.translatable(recipe?"tales.item.has_recipe":"tales.item.no_recipe"));
        return out;
    }
    private TaleItemText(){}
}
