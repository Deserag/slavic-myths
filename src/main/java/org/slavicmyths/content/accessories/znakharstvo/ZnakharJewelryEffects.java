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
import static org.slavicmyths.content.accessories.znakharstvo.ZnakharJewelry.*;
import static org.slavicmyths.content.accessories.znakharstvo.ZnakharJewelryState.*;
import static org.slavicmyths.content.accessories.znakharstvo.ZnakharJewelryState.now;
import static org.slavicmyths.content.accessories.znakharstvo.ZnakharJewelryState.state;
import static org.slavicmyths.content.accessories.znakharstvo.ZnakharJewelryState.ready;
import static org.slavicmyths.content.accessories.znakharstvo.ZnakharJewelryState.spend;

/** Family-internal effect execution; facade retains event wiring. */
final class ZnakharJewelryEffects {
static final ResourceLocation HEALTH=ResourceLocation.fromNamespaceAndPath("slavicmyths","znakhar_jewelry_health");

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

public static void tooltip(ItemTooltipEvent e){
        Kind k=kind(e.getItemStack());
        if(k!=null){e.getToolTip().add(Component.literal("Знахарское насыщение: "+k.name).withStyle(ChatFormatting.GOLD));e.getToolTip().add(Component.literal(k.description).withStyle(ChatFormatting.GRAY));}
    }

public static void tick(PlayerTickEvent.Post e){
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

public static void heal(LivingHealEvent e){
        if(e.getEntity() instanceof ServerPlayer p&&e.getAmount()>0&&wears(p,Kind.HEALER))e.setAmount(e.getAmount()*1.15F);
    }

public static void hit(LivingDamageEvent.Post e){
        if(e.getNewDamage()<=0||!e.getSource().is(DamageTypes.PLAYER_ATTACK)||!(e.getSource().getDirectEntity() instanceof ServerPlayer p)
            ||!CombatTargeting.canAttack(p,e.getEntity()))return;
        if(wears(p,Kind.VAMPIRISM)&&p.getHealth()<p.getMaxHealth())p.heal(Math.min(2F,e.getNewDamage()*.10F));
        if(e.getEntity().isAlive()&&wears(p,Kind.POISONER)&&ready(p,Kind.POISONER)
            &&e.getEntity().addEffect(new MobEffectInstance(MobEffects.POISON,60,0),p))spend(p,Kind.POISONER,200);
    }

public static void rescue(LivingDeathEvent e){
        if(e.isCanceled()||!(e.getEntity() instanceof ServerPlayer p)||p.isCreative()||p.isSpectator()
            ||e.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)||!wearsOnDeath(p)||!ready(p,Kind.LAST_CHANCE))return;
        spend(p,Kind.LAST_CHANCE,18000);
        e.setCanceled(true);p.setHealth(1F);p.invulnerableTime=Math.max(p.invulnerableTime,40);
        p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE,100,1));
        p.playSound(net.minecraft.sounds.SoundEvents.TOTEM_USE,1F,1F);
    }

static boolean wearsOnDeath(ServerPlayer p){
        return CuriosApi.getCuriosInventory(p).map(h->h.findCurios(s->kind(s)==Kind.LAST_CHANCE&&eligible(s)).stream()
            .anyMatch(r->SLOTS.contains(r.slotContext().identifier()))).orElse(false);
    }
    private ZnakharJewelryEffects() { }
}
