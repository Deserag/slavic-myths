package org.slavicmyths.content.accessories.znakharstvo;
import org.slavicmyths.znakharstvo.*;
import java.util.*;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.CustomData;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.*;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.combat.CombatTargeting;
import org.slavicmyths.registry.ModItems;
import top.theillusivec4.curios.api.CuriosApi;
import static org.slavicmyths.content.accessories.znakharstvo.ZnakharJewelry.*;
import static org.slavicmyths.content.accessories.znakharstvo.ZnakharJewelryEffects.*;

/** Family-internal saved-state/clock access; facade retains event wiring. */
final class ZnakharJewelryState {
static long now(ServerPlayer p){return p.serverLevel().getServer().overworld().getGameTime();}

static net.minecraft.nbt.CompoundTag state(ServerPlayer p){
        var root=p.getPersistentData();
        if(!root.contains(Player.PERSISTED_NBT_TAG,10))root.put(Player.PERSISTED_NBT_TAG,new net.minecraft.nbt.CompoundTag());
        return root.getCompound(Player.PERSISTED_NBT_TAG);
    }

static boolean ready(ServerPlayer p,Kind k){return now(p)>=state(p).getLong(PREFIX+k.id);}

static void spend(ServerPlayer p,Kind k,int ticks){state(p).putLong(PREFIX+k.id,now(p)+ticks);}
    private ZnakharJewelryState() { }
}
