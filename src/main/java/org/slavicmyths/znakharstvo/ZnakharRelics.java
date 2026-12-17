package org.slavicmyths.znakharstvo;

import java.util.*;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.CustomData;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.*;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.combat.CombatTargeting;
import org.slavicmyths.registry.ModItems;

@EventBusSubscriber(modid="slavicmyths")
public final class ZnakharRelics {
    private static final String STATE="SlavicZnakharRelics", ITEM_END="ZnakharRelicUntil", RESCUE="RescueUntil", BLOOD="BloodUntil";
    public enum Kind {
        LAST_BREATH("last_breath","Последнее дыхание","При здоровье ниже 10% даёт защиту и регенерацию.",300,false),
        CLEANSE("cleanse","Очищение души","Автоматически снимает обычные вредные эффекты.",180,false),
        FOOD("food","Неиссякаемый источник","При сильном голоде восстанавливает сытость.",300,false),
        BLOOD("blood","Кровавая жатва","При низком здоровье на 20 секунд даёт вампиризм.",300,false),
        GUARD("guard","Защитный круг","При окружении врагами даёт сопротивление.",300,false),
        GHOST("ghost","Призрачное спасение","Спасает от смерти, даёт невидимость и скорость.",600,false),
        REBIRTH("rebirth","Дар возрождения","Спасает от смерти и восстанавливает всё здоровье.",900,true),
        DEATH_CALL("death_call","Зов смерти","Спасает от смерти и наносит врагам рядом 150% максимального здоровья владельца.",900,true),
        NATURE("nature","Сердце природы","При низком здоровье восстанавливает половину максимума.",300,true),
        FROST("frost","Морозное спасение","Спасает от смерти и замораживает врагов рядом.",600,true);
        final String id,name,description;final int seconds;final boolean reusable;
        Kind(String id,String name,String description,int seconds,boolean reusable){this.id=id;this.name=name;this.description=description;this.seconds=seconds;this.reusable=reusable;}
    }
    public static void register(Map<String,DeferredHolder<Item,Item>> items){
        for(var kind:Kind.values())items.put("relic_"+kind.id,ModItems.ITEMS.register("znakhar_relic_"+kind.id,()->new Relic(kind)));
    }
    private static final class Relic extends Item {
        final Kind kind;
        Relic(Kind kind){super(new Properties().stacksTo(1).rarity(kind.reusable?Rarity.EPIC:Rarity.UNCOMMON));this.kind=kind;}
        @Override public Component getName(ItemStack stack){return ZnakharCatalog.name("relic_"+kind.id,Component.translatableWithFallback("item.slavicmyths.znakhar_relic_"+kind.id,kind.name));}
        @Override public void appendHoverText(ItemStack s,TooltipContext c,List<Component> lines,TooltipFlag f){
            lines.add(Component.literal(kind.description));
            lines.add(Component.literal("Активируется из инвентаря").withStyle(ChatFormatting.GOLD));
            lines.add(Component.literal((kind.reusable?"Многоразовый":"Одноразовый")+" · КД "+kind.seconds/60+" мин."));
        }
    }
    private static long now(ServerPlayer p){return p.server.overworld().getGameTime();}
    private static CompoundTag state(ServerPlayer p){return p.getPersistentData().getCompound(STATE);}
    private static void set(ServerPlayer p,String key,long end){var s=state(p);s.putLong(key,end);p.getPersistentData().put(STATE,s);}
    private static long itemEnd(ItemStack s){return s.getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag().getLong(ITEM_END);}
    private static ItemStack find(ServerPlayer p,Kind kind){
        if(state(p).getLong(kind.id)>now(p))return ItemStack.EMPTY;
        for(int i=0;i<p.getInventory().getContainerSize();i++){
            ItemStack stack=p.getInventory().getItem(i);
            if(stack.getItem() instanceof Relic r&&r.kind==kind&&itemEnd(stack)<=now(p))return stack;
        }
        return ItemStack.EMPTY;
    }
    private static boolean eligible(ServerPlayer p){return p.isAlive()&&!p.isCreative()&&!p.isSpectator();}
    private static boolean spend(ServerPlayer p,Kind kind){
        ItemStack stack=find(p,kind);if(stack.isEmpty())return false;
        long end=now(p)+kind.seconds*20L;
        set(p,kind.id,end);
        if(kind.reusable){var tag=stack.getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag();tag.putLong(ITEM_END,end);stack.set(DataComponents.CUSTOM_DATA,CustomData.of(tag));}
        else stack.shrink(1);
        p.getInventory().setChanged();
        p.getCooldowns().addCooldown(ZnakharContent.item("relic_"+kind.id),kind.seconds*20);
        p.displayClientMessage(Component.literal(kind.name+" — активировано"),true);
        // Death-rescue kinds already have their own totem effect below.
        if(kind!=Kind.REBIRTH&&kind!=Kind.DEATH_CALL&&kind!=Kind.FROST&&kind!=Kind.GHOST)
            ZnakharFeedback.burst(p,kind==Kind.CLEANSE?ZnakharFeedback.Tone.CLEANSE:kind==Kind.NATURE?ZnakharFeedback.Tone.HEAL:ZnakharFeedback.Tone.HERBAL);
        return true;
    }
    private static void effect(ServerPlayer p,net.minecraft.core.Holder<MobEffect> effect,int seconds,int amplifier){p.addEffect(new MobEffectInstance(effect,seconds*20,amplifier));}
    private static boolean enemy(ServerPlayer p,LivingEntity target,LivingEntity attacker){
        return CombatTargeting.canAttack(p,target,CombatTargeting.Context.AREA)&&(target==attacker||CombatTargeting.isHostileTo(p,target));
    }
    private static List<LivingEntity> enemies(ServerPlayer p,double range,LivingEntity attacker){
        return p.level().getEntitiesOfClass(LivingEntity.class,p.getBoundingBox().inflate(range),e->enemy(p,e,attacker)&&p.distanceToSqr(e)<=range*range);
    }
    private static boolean removable(MobEffectInstance a){
        return a.getEffect().value().getCategory()==MobEffectCategory.HARMFUL
            &&a.getEffect().unwrapKey().map(k->k.location().getNamespace().equals("minecraft")).orElse(false);
    }
    @SubscribeEvent(priority=EventPriority.HIGHEST)
    public static void rescue(LivingDeathEvent event){
        if(!(event.getEntity() instanceof ServerPlayer p)||p.isCreative()||p.isSpectator()||event.isCanceled()
            ||event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)||state(p).getLong(RESCUE)>now(p))return;
        Kind chosen=null;
        for(var k:List.of(Kind.REBIRTH,Kind.DEATH_CALL,Kind.FROST,Kind.GHOST))if(spend(p,k)){chosen=k;break;}
        if(chosen==null)return;
        set(p,RESCUE,now(p)+100);event.setCanceled(true);
        p.setHealth(chosen==Kind.REBIRTH?p.getMaxHealth():Math.max(1,p.getMaxHealth()*.5F));
        p.invulnerableTime=Math.max(p.invulnerableTime,40);
        if(chosen==Kind.GHOST){effect(p,MobEffects.INVISIBILITY,15,0);effect(p,MobEffects.MOVEMENT_SPEED,15,1);}
        LivingEntity attacker=event.getSource().getEntity() instanceof LivingEntity e?e:null;
        if(chosen==Kind.DEATH_CALL)for(var target:enemies(p,8,attacker))target.hurt(p.damageSources().playerAttack(p),p.getMaxHealth()*1.5F);
        if(chosen==Kind.FROST)for(var target:enemies(p,8,attacker))if(CombatTargeting.canControl(p,target)){target.setTicksFrozen(Math.max(target.getTicksFrozen(),200));target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,100,2));}
        p.serverLevel().sendParticles(ParticleTypes.TOTEM_OF_UNDYING,p.getX(),p.getY()+1,p.getZ(),36,.5,.7,.5,.15);
        p.playSound(SoundEvents.TOTEM_USE,1F,1F);
    }
    @SubscribeEvent public static void tick(PlayerTickEvent.Post event){
        if(!(event.getEntity() instanceof ServerPlayer p)||!eligible(p)||p.tickCount%10!=0)return;
        for(int i=0;i<p.getInventory().getContainerSize();i++){
            ItemStack s=p.getInventory().getItem(i);
            if(s.getItem() instanceof Relic r){
                long until=Math.max(itemEnd(s),state(p).getLong(r.kind.id));
                int left=(int)Math.min(Integer.MAX_VALUE,Math.max(0,until-now(p)));
                if(left>0&&!p.getCooldowns().isOnCooldown(r))p.getCooldowns().addCooldown(r,left);
            }
        }
        float fraction=p.getHealth()/Math.max(1,p.getMaxHealth());
        if(fraction<=.1F&&spend(p,Kind.LAST_BREATH)){effect(p,MobEffects.DAMAGE_RESISTANCE,5,4);effect(p,MobEffects.REGENERATION,5,1);}
        if(fraction<=.3F&&spend(p,Kind.NATURE))p.heal(p.getMaxHealth()*.5F);
        if(fraction<=.25F&&spend(p,Kind.BLOOD))set(p,BLOOD,now(p)+400);
        if(p.getFoodData().getFoodLevel()<=6&&spend(p,Kind.FOOD))p.getFoodData().eat(20,1F);
        if(p.getActiveEffects().stream().anyMatch(ZnakharRelics::removable)&&spend(p,Kind.CLEANSE))
            for(var a:List.copyOf(p.getActiveEffects()))if(removable(a))p.removeEffect(a.getEffect());
        if(p.tickCount%20==0&&!find(p,Kind.GUARD).isEmpty()&&enemies(p,5,null).size()>=3&&spend(p,Kind.GUARD))effect(p,MobEffects.DAMAGE_RESISTANCE,15,1);
    }
    @SubscribeEvent public static void blood(LivingDamageEvent.Post event){
        if(event.getSource().getEntity() instanceof ServerPlayer p&&eligible(p)&&event.getNewDamage()>0&&state(p).getLong(BLOOD)>now(p)
            &&CombatTargeting.canAttack(p,event.getEntity()))p.heal(Math.min(4F,event.getNewDamage()*.2F));
    }
    @SubscribeEvent public static void clone(PlayerEvent.Clone event){
        var old=event.getOriginal().getPersistentData();
        if(old.contains(STATE))event.getEntity().getPersistentData().put(STATE,old.getCompound(STATE).copy());
    }
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void drops(LivingDropsEvent event){
        LivingEntity mob=event.getEntity();
        if(mob.level().isClientSide||!(event.getSource().getEntity() instanceof ServerPlayer p)||p.isCreative()||p.isSpectator()
            ||mob.getType().is(CombatTargeting.PROXY)||mob instanceof org.slavicmyths.entity.creatures.spirits.LandSpiritEntity spirit&&spirit.morClone())return;
        String id=BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType()).toString();
        Kind kind=switch(id){case "slavicmyths:nine_mor_serpent"->Kind.DEATH_CALL;case "slavicmyths:leshy"->Kind.NATURE;case "slavicmyths:auka"->Kind.FROST;default->null;};
        if(kind!=null)event.getDrops().add(new ItemEntity(mob.level(),mob.getX(),mob.getY(),mob.getZ(),new ItemStack(ZnakharContent.item("relic_"+kind.id))));
    }
    @EventBusSubscriber(modid="slavicmyths",value=net.neoforged.api.distmarker.Dist.CLIENT)
    public static final class Tooltip {
        @SubscribeEvent public static void tooltip(net.neoforged.neoforge.event.entity.player.ItemTooltipEvent e){
            if(e.getEntity()==null||!(e.getItemStack().getItem() instanceof Relic))return;
            long left=itemEnd(e.getItemStack())-e.getEntity().level().getGameTime();
            if(left>0)e.getToolTip().add(Component.literal("До готовности: "+(left+19)/20+" сек.").withStyle(ChatFormatting.GRAY));
        }
    }
    private ZnakharRelics(){}
}
