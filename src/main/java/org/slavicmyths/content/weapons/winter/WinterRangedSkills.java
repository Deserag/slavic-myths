package org.slavicmyths.content.weapons.winter;


import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import org.slavicmyths.combat.WeaponInputHandler;
import org.slavicmyths.combat.WeaponInputHandler.Action;
import org.slavicmyths.entity.boss.winter.morozko.FrostShard;
import org.slavicmyths.rpg.PathData;

/** Server-authoritative ammunition, ranged skills, charge state and projectile trails. */
final class WinterRangedSkills {
    private static final String SHOT=WinterWeaponState.ARROW_SHOT;
    private static final String CHARGED=WinterWeaponState.CROSSBOW_CHARGED, READY=WinterWeaponState.CROSSBOW_READY;
    private static long now(ServerPlayer p){return p.server.overworld().getGameTime();}
    private static boolean ready(ServerPlayer p,String key){return PathData.data(p).getLong(key)<=now(p);}
    private static void cd(ServerPlayer p,String key,int ticks){PathData.data(p).putLong(key,now(p)+org.slavicmyths.content.armor.end.EndArmorEffects.weaponCooldown(p,ticks));}
    static boolean valid(ServerPlayer p,ItemStack held,WeaponInputHandler.Action action){
        return p.getMainHandItem()==held&&p.isAlive()&&!p.isSpectator()&&
                ((action==WeaponInputHandler.Action.SHIFT_LEFT_CLICK||action==WeaponInputHandler.Action.SHIFT_RIGHT_CLICK)==p.isShiftKeyDown());
    }
    private static ItemStack ammo(ServerPlayer p){
        for(var s:p.getInventory().offhand)if(s.is(Items.ARROW)&&!s.isEmpty())return s;
        for(var s:p.getInventory().items)if(s.is(Items.ARROW)&&!s.isEmpty())return s;
        return ItemStack.EMPTY;
    }
    private static boolean hasAmmo(ServerPlayer p){return p.hasInfiniteMaterials()||!ammo(p).isEmpty();}
    private static void wear(ServerPlayer p,ItemStack stack){
        if(!p.hasInfiniteMaterials())stack.hurtAndBreak(1,p,EquipmentSlot.MAINHAND);
        p.swing(InteractionHand.MAIN_HAND,true);
    }
    private static boolean arrow(ServerPlayer p,ItemStack weapon,float raw,float yawOffset){
        var ammunition=ammo(p);if(!p.hasInfiniteMaterials()&&ammunition.isEmpty())return false;
        var arrow=new Arrow(p.serverLevel(),p,new ItemStack(Items.ARROW),weapon.copyWithCount(1));
        float speed=3.0F;arrow.setBaseDamage(raw/speed);
        arrow.pickup=p.hasInfiniteMaterials()?AbstractArrow.Pickup.CREATIVE_ONLY:AbstractArrow.Pickup.ALLOWED;
        arrow.getPersistentData().putBoolean(SHOT,true);
        arrow.shootFromRotation(p,p.getXRot(),p.getYRot()+yawOffset,0,speed,0);
        if(!p.serverLevel().addFreshEntity(arrow))return false;
        if(!p.hasInfiniteMaterials())ammunition.shrink(1);
        return true;
    }
    private static boolean shard(ServerPlayer p,float raw){
        var ammunition=ammo(p);if(!p.hasInfiniteMaterials()&&ammunition.isEmpty())return false;
        FrostShard.launch(p,p.getEyePosition().add(p.getLookAngle().scale(24)),raw,0,null);
        if(!p.hasInfiniteMaterials())ammunition.shrink(1);
        return true;
    }
    static boolean charged(ItemStack stack){
        return stack.getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag().getBoolean(CHARGED);
    }
    private static void charge(ItemStack stack,boolean on,long ready){
        var n=stack.getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag();
        n.putBoolean(CHARGED,on);if(on)n.putLong(READY,ready);else n.remove(READY);
        stack.set(DataComponents.CUSTOM_DATA,CustomData.of(n));
    }
    static void bowAction(ServerPlayer p,ItemStack held,Action a){
            String key=WinterWeaponSpec.BOW.cooldownKey(a.spec(),false);if(!ready(p,key))return;
            if(a==Action.SHIFT_LEFT_CLICK&&shard(p,WinterAbilityTuning.BOW_ICE_DAMAGE)){cd(p,key,WinterWeaponSpec.BOW.cooldownTicks(a.spec(),false));wear(p,held);}
            else if(a==Action.SHIFT_RIGHT_CLICK){
                int shots=0;for(int i=-2;i<=2;i++)if(arrow(p,held,WinterAbilityTuning.BOW_VOLLEY_DAMAGE,i*5))shots++;
                if(shots>0){cd(p,key,WinterWeaponSpec.BOW.cooldownTicks(a.spec(),false));wear(p,held);}
            }
        }
    static void crossbowAction(ServerPlayer p,ItemStack held,Action a){
            if(a==Action.SHIFT_RIGHT_CLICK){
                if(charged(held)||!ready(p,WinterWeaponState.CROSSBOW_CHARGE)||!hasAmmo(p))return;
                charge(held,true,now(p)+20);cd(p,WinterWeaponState.CROSSBOW_CHARGE,WinterWeaponSpec.CROSSBOW.cooldownTicks(a.spec(),false));
                p.displayClientMessage(net.minecraft.network.chat.Component.translatable("winter.weapon.bolt_charged"),true);return;
            }
            if(a!=Action.SHIFT_LEFT_CLICK||!ready(p,WinterWeaponState.CROSSBOW_FIRE)||!charged(held))return;
            boolean special=charged(held);
            if(special&&held.getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag().getLong(READY)>now(p))return;
            if(special?shard(p,WinterAbilityTuning.CROSSBOW_ICE_DAMAGE):arrow(p,held,13,0)){
                if(special)charge(held,false,0);cd(p,WinterWeaponState.CROSSBOW_FIRE,WinterWeaponSpec.CROSSBOW.cooldownTicks(a.spec(),false));wear(p,held);
            }
        }
    static void trail(Arrow arrow){
        if(arrow.level() instanceof net.minecraft.server.level.ServerLevel w&&arrow.tickCount%3==0&&
                arrow.getPersistentData().getBoolean(SHOT)&&arrow.getDeltaMovement().lengthSqr()>.05)
            w.sendParticles(ParticleTypes.SNOWFLAKE,arrow.getX(),arrow.getY(),arrow.getZ(),1,.04,.04,.04,0);
    }
    private WinterRangedSkills() {}
}
