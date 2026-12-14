package org.slavicmyths.content.weapons.winter;

import org.slavicmyths.content.accessories.winter.RegionalWinterAccessories;


import static org.slavicmyths.content.weapons.winter.WinterAbilityTuning.*;
import org.slavicmyths.combat.WeaponInputHandler.Action;

import org.slavicmyths.entity.boss.winter.morozko.FrostHazard;
import org.slavicmyths.entity.boss.winter.morozko.FrostShard;


import java.util.List;
import java.util.UUID;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.phys.*;
import org.slavicmyths.combat.*;
import org.slavicmyths.icequeen.*;
import org.slavicmyths.morozko.*;
import org.slavicmyths.rpg.PathData;

/** Server execution for the winter legendary weapon definitions. */
final class WinterLegendSkills {
    private static final String MODE=WinterWeaponState.STAFF_MODE;
    private static final String CAST=WinterWeaponState.SILENCE_CAST, HITS=WinterWeaponState.SILENCE_HITS, CAST_UNTIL=WinterWeaponState.SILENCE_CAST_UNTIL;
    private static final String MARK=WinterWeaponState.SILENCE_MARK, MARK_UNTIL=WinterWeaponState.SILENCE_MARK_UNTIL;
    static boolean staffMode(ItemStack stack){
        return stack.getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag().getBoolean(MODE);
    }
    private static void toggle(ItemStack stack){
        var data=stack.getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag();
        data.putBoolean(MODE,!data.getBoolean(MODE));stack.set(DataComponents.CUSTOM_DATA,CustomData.of(data));
    }
    private static long now(ServerPlayer p){return p.server.overworld().getGameTime();}
    private static WinterWeaponSpec spec(boolean queen){return queen?WinterWeaponSpec.QUEEN:WinterWeaponSpec.SILENCE_SWORD;}
    private static String key(boolean queen,Action action,boolean staff){return spec(queen).cooldownKey(action.spec(),staff);}
    private static boolean ready(boolean queen,ServerPlayer p,Action action,boolean staff){return PathData.data(p).getLong(key(queen,action,staff))<=now(p);}
    private static void charge(boolean queen,ServerPlayer p,ItemStack stack,Action action,boolean staff){
        int ticks=org.slavicmyths.content.accessories.ExchangeAccessories.skillCooldown(p,key(queen,action,staff),staff,spec(queen).cooldownTicks(action.spec(),staff));
        PathData.data(p).putLong(key(queen,action,staff),now(p)+org.slavicmyths.content.armor.end.EndArmorEffects.weaponCooldown(p,ticks));
        if(!p.hasInfiniteMaterials())stack.hurtAndBreak(1,p,EquipmentSlot.MAINHAND);
        p.swing(InteractionHand.MAIN_HAND,true);
    }
    private static boolean legal(ServerPlayer p,LivingEntity t){
        return CombatTargeting.canAttack(p,t,CombatTargeting.Context.DIRECT)&&p.hasLineOfSight(t);
    }
    private static LivingEntity aim(ServerPlayer p,double reach){
        Vec3 eye=p.getEyePosition(),end=eye.add(p.getLookAngle().scale(reach));
        return p.serverLevel().getEntitiesOfClass(LivingEntity.class,p.getBoundingBox().expandTowards(p.getLookAngle().scale(reach)).inflate(1),
                t->legal(p,t)&&t.getBoundingBox().inflate(.25).clip(eye,end).isPresent())
                .stream().min(java.util.Comparator.comparingDouble(t->FrostWorld.bboxDistance(eye,t.getBoundingBox()))).orElse(null);
    }
    private static void damage(ServerPlayer p,LivingEntity t,float amount){
        if(legal(p,t))t.hurt(MythDamageSources.caused("winter_weapon_skill",p),amount);
    }
    private static void area(ServerPlayer p,double baseRadius,double angle,float amount){
        double radius=RegionalWinterAccessories.scaleRadius(p,baseRadius);
        for(var t:p.serverLevel().getEntitiesOfClass(LivingEntity.class,p.getBoundingBox().inflate(radius),
                e->legal(p,e)&&e.distanceToSqr(p)<=radius*radius&&(angle>=180||FrostWorld.cone(p,e,radius,angle))
                &&(CombatTargeting.isEnemy(p,e,CombatTargeting.Context.ACQUIRE)||e==p.getLastHurtMob()))){
            damage(p,t,amount);
        }
        FrostVisuals.ring(p.serverLevel(),p.position(),radius,.15,32);
    }
    static void action(boolean queen,ServerPlayer p,ItemStack held,Action action){
        boolean staff=queen&&staffMode(held);
        if(queen&&action==Action.RIGHT_CLICK){
            String cd=WinterWeaponState.MODE_COOLDOWN;
            if(PathData.data(p).getLong(cd)>now(p))return;
            toggle(held);PathData.data(p).putLong(cd,now(p)+spec(queen).cooldownTicks(action.spec(),staff));
            p.displayClientMessage(net.minecraft.network.chat.Component.translatable(staffMode(held)?"winter.weapon.staff_mode":"winter.weapon.spear_mode"),true);
            return;
        }
        if(!ready(queen,p,action,staff))return;
        if(queen){queenAction(queen,p,held,action,staff);return;}
        switch(action){
            case RIGHT_CLICK -> {charge(queen,p,held,action,false);area(p,8,35,SILENCE_WAVE);}
            case SHIFT_LEFT_CLICK -> {
                UUID cast=UUID.randomUUID();var state=p.getPersistentData();
                state.putUUID(CAST,cast);state.put(HITS,new CompoundTag());state.putLong(CAST_UNTIL,now(p)+100);
                for(int i=-3;i<=3;i++)FrostShard.launchSilenceBlade(p,i*2.5F,cast);
                charge(queen,p,held,action,false);
            }
            case SHIFT_RIGHT_CLICK -> {
                var state=p.getPersistentData();
                if(!state.hasUUID(MARK)||state.getLong(MARK_UNTIL)<now(p))return;
                if(!(p.serverLevel().getEntity(state.getUUID(MARK)) instanceof LivingEntity target)||!legal(p,target)||target.distanceToSqr(p)>256)return;
                if(CombatTargeting.canControl(p,target)&&!CombatTargeting.controlResistant(target)&&!target.getType().is(CombatTargeting.BOSS)){
                    var delta=p.position().subtract(target.position());
                    if(delta.lengthSqr()>2)target.push(delta.normalize().x*.9,.1,delta.normalize().z*.9);
                }
                state.remove(MARK);state.remove(MARK_UNTIL);charge(queen,p,held,action,false);damage(p,target,SILENCE_EXECUTION);
                FrostVisuals.burst(p.serverLevel(),target.position().add(0,1,0),24);
            }
            default -> {}
        }
    }
    public static void bladeHit(ServerPlayer p,LivingEntity target,UUID cast){
        var n=p.getPersistentData();
        if(!n.hasUUID(CAST)||!n.getUUID(CAST).equals(cast)||n.getLong(CAST_UNTIL)<now(p))return;
        var counts=n.getCompound(HITS);String id=target.getUUID().toString();int hits=counts.getInt(id)+1;
        counts.putInt(id,hits);n.put(HITS,counts);
        if(hits==4){n.putUUID(MARK,target.getUUID());n.putLong(MARK_UNTIL,now(p)+400);
            p.displayClientMessage(net.minecraft.network.chat.Component.translatable("winter.weapon.silence_mark"),true);}
    }
    private static void queenAction(boolean queen,ServerPlayer p,ItemStack held,Action action,boolean staff){
        if(!staff){
            switch(action){
                case LEFT_CLICK -> {} // Native melee remains authoritative in spear mode.
                case SHIFT_LEFT_CLICK -> {
                    var target=aim(p,6);
                    if(target==null)return;
                    var v=target.position().subtract(p.position());
                    double travel=Math.max(0,Math.min(4,v.horizontalDistance()-1.2));
                    var dest=p.position().add(v.multiply(1,0,1).normalize().scale(travel));
                    var safe=FrostWorld.safe(p.serverLevel(),dest,.6F,1.8F,0);
                    if(safe!=null&&p.serverLevel().clip(new net.minecraft.world.level.ClipContext(p.getEyePosition(),safe.add(0,1.62,0),net.minecraft.world.level.ClipContext.Block.COLLIDER,net.minecraft.world.level.ClipContext.Fluid.NONE,p)).getType()==HitResult.Type.MISS)p.teleportTo(safe.x,safe.y,safe.z);
                    if(target.distanceToSqr(p)>25||!legal(p,target))return;
                    charge(queen,p,held,action,false);damage(p,target,SPEAR_DASH);
                }
                case SHIFT_RIGHT_CLICK -> {charge(queen,p,held,action,false);area(p,4.5,180,SPEAR_SWEEP);}
                default -> {}
            }
        }else{
            switch(action){
                case LEFT_CLICK -> {FrostShard.launch(p,p.getEyePosition().add(p.getLookAngle().scale(24)),STAFF_BOLT,0,null);charge(queen,p,held,action,true);}
                case SHIFT_LEFT_CLICK -> {
                    boolean spawned=false;
                    Vec3 direction=p.getLookAngle().multiply(1,0,1).normalize();
                    for(int i=1;i<=5;i++){
                        Vec3 point=FrostWorld.safe(p.serverLevel(),p.position().add(direction.scale(i*1.6)),.6F,1.8F,0);
                        if(point!=null){FrostHazard.spike(p,point,8+i*3,STAFF_SPIKES,0,null);spawned=true;}
                    }
                    if(spawned)charge(queen,p,held,action,true);
                }
                case SHIFT_RIGHT_CLICK -> {
                    var kind=QueenContent.Kind.LARGE_GOLEM;
                    var pos=FrostWorld.safe(p.serverLevel(),p.position().add(p.getLookAngle().multiply(1,0,1).normalize().scale(3)),kind.width,kind.height,3);
                    if(pos==null)return;
                    var golem=QueenContent.MINIONS.get(kind).get().create(p.serverLevel());
                    if(golem==null)return;golem.bindPlayer(p);golem.setPos(pos);
                    if(p.serverLevel().addFreshEntity(golem)){charge(queen,p,held,action,true);FrostVisuals.burst(p.serverLevel(),pos.add(0,1,0),25);}
                }
                default -> {}
            }
        }
    }
    private WinterLegendSkills() {}
}
