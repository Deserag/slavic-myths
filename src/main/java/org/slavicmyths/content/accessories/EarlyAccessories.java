package org.slavicmyths.content.accessories;
import org.slavicmyths.content.accessories.AccessoryDefinitions;
import org.slavicmyths.content.accessories.*;

import java.util.*;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.ThrownTrident;
import net.minecraft.world.item.*;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.*;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.content.accessories.FolkAccessoryItem;
import org.slavicmyths.registry.ModItems;

/** Early structure jewelry. One effect per distinct equipped item, never from inventory. */
@EventBusSubscriber(modid="slavicmyths")
public final class EarlyAccessories {
    public record Spec(String id,String slot,boolean uncommon) {}
    public static final List<Spec> SPECS=AccessoryDefinitions.EARLYACCESSORIES.stream()
        .map(d -> new Spec(d.id(),d.slot(),d.rarity() == AccessoryDefinitions.Rank.UNCOMMON)).toList();
    public static final Map<String,DeferredHolder<Item,Item>> ITEMS=new LinkedHashMap<>();
    static ResourceLocation key(String id){return ResourceLocation.fromNamespaceAndPath("slavicmyths",id);}



    public static void init(){for(var spec:SPECS)ITEMS.put(spec.id(),ModItems.ITEMS.register(spec.id(),()->new FolkAccessoryItem(new Item.Properties().rarity(spec.uncommon()?Rarity.UNCOMMON:Rarity.COMMON),spec.slot())));}
    public static Item item(String id){return ITEMS.get(id).get();}
    public static boolean wears(LivingEntity p,String id){return !p.isSpectator()&&p.isAlive()&&!FolkAccessoryItem.equipped(p,item(id)).isEmpty();}


    public static void refresh(ServerPlayer p){EarlyAccessoryEffects.refresh(p);}
    @SubscribeEvent public static void tick(PlayerTickEvent.Post event){EarlyAccessoryEffects.tick(event);}
    public static boolean melee(DamageSource s,ServerPlayer p){return EarlyAccessoryEffects.melee(s,p);}


    public static boolean magic(DamageSource s){return EarlyAccessoryEffects.magic(s);}
    @SubscribeEvent(priority=EventPriority.NORMAL) public static void damage(LivingIncomingDamageEvent e){EarlyAccessoryEffects.damage(e);}
    @SubscribeEvent public static void heal(LivingHealEvent e){EarlyAccessoryEffects.heal(e);}

    public static void blocked(ServerPlayer p){EarlyAccessoryEffects.blocked(p);}
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void counter(LivingDamageEvent.Pre e){EarlyAccessoryEffects.counter(e);}
    private EarlyAccessories(){}
}
