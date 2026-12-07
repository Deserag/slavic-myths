package org.slavicmyths.content.runes;
import org.slavicmyths.content.runes.AdvancedRunes;
import org.slavicmyths.content.runes.RareRunes;
import org.slavicmyths.content.runes.RitualRunes;
import org.slavicmyths.content.runes.RuneBalance;
import org.slavicmyths.content.runes.RuneDefinition;
import org.slavicmyths.content.runes.Runes;
import org.slavicmyths.content.runes.TrialRunes;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.ChatFormatting;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShieldItem;
import static org.slavicmyths.content.runes.RuneRework.boots;
import static org.slavicmyths.content.runes.RuneRework.compatibility;
import static org.slavicmyths.content.runes.RuneRework.copies;
import static org.slavicmyths.content.runes.RuneRework.effects;
import static org.slavicmyths.content.runes.RuneRework.equipmentTooltip;
import static org.slavicmyths.content.runes.RuneRework.legacyCopies;
import static org.slavicmyths.content.runes.RuneRework.melee;
import static org.slavicmyths.content.runes.RuneRework.ranged;
import static org.slavicmyths.content.runes.RuneRework.runeTooltip;
import static org.slavicmyths.content.runes.RuneRework.supports;

/** Family-owned execution/presentation; the original facade preserves bootstrap and event/API entry points. */
final class RuneReworkPresentation {
    public static Component compatibility(String id){return Component.translatable("rune2.slavicmyths.compatible_"+id);}

    private static Component line(String key,double... values){Object[] args=Arrays.stream(values).mapToObj(RuneBalance::format).toArray();return Component.translatable("rune2.slavicmyths."+key,args);}

    public static List<Component> effects(String id,int copies,ItemStack equipment){
        double p=RuneBalance.effective(copies),n=RuneBalance.penalty(copies);boolean general=equipment==null;var out=new ArrayList<Component>();
        switch(id){
            case "strength"->out.add(line("damage",Math.min(RuneBalance.DAMAGE_CAP,RuneBalance.STRENGTH*p)*100));
            case "speed"->{if(general||melee(equipment))out.add(line("attack",Math.min(RuneBalance.ATTACK_BONUS_CAP,RuneBalance.SPEED_ATTACK*p)*100));if(general||boots(equipment))out.add(line("movement",Math.min(RuneBalance.MOVEMENT_CAP,RuneBalance.SPEED_MOVE*p)*100));}
            case "resilience"->{if(general||Runes.armor(equipment))out.add(line("toughness",Math.min(RuneBalance.TOUGHNESS_CAP,RuneBalance.RESILIENCE_TOUGHNESS*p)));if(general||equipment.getItem() instanceof ShieldItem)out.add(line("shield",Math.min(RuneBalance.SHIELD_CAP,RuneBalance.SHIELD_EFFICIENCY*p)*100));}
            case "heat"->{if(general||melee(equipment))out.add(line("fire",Math.min(RuneBalance.PROC_CAP,RuneBalance.FIRE_CHANCE*p)*100,RuneBalance.FIRE_SECONDS));if(general||Runes.armor(equipment))out.add(line("fire_defense",Math.min(RuneBalance.FIRE_CAP,RuneBalance.FIRE_REDUCTION*p)*100));}
            case "crushing"->{out.add(line("damage",Math.min(RuneBalance.DAMAGE_CAP,RuneBalance.CRUSHING_DAMAGE*p)*100));out.add(line("attack_penalty",Math.min(RuneBalance.ATTACK_PENALTY_CAP,RuneBalance.CRUSHING_SLOW*n)*100).copy().withStyle(ChatFormatting.RED));}
            case "wind"->{if(general||boots(equipment)){out.add(line("movement",Math.min(RuneBalance.MOVEMENT_CAP,RuneBalance.WIND_MOVE*p)*100));out.add(line("jump",Math.min(RuneBalance.JUMP_CAP,RuneBalance.WIND_JUMP*p)*100));}if(general||ranged(equipment))out.add(line("projectile",Math.min(RuneBalance.PROJECTILE_CAP,RuneBalance.WIND_PROJECTILE*p)*100));}
            case "blood"->out.add(line("bleed",Math.min(RuneBalance.PROC_CAP,RuneBalance.BLOOD_CHANCE*p)*100,RuneBalance.RUNE_BLEED_MAX,RuneBalance.BLEED_HP,RuneBalance.BLEED_INTERVAL/20.0,RuneBalance.BLEED_DURATION/20.0));
            case "fortitude"->{if(general||Runes.armor(equipment)){out.add(line("toughness",Math.min(RuneBalance.TOUGHNESS_CAP,RuneBalance.FORT_TOUGHNESS*p)));out.add(line("kb",Math.min(RuneBalance.KB_CAP,RuneBalance.FORT_KB*p)*100));out.add(line("movement_penalty",Math.min(RuneBalance.MOVEMENT_PENALTY_CAP,RuneBalance.FORT_SLOW*n)*100).copy().withStyle(ChatFormatting.RED));}if(general||equipment.getItem() instanceof ShieldItem)out.add(line("shield",Math.min(RuneBalance.SHIELD_CAP,RuneBalance.SHIELD_EFFICIENCY*p)*100));}
        }return out;
    }

    public static List<Component> runeTooltip(String id){var d=RuneBalance.definition(id);var out=new ArrayList<Component>();out.add(Component.translatable("rune_foundation.slavicmyths.tier",d.tier()==1?"I":"II"));out.add(Component.translatable("rune_foundation.slavicmyths.base",Component.translatable("rune_foundation.slavicmyths.material."+d.base())));out.addAll(effects(id,1,null));return out;}

    public static List<Component> equipmentTooltip(ItemStack s){var out=new ArrayList<Component>();var ids=new LinkedHashSet<>(Runes.list(s));for(String id:ids){int count=copies(s,id);Component name=RuneDefinition.ALL.get(id).name();out.add(count>1?name.copy().append(" Г—"+count):name);
        if(TrialRunes.rune(id)){out.addAll(RuneDefinition.ALL.get(id).tooltip());if(!TrialRunes.supports(s,id))out.add(Component.translatable("rpg.slavicmyths.armor_runes_inactive"));}
        else if(RitualRunes.rune(id)){out.addAll(RuneDefinition.ALL.get(id).tooltip());if(!RitualRunes.supports(s,id))out.add(Component.translatable("rpg.slavicmyths.armor_runes_inactive"));}
        else if(org.slavicmyths.content.runes.sisters.SisterRunes.rune(id)){out.addAll(RuneDefinition.ALL.get(id).tooltip());if(!org.slavicmyths.content.runes.sisters.SisterRunes.supports(s,id))out.add(Component.translatable("rpg.slavicmyths.armor_runes_inactive"));}
        else if(org.slavicmyths.content.runes.netherboss.NetherProgressionRunes.rune(id)){out.addAll(RuneDefinition.ALL.get(id).tooltip());if(!org.slavicmyths.content.runes.netherboss.NetherProgressionRunes.supports(s,id))out.add(Component.translatable("rpg.slavicmyths.armor_runes_inactive"));}
        else if(org.slavicmyths.content.runes.burningislands.MagmaRuneRules.rune(id)){out.addAll(RuneDefinition.ALL.get(id).tooltip());if(!org.slavicmyths.content.runes.burningislands.MagmaRunes.supports(s))out.add(Component.translatable("rpg.slavicmyths.armor_runes_inactive"));}
        else if(org.slavicmyths.content.runes.tools.ToolRuneRules.tool(id))out.addAll(org.slavicmyths.content.runes.tools.ToolRuneContent.equipped(s,id));
        else if(AdvancedRunes.newRune(id)){out.add(AdvancedRunes.description(id));if(!AdvancedRunes.supports(s,id)||AdvancedRunes.iv(id)&&!AdvancedRunes.active(s,id))out.add(Component.translatable("rpg.slavicmyths.armor_runes_inactive"));}
        else if(org.slavicmyths.content.runes.industry.MiningRunes.mining(id))out.addAll(org.slavicmyths.content.runes.industry.MiningRunes.tooltip(id));
        else if(id.equals("ominous_aura")||id.equals("earth_heart_iii"))out.addAll(RuneDefinition.ALL.get(id).tooltip());
          else if(RareRunes.rare(id))out.addAll(RareRunes.tooltip(id));
        else if(id.equals("wind")&&ranged(s)){out.add(line("projectile",RuneItemQueries.projectileBonus(s)*100));if(legacyCopies(s,id)>0){out.add(Component.translatable("rune2.slavicmyths.legacy_special"));out.add(RuneDefinition.ALL.get(id).legacyEffect());}}
        else if(id.equals("heat")&&melee(s)&&legacyCopies(s,id)>0){out.add(Component.translatable("rune2.slavicmyths.legacy_special"));out.add(RuneDefinition.ALL.get(id).legacyEffect());if(count>1)out.add(line("fire",Math.min(RuneBalance.PROC_CAP,RuneBalance.FIRE_CHANCE*(RuneBalance.effective(count)-1))*100,RuneBalance.FIRE_SECONDS));}
        else if(RuneBalance.modern(id)&&supports(s,id))out.addAll(effects(id,count,s));else if(RuneBalance.modern(id)){if(legacyCopies(s,id)>0&&RuneDefinition.ALL.get(id).categories().contains(Runes.category(s))){out.add(Component.translatable("rune2.slavicmyths.legacy_special"));out.add(RuneDefinition.ALL.get(id).legacyEffect());}else out.add(Component.translatable("rpg.slavicmyths.armor_runes_inactive"));}
        else if(id.equals("shadow_face")){out.addAll(RuneDefinition.ALL.get(id).tooltip());if(!(s.getItem() instanceof net.minecraft.world.item.ArmorItem a&&a.getType()==net.minecraft.world.item.ArmorItem.Type.CHESTPLATE))out.add(Component.translatable("rpg.slavicmyths.armor_runes_inactive"));}
        else if(org.slavicmyths.content.runes.marine.MarineRunes.marine(id)){out.add(org.slavicmyths.content.runes.marine.MarineRunes.description(id));if(!org.slavicmyths.content.runes.marine.MarineRunes.supports(s,id))out.add(Component.translatable("rpg.slavicmyths.armor_runes_inactive"));}
        else if(Runes.armor(s))out.add(Component.translatable("rpg.slavicmyths.armor_runes_inactive"));
        if(AdvancedRunes.iv(id)&&!AdvancedRunes.active(s,id))out.add(Component.translatable("rpg.slavicmyths.armor_runes_inactive"));
        if(!RuneBalance.modern(id)&&count>1)out.add(Component.translatable("runes_patch.extra_inactive"));
    }return out;}
    private RuneReworkPresentation() {}
}
