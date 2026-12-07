package org.slavicmyths.content.runes.earth;
import org.slavicmyths.earth.*;
import java.util.*;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.tags.DamageTypeTags;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.*;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import org.slavicmyths.content.runes.Runes;
@EventBusSubscriber(modid="slavicmyths")
public final class EarthRune {
    public static final String ID="earth_heart_iii";
    public static List<Component> tooltip(){return List.of(Component.translatable("earth.slavicmyths.rune_tier"),Component.translatable("earth.slavicmyths.rune_hp"),Component.translatable("earth.slavicmyths.rune_damage"),Component.translatable("earth.slavicmyths.rune_kb"),Component.translatable("earth.slavicmyths.armor_only"));}
    public static int count(LivingEntity e){return EarthRuneEffects.count(e);}
    public static void refresh(LivingEntity e){EarthRuneEffects.refresh(e);}

    @SubscribeEvent public static void equip(LivingEquipmentChangeEvent e){EarthRuneEffects.equip(e);}
    @SubscribeEvent public static void join(EntityJoinLevelEvent e){EarthRuneEffects.join(e);}
    @SubscribeEvent public static void login(PlayerEvent.PlayerLoggedInEvent e){EarthRuneEffects.login(e);}
    @SubscribeEvent public static void respawn(PlayerEvent.PlayerRespawnEvent e){EarthRuneEffects.respawn(e);}
    @SubscribeEvent public static void dimension(PlayerEvent.PlayerChangedDimensionEvent e){EarthRuneEffects.dimension(e);}
    @SubscribeEvent public static void damage(LivingDamageEvent.Pre e){EarthRuneEffects.damage(e);}
    private EarthRune(){}
}
