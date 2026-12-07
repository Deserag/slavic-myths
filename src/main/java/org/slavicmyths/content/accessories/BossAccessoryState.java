package org.slavicmyths.content.accessories;
import org.slavicmyths.content.accessories.AccessoryDefinitions;
import org.slavicmyths.content.accessories.EarlyAccessories;
import org.slavicmyths.content.accessories.MilitiaAccessories;
import org.slavicmyths.content.accessories.*;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.*;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.*;
import net.minecraft.world.item.enchantment.*;
import net.minecraft.world.level.*;
import net.minecraft.world.phys.*;
import net.minecraft.util.Mth;
import net.neoforged.bus.api.*;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.*;
import net.neoforged.neoforge.event.tick.*;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.combat.CombatTargeting;
import org.slavicmyths.content.accessories.FolkAccessoryItem;
import org.slavicmyths.registry.ModItems;
import org.slavicmyths.rewards.RewardEvents;
import org.slavicmyths.rewards.RewardLedger;
import static org.slavicmyths.content.accessories.BossAccessories.*;
import static org.slavicmyths.content.accessories.BossAccessoryEffects.*;

/** Family-internal saved-state/clock access; facade retains event wiring. */
final class BossAccessoryState {
static final String PREFIX="BossAccessory";

static final String BURN_OWNER=PREFIX+"BurnOwner",BURN_DOUBLE=PREFIX+"BurnDouble";

static final String COUNTER=PREFIX+"Counter",COUNTER_UNTIL=PREFIX+"CounterUntil";

static final Map<LivingEntity,SuppressedHit> SUPPRESSED_HITS=new WeakHashMap<>();

static final Set<String> DOT=Set.of("cut","rare_bleeding","wolf_cut","bad_blood","morova_plague","death_mark","auka_frost_blood","wither","poison");

static final Set<String> COLD=Set.of("freeze","morozko_frost","morozko_aura","morozko_stream","morozko_mirror","morozko_icicle_damage","winter_frostbite","auka_frost");

static final Set<String> WIND=Set.of("wind","wind_gust","podvey_wind","wind_wave");

static final Set<String> WATER=Set.of("water","water_jet","water_magic","guardian_water","kupala_water");

static final Set<String> STORM=Set.of("lightning_bolt","lightningBolt","gorynych_storm","storm_strike","rune_lightning");

static final Set<String> MOR=Set.of("gorynych_mor","serpent_hill_mor","mor_bolt","mor_block","morova_plague");

static long now(ServerLevel l){return l.getServer().overworld().getGameTime();}

static long now(ServerPlayer p){return now(p.serverLevel());}

static net.minecraft.nbt.CompoundTag state(ServerPlayer p){return org.slavicmyths.rpg.PathData.data(p);}
    private BossAccessoryState() { }
}
