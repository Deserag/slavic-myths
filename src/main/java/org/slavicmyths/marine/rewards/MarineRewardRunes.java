package org.slavicmyths.marine.rewards;
import java.util.*;
import net.minecraft.world.item.*;
import org.slavicmyths.content.runes.Runes;
public final class MarineRewardRunes {
    public static final List<String> IDS=List.of("boarding_iii","captain_resolve_iii","last_order_iv","drowned_iii","ghost_trail_iii","wandering_soul_iv","infected_waters_iii","depth_pressure_iv","abyss_absorption_iv","sunken_kingdom_iv","abyss_shell_iv");
    private static final Set<String> MELEE=Set.of("sword","dagger","spear","heavy","whip");
    private static final Set<String> RANGED=Set.of("bow","spear","staff");
    public static boolean rune(String id){return IDS.contains(id);}
    public static boolean supports(ItemStack s,String id){
        if(s.isEmpty())return false;
        String category=Runes.category(s);
        return switch(id){
            case "captain_resolve_iii","abyss_shell_iv"->s.getItem() instanceof ArmorItem a&&a.getType()==ArmorItem.Type.CHESTPLATE;
            case "boarding_iii"->MELEE.contains(category);
            case "drowned_iii","ghost_trail_iii","wandering_soul_iv"->RANGED.contains(category);
            case "sunken_kingdom_iv"->category.equals("staff");
            default->rune(id)&&(MELEE.contains(category)||RANGED.contains(category));
        };
    }
    private MarineRewardRunes(){}
}
