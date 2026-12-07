package org.slavicmyths.content.weapons.winter;


import java.util.List;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.*;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import org.slavicmyths.combat.WeaponInputHandler;
import org.slavicmyths.entity.boss.winter.morozko.FrostShard;
import org.slavicmyths.rpg.PathData;

@EventBusSubscriber(modid="slavicmyths")
public final class WinterRanged {
    public static final String SHOT=WinterWeaponState.ARROW_SHOT;
    public static boolean charged(ItemStack stack){
        return stack.getItem() instanceof Crossbow && WinterRangedSkills.charged(stack);
    }
    public static final class Bow extends BowItem implements WeaponInputHandler {
        public Bow(){super(new Item.Properties().durability(WinterAbilityTuning.BOW_DURABILITY).rarity(Rarity.valueOf(WinterWeaponSpec.BOW.rarity().name())));}
        @Override protected void shootProjectile(LivingEntity shooter,Projectile projectile,int index,float velocity,float inaccuracy,float angle,LivingEntity target){
            if(projectile instanceof AbstractArrow arrow)arrow.setBaseDamage(arrow.getBaseDamage()+6);
            super.shootProjectile(shooter,projectile,index,velocity,inaccuracy,angle,target);
        }
        @Override public boolean intercepts(Action a){return WinterWeaponSpec.BOW.intercepts(a.spec(),false);}
        @Override public InteractionResultHolder<ItemStack> use(Level level,Player p,InteractionHand h){return super.use(level,p,h);}
        @Override public void onWeaponAction(ServerPlayer p,ItemStack held,Action a){
            if(!WinterRangedSkills.valid(p,held,a)||held.getItem()!=this)return;
            WinterRangedSkills.bowAction(p,held,a);
        }
        @Override public void appendHoverText(ItemStack stack,TooltipContext c,List<net.minecraft.network.chat.Component> lines,TooltipFlag f){lines.add(net.minecraft.network.chat.Component.translatableWithFallback("tooltip.slavicmyths.winter.bow.new","ПКМ — натяжение и обычный выстрел. Shift+ЛКМ — ледяной выстрел. Shift+ПКМ — залп из пяти стрел."));}
    }
    public static final class Crossbow extends CrossbowItem implements WeaponInputHandler {
        public Crossbow(){super(new Item.Properties().durability(WinterAbilityTuning.CROSSBOW_DURABILITY).rarity(Rarity.valueOf(WinterWeaponSpec.CROSSBOW.rarity().name())));}
        @Override protected void shootProjectile(LivingEntity shooter,Projectile projectile,int index,float velocity,float inaccuracy,float angle,LivingEntity target){
            if(projectile instanceof AbstractArrow arrow)arrow.setBaseDamage(arrow.getBaseDamage()+4);
            super.shootProjectile(shooter,projectile,index,velocity,inaccuracy,angle,target);
        }
        @Override public boolean intercepts(Action a){return WinterWeaponSpec.CROSSBOW.intercepts(a.spec(),false);}
        @Override public InteractionResultHolder<ItemStack> use(Level level,Player p,InteractionHand h){return super.use(level,p,h);}
        @Override public void onWeaponAction(ServerPlayer p,ItemStack held,Action a){
            if(!WinterRangedSkills.valid(p,held,a)||held.getItem()!=this)return;
            WinterRangedSkills.crossbowAction(p,held,a);
        }
        @Override public void appendHoverText(ItemStack stack,TooltipContext c,List<net.minecraft.network.chat.Component> lines,TooltipFlag f){
            super.appendHoverText(stack,c,lines,f);lines.add(net.minecraft.network.chat.Component.translatableWithFallback("tooltip.slavicmyths.winter.crossbow.new","ПКМ — обычная зарядка и выстрел. Shift+ПКМ — зарядить ледяной болт; Shift+ЛКМ — выстрелить им."));
        }
    }
    @SubscribeEvent public static void trail(EntityTickEvent.Post event){
        if(event.getEntity() instanceof Arrow arrow)WinterRangedSkills.trail(arrow);
    }
    private WinterRanged(){}
}
