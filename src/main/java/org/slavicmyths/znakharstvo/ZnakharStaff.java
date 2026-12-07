package org.slavicmyths.znakharstvo;

import java.util.List;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;

public final class ZnakharStaff extends Item {
    private static final String KEY = "SlavicZnakharCharges";
    private static final int CAPACITY = 10;
    enum Kind {
        HEAL("heal", "Посох исцеления"),
        CLEANSE("cleanse", "Посох очищения"),
        VITAL("vital", "Посох жизненной силы");
        final String id, name;
        Kind(String id, String name) {this.id=id;this.name=name;}
    }
    private final Kind kind;
    ZnakharStaff(Kind kind) {super(new Properties().stacksTo(1).rarity(Rarity.RARE));this.kind=kind;}
    private static int charges(ItemStack s) {
        return Math.clamp(s.getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag().getInt(KEY),0,CAPACITY);
    }
    private static void setCharges(ItemStack s,int n) {
        CustomData.update(DataComponents.CUSTOM_DATA,s,tag->tag.putInt(KEY,Math.clamp(n,0,CAPACITY)));
    }
    @Override public Component getName(ItemStack stack) {
        return ZnakharCatalog.name("staff_"+kind.id,Component.translatableWithFallback("item.slavicmyths.znakhar_staff_"+kind.id,kind.name));
    }
    @Override public void appendHoverText(ItemStack s,TooltipContext c,List<Component> lines,TooltipFlag f) {
        lines.add(Component.translatableWithFallback("znakharstvo.slavicmyths.staff.charges","Заряды: %s/%s",charges(s),CAPACITY));
        lines.add(Component.translatableWithFallback("znakharstvo.slavicmyths.staff.use","ПКМ: применить. Заряд в другой руке: заправить."));
    }
    private boolean useful(Player p) {
        return switch(kind) {
            case HEAL -> p.getHealth()<p.getMaxHealth();
            case CLEANSE -> p.hasEffect(MobEffects.POISON)||p.hasEffect(MobEffects.WEAKNESS)||p.hasEffect(MobEffects.MOVEMENT_SLOWDOWN);
            case VITAL -> !p.hasEffect(MobEffects.HEALTH_BOOST);
        };
    }
    private void apply(Player p) {
        switch(kind) {
            case HEAL -> p.heal(6F);
            case CLEANSE -> {p.removeEffect(MobEffects.POISON);p.removeEffect(MobEffects.WEAKNESS);p.removeEffect(MobEffects.MOVEMENT_SLOWDOWN);}
            case VITAL -> p.addEffect(new MobEffectInstance(MobEffects.HEALTH_BOOST,1200,0));
        }
    }
    @Override public InteractionResultHolder<ItemStack> use(Level level,Player player,InteractionHand hand) {
        ItemStack staff=player.getItemInHand(hand);
        if(player.isSpectator()||player.getCooldowns().isOnCooldown(this))return InteractionResultHolder.fail(staff);
        ItemStack other=player.getItemInHand(hand==InteractionHand.MAIN_HAND?InteractionHand.OFF_HAND:InteractionHand.MAIN_HAND);
        if(other.is(ZnakharContent.item("charge_"+kind.id))) {
            int amount=Math.min(CAPACITY-charges(staff),other.getCount());
            if(amount<=0)return InteractionResultHolder.fail(staff);
            if(!level.isClientSide){setCharges(staff,charges(staff)+amount);if(!player.getAbilities().instabuild)other.shrink(amount);}
            return InteractionResultHolder.sidedSuccess(staff,level.isClientSide);
        }
        if(charges(staff)==0&&!player.getAbilities().instabuild)return InteractionResultHolder.fail(staff);
        if(!level.isClientSide){
            // Only self and explicitly allied players; no arbitrary neutral or hostile targets.
            var targets=level.getEntitiesOfClass(Player.class,player.getBoundingBox().inflate(5),p->p.isAlive()&&!p.isSpectator()&&(p==player||player.isAlliedTo(p))&&player.distanceToSqr(p)<=25&&useful(p));
            boolean used=false;
            if(useful(player)){apply(player);used=true;}
            for(Player p:targets)if(p!=player){apply(p);used=true;}
            if(!used)return InteractionResultHolder.fail(staff);
            if(!player.getAbilities().instabuild)setCharges(staff,charges(staff)-1);
            int duration=player instanceof net.minecraft.server.level.ServerPlayer serverPlayer?org.slavicmyths.content.accessories.ExchangeAccessories.skillCooldown(serverPlayer,"znakhar_staff_"+kind.id,true,100):100;
            player.getCooldowns().addCooldown(this,duration);
        }
        return InteractionResultHolder.sidedSuccess(staff,level.isClientSide);
    }
}
