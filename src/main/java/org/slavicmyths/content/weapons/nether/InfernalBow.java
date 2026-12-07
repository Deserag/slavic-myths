package org.slavicmyths.content.weapons.nether;



import org.slavicmyths.content.weapons.nether.NetherWeaponSpec.Effects;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.Level;

/** Both bows preserve vanilla ammunition, enchantments and the existing FieldBow shot pipeline. */
public class InfernalBow extends org.slavicmyths.combat.FieldBowItem {
    private static final class Shot {
        final ServerPlayer owner;
        final ItemStack stack;
        final boolean requested, quick;
        boolean committed, special;
        Shot(ServerPlayer player, ItemStack held, boolean skill) {
            this(player,held,skill,false);
        }
        Shot(ServerPlayer player, ItemStack held, boolean skill, boolean quickShot) {
            owner=player;stack=held;requested=skill;quick=quickShot;
        }
    }
    private static final ThreadLocal<Shot> SHOT=new ThreadLocal<>();
    private final boolean empowered;

    public InfernalBow() { this(false); }
    protected InfernalBow(boolean upgrade) {
        super(true,new Item.Properties().durability((upgrade?NetherWeaponSpec.EMPOWERED_BOW:NetherWeaponSpec.BOW).durability).fireResistant().rarity(Rarity.valueOf((upgrade?NetherWeaponSpec.EMPOWERED_BOW:NetherWeaponSpec.BOW).rarity().name())));
        empowered=upgrade;
    }
    public static final class Empowered extends InfernalBow {
        public Empowered() { super(true); }
    }

    public boolean empowered() { return empowered; }
    @Override public net.minecraft.network.chat.Component getName(ItemStack stack) {
        return net.minecraft.network.chat.Component.translatableWithFallback(
            empowered?"item.slavicmyths.empowered_infernal_bow":"item.slavicmyths.infernal_bow",
            empowered?"Усиленный адский лук":"Адский лук");
    }
    private String skillId() { return empowered?"empowered_infernal_bow":"infernal_bow"; }
    @Override public int drawTicks() { return NetherWeaponSpec.bowShot(empowered).drawTicks(); }
    @Override public float drawPower(int ticks) { if(ticks<4)return 0; return Math.min(1F,.5F+.5F*(ticks-4F)/(drawTicks()-4F)); }

    @Override public void releaseUsing(ItemStack stack,Level level,LivingEntity user,int remaining) {
        if (!(user instanceof ServerPlayer player)) {super.releaseUsing(stack,level,user,remaining);return;}
        if(player.isShiftKeyDown()&&!NetherSkills.ready(player,stack,skillId())){NetherSkills.waitMessage(player,stack,skillId());}
        Shot prior=SHOT.get();
        SHOT.set(new Shot(player,stack,player.isShiftKeyDown()&&NetherSkills.ready(player,stack,skillId())));
        try { super.releaseUsing(stack,level,user,remaining); }
        finally { if(prior==null)SHOT.remove();else SHOT.set(prior); }
    }

    /** Independent Shift+LMB action: uses the same ammunition and projectile pipeline as the native bow. */
    public boolean quickShot(ServerPlayer player,ItemStack stack) {
        if(stack!=player.getMainHandItem()||!player.isAlive()||player.isSpectator()||player.isUsingItem())return false;
        ItemStack ammo=player.getProjectile(stack);
        boolean creative=player.hasInfiniteMaterials();
        if(ammo.isEmpty()&&!creative)return false;
        int held=net.neoforged.neoforge.event.EventHooks.onArrowLoose(stack,player.serverLevel(),player,8,!ammo.isEmpty()||creative);
        if(held<0)return false;
        if(ammo.isEmpty())ammo=new ItemStack(net.minecraft.world.item.Items.ARROW);
        var list=draw(stack,ammo,player);
        if(list.isEmpty())return false;
        Shot prior=SHOT.get(),quick=new Shot(player,stack,false,true);
        SHOT.set(quick);
        try {
            shoot(player.serverLevel(),player,InteractionHand.MAIN_HAND,stack,list,NetherWeaponSpec.bowShot(empowered).quickSpeed(),.9F,false,null);
        } finally {if(prior==null)SHOT.remove();else SHOT.set(prior);}
        if(!quick.committed)return false;
        player.awardStat(net.minecraft.stats.Stats.ITEM_USED.get(this));
        player.serverLevel().sendParticles(net.minecraft.core.particles.ParticleTypes.SMALL_FLAME,
            player.getX(),player.getEyeY(),player.getZ(),8,.15,.15,.15,.02);
        return true;
    }

    @Override protected void shoot(ServerLevel server,LivingEntity owner,InteractionHand hand,ItemStack weapon,List<ItemStack> ammo,float velocity,float inaccuracy,boolean critical,LivingEntity target) {
        if(ammo.isEmpty())return;
        super.shoot(server,owner,hand,weapon,List.of(ammo.getFirst()),velocity,inaccuracy,critical,target);
    }

    @Override protected int getDurabilityUse(ItemStack ammo) {
        Shot shot=SHOT.get();
        return shot!=null&&shot.special?4:1;
    }

    @Override protected void shootProjectile(LivingEntity owner,Projectile projectile,int index,float velocity,float inaccuracy,float angle,LivingEntity target) {
        super.shootProjectile(owner,projectile,index,velocity,inaccuracy,angle,target);
        if(!(projectile instanceof AbstractArrow arrow))return;
        Shot shot=SHOT.get();
        boolean quick=shot!=null&&shot.owner==owner&&shot.quick;
        boolean special=shot!=null&&shot.owner==owner&&shot.requested&&velocity>=3.599F;
        float raw=quick?org.slavicmyths.combat.abilities.LegendaryAbilityTuning.infernalQuickDamage(empowered):(special?NetherWeaponSpec.bowShot(empowered).specialDamage():NetherWeaponSpec.bowShot(empowered).damage()*Math.min(1F,velocity/3.6F));
        arrow.getPersistentData().putFloat(NetherWeaponState.INFERNAL_RAW,raw);
        arrow.getPersistentData().putBoolean(NetherWeaponState.INFERNAL_SKILL,special);
        arrow.getPersistentData().putBoolean(NetherWeaponState.INFERNAL_EMPOWERED,empowered);
        arrow.setBaseDamage(NetherWeaponRules.bowBase(raw,arrow.getDeltaMovement().length()));
        arrow.igniteForSeconds(Effects.BOW_FIRE_SECONDS);
        if(quick)shot.committed=true;
        if(special&&!shot.committed){
            shot.special=true;shot.committed=true;
            NetherSkills.consume(shot.owner,shot.stack,skillId());
            shot.owner.serverLevel().sendParticles(net.minecraft.core.particles.ParticleTypes.SMALL_FLAME,shot.owner.getX(),shot.owner.getEyeY(),shot.owner.getZ(),5,.15,.1,.15,.01);
        }
    }

    @Override public void appendHoverText(ItemStack stack,Item.TooltipContext context,List<net.minecraft.network.chat.Component> lines,TooltipFlag flag) {
        super.appendHoverText(stack,context,lines,flag);
        lines.add(net.minecraft.network.chat.Component.translatable(empowered?"tooltip.slavicmyths.infernal_bow.upgraded":"tooltip.slavicmyths.infernal_bow.normal"));
        lines.add(net.minecraft.network.chat.Component.translatable(empowered?"tooltip.slavicmyths.infernal_bow.stats.upgraded":"tooltip.slavicmyths.infernal_bow.stats.normal",drawTicks()));
        lines.add(net.minecraft.network.chat.Component.translatable(empowered?"tooltip.slavicmyths.infernal_bow.effect.upgraded":"tooltip.slavicmyths.infernal_bow.effect.normal"));
        lines.add(net.minecraft.network.chat.Component.translatable(empowered?"tooltip.slavicmyths.infernal_bow.skill.upgraded":"tooltip.slavicmyths.infernal_bow.skill.normal"));
    }

    @Override public boolean isValidRepairItem(ItemStack stack,ItemStack addition) {
        return NetherWeapons.TIER.getRepairIngredient().test(addition);
    }
}
