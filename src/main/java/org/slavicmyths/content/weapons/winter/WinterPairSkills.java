package org.slavicmyths.content.weapons.winter;


import java.util.List;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.particles.ParticleTypes;
import org.slavicmyths.combat.CombatTargeting;
import org.slavicmyths.combat.MythDamageSources;
import org.slavicmyths.combat.WeaponProjectile;
import org.slavicmyths.combat.WeaponInputHandler.Action;
import org.slavicmyths.rpg.Abilities;
import org.slavicmyths.rpg.PathData;

/** Server execution; registry construction and held-item identity checks stay in the item adapter. */
final class WinterPairSkills {
    private static final String SPIN=WinterWeaponState.CAPTAIN_SPIN, NEXT=WinterWeaponState.CAPTAIN_NEXT;
    private static long now(ServerPlayer p){return p.serverLevel().getGameTime();}
    private static boolean ready(boolean captain,ServerPlayer p,Action action){
        return PathData.data(p).getLong(key(captain,action))<=p.server.overworld().getGameTime();
    }
    private static WinterWeaponSpec spec(boolean captain){return captain?WinterWeaponSpec.CAPTAIN_AXES:WinterWeaponSpec.WANDERER_HAMMERS;}
    private static String key(boolean captain,Action a){return spec(captain).cooldownKey(a.spec(),false);}
    private static void charge(boolean captain,ServerPlayer p,ItemStack stack,Action action){
        PathData.data(p).putLong(key(captain,action),p.server.overworld().getGameTime()+org.slavicmyths.content.armor.end.EndArmorEffects.weaponCooldown(p,spec(captain).cooldownTicks(action.spec(),false)));
        if(!p.hasInfiniteMaterials())stack.hurtAndBreak(1,p,EquipmentSlot.MAINHAND);
        p.swing(InteractionHand.MAIN_HAND,true);
    }
    private static boolean legal(ServerPlayer p,LivingEntity t){
        return CombatTargeting.canAttack(p,t,CombatTargeting.Context.DIRECT)&&p.hasLineOfSight(t);
    }
    private static boolean enemy(ServerPlayer p,LivingEntity t){
        return CombatTargeting.isEnemy(p,t,CombatTargeting.Context.ACQUIRE)&&p.hasLineOfSight(t);
    }
    private static void strike(ServerPlayer p,LivingEntity t,float damage){
        if(legal(p,t))t.hurt(MythDamageSources.caused("winter_weapon_skill",p),damage);
    }
    private static void burst(ServerPlayer p,double radius,float damage,boolean pull){
        for(var t:p.serverLevel().getEntitiesOfClass(LivingEntity.class,p.getBoundingBox().inflate(radius),v->enemy(p,v)&&v.distanceToSqr(p)<=radius*radius)){
            strike(p,t,damage);
            if(pull&&CombatTargeting.canControl(p,t)&&!CombatTargeting.controlResistant(t)&&!t.getType().is(CombatTargeting.BOSS)){
                Vec3 delta=p.position().subtract(t.position());
                if(delta.horizontalDistanceSqr()>.5)t.push(delta.normalize().x*.35,.05,delta.normalize().z*.35);
            }
        }
        p.serverLevel().sendParticles(ParticleTypes.SNOWFLAKE,p.getX(),p.getY()+.5,p.getZ(),40,radius*.5,.5,radius*.5,.06);
    }
    static void action(boolean captain,ServerPlayer p,ItemStack held,Action action,List<WeaponProjectile> axes){
        if(captain&&action==Action.RIGHT_CLICK){
            var flying=axes;
            if(!flying.isEmpty()){for(var axe:flying)axe.recallPair();return;}
            if(!ready(captain,p,action))return;
            var axe=new WeaponProjectile(p.serverLevel(),p,held.copyWithCount(1),true,true);
            axe.configurePairThrow(WinterAbilityTuning.CAPTAIN_THROW_DAMAGE);
            axe.shootFromRotation(p,p.getXRot(),p.getYRot(),0,1.9F,0);
            if(p.serverLevel().addFreshEntity(axe))charge(captain,p,held,action);
            return;
        }
        if(captain&&!axes.isEmpty())return;
        if(!ready(captain,p,action))return;
        if(action==Action.SHIFT_LEFT_CLICK){
            var target=Abilities.target(p,captain?4.5:4);
            if(target==null||!legal(p,target))return;
            charge(captain,p,held,action);
            strike(p,target,captain?44:38);
            p.swing(InteractionHand.OFF_HAND,true);
        }else if(action==Action.SHIFT_RIGHT_CLICK&&captain){
            charge(captain,p,held,action);
            p.getPersistentData().putLong(SPIN,now(p)+120);
            p.getPersistentData().putLong(NEXT,now(p)+20);
        }else if(action==Action.RIGHT_CLICK&&!captain){
            charge(captain,p,held,action);
            burst(p,4,34,false);
        }
    }
    static void spin(ServerPlayer p,boolean holdingCaptain,boolean hasFlyingAxes){
        var n=p.getPersistentData();
        if(!n.contains(SPIN))return;
        long time=now(p),until=n.getLong(SPIN);
        if(!p.isAlive()||p.isSpectator()||time>until||!holdingCaptain||hasFlyingAxes){
            n.remove(SPIN);n.remove(NEXT);return;
        }
        if(time>=n.getLong(NEXT)){
            burst(p,5,12,true);
            n.putLong(NEXT,time+20);
        }
        if(time>=until){n.remove(SPIN);n.remove(NEXT);}
    }
    private WinterPairSkills() {}
}
