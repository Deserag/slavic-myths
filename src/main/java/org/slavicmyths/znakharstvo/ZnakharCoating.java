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
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import org.slavicmyths.rpg.Abilities;
import org.slavicmyths.content.runes.RuneRework;

@EventBusSubscriber(modid="slavicmyths")
public final class ZnakharCoating extends Item {
    private static final String KEY = "SlavicZnakharCoating";
    private static final int[] HITS = {10,25,50};
    private static final long[] TICKS = {3600,7200,14400};
    private static final String NECROTIC_UNTIL="SlavicZnakharNecroticUntil";
    enum Kind {
        POISON("poison", "Мешочек обычного яда"),
        PARALYSIS("paralysis", "Мешочек парализующего яда"),
        WEAKNESS("weakness", "Мешочек ослабляющего яда"),
        NECROTIC("necrotic", "Некротический яд"),
        SLEEP("sleep", "Сонный яд"),
        MOR("mor", "Моровой яд"),
        BLEED("bleed", "Кровоточащий состав"),
        EXHAUSTION("exhaustion", "Истощающий яд"),
        FROST("frost", "Морозный состав");
        final String id, name;
        Kind(String id, String name) { this.id=id; this.name=name; }
        static Kind byId(String id) { for (Kind k:values()) if (k.id.equals(id)) return k; return null; }
    }
    private final Kind kind;
    private final int tier;
    ZnakharCoating(Kind kind) {this(kind,1);}
    ZnakharCoating(Kind kind,int tier) { super(new Properties().stacksTo(16).rarity(tier>=3?Rarity.EPIC:tier==2?Rarity.RARE:Rarity.UNCOMMON)); this.kind=kind; this.tier=Math.clamp(tier,1,3); }
    @Override public Component getName(ItemStack stack) {
        String id="coating_"+kind.id+(tier==1?"":"_"+tier);
        return ZnakharCatalog.name(id,Component.translatableWithFallback("item.slavicmyths.znakhar_"+id,kind.name+(tier==1?"":" "+(tier==2?"II":"III"))));
    }
    @Override public void appendHoverText(ItemStack stack, TooltipContext context,List<Component> lines,TooltipFlag flags) {
        lines.add(Component.literal("ПКМ составом по оружию в инвентаре."));
        lines.add(Component.literal("Или держите оружие в другой руке и нажмите ПКМ."));
        lines.add(Component.literal("Расходуется при нанесении."));
        lines.add(Component.translatableWithFallback("znakharstvo.slavicmyths.coating.limits.dynamic","%s попаданий или %s мин.",HITS[tier-1],TICKS[tier-1]/1200));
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
        if (!weapon(weapon) || weapon.getCount()!=1 || player.isSpectator() || player.getCooldowns().isOnCooldown(this)) return InteractionResultHolder.fail(bag);
        if(player instanceof ServerPlayer p&&!apply(p,bag,weapon))return InteractionResultHolder.fail(bag);
        return InteractionResultHolder.sidedSuccess(bag,level.isClientSide);
    }
    @Override public boolean overrideStackedOnOther(ItemStack bag,Slot slot,ClickAction action,Player player){
        if(action!=ClickAction.SECONDARY||!weapon(slot.getItem())||slot.container!=player.getInventory()
            ||!slot.mayPickup(player)||!slot.mayPlace(slot.getItem())||player.isSpectator())return false;
        if(player instanceof ServerPlayer p&&apply(p,bag,slot.getItem()))slot.setChanged();
        return true;
    }
    private boolean apply(ServerPlayer p,ItemStack bag,ItemStack weapon){
        if(bag.isEmpty()||weapon.getCount()!=1||p.getCooldowns().isOnCooldown(this))return false;
        long now=p.serverLevel().getServer().overworld().getGameTime();
        CompoundTag old=data(weapon).getCompound(KEY);
        if(old.getLong("Until")>now&&old.getInt("Hits")>0){
            p.displayClientMessage(Component.translatableWithFallback("znakharstvo.slavicmyths.coating.active","На оружии уже есть действующее покрытие."),true);
            return false;
        }
        CompoundTag coating=new CompoundTag();
        coating.putString("Kind",kind.id);coating.putInt("Hits",HITS[tier-1]);coating.putLong("Until",now+TICKS[tier-1]);
        write(weapon,coating);
        if(!p.getAbilities().instabuild)bag.shrink(1);
        p.getInventory().setChanged();p.getCooldowns().addCooldown(this,20);
        ZnakharFeedback.sound(p,false);
        p.displayClientMessage(Component.translatableWithFallback("znakharstvo.slavicmyths.coating.applied","Покрытие нанесено: %s",kind.name),true);
        return true;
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
        if (kind==null || remaining<=0 || coating.getLong("Until")<=player.serverLevel().getServer().overworld().getGameTime()) {
            write(weapon,null); return;
        }
        boolean control=org.slavicmyths.combat.CombatTargeting.canControl(player,target);
        switch(kind) {
            case POISON -> target.addEffect(new MobEffectInstance(MobEffects.POISON,100,0),player);
            case PARALYSIS -> {if(control)target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,80,1),player);}
            case WEAKNESS -> target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS,120,0),player);
            case NECROTIC -> {
                target.getPersistentData().putLong(NECROTIC_UNTIL,player.serverLevel().getGameTime()+160);
                target.addEffect(new MobEffectInstance(MobEffects.WITHER,80,0),player);
            }
            case SLEEP -> {if(control){target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,60,3),player);target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS,100,1),player);}}
            case MOR -> {
                target.addEffect(new MobEffectInstance(MobEffects.POISON,120,0),player);
                for(var nearby:player.serverLevel().getEntitiesOfClass(net.minecraft.world.entity.LivingEntity.class,target.getBoundingBox().inflate(3),
                    t->t!=target&&t.distanceToSqr(target)<=9&&org.slavicmyths.combat.CombatTargeting.isHostileCombatTarget(player,t)&&org.slavicmyths.combat.CombatTargeting.canAttack(player,t,org.slavicmyths.combat.CombatTargeting.Context.AREA)))
                    nearby.addEffect(new MobEffectInstance(MobEffects.POISON,80,0),player);
            }
            case BLEED -> org.slavicmyths.combat.CutEffect.apply(player,target);
            case EXHAUSTION -> {
                if(target instanceof Player victim)victim.causeFoodExhaustion(4F);
                else target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS,80,0),player);
            }
            case FROST -> {if(control){target.setTicksFrozen(Math.max(target.getTicksFrozen(),140));target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,60,1),player);}}
        }
        if (--remaining<=0) write(weapon,null);
        else { coating.putInt("Hits",remaining);write(weapon,coating); }
    }
    @SubscribeEvent public static void healing(net.neoforged.neoforge.event.entity.living.LivingHealEvent event) {
        var entity=event.getEntity();
        if(!entity.level().isClientSide&&entity.getPersistentData().getLong(NECROTIC_UNTIL)>entity.level().getGameTime())event.setAmount(event.getAmount()*.5F);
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
