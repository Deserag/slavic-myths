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
    static final String EFFECT="ZnakharJewelryEffect", PREFIX="ZnakharJewelryReady_";

    static final Set<String> SLOTS=Set.of("ring","necklace","charm","belt");
    enum Kind {
        VITALITY(JewelryDefinition.VITALITY),
        VAMPIRISM(JewelryDefinition.VAMPIRISM),
        CLEANSING(JewelryDefinition.CLEANSING),
        HEALER(JewelryDefinition.HEALER),
        POISONER(JewelryDefinition.POISONER),
        LAST_CHANCE(JewelryDefinition.LAST_CHANCE);
        final String id,name,description;
        Kind(JewelryDefinition definition){this.id=definition.id();this.name=definition.displayName();this.description=definition.description();}
        static Kind byId(String id){for(Kind k:values())if(k.id.equals(id))return k;return null;}
    }
    public static void register(Map<String,DeferredHolder<Item,Item>> items){
        for(Kind k:Kind.values())items.put("template_"+k.id,ModItems.ITEMS.register("znakhar_template_"+k.id,()->new Template(k)));
    }
    static final class Template extends Item {
        final Kind kind;
        Template(Kind k){super(new Properties().stacksTo(16).rarity(Rarity.UNCOMMON));kind=k;}
        @Override public Component getName(ItemStack stack){return ZnakharCatalog.name("template_"+kind.id,Component.translatableWithFallback("item.slavicmyths.znakhar_template_"+kind.id,"Шаблон "+kind.name));}
        @Override public void appendHoverText(ItemStack s,TooltipContext c,List<Component> lines,TooltipFlag f){
            lines.add(Component.literal(kind.description));
            lines.add(Component.literal("Шаблон в основную руку, украшение в другую; ПКМ по свободному алтарю.").withStyle(ChatFormatting.GRAY));
        }
    }
    static Kind kind(ItemStack s){return Kind.byId(s.getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag().getString(EFFECT));}
    static boolean eligible(ItemStack s){
        if(s.isEmpty()||s.getCount()!=1||!net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(s.getItem()).getNamespace().equals("slavicmyths"))return false;
        for(String slot:SLOTS)if(s.is(TagKey.create(Registries.ITEM,ResourceLocation.fromNamespaceAndPath("curios",slot))))return true;
        return false;
    }
    public static boolean offer(Player player,InteractionHand hand,boolean free){return ZnakharJewelryEffects.offer(player,hand,free);}
    static boolean wears(ServerPlayer p,Kind k){
        return p.isAlive()&&!p.isSpectator()&&CuriosApi.getCuriosInventory(p).map(h->h.findCurios(s->kind(s)==k&&eligible(s)).stream()
            .anyMatch(r->SLOTS.contains(r.slotContext().identifier()))).orElse(false);
    }




    @SubscribeEvent public static void tooltip(ItemTooltipEvent e){ZnakharJewelryEffects.tooltip(e);}
    @SubscribeEvent public static void tick(PlayerTickEvent.Post e){ZnakharJewelryEffects.tick(e);}
    @SubscribeEvent public static void heal(LivingHealEvent e){ZnakharJewelryEffects.heal(e);}
    @SubscribeEvent public static void hit(LivingDamageEvent.Post e){ZnakharJewelryEffects.hit(e);}
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void rescue(LivingDeathEvent e){ZnakharJewelryEffects.rescue(e);}

    private ZnakharJewelry(){}
}
