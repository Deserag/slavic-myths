package org.slavicmyths.content.weapons.marine;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.event.entity.living.*;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import org.slavicmyths.combat.CombatTargeting;
import org.slavicmyths.combat.IndependentWeaponCooldowns;
import org.slavicmyths.combat.WeaponInputHandler;
import org.slavicmyths.content.accessories.marine.SeaLordCrownEffects;
import org.slavicmyths.registry.ModEffects;
import org.slavicmyths.rpg.PathData;

/** Four support-only actions: no attack damage, no consumable cost. */
@EventBusSubscriber(modid="slavicmyths")
public final class SevenSeasStaff extends Item implements WeaponInputHandler {
    public static final String CONTROL="seven_seas_control", HEAL=IndependentWeaponCooldowns.HEALING_STAFF;
    private static final String AURA_END="SevenSeasAuraEnd",AURA_NEXT="SevenSeasAuraNext",AURA_DIM="SevenSeasAuraDimension",PULSE="SevenSeasPulseReady";
    private static final int SELF_CD=300,PRISON_CD=500,TIDE_CD=400,AURA_CD=900,AURA_TICKS=300,PULSE_TICKS=60;
    private static final double AURA_RADIUS=8;
    public SevenSeasStaff(){super(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC));}
    @Override public Component getName(ItemStack stack){return Component.translatable(getDescriptionId()).withStyle(ChatFormatting.GOLD);}
    @Override public void appendHoverText(ItemStack s,TooltipContext c,List<Component> lines,TooltipFlag f){
        for(String skill:List.of("heal","prison","tide","aura"))
            lines.add(Component.translatable("item.slavicmyths.seven_seas_staff."+skill).withStyle(ChatFormatting.AQUA));
        lines.add(Component.translatable("item.slavicmyths.healing_staff.shared").withStyle(ChatFormatting.GRAY));
    }
    @Override public boolean intercepts(Action action){return true;}
    private static long now(ServerPlayer p){return p.serverLevel().getGameTime();}
    private static boolean legal(ServerPlayer p,LivingEntity t){
        return t!=p&&t.isAlive()&&!(t instanceof Player)&&!t.isSpectator()
            &&CombatTargeting.canControl(p,t)&&CombatTargeting.isHostileTo(p,t)&&p.hasLineOfSight(t);
    }
    private static LivingEntity aim(ServerPlayer p,double range){
        Vec3 eye=p.getEyePosition(),end=eye.add(p.getLookAngle().scale(range));
        LivingEntity best=null;double distance=range*range;
        for(var target:p.serverLevel().getEntitiesOfClass(LivingEntity.class,new AABB(eye,end).inflate(1),e->legal(p,e))){
            var hit=target.getBoundingBox().inflate(.4).clip(eye,end);
            if(hit.isPresent()&&eye.distanceToSqr(hit.get())<distance){best=target;distance=eye.distanceToSqr(hit.get());}
        }
        return best;
    }
    private static boolean resistant(LivingEntity e){return e.getType().is(CombatTargeting.BOSS)||CombatTargeting.controlResistant(e);}
    private static boolean auraActive(ServerPlayer p,long time){
        var data=PathData.data(p);
        return p.isAlive()&&!p.isSpectator()&&data.getLong(AURA_END)>=time&&data.getLong(AURA_END)>0
            &&data.getString(AURA_DIM).equals(p.level().dimension().location().toString());
    }
    private static boolean ally(ServerPlayer p,LivingEntity t){
        return t.isAlive()&&!t.isSpectator()&&p.level()==t.level()&&p.distanceToSqr(t)<=AURA_RADIUS*AURA_RADIUS
            &&(p==t||!t.getType().is(CombatTargeting.BOSS)
                &&CombatTargeting.relation(p,t,CombatTargeting.Context.AREA)==CombatTargeting.Relation.ALLY);
    }
    @Override public void onWeaponAction(ServerPlayer p,ItemStack held,Action action){
        if(!p.isAlive()||p.isSpectator()||p.getMainHandItem()!=held||held.getItem()!=this||p.isShiftKeyDown()!=action.shifted())return;
        String ledger=action==Action.LEFT_CLICK||action==Action.SHIFT_RIGHT_CLICK?HEAL:CONTROL;
        boolean alternate=action.shifted();
        if(!IndependentWeaponCooldowns.ready(p,ledger,alternate))return;
        int duration;
        switch(action){
            case LEFT_CLICK -> {
                if(p.getHealth()>=p.getMaxHealth())return;
                p.heal(8F);duration=SELF_CD;
                p.serverLevel().sendParticles(ParticleTypes.HEART,p.getX(),p.getY()+1,p.getZ(),10,.4,.6,.4,.02);
            }
            case RIGHT_CLICK -> {
                var target=aim(p,20);
                if(target==null||!legal(p,target)||!target.addEffect(new MobEffectInstance(ModEffects.SEVEN_SEAS_PRISON,resistant(target)?40:100,0),p))return;
                duration=PRISON_CD;
            }
            case SHIFT_LEFT_CLICK -> {
                tide(p);duration=TIDE_CD;
            }
            case SHIFT_RIGHT_CLICK -> {
                var data=PathData.data(p);long n=now(p);
                data.putLong(AURA_END,n+AURA_TICKS);data.putLong(AURA_NEXT,n+PULSE_TICKS);
                data.putString(AURA_DIM,p.level().dimension().location().toString());
                ring(p);duration=AURA_CD;
            }
            default -> {return;}
        }
        IndependentWeaponCooldowns.start(p,held,ledger,alternate,duration);
    }
    private static void tide(ServerPlayer p){
        Vec3 origin=p.getEyePosition(),forward=p.getLookAngle().normalize();
        for(var target:p.serverLevel().getEntitiesOfClass(LivingEntity.class,p.getBoundingBox().inflate(15),e->legal(p,e))){
            Vec3 delta=target.getBoundingBox().getCenter().subtract(origin);double projection=delta.dot(forward);
            if(projection<0||projection>15||delta.subtract(forward.scale(projection)).lengthSqr()>16)continue;
            target.addEffect(new MobEffectInstance(ModEffects.SEVEN_SEAS_SLOW,160,resistant(target)?0:1),p);
        }
        Vec3 side=forward.cross(new Vec3(0,1,0)).normalize();
        if(side.lengthSqr()<.001)side=new Vec3(1,0,0);
        for(int distance=1;distance<=15;distance+=2)for(int width=-4;width<=4;width++){
            Vec3 at=origin.add(forward.scale(distance)).add(side.scale(width));
            p.serverLevel().sendParticles(ParticleTypes.SPLASH,at.x,at.y,at.z,2,.15,.25,.15,.02);
        }
    }
    private static void ring(ServerPlayer p){
        for(int i=0;i<32;i++){
            double a=2*Math.PI*i/32;
            p.serverLevel().sendParticles(ParticleTypes.BUBBLE_POP,p.getX()+AURA_RADIUS*Math.cos(a),p.getY()+.25,p.getZ()+AURA_RADIUS*Math.sin(a),1,.05,.12,.05,0);
        }
        p.serverLevel().sendParticles(ParticleTypes.HEART,p.getX(),p.getY()+1,p.getZ(),3,.4,.4,.4,.01);
    }
    private static void clearAura(ServerPlayer p){
        var d=PathData.data(p);d.remove(AURA_END);d.remove(AURA_NEXT);d.remove(AURA_DIM);
    }
    @SubscribeEvent public static void tick(PlayerTickEvent.Post event){
        if(!(event.getEntity() instanceof ServerPlayer p))return;
        var d=PathData.data(p);if(!d.contains(AURA_END))return;
        long n=now(p);
        if(!auraActive(p,n)){clearAura(p);return;}
        if(n%10==0)ring(p);
        if(n<d.getLong(AURA_NEXT))return;
        d.putLong(AURA_NEXT,n+PULSE_TICKS);
        pulse(p,n);
        for(var t:p.serverLevel().getEntitiesOfClass(LivingEntity.class,p.getBoundingBox().inflate(AURA_RADIUS),e->e!=p&&ally(p,e)))pulse(t,n);
    }
    private static void pulse(LivingEntity t,long n){
        if(t.getHealth()>=t.getMaxHealth())return;
        var state=t.getPersistentData();
        if(state.getLong(PULSE)>n)return;
        state.putLong(PULSE,n+PULSE_TICKS);
        t.heal(1F);
    }
    @SubscribeEvent public static void heal(LivingHealEvent event){
        LivingEntity t=event.getEntity();if(!(t.level() instanceof ServerLevel w)||event.getAmount()<=0)return;
        float bonus=SeaLordCrownEffects.wears(t)?.15F:0F;
        for(var p:w.players())if(auraActive(p,now(p))&&ally(p,t)){bonus+=.30F;break;}
        if(bonus>0)event.setAmount(event.getAmount()*(1F+bonus));
    }
    @SubscribeEvent public static void noMelee(LivingIncomingDamageEvent event){
        if(event.getSource().is(DamageTypes.PLAYER_ATTACK)&&event.getSource().getDirectEntity() instanceof ServerPlayer p
            &&p.getMainHandItem().getItem() instanceof SevenSeasStaff)event.setCanceled(true);
    }
    @SubscribeEvent public static void death(LivingDeathEvent event){if(event.getEntity() instanceof ServerPlayer p)clearAura(p);}
    @SubscribeEvent public static void logout(PlayerEvent.PlayerLoggedOutEvent e){if(e.getEntity() instanceof ServerPlayer p)clearAura(p);}
    @SubscribeEvent public static void dimension(PlayerEvent.PlayerChangedDimensionEvent e){if(e.getEntity() instanceof ServerPlayer p)clearAura(p);}
    private static ResourceLocation id(String key){return ResourceLocation.fromNamespaceAndPath("slavicmyths",key);}
    public static final class PrisonEffect extends MobEffect {
        public PrisonEffect(){
            super(MobEffectCategory.HARMFUL,0x27C9DF);
            addAttributeModifier(Attributes.MOVEMENT_SPEED,id("seven_seas_prison_speed"),-1,AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
            addAttributeModifier(NeoForgeMod.SWIM_SPEED,id("seven_seas_prison_swim"),-1,AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        }
        @Override public boolean shouldApplyEffectTickThisTick(int duration,int amplifier){return true;}
        @Override public boolean applyEffectTick(LivingEntity e,int amplifier){
            if(e.level() instanceof ServerLevel w){
                if(!resistant(e)){
                    var v=e.getDeltaMovement();e.setDeltaMovement(0,Math.min(0,v.y),0);
                    if(e instanceof Mob mob)mob.getNavigation().stop();
                }
                if(e.tickCount%5==0){
                    double radius=Math.max(.6,e.getBbWidth()*.65),height=Math.max(.8,e.getBbHeight()*.6);
                    var center=e.getBoundingBox().getCenter();
                    for(int i=0;i<16;i++){
                        double a=2*Math.PI*i/16;
                        for(double y:new double[]{-.65,0,.65}){
                            double r=radius*Math.sqrt(1-y*y);
                            w.sendParticles(ParticleTypes.BUBBLE_POP,center.x+r*Math.cos(a),center.y+y*height,center.z+r*Math.sin(a),1,0,0,0,0);
                        }
                    }
                }
            }
            return true;
        }
    }
    public static final class TideEffect extends MobEffect {
        public TideEffect(){
            super(MobEffectCategory.HARMFUL,0x2388B4);
            addAttributeModifier(Attributes.MOVEMENT_SPEED,id("seven_seas_tide_speed"),-.30,AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
            addAttributeModifier(NeoForgeMod.SWIM_SPEED,id("seven_seas_tide_swim"),-.30,AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        }
    }
}
