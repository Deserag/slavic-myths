package org.slavicmyths.content.runes.marine;
import org.slavicmyths.content.weapons.marine.PharaohkaTrident;

import org.slavicmyths.content.armor.marine.MarineArmor;
import java.util.List;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import org.slavicmyths.rpg.Abilities;
import org.slavicmyths.content.runes.Runes;
import static org.slavicmyths.content.runes.marine.MarineRunes.supports;

/** Server effect execution; original facade retains all subscriber wiring and callback entry points. */
final class MarineRuneEffects {
    private static final ResourceLocation WALK =
        ResourceLocation.fromNamespaceAndPath("slavicmyths", MarineRuneDefinition.WALK_MODIFIER);

    private static final ResourceLocation SWIM =
        ResourceLocation.fromNamespaceAndPath("slavicmyths", MarineRuneDefinition.SWIM_MODIFIER);

    private static final String VISION = MarineRuneDefinition.VISION_KEY;

    private static final String STORM_CD = MarineRuneDefinition.STORM_READY_KEY;

    private static final int VISION_TICKS = MarineRuneDefinition.VISION_TICKS;

    private static final int STORM_TICKS = MarineRuneDefinition.STORM_COOLDOWN_TICKS;

    private static boolean installed(ServerPlayer player, String id) {
        for (EquipmentSlot slot : List.of(EquipmentSlot.HEAD, EquipmentSlot.CHEST,
                EquipmentSlot.LEGS, EquipmentSlot.FEET)) {
            ItemStack item = player.getItemBySlot(slot);
            if (supports(item, id) && Runes.has(item, id)) return true;
        }
        ItemStack hand = player.getMainHandItem();
        return supports(hand, id) && Runes.has(hand, id);
    }

    private static void modifier(AttributeInstance attr, ResourceLocation id, boolean active, double bonus) {
        if (attr == null) return;
        if (!active) {
            if (attr.getModifier(id) != null) attr.removeModifier(id);
        } else if (attr.getModifier(id) == null) {
            attr.addTransientModifier(new AttributeModifier(id, bonus,
                AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        }
    }

    private static void removeVision(ServerPlayer player) {
        if (!player.getPersistentData().getBoolean(VISION)) return;
        var active = player.getEffect(MobEffects.NIGHT_VISION);
        if (active != null && active.getAmplifier() == 0
                && active.getDuration() <= VISION_TICKS && active.isAmbient() && !active.isVisible())
            player.removeEffect(MobEffects.NIGHT_VISION);
        player.getPersistentData().remove(VISION);
    }

    static void apply(ServerPlayer player, boolean wet, boolean underwater) {
        boolean tide = wet && installed(player, "tide");
        modifier(player.getAttribute(Attributes.MOVEMENT_SPEED), WALK, tide, MarineRuneDefinition.WALK_BONUS);
        modifier(player.getAttribute(NeoForgeMod.SWIM_SPEED), SWIM, tide, MarineRuneDefinition.SWIM_BONUS);
        // The four-piece suit already owns underwater potions; don't override them.
        if (!underwater || MarineArmor.full(player) || !installed(player, "abyss")) {
            removeVision(player);
            return;
        }
        player.setAirSupply(player.getMaxAirSupply());
        var active = player.getEffect(MobEffects.NIGHT_VISION);
        if (active == null) {
            player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, VISION_TICKS, 0, true, false, true));
            player.getPersistentData().putBoolean(VISION, true);
        } else if (player.getPersistentData().getBoolean(VISION) && active.getAmplifier() == 0
                && active.getDuration() < MarineRuneDefinition.VISION_REFRESH_BELOW)
            player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, VISION_TICKS, 0, true, false, true));
    }

    public static void tick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        boolean wet = player.isAlive() && !player.isSpectator() && player.isInWaterOrBubble();
        apply(player, wet, wet && player.isEyeInFluid(FluidTags.WATER));
    }

    private static void clear(ServerPlayer player) {
        modifier(player.getAttribute(Attributes.MOVEMENT_SPEED), WALK, false, 0);
        modifier(player.getAttribute(NeoForgeMod.SWIM_SPEED), SWIM, false, 0);
        removeVision(player);
        player.getPersistentData().remove(STORM_CD);
    }

    public static void logout(PlayerEvent.PlayerLoggedOutEvent e) {
        if (e.getEntity() instanceof ServerPlayer p) clear(p);
    }

    public static void respawn(PlayerEvent.PlayerRespawnEvent e) {
        if (e.getEntity() instanceof ServerPlayer p) clear(p);
    }

    public static void dimension(PlayerEvent.PlayerChangedDimensionEvent e) {
        if (e.getEntity() instanceof ServerPlayer p) clear(p);
    }

    static boolean discharge(ServerPlayer attacker, LivingEntity victim) {
        if (!attacker.isAlive() || !victim.isAlive() || !Abilities.canHit(attacker, victim)) return false;
        ItemStack hand = attacker.getMainHandItem();
        if (!supports(hand, "storm") || !Runes.has(hand, "storm")) return false;
        long now = attacker.serverLevel().getGameTime();
        if (attacker.getPersistentData().getLong(STORM_CD) > now) return false;
        attacker.getPersistentData().putLong(STORM_CD, now + STORM_TICKS);
        ServerLevel world = attacker.serverLevel();
        int jumped = 0;
        for (LivingEntity other : world.getEntitiesOfClass(LivingEntity.class,
                victim.getBoundingBox().inflate(MarineRuneDefinition.CHAIN_RADIUS), e -> e != victim && e != attacker && e.isAlive())) {
            if (!Abilities.canHit(attacker, other)) continue;
            other.hurt(attacker.damageSources().magic(), MarineRuneDefinition.CHAIN_DAMAGE);
            if (++jumped >= MarineRuneDefinition.CHAIN_TARGET_LIMIT) break;
        }
        world.sendParticles(ParticleTypes.ELECTRIC_SPARK, victim.getX(), victim.getEyeY(),
            victim.getZ(), 15, .45, .45, .45, .08);
        return true;
    }

    public static void melee(LivingDamageEvent.Pre e) {
        if (e.getNewDamage() <= 0 || !e.getSource().is(DamageTypes.PLAYER_ATTACK)
                || !(e.getSource().getDirectEntity() instanceof ServerPlayer player)) return;
        // Add to the original server damage calculation; a second hurt() here would be
        // suppressed by vanilla post-hit invulnerability frames.
        if (discharge(player, e.getEntity())) e.setNewDamage(e.getNewDamage() + MarineRuneDefinition.DIRECT_DAMAGE);
    }
    private MarineRuneEffects() {}
}
