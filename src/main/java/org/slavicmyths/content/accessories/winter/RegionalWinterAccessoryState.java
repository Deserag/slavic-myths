package org.slavicmyths.content.accessories.winter;
import org.slavicmyths.content.accessories.AccessoryDefinitions;
import org.slavicmyths.content.accessories.winter.WinterAccessories;
import org.slavicmyths.winter.*;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.*;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.*;
import net.neoforged.bus.api.*;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.*;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.combat.*;
import org.slavicmyths.content.accessories.FolkAccessoryItem;
import org.slavicmyths.registry.ModItems;
import org.slavicmyths.rpg.PathData;
import org.slavicmyths.rpg.classes.ClassControl;
import static org.slavicmyths.content.accessories.winter.RegionalWinterAccessories.*;
import static org.slavicmyths.content.accessories.winter.RegionalWinterAccessoryEffects.*;

/** Family-internal saved-state/clock access; facade retains event wiring. */
final class RegionalWinterAccessoryState {
static final Map<String,String> TROPHIES=Map.of("auka","auka_crown","gluheya","gluheya_charm","northern_wolverine","northern_beast_ring","winter_owl","polar_vision_headband","ship_captain","ice_captain_charm");

static final Set<String> WINTER_MOBS=Set.of("auka","auka_bear","auka_white_wolf","northern_wolverine","winter_owl","winter_owl_spirit","ship_captain","gluheya","ice_queen","ice_queen_wolf","ice_queen_bear","ice_queen_owl","ice_queen_wolverine","ice_queen_golem","ice_queen_large_golem","ice_queen_melee_copy","ice_queen_ranged_copy","morozko","morozko_ice_double","karachun","karachun_raven");

static final Set<String> COLD=Set.of("winter_frostbite","winter_weapon_skill","winter_silence_blade","morozko_frost","morozko_icicle_damage","morozko_aura","morozko_stream","auka_frost_blood","auka_frost","winter_accessory_wave","winter_accessory_shatter");

static final Set<String> PAIRS=Set.of("ice_captain_axes","snow_wanderer_hammers","silence_blades","northern_beast_claws");

static final String P="RegionalWinter",SILENCE=P+"SilenceUntil";

static long now(LivingEntity e){return e.level().getGameTime();}

static boolean ready(ServerPlayer p,String key){return PathData.data(p).getLong(P+key)<=p.server.overworld().getGameTime();}

static void cd(ServerPlayer p,String key,int ticks){PathData.data(p).putLong(P+key,p.server.overworld().getGameTime()+ticks);}
    private RegionalWinterAccessoryState() { }
}
