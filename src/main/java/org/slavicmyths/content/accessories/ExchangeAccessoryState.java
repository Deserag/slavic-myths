package org.slavicmyths.content.accessories;
import org.slavicmyths.content.accessories.AccessoryDefinitions;
import org.slavicmyths.content.accessories.EarlyAccessories;
import org.slavicmyths.content.accessories.ExchangeAccessoryMenu;
import org.slavicmyths.content.accessories.*;
import java.util.*;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.*;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.*;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.ProjectileImpactEvent;
import net.neoforged.neoforge.event.entity.living.*;
import net.neoforged.neoforge.event.tick.*;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.combat.CombatTargeting;
import org.slavicmyths.content.accessories.FolkAccessoryItem;
import org.slavicmyths.registry.ModItems;
import org.slavicmyths.rpg.PathData;
import org.slavicmyths.rpg.classes.ClassControl;
import static org.slavicmyths.content.accessories.ExchangeAccessories.*;
import static org.slavicmyths.content.accessories.ExchangeAccessoryEffects.*;

/** Family-internal saved-state/clock access; facade retains event wiring. */
final class ExchangeAccessoryState {
static final String P="ExchangeAccessory";

static final ThreadLocal<Boolean> SHARED=ThreadLocal.withInitial(()->false);

static final Set<String> SECONDARY=Set.of("reward_reflection","rune_echo","rune_execute","rune_cost","cut","rare_bleeding","wolf_cut","bad_blood","morova_plague","death_mark","auka_frost_blood","solar_burn","poison","wither","on_fire","in_fire","thorns");

static long now(Entity e){return e.getServer()==null?e.level().getGameTime():e.getServer().overworld().getGameTime();}

static net.minecraft.nbt.CompoundTag state(Player p){return PathData.data(p);}

static boolean ready(ServerPlayer p,String id){return now(p)>=state(p).getLong(P+id);}

static void cooldown(ServerPlayer p,String id,int ticks){state(p).putLong(P+id,now(p)+ticks);}
    private ExchangeAccessoryState() { }
}
