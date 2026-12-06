package org.slavicmyths.content.accessories.znakharstvo;
import org.slavicmyths.znakharstvo.*;

import java.util.*;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.CustomData;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.*;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.combat.CombatTargeting;
import org.slavicmyths.registry.ModItems;
import top.theillusivec4.curios.api.CuriosApi;

@EventBusSubscriber(modid="slavicmyths")
public final class ZnakharJewelry {
    private static final String EFFECT="ZnakharJewelryEffect", PREFIX="ZnakharJewelryReady_";
    private static final ResourceLocation HEALTH=ResourceLocation.fromNamespaceAndPath("slavicmyths","znakhar_jewelry_health");
    private static final Set<String> SLOTS=Set.of("ring","necklace","charm","belt");
    enum Kind {
        VITALITY("vitality","живучести","Дополнительные 4 HP (2 сердца)."),
        VAMPIRISM("vampirism","вампиризма","Восстанавливает 10% урона ближнего боя, не более 2 HP за удар."),
        CLEANSING("cleansing","очищения","Снимает один обычный вредный эффект раз в 60 секунд."),
        HEALER("healer","лекаря","Увеличивает получаемое исцеление на 15%."),
        POISONER("poisoner","отравителя","Отравляет цель на 3 секунды; перерыв 10 секунд."),
        LAST_CHANCE("last_chance","последнего шанса","Спасает от смерти, оставляя 1 HP; перерыв 15 минут.");
        final String id,name,description;
        Kind(String id,String name,String description){this.id=id;this.name=name;this.description=description;}
        static Kind byId(String id){for(Kind k:values())if(k.id.equals(id))return k;return null;}
    }
    public static void register(Map<String,DeferredHolder<Item,Item>> items){
        for(Kind k:Kind.values())items.put("template_"+k.id,ModItems.ITEMS.register("znakhar_template_"+k.id,()->new Template(k)));
    }
    private static final class Template extends Item {
        final Kind kind;
        Template(Kind k){super(new Properties().stacksTo(16).rarity(Rarity.UNCOMMON));kind=k;}
        @Override public Component getName(ItemStack stack){return ZnakharCatalog.name("template_"+kind.id,Component.translatableWithFallback("item.slavicmyths.znakhar_template_"+kind.id,"Шаблон "+kind.name));}
        @Override public void appendHoverText(ItemStack s,TooltipContext c,List<Component> lines,TooltipFlag f){
            lines.add(Component.literal(kind.description));
            lines.add(Component.literal("Шаблон в основную руку, украшение в другую; ПКМ по свободному алтарю.").withStyle(ChatFormatting.GRAY));
        }
    }
    private static Kind kind(ItemStack s){return Kind.byId(s.getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag().getString(EFFECT));}
    private static boolean eligible(ItemStack s){
        if(s.isEmpty()||s.getCount()!=1||!net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(s.getItem()).getNamespace().equals("slavicmyths"))return false;
        for(String slot:SLOTS)if(s.is(TagKey.create(Registries.ITEM,ResourceLocation.fromNamespaceAndPath("curios",slot))))return true;
        return false;
    }
    public static boolean offer(Player player,InteractionHand hand,boolean free){
        ItemStack template=player.getItemInHand(hand);
        if(!(template.getItem() instanceof Template t))return false;
        if(!(player instanceof ServerPlayer p)||p.isSpectator())return true;
        ItemStack jewel=p.getItemInHand(hand==InteractionHand.MAIN_HAND?InteractionHand.OFF_HAND:InteractionHand.MAIN_HAND);
        if(!free||!eligible(jewel)||kind(jewel)!=null){
            p.displayClientMessage(Component.literal(!free?"Сначала завершите текущий обряд.":"Требуется одно ненасыщенное украшение в другой руке."),true);
            return true;
        }
        CustomData.update(DataComponents.CUSTOM_DATA,jewel,n->n.putString(EFFECT,t.kind.id));
        if(!p.getAbilities().instabuild)template.shrink(1);
        p.getInventory().setChanged();
        p.playSound(net.minecraft.sounds.SoundEvents.ENCHANTMENT_TABLE_USE,1F,1F);
        p.displayClientMessage(Component.literal("Украшение насыщено: "+t.kind.name),true);
        return true;
    }
    private static boolean wears(ServerPlayer p,Kind k){
        return p.isAlive()&&!p.isSpectator()&&CuriosApi.getCuriosInventory(p).map(h->h.findCurios(s->kind(s)==k&&eligible(s)).stream()
            .anyMatch(r->SLOTS.contains(r.slotContext().identifier()))).orElse(false);
    }
    private static long now(ServerPlayer p){return p.serverLevel().getServer().overworld().getGameTime();}
    private static net.minecraft.nbt.CompoundTag state(ServerPlayer p){
        var root=p.getPersistentData();
        if(!root.contains(Player.PERSISTED_NBT_TAG,10))root.put(Player.PERSISTED_NBT_TAG,new net.minecraft.nbt.CompoundTag());
        return root.getCompound(Player.PERSISTED_NBT_TAG);
    }
    private static boolean ready(ServerPlayer p,Kind k){return now(p)>=state(p).getLong(PREFIX+k.id);}
    private static void spend(ServerPlayer p,Kind k,int ticks){state(p).putLong(PREFIX+k.id,now(p)+ticks);}
    @SubscribeEvent public static void tooltip(ItemTooltipEvent e){
        Kind k=kind(e.getItemStack());
        if(k!=null){e.getToolTip().add(Component.literal("Знахарское насыщение: "+k.name).withStyle(ChatFormatting.GOLD));e.getToolTip().add(Component.literal(k.description).withStyle(ChatFormatting.GRAY));}
    }
    @SubscribeEvent public static void tick(PlayerTickEvent.Post e){
        if(!(e.getEntity() instanceof ServerPlayer p))return;
        var a=p.getAttribute(Attributes.MAX_HEALTH);
        if(a!=null){
            if(wears(p,Kind.VITALITY)){if(a.getModifier(HEALTH)==null)a.addTransientModifier(new AttributeModifier(HEALTH,4,AttributeModifier.Operation.ADD_VALUE));}
            else if(a.getModifier(HEALTH)!=null){a.removeModifier(HEALTH);if(p.getHealth()>p.getMaxHealth())p.setHealth(p.getMaxHealth());}
        }
        if(p.tickCount%20!=0||!wears(p,Kind.CLEANSING)||!ready(p,Kind.CLEANSING))return;
        for(var effect:List.copyOf(p.getActiveEffects())){
            if(effect.getEffect().value().getCategory()==MobEffectCategory.HARMFUL
                &&effect.getEffect().unwrapKey().map(k->k.location().getNamespace().equals("minecraft")).orElse(false)
                &&p.removeEffect(effect.getEffect())){spend(p,Kind.CLEANSING,1200);break;}
        }
    }
    @SubscribeEvent public static void heal(LivingHealEvent e){
        if(e.getEntity() instanceof ServerPlayer p&&e.getAmount()>0&&wears(p,Kind.HEALER))e.setAmount(e.getAmount()*1.15F);
    }
    @SubscribeEvent public static void hit(LivingDamageEvent.Post e){
        if(e.getNewDamage()<=0||!e.getSource().is(DamageTypes.PLAYER_ATTACK)||!(e.getSource().getDirectEntity() instanceof ServerPlayer p)
            ||!CombatTargeting.canAttack(p,e.getEntity()))return;
        if(wears(p,Kind.VAMPIRISM)&&p.getHealth()<p.getMaxHealth())p.heal(Math.min(2F,e.getNewDamage()*.10F));
        if(e.getEntity().isAlive()&&wears(p,Kind.POISONER)&&ready(p,Kind.POISONER)
            &&e.getEntity().addEffect(new MobEffectInstance(MobEffects.POISON,60,0),p))spend(p,Kind.POISONER,200);
    }
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void rescue(LivingDeathEvent e){
        if(e.isCanceled()||!(e.getEntity() instanceof ServerPlayer p)||p.isCreative()||p.isSpectator()
            ||e.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)||!wearsOnDeath(p)||!ready(p,Kind.LAST_CHANCE))return;
        spend(p,Kind.LAST_CHANCE,18000);
        e.setCanceled(true);p.setHealth(1F);p.invulnerableTime=Math.max(p.invulnerableTime,40);
        p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE,100,1));
        p.playSound(net.minecraft.sounds.SoundEvents.TOTEM_USE,1F,1F);
    }
    private static boolean wearsOnDeath(ServerPlayer p){
        return CuriosApi.getCuriosInventory(p).map(h->h.findCurios(s->kind(s)==Kind.LAST_CHANCE&&eligible(s)).stream()
            .anyMatch(r->SLOTS.contains(r.slotContext().identifier()))).orElse(false);
    }
    private ZnakharJewelry(){}
}
