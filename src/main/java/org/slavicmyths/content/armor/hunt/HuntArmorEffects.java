package org.slavicmyths.content.armor.hunt;

import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.*;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.*;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

@EventBusSubscriber(modid="slavicmyths")
public final class HuntArmorEffects {
    private static final ResourceLocation SPEED = HuntArmor.id("hunt_set_speed");
    private static final TagKey<DamageType> FROST = TagKey.create(Registries.DAMAGE_TYPE,HuntArmor.id("snow_armor_frost"));
    // Entity identity, never shared between players and never saved to NBT.
    private static final Map<LivingEntity,Integer> BURNS = new WeakHashMap<>();

    private static void refresh(LivingEntity wearer) {
        if (!HuntArmor.active() || wearer.level().isClientSide) return;
        var full = HuntArmor.fullSet(wearer);
        var speed = wearer.getAttribute(Attributes.MOVEMENT_SPEED);
        double amount = HuntArmorRules.speed(full, wearer.level().isNight());
        if (speed != null) {
            if (amount > 0 && speed.getModifier(SPEED) == null)
                speed.addTransientModifier(new AttributeModifier(SPEED, amount, AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
            else if (amount == 0 && speed.getModifier(SPEED) != null) speed.removeModifier(SPEED);
        }
        if (full == HuntArmorRules.FIRE_SERPENT) wearer.setRemainingFireTicks(0);
        if (full == HuntArmorRules.NORTH_HUNTER) wearer.setTicksFrozen(0);
        if (full == HuntArmorRules.HEARTH_GUARDIAN) {
            int remaining = wearer.getRemainingFireTicks();
            int reduced = HuntArmorRules.burnTicks(remaining, BURNS.getOrDefault(wearer,0));
            if (remaining != reduced) wearer.setRemainingFireTicks(reduced);
            BURNS.put(wearer,reduced);
        } else BURNS.remove(wearer);
        if (wearer.getHealth() > wearer.getMaxHealth()) wearer.setHealth(wearer.getMaxHealth());
    }
    @SubscribeEvent public static void tick(PlayerTickEvent.Post event) { refresh(event.getEntity()); }
    @SubscribeEvent public static void equip(LivingEquipmentChangeEvent event) { refresh(event.getEntity()); }
    @SubscribeEvent public static void logout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (!HuntArmor.active()) return;
        var wearer = event.getEntity();
        BURNS.remove(wearer);
        var speed = wearer.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed != null) speed.removeModifier(SPEED);
    }
    @SubscribeEvent public static void damage(LivingIncomingDamageEvent event) {
        if (!HuntArmor.active() || event.getEntity().level().isClientSide) return;
        var full = HuntArmor.fullSet(event.getEntity());
        var source = event.getSource();
        float multiplier = HuntArmorRules.damageMultiplier(full, source.is(DamageTypeTags.IS_FIRE),
                source.is(DamageTypeTags.IS_FALL), source.is(DamageTypeTags.IS_FREEZING) || source.is(FROST));
        if (multiplier == 0F) event.setCanceled(true);
        else if (multiplier != 1F) event.setAmount(event.getAmount()*multiplier);
    }
    private HuntArmorEffects() {}
}
