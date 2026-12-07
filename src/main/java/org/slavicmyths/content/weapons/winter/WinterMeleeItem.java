package org.slavicmyths.content.weapons.winter;


import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TieredItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import org.slavicmyths.combat.WeaponInputHandler;

@EventBusSubscriber(modid="slavicmyths")
public final class WinterMeleeItem extends TieredItem implements WeaponInputHandler {
    public enum Kind {
        BLADES(WinterWeaponSpec.BLADES), CLAWS(WinterWeaponSpec.CLAWS),
        SWORD(WinterWeaponSpec.SWORD), AXE(WinterWeaponSpec.AXE), MACE(WinterWeaponSpec.MACE),
        HALBERD(WinterWeaponSpec.HALBERD), SCYTHE(WinterWeaponSpec.SCYTHE);
        final WinterWeaponSpec spec;
        Kind(WinterWeaponSpec spec){this.spec=spec;}
    }
    public final Kind kind;
    public WinterMeleeItem(Kind kind){
        super(Tiers.DIAMOND,new Item.Properties().rarity(Rarity.valueOf(kind.spec.rarity().name())).attributes(attributes(kind)));
        this.kind=kind;
    }
    private static ItemAttributeModifiers attributes(Kind k){
        var stats = k.spec.meleeAttributes();
        var result=org.slavicmyths.combat.MaceItem.attributes(stats.damage(),stats.speed());
        return stats.reach()==0?result:result.withModifierAdded(Attributes.ENTITY_INTERACTION_RANGE,
                new AttributeModifier(ResourceLocation.fromNamespaceAndPath("slavicmyths","winter_weapon_reach"),stats.reach(),AttributeModifier.Operation.ADD_VALUE),EquipmentSlotGroup.MAINHAND);
    }
    @Override public boolean hurtEnemy(ItemStack stack,LivingEntity target,LivingEntity attacker){
        if(!attacker.level().isClientSide)stack.hurtAndBreak(1,attacker,EquipmentSlot.MAINHAND);
        return true;
    }
    @Override public boolean supportsEnchantment(ItemStack stack,Holder<Enchantment> enchantment){
        return !enchantment.is(Enchantments.SWEEPING_EDGE)&&(enchantment.value().isSupportedItem(new ItemStack(Items.IRON_SWORD))||super.supportsEnchantment(stack,enchantment));
    }
    @Override public boolean isPrimaryItemFor(ItemStack stack,Holder<Enchantment> enchantment){
        return !enchantment.is(Enchantments.SWEEPING_EDGE)&&(enchantment.value().isPrimaryItem(new ItemStack(Items.IRON_SWORD))||super.isPrimaryItemFor(stack,enchantment));
    }
    @Override public boolean intercepts(Action a){return kind.spec.intercepts(a.spec(),false);}
    @Override public void onWeaponAction(ServerPlayer p,ItemStack held,Action a){
        if(p.getMainHandItem()!=held||held.getItem()!=this||!p.isAlive()||p.isSpectator()||
                (a==Action.SHIFT_LEFT_CLICK||a==Action.SHIFT_RIGHT_CLICK)!=p.isShiftKeyDown())return;
        WinterMeleeSkills.action(kind.spec,p,held,a);
    }
    @SubscribeEvent public static void flurry(PlayerTickEvent.Post event){
        if(!(event.getEntity() instanceof ServerPlayer p))return;
        if(!p.getPersistentData().hasUUID(WinterWeaponState.CLAW_TARGET))return;
        boolean holdingClaws=p.getMainHandItem().getItem() instanceof WinterMeleeItem item && item.kind==Kind.CLAWS;
        WinterMeleeSkills.flurry(p,holdingClaws);
    }
    @Override public void appendHoverText(ItemStack stack,TooltipContext context,List<net.minecraft.network.chat.Component> lines,TooltipFlag flag){
        lines.add(net.minecraft.network.chat.Component.translatable(getDescriptionId()+".skills"));
        if(kind==Kind.HALBERD)lines.add(net.minecraft.network.chat.Component.translatable("tooltip.slavicmyths.winter.halberd.projectile"));
    }
}
