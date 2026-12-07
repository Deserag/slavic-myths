package org.slavicmyths.bandit;
import java.util.List;
import net.minecraft.world.item.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.*;
import net.minecraft.sounds.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.Direction;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.network.chat.*;
import net.minecraft.ChatFormatting;
import net.minecraft.world.item.TooltipFlag;
import org.slavicmyths.registry.ModSounds;
/** Broad short blade: 14 damage, 2 attacks/sec, 700 uses. Instant gust keeps distance. */
public final class NightingaleDagger extends SwordItem {
    public NightingaleDagger(Properties p){super(Tiers.IRON,p.durability(org.slavicmyths.content.weapons.WeaponDefaults.DURABILITY.get("nightingale_dagger")).attributes(SwordItem.createAttributes(Tiers.IRON,11,-2F)));}
    @Override public InteractionResultHolder<ItemStack> use(Level w,Player p,InteractionHand h){
        ItemStack stack=p.getItemInHand(h);
        if(h!=InteractionHand.MAIN_HAND)return InteractionResultHolder.pass(stack);
        if(p.getCooldowns().isOnCooldown(this))return InteractionResultHolder.fail(stack);
        if(!w.isClientSide){
            p.getCooldowns().addCooldown(this,100);
            WindAttack.bladeWave(p,WindAttack.facing(p.getYRot()));
            p.swing(h,true);
            w.playSound(null,p.blockPosition(),ModSounds.boss("nightingale_blade_wind_release"),SoundSource.PLAYERS,.6F,1.3F);
            stack.hurtAndBreak(2,p,EquipmentSlot.MAINHAND);
        }
        return InteractionResultHolder.sidedSuccess(stack,w.isClientSide);
    }
    @Override public boolean hurtEnemy(ItemStack stack,LivingEntity victim,LivingEntity attacker){attacker.playSound(ModSounds.boss("nightingale_blade_slash"),.6F,1.2F);if(!attacker.level().isClientSide&&attacker instanceof Player p&&org.slavicmyths.combat.CombatTargeting.canControl(p,victim))WindImpulse.push(victim,victim.position().subtract(p.position()),.45);return super.hurtEnemy(stack,victim,attacker);}
    @Override public void appendHoverText(ItemStack s,net.minecraft.world.item.Item.TooltipContext w,List<Component> lines,TooltipFlag flag){lines.add(Component.translatable("tooltip.slavicmyths.nightingale_dagger").withStyle(ChatFormatting.GRAY));}
}
