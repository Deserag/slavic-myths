package org.slavicmyths.content.weapons.winter;


import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.slavicmyths.combat.CombatTargeting;
import org.slavicmyths.combat.MythDamageSources;
import org.slavicmyths.combat.WeaponProjectile;
import org.slavicmyths.combat.WeaponInputHandler.Action;
import org.slavicmyths.morozko.FrostWorld;
import org.slavicmyths.morozko.FrostVisuals;
import org.slavicmyths.entity.boss.winter.morozko.FrostShard;
import org.slavicmyths.rpg.PathData;

/** Server execution for winter melee definitions; item construction and tooltips stay in the item. */
final class WinterMeleeSkills {
    private static final String TARGET=WinterWeaponState.CLAW_TARGET, LEFT=WinterWeaponState.CLAW_LEFT, NEXT=WinterWeaponState.CLAW_NEXT;
    private static long now(ServerPlayer p){return p.server.overworld().getGameTime();}
    private static String key(WinterWeaponSpec kind,Action a){return kind.cooldownKey(a.spec(),false);}
    private static boolean ready(WinterWeaponSpec kind,ServerPlayer p,Action a){return PathData.data(p).getLong(key(kind,a))<=now(p);}
    private static void cast(WinterWeaponSpec kind,ServerPlayer p,ItemStack held,Action a){
        PathData.data(p).putLong(key(kind,a),now(p)+org.slavicmyths.content.armor.end.EndArmorEffects.weaponCooldown(p,kind.cooldownTicks(a.spec(),false)));
        if(!p.hasInfiniteMaterials())held.hurtAndBreak(1,p,EquipmentSlot.MAINHAND);
        p.swing(InteractionHand.MAIN_HAND,true);
    }
    private static boolean legal(ServerPlayer p,LivingEntity t){
        return t!=null&&CombatTargeting.canAttack(p,t,CombatTargeting.Context.DIRECT)&&p.hasLineOfSight(t);
    }
    private static LivingEntity aim(ServerPlayer p,double range){
        Vec3 from=p.getEyePosition(),to=from.add(p.getLookAngle().scale(range));
        return p.serverLevel().getEntitiesOfClass(LivingEntity.class,p.getBoundingBox().expandTowards(p.getLookAngle().scale(range)).inflate(1),
                t->legal(p,t)&&t.getBoundingBox().inflate(.2).clip(from,to).isPresent()).stream()
                .min(java.util.Comparator.comparingDouble(t->FrostWorld.bboxDistance(from,t.getBoundingBox()))).orElse(null);
    }
    private static void hit(ServerPlayer p,LivingEntity target,float damage,float push){
        if(!legal(p,target))return;
        if(target.hurt(MythDamageSources.caused("winter_weapon_skill",p),damage)&&push>0&&CombatTargeting.canControl(p,target)&&!CombatTargeting.controlResistant(target)){
            var delta=target.position().subtract(p.position());target.knockback(push,-delta.x,-delta.z);
        }
    }
    private static void area(ServerPlayer p,double radius,double angle,float damage,float push){
        for(var target:p.serverLevel().getEntitiesOfClass(LivingEntity.class,p.getBoundingBox().inflate(radius),
                t->legal(p,t)&&t.distanceToSqr(p)<=radius*radius&&(angle>=180||FrostWorld.cone(p,t,radius,angle))
                &&(CombatTargeting.isEnemy(p,t,CombatTargeting.Context.ACQUIRE)||t==p.getLastHurtMob())))hit(p,target,damage,push);
        if(angle>=180)FrostVisuals.ring(p.serverLevel(),p.position(),radius,.15,28);else FrostVisuals.cone(p.serverLevel(),p,radius);
    }
    private static boolean moveTo(ServerPlayer p,Vec3 destination){
        var safe=FrostWorld.safe(p.serverLevel(),destination,.6F,1.8F,0);
        if(safe==null||p.serverLevel().clip(new net.minecraft.world.level.ClipContext(p.getEyePosition(),safe.add(0,1.62,0),
                net.minecraft.world.level.ClipContext.Block.COLLIDER,net.minecraft.world.level.ClipContext.Fluid.NONE,p)).getType()!=HitResult.Type.MISS)return false;
        p.teleportTo(safe.x,safe.y,safe.z);return true;
    }
    static void action(WinterWeaponSpec kind,ServerPlayer p,ItemStack held,Action a){
        if((kind==WinterWeaponSpec.BLADES||kind==WinterWeaponSpec.CLAWS)&&!p.getOffhandItem().isEmpty())return;
        if(kind==WinterWeaponSpec.BLADES&&a==Action.RIGHT_CLICK){
            var flying=WeaponProjectile.pairedInFlight(p);
            if(!flying.isEmpty()){for(var blade:flying)blade.recallPair();return;}
            if(!ready(kind,p,a))return;
            var blade=new WeaponProjectile(p.serverLevel(),p,held.copyWithCount(1),true,true);
            blade.configurePairThrow(WinterAbilityTuning.BLADE_THROW_DAMAGE);blade.shootFromRotation(p,p.getXRot(),p.getYRot(),0,2.2F,0);
            if(p.serverLevel().addFreshEntity(blade))cast(kind,p,held,a);return;
        }
        if(!ready(kind,p,a))return;
        if(kind==WinterWeaponSpec.BLADES&&a==Action.SHIFT_RIGHT_CLICK){
            if(!WeaponProjectile.pairedInFlight(p).isEmpty())return;
            var target=aim(p,8);if(target==null)return;
            var behind=target.position().subtract(target.getLookAngle().multiply(1,0,1).normalize().scale(1.5));
            if(!moveTo(p,behind)||!legal(p,target)||target.distanceToSqr(p)>16)return;
            cast(kind,p,held,a);hit(p,target,42,0);return;
        }
        if(kind==WinterWeaponSpec.CLAWS&&a==Action.SHIFT_LEFT_CLICK){
            var target=aim(p,4);if(target==null)return;
            var n=p.getPersistentData();n.putUUID(TARGET,target.getUUID());n.putInt(LEFT,3);n.putLong(NEXT,now(p));
            cast(kind,p,held,a);return;
        }
        if(kind==WinterWeaponSpec.HALBERD&&a==Action.SHIFT_RIGHT_CLICK){
            FrostShard.launch(p,p.getEyePosition().add(p.getLookAngle().scale(24)),20,0,null);
            cast(kind,p,held,a);return;
        }
        if(a!=Action.RIGHT_CLICK)return;
        switch(kind){
            case CLAWS -> {
                var t=aim(p,5.5);if(t==null)return;
                if(t.distanceToSqr(p)>9){var d=t.position().subtract(p.position()).multiply(1,0,1);if(!moveTo(p,t.position().subtract(d.normalize().scale(1.5))))return;}
                cast(kind,p,held,a);hit(p,t,30,.25F);
            }
            case SWORD -> {cast(kind,p,held,a);area(p,6,35,14,.25F);}
            case AXE -> {var t=aim(p,4.5);if(t==null)return;cast(kind,p,held,a);hit(p,t,22,.5F);}
            case MACE -> {if(!p.onGround())return;cast(kind,p,held,a);area(p,4,180,16,.65F);}
            case HALBERD -> {cast(kind,p,held,a);area(p,4.5,180,18,.3F);}
            case SCYTHE -> {cast(kind,p,held,a);area(p,4.5,80,17,.2F);}
            default -> {}
        }
    }
    private static void clearFlurry(ServerPlayer p){var n=p.getPersistentData();n.remove(TARGET);n.remove(LEFT);n.remove(NEXT);}
    static void flurry(ServerPlayer p,boolean holdingClaws){
        var n=p.getPersistentData();if(!n.hasUUID(TARGET))return;
        if(!p.isAlive()||p.isSpectator()||!holdingClaws){clearFlurry(p);return;}
        if(!(p.serverLevel().getEntity(n.getUUID(TARGET)) instanceof LivingEntity target)||!legal(p,target)||p.distanceToSqr(target)>20.25){clearFlurry(p);return;}
        if(now(p)<n.getLong(NEXT))return;
        hit(p,target,WinterAbilityTuning.CLAW_FLURRY_DAMAGE,0);p.swing(n.getInt(LEFT)%2==0?InteractionHand.OFF_HAND:InteractionHand.MAIN_HAND,true);
        int left=n.getInt(LEFT)-1;if(left<=0)clearFlurry(p);else{n.putInt(LEFT,left);n.putLong(NEXT,now(p)+12);}
    }
    private WinterMeleeSkills() {}
}
