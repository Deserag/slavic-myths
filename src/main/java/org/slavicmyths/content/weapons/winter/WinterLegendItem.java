package org.slavicmyths.content.weapons.winter;


import java.util.List;
import java.util.UUID;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.phys.HitResult;
import org.slavicmyths.combat.WeaponInputHandler;

public final class WinterLegendItem extends SwordItem implements WeaponInputHandler {
    public static final int SPEAR_MELEE=WinterAbilityTuning.SPEAR_MELEE, SWORD_MELEE=WinterAbilityTuning.SWORD_MELEE, SILENCE_WAVE=WinterAbilityTuning.SILENCE_WAVE, SILENCE_BLADE=WinterAbilityTuning.SILENCE_BLADE, SILENCE_EXECUTION=WinterAbilityTuning.SILENCE_EXECUTION;
    public static final int SPEAR_DASH=WinterAbilityTuning.SPEAR_DASH, SPEAR_SWEEP=WinterAbilityTuning.SPEAR_SWEEP, STAFF_BOLT=WinterAbilityTuning.STAFF_BOLT, STAFF_SPIKES=WinterAbilityTuning.STAFF_SPIKES, GOLEM_DAMAGE=WinterAbilityTuning.GOLEM_DAMAGE;
    private final boolean queen;
    private static final String MODE=WinterWeaponState.STAFF_MODE;
    public WinterLegendItem(boolean queen){
        super(Tiers.DIAMOND,new Item.Properties().rarity(Rarity.valueOf((queen?WinterWeaponSpec.QUEEN:WinterWeaponSpec.SILENCE_SWORD).rarity().name())).attributes(
                queen?org.slavicmyths.item.SpearItem.attributes(Tiers.DIAMOND,SPEAR_MELEE):SwordItem.createAttributes(Tiers.DIAMOND,SWORD_MELEE-1-Tiers.DIAMOND.getAttackDamageBonus(),-2.5F)));
        this.queen=queen;
    }
    public static boolean staffMode(ItemStack stack){
        return stack.getItem() instanceof WinterLegendItem item&&item.queen&&stack.getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag().getBoolean(MODE);
    }
    /** Reuse a caller-owned snapshot during rendering instead of copying custom data twice. */
    public static boolean staffMode(ItemStack stack,CompoundTag snapshot){
        return stack.getItem() instanceof WinterLegendItem item && item.queen && snapshot.getBoolean(MODE);
    }
    @Override public boolean intercepts(ItemStack held,Action action,HitResult.Type hit){
        return (queen?WinterWeaponSpec.QUEEN:WinterWeaponSpec.SILENCE_SWORD).intercepts(action.spec(),staffMode(held));
    }
    @Override public void onWeaponAction(ServerPlayer p,ItemStack held,Action action){
        if(p.getMainHandItem()!=held||held.getItem()!=this||!p.isAlive()||p.isSpectator())return;
        if((action==Action.SHIFT_LEFT_CLICK||action==Action.SHIFT_RIGHT_CLICK)!=p.isShiftKeyDown())return;
        WinterLegendSkills.action(queen,p,held,action);
    }
    public static void bladeHit(ServerPlayer p,LivingEntity target,UUID cast){
        WinterLegendSkills.bladeHit(p,target,cast);
    }
    @Override public void appendHoverText(ItemStack stack,TooltipContext context,List<net.minecraft.network.chat.Component> lines,TooltipFlag flag){
        super.appendHoverText(stack,context,lines,flag);
        if (queen) {
            if (staffMode(stack)) {
                lines.add(net.minecraft.network.chat.Component.translatable(
                        "tooltip.slavicmyths.winter.queen.staff", STAFF_BOLT, STAFF_SPIKES, GOLEM_DAMAGE));
            } else {
                lines.add(net.minecraft.network.chat.Component.translatable(
                        "tooltip.slavicmyths.winter.queen.spear", SPEAR_MELEE, SPEAR_DASH, SPEAR_SWEEP));
            }
        } else {
            lines.add(net.minecraft.network.chat.Component.translatable(
                    "tooltip.slavicmyths.winter.silence", SWORD_MELEE, SILENCE_WAVE, SILENCE_BLADE, SILENCE_EXECUTION));
        }
    }
}
