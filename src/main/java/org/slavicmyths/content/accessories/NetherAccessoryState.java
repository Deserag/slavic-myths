package org.slavicmyths.content.accessories;
import org.slavicmyths.content.accessories.AccessoryDefinitions;
import org.slavicmyths.content.accessories.*;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.*;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.*;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.*;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.combat.CombatTargeting;
import org.slavicmyths.combat.MythDamageSources;
import org.slavicmyths.content.accessories.FolkAccessoryItem;
import org.slavicmyths.entity.boss.nether.halls.ShadowDecoy;
import org.slavicmyths.registry.ModItems;
import org.slavicmyths.rpg.PathData;
import org.slavicmyths.rpg.classes.ClassControl;
import static org.slavicmyths.content.accessories.NetherAccessories.*;
import static org.slavicmyths.content.accessories.NetherAccessoryEffects.*;

/** Family-internal saved-state/clock access; facade retains event wiring. */
final class NetherAccessoryState {
static final Map<String,String> DROPS=Map.of("bone_crawler","bone_spike_necklace","ash_spirit","ash_headband","pekelnik","pekelnik_headband","heat_salamander","salamander_belt","sheptun","whisper_necklace","griboshmyg","spore_charm");

static final String P="NetherAccessory";

static final Set<String> SECONDARY=Set.of("reward_reflection","rune_echo","rune_execute","rune_cost","cut","rare_bleeding","wolf_cut","bad_blood","morova_plague","death_mark","auka_frost_blood","solar_burn","poison","wither","on_fire","in_fire","thorns","nether_accessory_blast");

static long now(ServerPlayer p){return p.serverLevel().getServer().overworld().getGameTime();}

static net.minecraft.nbt.CompoundTag state(ServerPlayer p){return PathData.data(p);}

static boolean ready(ServerPlayer p,String id){return state(p).getLong(P+id)<=now(p);}

static void cooldown(ServerPlayer p,String id,int ticks){state(p).putLong(P+id,now(p)+ticks);}
    private NetherAccessoryState() { }
}
