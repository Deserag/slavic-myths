package org.slavicmyths.znakharstvo;

import java.util.*;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Rarity;

/** Shared item order for the creative tab and recipe book. */
public final class ZnakharCatalog {
    private static final List<String> POISONS=List.of("poison","paralysis","weakness","necrotic","sleep","mor","bleed","exhaustion","frost");
    private static final List<String> STAFFS=List.of("heal","cleanse","vital","reflection");
    private static final List<String> PREPARATIONS=List.of("clay_vessel","herbal_powder","bone_powder","healing_extract","berry_extract","poison_concentrate","cleansing_base","ointment_base","mystic_base","blood_base","powder_protection");
    public static int category(String id){
        if(id.startsWith("vitality_")||id.startsWith("decoction_"))return 1;
        if(id.startsWith("bandage_"))return 2;
        if(id.startsWith("coating_"))return 3;
        if(id.startsWith("staff_")||id.startsWith("charge_"))return 4;
        if(id.startsWith("relic_")||id.equals("powder_protection"))return 5;
        if(id.startsWith("doll_")||id.startsWith("ritual_"))return 6;
        if(id.startsWith("template_"))return 7;
        return 0;
    }
    private static int rank(String id){
        if(id.startsWith("coating_")){
            String k=id.substring(8);int tier=k.endsWith("_3")?2:k.endsWith("_2")?1:0;
            if(tier>0)k=k.substring(0,k.length()-2);
            return Math.max(0,POISONS.indexOf(k))*3+tier;
        }
        if(id.startsWith("staff_")||id.startsWith("charge_")){
            boolean charge=id.startsWith("charge_");return Math.max(0,STAFFS.indexOf(id.substring(charge?7:6)))*2+(charge?1:0);
        }
        if(id.startsWith("vitality_")){String[] a=id.split("_");return 10+(Integer.parseInt(a[1])-1)*4+Integer.parseInt(a[2]);}
        if(id.equals("doll_blank"))return 0;
        if(id.equals("ritual_needle"))return 1;
        if(id.equals("doll_bound"))return 2;
        int n=PREPARATIONS.indexOf(id);return n<0?100:n;
    }
    public static final Comparator<String> ORDER=Comparator.comparingInt(ZnakharCatalog::category).thenComparingInt(ZnakharCatalog::rank).thenComparingInt(ZnakharCatalog::quality).thenComparing(Comparator.naturalOrder());
    /** 0 common, 1 unusual, 2 rare, 3 epic, 4 legendary. */
    public static int quality(String id){
        if(id.equals("staff_reflection")||Set.of("relic_rebirth","relic_death_call","relic_nature","relic_frost").contains(id))return 4;
        if(id.startsWith("vitality_")){int power=Integer.parseInt(id.split("_")[1]);return power-1;}
        if(id.startsWith("coating_"))return id.endsWith("_3")?3:id.endsWith("_2")?2:1;
        if(id.equals("ritual_death")||id.equals("template_last_chance"))return 3;
        if(id.startsWith("staff_")||id.equals("doll_bound")||id.equals("powder_protection"))return 2;
        if(id.startsWith("relic_")||id.startsWith("template_")||id.startsWith("ritual_")||id.startsWith("decoction_")||id.startsWith("bandage_")||id.startsWith("charge_"))return 1;
        return 0;
    }
    public static Rarity rarity(String id){return switch(quality(id)){case 0->Rarity.COMMON;case 1->Rarity.UNCOMMON;case 2->Rarity.RARE;default->Rarity.EPIC;};}
    public static Component name(String id,Component text){
        return text.copy().withStyle(switch(quality(id)){case 1->ChatFormatting.GREEN;case 2->ChatFormatting.AQUA;case 3->ChatFormatting.LIGHT_PURPLE;case 4->ChatFormatting.GOLD;default->ChatFormatting.WHITE;});
    }
    private ZnakharCatalog(){}
}
