package org.slavicmyths.combat;

import org.slavicmyths.combat.throwing.ThrowingWeaponRules;

import net.minecraft.world.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.sounds.*;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.resources.ResourceLocation;

/** One durable item per throw; the server transfers its exact component-bearing stack. */
public class ThrowingWeaponItem extends TieredItem {
    public final boolean knife;
    private final float directMultiplier;
    public ThrowingWeaponItem(Tier tier,boolean knife,Properties properties) {
        this(tier,knife,properties,1);
    }
    public ThrowingWeaponItem(Tier tier,boolean knife,Properties properties,float directMultiplier) {
        super(tier,properties.attributes(attributes(tier,knife)));
        this.knife=knife;
        this.directMultiplier=directMultiplier;
    }
    public static ItemAttributeModifiers attributes(Tier tier,boolean knife){return ItemAttributeModifiers.builder()
            .add(Attributes.ATTACK_DAMAGE,new AttributeModifier(BASE_ATTACK_DAMAGE_ID,ThrowingWeaponRules.meleeDamageBonus(tier.getAttackDamageBonus(),knife),AttributeModifier.Operation.ADD_VALUE),EquipmentSlotGroup.MAINHAND)
            .add(Attributes.ATTACK_SPEED,new AttributeModifier(BASE_ATTACK_SPEED_ID,ThrowingWeaponRules.attackSpeed(knife),AttributeModifier.Operation.ADD_VALUE),EquipmentSlotGroup.MAINHAND)
            .add(Attributes.ENTITY_INTERACTION_RANGE,new AttributeModifier(ResourceLocation.fromNamespaceAndPath("slavicmyths","sulitsa_reach"),ThrowingWeaponRules.reachBonus(knife),AttributeModifier.Operation.ADD_VALUE),EquipmentSlotGroup.MAINHAND).build();}
    public static float thrownDamage(Tier tier,boolean knife,float multiplier){return ThrowingWeaponRules.thrownDamage(tier.getAttackDamageBonus(),knife,multiplier);}
    public float thrownDamage(){return thrownDamage(getTier(),knife,directMultiplier);}
    @Override public int getUseDuration(ItemStack stack,LivingEntity user){return 72000;}
    @Override public UseAnim getUseAnimation(ItemStack stack){return UseAnim.SPEAR;}
    @Override public InteractionResultHolder<ItemStack> use(Level level,Player player,InteractionHand hand) {
        ItemStack stack=player.getItemInHand(hand);
        if(throwCoolingDown(player,stack)||stack.getDamageValue()>=stack.getMaxDamage()-1)return InteractionResultHolder.fail(stack);
        if(knife){if(level.isClientSide)player.swing(hand);throwOne(level,player,hand,stack,1.65F);}else player.startUsingItem(hand);
        return InteractionResultHolder.consume(stack);
    }
    @Override public void releaseUsing(ItemStack stack,Level level,LivingEntity user,int remaining) {
        if(knife||!(user instanceof Player player))return;
        int held=getUseDuration(stack,user)-remaining;
        if(held<0||throwCoolingDown(player,stack)||stack.getDamageValue()>=stack.getMaxDamage()-1)return;
        if(level.isClientSide)player.swing(player.getUsedItemHand());
        throwOne(level,player,player.getUsedItemHand(),stack,ThrowingWeaponRules.releaseVelocity(held));
    }
    protected void throwOne(Level level,Player player,InteractionHand hand,ItemStack stack,float velocity) {
        if(level.isClientSide)return;
        boolean creative=player.hasInfiniteMaterials();
        ItemStack carried=stack.copyWithCount(1);
        if(!creative)carried.hurtAndBreak(throwingWear(player,carried),player,LivingEntity.getSlotForHand(hand));
        if(carried.isEmpty())return;
        prepareThrownStack(player,carried);
        WeaponProjectile projectile=new WeaponProjectile(level,player,carried,knife,creative);
        configureProjectile(projectile,player,carried);
        projectile.shootFromRotation(player,player.getXRot(),player.getYRot(),0,velocity*(float)Math.sqrt(RangeEnchantment.multiplier(level,carried)),knife?1.5F:1F);
        if(!level.addFreshEntity(projectile))return;
        afterThrow(player,carried);
        markThrowCooldown(player,stack);
        if(!creative)stack.shrink(1);
        player.awardStat(Stats.ITEM_USED.get(this));
        level.playSound(null,player.blockPosition(),knife?SoundEvents.SNOWBALL_THROW:SoundEvents.TRIDENT_THROW.value(),SoundSource.PLAYERS,knife?.3F:.45F,knife?1.7F:1F);
    }
    protected boolean throwCoolingDown(Player player,ItemStack stack){return player.getCooldowns().isOnCooldown(this);}
    protected void markThrowCooldown(Player player,ItemStack stack){player.getCooldowns().addCooldown(this,ThrowingWeaponRules.cooldownTicks(knife));}
    protected int throwingWear(Player player,ItemStack stack){return 1;}
    protected void prepareThrownStack(Player player,ItemStack stack){}
    protected void configureProjectile(WeaponProjectile projectile,Player player,ItemStack stack){}
    protected void afterThrow(Player player,ItemStack stack){}
    public float projectileDamage(WeaponProjectile projectile){return thrownDamage();}
    public void projectileHit(WeaponProjectile projectile,LivingEntity target,LivingEntity owner,boolean success){}
    @Override public boolean hurtEnemy(ItemStack stack,LivingEntity target,LivingEntity attacker){stack.hurtAndBreak(1,attacker,EquipmentSlot.MAINHAND);return true;}
    @Override public boolean supportsEnchantment(ItemStack stack,net.minecraft.core.Holder<net.minecraft.world.item.enchantment.Enchantment> enchantment) {
        return knife&&enchantment.is(net.minecraft.world.item.enchantment.Enchantments.LOYALTY)||!enchantment.is(net.minecraft.world.item.enchantment.Enchantments.SWEEPING_EDGE)&&
            (enchantment.value().isSupportedItem(new ItemStack(Items.IRON_SWORD))||super.supportsEnchantment(stack,enchantment));
    }
    @Override public boolean isPrimaryItemFor(ItemStack stack,net.minecraft.core.Holder<net.minecraft.world.item.enchantment.Enchantment> enchantment) {
        return knife&&enchantment.is(net.minecraft.world.item.enchantment.Enchantments.LOYALTY)||!enchantment.is(net.minecraft.world.item.enchantment.Enchantments.SWEEPING_EDGE)&&
            (enchantment.value().isPrimaryItem(new ItemStack(Items.IRON_SWORD))||super.isPrimaryItemFor(stack,enchantment));
    }
}
