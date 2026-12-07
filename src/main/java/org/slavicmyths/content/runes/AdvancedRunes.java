package org.slavicmyths.content.runes;
import org.slavicmyths.content.runes.AdvancedRuneRules;
import org.slavicmyths.content.runes.CraftRuneRules;
import org.slavicmyths.content.runes.CraftRunes;
import org.slavicmyths.content.runes.RuneBalance;
import org.slavicmyths.content.runes.RuneRework;
import org.slavicmyths.content.runes.Runes;
import org.slavicmyths.rpg.*;

import java.util.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.*;
import net.minecraft.world.damagesource.*;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.core.particles.ParticleTypes;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.*;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

/** Event-local server effects. Ephemeral series use actual stack identity; cooldowns use persisted player data. */
@EventBusSubscriber(modid="slavicmyths")
public final class AdvancedRunes {

    public static boolean newRune(String id){return AdvancedRuneRules.IDS.contains(id);}
    public static boolean iv(String id){return RuneIdentityRules.iv(id);}
    static boolean melee(ItemStack s){return Set.of("sword","dagger","spear","heavy","whip").contains(Runes.category(s));}
    public static boolean active(ItemStack s,String id){return Runes.has(s,id)&&(!iv(id)||Runes.list(s).stream().filter(AdvancedRunes::iv).findFirst().orElse("").equals(id));}
    public static boolean supports(ItemStack s,String id){return switch(id){
        case "counterstrike_iii"->s.getItem() instanceof ShieldItem;
        case "hunter_iii"->RuneRework.ranged(s);
        case "last_stand_iii"->s.getItem() instanceof ArmorItem a&&a.getType()==ArmorItem.Type.CHESTPLATE;
        case "depths_iii"->s.getItem() instanceof PickaxeItem;
        case "veles_oath_iv","perun_rage_iv"->melee(s);
        case "unbreakable_iv"->s.getItem() instanceof ShieldItem||s.getItem() instanceof ArmorItem a&&a.getType()==ArmorItem.Type.CHESTPLATE;
        case "forest_spirit_iv"->s.getItem() instanceof ArmorItem a&&(a.getType()==ArmorItem.Type.CHESTPLATE||a.getType()==ArmorItem.Type.HELMET);
        case "mastery_iv"->s.getItem() instanceof PickaxeItem;
        default->false;
    };}
    public static Component description(String id){if(CraftRuneRules.IDS.contains(id))return Component.translatable("runes_patch.effect."+id);return switch(id){
        case "counterstrike_iii"->Component.translatable("runes_patch.effect."+id,AdvancedRuneRules.COUNTER_HP,AdvancedRuneRules.COUNTER_WINDOW/20,AdvancedRuneRules.COUNTER_CD/20);
        case "hunter_iii"->Component.translatable("runes_patch.effect."+id,AdvancedRuneRules.HUNTER_RANGE,AdvancedRuneRules.HUNTER_BONUS*100,AdvancedRuneRules.HUNTER_CD/20);
        case "last_stand_iii"->Component.translatable("runes_patch.effect."+id,AdvancedRuneRules.LAST_THRESHOLD*100,AdvancedRuneRules.LAST_REDUCTION*100,AdvancedRuneRules.LAST_CD/20);
        case "depths_iii"->Component.translatable("runes_patch.effect."+id,AdvancedRuneRules.DEPTH_BONUS*100,AdvancedRuneRules.MINING_CAP*100);
        default->Component.translatable("runes_patch.effect.veles_oath_iv",AdvancedRuneRules.OATH_STEP*100,AdvancedRuneRules.OATH_STEP*500,AdvancedRuneRules.OATH_WINDOW/20);
    };}

    public static void reset(ServerPlayer p){AdvancedRuneEffects.reset(p);}

    public static void blocked(LivingEntity defender,LivingShieldBlockEvent e){AdvancedRuneEffects.blocked(defender, e);}
    public static void shot(AbstractArrow arrow,net.minecraft.world.entity.player.Player p,ItemStack bow){AdvancedRuneEffects.shot(arrow, p, bow);}

    @SubscribeEvent public static void damage(LivingDamageEvent.Pre e){AdvancedRuneEffects.damage(e);}
    @SubscribeEvent public static void hit(LivingDamageEvent.Post e){AdvancedRuneEffects.hit(e);}

    public static double mining(PlayerEvent.BreakSpeed e,boolean ring){return AdvancedRuneEffects.mining(e, ring);}
    public static boolean storyClaimed(ServerPlayer p){return AdvancedRuneEffects.storyClaimed(p);}
    public static boolean boss(LivingEntity t){return AdvancedRuneEffects.boss(t);}
    @SubscribeEvent(priority=net.neoforged.bus.api.EventPriority.HIGHEST) public static void equip(LivingEquipmentChangeEvent e){AdvancedRuneEffects.equip(e);}
    @SubscribeEvent public static void logout(PlayerEvent.PlayerLoggedOutEvent e){AdvancedRuneEffects.logout(e);}
    @SubscribeEvent public static void login(PlayerEvent.PlayerLoggedInEvent e){AdvancedRuneEffects.login(e);}
    @SubscribeEvent public static void dimension(PlayerEvent.PlayerChangedDimensionEvent e){AdvancedRuneEffects.dimension(e);}
    @SubscribeEvent public static void respawn(PlayerEvent.PlayerRespawnEvent e){AdvancedRuneEffects.respawn(e);}
    @SubscribeEvent public static void death(LivingDeathEvent e){AdvancedRuneEffects.death(e);}
    private AdvancedRunes(){}
}
