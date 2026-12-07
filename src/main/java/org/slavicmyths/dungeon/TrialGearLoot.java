package org.slavicmyths.dungeon;

import java.util.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.*;
import net.minecraft.world.item.enchantment.Enchantments;
import org.slavicmyths.entity.boss.shared.BossBarPalette;
import org.slavicmyths.content.runes.Runes;
import org.slavicmyths.content.runes.TrialRunes;

/** Explicit reviewed-by-source pools; never draw from the global item registry. */
public final class TrialGearLoot {
    public record Entry(String id, String boss, int minimumTier) {}
    private static Entry ordinary(String id){return new Entry(id,"",0);}
    private static Entry boss(String id,String source,int tier){return new Entry(id,source,tier);}
    // Positive source allowlist. Unknown tiers and all snake, sister, queen, mistress,
    // Viy, Poloz, Gorynych, Nine Mor and late progression bosses are excluded by default.
    private static final Set<String> ALLOWED_BOSSES=Set.of("storm_idol","ant_queen","great_griffon_vulture","gold_lizard","clay_ivanushka");
    private static final List<Entry> DESERT_WEAPONS=List.of(
        ordinary("desert_sword"),ordinary("desert_axe"),ordinary("desert_mace"),
        ordinary("desert_halberd"),ordinary("desert_scythe"),
        boss("four_winds_fists","storm_idol",2),boss("colony_scepter","ant_queen",2));
    private static final List<Entry> BADLANDS_WEAPONS=List.of(
        ordinary("badlands_sword"),ordinary("badlands_axe"),ordinary("badlands_spear"),
        ordinary("badlands_berdysh"),ordinary("badlands_mace"),ordinary("badlands_scythe"),
        ordinary("badlands_bow"),ordinary("badlands_crossbow"),
        boss("badlands_wind_horn","great_griffon_vulture",1),boss("badlands_gold_tongs","gold_lizard",1));
    private static final List<Entry> DESERT_ARMOR=List.of(
        ordinary("desert_chestplate"),ordinary("desert_leggings"),ordinary("desert_boots"));
    private static final List<Entry> BADLANDS_ARMOR=List.of(
        ordinary("gambeson"),ordinary("plate_cuirass"),
        boss("malachite_chestplate","great_griffon_vulture",1),
        boss("malachite_boots","gold_lizard",1),boss("malachite_leggings","clay_ivanushka",2));
    private static final List<Entry> WINTER_WEAPONS=List.of(ordinary("ice_sword"),ordinary("ice_axe"),ordinary("ice_mace"),ordinary("ice_halberd"),ordinary("ice_scythe"),ordinary("winter_hunt_bow"),ordinary("ice_crossbow"));
    private static final List<Entry> SAVANNA_WEAPONS=List.of(ordinary("steppe_sword"),ordinary("steppe_axe"),ordinary("steppe_mace"),ordinary("steppe_halberd"),ordinary("steppe_scythe"),ordinary("steppe_spear"),ordinary("steppe_bow"),ordinary("steppe_crossbow"));
    private static final List<Entry> SAVANNA_ARMOR=List.of(ordinary("steppe_helmet"),ordinary("steppe_chestplate"),ordinary("steppe_leggings"),ordinary("steppe_boots"));
    // Snow armor belongs to the protected queen progression, so the winter armor pool stays empty.
    // The basilisk helmet, Hala/Indrik weapons and Hala-dependent desert helmet are deliberately absent.
    private static final int[] GEAR_CHANCE={5,15,30}, BOSS_SHARE={0,10,20};
    private static final int[] ENCHANT_CHANCE={20,45,80}, SOCKET_ONE={10,35,70},
        SOCKET_TWO={0,10,35}, SOCKET_THREE={0,0,10}, INSTALLED={10,30,50};
    public static boolean allowedBoss(String id){
        int level=BossBarPalette.levelForId(id);
        return ALLOWED_BOSSES.contains(id)&&level>0&&level<=8;
    }
    public static boolean allowed(Entry e){return e.boss().isEmpty()||allowedBoss(e.boss());}
    public static List<Entry> pool(String region,boolean armor){
        return switch(region){
            case "desert" -> armor?DESERT_ARMOR:DESERT_WEAPONS;
            case "badlands" -> armor?BADLANDS_ARMOR:BADLANDS_WEAPONS;
            case "winter" -> armor?List.of():WINTER_WEAPONS;
            case "savanna" -> armor?SAVANNA_ARMOR:SAVANNA_WEAPONS;
            default -> List.of();
        };
    }
    public static List<Entry> eligible(String region,TrialRewardRules.Key key,boolean armor){
        return pool(region,armor).stream().filter(e->allowed(e)&&e.minimumTier()<=key.ordinal())
            .filter(e->{Item item=TrialRegionalLoot.item(e.id());if(item==Items.AIR)return false;
                ItemStack stack=new ItemStack(item);return stack.isDamageableItem()&&Runes.armor(stack)==armor;})
            .toList();
    }
    private static Entry select(String region,TrialRewardRules.Key key,boolean armor,Random random){
        List<Entry> pool=eligible(region,key,armor);
        if(pool.isEmpty())return null;
        List<Entry> bosses=pool.stream().filter(e->!e.boss().isEmpty()).toList();
        List<Entry> ordinary=pool.stream().filter(e->e.boss().isEmpty()).toList();
        List<Entry> selected=!bosses.isEmpty()&&random.nextInt(100)<BOSS_SHARE[key.ordinal()]?bosses:ordinary;
        return selected.isEmpty()?null:selected.get(random.nextInt(selected.size()));
    }
    public static List<ItemStack> rewards(ServerLevel level,String region,TrialRewardRules.Key key,Random random){
        List<ItemStack> result=new ArrayList<>(2);
        for(boolean armor:new boolean[]{false,true}){
            if(random.nextInt(100)>=GEAR_CHANCE[key.ordinal()])continue;
            Entry entry=select(region,key,armor,random);if(entry==null)continue;
            ItemStack stack=new ItemStack(TrialRegionalLoot.item(entry.id()));
            enhance(level,stack,key,random);result.add(stack);
        }
        return List.copyOf(result);
    }
    public static void enhance(ServerLevel level,ItemStack stack,TrialRewardRules.Key key,Random random){
        int tier=key.ordinal();
        if(random.nextInt(100)<ENCHANT_CHANCE[tier]){
            var registry=level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
            // No treasure enchantments, curses, or mutually incompatible combinations.
            var choices=List.of(Enchantments.UNBREAKING,Enchantments.SHARPNESS,Enchantments.POWER,
                Enchantments.PROTECTION,Enchantments.PROJECTILE_PROTECTION,Enchantments.FIRE_PROTECTION,
                Enchantments.QUICK_CHARGE,Enchantments.FEATHER_FALLING).stream()
                .map(registry::getOrThrow).filter(e->e.value().canEnchant(stack)).toList();
            if(!choices.isEmpty()){
                var enchantment=choices.get(random.nextInt(choices.size()));
                int max=Math.min(enchantment.value().getMaxLevel(),tier+2);
                stack.enchant(enchantment,1+random.nextInt(max));
            }
        }
        int capacity=Runes.capacity(stack),roll=random.nextInt(100);
        int slots=Math.min(capacity,roll<SOCKET_THREE[tier]?3:roll<SOCKET_TWO[tier]?2:roll<SOCKET_ONE[tier]?1:0);
        if(slots<=0)return;
        List<String> installed=new ArrayList<>();
        if(random.nextInt(100)<INSTALLED[tier]){
            String id=TrialRunes.compatibleReward(stack,key,slots,random);
            if(id!=null)installed.add(id);
        }
        Runes.write(stack,slots,installed);
    }
    private TrialGearLoot(){}
}
