package org.slavicmyths.znakharstvo;

import java.util.*;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.combat.CombatTargeting;
import org.slavicmyths.registry.ModItems;

public final class ZnakharStaff extends Item {
    private static final String KEY="ZnakharStaffCharges";
    private static final int CAPACITY=10;
    public enum Kind {
        HEAL("heal","Посох исцеления"),
        CLEANSE("cleanse","Посох очищения"),
        VITALITY("vitality","Посох жизненной силы");
        final String id,name;
        Kind(String id,String name){this.id=id;this.name=name;}
    }
    private final Kind kind;
    ZnakharStaff(Kind kind){super(new Properties().stacksTo(1).rarity(Rarity.RARE));this.kind=kind;}
    public static void register(Map<String,DeferredHolder<Item,Item>> items){
        for(var kind:Kind.values())items.put("staff_"+kind.id,ModItems.ITEMS.register("znakhar_staff_"+kind.id,()->new ZnakharStaff(kind)));
    }
    private static int charges(ItemStack s){return Math.max(0,Math.min(CAPACITY,s.getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag().getInt(KEY)));}
    private static void charges(ItemStack s,int value){CompoundTag tag=s.getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag();tag.putInt(KEY,Math.max(0,Math.min(CAPACITY,value)));s.set(DataComponents.CUSTOM_DATA,CustomData.of(tag));}
    @Override public Component getName(ItemStack stack){return Component.translatableWithFallback("item.slavicmyths.znakhar_staff_"+kind.id,kind.name);}
    @Override public void appendHoverText(ItemStack s,TooltipContext c,List<Component> lines,TooltipFlag f){
        lines.add(Component.literal("Заряды: "+charges(s)+"/"+CAPACITY).withStyle(ChatFormatting.AQUA));
        lines.add(Component.literal("Shift+ПКМ с подходящим зарядом в другой руке."));
        lines.add(Component.literal("ПКМ — на себя; ПКМ по союзнику — на союзника."));
    }
    @Override public InteractionResultHolder<ItemStack> use(Level level,Player player,InteractionHand hand){
        ItemStack staff=player.getItemInHand(hand);
        if(player.isSpectator())return InteractionResultHolder.fail(staff);
        ItemStack charge=player.getItemInHand(hand==InteractionHand.MAIN_HAND?InteractionHand.OFF_HAND:InteractionHand.MAIN_HAND);
        if(player.isShiftKeyDown()){
            if(!charge.is(ZnakharContent.item("charge_"+kind.id))||charges(staff)>=CAPACITY)return InteractionResultHolder.fail(staff);
            if(!level.isClientSide){
                int amount=Math.min(CAPACITY-charges(staff),charge.getCount());
                charges(staff,charges(staff)+amount);
                if(!player.getAbilities().instabuild)charge.shrink(amount);
                player.getInventory().setChanged();
            }
            return InteractionResultHolder.sidedSuccess(staff,level.isClientSide);
        }
        if(charges(staff)==0||player.getCooldowns().isOnCooldown(this))return InteractionResultHolder.fail(staff);
        if(!level.isClientSide&&player instanceof ServerPlayer p&&!cast(p,p,staff))return InteractionResultHolder.fail(staff);
        return InteractionResultHolder.sidedSuccess(staff,level.isClientSide);
    }
    @Override public InteractionResult interactLivingEntity(ItemStack staff,Player player,LivingEntity target,InteractionHand hand){
        if(player.isSpectator()||player.isShiftKeyDown()||charges(staff)==0||player.getCooldowns().isOnCooldown(this))return InteractionResult.PASS;
        if(!target.isAlive()||target.isSpectator()||target.getType().is(CombatTargeting.BOSS)||target.getType().is(CombatTargeting.PROXY)||CombatTargeting.isHostileTo(player,target))return InteractionResult.FAIL;
        if(!player.level().isClientSide&&player instanceof ServerPlayer p&&!cast(p,target,staff))return InteractionResult.FAIL;
        return InteractionResult.sidedSuccess(player.level().isClientSide);
    }
    private boolean cast(ServerPlayer p,LivingEntity target,ItemStack staff){
        if(charges(staff)==0||p.getCooldowns().isOnCooldown(this)||!target.isAlive()||p.distanceToSqr(target)>25)return false;
        switch(kind){
            case HEAL -> {if(target.getHealth()>=target.getMaxHealth())return false;target.heal(8F);}
            case CLEANSE -> {
                boolean removed=false;
                for(var a:List.copyOf(target.getActiveEffects()))if(a.getEffect().value().getCategory()==MobEffectCategory.HARMFUL&&a.getEffect().unwrapKey().map(k->k.location().getNamespace().equals("minecraft")).orElse(false)){
                    target.removeEffect(a.getEffect());removed=true;
                }
                if(!removed)return false;
            }
            case VITALITY -> {
                var old=target.getEffect(MobEffects.HEALTH_BOOST);
                if(old!=null&&(old.getAmplifier()>0||old.getDuration()>=2400))return false;
                target.addEffect(new MobEffectInstance(MobEffects.HEALTH_BOOST,2400,0));
            }
        }
        charges(staff,charges(staff)-1);p.getInventory().setChanged();p.getCooldowns().addCooldown(this,60);
        p.serverLevel().sendParticles(ParticleTypes.HAPPY_VILLAGER,target.getX(),target.getY()+target.getBbHeight()*.6,target.getZ(),16,.3,.4,.3,.03);
        return true;
    }
}
