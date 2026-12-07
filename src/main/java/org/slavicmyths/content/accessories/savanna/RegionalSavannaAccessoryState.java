package org.slavicmyths.content.accessories.savanna;
import org.slavicmyths.content.accessories.AccessoryDefinitions;
import org.slavicmyths.savanna.*;
import java.util.*;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.*;
import net.minecraft.world.level.GameRules;
import net.neoforged.bus.api.*;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.*;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.combat.CombatTargeting;
import org.slavicmyths.content.accessories.FolkAccessoryItem;
import org.slavicmyths.registry.*;
import org.slavicmyths.rpg.PathData;
import org.slavicmyths.rpg.classes.ClassControl;
import static org.slavicmyths.content.accessories.savanna.RegionalSavannaAccessories.*;
import static org.slavicmyths.content.accessories.savanna.RegionalSavannaAccessoryEffects.*;

/** Family-internal saved-state/clock access; facade retains event wiring. */
final class RegionalSavannaAccessoryState {
static final Map<String,String> TROPHIES=Map.of("polkan","polkan_belt","black_hyena","black_hyena_necklace","skarapeya","broken_chains_charm","tugarin_zmey","reckless_warrior_crown","div","elusive_shadow_charm");

static final String P="RegionalSavanna";

static final Set<String> SECONDARY=Set.of("rune_echo","rune_execute","reward_reflection","thorns","on_fire","cut","rare_bleeding","wolf_cut","poison","indrik_poison","skarapeya_poison","skarapeya_black_blood","desert_poison","winter_frostbite","desert_infected_wound","desert_sun_burn","desert_sand_vortex","solar_burn");

static long now(ServerPlayer p){return p.serverLevel().getServer().overworld().getGameTime();}

static CompoundTag state(ServerPlayer p){var root=PathData.data(p);if(!root.contains(P,10))root.put(P,new CompoundTag());return root.getCompound(P);}
    private RegionalSavannaAccessoryState() { }
}
