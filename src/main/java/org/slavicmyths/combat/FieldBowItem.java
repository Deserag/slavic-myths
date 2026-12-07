package org.slavicmyths.combat;

import net.minecraft.world.item.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.*;
import net.minecraft.world.level.Level;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.*;
import net.minecraft.stats.Stats;
import org.slavicmyths.content.weapons.base.FieldBowSpec;

/** Vanilla ammo/enchantment pipeline; draw speed, velocity and damage define the two roles. */
public class FieldBowItem extends BowItem {
    public final boolean heavy;
    public FieldBowItem(boolean heavy,Properties properties){super(properties);this.heavy=heavy;}
    private FieldBowSpec spec(){return FieldBowSpec.forHeavy(heavy);}
    public int drawTicks(){return spec().drawTicks();}
    public float drawPower(int ticks){float f=Math.max(0,ticks)/(float)drawTicks();return Math.min(1,(f*f+2*f)/3);}
    @Override public void releaseUsing(ItemStack stack,Level level,LivingEntity user,int remaining) {
        if(!(user instanceof Player player))return;
        ItemStack ammo=player.getProjectile(stack);
        boolean creative=player.hasInfiniteMaterials();
        if(ammo.isEmpty()&&!creative)return;
        int held=net.neoforged.neoforge.event.EventHooks.onArrowLoose(stack,level,player,getUseDuration(stack,user)-remaining,!ammo.isEmpty()||creative);
        if(held<0)return;
        if(ammo.isEmpty())ammo=new ItemStack(Items.ARROW);
        float power=drawPower(held);if(power<.1)return;
        var list=draw(stack,ammo,player);
        if(level instanceof ServerLevel server&&!list.isEmpty())shoot(server,player,player.getUsedItemHand(),stack,list,power*spec().velocity(),spec().inaccuracy(),power==1,null);
        level.playSound(null,player.blockPosition(),SoundEvents.ARROW_SHOOT,SoundSource.PLAYERS,.8F,spec().pitch());
        player.awardStat(Stats.ITEM_USED.get(this));
    }
    @Override protected void shootProjectile(LivingEntity shooter,Projectile projectile,int index,float velocity,float inaccuracy,float angle,LivingEntity target) {
        if(projectile instanceof AbstractArrow arrow)arrow.setBaseDamage(arrow.getBaseDamage()*spec().damageMultiplier());
        super.shootProjectile(shooter,projectile,index,velocity,inaccuracy,angle,target);
    }
    @Override public int getDefaultProjectileRange(){return spec().range();}
}
