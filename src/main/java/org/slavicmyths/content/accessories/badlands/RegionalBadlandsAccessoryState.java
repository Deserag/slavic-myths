package org.slavicmyths.content.accessories.badlands;
import org.slavicmyths.content.accessories.AccessoryDefinitions;
import org.slavicmyths.badlands.*;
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
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.*;
import net.minecraft.world.level.GameRules;
import net.neoforged.bus.api.*;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.*;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.combat.CombatTargeting;
import org.slavicmyths.content.accessories.FolkAccessoryItem;
import org.slavicmyths.registry.*;
import org.slavicmyths.rpg.PathData;
import org.slavicmyths.rpg.classes.ClassControl;
import org.slavicmyths.content.accessories.savanna.RegionalSavannaAccessories;
import static org.slavicmyths.content.accessories.badlands.RegionalBadlandsAccessories.*;
import static org.slavicmyths.content.accessories.badlands.RegionalBadlandsAccessoryEffects.*;

/** Family-internal saved-state/clock access; facade retains event wiring. */
final class RegionalBadlandsAccessoryState {
static final Map<String,List<String>> TROPHIES=Map.of(
        "great_griffon_vulture",List.of("great_griffon_feather"),
        "gold_lizard",List.of("golden_scale_necklace"),
        "clay_ivanushka",List.of("living_clay_charm"),
        "basilisk",List.of("basilisk_signet","petrification_crown"),
        "aspid",List.of("aspid_heart_signet"),
        "copper_mistress",List.of("malachite_mistress_necklace"));

static final String P="RegionalBadlands";

static long now(ServerPlayer p){return p.serverLevel().getServer().overworld().getGameTime();}

static CompoundTag state(ServerPlayer p){var n=PathData.data(p);if(!n.contains(P,10))n.put(P,new CompoundTag());return n.getCompound(P);}
    private RegionalBadlandsAccessoryState() { }
}
