package org.slavicmyths.znakharstvo;

import java.util.*;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import net.minecraft.world.phys.*;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import org.slavicmyths.combat.CombatTargeting;

@EventBusSubscriber(modid="slavicmyths")
public final class ZnakharSpecial {
    private static final String CIRCLE="ZnakharCircleUntil",CIRCLE_READY="ZnakharCircleReady";
    private static final String REFLECT_USED="ZnakharReflectUsed",REFLECT_READY="ZnakharReflectReady";
    private static final int CIRCLE_TICKS=300,CIRCLE_COOLDOWN=600,REFLECT_COOLDOWN=12000;
    private static long now(ServerPlayer p){return p.serverLevel().getServer().overworld().getGameTime();}
    private static CompoundTag persisted(Player p){
        var root=p.getPersistentData();
        if(!root.contains(Player.PERSISTED_NBT_TAG,10))root.put(Player.PERSISTED_NBT_TAG,new CompoundTag());
        return root.getCompound(Player.PERSISTED_NBT_TAG);
    }
    private static boolean allowed(ServerPlayer p,LivingEntity target){
        return target!=p&&!CombatTargeting.sceneProtected(target)&&!target.getType().is(CombatTargeting.PROXY)
            &&CombatTargeting.canAttack(p,target,CombatTargeting.Context.AREA);
    }
    private static boolean control(ServerPlayer p,LivingEntity t){
        return CombatTargeting.canControl(p,t)&&!CombatTargeting.controlResistant(t)&&!t.getType().is(CombatTargeting.BOSS);
    }
    public static final class ProtectionPowder extends Item {
        ProtectionPowder(){super(new Properties().stacksTo(16).rarity(Rarity.RARE));}
        @Override public Component getName(ItemStack s){return ZnakharCatalog.name("powder_protection",Component.translatableWithFallback("item.slavicmyths.znakhar_powder_protection","Порошок защитного круга"));}
        @Override public void appendHoverText(ItemStack s,TooltipContext c,List<Component> lines,TooltipFlag f){
            lines.add(Component.literal("ПКМ: защитный круг радиусом 3 блока на 15 сек."));
            lines.add(Component.literal("Внутри: слабость, слепота, яд и замедление."));
            lines.add(Component.literal("Владелец: сила, ночное зрение, регенерация, скорость."));
            lines.add(Component.literal("Одноразовый · перезарядка 30 сек.").withStyle(ChatFormatting.GRAY));
        }
        @Override public InteractionResultHolder<ItemStack> use(Level level,Player player,InteractionHand hand){
            ItemStack stack=player.getItemInHand(hand);
            if(player.isSpectator()||player.getCooldowns().isOnCooldown(this))return InteractionResultHolder.fail(stack);
            if(player instanceof ServerPlayer p){
                long n=now(p);if(persisted(p).getLong(CIRCLE_READY)>n)return InteractionResultHolder.fail(stack);
                p.getPersistentData().putLong(CIRCLE,n+CIRCLE_TICKS);
                persisted(p).putLong(CIRCLE_READY,n+CIRCLE_COOLDOWN);
                if(!p.getAbilities().instabuild)stack.shrink(1);
                p.getCooldowns().addCooldown(this,CIRCLE_COOLDOWN);
                p.playSound(SoundEvents.ENCHANTMENT_TABLE_USE,1F,1F);
                pulse(p);
            }
            return InteractionResultHolder.sidedSuccess(stack,level.isClientSide);
        }
    }
    private static void pulse(ServerPlayer p){
        p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST,40,0,true,false,true));
        p.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION,240,0,true,false,true));
        if(!p.hasEffect(MobEffects.REGENERATION))p.addEffect(new MobEffectInstance(MobEffects.REGENERATION,60,0,true,false,true));
        p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED,40,0,true,false,true));
        for(var t:p.serverLevel().getEntitiesOfClass(LivingEntity.class,p.getBoundingBox().inflate(3),
            e->allowed(p,e)&&p.distanceToSqr(e)<=9)){
            t.addEffect(new MobEffectInstance(MobEffects.WEAKNESS,40,0),p);
            // Let poison count down rather than resetting its damage interval every pulse.
            if(!t.hasEffect(MobEffects.POISON))t.addEffect(new MobEffectInstance(MobEffects.POISON,60,0),p);
            if(control(p,t)){
                t.addEffect(new MobEffectInstance(MobEffects.BLINDNESS,40,0),p);
                t.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,40,0),p);
            }
        }
    }
    @SubscribeEvent public static void tick(PlayerTickEvent.Post e){
        if(!(e.getEntity() instanceof ServerPlayer p)||!p.isAlive()||p.isSpectator())return;
        long n=now(p),end=p.getPersistentData().getLong(CIRCLE);
        if(p.tickCount%20==0){
            syncCooldown(p,"staff_reflection",persisted(p).getLong(REFLECT_READY),n,REFLECT_COOLDOWN);
            syncCooldown(p,"powder_protection",persisted(p).getLong(CIRCLE_READY),n,CIRCLE_COOLDOWN);
        }
        if(end<=n){if(end!=0)p.getPersistentData().remove(CIRCLE);return;}
        if(p.tickCount%10==0)pulse(p);
        if(p.tickCount%5==0){
            for(int i=0;i<32;i++){
                double a=2*Math.PI*i/32;
                p.serverLevel().sendParticles(i%4==0?ParticleTypes.END_ROD:ParticleTypes.HAPPY_VILLAGER,
                    p.getX()+3*Math.cos(a),p.getY()+.12,p.getZ()+3*Math.sin(a),1,0,0,0,0);
            }
        }
    }
    private static void syncCooldown(ServerPlayer p,String id,long end,long now,int max){
        if(end<=now)return;
        Item item=ZnakharContent.item(id);
        if(!p.getCooldowns().isOnCooldown(item))p.getCooldowns().addCooldown(item,(int)Math.min(max,end-now));
    }
    public static final class ReflectionStaff extends Item {
        ReflectionStaff(){super(new Properties().stacksTo(1).rarity(Rarity.EPIC));}
        @Override public Component getName(ItemStack s){return ZnakharCatalog.name("staff_reflection",Component.translatableWithFallback("item.slavicmyths.znakhar_staff_reflection","Посох обратного наговора"));}
        @Override public void appendHoverText(ItemStack s,TooltipContext c,List<Component> lines,TooltipFlag f){
            lines.add(Component.literal("Наведитесь на врага и нажмите ПКМ (до 12 блоков)."));
            lines.add(Component.literal("Переносит один вредный эффект с владельца на цель."));
            lines.add(Component.literal("Длительность ×2, сила сохраняется."));
            lines.add(Component.literal("3 успешных переноса · перезарядка 10 мин.").withStyle(ChatFormatting.GOLD));
        }
        @Override public InteractionResultHolder<ItemStack> use(Level level,Player player,InteractionHand hand){
            ItemStack s=player.getItemInHand(hand);
            if(player.isSpectator()||player.getCooldowns().isOnCooldown(this))return InteractionResultHolder.fail(s);
            if(player instanceof ServerPlayer p){
                CompoundTag data=persisted(p);long n=now(p),end=data.getLong(REFLECT_READY);
                if(end>n){p.getCooldowns().addCooldown(this,(int)Math.min(REFLECT_COOLDOWN,end-n));p.displayClientMessage(Component.literal("Перезарядка: "+((end-n+19)/20)+" сек."),true);return InteractionResultHolder.fail(s);}
                Vec3 from=p.getEyePosition(),to=from.add(p.getLookAngle().scale(12));
                var block=level.clip(new ClipContext(from,to,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,p));
                if(block.getType()!=HitResult.Type.MISS)to=block.getLocation();
                var hit=ProjectileUtil.getEntityHitResult(p.serverLevel(),p,from,to,new AABB(from,to).inflate(1),e->e instanceof LivingEntity l&&l!=p&&l.isAlive(),.05F);
                if(hit==null||!(hit.getEntity() instanceof LivingEntity target)||!allowed(p,target)||!control(p,target))return InteractionResultHolder.fail(s);
                var effects=new ArrayList<>(p.getActiveEffects());
                effects.sort(Comparator.comparingInt(MobEffectInstance::getDuration).reversed());
                for(var effect:effects){
                    if(effect.getEffect().value().getCategory()!=MobEffectCategory.HARMFUL||effect.getDuration()<=0)continue;
                    // Do not turn mandatory modded encounter curses into a cleansing exploit.
                    if(!effect.getEffect().unwrapKey().map(k->k.location().getNamespace().equals("minecraft")).orElse(false))continue;
                    int duration=(int)Math.min(Integer.MAX_VALUE,(long)effect.getDuration()*2);
                    if(!target.addEffect(new MobEffectInstance(effect.getEffect(),duration,effect.getAmplifier(),effect.isAmbient(),effect.isVisible(),effect.showIcon()),p))continue;
                    p.removeEffect(effect.getEffect());
                    int used=Math.max(0,data.getInt(REFLECT_USED))+1;
                    if(used>=3){data.putInt(REFLECT_USED,0);data.putLong(REFLECT_READY,n+REFLECT_COOLDOWN);p.getCooldowns().addCooldown(this,REFLECT_COOLDOWN);}
                    else {data.putInt(REFLECT_USED,used);p.getCooldowns().addCooldown(this,20);}
                    p.serverLevel().sendParticles(ParticleTypes.WITCH,target.getX(),target.getY()+1,target.getZ(),24,.4,.7,.4,.03);
                    p.displayClientMessage(Component.literal(used>=3?"Наговор перенесён. Перезарядка 10 мин.":"Наговор перенесён. Осталось: "+(3-used)),true);
                    return InteractionResultHolder.success(s);
                }
                p.displayClientMessage(Component.literal("Нет подходящего вредного эффекта для переноса."),true);
                return InteractionResultHolder.fail(s);
            }
            return InteractionResultHolder.sidedSuccess(s,level.isClientSide);
        }
    }
    private ZnakharSpecial(){}
}
