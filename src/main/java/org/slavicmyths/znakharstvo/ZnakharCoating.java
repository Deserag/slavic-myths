package org.slavicmyths.znakharstvo;

import java.util.List;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import org.slavicmyths.rpg.Abilities;
import org.slavicmyths.rpg.RuneRework;

@EventBusSubscriber(modid="slavicmyths")
public final class ZnakharCoating extends Item {
    private static final String KEY = "SlavicZnakharCoating";
    private static final int HITS = 10;
    private static final long TICKS = 3600;
    enum Kind {
        POISON("poison", "Мешочек обычного яда"),
        PARALYSIS("paralysis", "Мешочек парализующего яда"),
        WEAKNESS("weakness", "Мешочек ослабляющего яда");
        final String id, name;
        Kind(String id, String name) { this.id=id; this.name=name; }
        static Kind byId(String id) { for (Kind k:values()) if (k.id.equals(id)) return k; return null; }
    }
    private final Kind kind;
    ZnakharCoating(Kind kind) { super(new Properties().stacksTo(16)); this.kind=kind; }
    @Override public Component getName(ItemStack stack) {
        return Component.translatableWithFallback("item.slavicmyths.znakhar_coating_"+kind.id,kind.name);
    }
    @Override public void appendHoverText(ItemStack stack, TooltipContext context,List<Component> lines,TooltipFlag flags) {
        lines.add(Component.translatableWithFallback("znakharstvo.slavicmyths.coating.use","Возьмите оружие в другую руку и нажмите ПКМ."));
        lines.add(Component.translatableWithFallback("znakharstvo.slavicmyths.coating.limits","10 попаданий или 3 мин."));
    }
    private static CompoundTag data(ItemStack stack) { return stack.getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag(); }
    private static void write(ItemStack stack,CompoundTag coating) {
        CompoundTag tag=data(stack);
        if (coating==null) tag.remove(KEY); else tag.put(KEY,coating);
        if (tag.isEmpty()) stack.remove(DataComponents.CUSTOM_DATA); else stack.set(DataComponents.CUSTOM_DATA,CustomData.of(tag));
    }
    private static boolean weapon(ItemStack stack) {
        return !stack.isEmpty() && (RuneRework.melee(stack) || stack.getItem() instanceof SwordItem || stack.getItem() instanceof AxeItem);
    }
    @Override public InteractionResultHolder<ItemStack> use(Level level,Player player,InteractionHand hand) {
        ItemStack bag=player.getItemInHand(hand);
        ItemStack weapon=player.getItemInHand(hand==InteractionHand.MAIN_HAND?InteractionHand.OFF_HAND:InteractionHand.MAIN_HAND);
        if (!weapon(weapon) || weapon.getCount()!=1 || player.isSpectator()) return InteractionResultHolder.fail(bag);
        if (!level.isClientSide && player instanceof ServerPlayer p) {
            CompoundTag old=data(weapon).getCompound(KEY);
            long now=p.serverLevel().getGameTime();
            if (old.getLong("Until")>now && old.getInt("Hits")>0) {
                p.displayClientMessage(Component.translatableWithFallback("znakharstvo.slavicmyths.coating.active","На оружии уже есть действующее покрытие."),true);
                return InteractionResultHolder.fail(bag);
            }
            CompoundTag coating=new CompoundTag();
            coating.putString("Kind",kind.id); coating.putInt("Hits",HITS); coating.putLong("Until",now+TICKS);
            write(weapon,coating);
            if (!p.getAbilities().instabuild) bag.shrink(1);
            p.getCooldowns().addCooldown(this,20);
            p.displayClientMessage(Component.translatableWithFallback("znakharstvo.slavicmyths.coating.applied","Покрытие нанесено: %s",kind.name),true);
        }
        return InteractionResultHolder.sidedSuccess(bag,level.isClientSide);
    }
    @SubscribeEvent public static void hit(LivingDamageEvent.Post event) {
        if (event.getNewDamage()<=0 || !event.getSource().is(DamageTypes.PLAYER_ATTACK)
            || !(event.getSource().getDirectEntity() instanceof ServerPlayer player)) return;
        var target=event.getEntity();
        if (!target.isAlive() || !Abilities.canHit(player,target)) return;
        ItemStack weapon=player.getMainHandItem();
        if (!weapon(weapon)) return;
        CompoundTag tag=data(weapon);
        if (!tag.contains(KEY)) return;
        CompoundTag coating=tag.getCompound(KEY);
        Kind kind=Kind.byId(coating.getString("Kind"));
        int remaining=coating.getInt("Hits");
        if (kind==null || remaining<=0 || coating.getLong("Until")<=player.serverLevel().getGameTime()) {
            write(weapon,null); return;
        }
        MobEffectInstance effect=switch(kind) {
            case POISON -> new MobEffectInstance(MobEffects.POISON,100,0);
            case PARALYSIS -> new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,80,1);
            case WEAKNESS -> new MobEffectInstance(MobEffects.WEAKNESS,120,0);
        };
        target.addEffect(effect,player);
        if (--remaining<=0) write(weapon,null);
        else { coating.putInt("Hits",remaining);write(weapon,coating); }
    }
    @EventBusSubscriber(modid="slavicmyths",value=net.neoforged.api.distmarker.Dist.CLIENT)
    public static final class Tooltip {
        @SubscribeEvent public static void tooltip(net.neoforged.neoforge.event.entity.player.ItemTooltipEvent event) {
            if (event.getEntity()==null) return;
            CompoundTag coating=data(event.getItemStack()).getCompound(KEY);
            Kind kind=Kind.byId(coating.getString("Kind"));
            long ticks=coating.getLong("Until")-event.getEntity().level().getGameTime();
            if (kind!=null && ticks>0 && coating.getInt("Hits")>0)
                event.getToolTip().add(Component.translatableWithFallback("znakharstvo.slavicmyths.coating.tooltip","%s: %s ударов, %s сек.",kind.name,coating.getInt("Hits"),(ticks+19)/20));
        }
    }
}
