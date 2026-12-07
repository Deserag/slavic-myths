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

@EventBusSubscriber(modid="slavicmyths")
public final class IndustryAccessories {
    public static final DeferredHolder<Item,Item> GOGGLES=register(IndustryAccessoryDefinition.GOGGLES.id(),IndustryAccessoryDefinition.GOGGLES.slot()),RING=register(IndustryAccessoryDefinition.RING.id(),IndustryAccessoryDefinition.RING.slot()),AMULET=register(IndustryAccessoryDefinition.AMULET.id(),IndustryAccessoryDefinition.AMULET.slot()),BELT=register(IndustryAccessoryDefinition.BELT.id(),IndustryAccessoryDefinition.BELT.slot());

    static final ThreadLocal<Boolean> OUR_EFFECT=IndustryAccessoryPersistence.OUR_EFFECT;
    public static void init(){}
    static DeferredHolder<Item,Item> register(String id,String slot){return ModItems.ITEMS.register(id,()->new Accessory(id,slot));}
    public static boolean wearing(LivingEntity e,Item item){return IndustryAccessoryEffects.wearing(e,item);}
    public static boolean ore(BlockState state){return IndustryAccessoryEffects.ore(state);}
    @SubscribeEvent public static void speed(PlayerEvent.BreakSpeed e){IndustryAccessoryEffects.speed(e);}
    @SubscribeEvent public static void fall(LivingDamageEvent.Pre e){IndustryAccessoryEffects.fall(e);}
    public static int effectiveFortune(net.minecraft.core.Holder<Enchantment> enchant,ItemStack tool,net.minecraft.world.level.storage.loot.LootContext context){return IndustryAccessoryEffects.effectiveFortune(enchant,tool,context);}
    public static CompoundTag elapsed(CompoundTag source,long ticks){return IndustryAccessoryPersistence.elapsed(source,ticks);}
    static MobEffectInstance external(LivingEntity e){return IndustryAccessoryPersistence.external(e);}
    static void storeExternal(LivingEntity e,MobEffectInstance effect){IndustryAccessoryPersistence.storeExternal(e,effect);}
    @SubscribeEvent public static void externalAdded(MobEffectEvent.Added e){IndustryAccessoryEffects.externalAdded(e);}
    @SubscribeEvent public static void externalRemoved(MobEffectEvent.Remove e){IndustryAccessoryEffects.externalRemoved(e);}
    private static void goggles(LivingEntity e,boolean equipped){IndustryAccessoryPersistence.goggles(e,equipped);}
    public static final class Accessory extends IndustryItem implements ICurioItem {
        final String slot;
        Accessory(String id,String slot){super(new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON),id);this.slot=slot;}
        public boolean canEquip(SlotContext c,ItemStack s){return c.identifier().equals(slot);}
        public void onEquip(SlotContext c,ItemStack previous,ItemStack s){if(!c.entity().level().isClientSide){FolkAccessoryItem.award(c.entity(),"first_accessory");refresh(c.entity(),true);}}
        public void onUnequip(SlotContext c,ItemStack next,ItemStack s){if(!c.entity().level().isClientSide)refresh(c.entity(),next.is(this)||CuriosApi.getCuriosInventory(c.entity()).map(h->h.findCurios(s2->s2.is(this)).stream().anyMatch(r->!(r.slotContext().identifier().equals(c.identifier())&&r.slotContext().index()==c.index()))).orElse(false));}
        public void curioTick(SlotContext c,ItemStack s){if(!c.entity().level().isClientSide&&c.identifier().equals(slot)&&c.entity().tickCount%20==0)refresh(c.entity(),true);}
        void refresh(LivingEntity e,boolean equipped){IndustryAccessoryEffects.refresh(this,e,equipped);}

    }
    private IndustryAccessories(){}
}
