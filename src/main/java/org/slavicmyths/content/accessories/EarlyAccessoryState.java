package org.slavicmyths.content.accessories;
import org.slavicmyths.content.accessories.AccessoryDefinitions;
import org.slavicmyths.content.accessories.*;
import java.util.*;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.ThrownTrident;
import net.minecraft.world.item.*;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.*;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.content.accessories.FolkAccessoryItem;
import org.slavicmyths.registry.ModItems;
import static org.slavicmyths.content.accessories.EarlyAccessories.*;
import static org.slavicmyths.content.accessories.EarlyAccessoryEffects.*;

/** Family-internal saved-state/clock access; facade retains event wiring. */
final class EarlyAccessoryState {
static long now(ServerPlayer p){return p.serverLevel().getServer().overworld().getGameTime();}
    private EarlyAccessoryState() { }
}
