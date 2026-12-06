package org.slavicmyths.content.accessories;
import org.slavicmyths.content.accessories.AccessoryDefinitions;
import org.slavicmyths.content.accessories.TradeDiscountSession;
import org.slavicmyths.content.accessories.*;
import java.util.*;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.trading.*;
import net.minecraft.world.inventory.MerchantMenu;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.*;
import net.neoforged.neoforge.event.entity.living.*;
import net.neoforged.neoforge.event.tick.*;
import net.neoforged.neoforge.event.village.*;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.content.accessories.FolkAccessoryItem;
import org.slavicmyths.registry.ModItems;
import org.slavicmyths.combat.CreatureProperties;
import static org.slavicmyths.content.accessories.PeacefulAccessories.*;
import static org.slavicmyths.content.accessories.PeacefulAccessoryEffects.*;

/** Family-internal saved-state/clock access; facade retains event wiring. */
final class PeacefulAccessoryState {
static final String BRED="PeacefulBreedBonus";
    private PeacefulAccessoryState() { }
}
