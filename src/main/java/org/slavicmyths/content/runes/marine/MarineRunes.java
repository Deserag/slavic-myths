package org.slavicmyths.content.runes.marine;
import org.slavicmyths.content.armor.marine.MarineArmor;
import org.slavicmyths.content.weapons.marine.PharaohkaTrident;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.TridentItem;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.registry.ModItems;
import org.slavicmyths.content.runes.RuneDefinition;

/** Uses the existing ItemState rune sockets, installation and removal UI. */
@EventBusSubscriber(modid = "slavicmyths")
public final class MarineRunes {
    public static final DeferredHolder<Item, Item> TIDE = register(MarineRuneDefinition.TIDE.id());
    public static final DeferredHolder<Item, Item> ABYSS = register(MarineRuneDefinition.ABYSS.id());
    public static final DeferredHolder<Item, Item> STORM = register(MarineRuneDefinition.STORM.id());

    private static DeferredHolder<Item, Item> register(String id) {
        return ModItems.ITEMS.register("rune_" + id, () -> new Item(new Item.Properties().rarity(Rarity.RARE)) {
            @Override public void appendHoverText(ItemStack stack, TooltipContext context,
                    List<Component> lines, TooltipFlag flags) {
                super.appendHoverText(stack, context, lines, flags);
                for (Component line : RuneDefinition.ALL.get(id).tooltip())
                    lines.add(line.copy().withStyle(ChatFormatting.AQUA));
            }
        });
    }
    public static void init() {}
    public static boolean marine(String id) {
        return MarineRuneDefinition.contains(id);
    }
    public static boolean supports(ItemStack item, String id) {
        if (!marine(id) || item.isEmpty()) return false;
        if (item.getItem() instanceof MarineArmor.Piece) return !id.equals("storm");
        if (item.is(PharaohkaTrident.ITEM.get())) return true;
        return item.getItem() instanceof TridentItem && !id.equals("abyss");
    }
    public static Component description(String id) {
        return Component.translatable("item.slavicmyths.rune_" + id + ".desc");
    }

    /** Deterministic gameplay update also used by isolated headless GameTests. */
    static void apply(ServerPlayer player, boolean wet, boolean underwater) {
        MarineRuneEffects.apply(player, wet, underwater);
    }
    @SubscribeEvent public static void tick(PlayerTickEvent.Post event) {
        MarineRuneEffects.tick(event);
    }

    @SubscribeEvent public static void logout(PlayerEvent.PlayerLoggedOutEvent e) {
        MarineRuneEffects.logout(e);
    }
    @SubscribeEvent public static void respawn(PlayerEvent.PlayerRespawnEvent e) {
        MarineRuneEffects.respawn(e);
    }
    @SubscribeEvent public static void dimension(PlayerEvent.PlayerChangedDimensionEvent e) {
        MarineRuneEffects.dimension(e);
    }
    /** Server-only shock wave: +2 direct hit damage in Pre, up to two magic chain hits, every eight seconds. */
    static boolean discharge(ServerPlayer attacker, LivingEntity victim) {
        return MarineRuneEffects.discharge(attacker, victim);
    }
    @SubscribeEvent public static void melee(LivingDamageEvent.Pre e) {
        MarineRuneEffects.melee(e);
    }
    private MarineRunes() {}
}
