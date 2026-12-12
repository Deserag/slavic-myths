package org.slavicmyths.content.accessories.marine;
import org.slavicmyths.marine.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.registry.ModItems;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

/** Seven Curios-only rewards; inventory and hand alone never enable a passive effect. */
@EventBusSubscriber(modid = "slavicmyths")
public final class MarineAccessories {
    private static final Map<String, String> SLOTS = MarineAccessoryDefinition.SLOTS;
    private static final Map<String, DeferredHolder<Item, Item>> ITEMS = new LinkedHashMap<>();
    public static final DeferredHolder<Item, Item> TIDE_RING = register(MarineAccessoryDefinition.TIDE_RING.itemId());
    public static final DeferredHolder<Item, Item> ABYSS_NECKLACE = register(MarineAccessoryDefinition.ABYSS_NECKLACE.itemId());
    public static final DeferredHolder<Item, Item> STORM_BRACELET = register(MarineAccessoryDefinition.STORM_BRACELET.itemId());
    public static final DeferredHolder<Item, Item> TAILWIND_FEATHER = register(MarineAccessoryDefinition.TAILWIND_FEATHER.itemId());
    public static final DeferredHolder<Item, Item> TSAR_PIKE_BELT = register(MarineAccessoryDefinition.TSAR_PIKE_BELT.itemId());
    public static final DeferredHolder<Item, Item> ZHELVA_AMULET = register(MarineAccessoryDefinition.ZHELVA_AMULET.itemId());
    public static final DeferredHolder<Item, Item> SEA_LORD_CROWN = register(MarineAccessoryDefinition.SEA_LORD_CROWN.itemId());






    static ResourceLocation key(String name) {
        return ResourceLocation.fromNamespaceAndPath("slavicmyths", name);
    }
    private static DeferredHolder<Item, Item> register(String name) {
        DeferredHolder<Item, Item> item = ModItems.ITEMS.register(name,
            () -> new Wearable(name, SLOTS.get(name)));
        ITEMS.put(name, item);
        return item;
    }
    public static void init() {}
    public static boolean wears(LivingEntity entity, String name) {
        DeferredHolder<Item, Item> item = ITEMS.get(name);
        if (item == null) return false;
        return CuriosApi.getCuriosInventory(entity).map(handler ->
            handler.findCurios(stack -> stack.is(item.get())).stream()
                .anyMatch(found -> found.slotContext().identifier().equals(SLOTS.get(name))))
            .orElse(false);
    }

    private static final class Wearable extends Item implements ICurioItem {
        private final String slot;
        private final boolean legendary;
        private Wearable(String name, String slot) {
            super(new Item.Properties().stacksTo(1).rarity(name.equals("sea_lord_crown")?Rarity.EPIC:Rarity.RARE));
            this.slot = slot;this.legendary=name.equals("sea_lord_crown");
        }
        @Override public Component getName(ItemStack stack){
            return legendary?Component.translatable(getDescriptionId()).withStyle(ChatFormatting.GOLD):super.getName(stack);
        }
        @Override public boolean canEquip(SlotContext context, ItemStack stack) {
            return context.identifier().equals(slot);
        }
        @Override public void appendHoverText(ItemStack stack, TooltipContext context,
                List<Component> lines, TooltipFlag flags) {
            super.appendHoverText(stack, context, lines, flags);
            lines.add(Component.translatable(stack.getDescriptionId() + ".desc")
                .withStyle(ChatFormatting.AQUA));
        }
    }



    static void apply(ServerPlayer player) {MarineAccessoryEffects.apply(player);}



    @SubscribeEvent public static void tick(PlayerTickEvent.Post event) {MarineAccessoryEffects.tick(event);}

    public static void dash(ServerPlayer player) {MarineAccessoryEffects.dash(player);}

    @SubscribeEvent public static void damage(LivingDamageEvent.Pre event) {MarineAccessoryEffects.damage(event);}

    @SubscribeEvent public static void logout(PlayerEvent.PlayerLoggedOutEvent event) {MarineAccessoryEffects.logout(event);}
    @SubscribeEvent public static void dimension(PlayerEvent.PlayerChangedDimensionEvent event) {MarineAccessoryEffects.dimension(event);}
    @SubscribeEvent public static void respawn(PlayerEvent.PlayerRespawnEvent event) {MarineAccessoryEffects.respawn(event);}
    private MarineAccessories() {}
}
