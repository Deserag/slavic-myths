package org.slavicmyths.content.accessories.bauk;
import org.slavicmyths.posad.boss.*;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import org.slavicmyths.registry.ModItems;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

/** Server-authoritative equipment modifiers for the Bauk cloak. */
@EventBusSubscriber(modid="slavicmyths")
public final class BaukCloakItem extends Item implements ICurioItem {


    public BaukCloakItem(Properties properties) { super(properties.stacksTo(1)); }
    @Override public boolean canEquip(SlotContext context, ItemStack stack) { return "charm".equals(context.identifier()); }

    @Override public void onEquip(SlotContext context, ItemStack previous, ItemStack stack) {
        if (!context.entity().level().isClientSide) updateHealth(context.entity(), true);
    }
    @Override public void onUnequip(SlotContext context, ItemStack next, ItemStack stack) {
        if (!context.entity().level().isClientSide && !next.is(this)) updateHealth(context.entity(), false);
    }
    @Override public void curioTick(SlotContext context, ItemStack stack) {
        if (!context.entity().level().isClientSide && context.entity().tickCount % 20 == 0) updateHealth(context.entity(), worn(context.entity()));
    }
    @Override public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        lines.add(Component.translatable("item.slavicmyths.bauk_cloak.effect").withStyle(ChatFormatting.GRAY));
    }

    private static boolean worn(LivingEntity entity) {return BaukCloakItemEffects.worn(entity);}
    private static void updateHealth(LivingEntity entity, boolean enabled) {BaukCloakItemEffects.updateHealth(entity,enabled);}
    @SubscribeEvent public static void tick(PlayerTickEvent.Post event) {BaukCloakItemEffects.tick(event);}
    @SubscribeEvent public static void onDamage(LivingDamageEvent.Pre event) {BaukCloakItemEffects.onDamage(event);}
}
