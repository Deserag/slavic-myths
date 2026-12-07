package org.slavicmyths.content.accessories.industry;
import org.slavicmyths.industry.*;
import java.util.List;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.tags.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.effect.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.enchantment.*;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.living.*;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.content.accessories.FolkAccessoryItem;
import org.slavicmyths.registry.ModItems;
import org.slavicmyths.content.runes.Runes;
import top.theillusivec4.curios.api.*;
import top.theillusivec4.curios.api.type.capability.ICurioItem;
import static org.slavicmyths.content.accessories.industry.IndustryAccessories.*;
import static org.slavicmyths.content.accessories.industry.IndustryAccessoryPersistence.goggles;

/** Family-internal effect execution; facade retains event wiring. */
final class IndustryAccessoryEffects {
static final TagKey<net.minecraft.world.level.block.Block> ORES=BlockTags.create(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("c","ores"));

public static boolean wearing(LivingEntity e,Item item){return CuriosApi.getCuriosInventory(e).map(h->h.findCurios(s->s.getItem()==item).stream().anyMatch(r->r.slotContext().identifier().equals(((Accessory)item).slot))).orElse(false);}

public static boolean ore(BlockState state){return state.is(ORES);}

public static void speed(PlayerEvent.BreakSpeed e){var p=e.getEntity();var tool=p.getMainHandItem();if(tool.getItem() instanceof PickaxeItem&&ore(e.getState())&&tool.isCorrectToolForDrops(e.getState()))e.setNewSpeed((float)(e.getNewSpeed()*org.slavicmyths.content.runes.AdvancedRunes.mining(e,wearing(p,RING.get()))));}

public static void fall(LivingDamageEvent.Pre e){if(!e.getEntity().level().isClientSide&&e.getSource().is(net.minecraft.world.damagesource.DamageTypes.FALL)&&wearing(e.getEntity(),AMULET.get()))e.setNewDamage(e.getNewDamage()*.75F);}

public static int effectiveFortune(net.minecraft.core.Holder<Enchantment> enchant,ItemStack tool,net.minecraft.world.level.storage.loot.LootContext context){
        int base=EnchantmentHelper.getItemEnchantmentLevel(enchant,tool);var state=context.getParamOrNull(net.minecraft.world.level.storage.loot.parameters.LootContextParams.BLOCK_STATE);
        if(!enchant.is(Enchantments.FORTUNE)||state==null||!ore(state)||!(tool.getItem() instanceof PickaxeItem)||!tool.isCorrectToolForDrops(state)||(!Runes.has(tool,"fortune_1")&&!Runes.has(tool,"mastery_iv")))return base;
        var silk=context.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.SILK_TOUCH);
        return org.slavicmyths.content.runes.CraftRuneRules.fortune(base,Runes.has(tool,"fortune_1"),Runes.has(tool,"mastery_iv"),EnchantmentHelper.getItemEnchantmentLevel(silk,tool)>0);
    }

public static void externalAdded(MobEffectEvent.Added e){if(!e.getEntity().level().isClientSide&&!OUR_EFFECT.get()&&e.getEntity().getPersistentData().getBoolean("IndustryGogglesNV")&&e.getEffectInstance().is(MobEffects.NIGHT_VISION)){
        var old=external(e.getEntity());if(old==null)old=new MobEffectInstance(e.getEffectInstance());else old.update(e.getEffectInstance());storeExternal(e.getEntity(),old);
    }}

public static void externalRemoved(MobEffectEvent.Remove e){if(!e.getEntity().level().isClientSide&&!OUR_EFFECT.get()&&e.getEffect().equals(MobEffects.NIGHT_VISION))storeExternal(e.getEntity(),null);}
    private IndustryAccessoryEffects() { }

static void refresh(IndustryAccessories.Accessory accessory,LivingEntity e,boolean equipped){if(accessory==GOGGLES.get())goggles(e,equipped);if(accessory==BELT.get()){modifier(e,Attributes.ARMOR,"underground_guard_armor",equipped?1:0);modifier(e,Attributes.KNOCKBACK_RESISTANCE,"underground_guard_knockback",equipped?.10:0);}}

static void modifier(LivingEntity e,net.minecraft.core.Holder<Attribute> type,String name,double value){var a=e.getAttribute(type);if(a==null)return;var id=Industry.id(name);a.removeModifier(id);if(value>0)a.addTransientModifier(new AttributeModifier(id,value,AttributeModifier.Operation.ADD_VALUE));}
}
