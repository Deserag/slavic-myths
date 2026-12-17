package org.slavicmyths.znakharstvo;

import java.util.List;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import org.slavicmyths.combat.CombatTargeting;
import org.slavicmyths.combat.MythDamageSources;

/** Ritual state is server-owned and stored on the individual item stack. */
@EventBusSubscriber(modid="slavicmyths")
public final class ZnakharDolls {
    private static final String SAMPLE="ZnakharSample",NAME="ZnakharTargetName",CHARGE="ZnakharRitualCharge",READY="ZnakharRitualReady",DEATH_READY="ZnakharDeathReady";
    public static final ModConfigSpec CONFIG;
    private static final ModConfigSpec.BooleanValue PVP_EXECUTION;
    static {
        var b=new ModConfigSpec.Builder();
        PVP_EXECUTION=b.comment("Allow ritual execution of other players; server PvP must also be enabled.").define("allowRitualPvpExecution",false);
        CONFIG=b.build();
    }
    enum Kind {
        WEAKNESS("weakness", "Состав немощи"),
        IMMOBILITY("immobility", "Состав неподвижности"),
        HUNGER("hunger", "Состав голода"),
        NIGHTMARE("nightmare", "Состав кошмаров"),
        LIFT("lift", "Состав притяжения"),
        HEAL("heal", "Состав исцеления"),
        DEATH("death", "Состав смертного часа");
        final String id,name;
        Kind(String id,String name){this.id=id;this.name=name;}
        static Kind byId(String id){for(Kind k:values())if(k.id.equals(id))return k;return null;}
    }
    private static CompoundTag tag(ItemStack stack){return stack.getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag();}
    static boolean hasSample(ItemStack stack){return tag(stack).hasUUID(SAMPLE);}
    static void clearSample(ItemStack stack){CustomData.update(DataComponents.CUSTOM_DATA,stack,n->{n.remove(SAMPLE);n.remove(NAME);});}
    static ItemStack bound(ItemStack out,ItemStack needle){
        CompoundTag source=tag(needle);
        if(!source.hasUUID(SAMPLE))return ItemStack.EMPTY;
        CustomData.update(DataComponents.CUSTOM_DATA,out,n->{n.putUUID(SAMPLE,source.getUUID(SAMPLE));n.putString(NAME,source.getString(NAME));});
        return out;
    }
    private static boolean protectedTarget(LivingEntity e){return e.getType().is(CombatTargeting.BOSS)||e.getType().is(CombatTargeting.PROXY)||CombatTargeting.sceneProtected(e)||org.slavicmyths.content.runes.AdvancedRunes.boss(e);}
    private static CompoundTag persisted(Player p){
        var root=p.getPersistentData();
        if(!root.contains(Player.PERSISTED_NBT_TAG,10))root.put(Player.PERSISTED_NBT_TAG,new CompoundTag());
        return root.getCompound(Player.PERSISTED_NBT_TAG);
    }
    public static final class Needle extends Item {
        Needle(){super(new Properties().stacksTo(1));}
        @Override public Component getName(ItemStack stack){return ZnakharCatalog.name("ritual_needle",Component.translatableWithFallback("item.slavicmyths.znakhar_ritual_needle","Обрядовая игла"));}
        @Override public void appendHoverText(ItemStack s,TooltipContext c,List<Component> lines,TooltipFlag f){
            lines.add(Component.literal(hasSample(s)?"Образец: "+tag(s).getString(NAME):"Ударьте цель, чтобы взять образец."));
        }
    }
    @SubscribeEvent public static void sample(LivingDamageEvent.Post event){
        if(event.getNewDamage()<=0||!event.getSource().is(DamageTypes.PLAYER_ATTACK)||!(event.getSource().getDirectEntity() instanceof ServerPlayer p))return;
        ItemStack needle=p.getMainHandItem();
        LivingEntity target=event.getEntity();
        if(!(needle.getItem() instanceof Needle)||!target.isAlive()||protectedTarget(target)||!CombatTargeting.canAttack(p,target))return;
        if(hasSample(needle)&&!p.isShiftKeyDown())return;
        CustomData.update(DataComponents.CUSTOM_DATA,needle,n->{n.putUUID(SAMPLE,target.getUUID());n.putString(NAME,target.getName().getString());});
        p.displayClientMessage(Component.literal("Образец получен: "+target.getName().getString()),true);
    }
    public static final class Compound extends Item {
        private final Kind kind;
        Compound(Kind k){super(new Properties().stacksTo(16).rarity(k==Kind.DEATH?Rarity.RARE:Rarity.UNCOMMON));kind=k;}
        @Override public Component getName(ItemStack s){return ZnakharCatalog.name("ritual_"+kind.id,Component.translatableWithFallback("item.slavicmyths.znakhar_ritual_"+kind.id,kind.name));}
        @Override public void appendHoverText(ItemStack s,TooltipContext c,List<Component> lines,TooltipFlag f){lines.add(Component.literal("Возьмите привязанную куклу в другую руку и нажмите ПКМ."));}
        @Override public InteractionResultHolder<ItemStack> use(Level level,Player player,InteractionHand hand){
            ItemStack item=player.getItemInHand(hand),doll=player.getItemInHand(hand==InteractionHand.MAIN_HAND?InteractionHand.OFF_HAND:InteractionHand.MAIN_HAND);
            if(!doll.is(ZnakharContent.item("doll_bound"))||!hasSample(doll)||Kind.byId(tag(doll).getString(CHARGE))!=null||player.isSpectator())return InteractionResultHolder.fail(item);
            if(!level.isClientSide){
                CustomData.update(DataComponents.CUSTOM_DATA,doll,n->n.putString(CHARGE,kind.id));
                ZnakharFeedback.sound(player,false);
                if(!player.getAbilities().instabuild){item.shrink(1);ItemStack bag=new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("slavicmyths","cloth_bag")));if(!player.getInventory().add(bag))player.drop(bag,false);}
            }
            return InteractionResultHolder.sidedSuccess(item,level.isClientSide);
        }
    }
    public static final class Doll extends Item {
        private final boolean bound;
        Doll(boolean bound){super(new Properties().stacksTo(1));this.bound=bound;}
        @Override public Component getName(ItemStack s){return ZnakharCatalog.name(bound?"doll_bound":"doll_blank",Component.translatableWithFallback(bound?"item.slavicmyths.znakhar_doll_bound":"item.slavicmyths.znakhar_doll_blank",bound?"Кукла-подобие":"Пустая кукла-подобие"));}
        @Override public void appendHoverText(ItemStack s,TooltipContext c,List<Component> lines,TooltipFlag f){
            if(!bound){lines.add(Component.literal("Привяжите к цели на знахарском столе."));return;}
            var n=tag(s);lines.add(Component.literal("Цель: "+n.getString(NAME)));
            Kind k=Kind.byId(n.getString(CHARGE));lines.add(Component.literal(k==null?"Состав не нанесён":k.name));
        }
        @Override public InteractionResultHolder<ItemStack> use(Level level,Player player,InteractionHand hand){
            ItemStack doll=player.getItemInHand(hand);
            var n=tag(doll);Kind k=Kind.byId(n.getString(CHARGE));
            if(!bound||!n.hasUUID(SAMPLE)||k==null||player.isSpectator())return InteractionResultHolder.pass(doll);
            if(!level.isClientSide&&player instanceof ServerPlayer p){
                long now=p.serverLevel().getServer().overworld().getGameTime();
                if(persisted(p).getLong(READY)>now)return InteractionResultHolder.fail(doll);
                var entity=p.serverLevel().getEntity(n.getUUID(SAMPLE));
                if(!(entity instanceof LivingEntity target)||!target.isAlive()||target.distanceToSqr(p)>4096||protectedTarget(target))return InteractionResultHolder.fail(doll);
                if(k==Kind.HEAL){if(target.getHealth()>=target.getMaxHealth()||target instanceof Player other&&other.isSpectator())return InteractionResultHolder.fail(doll);}
                else if(!CombatTargeting.canAttack(p,target))return InteractionResultHolder.fail(doll);
                if((k==Kind.IMMOBILITY||k==Kind.LIFT)&&!CombatTargeting.canControl(p,target))return InteractionResultHolder.fail(doll);
                if(k==Kind.DEATH&&(target.getHealth()>=50F||persisted(p).getLong(DEATH_READY)>now||target instanceof Player&&!PVP_EXECUTION.get()))return InteractionResultHolder.fail(doll);
                // Spend before invoking any damage callbacks to prevent reentrant duplication.
                CustomData.update(DataComponents.CUSTOM_DATA,doll,t->t.remove(CHARGE));
                persisted(p).putLong(READY,now+200);
                if(k==Kind.DEATH)persisted(p).putLong(DEATH_READY,now+18000);
                switch(k){
                    case WEAKNESS -> target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS,200,1),p);
                    case IMMOBILITY -> target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,100,4),p);
                    case HUNGER -> {if(target instanceof Player victim){victim.causeFoodExhaustion(12F);victim.addEffect(new MobEffectInstance(MobEffects.HUNGER,200,1),p);}else target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS,200,0),p);}
                    case NIGHTMARE -> {target.addEffect(new MobEffectInstance(MobEffects.BLINDNESS,120,0),p);target.addEffect(new MobEffectInstance(MobEffects.DARKNESS,120,0),p);}
                    case LIFT -> target.addEffect(new MobEffectInstance(MobEffects.LEVITATION,40,1),p);
                    case HEAL -> target.heal(8F);
                    case DEATH -> target.hurt(MythDamageSources.periodic("rune_execute",p),Math.max(100,target.getMaxHealth()*4));
                }
                ZnakharFeedback.burst(target,k==Kind.HEAL?ZnakharFeedback.Tone.HEAL:ZnakharFeedback.Tone.RITUAL);
                ZnakharFeedback.sound(p,false);
                p.displayClientMessage(Component.literal(k.name+" — "+target.getName().getString()),true);
            }
            return InteractionResultHolder.sidedSuccess(doll,level.isClientSide);
        }
    }
    private ZnakharDolls(){}
}
