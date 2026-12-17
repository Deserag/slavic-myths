package org.slavicmyths.znakharstvo;

import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;

public final class ZnakharItem extends Item {
    private final String id, name;
    private final ZnakharContent.Effect effect;
    private final int power, duration;
    private final boolean bottle;
    private static final int[] VITAL_SECONDS = {180, 360, 720, 1440};
    ZnakharItem(String id, String name, ZnakharContent.Effect effect, int power, int duration, boolean bottle) {
        super(new Properties().stacksTo(effect == null ? 64 : 16).rarity(ZnakharCatalog.rarity(id)));
        this.id = id; this.name = name; this.effect = effect; this.power = power; this.duration = duration; this.bottle = bottle;
    }
    @Override public Component getName(ItemStack stack) {
        return ZnakharCatalog.name(id,Component.translatableWithFallback("item.slavicmyths.znakhar_" + id, name));
    }
    @Override public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (effect == null || player.isSpectator() || player.getCooldowns().isOnCooldown(this)) return InteractionResultHolder.pass(stack);
        if (!level.isClientSide) {
            switch (effect) {
                case VITAL -> {
                    var existing = player.getEffect(MobEffects.HEALTH_BOOST);
                    if (existing != null && existing.getAmplifier() > power - 1) return InteractionResultHolder.fail(stack);
                    if (existing != null && existing.getAmplifier() == power - 1 && existing.getDuration() >= VITAL_SECONDS[duration-1]*20)
                        return InteractionResultHolder.fail(stack);
                    player.addEffect(new MobEffectInstance(MobEffects.HEALTH_BOOST, VITAL_SECONDS[duration-1]*20, power-1));
                }
                case HEAL -> {
                    if(player.getHealth()>=player.getMaxHealth())return InteractionResultHolder.fail(stack);
                    float before=player.getHealth();
                    player.heal(6F);
                    if(player.getHealth()<=before)return InteractionResultHolder.fail(stack);
                }
                case FOOD -> {
                    var food=player.getFoodData();
                    if(food.getFoodLevel()>=20&&food.getSaturationLevel()>=20F)return InteractionResultHolder.fail(stack);
                    food.eat(6,.6F);
                }
                case CLEANSE -> {
                    // Do not bypass boss-specific curses or mandatory encounter mechanics.
                    boolean removed=player.removeEffect(MobEffects.POISON);
                    removed|=player.removeEffect(MobEffects.WEAKNESS);
                    removed|=player.removeEffect(MobEffects.MOVEMENT_SLOWDOWN);
                    if(!removed)return InteractionResultHolder.fail(stack);
                }
                case GUARD -> player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, bottle?2400:400, 0));
                case SWIFT -> {
                    player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, bottle?2400:400, 0));
                    player.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, bottle?2400:400, 0));
                }
                case WARM -> { player.setTicksFrozen(0); player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 400, 0)); }
                case STRENGTH -> player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 2400, 0));
            }
            ZnakharFeedback.burst(player,switch(effect){
                case HEAL -> ZnakharFeedback.Tone.HEAL;
                case CLEANSE -> ZnakharFeedback.Tone.CLEANSE;
                case VITAL -> ZnakharFeedback.Tone.VITAL;
                default -> ZnakharFeedback.Tone.HERBAL;
            });
            ZnakharFeedback.sound(player,bottle);
            player.getCooldowns().addCooldown(this, 40);
            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
                if (bottle) { ItemStack empty = new ItemStack(ZnakharContent.item("clay_vessel")); if (!player.getInventory().add(empty)) player.drop(empty, false); }
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
    @Override public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        if (effect == ZnakharContent.Effect.VITAL) {
            lines.add(Component.literal("Максимум здоровья: +" + (power * 2) + " сердец"));
            lines.add(Component.literal("Длительность: " + VITAL_SECONDS[duration-1]/60 + " мин."));
        }
    }
}
